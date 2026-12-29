package com.example

import com.example.util.AppEngagementTracker
import com.example.util.AppEventType
import com.example.util.SmartPromptType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun appStartupNeverTriggersAutoPrompt() {
        val tracker = AppEngagementTracker(context = null)
        assertEquals(SmartPromptType.NONE, tracker.state.value.activeAutoPrompt)
        assertEquals(0, tracker.state.value.promptsShownThisSession)
        assertTrue(tracker.state.value.eventHistory.any { it.type == AppEventType.APP_LAUNCH })
    }

    @Test
    fun rateAppTriggersOnlyAfterValueMomentsAndRespectsSessionCap() {
        val tracker = AppEngagementTracker(context = null)
        val baseTime = 1_700_000_000_000L

        // Moment 1: Not enough positive milestones yet (1/3)
        tracker.logEvent(
            type = AppEventType.WAYPOINT_CLEARED,
            detail = "Cleared Ferry Building",
            allowAutoPromptEvaluation = true,
            nowEpochMs = baseTime + 1_000L
        )
        assertEquals(SmartPromptType.NONE, tracker.state.value.activeAutoPrompt)

        // Moment 2: Still building value (2/3)
        tracker.logEvent(
            type = AppEventType.VISION_SCAN_VERIFIED,
            detail = "Scanned plaque",
            allowAutoPromptEvaluation = true,
            nowEpochMs = baseTime + 2_000L
        )
        assertEquals(SmartPromptType.NONE, tracker.state.value.activeAutoPrompt)

        // Moment 3: Reaches 3+ positive moments and satisfactionScore >= 6 -> Triggers RATE_APP
        tracker.logEvent(
            type = AppEventType.QUEST_COMPLETED,
            detail = "Completed Embarcadero Quest",
            allowAutoPromptEvaluation = true,
            nowEpochMs = baseTime + 3_000L
        )
        assertEquals(SmartPromptType.RATE_APP, tracker.state.value.activeAutoPrompt)
        assertEquals(1, tracker.state.value.promptsShownThisSession)

        // Dismissing RATE_APP applies 21-day cooldown and clears active prompt
        tracker.onPromptDismissed(SmartPromptType.RATE_APP)
        assertEquals(SmartPromptType.NONE, tracker.state.value.activeAutoPrompt)

        // Subsequent positive events in the SAME session must NEVER trigger another pop-up (session cap = 1)
        tracker.logEvent(
            type = AppEventType.QUEST_COMPLETED,
            detail = "Completed second quest in same session",
            allowAutoPromptEvaluation = true,
            nowEpochMs = baseTime + 4_000L
        )
        assertEquals(SmartPromptType.NONE, tracker.state.value.activeAutoPrompt)
        assertEquals(1, tracker.state.value.promptsShownThisSession)
    }

    @Test
    fun onboardingCompletionIsLoggedWithoutTriggeringPopups() {
        val tracker = AppEngagementTracker(context = null)
        assertFalse(tracker.state.value.isOnboardingCompleted)

        tracker.markOnboardingCompleted()
        assertTrue(tracker.state.value.isOnboardingCompleted)
        assertEquals(SmartPromptType.NONE, tracker.state.value.activeAutoPrompt)
        assertTrue(tracker.state.value.eventHistory.any { it.type == AppEventType.ONBOARDING_COMPLETED })
    }

    @Test
    fun aiModelConfigResolvesTier1Tier2AndTier3ByQuotaAndEcoMode() {
        val primaryChat = com.example.util.AiModelConfig.resolveModel(
            capability = com.example.util.AiModelConfig.AiCapability.COMPANION_CHAT,
            isEcoLiteMode = false,
            isNearLimit = false,
            isQuotaExhausted = false
        )
        assertEquals(com.example.util.AiModelConfig.PRIMARY_REASONING_MODEL, primaryChat.first)
        assertEquals(com.example.util.AiModelConfig.AiExecutionTier.TIER_1_PRIMARY, primaryChat.second)

        val primaryImage = com.example.util.AiModelConfig.resolveModel(
            capability = com.example.util.AiModelConfig.AiCapability.IMAGE_STUDIO,
            isEcoLiteMode = false,
            isNearLimit = false,
            isQuotaExhausted = false
        )
        assertEquals(com.example.util.AiModelConfig.PRIMARY_IMAGE_MODEL, primaryImage.first)
        assertEquals(com.example.util.AiModelConfig.AiExecutionTier.TIER_1_PRIMARY, primaryImage.second)

        val ecoByToggle = com.example.util.AiModelConfig.resolveModel(
            capability = com.example.util.AiModelConfig.AiCapability.VISION_PROOF,
            isEcoLiteMode = true,
            isNearLimit = false,
            isQuotaExhausted = false
        )
        assertEquals(com.example.util.AiModelConfig.ECONOMY_LITE_MODEL, ecoByToggle.first)
        assertEquals(com.example.util.AiModelConfig.AiExecutionTier.TIER_2_ECONOMY_LITE, ecoByToggle.second)

        val ecoImageByNearLimit = com.example.util.AiModelConfig.resolveModel(
            capability = com.example.util.AiModelConfig.AiCapability.IMAGE_STUDIO,
            isEcoLiteMode = false,
            isNearLimit = true,
            isQuotaExhausted = false
        )
        assertEquals(com.example.util.AiModelConfig.ECONOMY_IMAGE_MODEL, ecoImageByNearLimit.first)
        assertEquals(com.example.util.AiModelConfig.AiExecutionTier.TIER_2_ECONOMY_LITE, ecoImageByNearLimit.second)

        val exhausted = com.example.util.AiModelConfig.resolveModel(
            capability = com.example.util.AiModelConfig.AiCapability.RIDDLE_CIPHER,
            isEcoLiteMode = false,
            isNearLimit = true,
            isQuotaExhausted = true
        )
        assertEquals(com.example.util.AiModelConfig.LOCAL_REFLEX_MODEL, exhausted.first)
        assertEquals(com.example.util.AiModelConfig.AiExecutionTier.TIER_3_LOCAL_FALLBACK, exhausted.second)
    }

    @Test
    fun usageQuotaLedgerThresholdsAndGraceCreditsWorkAccurately() {
        val healthy = com.example.model.UsageQuotaLedger(
            visionUsed = 2L,
            chatUsed = 5L,
            studioUsed = 0L,
            audioUsed = 1L
        )
        assertEquals(8L, healthy.totalUsed)
        assertEquals(25L, healthy.effectiveLimit)
        assertEquals(17L, healthy.remainingCredits)
        assertFalse(healthy.isNearLimit)
        assertFalse(healthy.isExhausted)
        assertTrue(healthy.canClaimGraceCredits())
        assertEquals(2L, healthy.usageFor(com.example.util.AiModelConfig.AiCapability.VISION_PROOF))
        assertEquals(5L, healthy.usageFor(com.example.util.AiModelConfig.AiCapability.FACT_DOSSIER))

        // 20 / 25 = 0.80 -> triggers near limit and soft nudge when ecoLiteMode is off
        val nearLimit = healthy.copy(chatUsed = 17L)
        assertEquals(20L, nearLimit.totalUsed)
        assertTrue(nearLimit.isNearLimit)
        assertTrue(nearLimit.isSoftNudgeThresholdReached())
        assertFalse(nearLimit.copy(ecoLiteMode = true).isSoftNudgeThresholdReached())

        // 25 / 25 -> exhausted until grace credits claimed
        val exhausted = nearLimit.copy(visionUsed = 7L)
        assertEquals(25L, exhausted.totalUsed)
        assertTrue(exhausted.isExhausted)
        assertFalse(exhausted.isNearLimit)

        val withGrace = exhausted.copy(
            bonusGraceCredits = com.example.util.AiModelConfig.GRACE_CREDITS_AMOUNT.toLong(),
            graceClaimed = true
        )
        assertEquals(28L, withGrace.effectiveLimit)
        assertEquals(3L, withGrace.remainingCredits)
        assertFalse(withGrace.isExhausted)
        assertFalse(withGrace.canClaimGraceCredits())
    }

    @Test
    fun liveNavigationMathComputesDistanceBearingAndCompassWrapAccurately() {
        // Same point -> 0 meters
        assertEquals(0, com.example.util.LiveNavigationMath.haversineMeters(37.7955, -122.3937, 37.7955, -122.3937))

        // Roughly 111m per 0.001 degree latitude northward
        val northMeters = com.example.util.LiveNavigationMath.haversineMeters(37.7955, -122.3937, 37.7965, -122.3937)
        assertTrue("Expected ~111m, got $northMeters", northMeters in 105..118)

        // Pure North bearing (~0 deg) & East bearing (~90 deg)
        val northBearing = com.example.util.LiveNavigationMath.computeBearingDegrees(37.7955, -122.3937, 37.8055, -122.3937)
        assertEquals("N", com.example.util.LiveNavigationMath.cardinalDirection(northBearing))

        val eastBearing = com.example.util.LiveNavigationMath.computeBearingDegrees(37.7955, -122.3937, 37.7955, -122.3837)
        assertEquals("E", com.example.util.LiveNavigationMath.cardinalDirection(eastBearing))

        // Shortest relative angle across 350 -> 10 degree wrap should be +20 deg (turn right), not -340
        val wrapRight = com.example.util.LiveNavigationMath.computeRelativeAngle(350f, 10f)
        assertEquals(20f, wrapRight, 0.01f)

        val wrapLeft = com.example.util.LiveNavigationMath.computeRelativeAngle(10f, 350f)
        assertEquals(-20f, wrapLeft, 0.01f)

        // Circular azimuth smoothing moves gently across 355 -> 5 without jumping through 180
        val smoothed = com.example.util.LiveNavigationMath.smoothAzimuth(355f, 5f, alpha = 0.5f)
        assertTrue("Expected near 0/360, got $smoothed", smoothed <= 2f || smoothed >= 358f)
    }

    @Test
    fun branchingStoryEngineAccumulatesLastingBonusesAndSynergyAcrossStops() {
        val landmark1 = com.example.model.RealLandmark(
            id = "lm_1",
            name = "Ferry Building",
            category = com.example.model.LandmarkCategory.MONUMENT,
            latitude = 37.7955,
            longitude = -122.3937,
            distanceMeters = 120,
            rpgNodeTitle = "Clocktower Relay",
            loreSnippet = "Historic waterfront clocktower.",
            realFactOrAddress = "Embarcadero, San Francisco",
            questChallenge = "Decode the chime signal.",
            actionChoices = listOf("Intercept signal", "Charge the archway", "Catalog brass plaques"),
            rewardItemName = "Brass Chronometer",
            rewardItemType = "RELIC",
            rewardRarity = "RARE",
            xpReward = 150
        )
        val landmark2 = landmark1.copy(id = "lm_2", name = "Rincon Park", category = com.example.model.LandmarkCategory.PARK)

        val initial = com.example.model.ExpeditionStoryState()
        val stop1Options = com.example.model.BranchingStoryEngine.buildOptionsForLandmark(
            landmark = landmark1,
            style = com.example.model.CharacterStyle.CYBERPUNK_SCOUT,
            storyState = initial
        )
        assertEquals(3, stop1Options.size)
        val firstChoice = stop1Options[0]
        assertFalse(firstChoice.isSynergyMatch)

        val outcome1 = com.example.model.BranchingStoryEngine.applyDecision(
            currentState = initial,
            stopIndex = 0,
            landmark = landmark1,
            option = firstChoice,
            isFinalStop = false
        )
        assertEquals(1, outcome1.updatedState.decisionCount)
        assertEquals(firstChoice.trait, outcome1.updatedState.dominantTrait)
        assertTrue(outcome1.appliedXpMultiplier > 1.0)
        assertTrue(outcome1.updatedState.cumulativeBonusXpPercent >= firstChoice.xpBonusPercent)

        // Second stop should highlight synergy on matching trait and stack bonuses further
        val stop2Options = com.example.model.BranchingStoryEngine.buildOptionsForLandmark(
            landmark = landmark2,
            style = com.example.model.CharacterStyle.CYBERPUNK_SCOUT,
            storyState = outcome1.updatedState
        )
        val synergyChoice = stop2Options.first { it.trait == firstChoice.trait }
        assertTrue(synergyChoice.isSynergyMatch)

        val outcome2 = com.example.model.BranchingStoryEngine.applyDecision(
            currentState = outcome1.updatedState,
            stopIndex = 1,
            landmark = landmark2,
            option = synergyChoice,
            isFinalStop = true
        )
        assertEquals(2, outcome2.updatedState.decisionCount)
        assertTrue(outcome2.appliedXpMultiplier > outcome1.appliedXpMultiplier)
        assertEquals(firstChoice.trait, outcome2.expeditionEndingTrait)
    }

    @Test
    fun gearLoadoutEngineComputesSlotsPerksAndFullSetSynergyAccurately() {
        val relicWeak = com.example.model.InventoryItem(
            id = "r1",
            name = "Bronze Compass Charm",
            itemType = "RELIC",
            rarity = "COMMON",
            powerBonus = 25L,
            equipped = true
        )
        val relicStrong = com.example.model.InventoryItem(
            id = "r2",
            name = "Aether Astrolabe",
            itemType = "RELIC",
            rarity = "LEGENDARY",
            powerBonus = 100L,
            equipped = true
        )
        val tool = com.example.model.InventoryItem(
            id = "t1",
            name = "Cyber Optic Scanner",
            itemType = "CYBER_OPTIC",
            rarity = "EPIC",
            powerBonus = 75L,
            equipped = true
        )
        val chronicle = com.example.model.InventoryItem(
            id = "c1",
            name = "Founders Lore Tome",
            itemType = "LORE_TOME",
            rarity = "RARE",
            powerBonus = 50L,
            equipped = true
        )

        // Slot classification
        assertEquals(com.example.model.LoadoutSlot.RELIC, com.example.model.GearLoadoutEngine.slotForItem(relicStrong))
        assertEquals(com.example.model.LoadoutSlot.TOOL, com.example.model.GearLoadoutEngine.slotForItem(tool))
        assertEquals(com.example.model.LoadoutSlot.CHRONICLE, com.example.model.GearLoadoutEngine.slotForItem(chronicle))

        // Partial loadout (no full-set synergy)
        val partial = com.example.model.GearLoadoutEngine.computeLoadout(listOf(relicWeak, relicStrong, tool))
        assertEquals(2, partial.equippedSlotCount)
        assertEquals("r2", partial.relicItem?.id) // Highest powerBonus wins slot tie
        assertFalse(partial.hasFullSetSynergy)
        assertEquals(0, partial.resonanceBonus)
        assertTrue(partial.xpBonusPercent > 0)
        assertTrue(partial.radarRangeBonusMeters > 0)

        // Full 3-slot loadout grants Full-Set Synergy bonuses on top of individual perks
        val full = com.example.model.GearLoadoutEngine.computeLoadout(listOf(relicStrong, tool, chronicle))
        assertEquals(3, full.equippedSlotCount)
        assertTrue(full.hasFullSetSynergy)
        assertEquals(
            com.example.model.GearLoadoutEngine.itemPrimaryPerkValue(relicStrong, com.example.model.LoadoutSlot.RELIC) +
                com.example.model.GearLoadoutEngine.FULL_SET_XP_SYNERGY_PERCENT,
            full.xpBonusPercent
        )
        assertEquals(
            com.example.model.GearLoadoutEngine.itemPrimaryPerkValue(tool, com.example.model.LoadoutSlot.TOOL) +
                com.example.model.GearLoadoutEngine.FULL_SET_RADAR_SYNERGY_METERS,
            full.radarRangeBonusMeters
        )
        assertEquals(
            com.example.model.GearLoadoutEngine.itemPrimaryPerkValue(chronicle, com.example.model.LoadoutSlot.CHRONICLE) +
                com.example.model.GearLoadoutEngine.FULL_SET_RESONANCE_SYNERGY,
            full.resonanceBonus
        )
        assertEquals(1.0 + (full.xpBonusPercent / 100.0), full.xpMultiplier, 0.0001)
    }

    @Test
    fun journalChronicleAnalyticsExtractsStoryEndingsRegionsAndWalkChart() {
        val q1 = com.example.model.CompletedQuest(
            id = "q1",
            title = "Waterfront Cipher",
            regionName = "San Francisco — Embarcadero",
            summary = "Completed all 3 real-world waypoints in San Francisco on the SCHOLARLY Path, culminating at Ferry Building.",
            xpEarned = 420L,
            distanceMeters = 1250L,
            status = "COMPLETED"
        )
        val q2 = com.example.model.CompletedQuest(
            id = "q2",
            title = "Clocktower Ambush",
            regionName = "London — Westminster",
            summary = "Completed all 3 real-world waypoints in London on the BOLD Path, culminating at Big Ben.",
            xpEarned = 510L,
            distanceMeters = 1800L,
            status = "COMPLETED"
        )
        val q3 = com.example.model.CompletedQuest(
            id = "q3",
            title = "Neon Alley Trail",
            regionName = "San Francisco — Chinatown",
            summary = "Cleared 1 of 3 waypoints (SCHOLARLY Path). Latest discovery: Dragon Gate.",
            xpEarned = 140L,
            distanceMeters = 600L,
            status = "ACTIVE"
        )

        assertEquals(com.example.model.StoryTrait.SCHOLARLY, com.example.model.JournalChronicleAnalytics.extractStoryEndingTrait(q1.summary))
        assertEquals(com.example.model.StoryTrait.BOLD, com.example.model.JournalChronicleAnalytics.extractStoryEndingTrait(q2.summary))
        assertEquals(com.example.model.StoryTrait.SCHOLARLY, com.example.model.JournalChronicleAnalytics.extractStoryEndingTrait(q3.summary))

        val analytics = com.example.model.JournalChronicleAnalytics.computeAnalytics(
            completedQuests = listOf(q1, q2),
            allQuests = listOf(q1, q2, q3)
        )
        assertEquals(2, analytics.uniqueRegionsCount) // San Francisco, London
        assertEquals(3050L, analytics.totalDistanceMeters)
        assertEquals(930L, analytics.totalXpEarned)
        assertEquals(66, analytics.completionRatePercent)
        assertEquals(1, analytics.traitEndingCounts[com.example.model.StoryTrait.SCHOLARLY])
        assertEquals(1, analytics.traitEndingCounts[com.example.model.StoryTrait.BOLD])
        assertEquals(2, analytics.recentWalkBars.size)
        // Reversed chronological order for left-to-right chart plotting
        assertEquals(1800, analytics.recentWalkBars[0].distanceMeters)
        assertEquals(1250, analytics.recentWalkBars[1].distanceMeters)
    }

    @Test
    fun walkingStreakEngineTracksConsecutiveDaysMilestonesAndReset() {
        val recent = listOf("2026-12-22", "2026-12-23", "2026-12-24", "2026-12-25", "2026-12-26", "2026-12-27", "2026-12-28")
        val initial = com.example.model.WalkingStreakState()

        // Day 1
        val day1 = com.example.model.WalkingStreakEngine.recordWalkActivity(
            current = initial,
            todayIso = "2026-12-26",
            yesterdayIso = "2026-12-25",
            recentSevenDatesIso = recent
        )
        assertTrue(day1.incrementedToday)
        assertEquals(1, day1.updatedState.currentStreakDays)
        assertEquals(5, day1.updatedState.activeXpBonusPercent)
        assertEquals(null, day1.newlyUnlockedMilestone)

        // Same day again -> idempotent, does not double-increment
        val day1Repeat = com.example.model.WalkingStreakEngine.recordWalkActivity(
            current = day1.updatedState,
            todayIso = "2026-12-26",
            yesterdayIso = "2026-12-25",
            recentSevenDatesIso = recent
        )
        assertFalse(day1Repeat.incrementedToday)
        assertEquals(1, day1Repeat.updatedState.currentStreakDays)

        // Day 2 -> Day 3 unlocks Bronze Strider milestone relic ("Brass Wayfinder Compass") & +10% XP
        val day2 = com.example.model.WalkingStreakEngine.recordWalkActivity(
            current = day1.updatedState,
            todayIso = "2026-12-27",
            yesterdayIso = "2026-12-26",
            recentSevenDatesIso = recent
        )
        assertEquals(2, day2.updatedState.currentStreakDays)

        val day3 = com.example.model.WalkingStreakEngine.recordWalkActivity(
            current = day2.updatedState,
            todayIso = "2026-12-28",
            yesterdayIso = "2026-12-27",
            recentSevenDatesIso = recent
        )
        assertEquals(3, day3.updatedState.currentStreakDays)
        assertEquals(3, day3.updatedState.longestStreakDays)
        assertEquals(10, day3.updatedState.activeXpBonusPercent)
        assertEquals("Brass Wayfinder Compass", day3.newlyUnlockedMilestone?.rewardRelicName)
        assertTrue(3 in day3.updatedState.claimedMilestoneDays)

        // Missing a day resets current streak to 0 while preserving longestStreakDays
        val afterGap = com.example.model.WalkingStreakEngine.refreshForDate(
            current = day3.updatedState,
            todayIso = "2026-12-30",
            yesterdayIso = "2026-12-29",
            recentSevenDatesIso = recent
        )
        assertEquals(0, afterGap.currentStreakDays)
        assertEquals(3, afterGap.longestStreakDays)
        assertFalse(afterGap.walkedToday)
    }

    @Test
    fun distanceUnitFormatsMetricAndImperialAccurately() {
        assertEquals("450 m", com.example.model.DistanceUnit.METRIC.formatShort(450))
        assertEquals("1.5 km", com.example.model.DistanceUnit.METRIC.formatShort(1500))
        assertEquals("450m", com.example.model.DistanceUnit.METRIC.formatCompact(450))
        assertEquals("2.0km", com.example.model.DistanceUnit.METRIC.formatCompact(2000))

        assertEquals("492 ft", com.example.model.DistanceUnit.IMPERIAL.formatShort(150))
        assertEquals("1.00 mi", com.example.model.DistanceUnit.IMPERIAL.formatShort(1609.344))
        assertEquals("492ft", com.example.model.DistanceUnit.IMPERIAL.formatCompact(150))
        assertEquals("1.0mi", com.example.model.DistanceUnit.IMPERIAL.formatCompact(1609.344))

        assertEquals(com.example.model.DistanceUnit.IMPERIAL, com.example.model.DistanceUnit.fromId("imperial"))
        assertEquals(com.example.model.DistanceUnit.METRIC, com.example.model.DistanceUnit.fromId("unknown"))
    }

    @Test
    fun walkPlannerEngineBuildsThemedDurationPlans() {
        val sampleLandmarks = listOf(
            com.example.model.RealLandmark(
                id = "s1",
                name = "Harbor Roasters",
                category = com.example.model.LandmarkCategory.COFFEE_SHOP,
                latitude = 37.7955,
                longitude = -122.3937,
                realFactOrAddress = "Embarcadero",
                distanceMeters = 200,
                rpgNodeTitle = "Elixir Post",
                loreSnippet = "Local coffee stop.",
                questChallenge = "Order an espresso.",
                actionChoices = listOf("Sip", "Chat", "Sketch"),
                rewardItemName = "Roaster Pin",
                rewardItemType = "RELIC",
                rewardRarity = "COMMON",
                xpReward = 120
            ),
            com.example.model.RealLandmark(
                id = "s2",
                name = "Grand Monument",
                category = com.example.model.LandmarkCategory.MONUMENT,
                latitude = 37.7965,
                longitude = -122.3947,
                realFactOrAddress = "Market St",
                distanceMeters = 300,
                rpgNodeTitle = "Beacon Spire",
                loreSnippet = "Historic monument.",
                questChallenge = "Read inscription.",
                actionChoices = listOf("Study", "Salute", "Record"),
                rewardItemName = "Brass Seal",
                rewardItemType = "RELIC",
                rewardRarity = "RARE",
                xpReward = 140
            )
        )

        val quickCafe = com.example.model.WalkPlannerEngine.buildCustomPlan(
            duration = com.example.model.WalkDurationPreset.QUICK_15,
            theme = com.example.model.WalkThemePreset.CAFE_CRAWL,
            pace = com.example.model.WalkPace.LEISURELY,
            style = com.example.model.CharacterStyle.VICTORIAN_HISTORIAN,
            regionName = "San Francisco — Waterfront",
            baseLatitude = 37.7955,
            baseLongitude = -122.3937,
            availableLandmarks = sampleLandmarks
        )
        assertEquals(3, quickCafe.stops.size)
        assertEquals("Harbor Roasters", quickCafe.stops.first().name)
        assertTrue(quickCafe.totalDistanceMeters > 0)

        val grandHeritage = com.example.model.WalkPlannerEngine.buildCustomPlan(
            duration = com.example.model.WalkDurationPreset.GRAND_60,
            theme = com.example.model.WalkThemePreset.HERITAGE,
            pace = com.example.model.WalkPace.BRISK,
            style = com.example.model.CharacterStyle.ARCANE_CARTOGRAPHER,
            regionName = "London — Westminster",
            baseLatitude = 51.5007,
            baseLongitude = -0.1246,
            availableLandmarks = sampleLandmarks,
            customTitle = "Thames Twilight Loop"
        )
        assertEquals("Thames Twilight Loop", grandHeritage.title)
        assertEquals(6, grandHeritage.stops.size)
        assertEquals("Grand Monument", grandHeritage.stops.first().name)
        assertTrue(grandHeritage.totalDistanceMeters > quickCafe.totalDistanceMeters)
        assertTrue(grandHeritage.totalEstimatedXp > quickCafe.totalEstimatedXp)
    }

    @Test
    fun savedWalkPlanCodecRoundTripsAndReplaysSafely() {
        val originalPlan = com.example.model.WalkPlannerEngine.buildCustomPlan(
            duration = com.example.model.WalkDurationPreset.EXPLORER_30,
            theme = com.example.model.WalkThemePreset.MYSTERY_TRAIL,
            pace = com.example.model.WalkPace.STEADY,
            style = com.example.model.CharacterStyle.NOIR_DETECTIVE,
            regionName = "Tokyo — Shibuya",
            baseLatitude = 35.6595,
            baseLongitude = 139.7004,
            availableLandmarks = emptyList(),
            customTitle = "Midnight Alley Cipher"
        )
        val saved = com.example.model.SavedWalkPlan.fromCustomPlan(originalPlan, savedAtEpochMs = 1_750_000_000_000L)
        val encoded = com.example.model.SavedWalkPlanCodec.encodeList(listOf(saved))
        val decoded = com.example.model.SavedWalkPlanCodec.decodeList(encoded)

        assertEquals(1, decoded.size)
        val restored = decoded.first()
        assertEquals(saved.id, restored.id)
        assertEquals("Midnight Alley Cipher", restored.title)
        assertEquals(com.example.model.WalkDurationPreset.EXPLORER_30, restored.duration)
        assertEquals(com.example.model.WalkThemePreset.MYSTERY_TRAIL, restored.theme)
        assertEquals(com.example.model.WalkPace.STEADY, restored.pace)
        assertEquals("Tokyo — Shibuya", restored.regionName)
        assertEquals(saved.totalDistanceMeters, restored.totalDistanceMeters)
        assertEquals(saved.stopsCount, restored.stopsCount)

        // Verify empty / malformed input degrades cleanly
        assertTrue(com.example.model.SavedWalkPlanCodec.decodeList("").isEmpty())
        assertTrue(com.example.model.SavedWalkPlanCodec.decodeList("corrupt_data").isEmpty())

        // Verify replay generates a full route with matching stop count & title
        val replayed = restored.toCustomPlan(
            style = com.example.model.CharacterStyle.NOIR_DETECTIVE,
            baseLatitude = 35.6595,
            baseLongitude = 139.7004,
            availableLandmarks = emptyList()
        )
        assertEquals("Midnight Alley Cipher", replayed.title)
        assertEquals(4, replayed.stops.size)
    }

    @Test
    fun weeklyGoalsEngineTracksProgressResetsAndClaimsXp() {
        val initial = com.example.model.WeeklyGoalsState(weekKey = "2026-W52")
        val afterStop1 = com.example.model.WeeklyGoalsEngine.recordStopCleared(
            state = initial,
            distanceMeters = 2600,
            completedFullWalk = false,
            weekKey = "2026-W52"
        )
        assertEquals(2600, afterStop1.distanceMeters)
        assertEquals(1, afterStop1.stopsCleared)
        assertEquals(0, afterStop1.completedWalks)
        assertFalse(afterStop1.canClaim(com.example.model.WeeklyGoalType.DISTANCE))

        // Clearing another big stop crosses distance goal (5000m) and increments walks (1)
        val afterStop2 = com.example.model.WeeklyGoalsEngine.recordStopCleared(
            state = afterStop1,
            distanceMeters = 2600,
            completedFullWalk = true,
            weekKey = "2026-W52"
        )
        assertTrue(afterStop2.canClaim(com.example.model.WeeklyGoalType.DISTANCE))
        assertEquals(1, afterStop2.completedCount)

        // Claiming awards reward XP once (idempotent)
        val (claimed, xpAwarded) = com.example.model.WeeklyGoalsEngine.claimGoal(
            state = afterStop2,
            type = com.example.model.WeeklyGoalType.DISTANCE,
            weekKey = "2026-W52"
        )
        assertEquals(com.example.model.WeeklyGoalType.DISTANCE.rewardXp, xpAwarded)
        assertTrue(claimed.isGoalClaimed(com.example.model.WeeklyGoalType.DISTANCE))
        val (_, repeatXp) = com.example.model.WeeklyGoalsEngine.claimGoal(
            state = claimed,
            type = com.example.model.WeeklyGoalType.DISTANCE,
            weekKey = "2026-W52"
        )
        assertEquals(0L, repeatXp)

        // Codec round-trip preserves all fields
        val encoded = com.example.model.WeeklyGoalsCodec.encode(claimed)
        val decoded = com.example.model.WeeklyGoalsCodec.decode(encoded)
        assertEquals(claimed, decoded)

        // New ISO week resets progress cleanly
        val rolledOver = com.example.model.WeeklyGoalsEngine.ensureCurrentWeek(decoded, "2026-W53")
        assertEquals("2026-W53", rolledOver.weekKey)
        assertEquals(0, rolledOver.distanceMeters)
        assertEquals(0, rolledOver.stopsCleared)
        assertTrue(rolledOver.claimedGoalIds.isEmpty())
    }

    @Test
    fun vaultCollectorMilestonesAdvanceAcrossTiersAndCapAtMax() {
        val empty = com.example.ui.VaultCollectorMilestones.evaluate(0)
        assertEquals(5, empty.nextTarget)
        assertEquals(0, empty.progressPercent)

        val mid = com.example.ui.VaultCollectorMilestones.evaluate(3)
        assertEquals(5, mid.nextTarget)
        assertEquals(60, mid.progressPercent)

        val tierTwo = com.example.ui.VaultCollectorMilestones.evaluate(5)
        assertEquals(10, tierTwo.nextTarget)
        assertEquals(50, tierTwo.progressPercent)

        val maxed = com.example.ui.VaultCollectorMilestones.evaluate(52)
        assertEquals(null, maxed.nextTarget)
        assertEquals(100, maxed.progressPercent)
        assertEquals(1f, maxed.progressFraction, 0.0001f)
    }

    @Test
    fun skillCheckEngineComputesGearPersonaModifiersAndResolvesRolls() {
        val fullLoadout = com.example.model.ActiveLoadoutSummary(
            relicItem = com.example.model.InventoryItem(id = "r1", name = "Relic", itemType = "RELIC", rarity = "EPIC", powerBonus = 50L, equipped = true),
            toolItem = com.example.model.InventoryItem(id = "t1", name = "Scanner", itemType = "TOOL", rarity = "RARE", powerBonus = 40L, equipped = true),
            chronicleItem = com.example.model.InventoryItem(id = "c1", name = "Tome", itemType = "CHRONICLE", rarity = "RARE", powerBonus = 30L, equipped = true),
            xpBonusPercent = 20,
            radarRangeBonusMeters = 24,
            resonanceBonus = 20,
            hasFullSetSynergy = true
        )
        val story = com.example.model.ExpeditionStoryState(
            traitScores = mapOf(com.example.model.StoryTrait.SCHOLARLY to 2)
        )
        val landmark = com.example.model.RealLandmark(
            id = "lm_hist",
            name = "Old Mint Archive",
            category = com.example.model.LandmarkCategory.MUSEUM,
            latitude = 37.78,
            longitude = -122.40,
            distanceMeters = 180,
            realFactOrAddress = "Historic vault",
            rpgNodeTitle = "Vault of Ledgers",
            loreSnippet = "Stone columns guard centuries of records.",
            questChallenge = "Decode the ledger",
            actionChoices = listOf("Inspect ledger"),
            rewardItemName = "Brass Seal",
            rewardItemType = "RELIC",
            rewardRarity = "RARE",
            xpReward = 150
        )

        val check = com.example.model.SkillCheckEngine.buildChallengeForLandmark(
            landmark = landmark,
            style = com.example.model.CharacterStyle.VICTORIAN_HISTORIAN,
            loadout = fullLoadout,
            storyState = story,
            idSeed = 42L
        )
        assertEquals(com.example.model.SkillCheckAttribute.LORE, check.attribute)
        assertEquals(14, check.difficultyClass)
        assertTrue(check.modifierBreakdown.gearBonus >= 5)
        assertEquals(2, check.modifierBreakdown.personaBonus)
        assertEquals(2, check.modifierBreakdown.storyTraitBonus)
        assertFalse(check.isResolved)

        val crit = com.example.model.SkillCheckEngine.resolveRoll(check, d20Roll = 20, xpMultiplier = fullLoadout.xpMultiplier)
        assertTrue(crit.isResolved)
        assertEquals(com.example.model.SkillCheckOutcome.CRITICAL_SUCCESS, crit.outcome)
        assertEquals(192, crit.xpAwarded) // 160 * 1.2

        val fail = com.example.model.SkillCheckEngine.resolveRoll(
            check.copy(modifierBreakdown = com.example.model.SkillCheckModifierBreakdown(0, 1, 0)),
            d20Roll = 3
        )
        assertEquals(com.example.model.SkillCheckOutcome.FAILURE, fail.outcome)
        assertEquals(25, fail.xpAwarded)
    }

    @Test
    fun monthlyRecapEngineComputesMonthlyTotalsAndHighlightsAccurately() {
        val decCal = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.DECEMBER, 15, 10, 0, 0)
        }
        val novCal = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.NOVEMBER, 10, 10, 0, 0)
        }
        val decTs = com.google.firebase.Timestamp(decCal.time)
        val novTs = com.google.firebase.Timestamp(novCal.time)

        val quests = listOf(
            com.example.model.CompletedQuest(
                id = "q1",
                title = "Waterfront Cipher Run",
                regionName = "Embarcadero — SF",
                xpEarned = 420L,
                distanceMeters = 1850L,
                completedStops = 4L,
                landmarksCount = 4L,
                status = "COMPLETED",
                summary = "Decoded the brass beacon. [Ending: Scholarly Path]",
                updatedAt = decTs
            ),
            com.example.model.CompletedQuest(
                id = "q2",
                title = "Lantern Alley Walk",
                regionName = "Embarcadero — SF",
                xpEarned = 310L,
                distanceMeters = 1200L,
                completedStops = 3L,
                landmarksCount = 3L,
                status = "COMPLETED",
                summary = "Mapped hidden plaques. [Ending: Scholarly Path]",
                updatedAt = decTs
            ),
            com.example.model.CompletedQuest(
                id = "q3",
                title = "November Fog Trail",
                regionName = "North Beach",
                xpEarned = 250L,
                distanceMeters = 900L,
                completedStops = 2L,
                landmarksCount = 2L,
                status = "COMPLETED",
                summary = "Earlier month walk.",
                updatedAt = novTs
            )
        )

        val decRecap = com.example.model.MonthlyRecapEngine.computeForYearMonth(
            completedQuests = quests,
            year = 2026,
            monthZeroBased = java.util.Calendar.DECEMBER,
            streakDays = 5,
            defaultRegion = "Local Sector"
        )
        assertTrue(decRecap.isCurrentMonthFiltered)
        assertEquals(2, decRecap.walksCompleted)
        assertEquals(3050L, decRecap.totalDistanceMeters)
        assertEquals(730L, decRecap.totalXpEarned)
        assertEquals(7, decRecap.stopsCleared)
        assertEquals("Embarcadero", decRecap.topRegion)
        assertEquals(5, decRecap.streakDays)
        assertEquals(listOf("Waterfront Cipher Run", "Lantern Alley Walk"), decRecap.highlights)

        // Month with no matching timestamps falls back gracefully to all-time totals
        val janRecap = com.example.model.MonthlyRecapEngine.computeForYearMonth(
            completedQuests = quests,
            year = 2027,
            monthZeroBased = java.util.Calendar.JANUARY,
            streakDays = 0,
            defaultRegion = "Local Sector"
        )
        assertFalse(janRecap.isCurrentMonthFiltered)
        assertEquals(3, janRecap.walksCompleted)
        assertEquals(3950L, janRecap.totalDistanceMeters)
        assertEquals(980L, janRecap.totalXpEarned)
    }

    @Test
    fun heroStatsAndForgeEngineComputesStatsFusionAndRankUpsAccurately() {
        val commonRelic = com.example.model.InventoryItem(
            id = "item_c1",
            name = "Brass Compass Shard",
            itemType = "RELIC",
            rarity = "COMMON",
            powerBonus = 12L,
            equipped = false
        )
        val commonRelic2 = com.example.model.InventoryItem(
            id = "item_c2",
            name = "Copper Medallion",
            itemType = "RELIC",
            rarity = "COMMON",
            powerBonus = 14L,
            equipped = false
        )
        val rareTool = com.example.model.InventoryItem(
            id = "item_r1",
            name = "Neural Scanner",
            itemType = "CYBER_DECK",
            rarity = "RARE",
            powerBonus = 34L,
            equipped = true
        )
        val epicChronicle = com.example.model.InventoryItem(
            id = "item_e1",
            name = "Cipher Ledger",
            itemType = "CHRONICLE",
            rarity = "EPIC",
            powerBonus = 60L,
            equipped = true
        )

        val inventory = listOf(commonRelic, commonRelic2, rareTool, epicChronicle)
        val loadout = com.example.model.GearLoadoutEngine.computeLoadout(inventory)
        val profile = com.example.model.AdventurerProfile(
            userId = "u_hero",
            displayName = "Aria",
            xp = 820L,
            level = 4L
        )
        val artifacts = listOf(
            com.example.model.FoundArtifact(
                id = "art_1",
                name = "Sunstone Dial",
                rarity = "EPIC",
                resonanceValue = 90L
            )
        )

        val snapshot = com.example.model.HeroStatsAndForgeEngine.computeHeroSnapshot(
            profile = profile,
            style = com.example.model.CharacterStyle.CYBERPUNK_SCOUT,
            loadout = loadout,
            storyState = com.example.model.ExpeditionStoryState(),
            inventory = inventory,
            artifacts = artifacts
        )
        assertEquals(4L, snapshot.level)
        assertEquals(com.example.model.ExplorerRank.LOREKEEPER, snapshot.rank)
        assertEquals(com.example.model.ExplorerRank.GRAND_CARTOGRAPHER, snapshot.nextRank)
        assertEquals(2, snapshot.levelsToNextRank)
        assertEquals(4, snapshot.attributes.size)
        assertEquals(20, snapshot.rankXpBonusPercent)
        assertEquals(loadout.xpBonusPercent, snapshot.gearXpBonusPercent)
        assertEquals(20 + loadout.xpBonusPercent, snapshot.totalXpBonusPercent)
        // Power = equipped (34 + 60 = 94) + resonance/3 (30) + level*12 (48) = 172
        assertEquals(172, snapshot.powerRating)
        assertTrue(snapshot.attributes.all { it.rating in 20..100 })

        // Default fusion pair prefers the lowest matching non-legendary pair (the two COMMON items)
        val defaultPair = com.example.model.HeroStatsAndForgeEngine.selectDefaultFusionPair(inventory)
        assertNotNull(defaultPair)
        assertEquals(setOf("item_c1", "item_c2"), setOf(defaultPair!!.first.id, defaultPair.second.id))

        // COMMON + COMMON -> RARE, preserving primary RELIC slot
        val rarePreview = com.example.model.HeroStatsAndForgeEngine.previewFusion(
            first = commonRelic,
            second = commonRelic2,
            style = com.example.model.CharacterStyle.CYBERPUNK_SCOUT
        )
        assertEquals("RARE", rarePreview.resultRarity)
        assertEquals(com.example.model.LoadoutSlot.RELIC, rarePreview.targetSlot)
        assertEquals(120, rarePreview.xpReward)
        assertTrue(rarePreview.resultPowerBonus >= 30)

        // RARE (TOOL) + COMMON -> EPIC (TOOL)
        val epicPreview = com.example.model.HeroStatsAndForgeEngine.previewFusion(
            first = rareTool,
            second = commonRelic,
            style = com.example.model.CharacterStyle.NOIR_DETECTIVE
        )
        assertEquals("EPIC", epicPreview.resultRarity)
        assertEquals(com.example.model.LoadoutSlot.TOOL, epicPreview.targetSlot)
        assertEquals(175, epicPreview.xpReward)
        assertTrue(epicPreview.resultPowerBonus >= 55)

        // EPIC (CHRONICLE) + RARE -> LEGENDARY (CHRONICLE)
        val legendaryPreview = com.example.model.HeroStatsAndForgeEngine.previewFusion(
            first = epicChronicle,
            second = rareTool,
            style = com.example.model.CharacterStyle.ARCANE_CARTOGRAPHER
        )
        assertEquals("LEGENDARY", legendaryPreview.resultRarity)
        assertEquals(com.example.model.LoadoutSlot.CHRONICLE, legendaryPreview.targetSlot)
        assertEquals(250, legendaryPreview.xpReward)
        assertTrue(legendaryPreview.resultPowerBonus >= 95)

        // Level-up and Explorer Rank-up detection
        assertNull(com.example.model.HeroStatsAndForgeEngine.detectLevelOrRankUp(3L, 3L))
        val levelOnly = com.example.model.HeroStatsAndForgeEngine.detectLevelOrRankUp(2L, 3L)
        assertNotNull(levelOnly)
        assertFalse(levelOnly!!.isNewRankTier)
        assertEquals(com.example.model.ExplorerRank.PATHFINDER, levelOnly.newRank)

        val rankUp = com.example.model.HeroStatsAndForgeEngine.detectLevelOrRankUp(3L, 4L)
        assertNotNull(rankUp)
        assertTrue(rankUp!!.isNewRankTier)
        assertEquals(com.example.model.ExplorerRank.PATHFINDER, rankUp.previousRank)
        assertEquals(com.example.model.ExplorerRank.LOREKEEPER, rankUp.newRank)
    }

    @Test
    fun dailyBountiesEngineRotatesTracksStreakBonusAndRoundTripsSafely() {
        val dayKey = "2026-12-29"
        val initial = com.example.model.DailyBountiesEngine.ensureCurrentDay(
            com.example.model.DailyBountiesState(),
            dayKey
        )
        assertEquals(dayKey, initial.dayKey)
        assertEquals(3, initial.challenges.size)
        assertEquals(0, initial.completedCount)
        assertEquals(0, initial.claimableCount)

        // Deterministic for same day
        val sameDayAgain = com.example.model.DailyBountiesEngine.generateDailyChallenges(dayKey)
        assertEquals(initial.challenges.map { it.id }, sameDayAgain.map { it.id })

        // Streak bonus XP tiers
        assertEquals(0, com.example.model.DailyBountiesEngine.streakBonusPercent(1))
        assertEquals(10, com.example.model.DailyBountiesEngine.streakBonusPercent(2))
        assertEquals(20, com.example.model.DailyBountiesEngine.streakBonusPercent(4))
        assertEquals(35, com.example.model.DailyBountiesEngine.streakBonusPercent(7))
        assertEquals(50, com.example.model.DailyBountiesEngine.streakBonusPercent(14))
        assertEquals(120L, com.example.model.DailyBountiesEngine.effectiveXpReward(100L, 4))

        // Advance progress across all 3 daily challenges
        val targetCat = initial.challenges.firstOrNull {
            it.kind == com.example.model.DailyBountyKind.CATEGORY_SCOUT
        }?.targetCategory ?: com.example.model.LandmarkCategory.PARK

        var progressed = com.example.model.DailyBountiesEngine.recordStopCleared(
            state = initial,
            distanceMeters = 2000,
            category = targetCat,
            dayKey = dayKey
        )
        progressed = com.example.model.DailyBountiesEngine.recordStopCleared(
            state = progressed,
            distanceMeters = 500,
            category = com.example.model.LandmarkCategory.COFFEE_SHOP,
            dayKey = dayKey
        )
        progressed = com.example.model.DailyBountiesEngine.recordStopCleared(
            state = progressed,
            distanceMeters = 500,
            category = com.example.model.LandmarkCategory.PLAQUE,
            dayKey = dayKey
        )
        progressed = com.example.model.DailyBountiesEngine.recordSkillCheckRolled(progressed, dayKey)
        progressed = com.example.model.DailyBountiesEngine.recordVisionScanVerified(progressed, dayKey)
        progressed = com.example.model.DailyBountiesEngine.recordPartyPingShared(progressed, dayKey)

        assertEquals(3, progressed.completedCount)
        assertTrue(progressed.canClaimAllClearBonus)
        assertEquals(4, progressed.claimableCount)

        // Claim first challenge with 7-day streak (+35% XP)
        val first = progressed.challenges.first()
        val expectedXp = com.example.model.DailyBountiesEngine.effectiveXpReward(first.baseRewardXp, 7)
        val (afterClaim, awardedXp) = com.example.model.DailyBountiesEngine.claimChallenge(
            state = progressed,
            challengeId = first.id,
            streakDays = 7,
            dayKey = dayKey
        )
        assertEquals(expectedXp, awardedXp)

        // Duplicate claim returns 0
        val (_, duplicateXp) = com.example.model.DailyBountiesEngine.claimChallenge(
            state = afterClaim,
            challengeId = first.id,
            streakDays = 7,
            dayKey = dayKey
        )
        assertEquals(0L, duplicateXp)

        // Claim all-clear chest bonus with 14-day streak (+50% XP -> 225 XP)
        val (afterAllClear, allClearXp) = com.example.model.DailyBountiesEngine.claimAllClearBonus(
            state = afterClaim,
            streakDays = 14,
            dayKey = dayKey
        )
        assertEquals(225L, allClearXp)
        assertTrue(afterAllClear.allClearBonusClaimed)

        // Codec round-trip preserves state accurately
        val encoded = com.example.model.DailyBountiesCodec.encode(afterAllClear)
        val decoded = com.example.model.DailyBountiesCodec.decode(encoded)
        assertEquals(afterAllClear.dayKey, decoded.dayKey)
        assertEquals(afterAllClear.allClearBonusClaimed, decoded.allClearBonusClaimed)
        assertEquals(afterAllClear.challenges.size, decoded.challenges.size)
        assertEquals(afterAllClear.challenges.map { it.isClaimed }, decoded.challenges.map { it.isClaimed })
        assertEquals(afterAllClear.challenges.map { it.progress }, decoded.challenges.map { it.progress })

        // Midnight rollover resets cleanly to next day
        val nextDay = com.example.model.DailyBountiesEngine.ensureCurrentDay(decoded, "2026-12-30")
        assertEquals("2026-12-30", nextDay.dayKey)
        assertEquals(0, nextDay.completedCount)
        assertFalse(nextDay.allClearBonusClaimed)
    }

    @Test
    fun pocketWalkGuideEngineResolvesTurnCuesEtaPaceAndRestBreaksAccurately() {
        // Turn-cue angle bucketing
        assertEquals(
            com.example.model.TurnCueDirection.ARRIVED,
            com.example.model.PocketWalkGuideEngine.resolveTurnCue(90f, isWithinArrivalZone = true)
        )
        assertEquals(
            com.example.model.TurnCueDirection.STRAIGHT,
            com.example.model.PocketWalkGuideEngine.resolveTurnCue(10f, isWithinArrivalZone = false)
        )
        assertEquals(
            com.example.model.TurnCueDirection.SLIGHT_RIGHT,
            com.example.model.PocketWalkGuideEngine.resolveTurnCue(45f, isWithinArrivalZone = false)
        )
        assertEquals(
            com.example.model.TurnCueDirection.TURN_RIGHT,
            com.example.model.PocketWalkGuideEngine.resolveTurnCue(95f, isWithinArrivalZone = false)
        )
        assertEquals(
            com.example.model.TurnCueDirection.SLIGHT_LEFT,
            com.example.model.PocketWalkGuideEngine.resolveTurnCue(-45f, isWithinArrivalZone = false)
        )
        assertEquals(
            com.example.model.TurnCueDirection.TURN_LEFT,
            com.example.model.PocketWalkGuideEngine.resolveTurnCue(-100f, isWithinArrivalZone = false)
        )
        assertEquals(
            com.example.model.TurnCueDirection.U_TURN,
            com.example.model.PocketWalkGuideEngine.resolveTurnCue(175f, isWithinArrivalZone = false)
        )

        // ETA by pace preset
        assertEquals(
            13,
            com.example.model.PocketWalkGuideEngine.estimateEtaMinutes(
                distanceMeters = 800,
                pacePreset = com.example.model.WalkPacePreset.STROLL
            )
        )
        assertEquals(
            10,
            com.example.model.PocketWalkGuideEngine.estimateEtaMinutes(
                distanceMeters = 800,
                pacePreset = com.example.model.WalkPacePreset.STEADY
            )
        )
        assertEquals(
            9,
            com.example.model.PocketWalkGuideEngine.estimateEtaMinutes(
                distanceMeters = 800,
                pacePreset = com.example.model.WalkPacePreset.BRISK
            )
        )

        // Metric vs Imperial pace calculation
        val metricPace = com.example.model.PocketWalkGuideEngine.computePaceMinutesPerUnit(
            elapsedMinutes = 10f,
            walkedMeters = 1000,
            fallbackPreset = com.example.model.WalkPacePreset.STEADY,
            unit = com.example.model.DistanceUnit.METRIC
        )
        val imperialPace = com.example.model.PocketWalkGuideEngine.computePaceMinutesPerUnit(
            elapsedMinutes = 10f,
            walkedMeters = 1000,
            fallbackPreset = com.example.model.WalkPacePreset.STEADY,
            unit = com.example.model.DistanceUnit.IMPERIAL
        )
        assertEquals(10.0f, metricPace, 0.1f)
        assertEquals(16.1f, imperialPace, 0.1f)

        // Rest break suggestion prefers uncleared cafe over cleared cafe or park
        val landmarks = listOf(
            com.example.model.RealLandmark(
                id = "lm_active",
                name = "Clocktower",
                category = com.example.model.LandmarkCategory.MONUMENT,
                latitude = 37.79,
                longitude = -122.39,
                realFactOrAddress = "100 Harbor Plaza",
                distanceMeters = 100,
                rpgNodeTitle = "Iron Belfry",
                loreSnippet = "Marks the turn of the tide.",
                questChallenge = "Read the sundial inscription.",
                actionChoices = listOf("Inspect", "Sketch"),
                rewardItemName = "Brass Gear",
                rewardItemType = "RELIC",
                rewardRarity = "COMMON",
                xpReward = 100
            ),
            com.example.model.RealLandmark(
                id = "lm_park",
                name = "Bay Park",
                category = com.example.model.LandmarkCategory.PARK,
                latitude = 37.791,
                longitude = -122.391,
                realFactOrAddress = "200 Bay St",
                distanceMeters = 140,
                rpgNodeTitle = "Emerald Glade",
                loreSnippet = "Shaded cypress terrace.",
                questChallenge = "Spot the stone bench marker.",
                actionChoices = listOf("Rest", "Scout"),
                rewardItemName = "Cedar Token",
                rewardItemType = "RELIC",
                rewardRarity = "COMMON",
                xpReward = 90
            ),
            com.example.model.RealLandmark(
                id = "lm_cafe",
                name = "Roast & Lantern Cafe",
                category = com.example.model.LandmarkCategory.COFFEE_SHOP,
                latitude = 37.792,
                longitude = -122.392,
                realFactOrAddress = "300 Lantern Alley",
                distanceMeters = 220,
                rpgNodeTitle = "Amber Tavern",
                loreSnippet = "Warm espresso sanctuary.",
                questChallenge = "Ask for the house legend.",
                actionChoices = listOf("Order", "Listen"),
                rewardItemName = "Lantern Cup",
                rewardItemType = "RELIC",
                rewardRarity = "RARE",
                xpReward = 110
            )
        )

        val metrics = com.example.model.PocketWalkGuideEngine.computeMetrics(
            relativeArrowAngleDegrees = 90f,
            distanceMeters = 240,
            isWithinArrivalZone = false,
            pacePreset = com.example.model.WalkPacePreset.STEADY,
            distanceUnit = com.example.model.DistanceUnit.METRIC,
            elapsedMinutes = 20,
            walkedMeters = 1400,
            landmarks = landmarks,
            activeLandmarkId = "lm_active",
            restBreakDismissed = false
        )
        assertEquals(com.example.model.TurnCueDirection.TURN_RIGHT, metrics.turnCue)
        assertTrue(metrics.isRestBreakRecommended)
        assertNotNull(metrics.restBreakSuggestion)
        assertEquals("Roast & Lantern Cafe", metrics.restBreakSuggestion!!.landmarkName)
        assertTrue(metrics.restBreakSuggestion!!.isCafe)

        // Dismissed rest break suppresses recommendation
        assertFalse(
            com.example.model.PocketWalkGuideEngine.shouldSuggestRestBreak(
                elapsedMinutes = 25,
                walkedMeters = 1800,
                dismissedForSession = true
            )
        )
    }

    @Test
    fun districtMasteryEngineComputesExplorationRanksAndMilestonesAccurately() {
        assertEquals(
            "Embarcadero",
            com.example.model.DistrictMasteryEngine.normalizeDistrictName("Embarcadero — SF Harbor")
        )
        assertEquals(
            "Local Sector",
            com.example.model.DistrictMasteryEngine.normalizeDistrictName("   ")
        )

        // Rank thresholds
        assertEquals(com.example.model.DistrictRank.OUTSIDER, com.example.model.DistrictMasteryEngine.rankForPercent(0))
        assertEquals(com.example.model.DistrictRank.VISITOR, com.example.model.DistrictMasteryEngine.rankForPercent(15))
        assertEquals(com.example.model.DistrictRank.SCOUT, com.example.model.DistrictMasteryEngine.rankForPercent(40))
        assertEquals(com.example.model.DistrictRank.WARDEN, com.example.model.DistrictMasteryEngine.rankForPercent(70))
        assertEquals(com.example.model.DistrictRank.CHAMPION, com.example.model.DistrictMasteryEngine.rankForPercent(95))

        val landmarks = listOf(
            com.example.model.RealLandmark(
                id = "lm_done",
                name = "Ferry Clock",
                category = com.example.model.LandmarkCategory.MONUMENT,
                latitude = 37.7955,
                longitude = -122.3937,
                realFactOrAddress = "1 Ferry Bldg",
                distanceMeters = 180,
                rpgNodeTitle = "Harbor Spire",
                loreSnippet = "Historic clocktower.",
                questChallenge = "Check the weather vane.",
                actionChoices = listOf("Inspect"),
                rewardItemName = "Brass Dial",
                rewardItemType = "RELIC",
                rewardRarity = "COMMON",
                xpReward = 100,
                isCleared = true
            )
        )
        val quests = listOf(
            com.example.model.CompletedQuest(
                id = "q_emb",
                title = "Waterfront Run",
                regionName = "Embarcadero — SF",
                completedStops = 4L,
                landmarksCount = 4L,
                distanceMeters = 1400L,
                status = "COMPLETED"
            ),
            com.example.model.CompletedQuest(
                id = "q_soho",
                title = "Lantern Walk",
                regionName = "SoHo, London",
                completedStops = 10L,
                landmarksCount = 10L,
                distanceMeters = 3200L,
                status = "COMPLETED"
            )
        )
        val artifacts = listOf(
            com.example.model.FoundArtifact(
                id = "a1",
                name = "Anchor Seal",
                regionName = "Embarcadero — Pier 14"
            ),
            com.example.model.FoundArtifact(
                id = "a2",
                name = "Gaslamp Crest",
                regionName = "SoHo"
            )
        )

        val snapshot = com.example.model.DistrictMasteryEngine.computeSnapshot(
            activeRegionName = "Embarcadero — Bayfront",
            activeLandmarks = landmarks,
            completedQuests = quests,
            artifacts = artifacts
        )

        assertEquals(2, snapshot.totalDistrictsDiscovered)
        assertEquals(1, snapshot.championDistrictsCount) // SoHo: 10*8 + 1*6 + 1*10 = 96% Champion
        assertEquals("Embarcadero", snapshot.activeDistrict.displayName)
        assertTrue(snapshot.activeDistrict.isActiveDistrict)
        // Embarcadero: 5 stops*8 (40) + 1 relic*6 (6) + 1 quest*10 (10) = 56% -> SCOUT
        assertEquals(56, snapshot.activeDistrict.exploredPercent)
        assertEquals(com.example.model.DistrictRank.SCOUT, snapshot.activeDistrict.rank)
        assertEquals(com.example.model.DistrictRank.WARDEN, snapshot.activeDistrict.nextRank)
        assertEquals(14, snapshot.activeDistrict.percentToNextRank)
        assertEquals((56 - 40).toFloat() / (70 - 40).toFloat(), snapshot.activeDistrict.milestoneProgressFraction, 0.01f)
    }

    @Test
    fun dmStoryToneNarrationLengthAndReflexReplyWorkAccurately() {
        // Tone lookup & fallback
        assertEquals(com.example.model.DmStoryTone.COZY, com.example.model.DmStoryTone.fromId("cozy"))
        assertEquals(com.example.model.DmStoryTone.MYSTERIOUS, com.example.model.DmStoryTone.fromId("mysterious"))
        assertEquals(com.example.model.DmStoryTone.WITTY, com.example.model.DmStoryTone.fromId("witty"))
        assertEquals(com.example.model.DmStoryTone.EPIC, com.example.model.DmStoryTone.fromId("invalid"))

        // Narration length cycle & fallback
        assertEquals(com.example.model.DmNarrationLength.STANDARD, com.example.model.DmNarrationLength.CONCISE.next())
        assertEquals(com.example.model.DmNarrationLength.RICH, com.example.model.DmNarrationLength.STANDARD.next())
        assertEquals(com.example.model.DmNarrationLength.CONCISE, com.example.model.DmNarrationLength.RICH.next())
        assertEquals(com.example.model.DmNarrationLength.STANDARD, com.example.model.DmNarrationLength.fromId("unknown"))

        // Null context store returns safe defaults
        val defaults = com.example.model.WalkerPreferencesStore(null).load()
        assertEquals(com.example.model.DmStoryTone.EPIC, defaults.storyTone)
        assertEquals(com.example.model.DmNarrationLength.STANDARD, defaults.narrationLength)

        // Reflex reply scales length and adapts to tone
        val landmark = com.example.model.RealLandmark(
            id = "lm_tone",
            name = "Old Lantern Arch",
            category = com.example.model.LandmarkCategory.MONUMENT,
            latitude = 37.79,
            longitude = -122.39,
            realFactOrAddress = "Built in 1909 as a harbor beacon.",
            distanceMeters = 120,
            rpgNodeTitle = "Harbor Beacon",
            loreSnippet = "Old stone gate.",
            questChallenge = "Inspect the arch.",
            actionChoices = listOf("Inspect"),
            rewardItemName = "Brass Key",
            rewardItemType = "RELIC",
            rewardRarity = "RARE",
            xpReward = 120
        )
        val repo = com.example.data.DungeonMasterAiRepository()
        val conciseCozy = repo.generateLocalReflexReply(
            style = com.example.model.CharacterStyle.VICTORIAN_HISTORIAN,
            regionName = "Waterfront",
            landmark = landmark,
            storyTone = com.example.model.DmStoryTone.COZY,
            narrationLength = com.example.model.DmNarrationLength.CONCISE
        )
        val richWitty = repo.generateLocalReflexReply(
            style = com.example.model.CharacterStyle.NOIR_DETECTIVE,
            regionName = "Waterfront",
            landmark = landmark,
            explorerRank = "Lorekeeper",
            totalXp = 450L,
            storyTone = com.example.model.DmStoryTone.WITTY,
            narrationLength = com.example.model.DmNarrationLength.RICH
        )
        assertTrue(conciseCozy.contains("Old Lantern Arch"))
        assertTrue(conciseCozy.contains("Built in 1909"))
        assertTrue(richWitty.length > conciseCozy.length)
        assertTrue(richWitty.contains("Lorekeeper"))
        assertTrue(richWitty.contains("450 XP"))
    }

    @Test
    fun weeklyGoalsIsoWeekYearBoundaryAndDailyBountySeedSafety() {
        val cal = java.util.Calendar.getInstance().apply {
            clear()
            set(2024, java.util.Calendar.DECEMBER, 30, 12, 0, 0)
        }
        assertEquals("2025-W01", com.example.model.WeeklyGoalsEngine.currentWeekKey(cal.timeInMillis))

        cal.apply {
            clear()
            set(2023, java.util.Calendar.JANUARY, 1, 12, 0, 0)
        }
        assertEquals("2022-W52", com.example.model.WeeklyGoalsEngine.currentWeekKey(cal.timeInMillis))

        // Verify DailyBountiesEngine never throws even on keys with negative/edge hashCodes
        val keys = listOf("2026-12-30", "polygenelubricants", "0000-01-01", "")
        keys.forEach { key ->
            val challenges = com.example.model.DailyBountiesEngine.generateDailyChallenges(key)
            assertEquals(3, challenges.size)
        }
    }
}







