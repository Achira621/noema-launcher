package com.noema.launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import com.noema.launcher.data.ActiveSession
import com.noema.launcher.data.AppCategory
import com.noema.launcher.data.AppRepository
import com.noema.launcher.data.LauncherApp
import com.noema.launcher.data.LauncherState
import com.noema.launcher.data.LauncherStore
import com.noema.launcher.data.PredictionLogEntry
import com.noema.launcher.engine.DriftEngine
import com.noema.launcher.engine.FieldPrompts
import com.noema.launcher.engine.LayoutMutationEngine
import com.noema.launcher.engine.PredictEngine
import com.noema.launcher.engine.ThinkEngine
import com.noema.launcher.platform.LauncherRoleHelper
import com.noema.launcher.platform.UsageMonitor
import com.noema.launcher.ui.field.FieldScreen
import com.noema.launcher.ui.gate.GateScreen
import com.noema.launcher.ui.home.HomeScreen
import com.noema.launcher.ui.settings.SettingsScreen
import com.noema.launcher.ui.theme.NoemaTheme

private enum class LauncherRoute {
    HOME, GATE, FIELD, SETTINGS
}

class MainActivity : ComponentActivity() {

    private lateinit var store: LauncherStore
    private lateinit var appRepo: AppRepository
    private lateinit var usageMonitor: UsageMonitor

    private var isDefaultLauncherState = mutableStateOf(false)
    private var resumeTick = mutableStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        store = LauncherStore(this)
        appRepo = AppRepository(this)
        usageMonitor = UsageMonitor(this)
        isDefaultLauncherState.value = LauncherRoleHelper.isDefaultLauncher(this)

