package com.example.model

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt

enum class TurnCueDirection(val id: String) {
    ARRIVED("ARRIVED"),
    STRAIGHT("STRAIGHT"),
    SLIGHT_RIGHT("SLIGHT_RIGHT"),
    TURN_RIGHT("TURN_RIGHT"),
    SLIGHT_LEFT("SLIGHT_LEFT"),
    TURN_LEFT("TURN_LEFT"),
    U_TURN("U_TURN")
}

enum class WalkPacePreset(
    val id: String,
    val speedMetersPerMinute: Int
) {
    STROLL("STROLL", 65),
    STEADY("STEADY", 80),
    BRISK("BRISK", 98)
}

data class RestBreakSuggestion(
    val landmarkIndex: Int,
    val landmarkName: String,
    val category: LandmarkCategory,
    val distanceMeters: Int,
    val isCafe: Boolean
)

data class PocketWalkGuideMetrics(
    val turnCue: TurnCueDirection,
    val distanceMeters: Int,
    val etaMinutes: Int,
    val paceMinutesPerUnit: Float,
    val activeWalkMinutes: Int,
    val distanceWalkedMeters: Int,
    val isRestBreakRecommended: Boolean,
    val restBreakSuggestion: RestBreakSuggestion?,
    val spokenCueSignature: String
)

object PocketWalkGuideEngine {
    const val REST_BREAK_MINUTES_THRESHOLD = 18
    const val REST_BREAK_METERS_THRESHOLD = 1200

    fun normalizeSignedAngle(degrees: Float): Float {
        var angle = degrees % 360f
        if (angle > 180f) angle -= 360f
        if (angle <= -180f) angle += 360f
        return angle
    }

    fun resolveTurnCue(
        relativeArrowAngleDegrees: Float,
        isWithinArrivalZone: Boolean
    ): TurnCueDirection {
        if (isWithinArrivalZone) return TurnCueDirection.ARRIVED
        val signed = normalizeSignedAngle(relativeArrowAngleDegrees)
        val mag = abs(signed)
        return when {
            mag <= 25f -> TurnCueDirection.STRAIGHT
            mag > 135f -> TurnCueDirection.U_TURN
            signed > 65f -> TurnCueDirection.TURN_RIGHT
            signed > 25f -> TurnCueDirection.SLIGHT_RIGHT
            signed < -65f -> TurnCueDirection.TURN_LEFT
            else -> TurnCueDirection.SLIGHT_LEFT
        }
    }

    fun estimateEtaMinutes(
        distanceMeters: Int,
        pacePreset: WalkPacePreset,
        measuredMetersPerMin: Float? = null
    ): Int {
        if (distanceMeters <= 0) return 0
        val effectiveSpeed = if (measuredMetersPerMin != null && measuredMetersPerMin in 30f..160f) {
            measuredMetersPerMin
        } else {
            pacePreset.speedMetersPerMinute.toFloat()
        }
        return ceil(distanceMeters / effectiveSpeed).toInt().coerceAtLeast(1)
    }

    fun computePaceMinutesPerUnit(
        elapsedMinutes: Float,
        walkedMeters: Int,
        fallbackPreset: WalkPacePreset,
        unit: DistanceUnit
    ): Float {
        val unitMeters = when (unit) {
            DistanceUnit.METRIC -> 1000f
            DistanceUnit.IMPERIAL -> 1609.344f
        }
        val effectiveSpeedMPerMin = if (elapsedMinutes >= 1f && walkedMeters >= 80) {
            (walkedMeters / elapsedMinutes).coerceIn(35f, 150f)
        } else {
            fallbackPreset.speedMetersPerMinute.toFloat()
        }
        val raw = unitMeters / effectiveSpeedMPerMin
        return (raw * 10f).roundToInt() / 10f
    }

    fun findNearestRestStop(
        landmarks: List<RealLandmark>,
        activeLandmarkId: String?
    ): RestBreakSuggestion? {
        val candidates = landmarks.mapIndexedNotNull { idx, lm ->
            if (lm.category != LandmarkCategory.COFFEE_SHOP && lm.category != LandmarkCategory.PARK) {
                return@mapIndexedNotNull null
            }
            if (lm.id == activeLandmarkId) return@mapIndexedNotNull null
            idx to lm
        }
        if (candidates.isEmpty()) return null
        val chosen = candidates.sortedWith(
            compareBy<Pair<Int, RealLandmark>> { it.second.isCleared }
                .thenByDescending { it.second.category == LandmarkCategory.COFFEE_SHOP }
                .thenBy { it.second.distanceMeters }
        ).first()
        return RestBreakSuggestion(
            landmarkIndex = chosen.first,
            landmarkName = chosen.second.name,
            category = chosen.second.category,
            distanceMeters = chosen.second.distanceMeters,
            isCafe = chosen.second.category == LandmarkCategory.COFFEE_SHOP
        )
    }

    fun shouldSuggestRestBreak(
        elapsedMinutes: Int,
        walkedMeters: Int,
        dismissedForSession: Boolean
    ): Boolean {
        if (dismissedForSession) return false
        return elapsedMinutes >= REST_BREAK_MINUTES_THRESHOLD || walkedMeters >= REST_BREAK_METERS_THRESHOLD
    }

    fun computeMetrics(
        relativeArrowAngleDegrees: Float,
        distanceMeters: Int,
        isWithinArrivalZone: Boolean,
        pacePreset: WalkPacePreset,
        distanceUnit: DistanceUnit,
        elapsedMinutes: Int,
        walkedMeters: Int,
        landmarks: List<RealLandmark>,
        activeLandmarkId: String?,
        restBreakDismissed: Boolean
    ): PocketWalkGuideMetrics {
        val safeDistance = distanceMeters.coerceAtLeast(0)
        val safeElapsed = elapsedMinutes.coerceAtLeast(0)
        val safeWalked = walkedMeters.coerceAtLeast(0)
        val turnCue = resolveTurnCue(relativeArrowAngleDegrees, isWithinArrivalZone)
        val measuredSpeed = if (safeElapsed >= 1 && safeWalked >= 80) {
            safeWalked.toFloat() / safeElapsed.toFloat()
        } else {
            null
        }
        val etaMinutes = if (isWithinArrivalZone) 0 else estimateEtaMinutes(safeDistance, pacePreset, measuredSpeed)
        val pace = computePaceMinutesPerUnit(
            elapsedMinutes = safeElapsed.toFloat(),
            walkedMeters = safeWalked,
            fallbackPreset = pacePreset,
            unit = distanceUnit
        )
        val restStop = findNearestRestStop(landmarks, activeLandmarkId)
        val suggestBreak = restStop != null && shouldSuggestRestBreak(safeElapsed, safeWalked, restBreakDismissed)
        val distanceBucket = when {
            isWithinArrivalZone -> 0
            safeDistance <= 50 -> 50
            safeDistance <= 120 -> 120
            else -> (safeDistance / 100) * 100
        }
        return PocketWalkGuideMetrics(
            turnCue = turnCue,
            distanceMeters = safeDistance,
            etaMinutes = etaMinutes,
            paceMinutesPerUnit = pace,
            activeWalkMinutes = safeElapsed,
            distanceWalkedMeters = safeWalked,
            isRestBreakRecommended = suggestBreak,
            restBreakSuggestion = restStop,
            spokenCueSignature = "${activeLandmarkId.orEmpty()}_${turnCue.id}_$distanceBucket"
        )
    }
}
