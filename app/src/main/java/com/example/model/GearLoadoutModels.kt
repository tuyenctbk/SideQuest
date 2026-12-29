package com.example.model

import java.util.Locale

enum class LoadoutSlot(val id: String) {
    RELIC("RELIC"),
    TOOL("TOOL"),
    CHRONICLE("CHRONICLE")
}

data class ActiveLoadoutSummary(
    val relicItem: InventoryItem? = null,
    val toolItem: InventoryItem? = null,
    val chronicleItem: InventoryItem? = null,
    val xpBonusPercent: Int = 0,
    val radarRangeBonusMeters: Int = 0,
    val resonanceBonus: Int = 0,
    val hasFullSetSynergy: Boolean = false
) {
    val equippedSlotCount: Int
        get() = listOfNotNull(relicItem, toolItem, chronicleItem).size

    val xpMultiplier: Double
        get() = 1.0 + (xpBonusPercent / 100.0)

    fun itemForSlot(slot: LoadoutSlot): InventoryItem? = when (slot) {
        LoadoutSlot.RELIC -> relicItem
        LoadoutSlot.TOOL -> toolItem
        LoadoutSlot.CHRONICLE -> chronicleItem
    }
}

object GearLoadoutEngine {
    const val FULL_SET_XP_SYNERGY_PERCENT = 5
    const val FULL_SET_RADAR_SYNERGY_METERS = 8
    const val FULL_SET_RESONANCE_SYNERGY = 10

    fun slotForItem(item: InventoryItem): LoadoutSlot {
        val type = item.itemType.uppercase(Locale.US)
        return when {
            type.contains("CYBER") ||
                type.contains("TOOL") ||
                type.contains("COMPASS") ||
                type.contains("OPTIC") ||
                type.contains("SCAN") ||
                type.contains("DECK") -> LoadoutSlot.TOOL

            type.contains("CHRONICLE") ||
                type.contains("TOME") ||
                type.contains("SCROLL") ||
                type.contains("ELIXIR") ||
                type.contains("LORE") ||
                type.contains("KEYSTONE") -> LoadoutSlot.CHRONICLE

            else -> LoadoutSlot.RELIC
        }
    }

    fun rarityTier(rarity: String): Int = when (rarity.uppercase(Locale.US)) {
        "LEGENDARY", "MYTHIC" -> 4
        "EPIC" -> 3
        "RARE" -> 2
        else -> 1
    }

    fun itemPrimaryPerkValue(item: InventoryItem, slot: LoadoutSlot = slotForItem(item)): Int {
        val tier = rarityTier(item.rarity)
        val powerBoost = (item.powerBonus / 25L).toInt().coerceIn(0, 6)
        return when (slot) {
            LoadoutSlot.RELIC -> (tier * 4) + powerBoost // +4% .. +22% XP
            LoadoutSlot.TOOL -> (tier * 6) + (powerBoost * 2) // +6m .. +36m arrival radar range
            LoadoutSlot.CHRONICLE -> (tier * 6) + (powerBoost * 2) // +6 .. +36 artifact resonance
        }
    }

    fun computeLoadout(inventory: List<InventoryItem>): ActiveLoadoutSummary {
        val equipped = inventory.filter { it.equipped }
        val bySlot = mutableMapOf<LoadoutSlot, InventoryItem>()
        for (item in equipped) {
            val slot = slotForItem(item)
            val existing = bySlot[slot]
            if (existing == null || item.powerBonus > existing.powerBonus) {
                bySlot[slot] = item
            }
        }

        val relic = bySlot[LoadoutSlot.RELIC]
        val tool = bySlot[LoadoutSlot.TOOL]
        val chronicle = bySlot[LoadoutSlot.CHRONICLE]
        val hasFullSet = relic != null && tool != null && chronicle != null

        val xpBonus = (relic?.let { itemPrimaryPerkValue(it, LoadoutSlot.RELIC) } ?: 0) +
            if (hasFullSet) FULL_SET_XP_SYNERGY_PERCENT else 0
        val radarBonus = (tool?.let { itemPrimaryPerkValue(it, LoadoutSlot.TOOL) } ?: 0) +
            if (hasFullSet) FULL_SET_RADAR_SYNERGY_METERS else 0
        val resonanceBonus = (chronicle?.let { itemPrimaryPerkValue(it, LoadoutSlot.CHRONICLE) } ?: 0) +
            if (hasFullSet) FULL_SET_RESONANCE_SYNERGY else 0

        return ActiveLoadoutSummary(
            relicItem = relic,
            toolItem = tool,
            chronicleItem = chronicle,
            xpBonusPercent = xpBonus,
            radarRangeBonusMeters = radarBonus,
            resonanceBonus = resonanceBonus,
            hasFullSetSynergy = hasFullSet
        )
    }
}

