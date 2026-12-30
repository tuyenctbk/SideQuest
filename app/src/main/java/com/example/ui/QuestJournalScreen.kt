package com.example.ui

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CharacterStyle
import com.example.model.CompletedQuest
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElevatedSanctum
import com.example.ui.theme.GuildGold
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SlateCardSurface
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Dedicated 'Quest Journal' screen using a LazyColumn list layout to display the history
 * of completed quests fetched in real time from Cloud Firestore (`/users/{userId}/quests`),
 * including the quest name, location, and date completed.
 */
@Composable
fun QuestJournalScreen(
    viewModel: SideQuestViewModel,
    modifier: Modifier = Modifier,
    onNavigateToMap: () -> Unit = {}
) {
    val context = LocalContext.current
    val completedQuests by viewModel.completedQuestsState.collectAsState()
    val allQuests by viewModel.questsState.collectAsState()
    val currentRegion by viewModel.regionName.collectAsState()
    val activeStoryState by viewModel.expeditionStoryState.collectAsState()
    val walkingStreakState by viewModel.walkingStreakState.collectAsState()
    val walkerPreferences by viewModel.walkerPreferences.collectAsState()
    val savedWalkPlans by viewModel.savedWalkPlans.collectAsState()
    val weeklyGoalsState by viewModel.weeklyGoalsState.collectAsState()
    val dailyBountiesState by viewModel.dailyBountiesState.collectAsState()
    val selectedStyle by viewModel.selectedStyle.collectAsState()
    val landmarks by viewModel.landmarks.collectAsState()
    val userCoordinates by viewModel.userCoordinates.collectAsState()
    val profile by viewModel.profileState.collectAsState()

    QuestJournalContent(
        completedQuests = completedQuests,
        allQuests = allQuests,
        activeStoryState = activeStoryState,
        walkingStreakState = walkingStreakState,
        weeklyGoalsState = weeklyGoalsState,
        dailyBountiesState = dailyBountiesState,
        distanceUnit = walkerPreferences.distanceUnit,
        savedPlans = savedWalkPlans,
        selectedStyle = selectedStyle,
        availableLandmarks = landmarks,
        baseLatitude = userCoordinates.first,
        baseLongitude = userCoordinates.second,
        adventurerName = profile?.displayName.orEmpty(),
        defaultLocation = currentRegion,
        onLogCompletedQuest = { name, location, summary ->
            viewModel.logCompletedQuestToJournal(
                questName = name,
                location = location,
                summary = summary
            )
        },
        onCompleteActiveQuest = { quest ->
            viewModel.completeQuestById(quest)
        },
        onDeleteQuest = { questId ->
            viewModel.deleteQuestFromJournal(questId)
        },
        onNarrateQuest = { quest ->
            viewModel.narrateArtifactOrBadgeLore(
                title = quest.questName,
                loreText = context.getString(R.string.journal_chronicle_narration_format, quest.location, quest.summary)
            )
        },
        onClaimWeeklyGoal = { goal -> viewModel.claimWeeklyGoalReward(goal) },
        onClaimDailyBounty = { id -> viewModel.claimDailyBountyReward(id) },
        onClaimDailyAllClear = { viewModel.claimDailyBountyAllClearBonus() },
        onSavePlannedWalk = { plan -> viewModel.saveFavoriteWalkPlan(plan) },
        onDeleteSavedWalk = { id -> viewModel.deleteSavedWalkPlan(id) },
        onStartPlannedWalk = { plan ->
            viewModel.applyCustomWalkPlan(plan)
            onNavigateToMap()
        },
        onNavigateToMap = onNavigateToMap,
        modifier = modifier
    )
}

