package com.example.model

enum class StoryTrait(
    val id: String,
    val baseXpBonusPercent: Int,
    val baseResonanceBonus: Int
) {
    BOLD(id = "BOLD", baseXpBonusPercent = 15, baseResonanceBonus = 8),
    SCHOLARLY(id = "SCHOLARLY", baseXpBonusPercent = 10, baseResonanceBonus = 15),
    COVERT(id = "COVERT", baseXpBonusPercent = 12, baseResonanceBonus = 12),
    MYSTIC(id = "MYSTIC", baseXpBonusPercent = 8, baseResonanceBonus = 20)
}

data class StoryChoiceOption(
    val index: Int,
    val label: String,
    val trait: StoryTrait,
    val xpBonusPercent: Int,
    val resonanceBonus: Int,
    val unlocksSecretHint: Boolean,
    val isSynergyMatch: Boolean
)

data class StoryDecisionRecord(
    val stopIndex: Int,
    val stopName: String,
    val chosenLabel: String,
    val trait: StoryTrait,
    val appliedXpBonusPercent: Int,
    val appliedResonanceBonus: Int
)

data class ExpeditionStoryState(
    val traitScores: Map<StoryTrait, Int> = emptyMap(),
    val choiceHistory: List<StoryDecisionRecord> = emptyList(),
    val activePerkTrait: StoryTrait? = null,
    val cumulativeBonusXpPercent: Int = 0,
    val cumulativeResonanceBonus: Int = 0,
    val secretHintUnlockedForNextStop: Boolean = false,
    val lastClearedStopName: String? = null,
    val lastChosenTrait: StoryTrait? = null,
    val expeditionEndingTrait: StoryTrait? = null
) {
    val dominantTrait: StoryTrait?
        get() = traitScores.entries
            .sortedWith(compareByDescending<Map.Entry<StoryTrait, Int>> { it.value }.thenBy { it.key.ordinal })
            .firstOrNull { it.value > 0 }
            ?.key

    val decisionCount: Int
        get() = choiceHistory.size
}

data class AppliedStoryOutcome(
    val updatedState: ExpeditionStoryState,
    val appliedXpMultiplier: Double,
    val appliedResonanceBonus: Int,
    val synergyTriggered: Boolean,
    val expeditionEndingTrait: StoryTrait?
)

object BranchingStoryEngine {
    const val MAX_CUMULATIVE_XP_BONUS_PERCENT = 45
    const val MAX_CUMULATIVE_RESONANCE_BONUS = 60

    fun buildOptionsForLandmark(
        landmark: RealLandmark,
        style: CharacterStyle,
        storyState: ExpeditionStoryState
    ): List<StoryChoiceOption> {
        val rawChoices = landmark.actionChoices.ifEmpty {
            listOf(
                "Inspect the landmark closely",
                "Chart hidden angles around the site",
                "Attune to the site's lingering echo"
            )
        }

        val traitPalette = when (style) {
            CharacterStyle.CYBERPUNK_SCOUT -> listOf(StoryTrait.COVERT, StoryTrait.BOLD, StoryTrait.SCHOLARLY)
            CharacterStyle.VICTORIAN_HISTORIAN -> listOf(StoryTrait.SCHOLARLY, StoryTrait.COVERT, StoryTrait.MYSTIC)
            CharacterStyle.ARCANE_CARTOGRAPHER -> listOf(StoryTrait.MYSTIC, StoryTrait.SCHOLARLY, StoryTrait.BOLD)
            CharacterStyle.NOIR_DETECTIVE -> listOf(StoryTrait.COVERT, StoryTrait.SCHOLARLY, StoryTrait.BOLD)
        }

        val categoryShift = when (landmark.category) {
            LandmarkCategory.PARK -> 0
            LandmarkCategory.PLAQUE -> 1
            LandmarkCategory.COFFEE_SHOP -> 2
            LandmarkCategory.MONUMENT, LandmarkCategory.MUSEUM -> 0
        }

        val dominant = storyState.dominantTrait

        return rawChoices.take(3).mapIndexed { idx, actionText ->
            val trait = traitPalette[(idx + categoryShift) % traitPalette.size]
            val synergy = dominant != null && dominant == trait
            val xpBonus = trait.baseXpBonusPercent + if (synergy) 5 else 0
            val resonance = trait.baseResonanceBonus + if (synergy) 6 else 0
            val unlocksHint = trait == StoryTrait.SCHOLARLY || trait == StoryTrait.COVERT
            StoryChoiceOption(
                index = idx,
                label = actionText,
                trait = trait,
                xpBonusPercent = xpBonus,
                resonanceBonus = resonance,
                unlocksSecretHint = unlocksHint,
                isSynergyMatch = synergy
            )
        }
    }

    fun applyDecision(
        currentState: ExpeditionStoryState,
        stopIndex: Int,
        landmark: RealLandmark,
        option: StoryChoiceOption,
        isFinalStop: Boolean
    ): AppliedStoryOutcome {
        val prevScores = currentState.traitScores.toMutableMap()
        val newScore = (prevScores[option.trait] ?: 0) + 1
        prevScores[option.trait] = newScore

        // Lasting effects from prior choices boost this stop, then this choice strengthens future stops.
        val incomingXpBonusPercent = currentState.cumulativeBonusXpPercent
        val incomingResonanceBonus = currentState.cumulativeResonanceBonus
        val effectiveXpPercent = (incomingXpBonusPercent + option.xpBonusPercent)
            .coerceAtMost(MAX_CUMULATIVE_XP_BONUS_PERCENT)
        val effectiveMultiplier = 1.0 + (effectiveXpPercent / 100.0)
        val effectiveResonance = (incomingResonanceBonus + option.resonanceBonus)
            .coerceAtMost(MAX_CUMULATIVE_RESONANCE_BONUS)

        val nextCumulativeXp = (currentState.cumulativeBonusXpPercent + option.xpBonusPercent)
            .coerceAtMost(MAX_CUMULATIVE_XP_BONUS_PERCENT)
        val nextCumulativeResonance = (currentState.cumulativeResonanceBonus + option.resonanceBonus)
            .coerceAtMost(MAX_CUMULATIVE_RESONANCE_BONUS)

        val record = StoryDecisionRecord(
            stopIndex = stopIndex,
            stopName = landmark.name,
            chosenLabel = option.label,
            trait = option.trait,
            appliedXpBonusPercent = effectiveXpPercent,
            appliedResonanceBonus = effectiveResonance
        )

        val dominantAfter = prevScores.entries
            .sortedWith(compareByDescending<Map.Entry<StoryTrait, Int>> { it.value }.thenBy { it.key.ordinal })
            .firstOrNull { it.value > 0 }
            ?.key ?: option.trait

        val endingTrait = if (isFinalStop) dominantAfter else currentState.expeditionEndingTrait

        val nextState = currentState.copy(
            traitScores = prevScores.toMap(),
            choiceHistory = currentState.choiceHistory + record,
            activePerkTrait = dominantAfter,
            cumulativeBonusXpPercent = nextCumulativeXp,
            cumulativeResonanceBonus = nextCumulativeResonance,
            secretHintUnlockedForNextStop = option.unlocksSecretHint,
            lastClearedStopName = landmark.name,
            lastChosenTrait = option.trait,
            expeditionEndingTrait = endingTrait
        )

        return AppliedStoryOutcome(
            updatedState = nextState,
            appliedXpMultiplier = effectiveMultiplier,
            appliedResonanceBonus = effectiveResonance,
            synergyTriggered = option.isSynergyMatch,
            expeditionEndingTrait = endingTrait
        )
    }
}