data class WalkBarDatum(
    val label: String,
    val distanceMeters: Int,
    val xpEarned: Int,
    val endingTrait: StoryTrait?
)

data class JournalAnalyticsSummary(
    val uniqueRegionsCount: Int = 0,
    val totalDistanceMeters: Long = 0L,
    val totalXpEarned: Long = 0L,
    val completionRatePercent: Int = 0,
    val traitEndingCounts: Map<StoryTrait, Int> = emptyMap(),
    val dominantChroniclerTrait: StoryTrait? = null,
    val recentWalkBars: List<WalkBarDatum> = emptyList()
)

object JournalChronicleAnalytics {
    fun extractStoryEndingTrait(summary: String): StoryTrait? {
        val upper = summary.uppercase(Locale.US)
        return when {
            upper.contains("BOLD PATH") || upper.contains("(BOLD") -> StoryTrait.BOLD
            upper.contains("SCHOLARLY PATH") || upper.contains("(SCHOLARLY") -> StoryTrait.SCHOLARLY
            upper.contains("COVERT PATH") || upper.contains("(COVERT") -> StoryTrait.COVERT
            upper.contains("MYSTIC PATH") || upper.contains("(MYSTIC") -> StoryTrait.MYSTIC
            else -> null
        }
    }

    fun computeAnalytics(
        completedQuests: List<CompletedQuest>,
        allQuests: List<CompletedQuest>,
        activeStoryState: ExpeditionStoryState = ExpeditionStoryState()
    ): JournalAnalyticsSummary {
        val sourceCompleted = if (completedQuests.isNotEmpty()) {
            completedQuests
        } else {
            allQuests.filter { it.status == "COMPLETED" }
        }
        val combined = if (allQuests.isNotEmpty()) allQuests else sourceCompleted
        val uniqueRegions = combined
            .map { it.location.substringBefore(" —").trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .size

        val totalDist = sourceCompleted.sumOf { it.distanceMeters }
        val totalXp = sourceCompleted.sumOf { it.xpEarned }
        val completionRate = if (combined.isEmpty()) {
            0
        } else {
            ((sourceCompleted.size.toFloat() / combined.size.toFloat()) * 100f).toInt().coerceIn(0, 100)
        }

        val counts = mutableMapOf<StoryTrait, Int>()
        sourceCompleted.forEach { quest ->
            val trait = extractStoryEndingTrait(quest.summary)
            if (trait != null) {
                counts[trait] = (counts[trait] ?: 0) + 1
            }
        }
        // Include active expedition dominant trait if no completed endings recorded yet
        if (counts.isEmpty()) {
            activeStoryState.dominantTrait?.let { activeTrait ->
                counts[activeTrait] = (counts[activeTrait] ?: 0) + 1
            }
        }

        val dominant = counts.entries
            .sortedWith(compareByDescending<Map.Entry<StoryTrait, Int>> { it.value }.thenBy { it.key.ordinal })
            .firstOrNull()
            ?.key

        val bars = sourceCompleted.take(6).reversed().mapIndexed { idx, quest ->
            val shortLabel = quest.location
                .substringBefore(" —")
                .substringBefore(",")
                .trim()
                .take(8)
                .ifBlank { "#${idx + 1}" }
            WalkBarDatum(
                label = shortLabel,
                distanceMeters = quest.distanceMeters.toInt().coerceAtLeast(100),
                xpEarned = quest.xpEarned.toInt().coerceAtLeast(50),
                endingTrait = extractStoryEndingTrait(quest.summary)
            )
        }

        return JournalAnalyticsSummary(
            uniqueRegionsCount = uniqueRegions,
            totalDistanceMeters = totalDist,
            totalXpEarned = totalXp,
            completionRatePercent = completionRate,
            traitEndingCounts = counts.toMap(),
            dominantChroniclerTrait = dominant,
            recentWalkBars = bars
        )
    }
}
