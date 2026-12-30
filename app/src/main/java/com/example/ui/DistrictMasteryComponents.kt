package com.example.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DistanceUnit
import com.example.model.DistrictMasteryRecord
import com.example.model.DistrictMasterySnapshot
import com.example.model.DistrictRank
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElevatedSanctum
import com.example.ui.theme.GuildGold
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.VictorianAmber

@Composable
fun DistrictMasteryMapBadgePill(
    district: DistrictMasteryRecord,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rankTint = districtRankColor(district.rank)
    val badgeCd = stringResource(
        id = R.string.district_map_badge_cd_format,
        district.displayName,
        district.exploredPercent
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 48.dp)
            .semantics { contentDescription = badgeCd }
            .testTag("map_district_mastery_badge"),
        shape = RoundedCornerShape(24.dp),
        color = ObsidianSurface.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, rankTint.copy(alpha = 0.72f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = null,
                tint = rankTint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = stringResource(
                    id = R.string.district_map_badge_format,
                    district.displayName,
                    district.exploredPercent
                ),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = rankTint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 148.dp)
            )
        }
    }
}

fun LazyListScope.districtMasteryTerritoryItems(
    snapshot: DistrictMasterySnapshot,
    distanceUnit: DistanceUnit
) {
    item(key = "territory_active_hero") {
        ActiveDistrictMasteryHeroCard(
            record = snapshot.activeDistrict,
            totalDistricts = snapshot.totalDistrictsDiscovered,
            championCount = snapshot.championDistrictsCount,
            distanceUnit = distanceUnit
        )
    }

    item(key = "territory_rank_ladder") {
        DistrictRankPerkLadderCard(activeRank = snapshot.activeDistrict.rank)
    }

    item(key = "territory_all_header") {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.district_all_header),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(
                    id = R.string.district_all_count_format,
                    snapshot.totalDistrictsDiscovered
                ),
                style = MaterialTheme.typography.labelSmall,
                color = CyberCyan,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    items(
        items = snapshot.allDistricts,
        key = { "district_item_${it.districtKey}" }
    ) { district ->
        DiscoveredDistrictRowCard(
            record = district,
            distanceUnit = distanceUnit
        )
    }
}

