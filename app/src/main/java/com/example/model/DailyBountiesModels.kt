package com.example.model

import android.content.Context
import android.content.SharedPreferences
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

enum class DailyBountyKind(val id: String) {
    WALK_DISTANCE("WALK_DISTANCE"),
    LANDMARK_STOPS("LANDMARK_STOPS"),
    CATEGORY_SCOUT("CATEGORY_SCOUT"),
    SKILL_CHECK("SKILL_CHECK"),
    VISION_SCAN("VISION_SCAN"),
    COOP_PING("COOP_PING");

    companion object {
        fun fromId(raw: String?): DailyBountyKind =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: LANDMARK_STOPS
    }
}

data class DailyBountyChallenge(
    val id: String,
    val kind: DailyBountyKind,
    val targetValue: Int,
    val progress: Int = 0,
    val baseRewardXp: Long,
    val targetCategory: LandmarkCategory? = null,
    val isClaimed: Boolean = false
) {
    val isCompleted: Boolean
        get() = progress >= targetValue

    val canClaim: Boolean
        get() = isCompleted && !isClaimed

    val progressFraction: Float
        get() = if (targetValue <= 0) 0f else (progress.toFloat() / targetValue.toFloat()).coerceIn(0f, 1f)
}

data class DailyBountiesState(
    val dayKey: String = "",
    val challenges: List<DailyBountyChallenge> = emptyList(),
    val allClearBonusClaimed: Boolean = false
) {
    val completedCount: Int
        get() = challenges.count { it.isCompleted }

    val claimableCount: Int
        get() = challenges.count { it.canClaim } + if (canClaimAllClearBonus) 1 else 0

    val canClaimAllClearBonus: Boolean
        get() = challenges.isNotEmpty() && challenges.all { it.isCompleted } && !allClearBonusClaimed
}

object DailyBountiesEngine {
    const val ALL_CLEAR_BASE_XP = 150L

    fun currentDayKey(epochMs: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance()
        cal.timeInMillis = epochMs
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    }

