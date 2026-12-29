package com.example.model

import java.util.Locale

data class HeroAttributeStat(
    val attribute: SkillCheckAttribute,
    val rating: Int,
    val modifier: Int,
    val breakdown: SkillCheckModifierBreakdown
)

data class HeroRpgProfileSnapshot(
    val level: Long = 1L,
    val xp: Long = 0L,
    val rank: ExplorerRank = ExplorerRank.INITIATE,
    val nextRank: ExplorerRank? = ExplorerRank.PATHFINDER,
    val levelsToNextRank: Int = 1,
    val powerRating: Int = 10,
    val attributes: List<HeroAttributeStat> = emptyList(),
    val strongestAttribute: SkillCheckAttribute = SkillCheckAttribute.PERCEPTION,
    val rankXpBonusPercent: Int = 0,
    val gearXpBonusPercent: Int = 0
) {
    val totalXpBonusPercent: Int
        get() = rankXpBonusPercent + gearXpBonusPercent

    val strongestModifier: Int
        get() = attributes.firstOrNull { it.attribute == strongestAttribute }?.modifier ?: 0
}

data class RelicFusionPreview(
    val first: InventoryItem,
    val second: InventoryItem,
    val resultName: String,
    val resultItemType: String,
    val resultRarity: String,
    val resultPowerBonus: Int,
    val xpReward: Int,
    val targetSlot: LoadoutSlot
)

data class RankUpCelebrationEvent(
    val previousLevel: Long,
    val newLevel: Long,
    val previousRank: ExplorerRank,
    val newRank: ExplorerRank,
    val isNewRankTier: Boolean
)

object HeroStatsAndForgeEngine {

    fun rankXpBonusPercent(rank: ExplorerRank): Int = when (rank) {
        ExplorerRank.INITIATE -> 0
        ExplorerRank.PATHFINDER -> 10
        ExplorerRank.LOREKEEPER -> 20
        ExplorerRank.GRAND_CARTOGRAPHER -> 35
        ExplorerRank.MYTHIC_VANGUARD -> 50
    }

    fun minLevelForRank(rank: ExplorerRank): Long = when (rank) {
        ExplorerRank.INITIATE -> 1L
        ExplorerRank.PATHFINDER -> 2L
        ExplorerRank.LOREKEEPER -> 4L
        ExplorerRank.GRAND_CARTOGRAPHER -> 6L
        ExplorerRank.MYTHIC_VANGUARD -> 10L
    }

    fun nextRankAfter(rank: ExplorerRank): ExplorerRank? = when (rank) {
        ExplorerRank.INITIATE -> ExplorerRank.PATHFINDER
        ExplorerRank.PATHFINDER -> ExplorerRank.LOREKEEPER
        ExplorerRank.LOREKEEPER -> ExplorerRank.GRAND_CARTOGRAPHER
        ExplorerRank.GRAND_CARTOGRAPHER -> ExplorerRank.MYTHIC_VANGUARD
        ExplorerRank.MYTHIC_VANGUARD -> null
    }

    fun detectLevelOrRankUp(oldLevel: Long, newLevel: Long): RankUpCelebrationEvent? {
        if (newLevel <= oldLevel) return null
        val prevRank = ExplorerRank.fromLevel(oldLevel)
        val nextRank = ExplorerRank.fromLevel(newLevel)
        return RankUpCelebrationEvent(
            previousLevel = oldLevel,
            newLevel = newLevel,
            previousRank = prevRank,
            newRank = nextRank,
            isNewRankTier = nextRank.ordinal > prevRank.ordinal
        )
    }

    fun computeHeroSnapshot(
        profile: AdventurerProfile?,
        style: CharacterStyle,
        loadout: ActiveLoadoutSummary,
        storyState: ExpeditionStoryState,
        inventory: List<InventoryItem>,
        artifacts: List<FoundArtifact>
    ): HeroRpgProfileSnapshot {
        val level = (profile?.level ?: 1L).coerceAtLeast(1L)
        val xp = (profile?.xp ?: 0L).coerceAtLeast(0L)
        val rank = ExplorerRank.fromLevel(level)
        val nextRank = nextRankAfter(rank)
        val levelsToNext = nextRank?.let { (minLevelForRank(it) - level).toInt().coerceAtLeast(1) } ?: 0
        val rankMasteryBonus = rank.ordinal.coerceIn(0, 4)

        val equippedPower = inventory.filter { it.equipped }.sumOf { it.powerBonus.toInt().coerceAtLeast(0) }
        val artifactResonance = artifacts.sumOf { it.resonanceValue.toInt().coerceAtLeast(0) }
        val powerRating = (equippedPower + (artifactResonance / 3) + (level.toInt() * 12)).coerceAtLeast(10)

        val attributes = SkillCheckAttribute.entries.map { attr ->
            val breakdown = SkillCheckEngine.computeModifierBreakdown(
                attribute = attr,
                style = style,
                loadout = loadout,
                storyState = storyState
            )
            val totalMod = breakdown.totalModifier + (rankMasteryBonus / 2)
            // Normalize into a visually balanced 22..100 radar rating
            val rating = (24 + (totalMod * 8) + (rankMasteryBonus * 4)).coerceIn(20, 100)
            HeroAttributeStat(
                attribute = attr,
                rating = rating,
                modifier = totalMod,
                breakdown = breakdown
            )
        }

        val strongest = attributes.maxByOrNull { it.rating * 10 + it.modifier }?.attribute
            ?: SkillCheckAttribute.PERCEPTION

        return HeroRpgProfileSnapshot(
            level = level,
            xp = xp,
            rank = rank,
            nextRank = nextRank,
            levelsToNextRank = levelsToNext,
            powerRating = powerRating,
            attributes = attributes,
            strongestAttribute = strongest,
            rankXpBonusPercent = rankXpBonusPercent(rank),
            gearXpBonusPercent = loadout.xpBonusPercent
        )
    }

