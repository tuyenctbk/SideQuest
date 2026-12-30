package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Straight
import androidx.compose.material.icons.filled.TurnLeft
import androidx.compose.material.icons.filled.TurnRight
import androidx.compose.material.icons.filled.TurnSlightLeft
import androidx.compose.material.icons.filled.TurnSlightRight
import androidx.compose.material.icons.filled.UTurnLeft
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DistanceUnit
import com.example.model.PocketWalkGuideMetrics
import com.example.model.RealLandmark
import com.example.model.RestBreakSuggestion
import com.example.model.TurnCueDirection
import com.example.model.WalkPacePreset
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElevatedSanctum
import com.example.ui.theme.GuildGold
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.VictorianAmber
import com.example.util.LiveNavigationState
import com.example.util.NavigationSignalMode
import java.util.Locale

@Composable
fun PocketWalkHudCard(
    landmark: RealLandmark,
    stopNumber: Int,
    totalStops: Int,
    liveNavState: LiveNavigationState,
    guideMetrics: PocketWalkGuideMetrics,
    pacePreset: WalkPacePreset,
    isAutoTurnCueEnabled: Boolean,
    distanceUnit: DistanceUnit,
    isSpeaking: Boolean,
    hasNextStop: Boolean,
    onToggleAutoTurnCue: () -> Unit,
    onSelectPacePreset: (WalkPacePreset) -> Unit,
    onSpeakTurnCue: () -> Unit,
    onToggleNarrate: () -> Unit,
    onAdvanceIndoorStep: () -> Unit,
    onNextStop: () -> Unit,
    onDetourToRestStop: (RestBreakSuggestion) -> Unit,
    onDismissRestBreak: () -> Unit,
    onExitPocketMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accentColor = if (liveNavState.isWithinArrivalZone) ArcaneEmerald else CyberCyan
    val paceUnitSuffix = stringResource(
        id = if (distanceUnit == DistanceUnit.IMPERIAL) R.string.pocket_walk_pace_unit_mi else R.string.pocket_walk_pace_unit_km
    )
    val paceFormatted = String.format(Locale.US, "%.1f", guideMetrics.paceMinutesPerUnit)
    val turnHeadline = turnCueInstructionText(
        cue = guideMetrics.turnCue,
        distanceText = distanceUnit.formatShort(liveNavState.distanceToTargetMeters)
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("pocket_walk_hud_card"),
        shape = RoundedCornerShape(26.dp),
        color = ObsidianSurface.copy(alpha = 0.96f),
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.8f)),
        shadowElevation = 10.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top bar: Pocket Mode status pill + Auto-Cue toggle + Exit button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(ArcaneEmerald.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Headphones,
                            contentDescription = null,
                            tint = ArcaneEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(id = R.string.pocket_walk_card_title),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = ArcaneEmerald,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(
                                id = if (isSpeaking) R.string.pocket_walk_status_speaking else R.string.pocket_walk_status_ready
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        onClick = onToggleAutoTurnCue,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("pocket_walk_auto_cue_toggle"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isAutoTurnCueEnabled) CyberCyan.copy(alpha = 0.2f) else ElevatedSanctum,
                        border = BorderStroke(
                            1.dp,
                            if (isAutoTurnCueEnabled) CyberCyan.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.18f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isAutoTurnCueEnabled) {
                                    Icons.AutoMirrored.Filled.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Filled.VolumeOff
                                },
                                contentDescription = stringResource(id = R.string.pocket_walk_auto_cue_cd),
                                tint = if (isAutoTurnCueEnabled) CyberCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(
                                    id = if (isAutoTurnCueEnabled) R.string.pocket_walk_auto_cue_on else R.string.pocket_walk_auto_cue_off
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isAutoTurnCueEnabled) CyberCyan else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onExitPocketMode,
                        modifier = Modifier.testTag("pocket_walk_exit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(id = R.string.pocket_walk_cd_exit),
                            tint = Color.White
                        )
                    }
                }
            }

            // Spoken Turn-Cue & Active Waypoint Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ElevatedSanctum,
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                modifier = Modifier.testTag("pocket_walk_turn_cue_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(accentColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = turnCueIcon(guideMetrics.turnCue),
                            contentDescription = turnHeadline,
                            tint = accentColor,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = turnHeadline,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = accentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(
                                id = R.string.pocket_walk_stop_and_name_format,
                                stopNumber,
                                totalStops,
                                landmark.name
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (liveNavState.isWithinArrivalZone) {
                                stringResource(id = R.string.hud_arrived_badge)
                            } else {
                                stringResource(id = R.string.pocket_walk_eta_value_format, guideMetrics.etaMinutes)
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = GuildGold
                        )
                        if (!liveNavState.isWithinArrivalZone) {
                            Text(
                                text = liveNavState.cardinalDirection,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Live ETA, Pace & Walk Session Telemetry Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PocketWalkMetricPill(
                    icon = Icons.Default.Schedule,
                    label = stringResource(id = R.string.pocket_walk_metric_eta_label),
                    value = if (liveNavState.isWithinArrivalZone) {
                        "0m"
                    } else {
                        stringResource(id = R.string.pocket_walk_eta_value_format, guideMetrics.etaMinutes)
                    },
                    accent = GuildGold,
                    modifier = Modifier.weight(1f)
                )
                PocketWalkMetricPill(
                    icon = Icons.Default.Speed,
                    label = stringResource(id = R.string.pocket_walk_metric_pace_label),
                    value = "$paceFormatted $paceUnitSuffix",
                    accent = CyberCyan,
                    modifier = Modifier.weight(1f)
                )
                PocketWalkMetricPill(
                    icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                    label = stringResource(id = R.string.pocket_walk_metric_session_label),
                    value = "${guideMetrics.activeWalkMinutes}m • ${distanceUnit.formatShort(guideMetrics.distanceWalkedMeters)}",
                    accent = ArcaneEmerald,
                    modifier = Modifier.weight(1f)
                )
            }

            // Walk Pace Preset Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pocket_walk_pace_selector"),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                WalkPacePreset.entries.forEach { preset ->
                    val isSelected = preset == pacePreset
                    Surface(
                        onClick = { onSelectPacePreset(preset) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("pocket_walk_pace_${preset.id.lowercase()}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) CyberCyan.copy(alpha = 0.22f) else ElevatedSanctum,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) CyberCyan else Color.White.copy(alpha = 0.14f)
                        )
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = stringResource(id = pacePresetLabelRes(preset)),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) CyberCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Walk Break Reminder Banner (automatic after threshold) OR compact nearby cafe/park detour pill
            val restStop = guideMetrics.restBreakSuggestion
            AnimatedVisibility(
                visible = guideMetrics.isRestBreakRecommended && restStop != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                if (restStop != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = VictorianAmber.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, VictorianAmber.copy(alpha = 0.7f)),
                        modifier = Modifier.testTag("pocket_walk_rest_break_banner")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (restStop.isCafe) Icons.Default.Coffee else Icons.Default.Park,
                                    contentDescription = null,
                                    tint = VictorianAmber,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(id = R.string.pocket_walk_break_title),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = VictorianAmber
                                    )
                                    Text(
                                        text = stringResource(
                                            id = R.string.pocket_walk_break_desc_format,
                                            restStop.landmarkName,
                                            distanceUnit.formatShort(restStop.distanceMeters)
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = onDismissRestBreak,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("pocket_walk_break_dismiss_btn")
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.pocket_walk_break_keep_going),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                                Button(
                                    onClick = { onDetourToRestStop(restStop) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = VictorianAmber,
                                        contentColor = MidnightAbyss
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("pocket_walk_break_detour_btn")
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.pocket_walk_break_detour_btn),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (!guideMetrics.isRestBreakRecommended && restStop != null) {
                Surface(
                    onClick = { onDetourToRestStop(restStop) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("pocket_walk_nearby_rest_chip"),
                    shape = RoundedCornerShape(12.dp),
                    color = ElevatedSanctum,
                    border = BorderStroke(1.dp, VictorianAmber.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (restStop.isCafe) Icons.Default.Coffee else Icons.Default.Park,
                            contentDescription = null,
                            tint = VictorianAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(
                                id = R.string.pocket_walk_nearby_rest_format,
                                restStop.landmarkName,
                                distanceUnit.formatShort(restStop.distanceMeters)
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Primary audio controls: Large Listen/Stop + Spoken Turn Cue
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onToggleNarrate,
                    modifier = Modifier
                        .weight(1.4f)
                        .heightIn(min = 52.dp)
                        .testTag("pocket_walk_narrate_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSpeaking) ArcaneEmerald else GuildGold,
                        contentColor = MidnightAbyss
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            id = if (isSpeaking) R.string.pocket_walk_stop_audio else R.string.pocket_walk_listen_btn
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onSpeakTurnCue,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("pocket_walk_turn_cue_btn"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.75f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.RecordVoiceOver,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = stringResource(id = R.string.pocket_walk_speak_cue_btn),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = CyberCyan,
                        maxLines = 1
                    )
                }
            }

            // Secondary large touch actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!liveNavState.isWithinArrivalZone && liveNavState.signalMode != NavigationSignalMode.LIVE_GPS) {
                    OutlinedButton(
                        onClick = onAdvanceIndoorStep,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("pocket_walk_step_closer_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.65f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(id = R.string.pocket_walk_step_closer),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = CyberCyan,
                            maxLines = 1
                        )
                    }
                }
                if (hasNextStop) {
                    OutlinedButton(
                        onClick = onNextStop,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("pocket_walk_next_stop_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.7f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = null,
                            tint = GuildGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(id = R.string.pocket_walk_next_stop),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = GuildGold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PocketWalkMetricPill(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = ElevatedSanctum,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun turnCueInstructionText(cue: TurnCueDirection, distanceText: String): String = when (cue) {
    TurnCueDirection.ARRIVED -> stringResource(id = R.string.pocket_walk_cue_arrived)
    TurnCueDirection.STRAIGHT -> stringResource(id = R.string.pocket_walk_cue_straight_format, distanceText)
    TurnCueDirection.SLIGHT_RIGHT -> stringResource(id = R.string.pocket_walk_cue_slight_right_format, distanceText)
    TurnCueDirection.TURN_RIGHT -> stringResource(id = R.string.pocket_walk_cue_turn_right_format, distanceText)
    TurnCueDirection.SLIGHT_LEFT -> stringResource(id = R.string.pocket_walk_cue_slight_left_format, distanceText)
    TurnCueDirection.TURN_LEFT -> stringResource(id = R.string.pocket_walk_cue_turn_left_format, distanceText)
    TurnCueDirection.U_TURN -> stringResource(id = R.string.pocket_walk_cue_uturn_format, distanceText)
}

private fun turnCueIcon(cue: TurnCueDirection): ImageVector = when (cue) {
    TurnCueDirection.ARRIVED -> Icons.Default.CheckCircle
    TurnCueDirection.STRAIGHT -> Icons.Default.Straight
    TurnCueDirection.SLIGHT_RIGHT -> Icons.Default.TurnSlightRight
    TurnCueDirection.TURN_RIGHT -> Icons.Default.TurnRight
    TurnCueDirection.SLIGHT_LEFT -> Icons.Default.TurnSlightLeft
    TurnCueDirection.TURN_LEFT -> Icons.Default.TurnLeft
    TurnCueDirection.U_TURN -> Icons.Default.UTurnLeft
}

private fun pacePresetLabelRes(preset: WalkPacePreset): Int = when (preset) {
    WalkPacePreset.STROLL -> R.string.pocket_walk_pace_stroll
    WalkPacePreset.STEADY -> R.string.pocket_walk_pace_steady
    WalkPacePreset.BRISK -> R.string.pocket_walk_pace_brisk
}
