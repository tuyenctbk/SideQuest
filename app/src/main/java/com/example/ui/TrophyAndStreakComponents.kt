package com.example.ui

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.PhotoProofSource
import com.example.model.WalkingStreakEngine
import com.example.model.WalkingStreakState
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElevatedSanctum
import com.example.ui.theme.GuildGold
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.VictorianAmber
import com.example.util.RpgTrophyCardRenderer
import com.example.util.TrophyCardData
import com.example.util.TrophyCardTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoProofPickerSheet(
    landmarkName: String,
    onTakeCameraPhoto: () -> Unit,
    onPickGalleryPhoto: () -> Unit,
    onUsePlaqueFallback: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .padding(bottom = 24.dp)
                .testTag("photo_proof_picker_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(id = R.string.photo_proof_sheet_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = landmarkName,
                        style = MaterialTheme.typography.labelMedium,
                        color = GuildGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_photo_proof_sheet_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(id = R.string.action_close),
                        tint = Color.White
                    )
                }
            }

            Text(
                text = stringResource(id = R.string.photo_proof_sheet_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // 1. Live Camera Photo (+40 Bonus XP)
            PhotoProofOptionRow(
                title = stringResource(id = R.string.photo_proof_camera_title),
                subtitle = stringResource(id = R.string.photo_proof_camera_sub_format, PhotoProofSource.CAMERA.bonusXp),
                accentColor = CyberCyan,
                icon = Icons.Default.CameraAlt,
                tag = "photo_proof_camera_option",
                onClick = {
                    onDismiss()
                    onTakeCameraPhoto()
                }
            )

            // 2. Zero-Permission Photo Picker (+30 Bonus XP)
            PhotoProofOptionRow(
                title = stringResource(id = R.string.photo_proof_gallery_title),
                subtitle = stringResource(id = R.string.photo_proof_gallery_sub_format, PhotoProofSource.GALLERY.bonusXp),
                accentColor = ArcaneEmerald,
                icon = Icons.Default.PhotoLibrary,
                tag = "photo_proof_gallery_option",
                onClick = {
                    onDismiss()
                    onPickGalleryPhoto()
                }
            )

            // 3. Instant Landmark Plaque Fallback (Indoor / Demo)
            PhotoProofOptionRow(
                title = stringResource(id = R.string.photo_proof_plaque_title),
                subtitle = stringResource(id = R.string.photo_proof_plaque_sub),
                accentColor = GuildGold,
                icon = Icons.Default.AutoAwesome,
                tag = "photo_proof_plaque_option",
                onClick = {
                    onDismiss()
                    onUsePlaqueFallback()
                }
            )
        }
    }
}

@Composable
private fun PhotoProofOptionRow(
    title: String,
    subtitle: String,
    accentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .testTag(tag),
        shape = RoundedCornerShape(16.dp),
        color = ElevatedSanctum,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.65f))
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
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor
                )
            }
        }
    }
}

