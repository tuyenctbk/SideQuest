package com.example.model

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class PhotoProofSource(val id: String, val bonusXp: Int) {
    CAMERA("CAMERA", 40),
    GALLERY("GALLERY", 30),
    PLAQUE_FALLBACK("PLAQUE_FALLBACK", 0)
}

data class StreakMilestone(
    val daysRequired: Int,
    val tierCode: String,
    val bonusXpPercent: Int,
    val rewardRelicName: String?,
    val rewardRelicType: String = "RELIC",
    val rewardRarity: String = "RARE",
    val rewardPowerBonus: Int = 40
)

data class WalkingStreakState(
    val currentStreakDays: Int = 0,
    val longestStreakDays: Int = 0,
    val lastWalkDateIso: String = "",
    val walkedToday: Boolean = false,
    val activeXpBonusPercent: Int = 0,
    val nextMilestone: StreakMilestone = WalkingStreakEngine.MILESTONES.first(),
    val claimedMilestoneDays: Set<Int> = emptySet(),
    val activeDatesIso: Set<String> = emptySet(),
    val recentSevenDaysActive: List<Boolean> = List(7) { false }
) {
    val xpMultiplier: Double
        get() = 1.0 + (activeXpBonusPercent / 100.0)
}

data class StreakUpdateOutcome(
    val updatedState: WalkingStreakState,
    val incrementedToday: Boolean,
    val newlyUnlockedMilestone: StreakMilestone?
)

object WalkingStreakEngine {
    val MILESTONES: List<StreakMilestone> = listOf(
        StreakMilestone(
            daysRequired = 1,
            tierCode = "INITIATE",
            bonusXpPercent = 5,
            rewardRelicName = null
        ),
        StreakMilestone(
            daysRequired = 3,
            tierCode = "BRONZE_STRIDER",
            bonusXpPercent = 10,
            rewardRelicName = "Brass Wayfinder Compass",
            rewardRelicType = "TOOL",
            rewardRarity = "RARE",
            rewardPowerBonus = 50
        ),
        StreakMilestone(
            daysRequired = 7,
            tierCode = "IRON_PATHFINDER",
            bonusXpPercent = 15,
            rewardRelicName = "Sunlit Astrolabe Seal",
            rewardRelicType = "RELIC",
            rewardRarity = "EPIC",
            rewardPowerBonus = 75
        ),
        StreakMilestone(
            daysRequired = 14,
            tierCode = "GRAND_CHRONICLER",
            bonusXpPercent = 20,
            rewardRelicName = "Tome of Endless Roads",
            rewardRelicType = "CHRONICLE",
            rewardRarity = "EPIC",
            rewardPowerBonus = 90
        ),
        StreakMilestone(
            daysRequired = 30,
            tierCode = "MYTHIC_NOMAD",
            bonusXpPercent = 25,
            rewardRelicName = "Crown of the Living Map",
            rewardRelicType = "RELIC",
            rewardRarity = "LEGENDARY",
            rewardPowerBonus = 125
        )
    )

    fun bonusXpPercentForStreak(streakDays: Int): Int {
        if (streakDays <= 0) return 0
        return MILESTONES
            .lastOrNull { streakDays >= it.daysRequired }
            ?.bonusXpPercent ?: 5
    }

    fun nextMilestoneForStreak(streakDays: Int): StreakMilestone {
        return MILESTONES.firstOrNull { it.daysRequired > streakDays }
            ?: MILESTONES.last()
    }

    fun refreshForDate(
        current: WalkingStreakState,
        todayIso: String,
        yesterdayIso: String,
        recentSevenDatesIso: List<String>
    ): WalkingStreakState {
        val walkedToday = current.lastWalkDateIso == todayIso
        val isAlive = walkedToday || current.lastWalkDateIso == yesterdayIso
        val effectiveStreak = if (isAlive) current.currentStreakDays else 0
        val recentFlags = recentSevenDatesIso.map { it in current.activeDatesIso }

        return current.copy(
            currentStreakDays = effectiveStreak,
            walkedToday = walkedToday,
            activeXpBonusPercent = bonusXpPercentForStreak(effectiveStreak),
            nextMilestone = nextMilestoneForStreak(effectiveStreak),
            recentSevenDaysActive = recentFlags
        )
    }

