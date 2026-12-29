package com.example.model

import kotlin.math.roundToInt

enum class SkillCheckAttribute(val trait: StoryTrait) {
    PERCEPTION(StoryTrait.COVERT),
    ARCANA(StoryTrait.MYSTIC),
    LORE(StoryTrait.SCHOLARLY),
    BRAVADO(StoryTrait.BOLD)
}

enum class SkillCheckOutcome {
    CRITICAL_SUCCESS,
    SUCCESS,
    CLOSE_FAILURE,
    FAILURE
}

data class SkillCheckModifierBreakdown(
    val gearBonus: Int,
    val personaBonus: Int,
    val storyTraitBonus: Int
) {
    val totalModifier: Int
        get() = gearBonus + personaBonus + storyTraitBonus
}

data class InlineSkillCheck(
    val id: String,
    val title: String,
    val prompt: String,
    val attribute: SkillCheckAttribute,
    val difficultyClass: Int,
    val landmarkName: String,
    val modifierBreakdown: SkillCheckModifierBreakdown,
    val rolledD20: Int? = null,
    val totalRoll: Int? = null,
    val outcome: SkillCheckOutcome? = null,
    val xpAwarded: Int = 0,
    val outcomeNarrative: String? = null
) {
    val isResolved: Boolean
        get() = rolledD20 != null && outcome != null
}

object SkillCheckEngine {

    fun preferredAttributeForStyle(style: CharacterStyle): SkillCheckAttribute = when (style) {
        CharacterStyle.CYBERPUNK_SCOUT -> SkillCheckAttribute.PERCEPTION
        CharacterStyle.VICTORIAN_HISTORIAN -> SkillCheckAttribute.LORE
        CharacterStyle.ARCANE_CARTOGRAPHER -> SkillCheckAttribute.ARCANA
        CharacterStyle.NOIR_DETECTIVE -> SkillCheckAttribute.PERCEPTION
    }

    fun recommendedAttributeForLandmark(
        landmark: RealLandmark?,
        style: CharacterStyle
    ): SkillCheckAttribute = when (landmark?.category) {
        LandmarkCategory.PLAQUE, LandmarkCategory.MUSEUM -> SkillCheckAttribute.LORE
        LandmarkCategory.PARK -> SkillCheckAttribute.ARCANA
        LandmarkCategory.COFFEE_SHOP -> SkillCheckAttribute.BRAVADO
        LandmarkCategory.MONUMENT -> preferredAttributeForStyle(style)
        null -> preferredAttributeForStyle(style)
    }

    fun computeModifierBreakdown(
        attribute: SkillCheckAttribute,
        style: CharacterStyle,
        loadout: ActiveLoadoutSummary,
        storyState: ExpeditionStoryState
    ): SkillCheckModifierBreakdown {
        val slotBonus = loadout.equippedSlotCount
        val synergyBonus = if (loadout.hasFullSetSynergy) 2 else 0
        val statContribution = when (attribute) {
            SkillCheckAttribute.PERCEPTION -> loadout.radarRangeBonusMeters / 12
            SkillCheckAttribute.ARCANA -> loadout.resonanceBonus / 10
            SkillCheckAttribute.LORE -> loadout.resonanceBonus / 12
            SkillCheckAttribute.BRAVADO -> loadout.xpBonusPercent / 8
        }
        val gearBonus = (slotBonus + synergyBonus + statContribution).coerceIn(0, 7)

        val personaBonus = when {
            preferredAttributeForStyle(style) == attribute -> 2
            style == CharacterStyle.NOIR_DETECTIVE && attribute == SkillCheckAttribute.LORE -> 2
            style == CharacterStyle.CYBERPUNK_SCOUT && attribute == SkillCheckAttribute.BRAVADO -> 2
            else -> 1
        }

        val matchingTraitCount = storyState.traitScores[attribute.trait] ?: 0
        val storyTraitBonus = when {
            storyState.dominantTrait == attribute.trait -> 2
            matchingTraitCount > 0 -> 1
            else -> 0
        }

        return SkillCheckModifierBreakdown(
            gearBonus = gearBonus,
            personaBonus = personaBonus,
            storyTraitBonus = storyTraitBonus
        )
    }

