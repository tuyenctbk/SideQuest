package com.example.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AiLandmarkRiddle
import com.example.model.LandmarkFactDossier
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElevatedSanctum
import com.example.ui.theme.GuildGold
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.ObsidianSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DungeonMasterToolDrawer(
    initialTab: Int,
    isGeneratingFactDossier: Boolean,
    activeFactDossier: LandmarkFactDossier?,
    onRequestFactDossier: () -> Unit,
    onDismissFactDossier: () -> Unit,
    isGeneratingRiddle: Boolean,
    activeAiRiddle: AiLandmarkRiddle?,
    riddleAnswerStatus: String?,
    isActiveRiddleSolved: Boolean,
    onRequestRiddle: () -> Unit,
    onSelectRiddleOption: (Int) -> Unit,
    onDismissRiddle: () -> Unit,
    voiceFieldLogDraft: String,
    onVoiceFieldLogDraftChange: (String) -> Unit,
    isPolishingVoiceNote: Boolean,
    onDictateVoiceLog: () -> Unit,
    onMintVoiceFieldLog: () -> Unit,
    isScanningVision: Boolean,
    canScanVision: Boolean,
    onTriggerPlaqueVisionScan: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }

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
                Text(
                    text = stringResource(id = R.string.dm_tool_drawer_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_dm_tool_drawer_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(id = R.string.dismiss_btn),
                        tint = Color.White
                    )
                }
            }

            val tabs = listOf(
                stringResource(id = R.string.dm_tool_tab_dossier),
                stringResource(id = R.string.dm_tool_tab_riddle),
                stringResource(id = R.string.dm_tool_tab_voice_log)
            )
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = ObsidianSurface,
                contentColor = GuildGold,
                indicator = { positions ->
                    if (selectedTab in positions.indices) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                            color = GuildGold
                        )
                    }
                }
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        modifier = Modifier.testTag("dm_tool_tab_$idx"),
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

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        // Fact-Check Dossier + Quick Vision Plaque Scan
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onRequestFactDossier,
                                enabled = !isGeneratingFactDossier,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("ai_fact_check_dossier_chip"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyberCyan,
                                    contentColor = MidnightAbyss
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.FactCheck,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(
                                        id = if (isGeneratingFactDossier) R.string.dm_verifying else R.string.dm_fact_check_chip
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (canScanVision) {
                                OutlinedButton(
                                    onClick = onTriggerPlaqueVisionScan,
                                    enabled = !isScanningVision,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("drawer_vision_scan_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.7f)),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    if (isScanningVision) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            color = GuildGold,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.CameraAlt,
                                            contentDescription = stringResource(id = R.string.dm_cd_vision_scan),
                                            tint = GuildGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (activeFactDossier != null) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("landmark_fact_dossier_card"),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = ElevatedSanctum),
                                border = BorderStroke(1.dp, CyberCyan)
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
                                            text = stringResource(id = R.string.fact_check_header_format, activeFactDossier.verifiedEra.uppercase()),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = CyberCyan,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(onClick = onDismissFactDossier) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = stringResource(id = R.string.dm_cd_dismiss_dossier),
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = stringResource(
                                            id = R.string.dm_dossier_title_format,
                                            activeFactDossier.landmarkName,
                                            activeFactDossier.architecturalStyle
                                        ),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    activeFactDossier.verifiedHistoricalFacts.forEach { fact ->
                                        Text(
                                            text = "• $fact",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = stringResource(id = R.string.walker_tip_format, activeFactDossier.localInsiderTip),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = GuildGold
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = stringResource(id = R.string.dm_tool_dossier_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    1 -> {
                        // AI Landmark Riddle Duel
                        Button(
                            onClick = onRequestRiddle,
                            enabled = !isGeneratingRiddle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("ai_riddle_duel_chip"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GuildGold,
                                contentColor = MidnightAbyss
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Extension,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(
                                    id = if (isGeneratingRiddle) R.string.dm_crafting else R.string.dm_riddle_duel_chip
                                ),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (activeAiRiddle != null) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ai_riddle_duel_card"),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = ElevatedSanctum),
                                border = BorderStroke(1.dp, GuildGold)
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
                                            text = stringResource(id = R.string.riddle_duel_header_format, activeAiRiddle.landmarkName.uppercase()),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = GuildGold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(onClick = onDismissRiddle) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = stringResource(id = R.string.dm_cd_dismiss_riddle),
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = activeAiRiddle.question,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Medium
                                    )

                                    activeAiRiddle.options.forEachIndexed { idx, option ->
                                        OutlinedButton(
                                            onClick = { onSelectRiddleOption(idx) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("riddle_option_$idx"),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.55f))
                                        ) {
                                            Text(
                                                text = "${'A' + idx}. $option",
                                                color = Color.White,
                                                style = MaterialTheme.typography.bodyMedium,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }

                                    if (!riddleAnswerStatus.isNullOrBlank()) {
                                        val solved = isActiveRiddleSolved ||
                                            riddleAnswerStatus.startsWith(stringResource(id = R.string.riddle_correct_prefix))
                                        Surface(
                                            color = if (solved) ArcaneEmerald.copy(alpha = 0.18f) else CyberCyan.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, if (solved) ArcaneEmerald else CyberCyan)
                                        ) {
                                            Text(
                                                text = riddleAnswerStatus,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (solved) ArcaneEmerald else CyberCyan,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = stringResource(id = R.string.dm_tool_riddle_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    else -> {
                        // Voice Field-Log Transcriber & Polisher
                        Text(
                            text = stringResource(id = R.string.live_voice_transcriber_title),
                            style = MaterialTheme.typography.labelLarge,
                            color = ArcaneEmerald,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            value = voiceFieldLogDraft,
                            onValueChange = onVoiceFieldLogDraftChange,
                            label = { Text(stringResource(id = R.string.spoken_field_obs_label)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("voice_field_log_input"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onDictateVoiceLog,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ArcaneEmerald)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = null,
                                    tint = ArcaneEmerald,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(id = R.string.dictate_voice_btn), color = ArcaneEmerald)
                            }

                            Button(
                                onClick = {
                                    onMintVoiceFieldLog()
                                    onDismiss()
                                },
                                enabled = !isPolishingVoiceNote && voiceFieldLogDraft.isNotBlank(),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("mint_voice_field_log_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ArcaneEmerald,
                                    contentColor = MidnightAbyss
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RecordVoiceOver,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(
                                        id = if (isPolishingVoiceNote) R.string.dm_polishing else R.string.dm_mint_chronicle_btn
                                    ),
                                    fontWeight = FontWeight.Bold,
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
