package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.os.Looper
import android.util.Log
import android.view.Display
import android.view.Surface
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class NavigationSignalMode {
    LIVE_GPS,
    INDOOR_FALLBACK,
    REMOTE_REGION_FALLBACK
}

data class LiveNavigationState(
    val signalMode: NavigationSignalMode = NavigationSignalMode.INDOOR_FALLBACK,
    val hasLocationPermission: Boolean = false,
    val isTrackingActive: Boolean = false,
    val userLat: Double? = null,
    val userLon: Double? = null,
    val gpsAccuracyMeters: Float? = null,
    val compassHeadingDegrees: Float = 0f,
    val isCompassAvailable: Boolean = false,
    val bearingToTargetDegrees: Float = 0f,
    val relativeArrowAngleDegrees: Float = 0f,
    val cardinalDirection: String = "N",
    val distanceToTargetMeters: Int = 120,
    val isWithinArrivalZone: Boolean = false,
    val isApproachingTarget: Boolean = false,
    val indoorSimulatedWalkedMeters: Int = 0
) {
    val isLiveGpsLocked: Boolean
        get() = signalMode == NavigationSignalMode.LIVE_GPS && userLat != null && userLon != null

    val isIndoorFallbackActive: Boolean
        get() = signalMode != NavigationSignalMode.LIVE_GPS
}

object LiveNavigationMath {
    private const val EARTH_RADIUS_METERS = 6_371_000.0
    const val ARRIVAL_RADIUS_METERS = 35
    const val APPROACH_RADIUS_METERS = 60
    const val MAX_LOCAL_GPS_RADIUS_METERS = 25_000

    fun haversineMeters(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Int {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2.0) * sin(dLat / 2.0) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2.0) * sin(dLon / 2.0)
        val c = 2.0 * atan2(sqrt(a), sqrt((1.0 - a).coerceAtLeast(0.0)))
        return (EARTH_RADIUS_METERS * c).roundToInt().coerceAtLeast(0)
    }

    fun computeBearingDegrees(
        fromLat: Double,
        fromLon: Double,
        toLat: Double,
        toLon: Double
    ): Float {
        val phi1 = Math.toRadians(fromLat)
        val phi2 = Math.toRadians(toLat)
        val deltaLambda = Math.toRadians(toLon - fromLon)
        val y = sin(deltaLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)
        val theta = Math.toDegrees(atan2(y, x))
        return normalizeDegrees(theta.toFloat())
    }

    fun normalizeDegrees(angle: Float): Float {
        val mod = angle % 360f
        return if (mod < 0f) mod + 360f else mod
    }

    /**
     * Shortest signed rotation in degrees (-180..+180) from current compass heading to target bearing.
     * Positive values mean turn clockwise (right); negative values mean turn counter-clockwise (left).
     */
    fun computeRelativeAngle(compassHeading: Float, targetBearing: Float): Float {
        val diff = ((targetBearing - compassHeading + 540f) % 360f) - 180f
        return diff
    }

    /**
     * Smooths circular angle updates across the 359 -> 0 degree boundary.
     */
    fun smoothAzimuth(previous: Float, incoming: Float, alpha: Float = 0.22f): Float {
        val delta = computeRelativeAngle(previous, incoming)
        return normalizeDegrees(previous + delta * alpha.coerceIn(0.05f, 1f))
    }

    fun cardinalDirection(bearingDegrees: Float): String {
        val normalized = normalizeDegrees(bearingDegrees)
        val index = (((normalized + 22.5f) / 45f).toInt()) % 8
        return when (index) {
            0 -> "N"
            1 -> "NE"
            2 -> "E"
            3 -> "SE"
            4 -> "S"
            5 -> "SW"
            6 -> "W"
            else -> "NW"
        }
    }
}

