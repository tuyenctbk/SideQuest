package com.example.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.model.ActiveLoadoutSummary
import com.example.model.GearLoadoutEngine
import com.example.model.InventoryItem
import com.example.model.LoadoutSlot
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElevatedSanctum
import com.example.ui.theme.GuildGold
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.VictorianAmber

@Composable
fun ActiveGearLoadoutCard(
    loadout: ActiveLoadoutSummary,
    onSelectSlotToEquip: (LoadoutSlot) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("active_gear_loadout_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(
            width = 1.25.dp,
            color = if (loadout.hasFullSetSynergy) ArcaneEmerald else GuildGold.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = GuildGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(id = R.string.loadout_card_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (loadout.hasFullSetSynergy) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ArcaneEmerald.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, ArcaneEmerald)
                    ) {
                        Text(
                            text = stringResource(id = R.string.loadout_full_set_badge),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = ArcaneEmerald,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // 3 Active Gear Slots Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LoadoutSlotTile(
                    slot = LoadoutSlot.RELIC,
                    item = loadout.relicItem,
                    accentColor = GuildGold,
                    icon = Icons.Default.AutoAwesome,
                    onClick = { onSelectSlotToEquip(LoadoutSlot.RELIC) },
                    modifier = Modifier.weight(1f)
                )
                LoadoutSlotTile(
                    slot = LoadoutSlot.TOOL,
                    item = loadout.toolItem,
                    accentColor = CyberCyan,
                    icon = Icons.Default.Explore,
                    onClick = { onSelectSlotToEquip(LoadoutSlot.TOOL) },
                    modifier = Modifier.weight(1f)
                )
                LoadoutSlotTile(
                    slot = LoadoutSlot.CHRONICLE,
                    item = loadout.chronicleItem,
                    accentColor = VictorianAmber,
                    icon = Icons.Default.HistoryEdu,
                    onClick = { onSelectSlotToEquip(LoadoutSlot.CHRONICLE) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Live Active Perks Summary Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = ElevatedSanctum
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(id = R.string.loadout_perk_xp_format, loadout.xpBonusPercent),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (loadout.xpBonusPercent > 0) GuildGold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(id = R.string.loadout_perk_radar_format, loadout.radarRangeBonusMeters),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (loadout.radarRangeBonusMeters > 0) CyberCyan else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(id = R.string.loadout_perk_res_format, loadout.resonanceBonus),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (loadout.resonanceBonus > 0) ArcaneEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadoutSlotTile(
    slot: LoadoutSlot,
    item: InventoryItem?,
    accentColor: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 84.dp)
            .testTag("loadout_slot_${slot.id.lowercase()}"),
        shape = RoundedCornerShape(14.dp),
        color = if (item != null) accentColor.copy(alpha = 0.14f) else MidnightAbyss,
        border = BorderStroke(
            width = 1.dp,
            color = if (item != null) accentColor else SlateCardSurface
        )
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(13.dp)
                    )
                }
                Text(
                    text = stringResource(id = loadoutSlotTitleRes(slot)),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (item != null) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val perkValue = GearLoadoutEngine.itemPrimaryPerkValue(item, slot)
                Text(
                    text = when (slot) {
                        LoadoutSlot.RELIC -> stringResource(id = R.string.loadout_perk_xp_format, perkValue)
                        LoadoutSlot.TOOL -> stringResource(id = R.string.loadout_perk_radar_format, perkValue)
                        LoadoutSlot.CHRONICLE -> stringResource(id = R.string.loadout_perk_res_format, perkValue)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = ArcaneEmerald,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Text(
                    text = stringResource(id = R.string.loadout_empty_slot),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@StringRes
fun loadoutSlotTitleRes(slot: LoadoutSlot): Int = when (slot) {
    LoadoutSlot.RELIC -> R.string.loadout_slot_relic
    LoadoutSlot.TOOL -> R.string.loadout_slot_tool
    LoadoutSlot.CHRONICLE -> R.string.loadout_slot_chronicle
}
