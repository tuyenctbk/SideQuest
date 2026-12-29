package com.example.ui

import androidx.annotation.StringRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CharacterStyle
import com.example.model.LandmarkCategory
import com.example.model.PartyMemberStatus
import com.example.model.RealLandmark
import com.example.model.SharedPartyPing
import com.example.model.StoryTrait
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.GuildGold
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.NoirCrimson
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.VictorianAmber
import com.example.util.LiveNavigationState
import com.example.util.NavigationSignalMode
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun FullBleedQuestMapCanvas(
    landmarks: List<RealLandmark>,
    selectedIndex: Int,
    style: CharacterStyle,
    zoomLevel: Float,
    liveNavState: LiveNavigationState,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier,
    partyMembers: List<PartyMemberStatus> = emptyList(),
    sharedPartyPings: List<SharedPartyPing> = emptyList()
) {
    val accentColor = when (style) {
        CharacterStyle.CYBERPUNK_SCOUT -> CyberCyan
        CharacterStyle.VICTORIAN_HISTORIAN -> VictorianAmber
        CharacterStyle.ARCANE_CARTOGRAPHER -> ArcaneEmerald
        CharacterStyle.NOIR_DETECTIVE -> NoirCrimson
    }

    var panOffset by remember(landmarks.firstOrNull()?.id) { mutableStateOf(Offset.Zero) }
    val animatedZoom by animateFloatAsState(
        targetValue = zoomLevel,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "hud_map_zoom"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "hud_radar_motion")
    val radarSweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_sweep"
    )
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 16f,
        targetValue = 40f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "beacon_pulse"
    )

    var projectedPoints by remember { mutableStateOf<List<Offset>>(emptyList()) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.16f),
                        ObsidianSurface,
                        MidnightAbyss
                    )
                )
            )
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(landmarks, animatedZoom) {
                    detectTransformGestures { _, pan, _, _ ->
                        val maxPan = 220f * animatedZoom
                        panOffset = Offset(
                            x = (panOffset.x + pan.x).coerceIn(-maxPan, maxPan),
                            y = (panOffset.y + pan.y).coerceIn(-maxPan, maxPan)
                        )
                    }
                }
                .pointerInput(landmarks, projectedPoints) {
                    detectTapGestures { tapOffset ->
                        var closestIdx = -1
                        var minDist = 72f
                        projectedPoints.forEachIndexed { idx, pt ->
                            val d = hypot(tapOffset.x - pt.x, tapOffset.y - pt.y)
                            if (d < minDist) {
                                minDist = d
                                closestIdx = idx
                            }
                        }
                        if (closestIdx >= 0) {
                            onSelectIndex(closestIdx)
                        }
                    }
                }
        ) {
            val w = size.width
            val h = size.height
            // Place map focal center slightly above vertical midpoint to frame nicely above the bottom sheet
            val mapCenter = Offset(w / 2f + panOffset.x, h * 0.44f + panOffset.y)

            // 1. Tactical Cartographic Grid
            val gridStep = 44.dp.toPx()
            val gridColor = accentColor.copy(alpha = 0.08f)
            var gx = (panOffset.x % gridStep)
            while (gx < w) {
                drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
                gx += gridStep
            }
            var gy = (panOffset.y % gridStep)
            while (gy < h) {
                drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
                gy += gridStep
            }

            // 2. Topographic Range Rings
            val baseRing = minOf(w, h) * 0.16f * animatedZoom
            for (r in 1..4) {
                drawCircle(
                    color = accentColor.copy(alpha = (0.14f - r * 0.025f).coerceAtLeast(0.03f)),
                    radius = baseRing * r,
                    center = mapCenter,
                    style = Stroke(
                        width = if (r == 2) 1.8f else 1f,
                        pathEffect = if (r % 2 == 1) PathEffect.dashPathEffect(floatArrayOf(10f, 10f)) else null
                    )
                )
            }

            // 3. Subtle Radar Sweep Sector
            rotate(degrees = radarSweepAngle, pivot = mapCenter) {
                drawArc(
                    brush = Brush.sweepGradient(
                        0.0f to Color.Transparent,
                        0.12f to accentColor.copy(alpha = 0.14f),
                        0.15f to Color.Transparent,
                        center = mapCenter
                    ),
                    startAngle = 0f,
                    sweepAngle = 58f,
                    useCenter = true,
                    topLeft = Offset(mapCenter.x - baseRing * 3.2f, mapCenter.y - baseRing * 3.2f),
                    size = Size(baseRing * 6.4f, baseRing * 6.4f)
                )
            }

            // 4. Project real-world coordinates (landmarks + optional live user GPS)
            if (landmarks.isNotEmpty()) {
                val allLats = buildList {
                    addAll(landmarks.map { it.latitude })
                    if (liveNavState.isLiveGpsLocked && liveNavState.userLat != null) {
                        add(liveNavState.userLat)
                    }
                }
                val allLons = buildList {
                    addAll(landmarks.map { it.longitude })
                    if (liveNavState.isLiveGpsLocked && liveNavState.userLon != null) {
                        add(liveNavState.userLon)
                    }
                }
                val minLat = allLats.minOrNull() ?: 0.0
                val maxLat = allLats.maxOrNull() ?: 0.0
                val minLon = allLons.minOrNull() ?: 0.0
                val maxLon = allLons.maxOrNull() ?: 0.0
                val latSpan = (maxLat - minLat).coerceAtLeast(0.0025)
                val lonSpan = (maxLon - minLon).coerceAtLeast(0.0025)

                val spreadX = w * 0.34f * animatedZoom
                val spreadY = h * 0.19f * animatedZoom
                val midLat = (minLat + maxLat) / 2.0
                val midLon = (minLon + maxLon) / 2.0

                fun project(lat: Double, lon: Double): Offset {
                    val nx = ((lon - midLon) / (lonSpan / 2.0)).toFloat().coerceIn(-1.4f, 1.4f)
                    val ny = -((lat - midLat) / (latSpan / 2.0)).toFloat().coerceIn(-1.4f, 1.4f)
                    return Offset(
                        x = mapCenter.x + nx * spreadX,
                        y = mapCenter.y + ny * spreadY
                    )
                }

                val pts = landmarks.map { project(it.latitude, it.longitude) }
                projectedPoints = pts

                // 5. Expedition Route Polyline
                for (i in 0 until pts.size - 1) {
                    val segCleared = landmarks[i].isCleared && landmarks[i + 1].isCleared
                    drawLine(
                        color = if (segCleared) ArcaneEmerald.copy(alpha = 0.85f) else accentColor.copy(alpha = 0.45f),
                        start = pts[i],
                        end = pts[i + 1],
                        strokeWidth = if (segCleared) 5f else 3f,
                        pathEffect = if (segCleared) null else PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                    )
                }

                // 6. Player Position Marker + Compass Cone + Vector to Active Waypoint
                val playerPos = if (liveNavState.isLiveGpsLocked && liveNavState.userLat != null && liveNavState.userLon != null) {
                    project(liveNavState.userLat, liveNavState.userLon)
                } else {
                    Offset(mapCenter.x, mapCenter.y + spreadY * 0.55f)
                }

                val activePt = pts.getOrNull(selectedIndex)
                if (activePt != null) {
                    // Direct bearing vector from player to selected landmark
                    drawLine(
                        color = if (liveNavState.isWithinArrivalZone) ArcaneEmerald else GuildGold.copy(alpha = 0.82f),
                        start = playerPos,
                        end = activePt,
                        strokeWidth = 4f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f))
                    )
                }

                // Compass Vision Cone rotated by live heading
                val coneRadius = 38.dp.toPx()
                rotate(degrees = liveNavState.compassHeadingDegrees - 90f, pivot = playerPos) {
                    drawArc(
                        brush = Brush.radialGradient(
                            colors = listOf(CyberCyan.copy(alpha = 0.42f), Color.Transparent),
                            center = playerPos,
                            radius = coneRadius
                        ),
                        startAngle = -28f,
                        sweepAngle = 56f,
                        useCenter = true,
                        topLeft = Offset(playerPos.x - coneRadius, playerPos.y - coneRadius),
                        size = Size(coneRadius * 2f, coneRadius * 2f)
                    )
                }
                // Player GPS Halo & Dot
                drawCircle(
                    color = (if (liveNavState.isLiveGpsLocked) ArcaneEmerald else CyberCyan).copy(alpha = 0.25f),
                    radius = 15.dp.toPx(),
                    center = playerPos
                )
                drawCircle(
                    color = Color.White,
                    radius = 7.dp.toPx(),
                    center = playerPos
                )
                drawCircle(
                    color = if (liveNavState.isLiveGpsLocked) ArcaneEmerald else CyberCyan,
                    radius = 4.5.dp.toPx(),
                    center = playerPos
                )

                // 7. Landmark Waypoint Nodes
                pts.forEachIndexed { idx, pt ->
                    val lm = landmarks[idx]
                    val isSelected = idx == selectedIndex
                    val nodeColor = when {
                        lm.isCleared -> ArcaneEmerald
                        isSelected -> GuildGold
                        else -> categoryAccentColor(lm.category, accentColor)
                    }

                    if (isSelected) {
                        // Pulsing arrival ring
                        drawCircle(
                            color = (if (liveNavState.isWithinArrivalZone) ArcaneEmerald else GuildGold).copy(alpha = 0.22f),
                            radius = pulseRadius * 1.15f,
                            center = pt
                        )
                        drawCircle(
                            color = GuildGold.copy(alpha = 0.7f),
                            radius = 18.dp.toPx(),
                            center = pt,
                            style = Stroke(width = 2.5f)
                        )
                    }

                    drawCircle(
                        color = MidnightAbyss,
                        radius = (if (isSelected) 13.dp else 10.dp).toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = nodeColor,
                        radius = (if (isSelected) 10.5.dp else 7.5.dp).toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = Color.White,
                        radius = (if (isSelected) 3.5.dp else 2.5.dp).toPx(),
                        center = pt
                    )
                }

                // 8. Co-Op Party Real-Time Proximity Blips around Player
                partyMembers.forEachIndexed { idx, member ->
                    val angleRad = Math.toRadians((idx * 135.0 + 38.0) % 360.0)
                    val normalizedDist = (member.distanceMetersAway.coerceIn(10, 180) / 180f)
                    val blipRadiusPx = (24.dp.toPx() + normalizedDist * 46.dp.toPx()) * animatedZoom
                    val blipPos = Offset(
                        x = (playerPos.x + cos(angleRad).toFloat() * blipRadiusPx).coerceIn(28f, w - 28f),
                        y = (playerPos.y + sin(angleRad).toFloat() * blipRadiusPx).coerceIn(28f, h - 28f)
                    )
                    // Subtle proximity tether line to player
                    drawLine(
                        color = CyberCyan.copy(alpha = 0.28f),
                        start = playerPos,
                        end = blipPos,
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                    )
                    // Outer radar pulse halo
                    drawCircle(
                        color = CyberCyan.copy(alpha = 0.24f),
                        radius = (pulseRadius * 0.48f).coerceAtLeast(10.dp.toPx()),
                        center = blipPos
                    )
                    // Party member dot
                    drawCircle(
                        color = MidnightAbyss,
                        radius = 7.dp.toPx(),
                        center = blipPos
                    )
                    drawCircle(
                        color = if (member.isReady) ArcaneEmerald else CyberCyan,
                        radius = 5.dp.toPx(),
                        center = blipPos
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 1.8.dp.toPx(),
                        center = blipPos
                    )
                }

                // 9. Shared Waypoint & Riddle Ping Beacons
                sharedPartyPings.take(3).forEachIndexed { pingIdx, ping ->
                    val matchedIndex = landmarks.indexOfFirst {
                        it.id == ping.landmarkId || it.name.equals(ping.landmarkName, ignoreCase = true)
                    }
                    val pingPos = if (matchedIndex in pts.indices) {
                        pts[matchedIndex]
                    } else {
                        project(ping.latitude, ping.longitude)
                    }
                    val ringScale = 1f + (pingIdx * 0.16f)
                    drawCircle(
                        color = GuildGold.copy(alpha = 0.22f),
                        radius = (pulseRadius * 1.1f * ringScale).coerceAtLeast(18.dp.toPx()),
                        center = pingPos
                    )
                    drawCircle(
                        color = GuildGold.copy(alpha = 0.85f),
                        radius = (16.dp.toPx() + (pulseRadius * 0.32f)),
                        center = pingPos,
                        style = Stroke(
                            width = 2.2f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun CompassNavigationPill(
    liveNavState: LiveNavigationState,
    onToggleGpsFallbackMode: () -> Unit,
    onAdvanceIndoorStep: () -> Unit,
    distanceUnit: com.example.model.DistanceUnit = com.example.model.DistanceUnit.METRIC,
    modifier: Modifier = Modifier
) {
    val signalColor = when (liveNavState.signalMode) {
        NavigationSignalMode.LIVE_GPS -> ArcaneEmerald
        NavigationSignalMode.INDOOR_FALLBACK -> VictorianAmber
        NavigationSignalMode.REMOTE_REGION_FALLBACK -> CyberCyan
    }
    val signalLabel = when (liveNavState.signalMode) {
        NavigationSignalMode.LIVE_GPS -> stringResource(id = R.string.hud_signal_live_gps)
        NavigationSignalMode.INDOOR_FALLBACK -> stringResource(id = R.string.hud_signal_indoor)
        NavigationSignalMode.REMOTE_REGION_FALLBACK -> stringResource(id = R.string.hud_signal_remote)
    }
    val signalIcon = when (liveNavState.signalMode) {
        NavigationSignalMode.LIVE_GPS -> Icons.Default.GpsFixed
        NavigationSignalMode.INDOOR_FALLBACK -> Icons.Default.Home
        NavigationSignalMode.REMOTE_REGION_FALLBACK -> Icons.Default.Public
    }

    val animatedArrowRotation by animateFloatAsState(
        targetValue = liveNavState.relativeArrowAngleDegrees,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "compass_arrow_rotation"
    )

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onToggleGpsFallbackMode,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("hud_compass_signal_pill"),
            shape = RoundedCornerShape(24.dp),
            color = ObsidianSurface.copy(alpha = 0.90f),
            border = BorderStroke(
                width = 1.dp,
                color = if (liveNavState.isWithinArrivalZone) ArcaneEmerald else signalColor.copy(alpha = 0.65f)
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            (if (liveNavState.isWithinArrivalZone) ArcaneEmerald else GuildGold).copy(alpha = 0.18f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Navigation,
                        contentDescription = stringResource(id = R.string.hud_cd_compass_arrow),
                        tint = if (liveNavState.isWithinArrivalZone) ArcaneEmerald else GuildGold,
                        modifier = Modifier
                            .size(16.dp)
                            .rotate(animatedArrowRotation)
                    )
                }

                Text(
                    text = if (liveNavState.isWithinArrivalZone) {
                        stringResource(id = R.string.hud_arrived_badge)
                    } else {
                        "${distanceUnit.formatShort(liveNavState.distanceToTargetMeters)} ${liveNavState.cardinalDirection}"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (liveNavState.isWithinArrivalZone) ArcaneEmerald else Color.White
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = signalColor.copy(alpha = 0.18f),
                    border = BorderStroke(0.75.dp, signalColor.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = signalIcon,
                            contentDescription = stringResource(id = R.string.hud_cd_toggle_gps_mode),
                            tint = signalColor,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = signalLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = signalColor
                        )
                    }
                }
            }
        }

        if (liveNavState.isIndoorFallbackActive && !liveNavState.isWithinArrivalZone) {
            Surface(
                onClick = onAdvanceIndoorStep,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("hud_indoor_step_closer_button"),
                shape = RoundedCornerShape(24.dp),
                color = GuildGold.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.8f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                        contentDescription = null,
                        tint = GuildGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(id = R.string.hud_step_closer_btn),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = GuildGold
                    )
                }
            }
        }
    }
}