        setContent {
            NoemaTheme {
                NoemaLauncherRoot(
                    store = store,
                    appRepo = appRepo,
                    usageMonitor = usageMonitor,
                    isDefaultLauncher = isDefaultLauncherState.value,
                    resumeTick = resumeTick.value,
                    onRequestDefaultLauncher = {
                        LauncherRoleHelper.requestDefaultLauncher(this)
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        isDefaultLauncherState.value = LauncherRoleHelper.isDefaultLauncher(this)
        resumeTick.value += 1
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        isDefaultLauncherState.value = LauncherRoleHelper.isDefaultLauncher(this)
        resumeTick.value += 1
    }
}

@Composable
private fun NoemaLauncherRoot(
    store: LauncherStore,
    appRepo: AppRepository,
    usageMonitor: UsageMonitor,
    isDefaultLauncher: Boolean,
    resumeTick: Int,
    onRequestDefaultLauncher: () -> Unit
) {
    var state by remember { mutableStateOf(store.load()) }
    var route by remember { mutableStateOf(LauncherRoute.HOME) }
    var pendingApp by remember { mutableStateOf<LauncherApp?>(null) }
    var lastFeedback by remember { mutableStateOf<String?>(null) }

    fun updateState(newState: LauncherState) {
        state = newState
        store.save(newState)
    }

    /**
     * Every navigation transition advances the session seed so layout topology,
     * coordinate ordering, and dock placement mutate continuously.
     */
    fun navigateTo(target: LauncherRoute) {
        updateState(state.copy(sessionSeed = state.sessionSeed + 1))
        route = target
    }

    // Real Android launchers never exit when pressing Back on the home screen.
    BackHandler {
        if (route != LauncherRoute.HOME) {
            pendingApp = null
            navigateTo(LauncherRoute.HOME)
        }
    }

    val installedApps = remember(state.categoryOverrides, resumeTick) {
        appRepo.loadLaunchableApps(state.categoryOverrides)
    }
    val driftedApps = remember(installedApps, state.sessionSeed) {
        DriftEngine.applyDriftOrder(installedApps, state.sessionSeed)
    }

    AnimatedContent(
        targetState = route,
        transitionSpec = {
            (fadeIn(tween(220)) + scaleIn(tween(240), initialScale = 0.97f))
                .togetherWith(fadeOut(tween(160)))
        },
        label = "root_route_morph"
    ) { activeRoute ->
        when (activeRoute) {
            LauncherRoute.HOME -> HomeScreen(
                state = state,
                driftedApps = driftedApps,
                lastFeedback = lastFeedback,
                isDefaultLauncher = isDefaultLauncher,
                onSetDefaultLauncher = onRequestDefaultLauncher,
                onAppClick = { app ->
                    val isEmergency = app.category == AppCategory.EMERGENCY
                    val bypassForTier1Utility = !state.tier.gateUtilityApps && app.category == AppCategory.UTILITY
                    if (isEmergency || bypassForTier1Utility) {
                        if (app.category == AppCategory.UTILITY) {
                            updateState(
                                state.copy(
                                    completedPrereqPackages = state.completedPrereqPackages + app.packageName,
                                    sessionSeed = state.sessionSeed + 1
                                )
                            )
                        }
                        appRepo.launchApp(app.packageName)
                    } else {
                        pendingApp = app
                        navigateTo(LauncherRoute.GATE)
                    }
                },
                onCloseActiveSession = {
                    val active = state.activeSession ?: return@HomeScreen
                    val now = System.currentTimeMillis()
                    val measuredMillis = usageMonitor.queryForegroundMillis(
                        packageName = active.packageName,
                        startedAtMillis = active.startedAtMillis,
                        endedAtMillis = now
                    )
                    val elapsed = measuredMillis ?: (now - active.startedAtMillis)
                    val sourceTag = if (measuredMillis != null) "UsageStats" else "Clock"

                    val result = PredictEngine.evaluateTimePrediction(
                        predictedMinutes = active.predictedMinutes,
                        elapsedMillis = elapsed,
                        currentCalibration = state.calibrationScore
                    )
                    val logEntry = PredictionLogEntry(
                        id = now,
                        title = active.appLabel,
                        phase = "PREDICT ($sourceTag)",
                        predictedSummary = "${active.predictedMinutes}m · \"${active.objective}\"",
                        actualSummary = "${result.actualMinutes}m",
                        accuracyPercent = result.accuracyPercent,
                        timestampMillis = now
                    )
                    lastFeedback = "[$sourceTag] ${result.feedback}"
                    updateState(
                        state.copy(
                            activeSession = null,
                            actionPoints = (state.actionPoints + result.apDelta).coerceIn(0, state.maxActionPoints),
                            calibrationScore = result.newCalibrationScore,
                            streakCount = if (result.accuracyPercent >= 60) state.streakCount + 1 else 0,
                            sessionSeed = state.sessionSeed + 1,
                            predictionHistory = listOf(logEntry) + state.predictionHistory
                        )
                    )
                },
                onOpenFieldMode = { navigateTo(LauncherRoute.FIELD) },
                onOpenSettings = { navigateTo(LauncherRoute.SETTINGS) },
                onDriftNow = {
                    lastFeedback = "Topology mutated → seed #${state.sessionSeed + 1}."
                    updateState(state.copy(sessionSeed = state.sessionSeed + 1))
                }
            )

            LauncherRoute.GATE -> {
                val app = pendingApp
                if (app == null) {
                    route = LauncherRoute.HOME
                } else {
                    val apCost = PredictEngine.calculateApCost(app.category, state.tier)
                    val chainRule = remember(app.packageName, state.tier, state.fieldEntriesLogged, state.completedPrereqPackages, state.sessionSeed) {
                        LayoutMutationEngine.evaluateChain(
                            targetApp = app,
                            tier = state.tier,
                            fieldEntriesLogged = state.fieldEntriesLogged,
                            completedPrereqPackages = state.completedPrereqPackages,
                            allApps = installedApps,
                            seed = state.sessionSeed
                        )
                    }
                    val driftChallenge = remember(app.packageName, state.sessionSeed, state.tier) {
                        DriftEngine.generateObservationChallenge(
                            targetAppLabel = app.label,
                            seed = state.sessionSeed,
                            difficultyLevel = state.tier.level
                        )
                    }
                    val thinkChallenge = remember(app.packageName, state.sessionSeed, state.tier, state.calibrationScore) {
                        ThinkEngine.generate(
                            seed = state.sessionSeed + app.packageName.hashCode(),
                            difficultyLevel = state.tier.level,
                            calibrationScore = state.calibrationScore
                        )
                    }
                    GateScreen(
                        app = app,
                        apCost = apCost,
                        currentAp = state.actionPoints,
                        skipObserve = !state.tier.requireObserveStep,
                        chainRule = chainRule,
                        driftChallenge = driftChallenge,
                        thinkChallenge = thinkChallenge,
                        onChainPrerequisiteAction = { rule ->
                            if (rule.id == "field_checkin") {
                                pendingApp = null
                                navigateTo(LauncherRoute.FIELD)
                            } else {
                                val prereqPkg = rule.id.removePrefix("utility_first_")
                                updateState(
                                    state.copy(
                                        completedPrereqPackages = state.completedPrereqPackages + prereqPkg,
                                        sessionSeed = state.sessionSeed + 1
                                    )
                                )
                                pendingApp = null
                                route = LauncherRoute.HOME
                                appRepo.launchApp(prereqPkg)
                            }
                        },
                        onCancel = {
                            pendingApp = null
                            navigateTo(LauncherRoute.HOME)
                        },
                        onComplete = { objective, predictedMinutes, thinkCorrectFirstTry ->
                            val penalty = if (state.actionPoints < apCost) 1 else 0
                            val bonus = if (thinkCorrectFirstTry) 1 else 0
                            val newCalibration = (state.calibrationScore + bonus - penalty).coerceIn(10, 100)
                            val newAp = (state.actionPoints - apCost).coerceAtLeast(0)
                            val updatedPrereqs = if (app.category == AppCategory.UTILITY) {
                                state.completedPrereqPackages + app.packageName
                            } else {
                                state.completedPrereqPackages
                            }
                            val session = ActiveSession(
                                packageName = app.packageName,
                                appLabel = app.label,
                                objective = objective,
                                predictedMinutes = predictedMinutes,
                                startedAtMillis = System.currentTimeMillis()
                            )
                            updateState(
                                state.copy(
                                    actionPoints = newAp,
                                    calibrationScore = newCalibration,
                                    completedPrereqPackages = updatedPrereqs,
                                    activeSession = session,
                                    sessionSeed = state.sessionSeed + 1
                                )
                            )
                            pendingApp = null
                            route = LauncherRoute.HOME
                            appRepo.launchApp(app.packageName)
                        }
                    )
                }
            }

            LauncherRoute.FIELD -> {
                val prompt = remember(state.sessionSeed) {
                    FieldPrompts.forSession(state.sessionSeed)
                }
                FieldScreen(
                    prompt = prompt,
                    history = state.predictionHistory,
                    onLogFieldEntry = { note ->
                        val entry = PredictionLogEntry(
                            id = System.currentTimeMillis(),
                            title = "Field · ${prompt.id}",
                            phase = "OBSERVE→PREDICT",
                            predictedSummary = note,
                            actualSummary = "Awaiting real-world check",
                            accuracyPercent = 100,
                            timestampMillis = System.currentTimeMillis()
                        )
                        lastFeedback = "Field cold-read logged (+1 AP · chain anchor satisfied)."
                        updateState(
                            state.copy(
                                actionPoints = (state.actionPoints + 1).coerceAtMost(state.maxActionPoints),
                                fieldEntriesLogged = state.fieldEntriesLogged + 1,
                                sessionSeed = state.sessionSeed + 1,
                                predictionHistory = listOf(entry) + state.predictionHistory
                            )
                        )
                    },
                    onBack = { navigateTo(LauncherRoute.HOME) }
                )
            }

            LauncherRoute.SETTINGS -> SettingsScreen(
                currentTier = state.tier,
                apps = installedApps,
                isDefaultLauncher = isDefaultLauncher,
                onSetDefaultLauncher = onRequestDefaultLauncher,
                hasUsagePermission = usageMonitor.hasUsagePermission(),
                onOpenUsageSettings = { usageMonitor.openUsageAccessSettings() },
                onSelectTier = { tier ->
                    lastFeedback = "Switched to ${tier.title}."
                    updateState(state.copy(tier = tier, sessionSeed = state.sessionSeed + 1))
                },
                onCycleAppCategory = { app ->
                    val nextCategory = when (app.category) {
                        AppCategory.UTILITY -> AppCategory.COMMS
                        AppCategory.COMMS -> AppCategory.DISTRACTION
                        AppCategory.DISTRACTION -> AppCategory.UTILITY
                        AppCategory.EMERGENCY -> AppCategory.EMERGENCY
                    }
                    val updatedOverrides = state.categoryOverrides.toMutableMap().apply {
                        put(app.packageName, nextCategory)
                    }
                    updateState(state.copy(categoryOverrides = updatedOverrides))
                },
                onResetBudget = {
                    lastFeedback = "Focus Budget refilled to ${state.maxActionPoints} AP."
                    updateState(state.copy(actionPoints = state.maxActionPoints))
                },
                onBack = { navigateTo(LauncherRoute.HOME) }
            )
        }
    }
}
