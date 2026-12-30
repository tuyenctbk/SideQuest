package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Museum
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.ShareLocation
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DailyBountiesEngine
import com.example.model.DailyBountiesState
import com.example.model.DailyBountyChallenge
import com.example.model.DailyBountyKind
import com.example.model.DistanceUnit
import com.example.model.LandmarkCategory
import com.example.model.RealLandmark
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElevatedSanctum
import com.example.ui.theme.GuildGold
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.VictorianAmber

@Composable
fun DailyBountiesCard(
    state: DailyBountiesState,
    streakDays: Int,
    distanceUnit: DistanceUnit,
    onClaimChallenge: (String) -> Unit,
    onClaimAllClearBonus: () -> Unit,
    modifier: Modifier = Modifier,
    compactHeader: Boolean = false
) {
    val streakBonusPct = remember(streakDays) {
        DailyBountiesEngine.streakBonusPercent(streakDays)
    }
    val (hoursLeft, minutesLeft) = remember(state.dayKey) {
        DailyBountiesEngine.formatCountdownHoursMinutes()
    }
    val hasClaimable = state.claimableCount > 0

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_bounties_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(
            width = if (hasClaimable) 1.5.dp else 1.dp,
            color = if (hasClaimable) GuildGold.copy(alpha = 0.85f) else CyberCyan.copy(alpha = 0.45f)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            CyberCyan.copy(alpha = 0.08f),
                            ObsidianSurface,
                            ObsidianSurface
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!compactHeader) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(CyberCyan.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = null,
                                    tint = CyberCyan,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = stringResource(id = R.string.daily_bounties_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(
                                        id = R.string.daily_bounties_progress_format,
                                        state.completedCount,
                                        state.challenges.size
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ElevatedSanctum,
                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Timer,
                                    contentDescription = null,
                                    tint = CyberCyan,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = stringResource(
                                        id = R.string.daily_bounties_resets_format,
                                        hoursLeft,
                                        minutesLeft
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberCyan
                                )
                            }
                        }
                    }
                }

                // Active streak bonus pill
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (streakBonusPct > 0) GuildGold.copy(alpha = 0.14f) else ElevatedSanctum,
                    border = BorderStroke(
                        1.dp,
                        if (streakBonusPct > 0) GuildGold.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.12f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = if (streakBonusPct > 0) GuildGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (streakBonusPct > 0) {
                                stringResource(id = R.string.daily_bounties_streak_bonus_format, streakBonusPct, streakDays)
                            } else {
                                stringResource(id = R.string.daily_bounties_streak_tip)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (streakBonusPct > 0) GuildGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                state.challenges.forEach { challenge ->
                    DailyBountyChallengeRow(
                        challenge = challenge,
                        streakDays = streakDays,
                        distanceUnit = distanceUnit,
                        onClaim = { onClaimChallenge(challenge.id) }
                    )
                }

                // All-Clear Daily Chest Bonus
                val allClearXp = DailyBountiesEngine.effectiveXpReward(
                    DailyBountiesEngine.ALL_CLEAR_BASE_XP,
                    streakDays
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (state.canClaimAllClearBonus) GuildGold.copy(alpha = 0.16f) else ElevatedSanctum,
                    border = BorderStroke(
                        width = if (state.canClaimAllClearBonus) 1.5.dp else 1.dp,
                        color = when {
                            state.allClearBonusClaimed -> ArcaneEmerald.copy(alpha = 0.55f)
                            state.canClaimAllClearBonus -> GuildGold
                            else -> GuildGold.copy(alpha = 0.25f)
                        }
                    ),
                    modifier = Modifier.testTag("daily_bounties_all_clear_row")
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = if (state.allClearBonusClaimed) ArcaneEmerald else GuildGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = stringResource(id = R.string.daily_bounties_all_clear_title),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(
                                        id = R.string.daily_bounties_all_clear_desc_format,
                                        allClearXp
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        when {
                            state.allClearBonusClaimed -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = ArcaneEmerald,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = stringResource(id = R.string.weekly_goal_claimed),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ArcaneEmerald
                                    )
                                }
                            }
                            state.canClaimAllClearBonus -> {
                                Button(
                                    onClick = onClaimAllClearBonus,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GuildGold,
                                        contentColor = MidnightAbyss
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("claim_daily_bounty_all_clear_btn")
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.weekly_goal_claim_format, allClearXp),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            else -> {
                                Text(
                                    text = "+${allClearXp} XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = GuildGold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyBountyChallengeRow(
    challenge: DailyBountyChallenge,
    streakDays: Int,
    distanceUnit: DistanceUnit,
    onClaim: () -> Unit
) {
    val rewardXp = DailyBountiesEngine.effectiveXpReward(challenge.baseRewardXp, streakDays)
    val icon = dailyBountyIcon(challenge.kind, challenge.targetCategory)
    val accent = dailyBountyAccent(challenge.kind)

    val titleText = when (challenge.kind) {
        DailyBountyKind.WALK_DISTANCE -> stringResource(
            id = R.string.daily_bounty_walk_title_format,
            distanceUnit.formatCompact(challenge.targetValue)
        )
        DailyBountyKind.LANDMARK_STOPS -> stringResource(
            id = R.string.daily_bounty_stops_title_format,
            challenge.targetValue
        )
        DailyBountyKind.CATEGORY_SCOUT -> {
            val catLabel = stringResource(
                id = landmarkFilterLabelRes(challenge.targetCategory ?: LandmarkCategory.PARK)
            )
            stringResource(id = R.string.daily_bounty_category_title_format, catLabel)
        }
        DailyBountyKind.SKILL_CHECK -> stringResource(id = R.string.daily_bounty_skill_check_title)
        DailyBountyKind.VISION_SCAN -> stringResource(id = R.string.daily_bounty_vision_scan_title)
        DailyBountyKind.COOP_PING -> stringResource(id = R.string.daily_bounty_coop_ping_title)
    }

    val progressText = when (challenge.kind) {
        DailyBountyKind.WALK_DISTANCE ->
            "${distanceUnit.formatCompact(challenge.progress)} / ${distanceUnit.formatCompact(challenge.targetValue)}"
        else -> "${challenge.progress} / ${challenge.targetValue}"
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ElevatedSanctum,
        border = BorderStroke(
            width = 1.dp,
            color = when {
                challenge.canClaim -> GuildGold.copy(alpha = 0.85f)
                challenge.isClaimed -> ArcaneEmerald.copy(alpha = 0.45f)
                else -> accent.copy(alpha = 0.28f)
            }
        ),
        modifier = Modifier.testTag("daily_bounty_row_${challenge.kind.id.lowercase()}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (challenge.isClaimed) ArcaneEmerald else accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = titleText,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = progressText,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (challenge.isClaimed) ArcaneEmerald else accent
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                when {
                    challenge.isClaimed -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = ArcaneEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(id = R.string.weekly_goal_claimed),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = ArcaneEmerald
                            )
                        }
                    }
                    challenge.canClaim -> {
                        Button(
                            onClick = onClaim,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GuildGold,
                                contentColor = MidnightAbyss
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("claim_daily_bounty_${challenge.kind.id.lowercase()}")
                        ) {
                            Text(
                                text = stringResource(id = R.string.weekly_goal_claim_format, rewardXp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    else -> {
                        Text(
                            text = "+${rewardXp} XP",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = GuildGold
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { challenge.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = if (challenge.isClaimed) ArcaneEmerald else accent,
                trackColor = MidnightAbyss
            )
        }
    }
}

@Composable
fun MapDailyBountiesStripCard(
    state: DailyBountiesState,
    streakDays: Int,
    distanceUnit: DistanceUnit,
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit,
    onClaimChallenge: (String) -> Unit,
    onClaimAllClearBonus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val claimableCount = state.claimableCount
    val (hoursLeft, minutesLeft) = remember(state.dayKey) {
        DailyBountiesEngine.formatCountdownHoursMinutes()
    }
    val streakBonusPct = remember(streakDays) {
        DailyBountiesEngine.streakBonusPercent(streakDays)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("map_daily_bounties_strip"),
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurface.copy(alpha = 0.92f),
        border = BorderStroke(
            width = if (claimableCount > 0) 1.5.dp else 1.dp,
            color = if (claimableCount > 0) GuildGold.copy(alpha = 0.85f) else GuildGold.copy(alpha = 0.42f)
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(onClick = onToggleExpanded)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("map_daily_bounties_toggle"),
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
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(GuildGold.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = GuildGold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = stringResource(
                                    id = R.string.daily_bounties_map_header_format,
                                    state.completedCount,
                                    state.challenges.size
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (claimableCount > 0) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = GuildGold
                                ) {
                                    Text(
                                        text = stringResource(
                                            id = R.string.daily_bounties_claim_ready_badge_format,
                                            claimableCount
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MidnightAbyss,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = if (streakBonusPct > 0) {
                                "${stringResource(id = R.string.daily_bounties_resets_format, hoursLeft, minutesLeft)} • +$streakBonusPct% XP"
                            } else {
                                stringResource(id = R.string.daily_bounties_resets_format, hoursLeft, minutesLeft)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = stringResource(
                        id = if (isExpanded) R.string.daily_bounties_collapse_cd else R.string.daily_bounties_expand_cd
                    ),
                    tint = GuildGold,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Box(modifier = Modifier.padding(start = 10.dp, end = 10.dp, bottom = 10.dp)) {
                    DailyBountiesCard(
                        state = state,
                        streakDays = streakDays,
                        distanceUnit = distanceUnit,
                        onClaimChallenge = onClaimChallenge,
                        onClaimAllClearBonus = onClaimAllClearBonus,
                        compactHeader = true
                    )
                }
            }
        }
    }
}

@Composable
fun LandmarkTypeQuickFilterRow(
    landmarks: List<RealLandmark>,
    selectedCategory: LandmarkCategory?,
    onSelectCategory: (LandmarkCategory?) -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryCounts = remember(landmarks) {
        landmarks.groupingBy { it.category }.eachCount()
            .entries
            .sortedByDescending { it.value }
    }
    if (categoryCounts.size <= 1) return

    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .testTag("landmark_type_filter_row"),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item(key = "filter_all") {
            val isSelected = selectedCategory == null
            Surface(
                onClick = { onSelectCategory(null) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("landmark_filter_chip_all"),
                shape = RoundedCornerShape(20.dp),
                color = if (isSelected) {
                    CyberCyan.copy(alpha = 0.24f)
                } else {
                    ObsidianSurface.copy(alpha = 0.85f)
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSelected) CyberCyan else Color.White.copy(alpha = 0.2f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = null,
                        tint = if (isSelected) CyberCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = stringResource(id = R.string.landmark_filter_all_format, landmarks.size),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) CyberCyan else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        items(
            items = categoryCounts,
            key = { (cat, _) -> "filter_${cat.id}" }
        ) { (cat, count) ->
            val isSelected = selectedCategory == cat
            val catTint = landmarkFilterTint(cat)
            Surface(
                onClick = { onSelectCategory(if (isSelected) null else cat) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("landmark_filter_chip_${cat.id.lowercase()}"),
                shape = RoundedCornerShape(20.dp),
                color = if (isSelected) {
                    catTint.copy(alpha = 0.24f)
                } else {
                    ObsidianSurface.copy(alpha = 0.85f)
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSelected) catTint else Color.White.copy(alpha = 0.18f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = landmarkFilterIcon(cat),
                        contentDescription = null,
                        tint = if (isSelected) catTint else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = stringResource(
                            id = R.string.landmark_filter_category_format,
                            stringResource(id = landmarkFilterLabelRes(cat)),
                            count
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) catTint else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

private fun dailyBountyIcon(kind: DailyBountyKind, category: LandmarkCategory?): ImageVector = when (kind) {
    DailyBountyKind.WALK_DISTANCE -> Icons.AutoMirrored.Filled.DirectionsWalk
    DailyBountyKind.LANDMARK_STOPS -> Icons.Default.Place
    DailyBountyKind.CATEGORY_SCOUT -> landmarkFilterIcon(category ?: LandmarkCategory.PARK)
    DailyBountyKind.SKILL_CHECK -> Icons.Default.Casino
    DailyBountyKind.VISION_SCAN -> Icons.Default.CameraAlt
    DailyBountyKind.COOP_PING -> Icons.Default.ShareLocation
}

private fun dailyBountyAccent(kind: DailyBountyKind): Color = when (kind) {
    DailyBountyKind.WALK_DISTANCE -> CyberCyan
    DailyBountyKind.LANDMARK_STOPS -> ArcaneEmerald
    DailyBountyKind.CATEGORY_SCOUT -> VictorianAmber
    DailyBountyKind.SKILL_CHECK -> GuildGold
    DailyBountyKind.VISION_SCAN -> CyberCyan
    DailyBountyKind.COOP_PING -> ArcaneEmerald
}

private fun landmarkFilterIcon(category: LandmarkCategory): ImageVector = when (category) {
    LandmarkCategory.PARK -> Icons.Default.Park
    LandmarkCategory.PLAQUE -> Icons.Default.HistoryEdu
    LandmarkCategory.COFFEE_SHOP -> Icons.Default.Coffee
    LandmarkCategory.MONUMENT -> Icons.Default.AccountBalance
    LandmarkCategory.MUSEUM -> Icons.Default.Museum
}

private fun landmarkFilterTint(category: LandmarkCategory): Color = when (category) {
    LandmarkCategory.PARK -> ArcaneEmerald
    LandmarkCategory.PLAQUE -> VictorianAmber
    LandmarkCategory.COFFEE_SHOP -> GuildGold
    LandmarkCategory.MONUMENT -> CyberCyan
    LandmarkCategory.MUSEUM -> CyberCyan
}

private fun landmarkFilterLabelRes(category: LandmarkCategory): Int = when (category) {
    LandmarkCategory.PARK -> R.string.landmark_cat_park
    LandmarkCategory.PLAQUE -> R.string.landmark_cat_plaque
    LandmarkCategory.COFFEE_SHOP -> R.string.landmark_cat_coffee
    LandmarkCategory.MONUMENT -> R.string.landmark_cat_monument
    LandmarkCategory.MUSEUM -> R.string.landmark_cat_museum
}
