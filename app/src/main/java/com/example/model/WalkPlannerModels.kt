package com.example.model

import android.content.Context
import android.content.SharedPreferences
import java.util.Locale
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class WalkDurationPreset(
    val minutes: Int,
    val targetStopCount: Int,
    val baseDistanceMeters: Int,
    val xpBonusPercent: Int
) {
    QUICK_15(minutes = 15, targetStopCount = 3, baseDistanceMeters = 900, xpBonusPercent = 0),
    EXPLORER_30(minutes = 30, targetStopCount = 4, baseDistanceMeters = 1900, xpBonusPercent = 15),
    GRAND_60(minutes = 60, targetStopCount = 6, baseDistanceMeters = 3800, xpBonusPercent = 30)
}

enum class WalkThemePreset(
    val id: String,
    val preferredCategories: List<LandmarkCategory>,
    val defaultQuestPrefix: String,
    val fallbackNodeSuffix: String,
    val xpBonusPercent: Int
) {
    HERITAGE(
        id = "heritage",
        preferredCategories = listOf(LandmarkCategory.MONUMENT, LandmarkCategory.PLAQUE, LandmarkCategory.MUSEUM),
        defaultQuestPrefix = "Heritage Circuit",
        fallbackNodeSuffix = "Historic Waystone",
        xpBonusPercent = 10
    ),
    CAFE_CRAWL(
        id = "cafe_crawl",
        preferredCategories = listOf(LandmarkCategory.COFFEE_SHOP, LandmarkCategory.PLAQUE, LandmarkCategory.PARK),
        defaultQuestPrefix = "Elixir Roaster Crawl",
        fallbackNodeSuffix = "Artisanal Brew Post",
        xpBonusPercent = 5
    ),
    NATURE_ESCAPE(
        id = "nature_escape",
        preferredCategories = listOf(LandmarkCategory.PARK, LandmarkCategory.MONUMENT, LandmarkCategory.PLAQUE),
        defaultQuestPrefix = "Canopy Sanctuary Walk",
        fallbackNodeSuffix = "Botanical Lookout",
        xpBonusPercent = 10
    ),
    MYSTERY_TRAIL(
        id = "mystery_trail",
        preferredCategories = listOf(LandmarkCategory.MUSEUM, LandmarkCategory.PLAQUE, LandmarkCategory.MONUMENT),
        defaultQuestPrefix = "Cipher Mystery Trail",
        fallbackNodeSuffix = "Clue Drop Node",
        xpBonusPercent = 20
    )
}

enum class WalkPace(
    val id: String,
    val distanceMultiplier: Double,
    val metersPerMinute: Int
) {
    LEISURELY(id = "leisurely", distanceMultiplier = 0.85, metersPerMinute = 55),
    STEADY(id = "steady", distanceMultiplier = 1.0, metersPerMinute = 70),
    BRISK(id = "brisk", distanceMultiplier = 1.25, metersPerMinute = 88)
}

enum class DistanceUnit(val id: String) {
    METRIC("metric"),
    IMPERIAL("imperial");

    fun formatShort(meters: Number): String {
        val m = meters.toDouble().coerceAtLeast(0.0)
        return when (this) {
            METRIC -> {
                if (m < 1000.0) {
                    "${m.roundToInt()} m"
                } else {
                    String.format(Locale.US, "%.1f km", m / 1000.0)
                }
            }
            IMPERIAL -> {
                val feet = m * 3.28084
                if (feet < 1000.0) {
                    "${feet.roundToInt()} ft"
                } else {
                    String.format(Locale.US, "%.2f mi", m / 1609.344)
                }
            }
        }
    }

    fun formatCompact(meters: Number): String {
        val m = meters.toDouble().coerceAtLeast(0.0)
        return when (this) {
            METRIC -> {
                if (m < 1000.0) "${m.roundToInt()}m" else String.format(Locale.US, "%.1fkm", m / 1000.0)
            }
            IMPERIAL -> {
                val feet = m * 3.28084
                if (feet < 1000.0) "${feet.roundToInt()}ft" else String.format(Locale.US, "%.1fmi", m / 1609.344)
            }
        }
    }