    fun buildChallengeForLandmark(
        landmark: RealLandmark?,
        style: CharacterStyle,
        loadout: ActiveLoadoutSummary,
        storyState: ExpeditionStoryState,
        attributeOverride: SkillCheckAttribute? = null,
        idSeed: Long = System.currentTimeMillis()
    ): InlineSkillCheck {
        val attribute = attributeOverride ?: recommendedAttributeForLandmark(landmark, style)
        val landmarkName = landmark?.name ?: "Local Sector"
        val breakdown = computeModifierBreakdown(attribute, style, loadout, storyState)
        val baseDc = when (landmark?.category) {
            LandmarkCategory.MUSEUM, LandmarkCategory.MONUMENT -> 14
            LandmarkCategory.PLAQUE -> 13
            LandmarkCategory.PARK -> 12
            LandmarkCategory.COFFEE_SHOP -> 12
            null -> 13
        }
        val (title, prompt) = when (attribute) {
            SkillCheckAttribute.PERCEPTION -> Pair(
                "Hidden Detail Sweep",
                "Scan the architecture and streetscape around $landmarkName for an overlooked cipher, mason mark, or subtle signal."
            )
            SkillCheckAttribute.ARCANA -> Pair(
                "Ley-Line Resonance Check",
                "Attune your compass to the ambient aura pulsing around $landmarkName to reveal a concealed echo."
            )
            SkillCheckAttribute.LORE -> Pair(
                "Archival Deduction",
                "Piece together the era, inscription clues, and local history tied to $landmarkName before the trail fades."
            )
            SkillCheckAttribute.BRAVADO -> Pair(
                "Daring Field Gambit",
                "Step boldly into the scene at $landmarkName and turn an unexpected local encounter to your party's advantage."
            )
        }

        return InlineSkillCheck(
            id = "skill_check_$idSeed",
            title = title,
            prompt = prompt,
            attribute = attribute,
            difficultyClass = baseDc,
            landmarkName = landmarkName,
            modifierBreakdown = breakdown
        )
    }

    fun resolveRoll(
        check: InlineSkillCheck,
        d20Roll: Int,
        xpMultiplier: Double = 1.0
    ): InlineSkillCheck {
        val clampedRoll = d20Roll.coerceIn(1, 20)
        val total = clampedRoll + check.modifierBreakdown.totalModifier
        val outcome = when {
            clampedRoll == 20 || total >= check.difficultyClass + 5 -> SkillCheckOutcome.CRITICAL_SUCCESS
            total >= check.difficultyClass -> SkillCheckOutcome.SUCCESS
            total >= check.difficultyClass - 2 && clampedRoll > 1 -> SkillCheckOutcome.CLOSE_FAILURE
            else -> SkillCheckOutcome.FAILURE
        }
        val baseXp = when (outcome) {
            SkillCheckOutcome.CRITICAL_SUCCESS -> 160
            SkillCheckOutcome.SUCCESS -> 110
            SkillCheckOutcome.CLOSE_FAILURE -> 50
            SkillCheckOutcome.FAILURE -> 25
        }
        val xpAwarded = (baseXp * xpMultiplier.coerceAtLeast(1.0)).roundToInt()

        val narrative = when (outcome) {
            SkillCheckOutcome.CRITICAL_SUCCESS ->
                "Natural mastery! At ${check.landmarkName}, you uncover a rare hidden detail and claim an extra Guild bonus."
            SkillCheckOutcome.SUCCESS ->
                "Clean execution. Your gear and instincts lock onto the clue at ${check.landmarkName}, pushing the quest forward."
            SkillCheckOutcome.CLOSE_FAILURE ->
                "Just shy of the mark—you catch a partial lead at ${check.landmarkName} and still pocket field experience."
            SkillCheckOutcome.FAILURE ->
                "The trail slips for a moment around ${check.landmarkName}, leaving an intriguing twist for your Dungeon Master."
        }

        return check.copy(
            rolledD20 = clampedRoll,
            totalRoll = total,
            outcome = outcome,
            xpAwarded = xpAwarded,
            outcomeNarrative = narrative
        )
    }
}
