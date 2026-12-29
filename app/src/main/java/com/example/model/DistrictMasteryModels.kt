package com.example.model

import java.util.Locale

enum class DistrictRank(
    val id: String,
    val minPercent: Int,
    val xpBonusPercent: Int
) {
    OUTSIDER("OUTSIDER", 0, 0),
    VISITOR("VISITOR", 15, 5),
    SCOUT("SCOUT", 40, 10),
    WARDEN("WARDEN", 70, 15),
    CHAMPION("CHAMPION", 95, 25)
}

data class DistrictMasteryRecord(
    val districtKey: String,
    val displayName: String,
    val exploredPercent: Int,
    val rank: DistrictRank,
    val nextRank: DistrictRank?,
    val percentToNextRank: Int,
    val milestoneProgressFraction: Float,
    val stopsCleared: Int,
    val artifactsFound: Int,
    val distanceMeters: Long,
    val questsCompleted: Int,
    val isActiveDistrict: Boolean
)

data class DistrictMasterySnapshot(
    val activeDistrict: DistrictMasteryRecord = DistrictMasteryRecord(
        districtKey = "local_sector",
        displayName = "Local Sector",
        exploredPercent = 0,
        rank = DistrictRank.OUTSIDER,
        nextRank = DistrictRank.VISITOR,
        percentToNextRank = 15,
        milestoneProgressFraction = 0f,
        stopsCleared = 0,
        artifactsFound = 0,
        distanceMeters = 0L,
        questsCompleted = 0,
        isActiveDistrict = true
    ),
    val allDistricts: List<DistrictMasteryRecord> = emptyList(),
    val totalDistrictsDiscovered: Int = 0,
    val championDistrictsCount: Int = 0,
    val totalStopsClearedAcrossAll: Int = 0
)

object DistrictMasteryEngine {

    fun normalizeDistrictName(rawRegion: String, fallback: String = "Local Sector"): String {
        val cleaned = rawRegion
            .substringBefore(" —")
            .substringBefore(" - ")
            .substringBefore(",")
            .trim()
        return cleaned.ifBlank { fallback }
    }

    fun rankForPercent(percent: Int): DistrictRank {
        val safe = percent.coerceIn(0, 100)
        return when {
            safe >= DistrictRank.CHAMPION.minPercent -> DistrictRank.CHAMPION
            safe >= DistrictRank.WARDEN.minPercent -> DistrictRank.WARDEN
            safe >= DistrictRank.SCOUT.minPercent -> DistrictRank.SCOUT
            safe >= DistrictRank.VISITOR.minPercent -> DistrictRank.VISITOR
            else -> DistrictRank.OUTSIDER
        }
    }

    fun nextRankAfter(rank: DistrictRank): DistrictRank? = when (rank) {
        DistrictRank.OUTSIDER -> DistrictRank.VISITOR
        DistrictRank.VISITOR -> DistrictRank.SCOUT
        DistrictRank.SCOUT -> DistrictRank.WARDEN
        DistrictRank.WARDEN -> DistrictRank.CHAMPION
        DistrictRank.CHAMPION -> null
    }

    fun computeExplorationPercent(
        stopsCleared: Int,
        artifactsFound: Int,
        questsCompleted: Int
    ): Int {
        val points = (stopsCleared.coerceAtLeast(0) * 8) +
            (artifactsFound.coerceAtLeast(0) * 6) +
            (questsCompleted.coerceAtLeast(0) * 10)
        return points.coerceIn(0, 100)
    }

    fun computeMilestoneProgress(
        exploredPercent: Int,
        rank: DistrictRank,
        nextRank: DistrictRank?
    ): Float {
        if (nextRank == null) return 1f
        val span = (nextRank.minPercent - rank.minPercent).coerceAtLeast(1)
        val delta = (exploredPercent - rank.minPercent).coerceAtLeast(0)
        return (delta.toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }

    private data class MutableDistrictAccumulator(
        val displayName: String,
        var stopsCleared: Int = 0,
        var artifactsFound: Int = 0,
        var distanceMeters: Long = 0L,
        var questsCompleted: Int = 0
    )

    fun computeSnapshot(
        activeRegionName: String,
        activeLandmarks: List<RealLandmark>,
        completedQuests: List<CompletedQuest>,
        artifacts: List<FoundArtifact>,
        defaultDistrictLabel: String = "Local Sector"
    ): DistrictMasterySnapshot {
        val accumulators = linkedMapOf<String, MutableDistrictAccumulator>()

        fun bucketFor(rawRegion: String): MutableDistrictAccumulator {
            val label = normalizeDistrictName(rawRegion, defaultDistrictLabel)
            val key = label.lowercase(Locale.US)
            return accumulators.getOrPut(key) { MutableDistrictAccumulator(displayName = label) }
        }

        val activeLabel = normalizeDistrictName(activeRegionName, defaultDistrictLabel)
        val activeKey = activeLabel.lowercase(Locale.US)
        val activeBucket = bucketFor(activeRegionName)

        // Include cleared stops from the live active walk
        val activeCleared = activeLandmarks.filter { it.isCleared }
        activeBucket.stopsCleared += activeCleared.size
        activeBucket.distanceMeters += activeCleared.sumOf { it.distanceMeters.toLong().coerceAtLeast(0L) }

        // Aggregate completed quests across all districts
        completedQuests
            .filter { it.status == "COMPLETED" || it.completedStops > 0L }
            .forEach { quest ->
                val bucket = bucketFor(quest.regionName)
                bucket.stopsCleared += quest.completedStops.toInt().coerceAtLeast(0)
                bucket.distanceMeters += quest.distanceMeters.coerceAtLeast(0L)
                if (quest.status == "COMPLETED") {
                    bucket.questsCompleted += 1
                }
            }

        // Aggregate discovered artifacts across districts
        artifacts.forEach { artifact ->
            val region = artifact.regionName.ifBlank { activeRegionName }
            bucketFor(region).artifactsFound += 1
        }

        val records = accumulators.entries.map { (key, acc) ->
            val percent = computeExplorationPercent(
                stopsCleared = acc.stopsCleared,
                artifactsFound = acc.artifactsFound,
                questsCompleted = acc.questsCompleted
            )
            val rank = rankForPercent(percent)
            val next = nextRankAfter(rank)
            val toNext = next?.let { (it.minPercent - percent).coerceAtLeast(0) } ?: 0
            DistrictMasteryRecord(
                districtKey = key,
                displayName = acc.displayName,
                exploredPercent = percent,
                rank = rank,
                nextRank = next,
                percentToNextRank = toNext,
                milestoneProgressFraction = computeMilestoneProgress(percent, rank, next),
                stopsCleared = acc.stopsCleared,
                artifactsFound = acc.artifactsFound,
                distanceMeters = acc.distanceMeters,
                questsCompleted = acc.questsCompleted,
                isActiveDistrict = key == activeKey
            )
        }.sortedWith(
            compareByDescending<DistrictMasteryRecord> { it.isActiveDistrict }
                .thenByDescending { it.exploredPercent }
                .thenBy { it.displayName }
        )

        val activeRecord = records.firstOrNull { it.isActiveDistrict } ?: records.first()

        return DistrictMasterySnapshot(
            activeDistrict = activeRecord,
            allDistricts = records,
            totalDistrictsDiscovered = records.size,
            championDistrictsCount = records.count { it.rank == DistrictRank.CHAMPION },
            totalStopsClearedAcrossAll = records.sumOf { it.stopsCleared }
        )
    }
}