    companion object {
        fun fromId(id: String?): DistanceUnit =
            entries.firstOrNull { it.id == id } ?: METRIC
    }
}

enum class DmStoryTone(
    val id: String,
    val pitchOffset: Float,
    val rateMultiplier: Float,
    val promptInstruction: String
) {
    COZY(
        id = "cozy",
        pitchOffset = 0.04f,
        rateMultiplier = 0.96f,
        promptInstruction = "Warm, welcoming, neighborhood-friendly, gentle everyday wonder"
    ),
    MYSTERIOUS(
        id = "mysterious",
        pitchOffset = -0.05f,
        rateMultiplier = 0.94f,
        promptInstruction = "Cryptic, hushed, atmospheric, drawn to hidden clues and shadows"
    ),
    EPIC(
        id = "epic",
        pitchOffset = 0.0f,
        rateMultiplier = 1.0f,
        promptInstruction = "Heroic, sweeping, grand adventure chronicle"
    ),
    WITTY(
        id = "witty",
        pitchOffset = 0.05f,
        rateMultiplier = 1.05f,
        promptInstruction = "Playful, sharp-eyed banter, dry humor, clever asides"
    );

    companion object {
        fun fromId(id: String?): DmStoryTone =
            entries.firstOrNull { it.id == id } ?: EPIC
    }
}

enum class DmNarrationLength(
    val id: String,
    val promptInstruction: String
) {
    CONCISE(
        id = "concise",
        promptInstruction = "Keep replies crisp: 1 to 2 punchy sentences (25-45 words max) for quick walking checks."
    ),
    STANDARD(
        id = "standard",
        promptInstruction = "Balanced storytelling: 2 to 4 vivid, spoken-friendly sentences (50-90 words)."
    ),
    RICH(
        id = "rich",
        promptInstruction = "Immersive deep lore: 4 to 6 sensory-rich sentences (95-140 words) with historical texture."
    );

    fun next(): DmNarrationLength {
        val list = entries
        return list[(ordinal + 1) % list.size]
    }

    companion object {
        fun fromId(id: String?): DmNarrationLength =
            entries.firstOrNull { it.id == id } ?: STANDARD
    }
}

data class WalkerPreferences(
    val distanceUnit: DistanceUnit = DistanceUnit.METRIC,
    val voiceSpeed: Float = 1.0f,
    val hapticsEnabled: Boolean = true,
    val storyTone: DmStoryTone = DmStoryTone.EPIC,
    val narrationLength: DmNarrationLength = DmNarrationLength.STANDARD
) {
    companion object {
        val VOICE_SPEED_PRESETS = listOf(0.8f, 1.0f, 1.25f, 1.5f)
        const val MIN_VOICE_SPEED = 0.7f
        const val MAX_VOICE_SPEED = 1.6f
    }
}