@Composable
fun QuestJournalContent(
    completedQuests: List<CompletedQuest>,
    allQuests: List<CompletedQuest> = completedQuests,
    activeStoryState: com.example.model.ExpeditionStoryState = com.example.model.ExpeditionStoryState(),
    walkingStreakState: com.example.model.WalkingStreakState = com.example.model.WalkingStreakState(),
    weeklyGoalsState: com.example.model.WeeklyGoalsState = com.example.model.WeeklyGoalsState(),
    dailyBountiesState: com.example.model.DailyBountiesState = com.example.model.DailyBountiesState(),
    distanceUnit: com.example.model.DistanceUnit = com.example.model.DistanceUnit.METRIC,
    savedPlans: List<com.example.model.SavedWalkPlan> = emptyList(),
    selectedStyle: CharacterStyle = CharacterStyle.CYBERPUNK_SCOUT,
    availableLandmarks: List<com.example.model.RealLandmark> = emptyList(),
    baseLatitude: Double = 37.7955,
    baseLongitude: Double = -122.3937,
    adventurerName: String = "",
    defaultLocation: String = "",
    onLogCompletedQuest: (questName: String, location: String, summary: String) -> Unit = { _, _, _ -> },
    onCompleteActiveQuest: (CompletedQuest) -> Unit = {},
    onDeleteQuest: (String) -> Unit = {},
    onNarrateQuest: (CompletedQuest) -> Unit = {},
    onClaimWeeklyGoal: (com.example.model.WeeklyGoalType) -> Unit = {},
    onClaimDailyBounty: (String) -> Unit = {},
    onClaimDailyAllClear: () -> Unit = {},
    onSavePlannedWalk: (com.example.model.CustomWalkPlan) -> Unit = {},
    onDeleteSavedWalk: (String) -> Unit = {},
    onStartPlannedWalk: (com.example.model.CustomWalkPlan) -> Unit = {},
    onNavigateToMap: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val defaultQuestTitle = stringResource(id = R.string.journal_default_quest_name)
    val defaultExplorerName = stringResource(id = R.string.journal_default_explorer)
    val resolvedExplorerName = adventurerName.ifBlank { defaultExplorerName }
    val defaultLoc = defaultLocation.ifBlank { stringResource(id = R.string.journal_default_location) }
    val defaultSummaryText = stringResource(id = R.string.journal_default_summary)
    var selectedJournalTab by rememberSaveable { mutableIntStateOf(0) }
    var showOnlyCompleted by rememberSaveable { mutableStateOf(true) }
    var selectedStyleFilter by rememberSaveable { mutableStateOf("ALL") }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showLogQuestForm by rememberSaveable { mutableStateOf(false) }
    var showStreakModal by rememberSaveable { mutableStateOf(false) }
    var showWalkPlannerSheet by rememberSaveable { mutableStateOf(false) }
    var activeTrophyCardData by remember { mutableStateOf<com.example.util.TrophyCardData?>(null) }

    var newQuestName by rememberSaveable { mutableStateOf(defaultQuestTitle) }
    var newQuestLocation by rememberSaveable(defaultLoc) { mutableStateOf(defaultLoc) }
    var newQuestSummary by rememberSaveable { mutableStateOf(defaultSummaryText) }

    val baseQuests = if (showOnlyCompleted) {
        if (completedQuests.isNotEmpty()) completedQuests else allQuests.filter { it.status == "COMPLETED" }
    } else {
        allQuests
    }

    val filteredQuests = remember(baseQuests, selectedStyleFilter, searchQuery) {
        baseQuests.filter { quest ->
            val matchesStyle = selectedStyleFilter == "ALL" || quest.characterStyle == selectedStyleFilter
            val query = searchQuery.trim()
            val matchesSearch = query.isBlank() ||
                quest.questName.contains(query, ignoreCase = true) ||
                quest.location.contains(query, ignoreCase = true) ||
                quest.summary.contains(query, ignoreCase = true) ||
                quest.stopsSummary.any { it.contains(query, ignoreCase = true) }
            matchesStyle && matchesSearch
        }
    }

    val activeQuestsCount = remember(allQuests) {
        allQuests.count { it.status != "COMPLETED" }
    }
    val totalCompletedCount = remember(completedQuests, allQuests) {
        maxOf(completedQuests.size, allQuests.count { it.status == "COMPLETED" })
    }
    val totalXpEarned = remember(completedQuests) {
        completedQuests.sumOf { it.xpEarned }
    }
    val totalDistanceMeters = remember(completedQuests) {
        completedQuests.sumOf { it.distanceMeters }
    }
    val journalAnalytics = remember(completedQuests, allQuests, activeStoryState) {
        com.example.model.JournalChronicleAnalytics.computeAnalytics(
            completedQuests = completedQuests,
            allQuests = allQuests,
            activeStoryState = activeStoryState
        )
    }
    val monthlyRecap = remember(completedQuests, walkingStreakState.currentStreakDays, activeStoryState, defaultLoc) {
        com.example.model.MonthlyRecapEngine.computeCurrentMonth(
            completedQuests = completedQuests,
            streakDays = walkingStreakState.currentStreakDays,
            activeStoryState = activeStoryState,
            defaultRegion = defaultLoc
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("quest_journal_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Quest Journal Header & Firestore Summary Stats
        item(key = "quest_journal_header") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quest_journal_header_card"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = ElevatedSanctum),
                border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.55f))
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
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
                                    imageVector = Icons.Default.HistoryEdu,
                                    contentDescription = stringResource(id = R.string.journal_cd_back),
                                    tint = GuildGold,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = stringResource(id = R.string.journal_subtitle),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CyberCyan
                                )
                                Text(
                                    text = stringResource(id = R.string.journal_title),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Button(
                            onClick = { showLogQuestForm = !showLogQuestForm },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GuildGold,
                                contentColor = MidnightAbyss
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("toggle_log_completed_quest_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddTask,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (showLogQuestForm) stringResource(id = R.string.action_close) else stringResource(id = R.string.journal_log_manual_btn),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    Text(
                        text = stringResource(id = R.string.journal_ledger_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        JournalMetricPill(
                            modifier = Modifier.weight(1f),
                            value = "$totalCompletedCount",
                            label = stringResource(id = R.string.journal_quests_completed),
                            accentColor = ArcaneEmerald
                        )
                        JournalMetricPill(
                            modifier = Modifier.weight(1f),
                            value = "+$totalXpEarned",
                            label = stringResource(id = R.string.journal_xp_label),
                            accentColor = GuildGold
                        )
                        JournalMetricPill(
                            modifier = Modifier.weight(1f),
                            value = distanceUnit.formatCompact(totalDistanceMeters),
                            label = stringResource(id = R.string.journal_distance_walked),
                            accentColor = CyberCyan
                        )
                    }

                    OutlinedButton(
                        onClick = { showWalkPlannerSheet = true },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("journal_plan_walk_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Route,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(id = R.string.walk_planner_journal_btn),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = CyberCyan
                        )
                    }

                    AnimatedVisibility(visible = showLogQuestForm) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            color = ObsidianSurface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.55f))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = stringResource(id = R.string.journal_record_title),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CyberCyan
                                )
                                OutlinedTextField(
                                    value = newQuestName,
                                    onValueChange = { newQuestName = it },
                                    label = { Text(stringResource(id = R.string.journal_quest_name_label)) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberCyan,
                                        unfocusedBorderColor = SlateCardSurface,
                                        focusedContainerColor = MidnightAbyss,
                                        unfocusedContainerColor = MidnightAbyss
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("quest_journal_name_input")
                                )
                                OutlinedTextField(
                                    value = newQuestLocation,
                                    onValueChange = { newQuestLocation = it },
                                    label = { Text(stringResource(id = R.string.journal_location_label)) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberCyan,
                                        unfocusedBorderColor = SlateCardSurface,
                                        focusedContainerColor = MidnightAbyss,
                                        unfocusedContainerColor = MidnightAbyss
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("quest_journal_location_input")
                                )
                                OutlinedTextField(
                                    value = newQuestSummary,
                                    onValueChange = { newQuestSummary = it },
                                    label = { Text(stringResource(id = R.string.journal_summary_label)) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberCyan,
                                        unfocusedBorderColor = SlateCardSurface,
                                        focusedContainerColor = MidnightAbyss,
                                        unfocusedContainerColor = MidnightAbyss
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("quest_journal_summary_input")
                                )
                                Button(
                                    onClick = {
                                        onLogCompletedQuest(
                                            newQuestName,
                                            newQuestLocation,
                                            newQuestSummary
                                        )
                                        showLogQuestForm = false
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("submit_completed_quest_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ArcaneEmerald,
                                        contentColor = MidnightAbyss
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(id = R.string.journal_save_firestore_btn),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 1A. Streamlined 3-Tab Journal Navigation Bar (Chronicles, Goals & Stats, Saved Walks)
        item(key = "quest_journal_section_tabs") {
            JournalSectionTabBar(
                selectedTab = selectedJournalTab,
                chroniclesCount = totalCompletedCount,
                savedWalksCount = savedPlans.size,
                onSelectTab = { selectedJournalTab = it }
            )
        }

        when (selectedJournalTab) {
            // TAB 0: CHRONICLES (Search/Filter + Visual Memory Cards)
            0 -> {
                item(key = "quest_journal_filters") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text(stringResource(id = R.string.journal_search_placeholder)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = stringResource(id = R.string.journal_cd_search),
                                    tint = GuildGold
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = stringResource(id = R.string.journal_cd_clear_search),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GuildGold,
                                unfocusedBorderColor = SlateCardSurface,
                                focusedContainerColor = ObsidianSurface,
                                unfocusedContainerColor = ObsidianSurface
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quest_journal_search_input")
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = showOnlyCompleted,
                                onClick = { showOnlyCompleted = true },
                                label = { Text(stringResource(id = R.string.journal_completed_history_format, totalCompletedCount)) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ArcaneEmerald.copy(alpha = 0.22f),
                                    selectedLabelColor = ArcaneEmerald
                                ),
                                modifier = Modifier.testTag("filter_completed_quests_chip")
                            )

                            FilterChip(
                                selected = !showOnlyCompleted,
                                onClick = { showOnlyCompleted = false },
                                label = {
                                    Text(
                                        if (activeQuestsCount > 0) {
                                            stringResource(id = R.string.journal_all_quests_active_format, allQuests.size, activeQuestsCount)
                                        } else {
                                            stringResource(id = R.string.journal_all_quests_format, allQuests.size)
                                        }
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.HistoryEdu,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GuildGold.copy(alpha = 0.22f),
                                    selectedLabelColor = GuildGold
                                ),
                                modifier = Modifier.testTag("filter_all_quests_chip")
                            )

                            FilterChip(
                                selected = selectedStyleFilter == "ALL",
                                onClick = { selectedStyleFilter = "ALL" },
                                label = { Text(stringResource(id = R.string.journal_all_personas)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberCyan.copy(alpha = 0.22f),
                                    selectedLabelColor = CyberCyan
                                )
                            )

                            CharacterStyle.entries.forEach { style ->
                                FilterChip(
                                    selected = selectedStyleFilter == style.id,
                                    onClick = {
                                        selectedStyleFilter = if (selectedStyleFilter == style.id) "ALL" else style.id
                                    },
                                    label = { Text(style.localizedTitle()) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CyberCyan.copy(alpha = 0.22f),
                                        selectedLabelColor = CyberCyan
                                    )
                                )
                            }
                        }
                    }
                }

                if (filteredQuests.isEmpty()) {
                    item(key = "quest_journal_empty_state") {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quest_journal_empty_card"),
                            shape = RoundedCornerShape(18.dp),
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
                                Icon(
                                    imageVector = Icons.Default.HistoryEdu,
                                    contentDescription = null,
                                    tint = GuildGold,
                                    modifier = Modifier.size(40.dp)
                                )
                                Text(
                                    text = stringResource(
                                        id = if (searchQuery.isNotBlank()) R.string.journal_empty_search_title else R.string.journal_empty_completed_title
                                    ),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = stringResource(
                                        id = if (searchQuery.isNotBlank()) R.string.journal_empty_search_desc else R.string.journal_empty_completed_desc
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(
                                        onClick = { showLogQuestForm = true },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, GuildGold)
                                    ) {
                                        Text(stringResource(id = R.string.journal_log_completed_btn), color = GuildGold)
                                    }
                                    Button(
                                        onClick = onNavigateToMap,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CyberCyan,
                                            contentColor = MidnightAbyss
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Map,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(stringResource(id = R.string.journal_explore_map_btn))
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(
                        items = filteredQuests,
                        key = { quest -> quest.id.ifBlank { "${quest.title}_${quest.regionName}" } }
                    ) { quest ->
                        QuestJournalEntryCard(
                            quest = quest,
                            distanceUnit = distanceUnit,
                            onNarrateQuest = { onNarrateQuest(quest) },
                            onOpenTrophyCard = {
                                val persona = CharacterStyle.fromId(quest.characterStyle)
                                activeTrophyCardData = com.example.util.TrophyCardData.ExpeditionCard(
                                    title = quest.questName,
                                    regionName = quest.location,
                                    styleTitle = persona.title,
                                    xpEarned = quest.xpEarned,
                                    distanceMeters = quest.distanceMeters,
                                    stopsCount = quest.landmarksCount.toInt().coerceAtLeast(1),
                                    summary = quest.summary,
                                    stopsSummary = quest.stopsSummary,
                                    endingTrait = com.example.model.JournalChronicleAnalytics.extractStoryEndingTrait(quest.summary),
                                    adventurerName = adventurerName,
                                    streakDays = walkingStreakState.currentStreakDays
                                )
                            },
                            onShareQuest = {
                                val formattedDate = formatQuestCompletionDate(
                                    timestamp = quest.completedAt,
                                    justNowLabel = context.getString(R.string.journal_synced_just_now),
                                    recentlyLabel = context.getString(R.string.journal_completed_recently)
                                )
                                val waypointsText = quest.stopsSummary.joinToString(" → ").ifBlank { "—" }
                                val shareBody = context.getString(
                                    R.string.journal_share_body_text_format,
                                    quest.questName,
                                    quest.location,
                                    formattedDate,
                                    quest.xpEarned,
                                    distanceUnit.formatShort(quest.distanceMeters),
                                    quest.completedStops,
                                    quest.landmarksCount,
                                    waypointsText,
                                    quest.summary
                                )
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, shareBody)
                                }
                                try {
                                    context.startActivity(
                                        Intent.createChooser(sendIntent, context.getString(R.string.journal_share_chooser))
                                    )
                                } catch (_: Exception) {
                                }
                            },
                            onCompleteActiveQuest = { onCompleteActiveQuest(quest) },
                            onDeleteQuest = {
                                if (quest.id.isNotBlank()) {
                                    onDeleteQuest(quest.id)
                                }
                            }
                        )
                    }
                }
            }

            // TAB 1: GOALS & STATS (Monthly Recap Trophy Card + Streak + Weekly Goals + Visual Analytics)
            1 -> {
                item(key = "quest_journal_monthly_recap") {
                    MonthlyWalkingRecapCard(
                        recap = monthlyRecap,
                        distanceUnit = distanceUnit,
                        onOpenTrophyCard = {
                            activeTrophyCardData = com.example.util.TrophyCardData.MonthlyRecapCard(
                                monthLabel = monthlyRecap.monthLabel,
                                walksCompleted = monthlyRecap.walksCompleted,
                                distanceFormatted = distanceUnit.formatCompact(monthlyRecap.totalDistanceMeters),
                                totalXpEarned = monthlyRecap.totalXpEarned,
                                stopsCleared = monthlyRecap.stopsCleared,
                                uniqueRegions = monthlyRecap.uniqueRegions,
                                topRegion = monthlyRecap.topRegion,
                                dominantTrait = monthlyRecap.dominantTrait,
                                highlights = monthlyRecap.highlights,
                                adventurerName = resolvedExplorerName,
                                streakDays = walkingStreakState.currentStreakDays
                            )
                        }
                    )
                }

                item(key = "quest_journal_streak") {
                    WalkingStreakSummaryCard(
                        streakState = walkingStreakState,
                        onOpenDetails = { showStreakModal = true }
                    )
                }

                item(key = "quest_journal_daily_bounties") {
                    DailyBountiesCard(
                        state = dailyBountiesState,
                        streakDays = walkingStreakState.currentStreakDays,
                        distanceUnit = distanceUnit,
                        onClaimChallenge = onClaimDailyBounty,
                        onClaimAllClearBonus = onClaimDailyAllClear
                    )
                }

                item(key = "quest_journal_weekly_goals") {
                    WeeklyGoalsCard(
                        state = weeklyGoalsState,
                        distanceUnit = distanceUnit,
                        onClaimGoalReward = onClaimWeeklyGoal
                    )
                }

                item(key = "quest_journal_analytics") {
                    JournalVisualStatsDashboard(
                        analytics = journalAnalytics,
                        distanceUnit = distanceUnit
                    )
                }
            }

            // TAB 2: SAVED WALKS (Reusable Planned Routes + Quick Replay)
            else -> {
                if (savedPlans.isEmpty()) {
                    item(key = "quest_journal_saved_walks_empty") {
                        SavedWalksEmptyCard(
                            onOpenWalkPlanner = { showWalkPlannerSheet = true }
                        )
                    }
                } else {
                    items(
                        items = savedPlans,
                        key = { plan -> "saved_walk_${plan.id}" }
                    ) { plan ->
                        SavedWalkMemoryCard(
                            plan = plan,
                            distanceUnit = distanceUnit,
                            onReplayWalk = {
                                val customPlan = plan.toCustomPlan(
                                    style = selectedStyle,
                                    baseLatitude = baseLatitude,
                                    baseLongitude = baseLongitude,
                                    availableLandmarks = availableLandmarks
                                )
                                onStartPlannedWalk(customPlan)
                            },
                            onDeleteWalk = { onDeleteSavedWalk(plan.id) }
                        )
                    }
                }
            }
        }
    }

    if (showStreakModal) {
        WalkingStreakModalSheet(
            streakState = walkingStreakState,
            onDismiss = { showStreakModal = false }
        )
    }

    if (showWalkPlannerSheet) {
        WalkPlannerModalSheet(
            regionName = defaultLoc,
            baseLatitude = baseLatitude,
            baseLongitude = baseLongitude,
            style = selectedStyle,
            availableLandmarks = availableLandmarks,
            distanceUnit = distanceUnit,
            savedPlans = savedPlans,
            onSavePlan = onSavePlannedWalk,
            onDeleteSavedPlan = onDeleteSavedWalk,
            onStartPlannedWalk = onStartPlannedWalk,
            onDismiss = { showWalkPlannerSheet = false }
        )
    }

    activeTrophyCardData?.let { cardData ->
        TrophyCardPreviewDialog(
            cardData = cardData,
            onDismiss = { activeTrophyCardData = null }
        )
    }
}

@Composable
fun QuestJournalEntryCard(
    quest: CompletedQuest,
    distanceUnit: com.example.model.DistanceUnit = com.example.model.DistanceUnit.METRIC,
    onNarrateQuest: () -> Unit = {},
    onOpenTrophyCard: () -> Unit = {},
    onShareQuest: () -> Unit = {},
    onCompleteActiveQuest: () -> Unit = {},
    onDeleteQuest: () -> Unit = {}
) {
    val isCompleted = quest.status == "COMPLETED"
    val statusAccent = if (isCompleted) ArcaneEmerald else GuildGold
    val persona = remember(quest.characterStyle) { CharacterStyle.fromId(quest.characterStyle) }
    val justNowLabel = stringResource(id = R.string.journal_synced_just_now)
    val recentlyLabel = stringResource(id = R.string.journal_completed_recently)
    val formattedDate = remember(quest.updatedAt, quest.createdAt, justNowLabel, recentlyLabel) {
        formatQuestCompletionDate(quest.completedAt, justNowLabel, recentlyLabel)
    }
    val safeTagSuffix = quest.id.ifBlank { quest.questName.hashCode().toString() }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quest_journal_item_$safeTagSuffix"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.dp, statusAccent.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Visual memory card header accent strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(statusAccent, CyberCyan.copy(alpha = 0.7f), GuildGold.copy(alpha = 0.35f))
                        )
                    )
            )
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
            // Top Row: Status Badge + Persona Archetype + XP & Distance
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = statusAccent.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, statusAccent)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = statusAccent,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (isCompleted) {
                                    stringResource(id = R.string.journal_completed_badge)
                                } else {
                                    stringResource(
                                        id = R.string.journal_in_progress_format,
                                        quest.completedStops,
                                        quest.landmarksCount
                                    )
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = statusAccent,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        color = CyberCyan.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = persona.localizedTitle(),
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(id = R.string.journal_xp_badge_format, quest.xpEarned),
                    style = MaterialTheme.typography.labelLarge,
                    color = GuildGold,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }

            // 1. QUEST NAME (Title) + Branching Story Ending Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = quest.questName.ifBlank { stringResource(id = R.string.journal_untitled_quest) },
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quest_journal_item_name_$safeTagSuffix")
                )
                val endingTrait = com.example.model.JournalChronicleAnalytics.extractStoryEndingTrait(quest.summary)
                if (endingTrait != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    StoryTraitPill(trait = endingTrait)
                }
            }

            // 2. LOCATION & 3. DATE COMPLETED Metadata Box
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = ElevatedSanctum,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, SlateCardSurface)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Location Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = stringResource(id = R.string.journal_cd_location),
                            tint = CyberCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(id = R.string.journal_location_field_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = quest.location.ifBlank { stringResource(id = R.string.journal_local_sector) },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.testTag("quest_journal_item_location_$safeTagSuffix")
                            )
                        }
                    }

                    HorizontalDivider(color = SlateCardSurface.copy(alpha = 0.6f))

                    // Date Completed & Walking Stats Row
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
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = stringResource(id = R.string.journal_cd_date_completed),
                                tint = GuildGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Column {
                                Text(
                                    text = stringResource(
                                        id = if (isCompleted) R.string.journal_date_completed_label else R.string.journal_started_on_label
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formattedDate,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = GuildGold,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.testTag("quest_journal_item_date_$safeTagSuffix")
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                                contentDescription = null,
                                tint = ArcaneEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${distanceUnit.formatCompact(quest.distanceMeters)} • ${quest.completedStops}/${quest.landmarksCount}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ArcaneEmerald
                            )
                        }
                    }
                }
            }

            // Quest Narrative Summary
            if (quest.summary.isNotBlank()) {
                Text(
                    text = quest.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Landmarks / Waypoints Visited
            if (quest.stopsSummary.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = null,
                        tint = GuildGold,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = stringResource(id = R.string.journal_waypoints_format, quest.stopsSummary.joinToString(" → ")),
                        style = MaterialTheme.typography.labelMedium,
                        color = GuildGold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Action Bar: Narrate, Share, Complete (if active), Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onNarrateQuest,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.5f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("quest_journal_narrate_$safeTagSuffix")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = stringResource(id = R.string.journal_cd_narrate),
                            tint = GuildGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(id = R.string.journal_narrate_btn),
                            style = MaterialTheme.typography.labelMedium,
                            color = GuildGold
                        )
                    }

                    if (!isCompleted) {
                        Button(
                            onClick = onCompleteActiveQuest,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ArcaneEmerald,
                                contentColor = MidnightAbyss
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("quest_journal_complete_$safeTagSuffix")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(id = R.string.journal_mark_complete_btn),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenTrophyCard,
                        modifier = Modifier.testTag("quest_journal_trophy_card_$safeTagSuffix")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Style,
                            contentDescription = stringResource(id = R.string.trophy_create_card_btn),
                            tint = GuildGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onShareQuest,
                        modifier = Modifier.testTag("quest_journal_share_$safeTagSuffix")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = stringResource(id = R.string.journal_cd_share),
                            tint = CyberCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (quest.id.isNotBlank()) {
                        IconButton(
                            onClick = onDeleteQuest,
                            modifier = Modifier.testTag("quest_journal_delete_$safeTagSuffix")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = stringResource(id = R.string.journal_cd_delete),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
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
private fun JournalMetricPill(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    accentColor: Color
) {
    Surface(
        modifier = modifier,
        color = MidnightAbyss.copy(alpha = 0.7f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

fun formatQuestCompletionDate(
    timestamp: Timestamp?,
    justNowLabel: String = "Synced • Just now",
    recentlyLabel: String = "Completed recently"
): String {
    if (timestamp == null) return justNowLabel
    return try {
        val formatter = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault())
        formatter.format(timestamp.toDate())
    } catch (_: Exception) {
        recentlyLabel
    }
}