@Composable
private fun ActiveDistrictMasteryHeroCard(
    record: DistrictMasteryRecord,
    totalDistricts: Int,
    championCount: Int,
    distanceUnit: DistanceUnit
) {
    val rankTint = districtRankColor(record.rank)
    val animatedPercent by animateFloatAsState(
        targetValue = (record.exploredPercent / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 650),
        label = "district_explored_arc"
    )
    val animatedMilestone by animateFloatAsState(
        targetValue = record.milestoneProgressFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 600),
        label = "district_milestone_bar"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_district_mastery_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ElevatedSanctum),
        border = BorderStroke(1.5.dp, rankTint.copy(alpha = 0.65f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            rankTint.copy(alpha = 0.14f),
                            ElevatedSanctum
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Radial Exploration Gauge
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .testTag("district_exploration_gauge"),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(84.dp)) {
                            drawArc(
                                color = MidnightAbyss,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = rankTint,
                                startAngle = -90f,
                                sweepAngle = 360f * animatedPercent,
                                useCenter = false,
                                style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${record.exploredPercent}%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = rankTint
                            )
                            Text(
                                text = stringResource(id = R.string.district_explored_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.district_active_label),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = CyberCyan
                        )
                        Text(
                            text = record.displayName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = rankTint.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, rankTint.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = stringResource(id = districtRankTitleRes(record.rank)),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = rankTint,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            if (record.rank.xpBonusPercent > 0) {
                                Text(
                                    text = stringResource(
                                        id = R.string.district_perk_xp_format,
                                        record.rank.xpBonusPercent
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = GuildGold
                                )
                            }
                        }
                    }
                }

                // Dynamic Milestone Progress Bar to Next District Rank
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val next = record.nextRank
                        Text(
                            text = if (next != null) {
                                stringResource(
                                    id = R.string.district_milestone_to_next_format,
                                    record.percentToNextRank,
                                    stringResource(id = districtRankTitleRes(next))
                                )
                            } else {
                                stringResource(id = R.string.district_milestone_max_reached)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (record.nextRank != null) {
                            Text(
                                text = stringResource(
                                    id = R.string.district_perk_xp_format,
                                    record.nextRank.xpBonusPercent
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = GuildGold
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { animatedMilestone },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                            .testTag("district_milestone_progress_bar"),
                        color = rankTint,
                        trackColor = MidnightAbyss
                    )
                }

                // Compact District Stats Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DistrictStatTile(
                        icon = Icons.Default.Place,
                        value = "${record.stopsCleared}",
                        label = stringResource(id = R.string.district_stat_stops),
                        accent = ArcaneEmerald,
                        modifier = Modifier.weight(1f)
                    )
                    DistrictStatTile(
                        icon = Icons.Default.WorkspacePremium,
                        value = "${record.artifactsFound}",
                        label = stringResource(id = R.string.district_stat_relics),
                        accent = GuildGold,
                        modifier = Modifier.weight(1f)
                    )
                    DistrictStatTile(
                        icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                        value = distanceUnit.formatCompact(record.distanceMeters.toInt()),
                        label = stringResource(id = R.string.district_stat_distance),
                        accent = CyberCyan,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Summary footer strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Map,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = stringResource(id = R.string.district_summary_discovered_format, totalDistricts),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = GuildGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = stringResource(id = R.string.district_summary_champions_format, championCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = GuildGold,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DistrictRankPerkLadderCard(activeRank: DistrictRank) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("district_rank_ladder_card"),
        shape = RoundedCornerShape(16.dp),
        color = ElevatedSanctum,
        border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(id = R.string.district_ladder_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = GuildGold
            )

            DistrictRank.entries.forEach { tier ->
                val isCurrent = tier == activeRank
                val isUnlocked = activeRank.ordinal >= tier.ordinal
                val tint = districtRankColor(tier)

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isCurrent) tint.copy(alpha = 0.16f) else MidnightAbyss.copy(alpha = 0.55f),
                    border = BorderStroke(
                        width = if (isCurrent) 1.dp else 0.5.dp,
                        color = if (isCurrent) tint else Color.White.copy(alpha = 0.08f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isUnlocked) Icons.Default.CheckCircle else Icons.Default.Shield,
                                contentDescription = null,
                                tint = if (isUnlocked) tint else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(id = districtRankTitleRes(tier)),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = if (tier.xpBonusPercent > 0) {
                                "${tier.minPercent}% • +${tier.xpBonusPercent}% XP"
                            } else {
                                "${tier.minPercent}%"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isUnlocked) tint else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoveredDistrictRowCard(
    record: DistrictMasteryRecord,
    distanceUnit: DistanceUnit
) {
    val rankTint = districtRankColor(record.rank)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("district_card_${record.districtKey}"),
        shape = RoundedCornerShape(14.dp),
        color = ElevatedSanctum,
        border = BorderStroke(
            width = if (record.isActiveDistrict) 1.5.dp else 1.dp,
            color = if (record.isActiveDistrict) rankTint.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.12f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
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
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(rankTint.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (record.isActiveDistrict) Icons.Default.Explore else Icons.Default.Shield,
                            contentDescription = null,
                            tint = rankTint,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Column {
                        Text(
                            text = record.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(
                                id = R.string.district_row_meta_format,
                                stringResource(id = districtRankTitleRes(record.rank)),
                                record.stopsCleared,
                                distanceUnit.formatCompact(record.distanceMeters.toInt())
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = "${record.exploredPercent}%",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = rankTint
                )
            }

            LinearProgressIndicator(
                progress = { record.milestoneProgressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = rankTint,
                trackColor = MidnightAbyss
            )
        }
    }
}

@Composable
private fun DistrictStatTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MidnightAbyss.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

private fun districtRankColor(rank: DistrictRank): Color = when (rank) {
    DistrictRank.OUTSIDER -> CyberCyan
    DistrictRank.VISITOR -> ArcaneEmerald
    DistrictRank.SCOUT -> CyberCyan
    DistrictRank.WARDEN -> VictorianAmber
    DistrictRank.CHAMPION -> GuildGold
}

private fun districtRankTitleRes(rank: DistrictRank): Int = when (rank) {
    DistrictRank.OUTSIDER -> R.string.district_rank_outsider
    DistrictRank.VISITOR -> R.string.district_rank_visitor
    DistrictRank.SCOUT -> R.string.district_rank_scout
    DistrictRank.WARDEN -> R.string.district_rank_warden
    DistrictRank.CHAMPION -> R.string.district_rank_champion
}