    fun recordWalkActivity(
        current: WalkingStreakState,
        todayIso: String,
        yesterdayIso: String,
        recentSevenDatesIso: List<String>
    ): StreakUpdateOutcome {
        val refreshed = refreshForDate(current, todayIso, yesterdayIso, recentSevenDatesIso)
        if (refreshed.walkedToday) {
            return StreakUpdateOutcome(
                updatedState = refreshed,
                incrementedToday = false,
                newlyUnlockedMilestone = null
            )
        }

        val newStreak = if (refreshed.lastWalkDateIso == yesterdayIso && refreshed.currentStreakDays > 0) {
            refreshed.currentStreakDays + 1
        } else {
            1
        }
        val newLongest = maxOf(refreshed.longestStreakDays, newStreak)
        val newActiveDates = (refreshed.activeDatesIso + todayIso)
            .sortedDescending()
            .take(35)
            .toSet()

        val newlyUnlocked = MILESTONES.firstOrNull { milestone ->
            milestone.rewardRelicName != null &&
                newStreak >= milestone.daysRequired &&
                milestone.daysRequired !in refreshed.claimedMilestoneDays
        }
        val newClaimed = if (newlyUnlocked != null) {
            refreshed.claimedMilestoneDays + newlyUnlocked.daysRequired
        } else {
            refreshed.claimedMilestoneDays
        }

        val recentFlags = recentSevenDatesIso.map { it in newActiveDates }
        val updated = WalkingStreakState(
            currentStreakDays = newStreak,
            longestStreakDays = newLongest,
            lastWalkDateIso = todayIso,
            walkedToday = true,
            activeXpBonusPercent = bonusXpPercentForStreak(newStreak),
            nextMilestone = nextMilestoneForStreak(newStreak),
            claimedMilestoneDays = newClaimed,
            activeDatesIso = newActiveDates,
            recentSevenDaysActive = recentFlags
        )

        return StreakUpdateOutcome(
            updatedState = updated,
            incrementedToday = true,
            newlyUnlockedMilestone = newlyUnlocked
        )
    }

    fun todayAndYesterdayIso(nowMillis: Long = System.currentTimeMillis()): Triple<String, String, List<String>> {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val today = fmt.format(cal.time)
        val recent = mutableListOf<String>()
        for (offset in 6 downTo 0) {
            val dayCal = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, -offset)
            }
            recent.add(fmt.format(dayCal.time))
        }
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val yesterday = fmt.format(cal.time)
        return Triple(today, yesterday, recent)
    }
}

class WalkingStreakStore(context: Context?) {
    private val prefs = context?.applicationContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadState(nowMillis: Long = System.currentTimeMillis()): WalkingStreakState {
        val (today, yesterday, recentSeven) = WalkingStreakEngine.todayAndYesterdayIso(nowMillis)
        if (prefs == null) {
            return WalkingStreakState(recentSevenDaysActive = List(7) { false })
        }
        val currentStreak = prefs.getInt(KEY_CURRENT_STREAK, 0)
        val longestStreak = prefs.getInt(KEY_LONGEST_STREAK, 0)
        val lastDate = prefs.getString(KEY_LAST_WALK_DATE, "").orEmpty()
        val claimedSet = prefs.getStringSet(KEY_CLAIMED_MILESTONES, emptySet())
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            ?: emptySet()
        val activeDates = prefs.getStringSet(KEY_ACTIVE_DATES, emptySet())?.toSet() ?: emptySet()

        val raw = WalkingStreakState(
            currentStreakDays = currentStreak,
            longestStreakDays = longestStreak,
            lastWalkDateIso = lastDate,
            claimedMilestoneDays = claimedSet,
            activeDatesIso = activeDates
        )
        return WalkingStreakEngine.refreshForDate(raw, today, yesterday, recentSeven)
    }

    fun saveState(state: WalkingStreakState) {
        prefs?.edit()
            ?.putInt(KEY_CURRENT_STREAK, state.currentStreakDays)
            ?.putInt(KEY_LONGEST_STREAK, state.longestStreakDays)
            ?.putString(KEY_LAST_WALK_DATE, state.lastWalkDateIso)
            ?.putStringSet(KEY_CLAIMED_MILESTONES, state.claimedMilestoneDays.map { it.toString() }.toSet())
            ?.putStringSet(KEY_ACTIVE_DATES, state.activeDatesIso)
            ?.apply()
    }

    companion object {
        private const val PREFS_NAME = "sidequest_walking_streak_prefs"
        private const val KEY_CURRENT_STREAK = "current_streak_days"
        private const val KEY_LONGEST_STREAK = "longest_streak_days"
        private const val KEY_LAST_WALK_DATE = "last_walk_date_iso"
        private const val KEY_CLAIMED_MILESTONES = "claimed_milestone_days"
        private const val KEY_ACTIVE_DATES = "active_dates_iso"
    }
}