class LiveNavigationTracker(
    private val context: Context,
    private val onRealWalkedMeters: (Int) -> Unit = {}
) : SensorEventListener {

    private val appContext = context.applicationContext
    private val sensorManager: SensorManager? =
        appContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val displayManager: DisplayManager? =
        appContext.getSystemService(DisplayManager::class.java)
    private val fusedClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(appContext)

    private val _state = MutableStateFlow(LiveNavigationState())
    val state: StateFlow<LiveNavigationState> = _state.asStateFlow()

    private var targetLat: Double? = null
    private var targetLon: Double? = null
    private var originLat: Double? = null
    private var originLon: Double? = null
    private var targetFallbackDistanceMeters: Int = 120
    private var indoorRemainingMeters: Int = 120
    private var forceIndoorMode: Boolean = false
    private var arrivalRadiusBonusMeters: Int = 0

    private var lastGpsLat: Double? = null
    private var lastGpsLon: Double? = null
    private var isLocationRegistered: Boolean = false
    private var isSensorsRegistered: Boolean = false

    private val rotationMatrix = FloatArray(9)
    private val remappedRotationMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)
    private val gravityReading = FloatArray(3)
    private val geomagneticReading = FloatArray(3)
    private var hasGravity = false
    private var hasGeomagnetic = false
    private var smoothedHeading = 0f
    private var hasHeadingSample = false

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val loc = result.lastLocation ?: return
            val prevLat = lastGpsLat
            val prevLon = lastGpsLon
            if (prevLat != null && prevLon != null) {
                val delta = LiveNavigationMath.haversineMeters(
                    prevLat, prevLon, loc.latitude, loc.longitude
                )
                if (delta in 4..60) {
                    onRealWalkedMeters(delta)
                }
            }
            lastGpsLat = loc.latitude
            lastGpsLon = loc.longitude
            recomputeState(
                liveLat = loc.latitude,
                liveLon = loc.longitude,
                accuracy = if (loc.hasAccuracy()) loc.accuracy else null
            )
        }
    }

    fun hasForegroundLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun setNavigationTarget(
        originLatitude: Double,
        originLongitude: Double,
        targetLatitude: Double,
        targetLongitude: Double,
        fallbackDistanceMeters: Int
    ) {
        val isNewTarget = targetLat != targetLatitude || targetLon != targetLongitude
        originLat = originLatitude
        originLon = originLongitude
        targetLat = targetLatitude
        targetLon = targetLongitude
        targetFallbackDistanceMeters = fallbackDistanceMeters.coerceAtLeast(15)
        if (isNewTarget) {
            indoorRemainingMeters = targetFallbackDistanceMeters
        }
        recomputeState(
            liveLat = lastGpsLat,
            liveLon = lastGpsLon,
            accuracy = _state.value.gpsAccuracyMeters
        )
    }

    fun setIndoorFallbackForced(forced: Boolean) {
        forceIndoorMode = forced
        recomputeState(
            liveLat = lastGpsLat,
            liveLon = lastGpsLon,
            accuracy = _state.value.gpsAccuracyMeters
        )
    }

    fun setArrivalRadiusBonusMeters(bonusMeters: Int) {
        val safeBonus = bonusMeters.coerceIn(0, 60)
        if (arrivalRadiusBonusMeters == safeBonus) return
        arrivalRadiusBonusMeters = safeBonus
        recomputeState(
            liveLat = lastGpsLat,
            liveLon = lastGpsLon,
            accuracy = _state.value.gpsAccuracyMeters
        )
    }

    fun advanceIndoorApproach(stepMeters: Int = 35): LiveNavigationState {
        val safeStep = stepMeters.coerceIn(5, 200)
        indoorRemainingMeters = (indoorRemainingMeters - safeStep).coerceAtLeast(0)
        _state.value = _state.value.copy(
            indoorSimulatedWalkedMeters = _state.value.indoorSimulatedWalkedMeters + safeStep
        )
        recomputeState(
            liveLat = lastGpsLat,
            liveLon = lastGpsLon,
            accuracy = _state.value.gpsAccuracyMeters
        )
        return _state.value
    }

    fun resetIndoorDistance() {
        indoorRemainingMeters = targetFallbackDistanceMeters
        recomputeState(
            liveLat = lastGpsLat,
            liveLon = lastGpsLon,
            accuracy = _state.value.gpsAccuracyMeters
        )
    }

    @SuppressLint("MissingPermission")
    fun startTracking() {
        val permitted = hasForegroundLocationPermission()
        _state.value = _state.value.copy(
            hasLocationPermission = permitted,
            isTrackingActive = true
        )

        registerCompassSensors()

        if (permitted && !isLocationRegistered) {
            try {
                val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000L)
                    .setMinUpdateIntervalMillis(1500L)
                    .setMinUpdateDistanceMeters(2f)
                    .build()
                fusedClient.requestLocationUpdates(
                    request,
                    locationCallback,
                    Looper.getMainLooper()
                )
                isLocationRegistered = true

                fusedClient.lastLocation.addOnSuccessListener { lastLoc ->
                    if (lastLoc != null && lastGpsLat == null) {
                        lastGpsLat = lastLoc.latitude
                        lastGpsLon = lastLoc.longitude
                        recomputeState(
                            liveLat = lastLoc.latitude,
                            liveLon = lastLoc.longitude,
                            accuracy = if (lastLoc.hasAccuracy()) lastLoc.accuracy else null
                        )
                    }
                }
            } catch (e: SecurityException) {
                Log.w(TAG, "Location permission unavailable; staying in indoor fallback.", e)
            } catch (e: Exception) {
                Log.w(TAG, "Unable to register live GPS updates; staying in indoor fallback.", e)
            }
        }
        recomputeState(
            liveLat = lastGpsLat,
            liveLon = lastGpsLon,
            accuracy = _state.value.gpsAccuracyMeters
        )
    }

    fun stopTracking() {
        if (isLocationRegistered) {
            try {
                fusedClient.removeLocationUpdates(locationCallback)
            } catch (e: Exception) {
                Log.w(TAG, "Error removing GPS updates", e)
            }
            isLocationRegistered = false
        }
        if (isSensorsRegistered) {
            try {
                sensorManager?.unregisterListener(this)
            } catch (e: Exception) {
                Log.w(TAG, "Error unregistering compass sensors", e)
            }
            isSensorsRegistered = false
        }
        _state.value = _state.value.copy(isTrackingActive = false)
    }

    private fun registerCompassSensors() {
        val manager = sensorManager ?: return
        if (isSensorsRegistered) return
        val rotationVector = manager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        if (rotationVector != null) {
            val registered = manager.registerListener(this, rotationVector, SensorManager.SENSOR_DELAY_UI)
            isSensorsRegistered = registered
            _state.value = _state.value.copy(isCompassAvailable = registered)
            return
        }

        val accel = manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnet = manager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        if (accel != null && magnet != null) {
            val r1 = manager.registerListener(this, accel, SensorManager.SENSOR_DELAY_UI)
            val r2 = manager.registerListener(this, magnet, SensorManager.SENSOR_DELAY_UI)
            if (r1 && r2) {
                isSensorsRegistered = true
            } else {
                if (r1 || r2) {
                    manager.unregisterListener(this)
                }
                isSensorsRegistered = false
            }
            _state.value = _state.value.copy(isCompassAvailable = isSensorsRegistered)
        } else {
            _state.value = _state.value.copy(isCompassAvailable = false)
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        var computedAzimuth: Float? = null
        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                computedAzimuth = extractDisplayRemappedAzimuth(rotationMatrix)
            }
            Sensor.TYPE_ACCELEROMETER -> {
                System.arraycopy(event.values, 0, gravityReading, 0, 3)
                hasGravity = true
                if (hasGeomagnetic && SensorManager.getRotationMatrix(
                        rotationMatrix, null, gravityReading, geomagneticReading
                    )
                ) {
                    computedAzimuth = extractDisplayRemappedAzimuth(rotationMatrix)
                }
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                System.arraycopy(event.values, 0, geomagneticReading, 0, 3)
                hasGeomagnetic = true
                if (hasGravity && SensorManager.getRotationMatrix(
                        rotationMatrix, null, gravityReading, geomagneticReading
                    )
                ) {
                    computedAzimuth = extractDisplayRemappedAzimuth(rotationMatrix)
                }
            }
        }

        val rawAzimuth = computedAzimuth ?: return
        smoothedHeading = if (!hasHeadingSample) {
            hasHeadingSample = true
            LiveNavigationMath.normalizeDegrees(rawAzimuth)
        } else {
            LiveNavigationMath.smoothAzimuth(smoothedHeading, rawAzimuth, alpha = 0.2f)
        }

        val current = _state.value
        val relative = LiveNavigationMath.computeRelativeAngle(
            compassHeading = smoothedHeading,
            targetBearing = current.bearingToTargetDegrees
        )
        _state.value = current.copy(
            compassHeadingDegrees = smoothedHeading,
            relativeArrowAngleDegrees = relative,
            isCompassAvailable = true
        )
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No-op: heading smoothing already dampens noisy readings.
    }

    private fun extractDisplayRemappedAzimuth(inMatrix: FloatArray): Float {
        val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation
            ?: Surface.ROTATION_0
        val (axisX, axisY) = when (rotation) {
            Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
            Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
            Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
            else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
        }
        SensorManager.remapCoordinateSystem(inMatrix, axisX, axisY, remappedRotationMatrix)
        SensorManager.getOrientation(remappedRotationMatrix, orientationAngles)
        return LiveNavigationMath.normalizeDegrees(Math.toDegrees(orientationAngles[0].toDouble()).toFloat())
    }

    private fun recomputeState(
        liveLat: Double?,
        liveLon: Double?,
        accuracy: Float?
    ) {
        val tLat = targetLat
        val tLon = targetLon
        val permitted = hasForegroundLocationPermission()

        val liveDistance = if (liveLat != null && liveLon != null && tLat != null && tLon != null) {
            LiveNavigationMath.haversineMeters(liveLat, liveLon, tLat, tLon)
        } else {
            null
        }

        val signalMode = when {
            forceIndoorMode -> NavigationSignalMode.INDOOR_FALLBACK
            permitted && liveDistance != null && liveDistance <= LiveNavigationMath.MAX_LOCAL_GPS_RADIUS_METERS ->
                NavigationSignalMode.LIVE_GPS
            permitted && liveDistance != null && liveDistance > LiveNavigationMath.MAX_LOCAL_GPS_RADIUS_METERS ->
                NavigationSignalMode.REMOTE_REGION_FALLBACK
            else -> NavigationSignalMode.INDOOR_FALLBACK
        }

        val effectiveDistance = when (signalMode) {
            NavigationSignalMode.LIVE_GPS -> liveDistance ?: indoorRemainingMeters
            else -> indoorRemainingMeters
        }

        val oLat = originLat
        val oLon = originLon
        val bearing = when {
            signalMode == NavigationSignalMode.LIVE_GPS && liveLat != null && liveLon != null && tLat != null && tLon != null ->
                LiveNavigationMath.computeBearingDegrees(liveLat, liveLon, tLat, tLon)
            oLat != null && oLon != null && tLat != null && tLon != null ->
                LiveNavigationMath.computeBearingDegrees(oLat, oLon, tLat, tLon)
            else -> 0f
        }

        val heading = if (hasHeadingSample) smoothedHeading else 0f
        val relative = LiveNavigationMath.computeRelativeAngle(heading, bearing)
        val cardinal = LiveNavigationMath.cardinalDirection(bearing)

        val effectiveArrivalRadius = LiveNavigationMath.ARRIVAL_RADIUS_METERS + arrivalRadiusBonusMeters
        val effectiveApproachRadius = LiveNavigationMath.APPROACH_RADIUS_METERS + arrivalRadiusBonusMeters

        _state.value = _state.value.copy(
            signalMode = signalMode,
            hasLocationPermission = permitted,
            userLat = liveLat,
            userLon = liveLon,
            gpsAccuracyMeters = accuracy,
            compassHeadingDegrees = heading,
            bearingToTargetDegrees = bearing,
            relativeArrowAngleDegrees = relative,
            cardinalDirection = cardinal,
            distanceToTargetMeters = effectiveDistance,
            isWithinArrivalZone = effectiveDistance <= effectiveArrivalRadius,
            isApproachingTarget = effectiveDistance <= effectiveApproachRadius
        )
    }

    companion object {
        private const val TAG = "LiveNavigationTracker"
    }
}
