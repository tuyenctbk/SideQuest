package com.example.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class MonthlyWalkingRecap(
    val monthLabel: String,
    val walksCompleted: Int,
    val totalDistanceMeters: Long,
    val totalXpEarned: Long,
    val stopsCleared: Int,
    val uniqueRegions: Int,
    val topRegion: String,
    val dominantTrait: StoryTrait?,
    val streakDays: Int,
    val highlights: List<String>,
    val isCurrentMonthFiltered: Boolean
)

object MonthlyRecapEngine {

    fun computeCurrentMonth(
        completedQuests: List<CompletedQuest>,
        streakDays: Int,
        activeStoryState: ExpeditionStoryState = ExpeditionStoryState(),
        defaultRegion: String = "Local Sector",
        nowMillis: Long = System.currentTimeMillis()
    ): MonthlyWalkingRecap {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        return computeForYearMonth(
            completedQuests = completedQuests,
            year = cal.get(Calendar.YEAR),
            monthZeroBased = cal.get(Calendar.MONTH),
            streakDays = streakDays,
            activeStoryState = activeStoryState,
            defaultRegion = defaultRegion
        )
    }

    fun computeForYearMonth(
        completedQuests: List<CompletedQuest>,
        year: Int,
        monthZeroBased: Int,
        streakDays: Int,
        activeStoryState: ExpeditionStoryState = ExpeditionStoryState(),
        defaultRegion: String = "Local Sector"
    ): MonthlyWalkingRecap {
        val headerCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val monthLabel = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(headerCal.time)

        val monthMatches = completedQuests.filter { quest ->
            val ts = quest.completedAt ?: quest.updatedAt ?: quest.createdAt
            if (ts == null) {
                false
            } else {
                val qCal = Calendar.getInstance().apply { time = ts.toDate() }
                qCal.get(Calendar.YEAR) == year && qCal.get(Calendar.MONTH) == monthZeroBased
            }
        }

        val usingCurrentMonth = monthMatches.isNotEmpty()
        val source = if (usingCurrentMonth) monthMatches else completedQuests

        val totalDistance = source.sumOf { it.distanceMeters.coerceAtLeast(0L) }
        val totalXp = source.sumOf { it.xpEarned.coerceAtLeast(0L) }
        val stopsCleared = source.sumOf {
            val count = if (it.completedStops > 0L) it.completedStops else it.landmarksCount
            count.toInt().coerceAtLeast(0)
        }

        val regionCounts = source
            .map { it.location.substringBefore(" —").trim() }
            .filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()

        val topRegion = regionCounts.entries
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .firstOrNull()
            ?.key
            ?: defaultRegion.ifBlank { "Local Sector" }

        val traitCounts = mutableMapOf<StoryTrait, Int>()
        source.forEach { q ->
            JournalChronicleAnalytics.extractStoryEndingTrait(q.summary)?.let { trait ->
                traitCounts[trait] = (traitCounts[trait] ?: 0) + 1
            }
        }
        val dominantTrait = traitCounts.entries
            .sortedWith(compareByDescending<Map.Entry<StoryTrait, Int>> { it.value }.thenBy { it.key.ordinal })
            .firstOrNull()
            ?.key
            ?: activeStoryState.dominantTrait

        val highlights = source
            .map { it.questName.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .take(3)

        return MonthlyWalkingRecap(
            monthLabel = monthLabel,
            walksCompleted = source.size,
            totalDistanceMeters = totalDistance,
            totalXpEarned = totalXp,
            stopsCleared = stopsCleared,
            uniqueRegions = regionCounts.size,
            topRegion = topRegion,
            dominantTrait = dominantTrait,
            streakDays = streakDays,
            highlights = highlights,
            isCurrentMonthFiltered = usingCurrentMonth
        )
    }
}