fun categoryAccentColor(category: LandmarkCategory, fallback: Color): Color = when (category) {
    LandmarkCategory.PARK -> ArcaneEmerald
    LandmarkCategory.PLAQUE -> VictorianAmber
    LandmarkCategory.COFFEE_SHOP -> GuildGold
    LandmarkCategory.MONUMENT -> CyberCyan
    LandmarkCategory.MUSEUM -> fallback
}

@StringRes
fun storyTraitTitleRes(trait: StoryTrait): Int = when (trait) {
    StoryTrait.BOLD -> R.string.story_trait_bold
    StoryTrait.SCHOLARLY -> R.string.story_trait_scholarly
    StoryTrait.COVERT -> R.string.story_trait_covert
    StoryTrait.MYSTIC -> R.string.story_trait_mystic
}

fun storyTraitColor(trait: StoryTrait): Color = when (trait) {
    StoryTrait.BOLD -> NoirCrimson
    StoryTrait.SCHOLARLY -> VictorianAmber
    StoryTrait.COVERT -> CyberCyan
    StoryTrait.MYSTIC -> ArcaneEmerald
}

fun storyTraitIcon(trait: StoryTrait): ImageVector = when (trait) {
    StoryTrait.BOLD -> Icons.Default.Bolt
    StoryTrait.SCHOLARLY -> Icons.Default.HistoryEdu
    StoryTrait.COVERT -> Icons.Default.VisibilityOff
    StoryTrait.MYSTIC -> Icons.Default.AutoAwesome
}

@Composable
fun StoryTraitPill(
    trait: StoryTrait,
    modifier: Modifier = Modifier
) {
    val tint = storyTraitColor(trait)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = tint.copy(alpha = 0.16f),
        border = BorderStroke(0.75.dp, tint.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = storyTraitIcon(trait),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = stringResource(id = storyTraitTitleRes(trait)),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = tint
            )
        }
    }
}