class WalkerPreferencesStore(context: Context?) {
    private val prefs: SharedPreferences? =
        context?.applicationContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): WalkerPreferences {
        val p = prefs ?: return WalkerPreferences()
        return WalkerPreferences(
            distanceUnit = DistanceUnit.fromId(p.getString(KEY_DISTANCE_UNIT, DistanceUnit.METRIC.id)),
            voiceSpeed = p.getFloat(KEY_VOICE_SPEED, 1.0f)
                .coerceIn(WalkerPreferences.MIN_VOICE_SPEED, WalkerPreferences.MAX_VOICE_SPEED),
            hapticsEnabled = p.getBoolean(KEY_HAPTICS_ENABLED, true),
            storyTone = DmStoryTone.fromId(p.getString(KEY_STORY_TONE, DmStoryTone.EPIC.id)),
            narrationLength = DmNarrationLength.fromId(
                p.getString(KEY_NARRATION_LENGTH, DmNarrationLength.STANDARD.id)
            )
        )
    }

    fun save(preferences: WalkerPreferences) {
        prefs?.edit()
            ?.putString(KEY_DISTANCE_UNIT, preferences.distanceUnit.id)
            ?.putFloat(
                KEY_VOICE_SPEED,
                preferences.voiceSpeed.coerceIn(
                    WalkerPreferences.MIN_VOICE_SPEED,
                    WalkerPreferences.MAX_VOICE_SPEED
                )
            )
            ?.putBoolean(KEY_HAPTICS_ENABLED, preferences.hapticsEnabled)
            ?.putString(KEY_STORY_TONE, preferences.storyTone.id)
            ?.putString(KEY_NARRATION_LENGTH, preferences.narrationLength.id)
            ?.apply()
    }

    companion object {
        private const val PREFS_NAME = "sidequest_walker_preferences"
        private const val KEY_DISTANCE_UNIT = "distance_unit"
        private const val KEY_VOICE_SPEED = "voice_speed"
        private const val KEY_HAPTICS_ENABLED = "haptics_enabled"
        private const val KEY_STORY_TONE = "story_tone"
        private const val KEY_NARRATION_LENGTH = "narration_length"
    }
}

data class CustomWalkPlan(
    val title: String,
    val duration: WalkDurationPreset,
    val theme: WalkThemePreset,
    val pace: WalkPace,
    val regionName: String,
    val totalDistanceMeters: Int,
    val estimatedMinutes: Int,
    val totalEstimatedXp: Int,
    val stops: List<RealLandmark>
)

object WalkPlannerEngine {

    private data class FallbackStopTemplate(
        val name: String,
        val category: LandmarkCategory,
        val fact: String,
        val relic: String
    )

    private val themeFallbackPool: Map<WalkThemePreset, List<FallbackStopTemplate>> = mapOf(
        WalkThemePreset.HERITAGE to listOf(
            FallbackStopTemplate(
                name = "Founders Corner Plaque",
                category = LandmarkCategory.PLAQUE,
                fact = "Commemorates the original civic survey line laid out along the waterfront.",
                relic = "Surveyor's Brass Seal"
            ),
            FallbackStopTemplate(
                name = "Old Arcade Archway",
                category = LandmarkCategory.MONUMENT,
                fact = "Masonry arch preserving early neighborhood guild stonework.",
                relic = "Keystone Rubbing"
            ),
            FallbackStopTemplate(
                name = "Civic Chronicle Hall",
                category = LandmarkCategory.MUSEUM,
                fact = "Displays rotating maps and streetcar photographs from the district.",
                relic = "Archivist's Stamp"
            ),
            FallbackStopTemplate(
                name = "Harbor Bell Overlook",
                category = LandmarkCategory.MONUMENT,
                fact = "Marks the historic meridian point used by local couriers.",
                relic = "Bell Tower Token"
            )
        ),
        WalkThemePreset.CAFE_CRAWL to listOf(
            FallbackStopTemplate(
                name = "Cornerstone Roastery",
                category = LandmarkCategory.COFFEE_SHOP,
                fact = "Small-batch neighborhood coffee counter known for morning pour-overs.",
                relic = "Roasted Bean Crest"
            ),
            FallbackStopTemplate(
                name = "Sunlit Espresso Courtyard",
                category = LandmarkCategory.COFFEE_SHOP,
                fact = "Quiet patio stop ideal for resting halfway through a walking circuit.",
                relic = "Copper Filter Charm"
            ),
            FallbackStopTemplate(
                name = "Guild Bakery & Tea Bar",
                category = LandmarkCategory.COFFEE_SHOP,
                fact = "Local bakehouse serving cardamom pastries and chilled herbal teas.",
                relic = "Alchemist's Mug Pin"
            ),
            FallbackStopTemplate(
                name = "Lantern Walk Pocket Park",
                category = LandmarkCategory.PARK,
                fact = "Shaded bench plaza beside the historic merchant lane.",
                relic = "Saffron Leaf Voucher"
            )
        ),
        WalkThemePreset.NATURE_ESCAPE to listOf(
            FallbackStopTemplate(
                name = "Whispering Elm Grove",
                category = LandmarkCategory.PARK,
                fact = "Mature canopy trees framing a calm pedestrian promenade.",
                relic = "Emerald Leaf Brooch"
            ),
            FallbackStopTemplate(
                name = "Meadow Fountain Terrace",
                category = LandmarkCategory.PARK,
                fact = "Stone basin terrace that draws songbirds at dawn and dusk.",
                relic = "Moss-Inlaid Pebble"
            ),
            FallbackStopTemplate(
                name = "Botanical Trail Marker",
                category = LandmarkCategory.PLAQUE,
                fact = "Catalogs native coastal evergreens and seasonal pollinator beds.",
                relic = "Herbarium Field Card"
            ),
            FallbackStopTemplate(
                name = "Skyline Ridge Bench",
                category = LandmarkCategory.MONUMENT,
                fact = "Elevated viewpoint overlooking rooftops and distant hills.",
                relic = "Windward Feather Pin"
            )
        ),
        WalkThemePreset.MYSTERY_TRAIL to listOf(
            FallbackStopTemplate(
                name = "Clockwork Alley Marker",
                category = LandmarkCategory.PLAQUE,
                fact = "Engraved numeric plate aligned with the old telegraph conduit.",
                relic = "Cipher Brass Disc"
            ),
            FallbackStopTemplate(
                name = "Vaulted Gallery Annex",
                category = LandmarkCategory.MUSEUM,
                fact = "Houses enigmatic architectural sketches and forgotten street names.",
                relic = "Coded Folio Page"
            ),
            FallbackStopTemplate(
                name = "Obelisk of Echoes",
                category = LandmarkCategory.MONUMENT,
                fact = "Acoustic stone plaza where whispers travel across opposite corners.",
                relic = "Obsidian Tuning Fork"
            ),
            FallbackStopTemplate(
                name = "Midnight Ledger Plaque",
                category = LandmarkCategory.PLAQUE,
                fact = "Notes the vanished ferry pier that once anchored this block.",
                relic = "Smuggler's Wax Seal"
            )
        )
    )

