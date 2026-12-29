package com.example.ui

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.InlineSkillCheck
import com.example.model.SkillCheckAttribute
import com.example.model.SkillCheckOutcome
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElevatedSanctum
import com.example.ui.theme.GuildGold
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.NoirCrimson
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.VictorianAmber
import com.example.util.WaypointCuePlayer

@Composable
fun InlineSkillCheckCard(
    skillCheck: InlineSkillCheck,
    hapticsEnabled: Boolean,
    onRollDice: () -> Unit,
    onContinueStory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val hapticFeedback = LocalHapticFeedback.current
    val attrColor = skillCheckAttributeColor(skillCheck.attribute)
    val outcomeColor = when (skillCheck.outcome) {
        SkillCheckOutcome.CRITICAL_SUCCESS -> GuildGold
        SkillCheckOutcome.SUCCESS -> ArcaneEmerald
        SkillCheckOutcome.CLOSE_FAILURE -> VictorianAmber
        SkillCheckOutcome.FAILURE -> NoirCrimson
        null -> attrColor
    }
    val dieScale by animateFloatAsState(
        targetValue = if (skillCheck.isResolved) 1.04f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "skill_check_die_scale"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("inline_skill_check_card_${skillCheck.id}"),
        shape = RoundedCornerShape(14.dp),
        color = ObsidianSurface.copy(alpha = 0.94f),
        border = BorderStroke(
            width = 1.dp,
            color = if (skillCheck.isResolved) outcomeColor.copy(alpha = 0.72f) else attrColor.copy(alpha = 0.65f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header: Attribute Pill + Difficulty Class Badge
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
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(attrColor.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = skillCheckAttributeIcon(skillCheck.attribute),
                            contentDescription = null,
                            tint = attrColor,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = stringResource(id = skillCheckAttributeTitleRes(skillCheck.attribute)),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = attrColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = GuildGold.copy(alpha = 0.16f),
                    border = BorderStroke(0.75.dp, GuildGold.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = stringResource(id = R.string.skill_check_dc_format, skillCheck.difficultyClass),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = GuildGold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }

            // Challenge Title & Scene Prompt
            Text(
                text = skillCheck.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = skillCheck.prompt,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.84f)
            )

            // Modifier Breakdown Strip (Gear Loadout + Persona + Story Path)
            val mods = skillCheck.modifierBreakdown
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ModifierChipBadge(
                    label = stringResource(id = R.string.skill_check_mod_gear_format, mods.gearBonus),
                    tint = GuildGold,
                    icon = Icons.Default.Shield
                )
                ModifierChipBadge(
                    label = stringResource(id = R.string.skill_check_mod_persona_format, mods.personaBonus),
                    tint = CyberCyan
                )
                if (mods.storyTraitBonus > 0) {
                    ModifierChipBadge(
                        label = stringResource(id = R.string.skill_check_mod_path_format, mods.storyTraitBonus),
                        tint = ArcaneEmerald
                    )
                }
            }

            if (!skillCheck.isResolved) {
                Button(
                    onClick = {
                        WaypointCuePlayer.playPartyPingChime()
                        if (hapticsEnabled) {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        onRollDice()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("skill_check_roll_btn_${skillCheck.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = attrColor,
                        contentColor = MidnightAbyss
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Casino,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(
                            id = R.string.skill_check_roll_d20_btn_format,
                            mods.totalModifier
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Resolved Result Reveal
            AnimatedVisibility(
                visible = skillCheck.isResolved,
                enter = fadeIn() + expandVertically()
            ) {
                val rolled = skillCheck.rolledD20 ?: 1
                val total = skillCheck.totalRoll ?: rolled
                val outcome = skillCheck.outcome ?: SkillCheckOutcome.SUCCESS
                val outcomeLabel = stringResource(id = skillCheckOutcomeTitleRes(outcome))
                val followUpPrompt = stringResource(
                    id = R.string.skill_check_continue_prompt_format,
                    outcomeLabel,
                    total,
                    skillCheck.landmarkName
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = SlateCardSurface)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(48.dp)
                                .scale(dieScale),
                            shape = RoundedCornerShape(12.dp),
                            color = outcomeColor.copy(alpha = 0.2f),
                            border = BorderStroke(1.5.dp, outcomeColor)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$total",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = outcomeColor
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = outcomeLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = outcomeColor
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = GuildGold.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.skill_check_xp_badge_format, skillCheck.xpAwarded),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = GuildGold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = stringResource(
                                    id = R.string.skill_check_equation_format,
                                    rolled,
                                    mods.totalModifier,
                                    total,
                                    skillCheck.difficultyClass
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                    }

                    if (!skillCheck.outcomeNarrative.isNullOrBlank()) {
                        Text(
                            text = skillCheck.outcomeNarrative,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }

                    OutlinedButton(
                        onClick = { onContinueStory(followUpPrompt) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("skill_check_continue_btn_${skillCheck.id}"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, outcomeColor.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = stringResource(id = R.string.skill_check_continue_story_btn),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = outcomeColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModifierChipBadge(
    label: String,
    tint: Color,
    icon: ImageVector? = null
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = ElevatedSanctum,
        border = BorderStroke(0.75.dp, tint.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(11.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = tint
            )
        }
    }
}

@StringRes
fun skillCheckAttributeTitleRes(attribute: SkillCheckAttribute): Int = when (attribute) {
    SkillCheckAttribute.PERCEPTION -> R.string.skill_check_attr_perception
    SkillCheckAttribute.ARCANA -> R.string.skill_check_attr_arcana
    SkillCheckAttribute.LORE -> R.string.skill_check_attr_lore
    SkillCheckAttribute.BRAVADO -> R.string.skill_check_attr_bravado
}

fun skillCheckAttributeColor(attribute: SkillCheckAttribute): Color = when (attribute) {
    SkillCheckAttribute.PERCEPTION -> CyberCyan
    SkillCheckAttribute.ARCANA -> ArcaneEmerald
    SkillCheckAttribute.LORE -> VictorianAmber
    SkillCheckAttribute.BRAVADO -> NoirCrimson
}

fun skillCheckAttributeIcon(attribute: SkillCheckAttribute): ImageVector = when (attribute) {
    SkillCheckAttribute.PERCEPTION -> Icons.Default.Visibility
    SkillCheckAttribute.ARCANA -> Icons.Default.AutoAwesome
    SkillCheckAttribute.LORE -> Icons.Default.HistoryEdu
    SkillCheckAttribute.BRAVADO -> Icons.Default.Bolt
}

@StringRes
fun skillCheckOutcomeTitleRes(outcome: SkillCheckOutcome): Int = when (outcome) {
    SkillCheckOutcome.CRITICAL_SUCCESS -> R.string.skill_check_outcome_crit
    SkillCheckOutcome.SUCCESS -> R.string.skill_check_outcome_success
    SkillCheckOutcome.CLOSE_FAILURE -> R.string.skill_check_outcome_close
    SkillCheckOutcome.FAILURE -> R.string.skill_check_outcome_fail
}
