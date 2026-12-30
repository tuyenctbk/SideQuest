package com.example.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DistanceUnit
import com.example.model.MonthlyWalkingRecap
import com.example.model.SavedWalkPlan
import com.example.model.WalkDurationPreset
import com.example.model.WalkPace
import com.example.model.WalkThemePreset
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElevatedSanctum
import com.example.ui.theme.GuildGold
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.VictorianAmber

@Composable
fun JournalSectionTabBar(
    selectedTab: Int,
    chroniclesCount: Int,
    savedWalksCount: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("journal_section_tab_bar"),
        shape = RoundedCornerShape(18.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, SlateCardSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            JournalSectionTabPill(
                label = stringResource(id = R.string.journal_tab_chronicles),
                countBadge = if (chroniclesCount > 0) "$chroniclesCount" else null,
                icon = Icons.Default.HistoryEdu,
                selected = selectedTab == 0,
                accentColor = GuildGold,
                onClick = { onSelectTab(0) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("journal_tab_chronicles")
            )
            JournalSectionTabPill(
                label = stringResource(id = R.string.journal_tab_goals_stats),
                countBadge = null,
                icon = Icons.Default.EmojiEvents,
                selected = selectedTab == 1,
                accentColor = ArcaneEmerald,
                onClick = { onSelectTab(1) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("journal_tab_goals_stats")
            )
            JournalSectionTabPill(
                label = stringResource(id = R.string.journal_tab_saved_walks),
                countBadge = if (savedWalksCount > 0) "$savedWalksCount" else null,
                icon = Icons.Default.BookmarkAdded,
                selected = selectedTab == 2,
                accentColor = CyberCyan,
                onClick = { onSelectTab(2) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("journal_tab_saved_walks")
            )
        }
    }
}

@Composable
private fun JournalSectionTabPill(
    label: String,
    countBadge: String?,
    icon: ImageVector,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accentColor.copy(alpha = 0.2f) else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, accentColor.copy(alpha = 0.75f)) else null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (countBadge != null) {
                Spacer(modifier = Modifier.width(4.dp))
                Surface(
                    shape = CircleShape,
                    color = if (selected) accentColor else SlateCardSurface
                ) {
                    Text(
                        text = countBadge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) MidnightAbyss else Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MonthlyWalkingRecapCard(
    recap: MonthlyWalkingRecap,
    distanceUnit: DistanceUnit,
    onOpenTrophyCard: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("journal_monthly_recap_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top decorative gradient strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(GuildGold, CyberCyan, ArcaneEmerald)
                        )
                    )
            )

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(GuildGold.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = GuildGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(id = R.string.journal_monthly_recap_kicker),
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = recap.monthLabel,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!recap.isCurrentMonthFiltered && recap.walksCompleted > 0) {
                                Text(
                                    text = stringResource(id = R.string.journal_monthly_recap_all_time_note),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (recap.dominantTrait != null) {
                        StoryTraitPill(trait = recap.dominantTrait)
                    }
                }

                // 2x2 Visual Stat Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MonthlyRecapStatTile(
                        value = "${recap.walksCompleted}",
                        label = stringResource(id = R.string.journal_monthly_stat_walks),
                        accent = ArcaneEmerald,
                        modifier = Modifier.weight(1f)
                    )
                    MonthlyRecapStatTile(
                        value = distanceUnit.formatCompact(recap.totalDistanceMeters),
                        label = stringResource(id = R.string.journal_monthly_stat_distance),
                        accent = CyberCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MonthlyRecapStatTile(
                        value = "+${recap.totalXpEarned}",
                        label = stringResource(id = R.string.journal_monthly_stat_xp),
                        accent = GuildGold,
                        modifier = Modifier.weight(1f)
                    )
                    MonthlyRecapStatTile(
                        value = "${recap.stopsCleared}",
                        label = stringResource(id = R.string.journal_monthly_stat_stops),
                        accent = VictorianAmber,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Top Sector + Highlights Strip
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = ElevatedSanctum,
                    border = BorderStroke(1.dp, SlateCardSurface)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = CyberCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(
                                    id = R.string.journal_monthly_top_sector_format,
                                    recap.topRegion
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (recap.highlights.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                recap.highlights.forEach { questTitle ->
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = GuildGold.copy(alpha = 0.14f),
                                        border = BorderStroke(0.75.dp, GuildGold.copy(alpha = 0.45f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AutoAwesome,
                                                contentDescription = null,
                                                tint = GuildGold,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = questTitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = GuildGold,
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

                // Share Monthly Trophy Card CTA
                Button(
                    onClick = onOpenTrophyCard,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GuildGold,
                        contentColor = MidnightAbyss
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("journal_monthly_recap_trophy_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Style,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(id = R.string.journal_monthly_recap_share_btn),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthlyRecapStatTile(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MidnightAbyss.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = accent,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SavedWalkMemoryCard(
    plan: SavedWalkPlan,
    distanceUnit: DistanceUnit,
    onReplayWalk: () -> Unit,
    onDeleteWalk: () -> Unit,
    modifier: Modifier = Modifier
) {
    val themeColor = savedWalkThemeColor(plan.theme)
    val themeIcon = savedWalkThemeIcon(plan.theme)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("journal_saved_walk_card_${plan.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.dp, themeColor.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Visual memory banner accent
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(themeColor, themeColor.copy(alpha = 0.25f))
                        )
                    )
            )

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Top Row: Theme badge + Pace/Duration + XP
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f, fill = false),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = themeColor.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, themeColor.copy(alpha = 0.65f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = themeIcon,
                                    contentDescription = null,
                                    tint = themeColor,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = stringResource(id = savedWalkThemeTitleRes(plan.theme)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = themeColor,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ElevatedSanctum,
                            border = BorderStroke(1.dp, SlateCardSurface)
                        ) {
                            Text(
                                text = stringResource(id = savedWalkPaceTitleRes(plan.pace)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(id = R.string.journal_xp_badge_format, plan.totalEstimatedXp.toLong()),
                        style = MaterialTheme.typography.labelLarge,
                        color = GuildGold,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Walk Title + Region
                Text(
                    text = plan.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = plan.regionName.ifBlank { stringResource(id = R.string.journal_local_sector) },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Metrics strip
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = ElevatedSanctum,
                    border = BorderStroke(1.dp, SlateCardSurface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                                contentDescription = null,
                                tint = ArcaneEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = distanceUnit.formatCompact(plan.totalDistanceMeters.toLong()),
                                style = MaterialTheme.typography.labelMedium,
                                color = ArcaneEmerald,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = CyberCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(id = savedWalkDurationLabelRes(plan.duration)),
                                style = MaterialTheme.typography.labelMedium,
                                color = CyberCyan,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Route,
                                contentDescription = null,
                                tint = GuildGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(
                                    id = R.string.journal_saved_stops_format,
                                    plan.stopsCount
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = GuildGold,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Action bar: Replay + Delete
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onReplayWalk,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = themeColor,
                            contentColor = MidnightAbyss
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("journal_saved_walk_replay_${plan.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(id = R.string.journal_saved_replay_btn),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = onDeleteWalk,
                        modifier = Modifier.testTag("journal_saved_walk_delete_${plan.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = stringResource(id = R.string.journal_saved_delete_cd),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SavedWalksEmptyCard(
    onOpenWalkPlanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("journal_saved_walks_empty_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.dp, SlateCardSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(CyberCyan.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Route,
                    contentDescription = null,
                    tint = CyberCyan,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = stringResource(id = R.string.journal_saved_empty_title),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(id = R.string.journal_saved_empty_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onOpenWalkPlanner,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberCyan,
                    contentColor = MidnightAbyss
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("journal_saved_walks_plan_cta")
            ) {
                Icon(
                    imageVector = Icons.Default.Route,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(id = R.string.walk_planner_journal_btn),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun savedWalkThemeIcon(theme: WalkThemePreset): ImageVector = when (theme) {
    WalkThemePreset.HERITAGE -> Icons.Default.AccountBalance
    WalkThemePreset.CAFE_CRAWL -> Icons.Default.LocalCafe
    WalkThemePreset.NATURE_ESCAPE -> Icons.Default.Park
    WalkThemePreset.MYSTERY_TRAIL -> Icons.Default.Search
}

private fun savedWalkThemeColor(theme: WalkThemePreset): Color = when (theme) {
    WalkThemePreset.HERITAGE -> VictorianAmber
    WalkThemePreset.CAFE_CRAWL -> GuildGold
    WalkThemePreset.NATURE_ESCAPE -> ArcaneEmerald
    WalkThemePreset.MYSTERY_TRAIL -> CyberCyan
}

@StringRes
private fun savedWalkThemeTitleRes(theme: WalkThemePreset): Int = when (theme) {
    WalkThemePreset.HERITAGE -> R.string.walk_theme_heritage
    WalkThemePreset.CAFE_CRAWL -> R.string.walk_theme_cafe
    WalkThemePreset.NATURE_ESCAPE -> R.string.walk_theme_nature
    WalkThemePreset.MYSTERY_TRAIL -> R.string.walk_theme_mystery
}

@StringRes
private fun savedWalkPaceTitleRes(pace: WalkPace): Int = when (pace) {
    WalkPace.LEISURELY -> R.string.walk_planner_pace_leisurely
    WalkPace.STEADY -> R.string.walk_planner_pace_steady
    WalkPace.BRISK -> R.string.walk_planner_pace_brisk
}

@StringRes
private fun savedWalkDurationLabelRes(duration: WalkDurationPreset): Int = when (duration) {
    WalkDurationPreset.QUICK_15 -> R.string.walk_planner_dur_15
    WalkDurationPreset.EXPLORER_30 -> R.string.walk_planner_dur_30
    WalkDurationPreset.GRAND_60 -> R.string.walk_planner_dur_60
}