    fun rarityFromTier(tier: Int): String = when {
        tier >= 4 -> "LEGENDARY"
        tier == 3 -> "EPIC"
        tier == 2 -> "RARE"
        else -> "COMMON"
    }

    fun previewFusion(
        first: InventoryItem,
        second: InventoryItem,
        style: CharacterStyle
    ): RelicFusionPreview {
        val tierA = GearLoadoutEngine.rarityTier(first.rarity)
        val tierB = GearLoadoutEngine.rarityTier(second.rarity)
        val targetTier = (maxOf(tierA, tierB) + 1).coerceIn(2, 4)
        val targetRarity = rarityFromTier(targetTier)
        val targetSlot = GearLoadoutEngine.slotForItem(first)

        val resultType = when (targetSlot) {
            LoadoutSlot.TOOL -> "CYBER_DECK"
            LoadoutSlot.CHRONICLE -> "CHRONICLE"
            LoadoutSlot.RELIC -> if (targetTier >= 4) "KEYSTONE" else "RELIC"
        }

        val tierPowerFloor = when (targetTier) {
            4 -> 95
            3 -> 55
            else -> 30
        }
        val bonusBoost = when (targetTier) {
            4 -> 45
            3 -> 28
            else -> 16
        }
        val combinedPower = maxOf(
            tierPowerFloor,
            (first.powerBonus + second.powerBonus + bonusBoost).toInt()
        ).coerceAtMost(500)

        val xpReward = when (targetTier) {
            4 -> 250
            3 -> 175
            else -> 120
        }

        val prefix = when (targetTier) {
            4 -> "Mythic"
            3 -> "Ascended"
            else -> "Refined"
        }
        val baseTitle = when (targetSlot) {
            LoadoutSlot.TOOL -> when (style) {
                CharacterStyle.CYBERPUNK_SCOUT -> "Neural Compass"
                CharacterStyle.VICTORIAN_HISTORIAN -> "Aether Sextant"
                CharacterStyle.ARCANE_CARTOGRAPHER -> "Starlight Astrolabe"
                CharacterStyle.NOIR_DETECTIVE -> "Cipher Lens"
            }
            LoadoutSlot.CHRONICLE -> when (style) {
                CharacterStyle.CYBERPUNK_SCOUT -> "Encrypted Codex"
                CharacterStyle.VICTORIAN_HISTORIAN -> "Royal Folio"
                CharacterStyle.ARCANE_CARTOGRAPHER -> "Astral Grimoire"
                CharacterStyle.NOIR_DETECTIVE -> "Master Casebook"
            }
            LoadoutSlot.RELIC -> when (style) {
                CharacterStyle.CYBERPUNK_SCOUT -> "Singularity Core"
                CharacterStyle.VICTORIAN_HISTORIAN -> "Sovereign Signet"
                CharacterStyle.ARCANE_CARTOGRAPHER -> "Ley-Line Prism"
                CharacterStyle.NOIR_DETECTIVE -> "Obsidian Badge"
            }
        }
        val resultName = "$prefix $baseTitle"

        return RelicFusionPreview(
            first = first,
            second = second,
            resultName = resultName,
            resultItemType = resultType,
            resultRarity = targetRarity,
            resultPowerBonus = combinedPower,
            xpReward = xpReward,
            targetSlot = targetSlot
        )
    }

    fun selectDefaultFusionPair(inventory: List<InventoryItem>): Pair<InventoryItem, InventoryItem>? {
        if (inventory.size < 2) return null
        val sortedAsc = inventory.sortedWith(
            compareBy<InventoryItem> { GearLoadoutEngine.rarityTier(it.rarity) }
                .thenBy { it.equipped }
                .thenBy { it.powerBonus }
        )
        // Prefer matching rarity pairs below Legendary first
        val nonLegendary = sortedAsc.filter { GearLoadoutEngine.rarityTier(it.rarity) < 4 }
        val byRarity = nonLegendary.groupBy { it.rarity.uppercase(Locale.US) }
        val sameRarityPair = byRarity.values.firstOrNull { it.size >= 2 }
        if (sameRarityPair != null) {
            return sameRarityPair[0] to sameRarityPair[1]
        }
        return sortedAsc[0] to sortedAsc[1]
    }
}