@Composable
fun WalkingStreakHudPill(
    streakState: WalkingStreakState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val active = streakState.currentStreakDays > 0
    val accent = if (streakState.walkedToday) ArcaneEmerald else VictorianAmber
    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag("hud_walking_streak_pill"),
        shape = RoundedCornerShape(24.dp),
        color = ObsidianSurface.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.8f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocalFireDepartment,
                contentDescription = stringResource(id = R.string.streak_sheet_title),
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = if (active) {
                    stringResource(
                        id = R.string.streak_hud_pill_format,
                        streakState.currentStreakDays,
                        streakState.activeXpBonusPercent
                    )
                } else {
                    stringResource(id = R.string.streak_start_pill)
                },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
fun WalkingStreakSummaryCard(
    streakState: WalkingStreakState,
    onOpenDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nextDays = streakState.nextMilestone.daysRequired.coerceAtLeast(1)
    val progress = (streakState.currentStreakDays.toFloat() / nextDays.toFloat()).coerceIn(0f, 1f)

    Card(
        onClick = onOpenDetails,
        modifier = modifier
            .fillMaxWidth()
            .testTag("journal_walking_streak_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.dp, VictorianAmber.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = VictorianAmber,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = stringResource(id = R.string.streak_sheet_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ArcaneEmerald.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, ArcaneEmerald)
                ) {
                    Text(
                        text = stringResource(id = R.string.streak_xp_boost_format, streakState.activeXpBonusPercent),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ArcaneEmerald,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        id = R.string.streak_days_best_format,
                        streakState.currentStreakDays,
                        streakState.longestStreakDays
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = GuildGold
                )
                SevenDayStreakDots(recentSevenDaysActive = streakState.recentSevenDaysActive)
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50)),
                color = VictorianAmber,
                trackColor = MidnightAbyss
            )

            Text(
                text = stringResource(
                    id = R.string.streak_next_milestone_format,
                    streakState.nextMilestone.daysRequired,
                    streakState.nextMilestone.rewardRelicName ?: stringResource(id = R.string.streak_xp_boost_format, streakState.nextMilestone.bonusXpPercent)
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SevenDayStreakDots(recentSevenDaysActive: List<Boolean>) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        val flags = if (recentSevenDaysActive.size == 7) recentSevenDaysActive else List(7) { false }
        flags.forEach { active ->
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(if (active) ArcaneEmerald else SlateCardSurface)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalkingStreakModalSheet(
    streakState: WalkingStreakState,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 28.dp)
                .testTag("walking_streak_modal_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = VictorianAmber,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = stringResource(id = R.string.streak_sheet_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(id = R.string.action_close),
                        tint = Color.White
                    )
                }
            }

            // Hero Streak Summary Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = ElevatedSanctum,
                border = BorderStroke(1.dp, VictorianAmber.copy(alpha = 0.65f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(
                                    id = R.string.streak_days_best_format,
                                    streakState.currentStreakDays,
                                    streakState.longestStreakDays
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = GuildGold
                            )
                            Text(
                                text = stringResource(
                                    id = if (streakState.walkedToday) R.string.streak_today_secured else R.string.streak_today_pending
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (streakState.walkedToday) ArcaneEmerald else CyberCyan
                            )
                        }
                        SevenDayStreakDots(recentSevenDaysActive = streakState.recentSevenDaysActive)
                    }
                    Text(
                        text = stringResource(id = R.string.streak_xp_boost_format, streakState.activeXpBonusPercent),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = ArcaneEmerald
                    )
                }
            }

            Text(
                text = stringResource(id = R.string.streak_milestones_header),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = CyberCyan
            )

            WalkingStreakEngine.MILESTONES.forEach { milestone ->
                val unlocked = streakState.currentStreakDays >= milestone.daysRequired ||
                    milestone.daysRequired in streakState.claimedMilestoneDays
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = if (unlocked) ArcaneEmerald.copy(alpha = 0.12f) else ElevatedSanctum,
                    border = BorderStroke(
                        1.dp,
                        if (unlocked) ArcaneEmerald else SlateCardSurface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(
                                    id = R.string.streak_milestone_row_title_format,
                                    milestone.daysRequired,
                                    milestone.bonusXpPercent
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (unlocked) ArcaneEmerald else Color.White
                            )
                            if (milestone.rewardRelicName != null) {
                                Text(
                                    text = stringResource(
                                        id = R.string.streak_milestone_relic_format,
                                        milestone.rewardRelicName,
                                        milestone.rewardRarity
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GuildGold
                                )
                            }
                        }
                        if (unlocked) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = ArcaneEmerald,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrophyCardPreviewDialog(
    cardData: TrophyCardData,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedTheme by remember { mutableStateOf(TrophyCardTheme.OBSIDIAN_GUILD) }
    val cardStrings = com.example.util.TrophyCardStrings(
        headerTitle = stringResource(id = R.string.trophy_card_header),
        footerSubtitle = stringResource(id = R.string.trophy_card_footer),
        defaultAdventurer = stringResource(id = R.string.default_adventurer_name),
        expeditionBadge = stringResource(id = R.string.trophy_card_expedition_badge),
        monthlyRecapBadge = stringResource(id = R.string.trophy_card_monthly_badge),
        pathBadgeFormat = stringResource(id = R.string.trophy_card_path_badge_format),
        distanceLabel = stringResource(id = R.string.trophy_card_stat_distance),
        xpEarnedLabel = stringResource(id = R.string.trophy_card_stat_xp),
        waypointsLabel = stringResource(id = R.string.trophy_card_stat_waypoints),
        exploredTrailHeader = stringResource(id = R.string.trophy_card_explored_trail),
        monthlyRecapHeader = stringResource(id = R.string.trophy_card_monthly_header),
        topSectorFormat = stringResource(id = R.string.trophy_card_top_sector_format),
        monthlyHighlightsHeader = stringResource(id = R.string.trophy_card_highlights_header),
        streakBadgeFormat = stringResource(id = R.string.trophy_card_streak_badge_format),
        distanceWalkedLabel = stringResource(id = R.string.trophy_card_stat_dist_walked),
        totalXpEarnedLabel = stringResource(id = R.string.trophy_card_stat_total_xp),
        questsCompletedLabel = stringResource(id = R.string.trophy_card_stat_quests),
        stopsRegionsLabel = stringResource(id = R.string.trophy_card_stat_stops_regions),
        fallbackExpeditionTitle = stringResource(id = R.string.trophy_card_fallback_title)
    )
    val renderedBitmap: Bitmap = remember(cardData, selectedTheme, cardStrings) {
        RpgTrophyCardRenderer.renderCardBitmap(cardData, selectedTheme, cardStrings)
    }

    val shareStem = when (cardData) {
        is TrophyCardData.ArtifactCard -> cardData.name
        is TrophyCardData.ExpeditionCard -> cardData.title
        is TrophyCardData.MonthlyRecapCard -> "sidequest_${cardData.monthLabel}"
    }
    val shareCaption = when (cardData) {
        is TrophyCardData.ArtifactCard -> stringResource(
            id = R.string.trophy_share_artifact_caption_format,
            cardData.name,
            cardData.landmarkName
        )
        is TrophyCardData.ExpeditionCard -> stringResource(
            id = R.string.trophy_share_expedition_caption_format,
            cardData.title,
            cardData.regionName,
            cardData.xpEarned
        )
        is TrophyCardData.MonthlyRecapCard -> stringResource(
            id = R.string.trophy_share_monthly_caption_format,
            cardData.monthLabel,
            cardData.distanceFormatted,
            cardData.walksCompleted,
            cardData.totalXpEarned
        )
    }
    val chooserTitle = stringResource(id = R.string.trophy_share_chooser_title)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .testTag("trophy_card_preview_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = ObsidianSurface,
            border = BorderStroke(1.25.dp, GuildGold.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Style,
                            contentDescription = null,
                            tint = GuildGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = stringResource(id = R.string.trophy_card_dialog_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_trophy_card_dialog_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(id = R.string.action_close),
                            tint = Color.White
                        )
                    }
                }

                // Frame Style Selector Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TrophyCardTheme.entries.forEach { themeOption ->
                        val labelRes = when (themeOption) {
                            TrophyCardTheme.OBSIDIAN_GUILD -> R.string.trophy_theme_obsidian
                            TrophyCardTheme.ROYAL_GOLD -> R.string.trophy_theme_royal_gold
                            TrophyCardTheme.CYBER_NEON -> R.string.trophy_theme_cyber_neon
                        }
                        FilterChip(
                            selected = selectedTheme == themeOption,
                            onClick = { selectedTheme = themeOption },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("trophy_theme_${themeOption.id.lowercase()}"),
                            label = {
                                Text(
                                    text = stringResource(id = labelRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GuildGold.copy(alpha = 0.22f),
                                selectedLabelColor = GuildGold
                            )
                        )
                    }
                }

                // Live Rendered Portrait Trophy Card Preview
                Image(
                    bitmap = renderedBitmap.asImageBitmap(),
                    contentDescription = stringResource(id = R.string.trophy_card_dialog_title),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .aspectRatio(3f / 4f)
                        .clip(RoundedCornerShape(18.dp))
                )

                Button(
                    onClick = {
                        RpgTrophyCardRenderer.saveAndShareCard(
                            context = context,
                            bitmap = renderedBitmap,
                            fileStem = shareStem,
                            shareCaption = shareCaption,
                            chooserTitle = chooserTitle
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("share_trophy_card_image_button"),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GuildGold,
                        contentColor = MidnightAbyss
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(id = R.string.trophy_share_card_btn),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
