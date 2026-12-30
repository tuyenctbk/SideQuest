package com.example.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DungeonMasterAiRepository
import com.example.model.ChatMessage
import com.example.model.DmStoryTone
import com.example.model.SkillCheckAttribute
import com.example.model.SkillCheckEngine
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElevatedSanctum
import com.example.ui.theme.GuildGold
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SlateCardSurface
import java.util.Locale

@Composable
fun DungeonMasterChatScreen(
    viewModel: SideQuestViewModel
) {
    val style by viewModel.selectedStyle.collectAsState()
    val landmarks by viewModel.landmarks.collectAsState()
    val selectedIndex by viewModel.selectedLandmarkIndex.collectAsState()
    val messages by viewModel.chatMessages.collectAsState()
    val isStreaming by viewModel.isDungeonMasterStreaming.collectAsState()
    val isScanningVision by viewModel.isScanningVision.collectAsState()
    val isSpeaking by viewModel.voiceNarrator.isSpeaking.collectAsState()
    val autoNarrate by viewModel.voiceNarrator.autoNarrate.collectAsState()
    val liveNavState by viewModel.liveNavState.collectAsState()
    val storyState by viewModel.expeditionStoryState.collectAsState()
    val activeLoadout by viewModel.activeLoadoutSummary.collectAsState()

    val isGeneratingFactDossier by viewModel.isGeneratingFactDossier.collectAsState()
    val activeFactDossier by viewModel.activeFactDossier.collectAsState()
    val isGeneratingRiddle by viewModel.isGeneratingRiddle.collectAsState()
    val activeAiRiddle by viewModel.activeAiRiddle.collectAsState()
    val riddleAnswerStatus by viewModel.riddleAnswerStatus.collectAsState()
    val isActiveRiddleSolved by viewModel.isActiveRiddleSolved.collectAsState()
    val isPolishingVoiceNote by viewModel.isPolishingVoiceNote.collectAsState()
    val usageQuotaLedger by viewModel.usageQuotaLedger.collectAsState()
    val walkerPreferences by viewModel.walkerPreferences.collectAsState()
    val context = LocalContext.current

    val activeLandmark = landmarks.getOrNull(selectedIndex) ?: landmarks.firstOrNull()
    var inputText by rememberSaveable { mutableStateOf("") }
    var showToolDrawer by rememberSaveable { mutableStateOf(false) }
    var showSkillCheckAttrPicker by rememberSaveable { mutableStateOf(false) }
    var showPhotoProofPicker by rememberSaveable { mutableStateOf(false) }
    var toolDrawerInitialTab by rememberSaveable { mutableIntStateOf(0) }
    var voiceFieldLogDraft by rememberSaveable { mutableStateOf("") }
    var speechTargetMode by rememberSaveable { mutableStateOf("CHAT") }
    val listState = rememberLazyListState()

    val speakingPulse = rememberInfiniteTransition(label = "dm_speaking_pulse")
    val avatarScale by speakingPulse.animateFloat(
        initialValue = 1f,
        targetValue = if (isSpeaking) 1.12f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dm_avatar_scale"
    )

    // Voice-first speech recognition launcher (always replies aloud when triggered by voice!)
    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenList = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val transcript = spokenList?.firstOrNull()?.trim().orEmpty()
            if (transcript.isNotBlank()) {
                if (speechTargetMode == "FIELD_LOG") {
                    voiceFieldLogDraft = transcript
                    viewModel.transcribeAndMintVoiceFieldLog(transcript)
                } else {
                    inputText = ""
                    viewModel.sendChatMessageToDungeonMaster(
                        userText = transcript,
                        speakReplyAloud = true
                    )
                }
            }
        }
    }

    fun launchVoiceRecognition(mode: String) {
        speechTargetMode = mode
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                if (mode == "FIELD_LOG") {
                    context.getString(R.string.dm_speech_prompt_field)
                } else {
                    context.getString(R.string.dm_speech_prompt_chat_format, style.narratorTitle)
                }
            )
        }
        try {
            speechRecognizerLauncher.launch(intent)
        } catch (_: Exception) {
            if (mode == "FIELD_LOG") {
                toolDrawerInitialTab = 2
                showToolDrawer = true
            } else {
                val lmName = activeLandmark?.name ?: context.getString(R.string.dm_this_landmark)
                val fallbackPrompt = context.getString(
                    R.string.dm_speech_fallback_prompt_format,
                    lmName,
                    context.getString(styleTitleStringRes(style))
                )
                viewModel.sendChatMessageToDungeonMaster(
                    userText = fallbackPrompt,
                    speakReplyAloud = true
                )
            }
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

    fun triggerPlaqueFallbackVisionScan() {
        if (activeLandmark != null && !isScanningVision) {
            val bmp = DungeonMasterAiRepository.createLandmarkPlaqueBitmap(
                landmarkName = activeLandmark.name,
                categoryLabel = activeLandmark.category.label,
                realFact = activeLandmark.realFactOrAddress,
                coordinatesText = context.getString(
                    R.string.dm_gps_format,
                    activeLandmark.latitude,
                    activeLandmark.longitude
                )
            )
            viewModel.scanLandmarkPhotoWithGemini(bmp, com.example.model.PhotoProofSource.PLAQUE_FALLBACK)
        }
    }

    fun openPhotoProofFlow() {
        if (activeLandmark != null && !isScanningVision) {
            showPhotoProofPicker = true
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val localizedStyleTitle = style.localizedTitle()
    val thisArea = stringResource(id = R.string.dm_this_area)
    val thisLandmark = stringResource(id = R.string.dm_this_landmark)
    val dominantTrait = storyState.dominantTrait
    val storyPrompt = if (dominantTrait != null) {
        stringResource(
            id = R.string.dm_story_prompt_format,
            stringResource(id = storyTraitTitleRes(dominantTrait)),
            activeLandmark?.name ?: thisLandmark
        )
    } else {
        null
    }
    val quickPrompts = buildList {
        if (storyPrompt != null) add(storyPrompt)
        add(stringResource(id = R.string.dm_quick_prompt_1_format, activeLandmark?.name ?: thisArea))
        add(stringResource(id = R.string.dm_quick_prompt_2_format, localizedStyleTitle))
        add(stringResource(id = R.string.dm_quick_prompt_3_format, activeLandmark?.name ?: thisLandmark))
        add(stringResource(id = R.string.dm_quick_prompt_4))
    }

    val hasActiveToolBadge = activeFactDossier != null || activeAiRiddle != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("dungeon_master_chat_screen")
    ) {
        // 1. Voice-First Companion Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(
                width = 1.dp,
                color = if (isSpeaking) ArcaneEmerald else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            )
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .scale(avatarScale)
                                .clip(CircleShape)
                                .background(
                                    (if (isSpeaking) ArcaneEmerald else MaterialTheme.colorScheme.primary).copy(alpha = 0.22f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isSpeaking) Icons.AutoMirrored.Filled.VolumeUp else Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = if (isSpeaking) ArcaneEmerald else MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(modifier = Modifier.weight(1f, fill = false)) {
                            Text(
                                text = style.narratorTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (activeLandmark != null) {
                                    val distLabel = if (liveNavState.isWithinArrivalZone) {
                                        stringResource(id = R.string.hud_arrived_badge)
                                    } else {
                                        "${walkerPreferences.distanceUnit.formatShort(liveNavState.distanceToTargetMeters)} ${liveNavState.cardinalDirection}"
                                    }
                                    "${activeLandmark.name} • $distLabel"
                                } else {
                                    stringResource(id = R.string.local_sector)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (liveNavState.isWithinArrivalZone) ArcaneEmerald else GuildGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isSpeaking) {
                            IconButton(
                                onClick = { viewModel.voiceNarrator.stop() },
                                modifier = Modifier.testTag("stop_tts_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Stop,
                                    contentDescription = stringResource(id = R.string.dm_cd_stop_voice),
                                    tint = GuildGold
                                )
                            }
                        } else {
                            IconButton(
                                onClick = { viewModel.voiceNarrator.toggleAutoNarrate() },
                                modifier = Modifier.testTag("dm_auto_voice_toggle")
                            ) {
                                Icon(
                                    imageVector = if (autoNarrate) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                    contentDescription = stringResource(id = R.string.map_cd_auto_narration),
                                    tint = if (autoNarrate) CyberCyan else Color.White.copy(alpha = 0.65f)
                                )
                            }
                        }

                        Surface(
                            onClick = { showToolDrawer = true },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("open_dm_tool_drawer_button"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (hasActiveToolBadge) GuildGold.copy(alpha = 0.22f) else ElevatedSanctum,
                            border = BorderStroke(
                                1.dp,
                                if (hasActiveToolBadge) GuildGold else CyberCyan.copy(alpha = 0.6f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Build,
                                    contentDescription = stringResource(id = R.string.dm_tool_drawer_title),
                                    tint = if (hasActiveToolBadge) GuildGold else CyberCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(id = R.string.dm_tools_btn),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (hasActiveToolBadge) GuildGold else CyberCyan
                                )
                            }
                        }
                    }
                }

                // Compact Story Tone & Narration Length Strip + One-Tap Voice Sample Preview
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .testTag("dm_tone_strip"),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DmStoryTone.entries.forEach { tone ->
                        val isSelected = walkerPreferences.storyTone == tone
                        val accent = storyToneAccentColor(tone)
                        val chipBg by animateColorAsState(
                            targetValue = if (isSelected) accent.copy(alpha = 0.22f) else ElevatedSanctum,
                            label = "dm_tone_bg_${tone.id}"
                        )
                        val chipBorder by animateColorAsState(
                            targetValue = if (isSelected) accent else SlateCardSurface,
                            label = "dm_tone_border_${tone.id}"
                        )
                        Surface(
                            onClick = { viewModel.setStoryTone(tone) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("dm_tone_chip_${tone.id}"),
                            shape = RoundedCornerShape(14.dp),
                            color = chipBg,
                            border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, chipBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = tone.localizedTitle(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) accent else Color.White,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }

                    // One-tap Voice Sample Preview for active tone
                    IconButton(
                        onClick = { viewModel.previewToneSample(walkerPreferences.storyTone) },
                        modifier = Modifier.testTag("dm_tone_sample_preview_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = stringResource(
                                id = R.string.dm_tone_preview_cd_format,
                                walkerPreferences.storyTone.localizedTitle()
                            ),
                            tint = storyToneAccentColor(walkerPreferences.storyTone),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Cycle Narration Length Pill (Concise / Standard / Rich)
                    Surface(
                        onClick = { viewModel.setNarrationLength(walkerPreferences.narrationLength.next()) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("dm_narration_length_cycle_pill"),
                        shape = RoundedCornerShape(14.dp),
                        color = CyberCyan.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AnimatedContent(
                                targetState = walkerPreferences.narrationLength,
                                label = "dm_length_anim"
                            ) { len ->
                                Text(
                                    text = len.localizedTitle(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Story Path & Loadout Context Strip (tells user the DM knows their choices & gear)
                if (dominantTrait != null || activeLoadout.equippedSlotCount > 0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (dominantTrait != null) {
                            StoryTraitPill(trait = dominantTrait)
                        }
                        if (activeLoadout.equippedSlotCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = GuildGold.copy(alpha = 0.14f),
                                border = BorderStroke(0.75.dp, GuildGold.copy(alpha = 0.55f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = GuildGold,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = stringResource(
                                            id = R.string.loadout_active_slots_format,
                                            activeLoadout.equippedSlotCount,
                                            activeLoadout.xpBonusPercent
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GuildGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Compact Single-Row Tool Drawer Shortcuts + Quota Indicator
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AssistChip(
                        onClick = { showSkillCheckAttrPicker = !showSkillCheckAttrPicker },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("dm_quick_skill_check_chip"),
                        label = {
                            Text(
                                text = stringResource(id = R.string.skill_check_quick_chip),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Casino,
                                contentDescription = null,
                                tint = GuildGold,
                                modifier = Modifier.size(15.dp)
                            )
                        },
                        trailingIcon = {
                            Icon(
                                imageVector = if (showSkillCheckAttrPicker) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = stringResource(id = R.string.dm_skill_picker_toggle_cd),
                                tint = GuildGold,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = if (showSkillCheckAttrPicker) GuildGold.copy(alpha = 0.28f) else GuildGold.copy(alpha = 0.18f),
                            labelColor = GuildGold
                        )
                    )

                    AssistChip(
                        onClick = {
                            toolDrawerInitialTab = 0
                            showToolDrawer = true
                            if (activeFactDossier == null && !isGeneratingFactDossier) {
                                viewModel.requestLandmarkFactCheckDossier()
                            }
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("dm_quick_dossier_chip"),
                        label = {
                            Text(
                                text = stringResource(id = R.string.dm_tool_tab_dossier),
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.FactCheck,
                                contentDescription = null,
                                tint = CyberCyan,
                                modifier = Modifier.size(15.dp)
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = CyberCyan.copy(alpha = 0.14f),
                            labelColor = CyberCyan
                        )
                    )

                    AssistChip(
                        onClick = {
                            toolDrawerInitialTab = 1
                            showToolDrawer = true
                            if (activeAiRiddle == null && !isGeneratingRiddle) {
                                viewModel.requestAiLandmarkRiddle()
                            }
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("dm_quick_riddle_chip"),
                        label = {
                            Text(
                                text = stringResource(id = R.string.dm_tool_tab_riddle),
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Extension,
                                contentDescription = null,
                                tint = GuildGold,
                                modifier = Modifier.size(15.dp)
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = GuildGold.copy(alpha = 0.14f),
                            labelColor = GuildGold
                        )
                    )

                    AssistChip(
                        onClick = {
                            toolDrawerInitialTab = 2
                            showToolDrawer = true
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("toggle_voice_field_log_chip"),
                        label = {
                            Text(
                                text = stringResource(id = R.string.dm_tool_tab_voice_log),
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.RecordVoiceOver,
                                contentDescription = null,
                                tint = ArcaneEmerald,
                                modifier = Modifier.size(15.dp)
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = ArcaneEmerald.copy(alpha = 0.14f),
                            labelColor = ArcaneEmerald
                        )
                    )

                    if (activeLandmark != null) {
                        AssistChip(
                            onClick = { openPhotoProofFlow() },
                            enabled = !isScanningVision,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("chat_vision_scan_button"),
                            label = {
                                Text(
                                    text = stringResource(id = R.string.vision_scan_plaque_btn),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = stringResource(id = R.string.dm_cd_vision_scan),
                                    tint = CyberCyan,
                                    modifier = Modifier.size(15.dp)
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = ElevatedSanctum,
                                labelColor = Color.White
                            )
                        )
                    }
                }

                // Quick Skill Check Attribute Picker Strip (Auto + live +N modifier preview per attribute)
                AnimatedVisibility(visible = showSkillCheckAttrPicker) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dm_skill_check_attribute_picker"),
                        shape = RoundedCornerShape(14.dp),
                        color = ElevatedSanctum,
                        border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = stringResource(id = R.string.dm_skill_picker_prompt),
                                style = MaterialTheme.typography.labelSmall,
                                color = GuildGold,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = {
                                        viewModel.triggerInlineSkillCheck(null)
                                        showSkillCheckAttrPicker = false
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("skill_check_attr_auto_btn"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = GuildGold.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.7f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Casino,
                                            contentDescription = null,
                                            tint = GuildGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = stringResource(id = R.string.dm_skill_picker_auto),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = GuildGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                SkillCheckAttribute.entries.forEach { attr ->
                                    val attrColor = skillCheckAttributeColor(attr)
                                    val modBreakdown = SkillCheckEngine.computeModifierBreakdown(
                                        attribute = attr,
                                        style = style,
                                        loadout = activeLoadout,
                                        storyState = storyState
                                    )
                                    val signedMod = if (modBreakdown.totalModifier >= 0) {
                                        "+${modBreakdown.totalModifier}"
                                    } else {
                                        "${modBreakdown.totalModifier}"
                                    }
                                    Surface(
                                        onClick = {
                                            viewModel.triggerInlineSkillCheck(attr)
                                            showSkillCheckAttrPicker = false
                                        },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("skill_check_attr_${attr.name}_btn"),
                                        shape = RoundedCornerShape(12.dp),
                                        color = attrColor.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, attrColor.copy(alpha = 0.65f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = skillCheckAttributeIcon(attr),
                                                contentDescription = null,
                                                tint = attrColor,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = stringResource(id = skillCheckAttributeTitleRes(attr)),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color.White,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = attrColor.copy(alpha = 0.24f)
                                            ) {
                                                Text(
                                                    text = signedMod,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = attrColor,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Slim Quota Status Bar (tappable for AI Value Receipt)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MidnightAbyss.copy(alpha = 0.55f))
                        .clickable { viewModel.showAiValueReceipt(true) }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (usageQuotaLedger.ecoLiteMode) CyberCyan else ArcaneEmerald)
                        )
                        Text(
                            text = stringResource(
                                id = if (usageQuotaLedger.ecoLiteMode) R.string.dm_tier_eco_lite else R.string.dm_tier_primary
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (usageQuotaLedger.ecoLiteMode) CyberCyan else ArcaneEmerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = stringResource(
                            id = R.string.dm_quota_checks_format,
                            usageQuotaLedger.getDailyChecksUsed(),
                            usageQuotaLedger.getDailyLimit(),
                            usageQuotaLedger.getResetCountdownFormatted()
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // 2. Clean Unobstructed Conversation Feed
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { message ->
                ChatMessageBubble(
                    message = message,
                    hapticsEnabled = walkerPreferences.hapticsEnabled,
                    onSpeakMessage = {
                        viewModel.voiceNarrator.speak(message.text, style)
                    },
                    onRollSkillCheck = {
                        viewModel.rollInlineSkillCheck(message.id)
                    },
                    onContinueSkillCheckStory = { prompt ->
                        if (!isStreaming) {
                            viewModel.sendChatMessageToDungeonMaster(prompt)
                        }
                    }
                )
            }
        }

        // 3. Story-Aware & Landmark-Aware Quick Prompts
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickPrompts.forEachIndexed { idx, prompt ->
                AssistChip(
                    onClick = {
                        if (!isStreaming) {
                            viewModel.sendChatMessageToDungeonMaster(prompt)
                        }
                    },
                    label = {
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = ObsidianSurface,
                        labelColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("quick_dm_prompt_$idx")
                )
            }
        }

        // 4. Voice-First Composer Bar (Prominent Speak Pill + Text Input + Send)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = { launchVoiceRecognition("CHAT") },
                modifier = Modifier
                    .heightIn(min = 52.dp)
                    .testTag("dm_voice_mic_button"),
                shape = RoundedCornerShape(16.dp),
                color = if (isSpeaking) ArcaneEmerald else CyberCyan,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = stringResource(id = R.string.dm_cd_speak),
                        tint = MidnightAbyss,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(id = R.string.dm_speak_btn),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MidnightAbyss
                    )
                }
            }

            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = {
                    Text(
                        text = stringResource(id = R.string.ask_narrator_placeholder, style.narratorTitle),
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("dm_chat_input"),
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (inputText.isNotBlank() && !isStreaming) {
                            val toSend = inputText
                            inputText = ""
                            viewModel.sendChatMessageToDungeonMaster(toSend)
                        }
                    }
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = SlateCardSurface,
                    focusedContainerColor = ObsidianSurface,
                    unfocusedContainerColor = ObsidianSurface
                )
            )

            IconButton(
                onClick = {
                    if (inputText.isNotBlank() && !isStreaming) {
                        val toSend = inputText
                        inputText = ""
                        viewModel.sendChatMessageToDungeonMaster(toSend)
                    }
                },
                enabled = inputText.isNotBlank() && !isStreaming,
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (inputText.isNotBlank() && !isStreaming) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            SlateCardSurface
                        }
                    )
                    .testTag("dm_send_button")
            ) {
                if (isStreaming) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = GuildGold,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(id = R.string.dm_cd_send),
                        tint = if (inputText.isNotBlank()) MidnightAbyss else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showToolDrawer) {
        DungeonMasterToolDrawer(
            initialTab = toolDrawerInitialTab,
            isGeneratingFactDossier = isGeneratingFactDossier,
            activeFactDossier = activeFactDossier,
            onRequestFactDossier = { viewModel.requestLandmarkFactCheckDossier() },
            onDismissFactDossier = { viewModel.dismissFactDossier() },
            isGeneratingRiddle = isGeneratingRiddle,
            activeAiRiddle = activeAiRiddle,
            riddleAnswerStatus = riddleAnswerStatus,
            isActiveRiddleSolved = isActiveRiddleSolved,
            onRequestRiddle = { viewModel.requestAiLandmarkRiddle() },
            onSelectRiddleOption = { idx -> viewModel.submitAiRiddleAnswer(idx) },
            onDismissRiddle = { viewModel.dismissAiRiddle() },
            voiceFieldLogDraft = voiceFieldLogDraft,
            onVoiceFieldLogDraftChange = { voiceFieldLogDraft = it },
            isPolishingVoiceNote = isPolishingVoiceNote,
            onDictateVoiceLog = { launchVoiceRecognition("FIELD_LOG") },
            onMintVoiceFieldLog = {
                val draftToMint = voiceFieldLogDraft
                voiceFieldLogDraft = ""
                viewModel.transcribeAndMintVoiceFieldLog(draftToMint)
            },
            isScanningVision = isScanningVision,
            canScanVision = activeLandmark != null,
            onTriggerPlaqueVisionScan = {
                showToolDrawer = false
                openPhotoProofFlow()
            },
            onDismiss = { showToolDrawer = false }
        )
    }

    if (showPhotoProofPicker && activeLandmark != null) {
        PhotoProofPickerSheet(
            landmarkName = activeLandmark.name,
            onTakeCameraPhoto = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
            onPickGalleryPhoto = {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onUsePlaqueFallback = { triggerPlaqueFallbackVisionScan() },
            onDismiss = { showPhotoProofPicker = false }
        )
    }
}

@Composable
private fun ChatMessageBubble(
    message: ChatMessage,
    hapticsEnabled: Boolean,
    onSpeakMessage: () -> Unit,
    onRollSkillCheck: () -> Unit,
    onContinueSkillCheckStory: (String) -> Unit
) {
    val alignment = if (message.isUser) Alignment.End else Alignment.Start
    val bubbleColor = when {
        message.isUser -> MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
        message.isVisionScan -> ObsidianSurface
        else -> ElevatedSanctum
    }
    val borderColor = when {
        message.isUser -> MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
        message.isVisionScan -> ArcaneEmerald
        else -> GuildGold.copy(alpha = 0.35f)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 520.dp),
            color = bubbleColor,
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (message.isUser) 18.dp else 4.dp,
                bottomEnd = if (message.isUser) 4.dp else 18.dp
            ),
            border = BorderStroke(1.dp, borderColor)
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
                    Text(
                        text = message.senderName,
                        style = MaterialTheme.typography.labelLarge,
                        color = when {
                            message.isUser -> MaterialTheme.colorScheme.primary
                            message.isVisionScan -> ArcaneEmerald
                            else -> GuildGold
                        },
                        modifier = Modifier.weight(1f, fill = false),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!message.isUser) {
                        IconButton(onClick = onSpeakMessage) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = stringResource(id = R.string.dm_cd_narrate_message),
                                tint = GuildGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White
                )

                val inlineCheck = message.skillCheck
                if (inlineCheck != null) {
                    InlineSkillCheckCard(
                        skillCheck = inlineCheck,
                        hapticsEnabled = hapticsEnabled,
                        onRollDice = onRollSkillCheck,
                        onContinueStory = onContinueSkillCheckStory
                    )
                }

                if (!message.landmarkName.isNullOrBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = stringResource(
                                id = if (message.isVisionScan) R.string.dm_grounding_vision_format else R.string.dm_grounding_at_format,
                                message.landmarkName
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (message.isVisionScan) CyberCyan else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
