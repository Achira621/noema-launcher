package com.noema.launcher.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noema.launcher.data.AppCategory
import com.noema.launcher.data.LauncherApp
import com.noema.launcher.data.LauncherState
import com.noema.launcher.engine.DriftEngine
import com.noema.launcher.engine.HomeTopology
import com.noema.launcher.engine.LayoutMutationEngine
import com.noema.launcher.engine.PredictEngine
import com.noema.launcher.ui.theme.NoemaColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    state: LauncherState,
    driftedApps: List<LauncherApp>,
    lastFeedback: String?,
    isDefaultLauncher: Boolean,
    onSetDefaultLauncher: () -> Unit,
    onAppClick: (LauncherApp) -> Unit,
    onCloseActiveSession: () -> Unit,
    onOpenFieldMode: () -> Unit,
    onOpenSettings: () -> Unit,
    onDriftNow: () -> Unit
) {
    var commandQuery by remember { mutableStateOf("") }
    var timeText by remember {
        mutableStateOf(SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()))
    }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        while (true) {
            timeText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            kotlinx.coroutines.delay(15_000L)
        }
    }

    val topology = remember(state.sessionSeed) { LayoutMutationEngine.topologyFor(state.sessionSeed) }
    val columns = remember(state.sessionSeed) { LayoutMutationEngine.gridColumns(state.sessionSeed) }
    val navOnTop = remember(state.sessionSeed) { LayoutMutationEngine.navOnTop(state.sessionSeed) }
    val emergencyOnBottom = remember(state.sessionSeed) { LayoutMutationEngine.emergencyOnBottom(state.sessionSeed) }
    val emergencyApps = remember(driftedApps) {
        driftedApps.filter { it.category == AppCategory.EMERGENCY }
    }
    val matrixApps = remember(driftedApps, commandQuery, columns) {
        val nonEmergency = driftedApps.filter { it.category != AppCategory.EMERGENCY }
        val q = commandQuery.trim().lowercase()
        if (q.isEmpty()) {
            nonEmergency
        } else {
            nonEmergency.filterIndexed { index, app ->
                val coord = DriftEngine.coordinateLabel(index, columns).lowercase()
                app.label.lowercase().contains(q) ||
                    coord == q ||
                    app.category.label.lowercase().contains(q)
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "noema_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    val animatedAp by animateFloatAsState(
        targetValue = (state.actionPoints.toFloat() / state.maxActionPoints.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "ap_progress"
    )

    val navStrip: @Composable () -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = onOpenFieldMode, modifier = Modifier.weight(1f)) {
                Text("FIELD MODE", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = NoemaColors.PredictEmerald)
            }
            OutlinedButton(onClick = onOpenSettings, modifier = Modifier.weight(1f)) {
                Text("SYSTEM", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = NoemaColors.TextSecondary)
            }
        }
    }

    val emergencyStrip: @Composable () -> Unit = {
        if (emergencyApps.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "SAFE BYPASS // ZERO FRICTION",
                    color = NoemaColors.PredictEmerald,
                    fontSize = 9.sp,
                    letterSpacing = 1.4.sp,
                    fontFamily = FontFamily.Monospace
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    emergencyApps.take(4).forEach { app ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(NoemaColors.Surface)
                                .border(1.dp, NoemaColors.PredictEmerald.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                .clickable { onAppClick(app) }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = app.label,
                                color = NoemaColors.TextPrimary,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NoemaColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (navOnTop) {
            navStrip()
        }

        if (!isDefaultLauncher) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(NoemaColors.ObserveAmber.copy(alpha = 0.14f))
                    .border(1.dp, NoemaColors.ObserveAmber, RoundedCornerShape(8.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "NOT DEFAULT HOME LAUNCHER",
                    color = NoemaColors.ObserveAmber,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "Pressing Home still returns to your old launcher. Set NOEMA as default so it stays active.",
                    color = NoemaColors.TextPrimary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
                Button(
                    onClick = onSetDefaultLauncher,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NoemaColors.ObserveAmber,
                        contentColor = NoemaColors.Background
                    )
                ) {
                    Text(
                        text = "SET NOEMA AS DEFAULT HOME",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Header HUD
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .alpha(pulseAlpha)
                            .clip(CircleShape)
                            .background(NoemaColors.ObserveAmber)
                    )
                    Text(
                        text = "NOEMA",
                        color = NoemaColors.TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("OBSERVE", color = NoemaColors.ObserveAmber, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                    Text("·", color = NoemaColors.TextSecondary, fontSize = 9.sp)
                    Text("THINK", color = NoemaColors.ThinkCyan, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                    Text("·", color = NoemaColors.TextSecondary, fontSize = 9.sp)
                    Text("PREDICT", color = NoemaColors.PredictEmerald, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = timeText,
                    color = NoemaColors.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "${topology.code} · ${state.tier.title}",
                    color = NoemaColors.TextSecondary,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        // Instrument Gauges
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GaugeCard(
                label = "FOCUS AP",
                value = "${state.actionPoints}/${state.maxActionPoints}",
                accent = if (state.actionPoints > 3) NoemaColors.ObserveAmber else NoemaColors.AlertRose,
                modifier = Modifier.weight(1f)
            )
            GaugeCard(
                label = "CALIBRATION",
                value = "${state.calibrationScore}",
                accent = NoemaColors.ThinkCyan,
                modifier = Modifier.weight(1f)
            )
            GaugeCard(
                label = "STREAK",
                value = "${state.streakCount}",
                accent = NoemaColors.PredictEmerald,
                modifier = Modifier.weight(1f)
            )
        }

        LinearProgressIndicator(
            progress = { animatedAp },
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = if (state.actionPoints > 3) NoemaColors.ObserveAmber else NoemaColors.AlertRose,
            trackColor = NoemaColors.SurfaceElevated
        )

        // Active Prediction Session Return Banner
        state.activeSession?.let { session ->
            val elapsedMin = ((System.currentTimeMillis() - session.startedAtMillis) / 60_000.0).coerceAtLeast(0.1)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(NoemaColors.PredictEmerald.copy(alpha = 0.12f))
                    .border(1.dp, NoemaColors.PredictEmerald, RoundedCornerShape(8.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "ACTIVE OBJECTIVE // ${session.appLabel.uppercase()}",
                    color = NoemaColors.PredictEmerald,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "\"${session.objective}\" · Pred ${session.predictedMinutes}m · Elapsed ${String.format(Locale.US, "%.1f", elapsedMin)}m",
                    color = NoemaColors.TextPrimary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
                Button(
                    onClick = onCloseActiveSession,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NoemaColors.PredictEmerald,
                        contentColor = NoemaColors.Background
                    )
                ) {
                    Text("SCORE PREDICTION & CLOSE SESSION", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }

        if (lastFeedback != null) {
            Text(
                text = "> $lastFeedback",
                color = NoemaColors.ThinkCyan,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(NoemaColors.Surface)
                    .border(1.dp, NoemaColors.Border, RoundedCornerShape(4.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }

        if (!emergencyOnBottom) {
            emergencyStrip()
        }

        // Command / Coordinate Filter Bar
        OutlinedTextField(
            value = commandQuery,
            onValueChange = { commandQuery = it },
            placeholder = {
                Text(
                    "CMD > app, coord (e.g. A1), or category...",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = NoemaColors.TextSecondary
                )
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NoemaColors.ThinkCyan,
                unfocusedBorderColor = NoemaColors.Border,
                focusedTextColor = NoemaColors.TextPrimary,
                unfocusedTextColor = NoemaColors.TextPrimary,
                focusedContainerColor = NoemaColors.Surface,
                unfocusedContainerColor = NoemaColors.Surface
            )
        )

        // Topology Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${topology.label} // SEED #${state.sessionSeed} (${matrixApps.size})",
                color = NoemaColors.TextSecondary,
                fontSize = 9.sp,
                letterSpacing = 1.1.sp,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "MUTATE",
                color = NoemaColors.ObserveAmber,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .border(1.dp, NoemaColors.ObserveAmber.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                    .clickable { onDriftNow() }
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }

        // Animated Non-Conventional App Workspace
        AnimatedContent(
            targetState = Pair(topology, state.sessionSeed),
            transitionSpec = {
                (fadeIn(tween(240)) + slideInVertically(tween(260)) { it / 14 })
                    .togetherWith(fadeOut(tween(180)) + slideOutVertically(tween(180)) { -it / 16 })
            },
            modifier = Modifier.weight(1f),
            label = "topology_morph"
        ) { (activeTopology, _) ->
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = if (activeTopology == HomeTopology.STAGGERED_DRIFT) 16.dp else 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(matrixApps, key = { _, app -> app.packageName }) { index, app ->
                    val coord = DriftEngine.coordinateLabel(index, columns)
                    val apCost = PredictEngine.calculateApCost(app.category, state.tier)
                    val accent = when (app.category) {
                        AppCategory.DISTRACTION -> NoemaColors.ObserveAmber
                        AppCategory.COMMS -> NoemaColors.ThinkCyan
                        else -> NoemaColors.Border
                    }
                    val displayText = if (state.tier.hideLabelsOnHome) {
                        app.label.take(2).uppercase()
                    } else {
                        app.label
                    }
                    val staggerOffset = if (activeTopology == HomeTopology.STAGGERED_DRIFT && index % 2 == 1) 12.dp else 0.dp

                    when (activeTopology) {
                        HomeTopology.TACTICAL_LIST -> Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(NoemaColors.Surface)
                                .border(1.dp, accent, RoundedCornerShape(6.dp))
                                .clickable { onAppClick(app) }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(coord, color = NoemaColors.ObserveAmber, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                Text(displayText, color = NoemaColors.TextPrimary, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                            }
                            Text(
                                "${app.category.label} · ${apCost}AP",
                                color = accent.takeIf { it != NoemaColors.Border } ?: NoemaColors.TextSecondary,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        else -> Column(
                            modifier = Modifier
                                .offset(y = staggerOffset)
                                .clip(RoundedCornerShape(6.dp))
                                .background(NoemaColors.Surface)
                                .border(1.dp, accent, RoundedCornerShape(6.dp))
                                .clickable { onAppClick(app) }
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(coord, color = NoemaColors.TextSecondary, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                Text(
                                    "${apCost}AP",
                                    color = accent.takeIf { it != NoemaColors.Border } ?: NoemaColors.TextSecondary,
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Text(
                                text = displayText,
                                color = NoemaColors.TextPrimary,
                                fontSize = if (state.tier.hideLabelsOnHome) 16.sp else 12.sp,
                                fontWeight = if (state.tier.hideLabelsOnHome) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        if (emergencyOnBottom) {
            emergencyStrip()
        }

        if (!navOnTop) {
            navStrip()
        }
    }
}

@Composable
private fun GaugeCard(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(NoemaColors.Surface)
            .border(1.dp, NoemaColors.Border, RoundedCornerShape(6.dp))
            .padding(vertical = 8.dp, horizontal = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(label, color = NoemaColors.TextSecondary, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
        Text(value, color = accent, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
    }
}
