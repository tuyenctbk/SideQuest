package com.example.ui

import android.Manifest
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.DungeonMasterAiRepository
import com.example.model.CharacterStyle
import com.example.model.ExpeditionStoryState
import com.example.model.LandmarkCategory
import com.example.model.RealLandmark
import com.example.model.StoryChoiceOption
import com.example.model.VisionScanResult
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElevatedSanctum
import com.example.ui.theme.GuildGold
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.VictorianAmber
import com.example.util.LiveNavigationState
import com.example.util.WaypointCuePlayer
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun QuestMapScreen(
    viewModel: SideQuestViewModel,
    onOpenDungeonMasterChat: () -> Unit,
    onOpenDonationDialog: () -> Unit = {},
    onOpenQuestJournal: () -> Unit = {},
    onOpenCodex: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val selectedStyle by viewModel.selectedStyle.collectAsState()
    val heroRpgSnapshot by viewModel.heroRpgSnapshot.collectAsState()
    val districtMasterySnapshot by viewModel.districtMasterySnapshot.collectAsState()
    val regionName by viewModel.regionName.collectAsState()
    val landmarks by viewModel.landmarks.collectAsState()
    val selectedIndex by viewModel.selectedLandmarkIndex.collectAsState()
    val activeLandmark = landmarks.getOrNull(selectedIndex)
    val questTitle by viewModel.activeQuestTitle.collectAsState()
    val isGenerating by viewModel.isGeneratingQuest.collectAsState()
    val isScanningVision by viewModel.isScanningVision.collectAsState()
    val lastVisionScan by viewModel.lastVisionScanResult.collectAsState()
    val dailyBounties by viewModel.dailyBounties.collectAsState()
    val dailyBountiesState by viewModel.dailyBountiesState.collectAsState()
    val tavernVouchers by viewModel.tavernVouchers.collectAsState()
    val dailyWalkMeters by viewModel.dailyWalkMetersLogged.collectAsState()
    val isPocketWalkActive by viewModel.isPocketWalkModeActive.collectAsState()
    val pocketWalkPacePreset by viewModel.pocketWalkPacePreset.collectAsState()
    val isAutoTurnCueEnabled by viewModel.isAutoTurnCueEnabled.collectAsState()
    val isRestBreakDismissed by viewModel.isRestBreakDismissed.collectAsState()
    val pocketWalkStartEpochMs by viewModel.pocketWalkStartEpochMs.collectAsState()
    val pocketWalkSessionMeters by viewModel.pocketWalkSessionMeters.collectAsState()
    val isOfflineCached by viewModel.isOfflinePackCached.collectAsState()
    val activeAtmosphere by viewModel.activeAtmosphereEvent.collectAsState()
    val autoNarrate by viewModel.voiceNarrator.autoNarrate.collectAsState()
    val isSpeaking by viewModel.voiceNarrator.isSpeaking.collectAsState()
    val liveNavState by viewModel.liveNavState.collectAsState()
    val storyState by viewModel.expeditionStoryState.collectAsState()
    val walkingStreakState by viewModel.walkingStreakState.collectAsState()
    val walkerPreferences by viewModel.walkerPreferences.collectAsState()
    val savedWalkPlans by viewModel.savedWalkPlans.collectAsState()
    val activeExpeditionRecap by viewModel.activeExpeditionRecap.collectAsState()
    val userCoordinates by viewModel.userCoordinates.collectAsState()
    val lastCapturedPhoto by viewModel.lastCapturedPhoto.collectAsState()
    val lastPhotoProofSource by viewModel.lastPhotoProofSource.collectAsState()
    val profile by viewModel.profileState.collectAsState()
    val partyMembers by viewModel.partyMembers.collectAsState()
    val sharedPartyPings by viewModel.sharedPartyPings.collectAsState()
    val hapticFeedback = LocalHapticFeedback.current

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var mapZoomLevel by rememberSaveable { mutableFloatStateOf(1f) }
    var isStopSheetExpanded by rememberSaveable { mutableStateOf(false) }
    var isPartyRadarExpanded by rememberSaveable { mutableStateOf(false) }
    var isDailyBountiesExpanded by rememberSaveable { mutableStateOf(false) }
    var selectedLandmarkCategoryFilterName by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedLandmarkCategoryFilter = remember(selectedLandmarkCategoryFilterName) {
        selectedLandmarkCategoryFilterName?.let { id ->
            LandmarkCategory.entries.firstOrNull { it.id.equals(id, ignoreCase = true) }
        }
    }
    var isHudCollapsed by rememberSaveable { mutableStateOf(false) }
    var showExpeditionHub by rememberSaveable { mutableStateOf(false) }
    var expeditionHubInitialTab by rememberSaveable { mutableIntStateOf(0) }
    var showStreakModal by rememberSaveable { mutableStateOf(false) }
    var showWalkPlannerSheet by rememberSaveable { mutableStateOf(false) }
    var activeTrophyCardData by remember { mutableStateOf<com.example.util.TrophyCardData?>(null) }
    var wasInArrivalZoneForStop by remember(selectedIndex) { mutableStateOf(false) }
    var hadApproachCueForStop by remember(selectedIndex) { mutableStateOf(false) }

    LaunchedEffect(activeExpeditionRecap != null, walkerPreferences.hapticsEnabled) {
        if (activeExpeditionRecap != null && walkerPreferences.hapticsEnabled) {
            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    LaunchedEffect(
        liveNavState.distanceToTargetMeters,
        liveNavState.isWithinArrivalZone,
        selectedIndex,
        walkerPreferences.hapticsEnabled,
        autoNarrate
    ) {
        if (liveNavState.isWithinArrivalZone && !wasInArrivalZoneForStop) {
            WaypointCuePlayer.playArrivalChime()
            if (walkerPreferences.hapticsEnabled) {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                delay(140L)
                hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            if (autoNarrate) {
                viewModel.voiceNarrator.speak(
                    text = context.getString(
                        R.string.map_arrival_chime_announcement,
                        activeLandmark?.name ?: context.getString(R.string.map_arrival_chime_title)
                    ),
                    style = selectedStyle,
                    title = context.getString(R.string.map_arrival_chime_title)
                )
            }
            wasInArrivalZoneForStop = true
            hadApproachCueForStop = true
        } else if (!liveNavState.isWithinArrivalZone) {
            wasInArrivalZoneForStop = false
            if (liveNavState.distanceToTargetMeters in 46..120 && !hadApproachCueForStop) {
                WaypointCuePlayer.playApproachCue()
                if (walkerPreferences.hapticsEnabled) {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                hadApproachCueForStop = true
            }
        }
    }

    // Lifecycle-aware GPS proximity & compass heading tracking
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.startLiveNavigationTracking()
                Lifecycle.Event.ON_STOP -> viewModel.stopLiveNavigationTracking()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        viewModel.startLiveNavigationTracking()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.stopLiveNavigationTracking()
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.startLiveNavigationTracking()
            viewModel.scanRealDeviceGps()
        } else {
            viewModel.toggleIndoorNavigationFallback()
        }
    }

    val cameraPreviewLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            viewModel.scanLandmarkPhotoWithGemini(bitmap, com.example.model.PhotoProofSource.CAMERA)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraPreviewLauncher.launch(null)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val decoded = BitmapFactory.decodeStream(stream)
                    if (decoded != null) {
                        viewModel.scanLandmarkPhotoWithGemini(decoded, com.example.model.PhotoProofSource.GALLERY)
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    val clearedCount = landmarks.count { it.isCleared }
    val branchingChoices = remember(activeLandmark, selectedStyle, storyState) {
        if (activeLandmark != null) {
            viewModel.getBranchingChoicesForLandmark(activeLandmark)
        } else {
            emptyList()
        }
    }
    val localizedStyleTitle = stringResource(id = styleTitleStringRes(selectedStyle))

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightAbyss)
            .testTag("quest_map_list")
    ) {
        val maxSheetExpandedHeight = (maxHeight * 0.58f).coerceIn(260.dp, 540.dp)

        // LAYER 1: Full-Bleed Interactive Map Canvas with Live GPS, Party Blips & Shared Pings
        FullBleedQuestMapCanvas(
            landmarks = landmarks,
            selectedIndex = selectedIndex,
            style = selectedStyle,
            zoomLevel = mapZoomLevel,
            liveNavState = liveNavState,
            onSelectIndex = { idx ->
                viewModel.selectLandmark(idx)
            },
            modifier = Modifier.fillMaxSize(),
            partyMembers = partyMembers,
            sharedPartyPings = sharedPartyPings
        )

        // LAYER 2: Slim Floating Top HUD Overlay (collapsible for unobstructed map view)
        AnimatedVisibility(
            visible = !isHudCollapsed,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 720.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
            // Row 2A: Compact Quest Title / Region Pill + Quick Action Controls
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ObsidianSurface.copy(alpha = 0.90f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                expeditionHubInitialTab = 0
                                showExpeditionHub = true
                            }
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                            .testTag("hud_region_pill")
                    ) {
                        Text(
                            text = questTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$regionName • $clearedCount/${landmarks.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GuildGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = { viewModel.togglePocketWalkMode() },
                        modifier = Modifier.testTag("toggle_pocket_dm_chip")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Headphones,
                            contentDescription = stringResource(id = R.string.map_cd_pocket_dm),
                            tint = if (isPocketWalkActive) ArcaneEmerald else Color.White.copy(alpha = 0.78f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = { viewModel.voiceNarrator.toggleAutoNarrate() },
                        modifier = Modifier.testTag("toggle_auto_narrate_chip")
                    ) {
                        Icon(
                            imageVector = if (autoNarrate) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = stringResource(id = R.string.map_cd_auto_narration),
                            tint = if (autoNarrate) CyberCyan else Color.White.copy(alpha = 0.65f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            mapZoomLevel = when {
                                mapZoomLevel < 1.15f -> 1.35f
                                mapZoomLevel < 1.5f -> 1.65f
                                else -> 1.0f
                            }
                        },
                        modifier = Modifier.testTag("map_zoom_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ZoomIn,
                            contentDescription = stringResource(id = R.string.map_cd_cycle_zoom),
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Surface(
                        onClick = {
                            expeditionHubInitialTab = 0
                            showExpeditionHub = true
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("open_expedition_hub_button"),
                        shape = RoundedCornerShape(14.dp),
                        color = GuildGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = stringResource(id = R.string.hud_cd_expedition_hub),
                                tint = GuildGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(id = R.string.hud_expedition_hub_btn),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = GuildGold
                            )
                        }
                    }
                }
            }

            // Row 2B: Live GPS / Compass Bearing Pill + Active Story Path Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompassNavigationPill(
                    liveNavState = liveNavState,
                    distanceUnit = walkerPreferences.distanceUnit,
                    onToggleGpsFallbackMode = {
                        if (!liveNavState.hasLocationPermission) {
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        } else {
                            viewModel.toggleIndoorNavigationFallback()
                        }
                    },
                    onAdvanceIndoorStep = {
                        viewModel.advanceIndoorApproachStep(45)
                    }
                )

                Surface(
                    onClick = { showWalkPlannerSheet = true },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("hud_plan_walk_pill"),
                    shape = RoundedCornerShape(24.dp),
                    color = ObsidianSurface.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Route,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(id = R.string.walk_planner_hud_pill),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = CyberCyan
                        )
                    }
                }

                Surface(
                    onClick = { isHudCollapsed = true },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("toggle_map_hud_button"),
                    shape = RoundedCornerShape(24.dp),
                    color = ObsidianSurface.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VisibilityOff,
                            contentDescription = stringResource(id = R.string.map_hud_hide_cd),
                            tint = Color.White.copy(alpha = 0.88f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(id = R.string.map_hud_hide_btn),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
                MapHeroStatQuickPill(
                    snapshot = heroRpgSnapshot,
                    onClick = onOpenCodex
                )
                DistrictMasteryMapBadgePill(
                    district = districtMasterySnapshot.activeDistrict,
                    onClick = {
                        expeditionHubInitialTab = 4
                        showExpeditionHub = true
                    }
                )
                WalkingStreakHudPill(
                    streakState = walkingStreakState,
                    onClick = { showStreakModal = true }
                )

                val dominantTrait = storyState.dominantTrait
                if (dominantTrait != null) {
                    val traitTint = storyTraitColor(dominantTrait)
                    Surface(
                        onClick = {
                            expeditionHubInitialTab = 3
                            showExpeditionHub = true
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("hud_story_path_pill"),
                        shape = RoundedCornerShape(24.dp),
                        color = ObsidianSurface.copy(alpha = 0.90f),
                        border = BorderStroke(1.dp, traitTint.copy(alpha = 0.75f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = storyTraitIcon(dominantTrait),
                                contentDescription = null,
                                tint = traitTint,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(
                                    id = R.string.story_path_badge_format,
                                    stringResource(id = storyTraitTitleRes(dominantTrait)),
                                    storyState.cumulativeBonusXpPercent
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = traitTint
                            )
                        }
                    }
                }
            }

            // Row 2C: Expandable Co-Op Party Live Radar & Shared Waypoints HUD Strip
            val activePingCount = sharedPartyPings.size
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { isPartyRadarExpanded = !isPartyRadarExpanded }
                    .testTag("coop_party_radar_hud_strip"),
                shape = RoundedCornerShape(16.dp),
                color = ObsidianSurface.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Group,
                                contentDescription = null,
                                tint = CyberCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(
                                    id = R.string.radar_hud_party_title,
                                    partyMembers.size,
                                    activePingCount
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = CyberCyan,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (activeLandmark != null) {
                                        WaypointCuePlayer.playPartyPingChime()
                                        if (walkerPreferences.hapticsEnabled) {
                                            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        viewModel.sendSharedPartyPing(
                                            landmarkId = activeLandmark.id,
                                            landmarkName = activeLandmark.name,
                                            lat = activeLandmark.latitude,
                                            lon = activeLandmark.longitude,
                                            note = activeLandmark.questChallenge
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("radar_broadcast_ping_btn"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.65f)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = null,
                                    tint = GuildGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(id = R.string.radar_ping_btn),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = GuildGold
                                )
                            }
                            val radarChevronRotation by animateFloatAsState(
                                targetValue = if (isPartyRadarExpanded) 180f else 0f,
                                animationSpec = tween(durationMillis = 220),
                                label = "radar_chevron_rotation"
                            )
                            Icon(
                                imageVector = Icons.Default.ExpandMore,
                                contentDescription = stringResource(id = R.string.radar_cd_toggle_panel),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(20.dp)
                                    .rotate(radarChevronRotation)
                            )
                        }
                    }

                    AnimatedVisibility(visible = isPartyRadarExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            HorizontalDivider(color = SlateCardSurface)
                            if (partyMembers.isEmpty()) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = ElevatedSanctum,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.radar_party_empty_hint),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                                    )
                                }
                            }
                            partyMembers.forEach { member ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = ElevatedSanctum,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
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
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(if (member.isReady) ArcaneEmerald else CyberCyan)
                                                )
                                                Text(
                                                    text = "${member.name} (${member.role.localizedTitle()})",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                text = walkerPreferences.distanceUnit.formatCompact(member.distanceMetersAway),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = GuildGold
                                            )
                                        }
                                        if (member.discoveredClue.isNotBlank()) {
                                            Text(
                                                text = member.discoveredClue,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.copy(alpha = 0.72f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            if (sharedPartyPings.isNotEmpty()) {
                                Text(
                                    text = stringResource(id = R.string.radar_shared_pings_header),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GuildGold,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                sharedPartyPings.take(2).forEach { ping ->
                                    Surface(
                                        onClick = {
                                            val matchIdx = landmarks.indexOfFirst {
                                                it.id == ping.landmarkId || it.name.equals(ping.landmarkName, ignoreCase = true)
                                            }
                                            if (matchIdx >= 0) {
                                                viewModel.selectLandmark(matchIdx)
                                                if (walkerPreferences.hapticsEnabled) {
                                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("radar_shared_ping_${ping.id}"),
                                        color = GuildGold.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.35f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Explore,
                                                contentDescription = null,
                                                tint = GuildGold,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = stringResource(
                                                        id = R.string.radar_ping_sender_format,
                                                        ping.senderName,
                                                        ping.landmarkName
                                                    ),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = GuildGold,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = ping.note,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color.White.copy(alpha = 0.84f),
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
            }

            // Row 2C-b: Expandable Daily Bounties & Timed Micro-Quests Strip
            MapDailyBountiesStripCard(
                state = dailyBountiesState,
                streakDays = walkingStreakState.currentStreakDays,
                distanceUnit = walkerPreferences.distanceUnit,
                isExpanded = isDailyBountiesExpanded,
                onToggleExpanded = { isDailyBountiesExpanded = !isDailyBountiesExpanded },
                onClaimChallenge = { challengeId -> viewModel.claimDailyBountyReward(challengeId) },
                onClaimAllClearBonus = { viewModel.claimDailyBountyAllClearBonus() }
            )

            // Row 2D: Smart Nearby Landmark Type Quick-Filter Chips + Waypoint Stepper Pills
            if (landmarks.isNotEmpty()) {
                LandmarkTypeQuickFilterRow(
                    landmarks = landmarks,
                    selectedCategory = selectedLandmarkCategoryFilter,
                    onSelectCategory = { chosen ->
                        selectedLandmarkCategoryFilterName = chosen?.id
                        if (chosen != null) {
                            val currentMatches = landmarks.getOrNull(selectedIndex)?.category == chosen
                            if (!currentMatches) {
                                val firstMatchIdx = landmarks.indexOfFirst { it.category == chosen }
                                if (firstMatchIdx >= 0) {
                                    viewModel.selectLandmark(firstMatchIdx)
                                }
                            }
                        }
                    }
                )

                val visibleIndexedLandmarks = remember(landmarks, selectedLandmarkCategoryFilter) {
                    landmarks.mapIndexed { idx, lm -> idx to lm }
                        .filter { (_, lm) ->
                            selectedLandmarkCategoryFilter == null || lm.category == selectedLandmarkCategoryFilter
                        }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(visibleIndexedLandmarks, key = { _, pair -> "wp_${pair.first}_${pair.second.id}" }) { _, pair ->
                        val idx = pair.first
                        val lm = pair.second
                        val isSelected = idx == selectedIndex
                        val pillBorderColor = when {
                            lm.isCleared -> ArcaneEmerald
                            isSelected -> GuildGold
                            else -> Color.White.copy(alpha = 0.2f)
                        }
                        Surface(
                            onClick = { viewModel.selectLandmark(idx) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("waypoint_chip_$idx"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) {
                                GuildGold.copy(alpha = 0.22f)
                            } else {
                                ObsidianSurface.copy(alpha = 0.85f)
                            },
                            border = BorderStroke(1.dp, pillBorderColor)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (lm.isCleared) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = ArcaneEmerald,
                                        modifier = Modifier.size(15.dp)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) GuildGold else SlateCardSurface),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${idx + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) MidnightAbyss else Color.White
                                        )
                                    }
                                }
                                Text(
                                    text = lm.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) GuildGold else Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 140.dp)
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = isGenerating) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianSurface.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = CyberCyan
                        )
                        Text(
                            text = stringResource(id = R.string.pinpointing_landmarks_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            }
        }

        // Unobstructed Clean Map Controls (shown only when HUD is collapsed)
        AnimatedVisibility(
            visible = isHudCollapsed,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = {
                        mapZoomLevel = when {
                            mapZoomLevel < 1.15f -> 1.35f
                            mapZoomLevel < 1.5f -> 1.65f
                            else -> 1.0f
                        }
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("map_zoom_button_collapsed"),
                    shape = RoundedCornerShape(24.dp),
                    color = ObsidianSurface.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ZoomIn,
                            contentDescription = stringResource(id = R.string.map_cd_cycle_zoom),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Surface(
                    onClick = { isHudCollapsed = false },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("restore_map_hud_pill"),
                    shape = RoundedCornerShape(24.dp),
                    color = ObsidianSurface.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.8f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = stringResource(id = R.string.map_hud_show_cd),
                            tint = GuildGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(id = R.string.map_hud_show_btn),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = GuildGold
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = isHudCollapsed && activeLandmark != null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            if (activeLandmark != null) {
                Surface(
                    onClick = { isHudCollapsed = false },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("collapsed_map_active_stop_pill"),
                    shape = RoundedCornerShape(24.dp),
                    color = ObsidianSurface.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Explore,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${activeLandmark.name} • ${walkerPreferences.distanceUnit.formatShort(liveNavState.distanceToTargetMeters)} ${liveNavState.cardinalDirection}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // LAYER 3: Audio-First Pocket Walk Card OR Collapsible Active-Stop Bottom Sheet
        if (!isHudCollapsed && activeLandmark != null && isPocketWalkActive) {
            val nextUnclearedIndex = landmarks.indexOfFirst { !it.isCleared && it.id != activeLandmark.id }
            val fallbackNextIndex = if (selectedIndex + 1 < landmarks.size) selectedIndex + 1 else -1
            val targetNextIndex = if (nextUnclearedIndex >= 0) nextUnclearedIndex else fallbackNextIndex

            var currentEpochMs by remember { androidx.compose.runtime.mutableLongStateOf(System.currentTimeMillis()) }
            LaunchedEffect(isPocketWalkActive) {
                while (isPocketWalkActive) {
                    currentEpochMs = System.currentTimeMillis()
                    delay(15_000L)
                }
            }
            val elapsedMinutes = remember(pocketWalkStartEpochMs, currentEpochMs) {
                val start = pocketWalkStartEpochMs ?: return@remember 0
                ((currentEpochMs - start) / 60_000L).toInt().coerceAtLeast(0)
            }
            val guideMetrics = remember(
                liveNavState.relativeArrowAngleDegrees,
                liveNavState.distanceToTargetMeters,
                liveNavState.isWithinArrivalZone,
                pocketWalkPacePreset,
                walkerPreferences.distanceUnit,
                elapsedMinutes,
                pocketWalkSessionMeters,
                landmarks,
                activeLandmark.id,
                isRestBreakDismissed
            ) {
                com.example.model.PocketWalkGuideEngine.computeMetrics(
                    relativeArrowAngleDegrees = liveNavState.relativeArrowAngleDegrees,
                    distanceMeters = liveNavState.distanceToTargetMeters,
                    isWithinArrivalZone = liveNavState.isWithinArrivalZone,
                    pacePreset = pocketWalkPacePreset,
                    distanceUnit = walkerPreferences.distanceUnit,
                    elapsedMinutes = elapsedMinutes,
                    walkedMeters = pocketWalkSessionMeters,
                    landmarks = landmarks,
                    activeLandmarkId = activeLandmark.id,
                    restBreakDismissed = isRestBreakDismissed
                )
            }

            val spokenDistance = walkerPreferences.distanceUnit.formatShort(liveNavState.distanceToTargetMeters)
            val turnCueSpokenText = when (guideMetrics.turnCue) {
                com.example.model.TurnCueDirection.ARRIVED ->
                    stringResource(id = R.string.pocket_walk_cue_arrived)
                com.example.model.TurnCueDirection.STRAIGHT ->
                    stringResource(id = R.string.pocket_walk_cue_straight_format, spokenDistance)
                com.example.model.TurnCueDirection.SLIGHT_RIGHT ->
                    stringResource(id = R.string.pocket_walk_cue_slight_right_format, spokenDistance)
                com.example.model.TurnCueDirection.TURN_RIGHT ->
                    stringResource(id = R.string.pocket_walk_cue_turn_right_format, spokenDistance)
                com.example.model.TurnCueDirection.SLIGHT_LEFT ->
                    stringResource(id = R.string.pocket_walk_cue_slight_left_format, spokenDistance)
                com.example.model.TurnCueDirection.TURN_LEFT ->
                    stringResource(id = R.string.pocket_walk_cue_turn_left_format, spokenDistance)
                com.example.model.TurnCueDirection.U_TURN ->
                    stringResource(id = R.string.pocket_walk_cue_uturn_format, spokenDistance)
            }
            val fullSpokenCue = if (liveNavState.isWithinArrivalZone) {
                stringResource(id = R.string.pocket_walk_spoken_arrived_format, activeLandmark.name)
            } else {
                stringResource(
                    id = R.string.pocket_walk_spoken_full_format,
                    turnCueSpokenText,
                    activeLandmark.name,
                    guideMetrics.etaMinutes
                )
            }

            var lastAutoCueSig by rememberSaveable { mutableStateOf("") }
            LaunchedEffect(guideMetrics.spokenCueSignature, isAutoTurnCueEnabled, isPocketWalkActive) {
                if (!isPocketWalkActive || !isAutoTurnCueEnabled || isSpeaking) return@LaunchedEffect
                if (lastAutoCueSig.isNotEmpty() && lastAutoCueSig != guideMetrics.spokenCueSignature) {
                    viewModel.speakTurnCueAnnouncement(fullSpokenCue)
                }
                lastAutoCueSig = guideMetrics.spokenCueSignature
            }

            PocketWalkHudCard(
                landmark = activeLandmark,
                stopNumber = selectedIndex + 1,
                totalStops = landmarks.size,
                liveNavState = liveNavState,
                guideMetrics = guideMetrics,
                pacePreset = pocketWalkPacePreset,
                isAutoTurnCueEnabled = isAutoTurnCueEnabled,
                distanceUnit = walkerPreferences.distanceUnit,
                isSpeaking = isSpeaking,
                hasNextStop = targetNextIndex >= 0,
                onToggleAutoTurnCue = { viewModel.toggleAutoTurnCue() },
                onSelectPacePreset = { viewModel.setPocketWalkPacePreset(it) },
                onSpeakTurnCue = { viewModel.speakTurnCueAnnouncement(fullSpokenCue) },
                onToggleNarrate = { viewModel.narrateCurrentWaypoint() },
                onAdvanceIndoorStep = { viewModel.advanceIndoorApproachStep(45) },
                onNextStop = {
                    if (targetNextIndex >= 0) {
                        viewModel.selectLandmark(targetNextIndex)
                    }
                },
                onDetourToRestStop = { suggestion ->
                    viewModel.selectLandmark(suggestion.landmarkIndex)
                },
                onDismissRestBreak = { viewModel.dismissRestBreakSuggestion() },
                onExitPocketMode = { viewModel.togglePocketWalkMode() },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            )
        } else if (!isHudCollapsed && activeLandmark != null) {
            val localizedLandmarkCategory = stringResource(id = categoryLabelRes(activeLandmark.category))
            val nextUnclearedIndex = landmarks.indexOfFirst { !it.isCleared && it.id != activeLandmark.id }

            CollapsibleActiveStopSheet(
                landmark = activeLandmark,
                stopNumber = selectedIndex + 1,
                totalStops = landmarks.size,
                style = selectedStyle,
                liveNavState = liveNavState,
                storyState = storyState,
                branchingChoices = branchingChoices,
                isExpanded = isStopSheetExpanded,
                maxExpandedBodyHeight = maxSheetExpandedHeight,
                isSpeaking = isSpeaking,
                isScanningVision = isScanningVision,
                lastVisionScan = lastVisionScan,
                lastCapturedPhoto = lastCapturedPhoto,
                lastPhotoProofSource = lastPhotoProofSource,
                hasNextUnclearedStop = activeLandmark.isCleared && nextUnclearedIndex >= 0,
                onToggleExpanded = { isStopSheetExpanded = !isStopSheetExpanded },
                onSetExpanded = { isStopSheetExpanded = it },
                onToggleNarrate = { viewModel.narrateCurrentWaypoint() },
                onPerformBranchingChoice = { option ->
                    viewModel.performBranchingLandmarkEncounter(selectedIndex, option)
                },
                onLaunchCameraVisionScan = {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                },
                onLaunchPhotoPickerVisionScan = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onInstantPlaqueVisionVerify = {
                    val bmp = DungeonMasterAiRepository.createLandmarkPlaqueBitmap(
                        landmarkName = activeLandmark.name,
                        categoryLabel = activeLandmark.category.label,
                        realFact = activeLandmark.realFactOrAddress,
                        coordinatesText = String.format(
                            Locale.US,
                            "GPS %.4f, %.4f",
                            activeLandmark.latitude,
                            activeLandmark.longitude
                        )
                    )
                    viewModel.scanLandmarkPhotoWithGemini(bmp, com.example.model.PhotoProofSource.PLAQUE_FALLBACK)
                },
                onOpenVisionTrophyCard = { scan ->
                    val proofTag = when (lastPhotoProofSource) {
                        com.example.model.PhotoProofSource.CAMERA -> "LIVE PHOTO PROOF"
                        com.example.model.PhotoProofSource.GALLERY -> "GALLERY PROOF"
                        com.example.model.PhotoProofSource.PLAQUE_FALLBACK -> "PLAQUE SCAN"
                    }
                    activeTrophyCardData = com.example.util.TrophyCardData.ArtifactCard(
                        name = scan.awardedRelicName,
                        rarity = "EPIC",
                        categoryLabel = localizedLandmarkCategory,
                        landmarkName = activeLandmark.name,
                        regionName = regionName,
                        resonanceValue = if (lastPhotoProofSource == com.example.model.PhotoProofSource.PLAQUE_FALLBACK) 65 else 80,
                        loreInscription = scan.inCharacterAnalysis,
                        photoBitmap = lastCapturedPhoto,
                        proofLabel = proofTag,
                        adventurerName = profile?.displayName.orEmpty(),
                        streakDays = walkingStreakState.currentStreakDays
                    )
                },
                onDismissVisionResult = { viewModel.clearVisionScanModal() },
                onAskDungeonMaster = onOpenDungeonMasterChat,
                onOpenInGoogleMaps = {
                    val uri = Uri.parse(
                        "https://www.google.com/maps/dir/?api=1&destination=${activeLandmark.latitude},${activeLandmark.longitude}&travelmode=walking"
                    )
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                    } catch (_: Exception) {
                    }
                },
                onShareQuestPassport = {
                    val shareText = context.getString(
                        R.string.map_share_walk_format,
                        questTitle,
                        localizedStyleTitle,
                        selectedStyle.narratorTitle,
                        activeLandmark.name,
                        localizedLandmarkCategory,
                        clearedCount,
                        landmarks.size,
                        regionName
                    )
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    try {
                        context.startActivity(
                            Intent.createChooser(sendIntent, context.getString(R.string.map_share_walk_chooser))
                        )
                    } catch (_: Exception) {
                    }
                },
                onAdvanceToNextStop = {
                    if (nextUnclearedIndex >= 0) {
                        viewModel.selectLandmark(nextUnclearedIndex)
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            )
        }
    }

    if (showExpeditionHub) {
        ExpeditionHubModalSheet(
            initialTab = expeditionHubInitialTab,
            selectedStyle = selectedStyle,
            regionName = regionName,
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it },
            onSearchSubmit = { q ->
                if (q.isNotBlank()) {
                    viewModel.searchRealCityOrPlace(q)
                } else {
                    viewModel.regenerateAiQuestForCurrentArea()
                }
            },
            onScanLiveGps = {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            },
            isOfflineCached = isOfflineCached,
            onToggleOfflineCache = { viewModel.toggleOfflineExpeditionCache() },
            presetRegions = viewModel.presetRegions,
            onSelectPresetRegion = { viewModel.selectPresetRegion(it) },
            onSelectStyle = { viewModel.selectCharacterStyle(it) },
            dailyWalkMeters = dailyWalkMeters,
            dailyWalkGoalMeters = viewModel.dailyWalkGoalMeters,
            distanceUnit = walkerPreferences.distanceUnit,
            onLogStepBoost = { viewModel.logWalkStepBoost() },
            activeAtmosphere = activeAtmosphere,
            onCycleAtmosphere = { viewModel.cycleWorldAtmosphereEvent() },
            officialTrails = viewModel.officialHeritageTrails,
            onActivateTrail = { viewModel.activateOfficialHeritageTrail(it) },
            dailyBounties = dailyBounties,
            tavernVouchers = tavernVouchers,
            onRedeemVoucher = { viewModel.redeemTavernVoucher(it) },
            storyState = storyState,
            districtMasterySnapshot = districtMasterySnapshot,
            onDismiss = { showExpeditionHub = false }
        )
    }

    if (showStreakModal) {
        WalkingStreakModalSheet(
            streakState = walkingStreakState,
            onDismiss = { showStreakModal = false }
        )
    }

    if (showWalkPlannerSheet) {
        WalkPlannerModalSheet(
            regionName = regionName,
            baseLatitude = userCoordinates.first,
            baseLongitude = userCoordinates.second,
            style = selectedStyle,
            availableLandmarks = landmarks,
            distanceUnit = walkerPreferences.distanceUnit,
            savedPlans = savedWalkPlans,
            onSavePlan = { plan -> viewModel.saveFavoriteWalkPlan(plan) },
            onDeleteSavedPlan = { id -> viewModel.deleteSavedWalkPlan(id) },
            onStartPlannedWalk = { plan ->
                viewModel.applyCustomWalkPlan(plan)
            },
            onDismiss = { showWalkPlannerSheet = false }
        )
    }

    activeExpeditionRecap?.let { recap ->
        ExpeditionRecapModal(
            recap = recap,
            distanceUnit = walkerPreferences.distanceUnit,
            onOpenTrophyCard = {
                activeTrophyCardData = com.example.util.TrophyCardData.ExpeditionCard(
                    title = recap.title,
                    regionName = recap.regionName,
                    styleTitle = recap.style.title,
                    xpEarned = recap.xpEarned,
                    distanceMeters = recap.totalDistanceMeters,
                    stopsCount = recap.totalStops,
                    summary = recap.summary,
                    stopsSummary = recap.stopsSummary,
                    endingTrait = recap.endingTrait,
                    adventurerName = profile?.displayName.orEmpty(),
                    streakDays = recap.streakDays
                )
            },
            onPlanNextWalk = {
                viewModel.dismissExpeditionRecap()
                showWalkPlannerSheet = true
            },
            onOpenJournal = {
                viewModel.dismissExpeditionRecap()
                onOpenQuestJournal()
            },
            onDismiss = { viewModel.dismissExpeditionRecap() }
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
private fun CollapsibleActiveStopSheet(
    landmark: RealLandmark,
    stopNumber: Int,
    totalStops: Int,
    style: CharacterStyle,
    liveNavState: LiveNavigationState,
    storyState: ExpeditionStoryState,
    branchingChoices: List<StoryChoiceOption>,
    isExpanded: Boolean,
    maxExpandedBodyHeight: Dp,
    isSpeaking: Boolean,
    isScanningVision: Boolean,
    lastVisionScan: VisionScanResult?,
    lastCapturedPhoto: Bitmap?,
    lastPhotoProofSource: com.example.model.PhotoProofSource,
    hasNextUnclearedStop: Boolean,
    onToggleExpanded: () -> Unit,
    onSetExpanded: (Boolean) -> Unit,
    onToggleNarrate: () -> Unit,
    onPerformBranchingChoice: (StoryChoiceOption) -> Unit,
    onLaunchCameraVisionScan: () -> Unit,
    onLaunchPhotoPickerVisionScan: () -> Unit,
    onInstantPlaqueVisionVerify: () -> Unit,
    onOpenVisionTrophyCard: (VisionScanResult) -> Unit,
    onDismissVisionResult: () -> Unit,
    onAskDungeonMaster: () -> Unit,
    onOpenInGoogleMaps: () -> Unit,
    onShareQuestPassport: () -> Unit,
    onAdvanceToNextStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.animateContentSize(),
        shape = RoundedCornerShape(24.dp),
        color = ObsidianSurface.copy(alpha = 0.96f),
        border = BorderStroke(
            width = 1.25.dp,
            color = when {
                landmark.isCleared -> ArcaneEmerald.copy(alpha = 0.8f)
                liveNavState.isWithinArrivalZone -> ArcaneEmerald.copy(alpha = 0.9f)
                else -> GuildGold.copy(alpha = 0.65f)
            }
        ),
        shadowElevation = 12.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Draggable Peek Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(isExpanded) {
                        detectVerticalDragGestures { _, dragAmount ->
                            if (dragAmount < -18f && !isExpanded) {
                                onSetExpanded(true)
                            } else if (dragAmount > 18f && isExpanded) {
                                onSetExpanded(false)
                            }
                        }
                    }
                    .clickable { onToggleExpanded() }
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.35f))
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = iconForCategory(landmark.category),
                                contentDescription = null,
                                tint = categoryAccentColor(landmark.category, GuildGold),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = stringResource(id = R.string.hud_stop_counter_format, stopNumber, totalStops),
                                style = MaterialTheme.typography.labelSmall,
                                color = GuildGold,
                                fontWeight = FontWeight.Bold
                            )
                            if (landmark.isCleared) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = ArcaneEmerald.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.map_bounty_claimed).substringBefore(" "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ArcaneEmerald,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            } else if (liveNavState.isWithinArrivalZone) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = ArcaneEmerald.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.hud_arrived_badge),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ArcaneEmerald,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = landmark.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = landmark.rpgNodeTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = onToggleNarrate,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSpeaking) ArcaneEmerald.copy(alpha = 0.22f) else SlateCardSurface)
                            .testTag("narrate_waypoint_button")
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = if (isSpeaking) {
                                stringResource(id = R.string.map_cd_stop_voice)
                            } else {
                                stringResource(id = R.string.map_cd_play_voice)
                            },
                            tint = if (isSpeaking) ArcaneEmerald else GuildGold
                        )
                    }

                    IconButton(
                        onClick = onToggleExpanded,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SlateCardSurface)
                            .testTag("toggle_stop_sheet_button")
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandMore else Icons.Default.ExpandLess,
                            contentDescription = stringResource(id = R.string.hud_cd_toggle_stop_sheet),
                            tint = Color.White
                        )
                    }
                }

                if (!isExpanded) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(id = R.string.hud_sheet_expand_hint),
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberCyan,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "+${landmark.xpReward} XP • ${landmark.rewardItemName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GuildGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Expandable Detailed Action & Branching Story Content
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxExpandedBodyHeight)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                    // Lasting Effect Callback / Secret Clue Banner from Prior Stops
                    val dominantTrait = storyState.dominantTrait
                    if (dominantTrait != null && storyState.decisionCount > 0) {
                        val tint = storyTraitColor(dominantTrait)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = tint.copy(alpha = 0.14f)),
                            border = BorderStroke(1.dp, tint.copy(alpha = 0.65f))
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = stringResource(
                                        id = R.string.story_callback_banner_format,
                                        stringResource(id = storyTraitTitleRes(dominantTrait)),
                                        storyState.cumulativeBonusXpPercent,
                                        storyState.cumulativeResonanceBonus
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = tint
                                )
                                if (storyState.secretHintUnlockedForNextStop) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Lightbulb,
                                            contentDescription = null,
                                            tint = GuildGold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = stringResource(id = R.string.story_secret_clue_active),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Lore Snippet + Grounded Real Fact
                    Text(
                        text = landmark.loreSnippet,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SlateCardSurface,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(id = R.string.real_landmark_intel),
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = landmark.realFactOrAddress,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Branching Story Choices Section
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(id = R.string.story_branching_choices_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = GuildGold
                        )
                        Text(
                            text = stringResource(id = R.string.story_branching_choices_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        branchingChoices.forEachIndexed { idx, option ->
                            val traitColor = storyTraitColor(option.trait)
                            Card(
                                onClick = { onPerformBranchingChoice(option) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("encounter_choice_$idx"),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (option.isSynergyMatch) {
                                        traitColor.copy(alpha = 0.16f)
                                    } else {
                                        SlateCardSurface
                                    }
                                ),
                                border = BorderStroke(
                                    width = if (option.isSynergyMatch) 1.5.dp else 1.dp,
                                    color = if (option.isSynergyMatch) traitColor else traitColor.copy(alpha = 0.5f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = option.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                                            contentDescription = null,
                                            tint = traitColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StoryTraitPill(trait = option.trait)
                                        Text(
                                            text = stringResource(
                                                id = R.string.story_effect_preview_format,
                                                option.xpBonusPercent,
                                                option.resonanceBonus
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GuildGold,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (option.isSynergyMatch) {
                                            Text(
                                                text = "• ${stringResource(id = R.string.story_synergy_badge)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ArcaneEmerald,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        } else if (option.unlocksSecretHint) {
                                            Text(
                                                text = "• ${stringResource(id = R.string.story_unlocks_clue_badge)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CyberCyan,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Compact Gemini Vision Proof Row
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ElevatedSanctum,
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.4f))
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
                                Text(
                                    text = stringResource(id = R.string.gemini_vision_scanner),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(id = R.string.vision_reward_badge),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GuildGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (isScanningVision) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = CyberCyan
                                    )
                                    Text(
                                        text = stringResource(id = R.string.vision_analyzing_desc),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onLaunchCameraVisionScan,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("camera_vision_scan_button"),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f)),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CameraAlt,
                                            contentDescription = null,
                                            tint = CyberCyan,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(id = R.string.vision_camera_btn),
                                            color = CyberCyan,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = onLaunchPhotoPickerVisionScan,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("picker_vision_scan_button"),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f)),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PhotoLibrary,
                                            contentDescription = null,
                                            tint = CyberCyan,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(id = R.string.vision_photo_btn),
                                            color = CyberCyan,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = onInstantPlaqueVisionVerify,
                                        modifier = Modifier
                                            .weight(1.15f)
                                            .heightIn(min = 48.dp)
                                            .testTag("instant_plaque_vision_button"),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.7f)),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Verified,
                                            contentDescription = null,
                                            tint = GuildGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(id = R.string.vision_scan_plaque_btn),
                                            color = GuildGold,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            AnimatedVisibility(visible = lastVisionScan != null) {
                                if (lastVisionScan != null) {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                                        border = BorderStroke(1.dp, ArcaneEmerald)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = stringResource(id = R.string.vision_verified_format, lastVisionScan.bonusXp),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = ArcaneEmerald,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Surface(
                                                    onClick = onDismissVisionResult,
                                                    modifier = Modifier.heightIn(min = 48.dp),
                                                    color = Color.Transparent
                                                ) {
                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier = Modifier.padding(horizontal = 8.dp)
                                                    ) {
                                                        Text(
                                                            text = stringResource(id = R.string.dismiss_btn),
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = GuildGold
                                                        )
                                                    }
                                                }
                                            }
                                            if (lastCapturedPhoto != null && !lastCapturedPhoto.isRecycled) {
                                                Image(
                                                    bitmap = lastCapturedPhoto.asImageBitmap(),
                                                    contentDescription = lastVisionScan.awardedRelicName,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(110.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                )
                                            }
                                            Text(
                                                text = lastVisionScan.inCharacterAnalysis,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White
                                            )
                                            Text(
                                                text = stringResource(id = R.string.minted_relic_format, lastVisionScan.awardedRelicName),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = GuildGold
                                            )
                                            Button(
                                                onClick = { onOpenVisionTrophyCard(lastVisionScan) },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .testTag("create_vision_trophy_card_button"),
                                                shape = RoundedCornerShape(12.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = GuildGold,
                                                    contentColor = MidnightAbyss
                                                )
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Style,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = stringResource(id = R.string.trophy_create_card_btn),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Action Bar: Maps, Ask DM, Share Passport, optional Next Stop
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onOpenInGoogleMaps,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("open_google_maps_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.6f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Map,
                                contentDescription = null,
                                tint = GuildGold,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(id = R.string.google_maps_btn),
                                color = GuildGold,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = onAskDungeonMaster,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("ask_dm_about_landmark_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = CyberCyan,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(id = R.string.ask_dm_lore_btn),
                                color = CyberCyan,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        }

                        IconButton(
                            onClick = onShareQuestPassport,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(SlateCardSurface)
                                .testTag("share_quest_passport_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = stringResource(id = R.string.map_cd_share_passport),
                                tint = GuildGold
                            )
                        }
                    }

                    if (hasNextUnclearedStop) {
                        Button(
                            onClick = onAdvanceToNextStop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("hud_next_stop_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ArcaneEmerald,
                                contentColor = MidnightAbyss
                            )
                        ) {
                            Text(
                                text = stringResource(id = R.string.hud_next_stop_btn),
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun iconForCategory(category: LandmarkCategory) = when (category) {
    LandmarkCategory.PARK -> Icons.Default.Park
    LandmarkCategory.PLAQUE -> Icons.Default.HistoryEdu
    LandmarkCategory.COFFEE_SHOP -> Icons.Default.Coffee
    LandmarkCategory.MONUMENT -> Icons.Default.Map
    LandmarkCategory.MUSEUM -> Icons.Default.HistoryEdu
}

private fun categoryLabelRes(category: LandmarkCategory): Int = when (category) {
    LandmarkCategory.PARK -> R.string.landmark_cat_park
    LandmarkCategory.PLAQUE -> R.string.landmark_cat_plaque
    LandmarkCategory.COFFEE_SHOP -> R.string.landmark_cat_coffee
    LandmarkCategory.MONUMENT -> R.string.landmark_cat_monument
    LandmarkCategory.MUSEUM -> R.string.landmark_cat_museum
}