    fun millisUntilNextReset(epochMs: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = epochMs
        cal.add(Calendar.DAY_OF_YEAR, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return (cal.timeInMillis - epochMs).coerceAtLeast(60_000L)
    }

    fun formatCountdownHoursMinutes(epochMs: Long = System.currentTimeMillis()): Pair<Int, Int> {
        val totalMinutes = (millisUntilNextReset(epochMs) / 60_000L).toInt().coerceAtLeast(1)
        return (totalMinutes / 60) to (totalMinutes % 60)
    }

    fun streakBonusPercent(streakDays: Int): Int = when {
        streakDays >= 14 -> 50
        streakDays >= 7 -> 35
        streakDays >= 4 -> 20
        streakDays >= 2 -> 10
        else -> 0
    }

    fun effectiveXpReward(baseXp: Long, streakDays: Int): Long {
        val bonusPct = streakBonusPercent(streakDays)
        return kotlin.math.round(baseXp * (1.0 + bonusPct / 100.0)).toLong().coerceAtLeast(baseXp)
    }

    fun generateDailyChallenges(dayKey: String): List<DailyBountyChallenge> {
        val seed = abs(dayKey.hashCode())

        val distanceTargets = listOf(800, 1200, 1500)
        val distanceTarget = distanceTargets[seed % distanceTargets.size]
        val distanceXp = when (distanceTarget) {
            1500 -> 110L
            1200 -> 90L
            else -> 75L
        }

        val slot1 = DailyBountyChallenge(
            id = "daily_dist_${dayKey}",
            kind = DailyBountyKind.WALK_DISTANCE,
            targetValue = distanceTarget,
            baseRewardXp = distanceXp
        )

        val scoutCategories = listOf(
            LandmarkCategory.PARK,
            LandmarkCategory.COFFEE_SHOP,
            LandmarkCategory.PLAQUE,
            LandmarkCategory.MONUMENT,
            LandmarkCategory.MUSEUM
        )
        val slot2 = if ((seed / 3) % 2 == 0) {
            val stopTarget = if ((seed / 7) % 2 == 0) 2 else 3
            DailyBountyChallenge(
                id = "daily_stops_${dayKey}",
                kind = DailyBountyKind.LANDMARK_STOPS,
                targetValue = stopTarget,
                baseRewardXp = if (stopTarget >= 3) 105L else 80L
            )
        } else {
            val cat = scoutCategories[(seed / 5) % scoutCategories.size]
            DailyBountyChallenge(
                id = "daily_cat_${cat.id}_${dayKey}",
                kind = DailyBountyKind.CATEGORY_SCOUT,
                targetValue = 1,
                baseRewardXp = 85L,
                targetCategory = cat
            )
        }

        val slot3Kind = when ((seed / 11) % 3) {
            0 -> DailyBountyKind.SKILL_CHECK
            1 -> DailyBountyKind.VISION_SCAN
            else -> DailyBountyKind.COOP_PING
        }
        val slot3Xp = when (slot3Kind) {
            DailyBountyKind.SKILL_CHECK -> 90L
            DailyBountyKind.VISION_SCAN -> 100L
            else -> 75L
        }
        val slot3 = DailyBountyChallenge(
            id = "daily_act_${slot3Kind.id.lowercase(Locale.US)}_${dayKey}",
            kind = slot3Kind,
            targetValue = 1,
            baseRewardXp = slot3Xp
        )

        return listOf(slot1, slot2, slot3)
    }

    fun ensureCurrentDay(state: DailyBountiesState, dayKey: String): DailyBountiesState {
        return if (state.dayKey == dayKey && state.challenges.isNotEmpty()) {
            state
        } else {
            DailyBountiesState(
                dayKey = dayKey,
                challenges = generateDailyChallenges(dayKey),
                allClearBonusClaimed = false
            )
        }
    }

    fun recordStopCleared(
        state: DailyBountiesState,
        distanceMeters: Int,
        category: LandmarkCategory,
        dayKey: String
    ): DailyBountiesState {
        val base = ensureCurrentDay(state, dayKey)
        val safeDist = distanceMeters.coerceAtLeast(0)
        val updated = base.challenges.map { challenge ->
            when (challenge.kind) {
                DailyBountyKind.WALK_DISTANCE -> challenge.copy(
                    progress = (challenge.progress + safeDist).coerceAtMost(challenge.targetValue)
                )
                DailyBountyKind.LANDMARK_STOPS -> challenge.copy(
                    progress = (challenge.progress + 1).coerceAtMost(challenge.targetValue)
                )
                DailyBountyKind.CATEGORY_SCOUT -> {
                    val match = challenge.targetCategory == category ||
                        (challenge.targetCategory == LandmarkCategory.PLAQUE && category == LandmarkCategory.MONUMENT) ||
                        (challenge.targetCategory == LandmarkCategory.MONUMENT && category == LandmarkCategory.PLAQUE)
                    if (match) {
                        challenge.copy(progress = (challenge.progress + 1).coerceAtMost(challenge.targetValue))
                    } else {
                        challenge
                    }
                }
                else -> challenge
            }
        }
        return base.copy(challenges = updated)
    }

    fun recordSkillCheckRolled(state: DailyBountiesState, dayKey: String): DailyBountiesState =
        incrementByKind(state, DailyBountyKind.SKILL_CHECK, dayKey)

    fun recordVisionScanVerified(state: DailyBountiesState, dayKey: String): DailyBountiesState =
        incrementByKind(state, DailyBountyKind.VISION_SCAN, dayKey)

    fun recordPartyPingShared(state: DailyBountiesState, dayKey: String): DailyBountiesState =
        incrementByKind(state, DailyBountyKind.COOP_PING, dayKey)

    private fun incrementByKind(
        state: DailyBountiesState,
        kind: DailyBountyKind,
        dayKey: String
    ): DailyBountiesState {
        val base = ensureCurrentDay(state, dayKey)
        val updated = base.challenges.map { challenge ->
            if (challenge.kind == kind) {
                challenge.copy(progress = (challenge.progress + 1).coerceAtMost(challenge.targetValue))
            } else {
                challenge
            }
        }
        return base.copy(challenges = updated)
    }

    fun claimChallenge(
        state: DailyBountiesState,
        challengeId: String,
        streakDays: Int,
        dayKey: String
    ): Pair<DailyBountiesState, Long> {
        val base = ensureCurrentDay(state, dayKey)
        val target = base.challenges.firstOrNull { it.id == challengeId } ?: return base to 0L
        if (!target.canClaim) return base to 0L
        val xp = effectiveXpReward(target.baseRewardXp, streakDays)
        val updated = base.challenges.map {
            if (it.id == challengeId) it.copy(isClaimed = true) else it
        }
        return base.copy(challenges = updated) to xp
    }

    fun claimAllClearBonus(
        state: DailyBountiesState,
        streakDays: Int,
        dayKey: String
    ): Pair<DailyBountiesState, Long> {
        val base = ensureCurrentDay(state, dayKey)
        if (!base.canClaimAllClearBonus) return base to 0L
        val xp = effectiveXpReward(ALL_CLEAR_BASE_XP, streakDays)
        return base.copy(allClearBonusClaimed = true) to xp
    }
}

object DailyBountiesCodec {
    private const val TOP_SEP = "|"
    private const val LIST_SEP = ";"
    private const val FIELD_SEP = "~"