    fun buildCustomPlan(
        duration: WalkDurationPreset,
        theme: WalkThemePreset,
        pace: WalkPace,
        style: CharacterStyle,
        regionName: String,
        baseLatitude: Double,
        baseLongitude: Double,
        availableLandmarks: List<RealLandmark>,
        customTitle: String = ""
    ): CustomWalkPlan {
        val targetCount = duration.targetStopCount
        val totalDistance = (duration.baseDistanceMeters * pace.distanceMultiplier).roundToInt()
            .coerceAtLeast(450)
        val segmentBase = (totalDistance.toDouble() / targetCount.toDouble()).roundToInt()
            .coerceAtLeast(120)

        // Prioritize landmarks matching the chosen theme categories
        val prioritized = availableLandmarks.sortedBy { lm ->
            val rank = theme.preferredCategories.indexOf(lm.category)
            if (rank == -1) theme.preferredCategories.size + 1 else rank
        }

        val chosen = mutableListOf<RealLandmark>()
        val usedNames = mutableSetOf<String>()
        for (lm in prioritized) {
            if (chosen.size >= targetCount) break
            if (usedNames.add(lm.name)) {
                chosen.add(lm)
            }
        }

        // Pad with deterministic themed stops around base coordinates when fewer landmarks exist
        val fallbackTemplates = themeFallbackPool[theme].orEmpty()
        var templateIdx = 0
        while (chosen.size < targetCount) {
            val stopNum = chosen.size + 1
            val tpl = fallbackTemplates[templateIdx % fallbackTemplates.size]
            templateIdx++
            val uniqueName = if (usedNames.add(tpl.name)) tpl.name else "${tpl.name} #$stopNum"
            usedNames.add(uniqueName)
            val angleRad = Math.toRadians((stopNum * 65.0) % 360.0)
            val radiusDeg = 0.0022 * (1.0 + (stopNum - 1) * 0.35) * pace.distanceMultiplier
            val lat = baseLatitude + sin(angleRad) * radiusDeg
            val lon = baseLongitude + cos(angleRad) * radiusDeg
            chosen.add(
                RealLandmark(
                    id = "planned_${theme.id}_${duration.minutes}_$stopNum",
                    name = uniqueName,
                    category = tpl.category,
                    latitude = lat,
                    longitude = lon,
                    realFactOrAddress = "$regionName • ${tpl.fact}",
                    distanceMeters = segmentBase,
                    rpgNodeTitle = "$uniqueName • ${theme.fallbackNodeSuffix}",
                    loreSnippet = tpl.fact,
                    questChallenge = "Follow your compass to $uniqueName and record your field observation.",
                    actionChoices = listOf(
                        "Inspect closely for hidden lore",
                        "Push ahead along the brisk route",
                        "Rest and sketch the landmark"
                    ),
                    rewardItemName = tpl.relic,
                    rewardItemType = if (tpl.category == LandmarkCategory.MUSEUM) "LORE_TOME" else "RELIC",
                    rewardRarity = when (duration) {
                        WalkDurationPreset.QUICK_15 -> "COMMON"
                        WalkDurationPreset.EXPLORER_30 -> "RARE"
                        WalkDurationPreset.GRAND_60 -> "EPIC"
                    },
                    xpReward = 110,
                    isCleared = false
                )
            )
        }

        val xpScale = 1.0 + ((duration.xpBonusPercent + theme.xpBonusPercent) / 100.0)
        val normalizedStops = chosen.take(targetCount).mapIndexed { idx, lm ->
            val segmentDistance = (segmentBase + if (idx % 2 == 1) 40 else -20).coerceAtLeast(100)
            val scaledXp = (lm.xpReward.coerceAtLeast(100) * xpScale).roundToInt()
            lm.copy(
                id = "walk_${theme.id}_${duration.minutes}_$idx",
                distanceMeters = segmentDistance,
                rpgNodeTitle = if (lm.rpgNodeTitle.isNotBlank()) lm.rpgNodeTitle else "${lm.name} • ${lm.category.rpgLabelFor(style)}",
                xpReward = scaledXp,
                isCleared = false
            )
        }

        val computedTotalDistance = normalizedStops.sumOf { it.distanceMeters }
        val estimatedMinutes = (computedTotalDistance.toDouble() / pace.metersPerMinute.toDouble())
            .roundToInt()
            .coerceAtLeast(duration.minutes - 3)
        val totalXp = normalizedStops.sumOf { it.xpReward }

        val shortRegion = regionName.substringBefore(" —").trim().ifBlank { regionName }
        val finalTitle = customTitle.trim().ifBlank {
            "${theme.defaultQuestPrefix}: $shortRegion (${duration.minutes}m)"
        }

        return CustomWalkPlan(
            title = finalTitle,
            duration = duration,
            theme = theme,
            pace = pace,
            regionName = regionName,
            totalDistanceMeters = computedTotalDistance,
            estimatedMinutes = estimatedMinutes,
            totalEstimatedXp = totalXp,
            stops = normalizedStops
        )
    }
}

