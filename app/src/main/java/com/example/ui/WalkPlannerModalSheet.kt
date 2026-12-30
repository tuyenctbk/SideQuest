package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.example.model.CharacterStyle
import com.example.model.CustomWalkPlan
import com.example.model.DistanceUnit
import com.example.model.RealLandmark
import com.example.model.SavedWalkPlan
import com.example.model.WalkDurationPreset
import com.example.model.WalkPace
import com.example.model.WalkPlannerEngine
import com.example.model.WalkThemePreset
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElevatedSanctum
import com.example.ui.theme.GuildGold
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.VictorianAmber

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WalkPlannerModalSheet(
    regionName: String,
    baseLatitude: Double,
    baseLongitude: Double,
    style: CharacterStyle,
    availableLandmarks: List<RealLandmark>,
    distanceUnit: DistanceUnit,
    savedPlans: List<SavedWalkPlan> = emptyList(),
    onSavePlan: (CustomWalkPlan) -> Unit = {},
    onDeleteSavedPlan: (String) -> Unit = {},
    onStartPlannedWalk: (CustomWalkPlan) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedDuration by rememberSaveable { mutableStateOf(WalkDurationPreset.EXPLORER_30) }
    var selectedTheme by rememberSaveable { mutableStateOf(WalkThemePreset.HERITAGE) }
    var selectedPace by rememberSaveable { mutableStateOf(WalkPace.STEADY) }
    var customTitle by rememberSaveable { mutableStateOf("") }

    val planPreview = remember(
        selectedDuration,
        selectedTheme,
        selectedPace,
        style,
        regionName,
        baseLatitude,
        baseLongitude,
        availableLandmarks,
        customTitle
    ) {
        WalkPlannerEngine.buildCustomPlan(
            duration = selectedDuration,
            theme = selectedTheme,
            pace = selectedPace,
            style = style,
            regionName = regionName,
            baseLatitude = baseLatitude,
            baseLongitude = baseLongitude,
            availableLandmarks = availableLandmarks,
            customTitle = customTitle
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = Modifier.testTag("walk_planner_modal_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(GuildGold.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Route,
                            contentDescription = null,
                            tint = GuildGold,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(id = R.string.walk_planner_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = stringResource(id = R.string.walk_planner_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("walk_planner_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(id = R.string.action_close),
                        tint = Color.White
                    )
                }
            }

            // Saved Favorite Walks (Replay or Delete)
            if (savedPlans.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = GuildGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(id = R.string.walk_planner_saved_section_label, savedPlans.size),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = GuildGold
                        )
                    }
                    savedPlans.take(4).forEach { saved ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("saved_walk_card_${saved.id}"),
                            shape = RoundedCornerShape(14.dp),
                            color = ElevatedSanctum,
                            border = BorderStroke(1.dp, walkThemeColor(saved.theme).copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = saved.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${distanceUnit.formatCompact(saved.totalDistanceMeters)} • ${saved.duration.minutes}m • +${saved.totalEstimatedXp} XP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val replayPlan = saved.toCustomPlan(
                                            style = style,
                                            baseLatitude = baseLatitude,
                                            baseLongitude = baseLongitude,
                                            availableLandmarks = availableLandmarks
                                        )
                                        onStartPlannedWalk(replayPlan)
                                        onDismiss()
                                    },
                                    modifier = Modifier.testTag("replay_saved_walk_${saved.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = stringResource(id = R.string.walk_planner_cd_replay_saved),
                                        tint = ArcaneEmerald
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteSavedPlan(saved.id) },
                                    modifier = Modifier.testTag("delete_saved_walk_${saved.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = stringResource(id = R.string.walk_planner_cd_delete_saved),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Duration Presets (15 / 30 / 60 min)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(id = R.string.walk_planner_duration_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = GuildGold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WalkDurationPreset.entries.forEach { preset ->
                        val isSelected = preset == selectedDuration
                        val titleRes = when (preset) {
                            WalkDurationPreset.QUICK_15 -> R.string.walk_planner_dur_15
                            WalkDurationPreset.EXPLORER_30 -> R.string.walk_planner_dur_30
                            WalkDurationPreset.GRAND_60 -> R.string.walk_planner_dur_60
                        }
                        val descRes = when (preset) {
                            WalkDurationPreset.QUICK_15 -> R.string.walk_planner_dur_15_stops
                            WalkDurationPreset.EXPLORER_30 -> R.string.walk_planner_dur_30_stops
                            WalkDurationPreset.GRAND_60 -> R.string.walk_planner_dur_60_stops
                        }
                        Surface(
                            onClick = { selectedDuration = preset },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 60.dp)
                                .testTag("walk_duration_${preset.minutes}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) GuildGold.copy(alpha = 0.22f) else ElevatedSanctum,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) GuildGold else Color.White.copy(alpha = 0.14f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = stringResource(id = titleRes),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) GuildGold else Color.White
                                )
                                Text(
                                    text = stringResource(id = descRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Theme Presets
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(id = R.string.walk_planner_theme_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = CyberCyan
                )
                val themeRows = WalkThemePreset.entries.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    themeRows.forEach { rowThemes ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowThemes.forEach { theme ->
                                val isSelected = theme == selectedTheme
                                val themeColor = walkThemeColor(theme)
                                Surface(
                                    onClick = { selectedTheme = theme },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 58.dp)
                                        .testTag("walk_theme_${theme.id}"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) themeColor.copy(alpha = 0.2f) else ElevatedSanctum,
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) themeColor else Color.White.copy(alpha = 0.14f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = walkThemeIcon(theme),
                                            contentDescription = null,
                                            tint = if (isSelected) themeColor else Color.White.copy(alpha = 0.78f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column {
                                            Text(
                                                text = stringResource(id = walkThemeTitleRes(theme)),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) themeColor else Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = stringResource(id = walkThemeDescRes(theme)),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Pace selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(id = R.string.walk_planner_pace_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = ArcaneEmerald
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WalkPace.entries.forEach { pace ->
                        val isSelected = pace == selectedPace
                        val paceRes = when (pace) {
                            WalkPace.LEISURELY -> R.string.walk_planner_pace_leisurely
                            WalkPace.STEADY -> R.string.walk_planner_pace_steady
                            WalkPace.BRISK -> R.string.walk_planner_pace_brisk
                        }
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedPace = pace },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Speed,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(id = paceRes),
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ArcaneEmerald.copy(alpha = 0.22f),
                                selectedLabelColor = ArcaneEmerald,
                                selectedLeadingIconColor = ArcaneEmerald
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("walk_pace_${pace.id}")
                        )
                    }
                }
            }

            // Optional custom expedition name
            OutlinedTextField(
                value = customTitle,
                onValueChange = { customTitle = it.take(64) },
                label = { Text(stringResource(id = R.string.walk_planner_custom_title_hint)) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("walk_planner_title_input")
            )

            // Live Route Preview Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MidnightAbyss,
                border = BorderStroke(1.dp, walkThemeColor(selectedTheme).copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val isAlreadySaved = savedPlans.any {
                        it.title.equals(planPreview.title, ignoreCase = true)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = planPreview.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { onSavePlan(planPreview) },
                            modifier = Modifier.testTag("walk_planner_save_favorite_button")
                        ) {
                            Icon(
                                imageVector = if (isAlreadySaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = stringResource(id = R.string.walk_planner_cd_save_favorite),
                                tint = if (isAlreadySaved) GuildGold else Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        PlanMetricChip(
                            icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                            text = distanceUnit.formatShort(planPreview.totalDistanceMeters),
                            tint = CyberCyan
                        )
                        PlanMetricChip(
                            icon = Icons.Default.Schedule,
                            text = stringResource(id = R.string.walk_planner_est_min_format, planPreview.estimatedMinutes),
                            tint = ArcaneEmerald
                        )
                        PlanMetricChip(
                            icon = Icons.Default.Star,
                            text = "+${planPreview.totalEstimatedXp} XP",
                            tint = GuildGold
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(id = R.string.walk_planner_stops_preview_label, planPreview.stops.size),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        planPreview.stops.take(4).forEachIndexed { idx, stop ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${idx + 1}.",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = GuildGold
                                )
                                Text(
                                    text = stop.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = distanceUnit.formatCompact(stop.distanceMeters),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan
                                )
                            }
                        }
                        if (planPreview.stops.size > 4) {
                            Text(
                                text = stringResource(
                                    id = R.string.walk_planner_more_stops_format,
                                    planPreview.stops.size - 4
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Primary Action
            Button(
                onClick = {
                    onStartPlannedWalk(planPreview)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("walk_planner_start_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GuildGold,
                    contentColor = MidnightAbyss
                ),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Explore,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(id = R.string.walk_planner_start_btn),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun PlanMetricChip(
    icon: ImageVector,
    text: String,
    tint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = tint
        )
    }
}

private fun walkThemeIcon(theme: WalkThemePreset): ImageVector = when (theme) {
    WalkThemePreset.HERITAGE -> Icons.Default.AccountBalance
    WalkThemePreset.CAFE_CRAWL -> Icons.Default.LocalCafe
    WalkThemePreset.NATURE_ESCAPE -> Icons.Default.Park
    WalkThemePreset.MYSTERY_TRAIL -> Icons.Default.Search
}

private fun walkThemeColor(theme: WalkThemePreset): Color = when (theme) {
    WalkThemePreset.HERITAGE -> VictorianAmber
    WalkThemePreset.CAFE_CRAWL -> GuildGold
    WalkThemePreset.NATURE_ESCAPE -> ArcaneEmerald
    WalkThemePreset.MYSTERY_TRAIL -> CyberCyan
}

private fun walkThemeTitleRes(theme: WalkThemePreset): Int = when (theme) {
    WalkThemePreset.HERITAGE -> R.string.walk_theme_heritage
    WalkThemePreset.CAFE_CRAWL -> R.string.walk_theme_cafe
    WalkThemePreset.NATURE_ESCAPE -> R.string.walk_theme_nature
    WalkThemePreset.MYSTERY_TRAIL -> R.string.walk_theme_mystery
}

private fun walkThemeDescRes(theme: WalkThemePreset): Int = when (theme) {
    WalkThemePreset.HERITAGE -> R.string.walk_theme_heritage_desc
    WalkThemePreset.CAFE_CRAWL -> R.string.walk_theme_cafe_desc
    WalkThemePreset.NATURE_ESCAPE -> R.string.walk_theme_nature_desc
    WalkThemePreset.MYSTERY_TRAIL -> R.string.walk_theme_mystery_desc
}
