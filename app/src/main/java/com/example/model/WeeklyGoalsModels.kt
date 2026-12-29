package com.example.model

import android.content.Context
import android.content.SharedPreferences
import java.util.Calendar

data class ExpeditionRecapData(
    val title: String,
    val regionName: String,
    val style: CharacterStyle,
    val totalDistanceMeters: Long,
    val stopsCleared: Int,
    val totalStops: Int,
    val xpEarned: Long,
    val streakDays: Int,
    val endingTrait: StoryTrait?,
    val summary: String,
    val unlockedRelics: List<String>,
    val stopsSummary: List<String>
)

enum class WeeklyGoalType(
    val id: String,
    val targetValue: Int,
    val rewardXp: Long
) {
    DISTANCE(id = "distance", targetValue = 5000, rewardXp = 150L),
    STOPS(id = "stops", targetValue = 8, rewardXp = 125L),
    WALKS(id = "walks", targetValue = 2, rewardXp = 200L)
}

data class WeeklyGoalsState(
    val weekKey: String = "",
    val distanceMeters: Int = 0,
    val stopsCleared: Int = 0,
    val completedWalks: Int = 0,
    val claimedGoalIds: Set<String> = emptySet()
) {
    fun progressFor(type: WeeklyGoalType): Int = when (type) {
        WeeklyGoalType.DISTANCE -> distanceMeters
        WeeklyGoalType.STOPS -> stopsCleared
        WeeklyGoalType.WALKS -> completedWalks
    }

    fun isGoalCompleted(type: WeeklyGoalType): Boolean =
        progressFor(type) >= type.targetValue

    fun isGoalClaimed(type: WeeklyGoalType): Boolean =
        type.id in claimedGoalIds

    fun canClaim(type: WeeklyGoalType): Boolean =
        isGoalCompleted(type) && !isGoalClaimed(type)

    val completedCount: Int
        get() = WeeklyGoalType.entries.count { isGoalCompleted(it) }
}

object WeeklyGoalsEngine {

    fun currentWeekKey(epochMs: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance()
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.minimalDaysInFirstWeek = 4
        cal.timeInMillis = epochMs
        val year = if (cal.isWeekDateSupported) cal.weekYear else cal.get(Calendar.YEAR)
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        return "$year-W${week.toString().padStart(2, '0')}"
    }

    fun ensureCurrentWeek(state: WeeklyGoalsState, weekKey: String): WeeklyGoalsState {
        return if (state.weekKey == weekKey) state else WeeklyGoalsState(weekKey = weekKey)
    }

    fun recordStopCleared(
        state: WeeklyGoalsState,
        distanceMeters: Int,
        completedFullWalk: Boolean,
        weekKey: String
    ): WeeklyGoalsState {
        val base = ensureCurrentWeek(state, weekKey)
        return base.copy(
            distanceMeters = (base.distanceMeters + distanceMeters.coerceAtLeast(0)).coerceAtMost(100_000),
            stopsCleared = (base.stopsCleared + 1).coerceAtMost(500),
            completedWalks = (base.completedWalks + if (completedFullWalk) 1 else 0).coerceAtMost(100)
        )
    }

    fun claimGoal(
        state: WeeklyGoalsState,
        type: WeeklyGoalType,
        weekKey: String
    ): Pair<WeeklyGoalsState, Long> {
        val base = ensureCurrentWeek(state, weekKey)
        if (!base.canClaim(type)) return base to 0L
        return base.copy(claimedGoalIds = base.claimedGoalIds + type.id) to type.rewardXp
    }
}

object WeeklyGoalsCodec {
    private const val SEP = "|"

    fun encode(state: WeeklyGoalsState): String {
        val claimed = state.claimedGoalIds.sorted().joinToString(",")
        return listOf(
            state.weekKey,
            state.distanceMeters.toString(),
            state.stopsCleared.toString(),
            state.completedWalks.toString(),
            claimed
        ).joinToString(SEP)
    }

    fun decode(raw: String?): WeeklyGoalsState {
        if (raw.isNullOrBlank()) return WeeklyGoalsState()
        val parts = raw.split(SEP)
        if (parts.size < 5) return WeeklyGoalsState()
        val claimed = parts[4].split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        return WeeklyGoalsState(
            weekKey = parts[0],
            distanceMeters = parts[1].toIntOrNull()?.coerceAtLeast(0) ?: 0,
            stopsCleared = parts[2].toIntOrNull()?.coerceAtLeast(0) ?: 0,
            completedWalks = parts[3].toIntOrNull()?.coerceAtLeast(0) ?: 0,
            claimedGoalIds = claimed
        )
    }
}

class WeeklyGoalsStore(context: Context?) {
    private val prefs: SharedPreferences? =
        context?.applicationContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): WeeklyGoalsState {
        val weekKey = WeeklyGoalsEngine.currentWeekKey()
        val decoded = WeeklyGoalsCodec.decode(prefs?.getString(KEY_STATE, null))
        return WeeklyGoalsEngine.ensureCurrentWeek(decoded, weekKey)
    }

    fun save(state: WeeklyGoalsState) {
        prefs?.edit()
            ?.putString(KEY_STATE, WeeklyGoalsCodec.encode(state))
            ?.apply()
    }

    companion object {
        private const val PREFS_NAME = "sidequest_weekly_goals"
        private const val KEY_STATE = "weekly_goals_v1"
    }
}