data class SavedWalkPlan(
    val id: String,
    val title: String,
    val duration: WalkDurationPreset,
    val theme: WalkThemePreset,
    val pace: WalkPace,
    val regionName: String,
    val totalDistanceMeters: Int,
    val stopsCount: Int,
    val estimatedMinutes: Int,
    val totalEstimatedXp: Int,
    val savedAtEpochMs: Long = System.currentTimeMillis()
) {
    fun toCustomPlan(
        style: CharacterStyle,
        baseLatitude: Double,
        baseLongitude: Double,
        availableLandmarks: List<RealLandmark>
    ): CustomWalkPlan = WalkPlannerEngine.buildCustomPlan(
        duration = duration,
        theme = theme,
        pace = pace,
        style = style,
        regionName = regionName,
        baseLatitude = baseLatitude,
        baseLongitude = baseLongitude,
        availableLandmarks = availableLandmarks,
        customTitle = title
    )

    companion object {
        fun fromCustomPlan(plan: CustomWalkPlan, savedAtEpochMs: Long = System.currentTimeMillis()): SavedWalkPlan {
            val safeId = "${plan.theme.id}_${plan.duration.minutes}_${plan.pace.id}_${plan.title.hashCode().toUInt()}"
            return SavedWalkPlan(
                id = safeId,
                title = plan.title,
                duration = plan.duration,
                theme = plan.theme,
                pace = plan.pace,
                regionName = plan.regionName,
                totalDistanceMeters = plan.totalDistanceMeters,
                stopsCount = plan.stops.size,
                estimatedMinutes = plan.estimatedMinutes,
                totalEstimatedXp = plan.totalEstimatedXp,
                savedAtEpochMs = savedAtEpochMs
            )
        }
    }
}

