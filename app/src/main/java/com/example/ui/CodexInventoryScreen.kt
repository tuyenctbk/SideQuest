package com.example.ui

import android.content.Intent
import androidx.compose.ui.res.stringResource
import com.example.R
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.unit.dp
import com.example.model.CompletedQuest
import com.example.model.EarnedBadge
import com.example.model.ExplorerRank
import com.example.model.InventoryItem
import com.example.model.NeighborhoodStanding
import com.example.model.PartyMemberStatus
import com.example.model.PartyRole
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElevatedSanctum
import com.example.ui.theme.GuildGold
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.NoirCrimson
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SlateCardSurface

@Composable
fun CodexInventoryScreen(
    viewModel: SideQuestViewModel,
    onOpenDonationDialog: () -> Unit = {},
    onOpenQuestJournal: () -> Unit = {}
) {
    val context = LocalContext.current
    val profile by viewModel.profileState.collectAsState()
    val inventory by viewModel.inventoryState.collectAsState()
    val artifacts by viewModel.artifactsState.collectAsState()
    val badges by viewModel.badgesState.collectAsState()
    val quests by viewModel.questsState.collectAsState()
    val isGuildPassActive by viewModel.isGuildPassActive.collectAsState()
    val partyCode by viewModel.partyCode.collectAsState()
    val selectedPartyRole by viewModel.selectedPartyRole.collectAsState()
    val partyMembers by viewModel.partyMembers.collectAsState()
    val isCoOpRiddleSolved by viewModel.isCoOpRiddleSolved.collectAsState()
    val regionName by viewModel.regionName.collectAsState()
    val donationEngagementState by viewModel.donationEngagementState.collectAsState()
    val activeLoadout by viewModel.activeLoadoutSummary.collectAsState()
    val walkerPreferences by viewModel.walkerPreferences.collectAsState()
    val selectedStyle by viewModel.selectedStyle.collectAsState()
    val heroRpgSnapshot by viewModel.heroRpgSnapshot.collectAsState()

    var selectedSection by rememberSaveable { mutableIntStateOf(0) }

    val xp = profile?.xp ?: 0L
    val level = profile?.level ?: 1L
    val rank = ExplorerRank.fromLevel(level)
    val xpWithinLevel = (xp % 250L).toFloat() / 250f
    val equippedPower = inventory.filter { it.equipped }.sumOf { it.powerBonus } +
        artifacts.sumOf { it.resonanceValue.toInt() }
    val leaderboard = remember(profile, isGuildPassActive) {
        viewModel.buildNeighborhoodLeaderboard(profile)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("codex_inventory_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Adventurer Stats, Guild Rank & Adventurer's Guild Pass Header
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = ElevatedSanctum),
                border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(
                                    id = R.string.codex_rank_title_format,
                                    rank.localizedBadgeLabel().uppercase(),
                                    rank.localizedTitle().uppercase()
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = GuildGold
                            )
                            Text(
                                text = profile?.displayName?.ifBlank { null } ?: stringResource(id = R.string.codex_adventurer_fallback),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Text(
                                text = rank.localizedPerkSummary(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = CyberCyan
                            )
                        }
                        Surface(
                            color = GuildGold,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = stringResource(id = R.string.codex_level_format, level),
                                style = MaterialTheme.typography.labelLarge,
                                color = MidnightAbyss,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(id = R.string.codex_xp_progress_format, xp, 250L - (xp % 250L)),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f, fill = false),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(id = R.string.codex_relic_power_format, equippedPower),
                                style = MaterialTheme.typography.labelMedium,
                                color = GuildGold,
                                maxLines = 1
                            )
                        }
                        LinearProgressIndicator(
                            progress = { xpWithinLevel },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = GuildGold,
                            trackColor = MidnightAbyss
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatPill(
                            modifier = Modifier.weight(1f),
                            value = "${artifacts.size}",
                            label = stringResource(id = R.string.codex_stat_found_artifacts)
                        )
                        StatPill(
                            modifier = Modifier.weight(1f),
                            value = "${badges.size}",
                            label = stringResource(id = R.string.codex_stat_badges_earned)
                        )
                        StatPill(
                            modifier = Modifier.weight(1f),
                            value = "${inventory.size}",
                            label = stringResource(id = R.string.codex_stat_satchel_relics)
                        )
                    }

                    // Suggestion #3: Adventurer's Guild Pass Membership Banner
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = if (isGuildPassActive) ArcaneEmerald.copy(alpha = 0.16f) else MidnightAbyss,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isGuildPassActive) ArcaneEmerald else GuildGold.copy(alpha = 0.55f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WorkspacePremium,
                                    contentDescription = null,
                                    tint = if (isGuildPassActive) ArcaneEmerald else GuildGold,
                                    modifier = Modifier.size(26.dp)
                                )
                                Column {
                                    Text(
                                        text = stringResource(
                                            id = if (isGuildPassActive) {
                                                R.string.codex_guild_pass_active_banner
                                            } else {
                                                R.string.codex_guild_pass_inactive_banner
                                            }
                                        ),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isGuildPassActive) ArcaneEmerald else GuildGold
                                    )
                                    Text(
                                        text = stringResource(id = R.string.codex_guild_pass_sub_perks),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { viewModel.activateGuildPass() },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isGuildPassActive) ArcaneEmerald else GuildGold,
                                    contentColor = MidnightAbyss
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("toggle_guild_pass_button")
                            ) {
                                Text(
                                    text = stringResource(
                                        id = if (isGuildPassActive) R.string.codex_active_short else R.string.codex_activate_short
                                    ),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Clean 3-Tab Sub-Navigation (Gear / Vault / Guild)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("codex_segmented_tabs"),
                shape = RoundedCornerShape(16.dp),
                color = ObsidianSurface,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val tabs = listOf(
                        Triple(0, Icons.Default.Inventory2, stringResource(id = R.string.codex_tab_gear_short)),
                        Triple(1, Icons.Default.MilitaryTech, stringResource(id = R.string.codex_tab_vault_short)),
                        Triple(2, Icons.Default.Group, stringResource(id = R.string.codex_tab_guild_short))
                    )
                    tabs.forEach { (idx, icon, label) ->
                        val isSelected = selectedSection == idx
                        val accent = when (idx) {
                            0 -> GuildGold
                            1 -> CyberCyan
                            else -> ArcaneEmerald
                        }
                        val tag = when (idx) {
                            0 -> "codex_tab_gear"
                            1 -> "codex_tab_vault"
                            else -> "codex_tab_guild"
                        }
                        val countBadge = when (idx) {
                            0 -> inventory.size
                            1 -> artifacts.size + badges.size
                            else -> quests.size
                        }
                        Surface(
                            onClick = { selectedSection = idx },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag(tag),
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) accent.copy(alpha = 0.2f) else Color.Transparent,
                            border = if (isSelected) BorderStroke(1.dp, accent.copy(alpha = 0.7f)) else null
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (isSelected) accent else Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "$label ($countBadge)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) accent else Color.White.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Focused Content based on selected tab (Gear / Vault / Guild)
        when (selectedSection) {
            0 -> {
                // Gear Tab: Live Hero RPG Stats Sheet + Active 3-Slot Loadout + Interactive Relic Upgrade Forge + Satchel Inventory
                item(key = "codex_hero_rpg_stats_sheet") {
                    HeroRpgStatsSheetCard(
                        snapshot = heroRpgSnapshot,
                        style = selectedStyle
                    )
                }

                item(key = "codex_active_gear_loadout") {
                    ActiveGearLoadoutCard(
                        loadout = activeLoadout,
                        onSelectSlotToEquip = {}
                    )
                }

                item(key = "codex_interactive_relic_forge") {
                    InteractiveRelicUpgradeForgeCard(
                        inventory = inventory,
                        style = selectedStyle,
                        onFuseItems = { firstId, secondId ->
                            viewModel.fuseInventoryRelics(firstId, secondId)
                        }
                    )
                }

                if (inventory.isEmpty()) {
                    item {
                        EmptyCodexStateCard(
                            title = stringResource(id = R.string.codex_satchel_empty_title),
                            subtitle = stringResource(id = R.string.codex_satchel_empty_desc)
                        )
                    }
                } else {
                    items(inventory, key = { it.id.ifBlank { it.name } }) { item ->
                        InventoryItemCard(
                            item = item,
                            onToggleEquip = { viewModel.toggleEquipInventoryItem(item) }
                        )
                    }
                }
            }
            1 -> {
                // Vault Tab: Found Artifacts, Earned Badges, Trophy Cards & AI Relic Art Studio
                item {
                    val relicArtState by viewModel.relicArtUiState.collectAsState()
                    val isPaidImageApiApproved by viewModel.isPaidImageApiApproved.collectAsState()
                    val cacheHitsSaved by viewModel.cacheHitsSaved.collectAsState()
                    val walkingStreak by viewModel.walkingStreakState.collectAsState()
                    val lastCapturedPhoto by viewModel.lastCapturedPhoto.collectAsState()
                    ArtifactBadgeVaultComponent(
                        artifacts = artifacts,
                        badges = badges,
                        currentRegionName = regionName,
                        adventurerName = profile?.displayName.orEmpty(),
                        streakDays = walkingStreak.currentStreakDays,
                        lastCapturedPhoto = lastCapturedPhoto,
                        onToggleFavoriteArtifact = { viewModel.toggleFavoriteArtifact(it) },
                        onUpdateArtifactNotes = { id, notes -> viewModel.updateArtifactNotes(id, notes) },
                        onDeleteArtifact = { id -> viewModel.deleteFoundArtifact(id) },
                        onCatalogCustomArtifact = { name, category, landmarkName, inscription, notes ->
                            viewModel.catalogCustomFieldArtifact(
                                name = name,
                                category = category,
                                landmarkName = landmarkName,
                                inscription = inscription,
                                notes = notes
                            )
                        },
                        onNarrateLore = { title, lore ->
                            viewModel.narrateArtifactOrBadgeLore(title, lore)
                        },
                        relicArtUiState = relicArtState,
                        isPaidImageApiApproved = isPaidImageApiApproved,
                        cacheHitsSaved = cacheHitsSaved,
                        onTogglePaidImageApiApproval = { approved ->
                            viewModel.togglePaidImageApiApproval(approved)
                        },
                        onGenerateRelicArtwork = { prompt -> viewModel.generateAiRelicArtwork(prompt) },
                        onEditRelicArtwork = { instruction -> viewModel.editAiRelicArtwork(instruction) },
                        onClearRelicArt = { viewModel.clearRelicArtState() }
                    )
                }
            }
            else -> {
                // Guild Tab: Co-Op Party + Neighborhood Leaderboard + Creator Studio + Journal link + Support
                item {
                    CoOpPartyExpeditionCard(
                        partyCode = partyCode,
                        selectedRole = selectedPartyRole,
                        partyMembers = partyMembers,
                        distanceUnit = walkerPreferences.distanceUnit,
                        isRiddleSolved = isCoOpRiddleSolved,
                        onSelectRole = { viewModel.selectPartyRole(it) },
                        onCyclePartyCode = { viewModel.cyclePartyRoomCode() },
                        onSolveCoOpRiddle = { viewModel.solveCoOpPartyRiddle() }
                    )
                }

                item {
                    NeighborhoodLeaderboardCard(
                        regionName = regionName,
                        standings = leaderboard
                    )
                }

                item {
                    CommunityCreatorQuestStudioCard(
                        defaultNeighborhood = regionName,
                        onPublishQuest = { title, neighborhood, landmark, riddle ->
                            viewModel.publishCreatorQuest(title, neighborhood, landmark, riddle)
                        }
                    )
                }

                item {
                    OutlinedButton(
                        onClick = onOpenQuestJournal,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("open_full_quest_journal_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GuildGold)
                    ) {
                        Icon(
                            imageVector = Icons.Default.HistoryEdu,
                            contentDescription = null,
                            tint = GuildGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(id = R.string.codex_open_full_journal_btn),
                            color = GuildGold,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                item {
                    StaticSupportDevelopmentSectionCard(
                        engagementState = donationEngagementState,
                        onOpenSupportScreen = onOpenDonationDialog
                    )
                }
            }
        }
    }
}

@Composable
private fun CommunityCreatorQuestStudioCard(
    defaultNeighborhood: String,
    onPublishQuest: (title: String, neighborhood: String, landmark: String, riddle: String) -> Unit
) {
    val defaultTitle = stringResource(id = R.string.codex_creator_default_title)
    val defaultLandmark = stringResource(id = R.string.codex_creator_default_landmark)
    val defaultRiddle = stringResource(id = R.string.codex_creator_default_riddle)
    var expanded by rememberSaveable { mutableStateOf(false) }
    var questTitle by rememberSaveable { mutableStateOf(defaultTitle) }
    var neighborhood by rememberSaveable { mutableStateOf(defaultNeighborhood) }
    var landmarkStop by rememberSaveable { mutableStateOf(defaultLandmark) }
    var riddleText by rememberSaveable { mutableStateOf(defaultRiddle) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.55f))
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
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AddLocationAlt,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = stringResource(id = R.string.codex_creator_studio_eyebrow),
                            style = MaterialTheme.typography.labelLarge,
                            color = CyberCyan
                        )
                        Text(
                            text = stringResource(id = R.string.codex_creator_studio_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = { expanded = !expanded },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f)),
                    modifier = Modifier.testTag("toggle_creator_studio_button")
                ) {
                    Text(
                        text = stringResource(id = if (expanded) R.string.codex_creator_hide else R.string.codex_creator_open),
                        color = CyberCyan,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
            }

            Text(
                text = stringResource(id = R.string.codex_creator_studio_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (expanded) {
                OutlinedTextField(
                    value = questTitle,
                    onValueChange = { questTitle = it },
                    label = { Text(stringResource(id = R.string.codex_trail_title_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = landmarkStop,
                    onValueChange = { landmarkStop = it },
                    label = { Text(stringResource(id = R.string.codex_featured_landmark_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = riddleText,
                    onValueChange = { riddleText = it },
                    label = { Text(stringResource(id = R.string.codex_onsite_riddle_label)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onPublishQuest(questTitle, neighborhood, landmarkStop, riddleText)
                        expanded = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("publish_creator_quest_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberCyan,
                        contentColor = MidnightAbyss
                    )
                ) {
                    Text(
                        text = stringResource(id = R.string.codex_publish_trail_btn),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun RelicAlchemyForgeCard(
    relicCount: Int,
    onForgeRelic: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = GuildGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(id = R.string.codex_alchemy_eyebrow),
                        style = MaterialTheme.typography.labelLarge,
                        color = GuildGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(id = R.string.codex_alchemy_reward_badge),
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberCyan,
                    maxLines = 1
                )
            }
            Text(
                text = stringResource(id = R.string.codex_alchemy_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onForgeRelic,
                enabled = relicCount >= 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("forge_legendary_relic_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GuildGold,
                    contentColor = MidnightAbyss
                )
            ) {
                Text(
                    text = if (relicCount >= 2) {
                        stringResource(id = R.string.codex_forge_ready_btn)
                    } else {
                        stringResource(id = R.string.codex_forge_locked_format, 2 - relicCount)
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun CoOpPartyExpeditionCard(
    partyCode: String,
    selectedRole: PartyRole,
    partyMembers: List<PartyMemberStatus>,
    distanceUnit: com.example.model.DistanceUnit = com.example.model.DistanceUnit.METRIC,
    isRiddleSolved: Boolean,
    onSelectRole: (PartyRole) -> Unit,
    onCyclePartyCode: () -> Unit,
    onSolveCoOpRiddle: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(id = R.string.codex_coop_eyebrow),
                        style = MaterialTheme.typography.labelLarge,
                        color = CyberCyan
                    )
                    Text(
                        text = stringResource(id = R.string.codex_party_room_format, partyCode),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = onCyclePartyCode,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f)),
                    modifier = Modifier.testTag("switch_party_room_button")
                ) {
                    Text(stringResource(id = R.string.codex_switch_room_btn), color = CyberCyan, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
            }

            Text(
                text = stringResource(id = R.string.codex_select_party_role),
                style = MaterialTheme.typography.labelMedium,
                color = GuildGold
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PartyRole.entries.forEach { role ->
                    FilterChip(
                        selected = role == selectedRole,
                        onClick = { onSelectRole(role) },
                        label = { Text(role.localizedTitle()) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberCyan.copy(alpha = 0.22f),
                            selectedLabelColor = CyberCyan
                        ),
                        modifier = Modifier.testTag("party_role_${role.id}")
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MidnightAbyss,
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.codex_role_perk_format, selectedRole.localizedPerk()),
                        style = MaterialTheme.typography.labelLarge,
                        color = GuildGold
                    )
                    Text(
                        text = stringResource(id = R.string.codex_clue_specialty_format, selectedRole.localizedClueSpecialty()),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (partyMembers.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = ElevatedSanctum,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SlateCardSurface)
                ) {
                    Text(
                        text = stringResource(id = R.string.codex_party_empty_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            partyMembers.forEach { member ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = ElevatedSanctum,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SlateCardSurface)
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
                                text = stringResource(
                                    id = R.string.codex_member_role_format,
                                    member.name,
                                    member.role.localizedTitle()
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                modifier = Modifier.weight(1f, fill = false),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(
                                    id = R.string.codex_member_distance_ready_text_format,
                                    distanceUnit.formatCompact(member.distanceMetersAway)
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = ArcaneEmerald,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = member.discoveredClue,
                            style = MaterialTheme.typography.bodyMedium,
                            color = GuildGold
                        )
                    }
                }
            }

            Button(
                onClick = onSolveCoOpRiddle,
                enabled = !isRiddleSolved,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("solve_coop_riddle_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRiddleSolved) ArcaneEmerald else CyberCyan,
                    contentColor = MidnightAbyss
                )
            ) {
                Text(
                    text = stringResource(
                        id = if (isRiddleSolved) R.string.codex_coop_solved_btn else R.string.codex_coop_solve_btn
                    ),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun NeighborhoodLeaderboardCard(
    regionName: String,
    standings: List<NeighborhoodStanding>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(id = R.string.codex_leaderboard_eyebrow),
                style = MaterialTheme.typography.labelLarge,
                color = GuildGold
            )
            Text(
                text = stringResource(id = R.string.codex_leaderboard_title_format, regionName),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )

            standings.forEach { entry ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = if (entry.isCurrentUser) GuildGold.copy(alpha = 0.18f) else MidnightAbyss,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (entry.isCurrentUser) GuildGold else SlateCardSurface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = if (entry.rankPosition == 1) GuildGold else SlateCardSurface,
                                shape = CircleShape
                            ) {
                                Text(
                                    text = "#${entry.rankPosition}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (entry.rankPosition == 1) MidnightAbyss else Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Text(
                                    text = entry.explorerName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (entry.isCurrentUser) GuildGold else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = stringResource(id = R.string.codex_leaderboard_stats_format, entry.titleBadge, entry.landmarksCleared),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(id = R.string.codex_xp_score_format, entry.xpScore),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (entry.isCurrentUser) GuildGold else CyberCyan,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatPill(
    modifier: Modifier = Modifier,
    value: String,
    label: String
) {
    Surface(
        modifier = modifier,
        color = MidnightAbyss.copy(alpha = 0.65f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SlateCardSurface)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = GuildGold,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun InventoryItemCard(
    item: InventoryItem,
    onToggleEquip: () -> Unit
) {
    val rarityColor = rarityColor(item.rarity)
    val slot = com.example.model.GearLoadoutEngine.slotForItem(item)
    val perkValue = com.example.model.GearLoadoutEngine.itemPrimaryPerkValue(item, slot)
    val perkLabel = when (slot) {
        com.example.model.LoadoutSlot.RELIC -> stringResource(id = R.string.loadout_perk_xp_format, perkValue)
        com.example.model.LoadoutSlot.TOOL -> stringResource(id = R.string.loadout_perk_radar_format, perkValue)
        com.example.model.LoadoutSlot.CHRONICLE -> stringResource(id = R.string.loadout_perk_res_format, perkValue)
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(
            width = if (item.equipped) 2.dp else 1.dp,
            color = if (item.equipped) GuildGold else rarityColor.copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = rarityColor.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, rarityColor)
                ) {
                    Text(
                        text = "${localizedRarityLabel(item.rarity)} • ${stringResource(id = loadoutSlotTitleRes(slot))}",
                        style = MaterialTheme.typography.labelMedium,
                        color = rarityColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = perkLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = ArcaneEmerald,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = item.name,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )

            Text(
                text = item.loreDescription,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = null,
                        tint = GuildGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = item.originLandmark,
                        style = MaterialTheme.typography.labelMedium,
                        color = GuildGold
                    )
                }

                Button(
                    onClick = onToggleEquip,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (item.equipped) ArcaneEmerald else SlateCardSurface,
                        contentColor = if (item.equipped) MidnightAbyss else Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("equip_item_${item.id}")
                ) {
                    Icon(
                        imageVector = if (item.equipped) Icons.Default.CheckCircle else Icons.Default.Shield,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            id = if (item.equipped) R.string.codex_item_equipped else R.string.codex_item_equip_relic
                        ),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun EarnedBadgeCard(badge: EarnedBadge) {
    val color = rarityColor(badge.rarity)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${localizedRarityLabel(badge.rarity)} • ${localizedBadgeCategoryLabel(badge.category)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = color
                )
                Text(
                    text = badge.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Text(
                    text = badge.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(id = R.string.codex_landmark_prefix_format, badge.landmarkName),
                    style = MaterialTheme.typography.labelMedium,
                    color = GuildGold
                )
            }
        }
    }
}

@Composable
private fun QuestChronicleCard(
    quest: CompletedQuest,
    distanceUnit: com.example.model.DistanceUnit = com.example.model.DistanceUnit.METRIC,
    onShareQuest: () -> Unit
) {
    val isCompleted = quest.status == "COMPLETED"
    val accent = if (isCompleted) ArcaneEmerald else GuildGold
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = accent.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, accent)
                ) {
                    Text(
                        text = stringResource(
                            id = R.string.codex_quest_status_stops_format,
                            if (isCompleted) stringResource(id = R.string.journal_completed_badge) else quest.status,
                            quest.completedStops,
                            quest.landmarksCount
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(
                            id = R.string.codex_quest_xp_dist_text_format,
                            quest.xpEarned,
                            distanceUnit.formatCompact(quest.distanceMeters)
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = GuildGold
                    )
                    IconButton(
                        onClick = onShareQuest
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = stringResource(id = R.string.journal_cd_share),
                            tint = GuildGold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Text(
                text = quest.title,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )

            Text(
                text = quest.regionName,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = quest.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (quest.stopsSummary.isNotEmpty()) {
                Text(
                    text = stringResource(id = R.string.journal_waypoints_format, quest.stopsSummary.joinToString(" → ")),
                    style = MaterialTheme.typography.labelMedium,
                    color = GuildGold
                )
            }
        }
    }
}

@Composable
private fun EmptyCodexStateCard(
    title: String,
    subtitle: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.dp, SlateCardSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = GuildGold,
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun rarityColor(rarity: String): Color = when (rarity) {
    "LEGENDARY" -> GuildGold
    "EPIC" -> NoirCrimson
    "RARE" -> CyberCyan
    else -> ArcaneEmerald
}
