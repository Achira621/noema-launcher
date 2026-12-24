package com.noema.launcher.data

enum class AppCategory(val label: String, val baseApCost: Int) {
    EMERGENCY("EMERGENCY", 0),
    UTILITY("UTILITY", 1),
    COMMS("COMMS", 2),
    DISTRACTION("FOCUS GATE", 4)
}

enum class DifficultyTier(
    val level: Int,
    val title: String,
    val subtitle: String,
    val hideLabelsOnHome: Boolean,
    val gateUtilityApps: Boolean,
    val requireObserveStep: Boolean
) {
    INTENTIONAL(
        level = 1,
        title = "TIER 1 · INTENTIONAL",
        subtitle = "Observe drift on focus apps. Short Think & Predict gates.",
        hideLabelsOnHome = false,
        gateUtilityApps = false,
        requireObserveStep = false
    ),
    TACTICIAN(
        level = 2,
        title = "TIER 2 · TACTICIAN",
        subtitle = "All non-emergency apps require planning. Tighter AP economy.",
        hideLabelsOnHome = false,
        gateUtilityApps = true,
        requireObserveStep = true
    ),
    ZERO_AUTOPILOT(
        level = 3,
        title = "TIER 3 · ZERO AUTOPILOT",
        subtitle = "Hidden labels, glyph-only matrix, full Observe → Think → Predict loop.",
        hideLabelsOnHome = true,
        gateUtilityApps = true,
        requireObserveStep = true
    )
}

data class LauncherApp(
    val packageName: String,
    val label: String,
    val category: AppCategory
)

data class ActiveSession(
    val packageName: String,
    val appLabel: String,
    val objective: String,
    val predictedMinutes: Int,
    val startedAtMillis: Long
)

data class PredictionLogEntry(
    val id: Long,
    val title: String,
    val phase: String,
    val predictedSummary: String,
    val actualSummary: String,
    val accuracyPercent: Int,
    val timestampMillis: Long
)

data class FieldPrompt(
    val id: String,
    val observeTask: String,
    val thinkTask: String,
    val predictTask: String
)

data class LauncherState(
    val tier: DifficultyTier = DifficultyTier.TACTICIAN,
    val actionPoints: Int = 12,
    val maxActionPoints: Int = 12,
    val calibrationScore: Int = 60,
    val streakCount: Int = 0,
    val sessionSeed: Int = 1,
    val fieldEntriesLogged: Int = 0,
    val completedPrereqPackages: Set<String> = emptySet(),
    val activeSession: ActiveSession? = null,
    val categoryOverrides: Map<String, AppCategory> = emptyMap(),
    val predictionHistory: List<PredictionLogEntry> = emptyList()
)
