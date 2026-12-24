package com.noema.launcher.engine

import com.noema.launcher.data.AppCategory
import com.noema.launcher.data.DifficultyTier
import com.noema.launcher.data.LauncherApp

/**
 * Defines distinct, non-conventional home screen topologies that rotate
 * on every navigation transition so the user cannot rely on muscle memory.
 */
enum class HomeTopology(val code: String, val label: String) {
    MATRIX("T0-MTX", "COORDINATE MATRIX"),
    INVERTED_DECK("T1-INV", "INVERTED ASYMMETRIC"),
    TACTICAL_LIST("T2-LST", "INDEXED COMMAND DECK"),
    STAGGERED_DRIFT("T3-DRF", "OFFSET DRIFT FIELD")
}

data class ConditionalChainRule(
    val id: String,
    val title: String,
    val conditionPrompt: String,
    val prerequisiteAction: String,
    val isSatisfied: Boolean
)

/**
 * Computes rotating UI topologies, nav-control permutations, and
 * conditional prerequisite chains for high-friction apps.
 */
object LayoutMutationEngine {

    fun topologyFor(seed: Int): HomeTopology {
        val index = ((seed % HomeTopology.entries.size) + HomeTopology.entries.size) % HomeTopology.entries.size
        return HomeTopology.entries[index]
    }

    /**
     * Returns whether the command bar and nav strip should dock at the top
     * (true) or bottom (false) for the current navigation seed.
     */
    fun navOnTop(seed: Int): Boolean = ((seed / 2) % 2) == 1

    /**
     * Returns whether the emergency strip anchors above or below the primary
     * workspace. It is always clearly labeled and zero-friction for safety.
     */
    fun emergencyOnBottom(seed: Int): Boolean = (seed % 3) == 1

    /**
     * Returns column count (2 or 3) for grid topologies.
     */
    fun gridColumns(seed: Int): Int = when (topologyFor(seed)) {
        HomeTopology.INVERTED_DECK -> 2
        HomeTopology.TACTICAL_LIST -> 1
        HomeTopology.MATRIX -> 3
        HomeTopology.STAGGERED_DRIFT -> 2
    }

    /**
     * Evaluates a deterministic conditional prerequisite chain before a
     * FOCUS GATE (distraction) app may enter the Observe -> Think -> Predict gate.
     */
    fun evaluateChain(
        targetApp: LauncherApp,
        tier: DifficultyTier,
        fieldEntriesLogged: Int,
        completedPrereqPackages: Set<String>,
        allApps: List<LauncherApp>,
        seed: Int
    ): ConditionalChainRule? {
        if (targetApp.category != AppCategory.DISTRACTION) return null
        if (tier == DifficultyTier.INTENTIONAL) return null

        val utilityCandidate = allApps
            .firstOrNull { it.category == AppCategory.UTILITY && it.packageName != targetApp.packageName }

        return if (seed % 2 == 0 || utilityCandidate == null) {
            ConditionalChainRule(
                id = "field_checkin",
                title = "CHAIN // REAL-WORLD ANCHOR",
                conditionPrompt = "Before unlocking ${targetApp.label}, log at least 1 Field Mode observation this cycle.",
                prerequisiteAction = "OPEN FIELD MODE",
                isSatisfied = fieldEntriesLogged > 0
            )
        } else {
            val done = utilityCandidate.packageName in completedPrereqPackages
            ConditionalChainRule(
                id = "utility_first_${utilityCandidate.packageName}",
                title = "CHAIN // DEPENDENCY GATE",
                conditionPrompt = "Complete an intentional check in ${utilityCandidate.label} before ${targetApp.label} unlocks.",
                prerequisiteAction = "GO TO ${utilityCandidate.label.uppercase()}",
                isSatisfied = done
            )
        }
    }
}