    fun encode(state: DailyBountiesState): String {
        val encodedChallenges = state.challenges.joinToString(LIST_SEP) { ch ->
            listOf(
                ch.id.replace(FIELD_SEP, "_").replace(LIST_SEP, "_").replace(TOP_SEP, "_"),
                ch.kind.id,
                ch.targetValue.toString(),
                ch.progress.toString(),
                ch.baseRewardXp.toString(),
                ch.targetCategory?.id.orEmpty(),
                if (ch.isClaimed) "1" else "0"
            ).joinToString(FIELD_SEP)
        }
        return listOf(
            state.dayKey,
            if (state.allClearBonusClaimed) "1" else "0",
            encodedChallenges
        ).joinToString(TOP_SEP)
    }

    fun decode(raw: String?): DailyBountiesState {
        if (raw.isNullOrBlank()) return DailyBountiesState()
        val parts = raw.split(TOP_SEP)
        if (parts.size < 3) return DailyBountiesState()
        val dayKey = parts[0]
        val allClearClaimed = parts[1] == "1"
        val challenges = parts[2]
            .split(LIST_SEP)
            .filter { it.isNotBlank() }
            .mapNotNull { entry ->
                val fields = entry.split(FIELD_SEP)
                if (fields.size < 7) return@mapNotNull null
                val target = fields[2].toIntOrNull()?.coerceAtLeast(1) ?: return@mapNotNull null
                val progress = fields[3].toIntOrNull()?.coerceAtLeast(0) ?: 0
                val xp = fields[4].toLongOrNull()?.coerceAtLeast(1L) ?: 50L
                val catId = fields[5].takeIf { it.isNotBlank() }
                val cat = catId?.let { id ->
                    LandmarkCategory.entries.firstOrNull { it.id.equals(id, ignoreCase = true) }
                }
                DailyBountyChallenge(
                    id = fields[0],
                    kind = DailyBountyKind.fromId(fields[1]),
                    targetValue = target,
                    progress = progress.coerceAtMost(target),
                    baseRewardXp = xp,
                    targetCategory = cat,
                    isClaimed = fields[6] == "1"
                )
            }
        return DailyBountiesState(
            dayKey = dayKey,
            challenges = challenges,
            allClearBonusClaimed = allClearClaimed
        )
    }
}

class DailyBountiesStore(context: Context?) {
    private val prefs: SharedPreferences? =
        context?.applicationContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): DailyBountiesState {
        val today = DailyBountiesEngine.currentDayKey()
        val decoded = DailyBountiesCodec.decode(prefs?.getString(KEY_STATE, null))
        return DailyBountiesEngine.ensureCurrentDay(decoded, today)
    }

    fun save(state: DailyBountiesState) {
        prefs?.edit()
            ?.putString(KEY_STATE, DailyBountiesCodec.encode(state))
            ?.apply()
    }

    companion object {
        private const val PREFS_NAME = "sidequest_daily_bounties"
        private const val KEY_STATE = "daily_bounties_v1"
    }
}
