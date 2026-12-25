package com.noema.launcher.engine

import com.noema.launcher.data.AppCategory
import com.noema.launcher.data.DifficultyTier
import com.noema.launcher.data.EmergencyWhitelist
import com.noema.launcher.data.LauncherApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ObserveThinkPredictTest {

    @Test
    fun emergencyAppsAlwaysBypassAndStayAnchored() {
        assertTrue(EmergencyWhitelist.isEmergency("com.google.android.dialer"))
        assertTrue(EmergencyWhitelist.isEmergency("com.android.emergency"))
        assertFalse(EmergencyWhitelist.isEmergency("com.instagram.android"))

        val apps = listOf(
            LauncherApp("com.instagram.android", "Instagram", AppCategory.DISTRACTION),
            LauncherApp("com.android.dialer", "Phone", AppCategory.EMERGENCY),
            LauncherApp("com.example.notes", "Notes", AppCategory.UTILITY),
            LauncherApp("com.whatsapp", "WhatsApp", AppCategory.COMMS)
        )
        val drifted1 = DriftEngine.applyDriftOrder(apps, sessionSeed = 1)
        val drifted2 = DriftEngine.applyDriftOrder(apps, sessionSeed = 42)
        assertEquals("com.android.dialer", drifted1.first().packageName)
        assertEquals("com.android.dialer", drifted2.first().packageName)
    }

    @Test
    fun driftObservationChallengeHasSingleAnomaly() {
        val challenge = DriftEngine.generateObservationChallenge("YouTube", seed = 7, difficultyLevel = 3)
        assertEquals(12, challenge.cells.size)
        val counts = challenge.cells.groupingBy { it }.eachCount()
        assertEquals(2, counts.size)
        assertTrue(counts.values.contains(1))
        assertEquals(1, challenge.cells.count { it == challenge.cells[challenge.targetIndex] })
    }

    @Test
    fun thinkEngineProducesValidUniqueOptions() {
        for (seed in 1..15) {
            val challenge = ThinkEngine.generate(seed = seed, difficultyLevel = (seed % 3) + 1, calibrationScore = 70)
            assertEquals(4, challenge.options.size)
            assertEquals(4, challenge.options.toSet().size)
            assertTrue(challenge.correctIndex in 0..3)
            assertTrue(challenge.prompt.isNotBlank())
        }
    }

    @Test
    fun predictEngineRewardsAccurateTimeEstimatesAndPenalizesOverruns() {
        val sharp = PredictEngine.evaluateTimePrediction(
            predictedMinutes = 5,
            elapsedMillis = 5L * 60_000L,
            currentCalibration = 60
        )
        assertTrue(sharp.accuracyPercent >= 95)
        assertEquals(2, sharp.apDelta)
        assertTrue(sharp.newCalibrationScore > 60)

        val overrun = PredictEngine.evaluateTimePrediction(
            predictedMinutes = 5,
            elapsedMillis = 15L * 60_000L,
            currentCalibration = 60
        )
        assertEquals(-2, overrun.apDelta)
        assertTrue(overrun.newCalibrationScore < 60)
    }

    @Test
    fun emergencyApCostIsAlwaysZeroAcrossTiers() {
        DifficultyTier.entries.forEach { tier ->
            assertEquals(0, PredictEngine.calculateApCost(AppCategory.EMERGENCY, tier))
        }
        assertTrue(
            PredictEngine.calculateApCost(AppCategory.DISTRACTION, DifficultyTier.ZERO_AUTOPILOT) >
                PredictEngine.calculateApCost(AppCategory.DISTRACTION, DifficultyTier.INTENTIONAL)
        )
    }

    @Test
    fun layoutTopologyRotatesAcrossSeeds() {
        val seen = (0..3).map { LayoutMutationEngine.topologyFor(it) }.toSet()
        assertEquals(HomeTopology.entries.size, seen.size)
        assertTrue(LayoutMutationEngine.gridColumns(0) in 1..3)
        assertTrue(LayoutMutationEngine.gridColumns(2) == 1)
    }

    @Test
    fun conditionalChainGatesDistractionAppsInHigherTiers() {
        val youtube = LauncherApp("com.google.android.youtube", "YouTube", AppCategory.DISTRACTION)
        val notes = LauncherApp("com.example.notes", "Notes", AppCategory.UTILITY)
        val all = listOf(youtube, notes)

        val fieldChain = LayoutMutationEngine.evaluateChain(
            targetApp = youtube,
            tier = DifficultyTier.TACTICIAN,
            fieldEntriesLogged = 0,
            completedPrereqPackages = emptySet(),
            allApps = all,
            seed = 2
        )
        assertTrue(fieldChain != null && !fieldChain.isSatisfied)

        val satisfiedFieldChain = LayoutMutationEngine.evaluateChain(
            targetApp = youtube,
            tier = DifficultyTier.TACTICIAN,
            fieldEntriesLogged = 1,
            completedPrereqPackages = emptySet(),
            allApps = all,
            seed = 2
        )
        assertTrue(satisfiedFieldChain != null && satisfiedFieldChain.isSatisfied)

        val utilityChain = LayoutMutationEngine.evaluateChain(
            targetApp = youtube,
            tier = DifficultyTier.ZERO_AUTOPILOT,
            fieldEntriesLogged = 0,
            completedPrereqPackages = setOf(notes.packageName),
            allApps = all,
            seed = 3
        )
        assertTrue(utilityChain != null && utilityChain.isSatisfied)
    }

    @Test
    fun thinkEngineIncludesSpatialRotationPuzzles() {
        val categories = (1..60).map { seed ->
            ThinkEngine.generate(seed = seed, difficultyLevel = 3, calibrationScore = 80).categoryTag
        }.toSet()
        assertTrue("SPATIAL ROTATION" in categories)
        assertTrue(categories.any { it.startsWith("READ // ") })
    }

    @Test
    fun deductionCaseEngineProducesValidReads() {
        for (seed in 0..20) {
            val read = DeductionCaseEngine.generate(seed)
            assertTrue(read.categoryTag.startsWith("READ // "))
            assertEquals(4, read.options.size)
            assertEquals(4, read.options.toSet().size)
            assertTrue(read.correctIndex in 0..3)
            assertTrue(read.prompt.length > 40)
            assertTrue(read.explanation.length > 30)
        }
    }
}
