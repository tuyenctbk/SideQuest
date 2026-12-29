package com.example.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WorkspacePremium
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CharacterStyle
import com.example.model.HeroAttributeStat
import com.example.model.HeroRpgProfileSnapshot
import com.example.model.HeroStatsAndForgeEngine
import com.example.model.InventoryItem
import com.example.model.RankUpCelebrationEvent
import com.example.model.SkillCheckAttribute
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElevatedSanctum
import com.example.ui.theme.GuildGold
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.NoirCrimson
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.VictorianAmber
import java.util.Locale

@Composable
fun HeroRpgStatsSheetCard(
    snapshot: HeroRpgProfileSnapshot,
    style: CharacterStyle,
    modifier: Modifier = Modifier
) {
    val statByAttr = remember(snapshot.attributes) {
        snapshot.attributes.associateBy { it.attribute }
    }
    val perception = statByAttr[SkillCheckAttribute.PERCEPTION]
    val arcana = statByAttr[SkillCheckAttribute.ARCANA]
    val lore = statByAttr[SkillCheckAttribute.LORE]
    val bravado = statByAttr[SkillCheckAttribute.BRAVADO]

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hero_rpg_stats_sheet_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top gradient ribbon
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(CyberCyan, GuildGold, ArcaneEmerald)
                        )
                    )
            )

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header row: Title + Power Rating + XP Multiplier
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(id = R.string.hero_stats_kicker),
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = style.localizedTitle(),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GuildGold.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.7f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = GuildGold,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = stringResource(id = R.string.hero_stats_power_format, snapshot.powerRating),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GuildGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (snapshot.totalXpBonusPercent > 0) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ArcaneEmerald.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, ArcaneEmerald.copy(alpha = 0.65f))
                            ) {
                                Text(
                                    text = stringResource(id = R.string.hero_stats_xp_bonus_format, snapshot.totalXpBonusPercent),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ArcaneEmerald,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // Live 4-Axis RPG Stat Radar Canvas
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hero_rpg_stat_radar_canvas"),
                    shape = RoundedCornerShape(16.dp),
                    color = MidnightAbyss.copy(alpha = 0.75f),
                    border = BorderStroke(1.dp, SlateCardSurface)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .padding(12.dp)
                    ) {
                        val topFraction = ((perception?.rating ?: 30) / 100f).coerceIn(0.2f, 1f)
                        val rightFraction = ((arcana?.rating ?: 30) / 100f).coerceIn(0.2f, 1f)
                        val bottomFraction = ((lore?.rating ?: 30) / 100f).coerceIn(0.2f, 1f)
                        val leftFraction = ((bravado?.rating ?: 30) / 100f).coerceIn(0.2f, 1f)

                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 36.dp, vertical = 22.dp)
                        ) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val radius = (minOf(size.width, size.height) / 2f).coerceAtLeast(24f)

                            // Concentric diamond radar grid rings
                            listOf(0.33f, 0.66f, 1.0f).forEach { scale ->
                                val r = radius * scale
                                val ringPath = Path().apply {
                                    moveTo(cx, cy - r)
                                    lineTo(cx + r, cy)
                                    lineTo(cx, cy + r)
                                    lineTo(cx - r, cy)
                                    close()
                                }
                                drawPath(
                                    path = ringPath,
                                    color = SlateCardSurface.copy(alpha = 0.7f),
                                    style = Stroke(width = 1.5f)
                                )
                            }

                            // Cardinal axis spokes
                            drawLine(
                                color = SlateCardSurface.copy(alpha = 0.65f),
                                start = Offset(cx, cy - radius),
                                end = Offset(cx, cy + radius),
                                strokeWidth = 1.5f
                            )
                            drawLine(
                                color = SlateCardSurface.copy(alpha = 0.65f),
                                start = Offset(cx - radius, cy),
                                end = Offset(cx + radius, cy),
                                strokeWidth = 1.5f
                            )

                            // Hero live attribute polygon
                            val pTop = Offset(cx, cy - radius * topFraction)
                            val pRight = Offset(cx + radius * rightFraction, cy)
                            val pBottom = Offset(cx, cy + radius * bottomFraction)
                            val pLeft = Offset(cx - radius * leftFraction, cy)

                            val heroPath = Path().apply {
                                moveTo(pTop.x, pTop.y)
                                lineTo(pRight.x, pRight.y)
                                lineTo(pBottom.x, pBottom.y)
                                lineTo(pLeft.x, pLeft.y)
                                close()
                            }

                            drawPath(
                                path = heroPath,
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        GuildGold.copy(alpha = 0.42f),
                                        CyberCyan.copy(alpha = 0.24f)
                                    ),
                                    center = Offset(cx, cy),
                                    radius = radius
                                )
                            )
                            drawPath(
                                path = heroPath,
                                color = GuildGold,
                                style = Stroke(width = 3.2f)
                            )

                            // Colored vertex nodes for each RPG attribute
                            listOf(
                                pTop to CyberCyan,
                                pRight to ArcaneEmerald,
                                pBottom to VictorianAmber,
                                pLeft to NoirCrimson
                            ).forEach { (pt, color) ->
                                drawCircle(color = color.copy(alpha = 0.35f), radius = 10f, center = pt)
                                drawCircle(color = color, radius = 5.5f, center = pt)
                            }
                        }

                        // Top Label: Perception
                        RadarAxisLabel(
                            attribute = SkillCheckAttribute.PERCEPTION,
                            stat = perception,
                            modifier = Modifier.align(Alignment.TopCenter)
                        )
                        // Right Label: Arcana
                        RadarAxisLabel(
                            attribute = SkillCheckAttribute.ARCANA,
                            stat = arcana,
                            modifier = Modifier.align(Alignment.CenterEnd)
                        )
                        // Bottom Label: Lore
                        RadarAxisLabel(
                            attribute = SkillCheckAttribute.LORE,
                            stat = lore,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                        // Left Label: Bravado
                        RadarAxisLabel(
                            attribute = SkillCheckAttribute.BRAVADO,
                            stat = bravado,
                            modifier = Modifier.align(Alignment.CenterStart)
                        )
                    }
                }

                // 2x2 Attribute Modifier Tiles
                val attrRows = snapshot.attributes.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    attrRows.forEach { rowStats ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowStats.forEach { stat ->
                                HeroAttributeTile(
                                    stat = stat,
                                    isStrongest = stat.attribute == snapshot.strongestAttribute,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Explorer Rank Mastery Strip
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = ElevatedSanctum,
                    border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.38f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = GuildGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = "${snapshot.rank.localizedTitle()} • ${snapshot.rank.localizedBadgeLabel()}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GuildGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = snapshot.rank.localizedPerkSummary(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (snapshot.nextRank != null) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = CyberCyan.copy(alpha = 0.16f),
                                border = BorderStroke(0.75.dp, CyberCyan.copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = stringResource(
                                        id = R.string.hero_stats_next_rank_format,
                                        snapshot.levelsToNextRank
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
private fun RadarAxisLabel(
    attribute: SkillCheckAttribute,
    stat: HeroAttributeStat?,
    modifier: Modifier = Modifier
) {
    val tint = skillCheckAttributeColor(attribute)
    val mod = stat?.modifier ?: 0
    val signed = if (mod >= 0) "+$mod" else "$mod"
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = ElevatedSanctum.copy(alpha = 0.92f),
        border = BorderStroke(0.75.dp, tint.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = skillCheckAttributeIcon(attribute),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = "${stringResource(id = skillCheckAttributeTitleRes(attribute))} $signed",
                style = MaterialTheme.typography.labelSmall,
                color = tint,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HeroAttributeTile(
    stat: HeroAttributeStat,
    isStrongest: Boolean,
    modifier: Modifier = Modifier
) {
    val tint = skillCheckAttributeColor(stat.attribute)
    val signedMod = if (stat.modifier >= 0) "+${stat.modifier}" else "${stat.modifier}"

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (isStrongest) tint.copy(alpha = 0.14f) else ElevatedSanctum,
        border = BorderStroke(1.dp, if (isStrongest) tint.copy(alpha = 0.75f) else SlateCardSurface)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(tint.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = skillCheckAttributeIcon(stat.attribute),
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(id = skillCheckAttributeTitleRes(stat.attribute)),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${stat.rating}/100",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = signedMod,
                style = MaterialTheme.typography.titleMedium,
                color = tint,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun InteractiveRelicUpgradeForgeCard(
    inventory: List<InventoryItem>,
    style: CharacterStyle,
    onFuseItems: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFirstId by remember { mutableStateOf<String?>(null) }
    var selectedSecondId by remember { mutableStateOf<String?>(null) }

    // Keep selection valid and pre-filled with the best upgradeable pair when inventory changes
    LaunchedEffect(inventory) {
        val ids = inventory.map { it.id }.toSet()
        val firstValid = selectedFirstId != null && selectedFirstId in ids
        val secondValid = selectedSecondId != null && selectedSecondId in ids && selectedSecondId != selectedFirstId
        if (!firstValid || !secondValid) {
            val defaultPair = HeroStatsAndForgeEngine.selectDefaultFusionPair(inventory)
            selectedFirstId = defaultPair?.first?.id
            selectedSecondId = defaultPair?.second?.id
        }
    }

    val firstItem = inventory.firstOrNull { it.id == selectedFirstId }
    val secondItem = inventory.firstOrNull { it.id == selectedSecondId && it.id != selectedFirstId }
    val fusionPreview = remember(firstItem, secondItem, style) {
        if (firstItem != null && secondItem != null) {
            HeroStatsAndForgeEngine.previewFusion(firstItem, secondItem, style)
        } else {
            null
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("relic_upgrade_forge_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(GuildGold.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoFixHigh,
                        contentDescription = null,
                        tint = GuildGold,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(id = R.string.forge_upgrade_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(id = R.string.forge_upgrade_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (inventory.size < 2) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = ElevatedSanctum,
                    border = BorderStroke(1.dp, SlateCardSurface)
                ) {
                    Text(
                        text = stringResource(id = R.string.forge_upgrade_need_two),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                Text(
                    text = stringResource(id = R.string.forge_select_pair_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan,
                    fontWeight = FontWeight.Bold
                )

                // Interactive relic selector strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    inventory.forEach { item ->
                        val isFirst = item.id == selectedFirstId
                        val isSecond = item.id == selectedSecondId
                        val isSelected = isFirst || isSecond
                        val rarityColor = forgeRarityColor(item.rarity)
                        Surface(
                            onClick = {
                                when {
                                    isFirst -> selectedFirstId = null
                                    isSecond -> selectedSecondId = null
                                    selectedFirstId == null -> selectedFirstId = item.id
                                    selectedSecondId == null -> selectedSecondId = item.id
                                    else -> {
                                        selectedFirstId = selectedSecondId
                                        selectedSecondId = item.id
                                    }
                                }
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("forge_select_item_${item.id}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) rarityColor.copy(alpha = 0.22f) else ElevatedSanctum,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) rarityColor else SlateCardSurface
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = rarityColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${localizedRarityLabel(item.rarity)} • +${item.powerBonus}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = rarityColor
                                    )
                                }
                            }
                        }
                    }
                }

                // Live Fusion Preview Box
                if (fusionPreview != null) {
                    val resultColor = forgeRarityColor(fusionPreview.resultRarity)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("forge_fusion_preview_box"),
                        shape = RoundedCornerShape(16.dp),
                        color = ElevatedSanctum,
                        border = BorderStroke(1.dp, resultColor.copy(alpha = 0.7f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = fusionPreview.first.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = forgeRarityColor(fusionPreview.first.rarity),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = fusionPreview.second.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = forgeRarityColor(fusionPreview.second.rarity),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = resultColor,
                                    modifier = Modifier.size(14.dp)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = fusionPreview.resultName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = stringResource(
                                            id = R.string.forge_preview_stats_format,
                                            fusionPreview.resultRarity,
                                            fusionPreview.resultPowerBonus,
                                            fusionPreview.xpReward
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = resultColor,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = resultColor.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, resultColor)
                                ) {
                                    Text(
                                        text = fusionPreview.resultRarity,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = resultColor,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        if (fusionPreview != null) {
                            onFuseItems(fusionPreview.first.id, fusionPreview.second.id)
                        }
                    },
                    enabled = fusionPreview != null,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GuildGold,
                        contentColor = MidnightAbyss
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("forge_relic_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoFixHigh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (fusionPreview != null) {
                            stringResource(
                                id = R.string.forge_upgrade_action_format,
                                fusionPreview.resultRarity
                            )
                        } else {
                            stringResource(id = R.string.forge_upgrade_select_two_btn)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun MapHeroStatQuickPill(
    snapshot: HeroRpgProfileSnapshot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strongestColor = skillCheckAttributeColor(snapshot.strongestAttribute)
    val signedMod = if (snapshot.strongestModifier >= 0) "+${snapshot.strongestModifier}" else "${snapshot.strongestModifier}"

    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag("map_hero_stat_pill"),
        shape = RoundedCornerShape(24.dp),
        color = ObsidianSurface.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, strongestColor.copy(alpha = 0.72f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = skillCheckAttributeIcon(snapshot.strongestAttribute),
                contentDescription = stringResource(id = R.string.map_hero_stat_pill_cd),
                tint = strongestColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = stringResource(
                    id = R.string.map_hero_stat_pill_format,
                    snapshot.powerRating,
                    signedMod
                ),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
fun ExplorerRankUpCelebrationBanner(
    event: RankUpCelebrationEvent,
    onViewCodex: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "rank_up_pulse")
    val emblemScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rank_up_emblem_scale"
    )
    val accent = if (event.isNewRankTier) GuildGold else ArcaneEmerald

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("explorer_rank_up_banner"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ElevatedSanctum),
        border = BorderStroke(1.5.dp, accent)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(GuildGold, ArcaneEmerald, CyberCyan)
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .scale(emblemScale)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (event.isNewRankTier) Icons.Default.WorkspacePremium else Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (event.isNewRankTier) {
                            stringResource(
                                id = R.string.rank_up_banner_title_format,
                                event.newRank.localizedTitle()
                            )
                        } else {
                            stringResource(
                                id = R.string.level_up_banner_title_format,
                                event.newLevel
                            )
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(
                            id = R.string.rank_up_banner_perk_format,
                            event.newLevel,
                            event.newRank.localizedPerkSummary()
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onViewCodex,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = MidnightAbyss
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("rank_up_view_codex_btn")
                ) {
                    Text(
                        text = stringResource(id = R.string.rank_up_view_stats_btn),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("dismiss_rank_up_banner_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(id = R.string.cd_dismiss_notification),
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

private fun forgeRarityColor(rarity: String): Color = when (rarity.uppercase(Locale.US)) {
    "LEGENDARY", "MYTHIC" -> GuildGold
    "EPIC" -> VictorianAmber
    "RARE" -> CyberCyan
    else -> ArcaneEmerald
}
