package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CharacterStyle
import com.example.model.ExpeditionStoryState
import com.example.model.GuildBounty
import com.example.model.OfficialHeritageTrail
import com.example.model.PresetCityRegion
import com.example.model.TavernVoucher
import com.example.model.WorldAtmosphereEvent
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElevatedSanctum
import com.example.ui.theme.GuildGold
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.VictorianAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpeditionHubModalSheet(
    initialTab: Int,
    selectedStyle: CharacterStyle,
    regionName: String,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearchSubmit: (String) -> Unit,
    onScanLiveGps: () -> Unit,
    isOfflineCached: Boolean,
    onToggleOfflineCache: () -> Unit,
    presetRegions: List<PresetCityRegion>,
    onSelectPresetRegion: (PresetCityRegion) -> Unit,
    onSelectStyle: (CharacterStyle) -> Unit,
    dailyWalkMeters: Int,
    dailyWalkGoalMeters: Int,
    distanceUnit: com.example.model.DistanceUnit = com.example.model.DistanceUnit.METRIC,
    onLogStepBoost: () -> Unit,
    activeAtmosphere: WorldAtmosphereEvent,
    onCycleAtmosphere: () -> Unit,
    officialTrails: List<OfficialHeritageTrail>,
    onActivateTrail: (OfficialHeritageTrail) -> Unit,
    dailyBounties: List<GuildBounty>,
    tavernVouchers: List<TavernVoucher>,
    onRedeemVoucher: (String) -> Unit,
    storyState: ExpeditionStoryState,
    districtMasterySnapshot: com.example.model.DistrictMasterySnapshot = com.example.model.DistrictMasterySnapshot(),
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab.coerceIn(0, 4)) }
    val context = LocalContext.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = null,
                        tint = GuildGold,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = stringResource(id = R.string.hub_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_expedition_hub_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(id = R.string.dismiss_btn),
                        tint = Color.White
                    )
                }
            }

            val tabs = listOf(
                stringResource(id = R.string.hub_tab_expedition),
                stringResource(id = R.string.hub_tab_trails),
                stringResource(id = R.string.hub_tab_bounties),
                stringResource(id = R.string.hub_tab_story_arc),
                stringResource(id = R.string.hub_tab_territory)
            )
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 16.dp,
                containerColor = ObsidianSurface,
                contentColor = GuildGold,
                indicator = { tabPositions ->
                    if (selectedTab in tabPositions.indices) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = GuildGold
                        )
                    }
                }
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        modifier = Modifier.testTag("hub_tab_$idx"),
                        text = {
                            Text(
                                text = label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedTab == idx) GuildGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        // 1. Search City / GPS / Offline Pack / Presets
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = searchQuery,
                                        onValueChange = onSearchQueryChange,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("search_city_input"),
                                        placeholder = {
                                            Text(
                                                text = stringResource(id = R.string.search_city_placeholder),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        singleLine = true,
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Search,
                                                contentDescription = stringResource(id = R.string.map_cd_search_location),
                                                tint = GuildGold
                                            )
                                        },
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                        keyboardActions = KeyboardActions(
                                            onSearch = {
                                                if (searchQuery.isNotBlank()) {
                                                    onSearchSubmit(searchQuery)
                                                    onDismiss()
                                                }
                                            }
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = GuildGold,
                                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                            focusedContainerColor = SlateCardSurface,
                                            unfocusedContainerColor = SlateCardSurface,
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        )
                                    )
                                    Button(
                                        onClick = {
                                            onSearchSubmit(searchQuery)
                                            onDismiss()
                                        },
                                        modifier = Modifier
                                            .heightIn(min = 52.dp)
                                            .testTag("go_search_quest_button"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = GuildGold,
                                            contentColor = MidnightAbyss
                                        )
                                    ) {
                                        Text(
                                            text = stringResource(id = R.string.quest_action_btn),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AssistChip(
                                        onClick = {
                                            onScanLiveGps()
                                            onDismiss()
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("scan_gps_chip"),
                                        label = {
                                            Text(
                                                text = stringResource(id = R.string.use_live_gps),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.MyLocation,
                                                contentDescription = stringResource(id = R.string.map_cd_scan_gps),
                                                tint = ArcaneEmerald,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        },
                                        colors = AssistChipDefaults.assistChipColors(
                                            containerColor = SlateCardSurface,
                                            labelColor = Color.White
                                        )
                                    )

                                    AssistChip(
                                        onClick = onToggleOfflineCache,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("offline_pack_chip"),
                                        label = {
                                            Text(
                                                text = if (isOfflineCached) {
                                                    stringResource(id = R.string.offline_pack_ready)
                                                } else {
                                                    stringResource(id = R.string.cache_offline_pack)
                                                },
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Verified,
                                                contentDescription = stringResource(id = R.string.map_cd_offline_pack),
                                                tint = if (isOfflineCached) ArcaneEmerald else CyberCyan,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        },
                                        colors = AssistChipDefaults.assistChipColors(
                                            containerColor = SlateCardSurface,
                                            labelColor = Color.White
                                        )
                                    )
                                }

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(presetRegions) { preset ->
                                        val isCurrent = regionName.contains(
                                            preset.name.substringBefore(" —"),
                                            ignoreCase = true
                                        )
                                        FilterChip(
                                            selected = isCurrent,
                                            onClick = {
                                                onSelectPresetRegion(preset)
                                                onDismiss()
                                            },
                                            modifier = Modifier.heightIn(min = 48.dp),
                                            label = { Text(preset.name.substringBefore(" —")) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = GuildGold.copy(alpha = 0.22f),
                                                selectedLabelColor = GuildGold,
                                                containerColor = SlateCardSurface,
                                                labelColor = Color.White
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        // 2. Character Archetype Picker
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = stringResource(id = R.string.choose_character_archetype),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GuildGold,
                                    fontWeight = FontWeight.Bold
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(CharacterStyle.entries) { styleOption ->
                                        val selected = styleOption == selectedStyle
                                        FilterChip(
                                            selected = selected,
                                            onClick = { onSelectStyle(styleOption) },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("style_chip_${styleOption.id}"),
                                            label = {
                                                Text(
                                                    text = stringResource(id = styleTitleStringRes(styleOption)),
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                selectedLabelColor = MidnightAbyss,
                                                containerColor = SlateCardSurface,
                                                labelColor = Color.White
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        // 3. Daily Walk Cadence + World Atmosphere
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = SlateCardSurface),
                                border = BorderStroke(1.dp, ArcaneEmerald.copy(alpha = 0.45f))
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
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.LocalFireDepartment,
                                                contentDescription = null,
                                                tint = GuildGold,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = stringResource(id = R.string.daily_walking_cadence),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text(
                                            text = "${distanceUnit.formatShort(dailyWalkMeters)} / ${distanceUnit.formatShort(dailyWalkGoalMeters)}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = ArcaneEmerald,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { (dailyWalkMeters.toFloat() / dailyWalkGoalMeters.toFloat()).coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp),
                                        color = ArcaneEmerald,
                                        trackColor = MidnightAbyss
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val remaining = (dailyWalkGoalMeters - dailyWalkMeters).coerceAtLeast(0)
                                        Text(
                                            text = if (remaining == 0) {
                                                stringResource(id = R.string.map_cadence_reached)
                                            } else {
                                                stringResource(
                                                    id = R.string.map_cadence_remaining_text_format,
                                                    distanceUnit.formatShort(remaining)
                                                )
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        OutlinedButton(
                                            onClick = onLogStepBoost,
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("log_step_boost_chip"),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.7f))
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                                                contentDescription = null,
                                                tint = GuildGold,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = stringResource(id = R.string.step_boost_btn),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = GuildGold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Card(
                                onClick = onCycleAtmosphere,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("cycle_world_atmosphere_banner"),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = ElevatedSanctum),
                                border = BorderStroke(1.dp, VictorianAmber.copy(alpha = 0.55f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = stringResource(
                                                id = R.string.world_atmosphere_format,
                                                stringResource(id = atmosphereTitleRes(activeAtmosphere))
                                            ),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = VictorianAmber
                                        )
                                        Text(
                                            text = stringResource(id = atmosphereBonusRes(activeAtmosphere)),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(id = R.string.shift_weather_btn),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GuildGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    1 -> {
                        // Official Heritage Trails
                        item {
                            Text(
                                text = stringResource(id = R.string.official_trails_header),
                                style = MaterialTheme.typography.labelMedium,
                                color = GuildGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        items(officialTrails, key = { it.id }) { trail ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = SlateCardSurface),
                                border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.45f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = trail.sponsorAuthority,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyberCyan,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = stringResource(id = R.string.trail_duration_format, trail.durationMinutes),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GuildGold
                                        )
                                    }
                                    Text(
                                        text = trail.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = trail.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = trail.xpMultiplierLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ArcaneEmerald,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Button(
                                            onClick = {
                                                onActivateTrail(trail)
                                                onDismiss()
                                            },
                                            modifier = Modifier.heightIn(min = 48.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = GuildGold,
                                                contentColor = MidnightAbyss
                                            )
                                        ) {
                                            Text(
                                                text = stringResource(id = R.string.launch_trail_btn),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        // Daily Bounties + Tavern Vouchers
                        item {
                            Text(
                                text = stringResource(id = R.string.daily_bounties_header),
                                style = MaterialTheme.typography.labelMedium,
                                color = GuildGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        items(dailyBounties, key = { it.id }) { bounty ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = SlateCardSurface),
                                border = BorderStroke(
                                    1.dp,
                                    if (bounty.isCompleted) ArcaneEmerald else CyberCyan.copy(alpha = 0.4f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = bounty.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (bounty.isCompleted) {
                                            Text(
                                                text = stringResource(id = R.string.map_bounty_claimed),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ArcaneEmerald,
                                                fontWeight = FontWeight.Bold
                                            )
                                        } else {
                                            Text(
                                                text = "+${bounty.bonusXp} XP",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = GuildGold,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Text(
                                        text = bounty.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(id = R.string.tavern_vouchers_header),
                                style = MaterialTheme.typography.labelMedium,
                                color = VictorianAmber,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (tavernVouchers.isEmpty()) {
                            item {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = ElevatedSanctum,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.tavern_vouchers_empty_hint),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                        items(tavernVouchers, key = { it.id }) { voucher ->
                            var copied by remember(voucher.id) { mutableStateOf(false) }
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = ElevatedSanctum),
                                border = BorderStroke(
                                    1.dp,
                                    if (voucher.isUnlocked) GuildGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.LocalOffer,
                                                contentDescription = null,
                                                tint = GuildGold,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = voucher.partnerName,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                                clipboard?.setPrimaryClip(
                                                    ClipData.newPlainText(
                                                        context.getString(R.string.map_voucher_code_label),
                                                        voucher.redemptionCode
                                                    )
                                                )
                                                copied = true
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (copied) Icons.Default.CheckCircle else Icons.Default.ContentCopy,
                                                contentDescription = stringResource(id = R.string.map_cd_copy_code),
                                                tint = if (copied) ArcaneEmerald else GuildGold,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = voucher.discountHeadline,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = GuildGold,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = voucher.termsDescription,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (voucher.isUnlocked && !voucher.isRedeemed) {
                                        Button(
                                            onClick = { onRedeemVoucher(voucher.id) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = ArcaneEmerald,
                                                contentColor = MidnightAbyss
                                            )
                                        ) {
                                            Text(
                                                text = stringResource(id = R.string.map_claim_perk_btn),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    } else if (voucher.isRedeemed) {
                                        Text(
                                            text = stringResource(id = R.string.map_perk_claimed_format, voucher.redemptionCode),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ArcaneEmerald,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        // Branching Story Arc & Lasting Consequences Chronicle
                        item {
                            val dominant = storyState.dominantTrait
                            if (dominant == null) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = SlateCardSurface),
                                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.4f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = CyberCyan,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Text(
                                            text = stringResource(id = R.string.story_arc_empty),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White
                                        )
                                    }
                                }
                            } else {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = ElevatedSanctum),
                                    border = BorderStroke(1.dp, storyTraitColor(dominant))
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
                                            StoryTraitPill(trait = dominant)
                                            Text(
                                                text = stringResource(
                                                    id = R.string.story_effect_preview_format,
                                                    storyState.cumulativeBonusXpPercent,
                                                    storyState.cumulativeResonanceBonus
                                                ),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = GuildGold,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        val endingTrait = storyState.expeditionEndingTrait
                                        if (endingTrait != null) {
                                            Text(
                                                text = stringResource(
                                                    id = R.string.story_ending_title_format,
                                                    stringResource(id = storyTraitTitleRes(endingTrait))
                                                ),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = ArcaneEmerald,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text(
                                            text = stringResource(
                                                id = R.string.story_callback_banner_format,
                                                stringResource(id = storyTraitTitleRes(dominant)),
                                                storyState.cumulativeBonusXpPercent,
                                                storyState.cumulativeResonanceBonus
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        if (storyState.choiceHistory.isNotEmpty()) {
                            item {
                                Text(
                                    text = stringResource(id = R.string.story_arc_decisions_header),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GuildGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            items(storyState.choiceHistory) { decision ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = SlateCardSurface),
                                    border = BorderStroke(1.dp, storyTraitColor(decision.trait).copy(alpha = 0.55f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = decision.stopName,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            StoryTraitPill(trait = decision.trait)
                                        }
                                        Text(
                                            text = decision.chosenLabel,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = stringResource(
                                                id = R.string.story_effect_preview_format,
                                                decision.appliedXpBonusPercent,
                                                decision.appliedResonanceBonus
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ArcaneEmerald,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        districtMasteryTerritoryItems(
                            snapshot = districtMasterySnapshot,
                            distanceUnit = distanceUnit
                        )
                    }
                }
            }
        }
    }
}

fun styleTitleStringRes(style: CharacterStyle): Int = when (style) {
    CharacterStyle.CYBERPUNK_SCOUT -> R.string.style_cyberpunk_title
    CharacterStyle.VICTORIAN_HISTORIAN -> R.string.style_victorian_title
    CharacterStyle.ARCANE_CARTOGRAPHER -> R.string.style_arcane_title
    CharacterStyle.NOIR_DETECTIVE -> R.string.style_noir_title
}

fun atmosphereTitleRes(event: WorldAtmosphereEvent): Int = when (event) {
    WorldAtmosphereEvent.GOLDEN_HOUR_SURGE -> R.string.atmos_golden_hour_title
    WorldAtmosphereEvent.NOIR_RAINSTORM -> R.string.atmos_noir_rain_title
    WorldAtmosphereEvent.SOLAR_CANOPY_BLOOM -> R.string.atmos_solar_canopy_title
    WorldAtmosphereEvent.ROASTER_ALCHEMY_HOUR -> R.string.atmos_roaster_hour_title
}

fun atmosphereBonusRes(event: WorldAtmosphereEvent): Int = when (event) {
    WorldAtmosphereEvent.GOLDEN_HOUR_SURGE -> R.string.atmos_golden_hour_bonus
    WorldAtmosphereEvent.NOIR_RAINSTORM -> R.string.atmos_noir_rain_bonus
    WorldAtmosphereEvent.SOLAR_CANOPY_BLOOM -> R.string.atmos_solar_canopy_bonus
    WorldAtmosphereEvent.ROASTER_ALCHEMY_HOUR -> R.string.atmos_roaster_hour_bonus
}