object SavedWalkPlanCodec {
    private const val FIELD_SEP = "\u001F"
    private const val RECORD_SEP = "\u001E"

    private fun sanitize(value: String): String =
        value.replace(FIELD_SEP, " ").replace(RECORD_SEP, " ").trim()

    fun encodeList(plans: List<SavedWalkPlan>): String =
        plans.joinToString(RECORD_SEP) { plan ->
            listOf(
                sanitize(plan.id),
                sanitize(plan.title),
                plan.duration.name,
                plan.theme.name,
                plan.pace.name,
                sanitize(plan.regionName),
                plan.totalDistanceMeters.toString(),
                plan.stopsCount.toString(),
                plan.estimatedMinutes.toString(),
                plan.totalEstimatedXp.toString(),
                plan.savedAtEpochMs.toString()
            ).joinToString(FIELD_SEP)
        }

    fun decodeList(raw: String?): List<SavedWalkPlan> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(RECORD_SEP).mapNotNull { record ->
            val parts = record.split(FIELD_SEP)
            if (parts.size < 11) return@mapNotNull null
            val duration = WalkDurationPreset.entries.firstOrNull { it.name == parts[2] } ?: return@mapNotNull null
            val theme = WalkThemePreset.entries.firstOrNull { it.name == parts[3] } ?: return@mapNotNull null
            val pace = WalkPace.entries.firstOrNull { it.name == parts[4] } ?: return@mapNotNull null
            SavedWalkPlan(
                id = parts[0],
                title = parts[1],
                duration = duration,
                theme = theme,
                pace = pace,
                regionName = parts[5],
                totalDistanceMeters = parts[6].toIntOrNull() ?: duration.baseDistanceMeters,
                stopsCount = parts[7].toIntOrNull() ?: duration.targetStopCount,
                estimatedMinutes = parts[8].toIntOrNull() ?: duration.minutes,
                totalEstimatedXp = parts[9].toIntOrNull() ?: 350,
                savedAtEpochMs = parts[10].toLongOrNull() ?: 0L
            )
        }
    }
}

class SavedWalkPlanStore(context: Context?) {
    private val prefs: SharedPreferences? =
        context?.applicationContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): List<SavedWalkPlan> {
        val raw = prefs?.getString(KEY_SAVED_WALKS, null)
        return SavedWalkPlanCodec.decodeList(raw)
    }

    fun save(plans: List<SavedWalkPlan>) {
        prefs?.edit()
            ?.putString(KEY_SAVED_WALKS, SavedWalkPlanCodec.encodeList(plans.take(MAX_SAVED_WALKS)))
            ?.apply()
    }

    companion object {
        const val MAX_SAVED_WALKS = 12
        private const val PREFS_NAME = "sidequest_saved_walk_plans"
        private const val KEY_SAVED_WALKS = "saved_walks_v1"
    }
}

