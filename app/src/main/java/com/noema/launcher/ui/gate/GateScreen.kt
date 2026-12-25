package com.noema.launcher.ui.gate

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noema.launcher.data.LauncherApp
import com.noema.launcher.engine.ConditionalChainRule
import com.noema.launcher.engine.DriftChallenge
import com.noema.launcher.engine.DriftEngine
import com.noema.launcher.engine.ThinkChallenge
import com.noema.launcher.ui.theme.NoemaColors

enum class GateStep {
    CHAIN, OBSERVE, THINK, PREDICT
}

@Composable
fun GateScreen(
    app: LauncherApp,
    apCost: Int,
    currentAp: Int,
    skipObserve: Boolean,
    chainRule: ConditionalChainRule?,
    driftChallenge: DriftChallenge,
    thinkChallenge: ThinkChallenge,
    onChainPrerequisiteAction: (ConditionalChainRule) -> Unit,
    onCancel: () -> Unit,
    onComplete: (objective: String, predictedMinutes: Int, thinkCorrectFirstTry: Boolean) -> Unit
) {
    val needsChain = chainRule != null && !chainRule.isSatisfied
    var step by remember(app.packageName) {
        mutableStateOf(
            when {
                needsChain -> GateStep.CHAIN
                skipObserve -> GateStep.THINK
                else -> GateStep.OBSERVE
            }
        )
    }
    var observeFeedback by remember { mutableStateOf<String?>(null) }
    var thinkFeedback by remember { mutableStateOf<String?>(null) }
    var thinkCorrectFirstTry by remember { mutableStateOf(true) }
    var thinkSolved by remember { mutableStateOf(false) }
    var objective by remember { mutableStateOf("") }
    var predictedMinutes by remember { mutableIntStateOf(5) }

    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NoemaColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(scroll)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "GATE // ${app.category.label}",
                    color = NoemaColors.TextSecondary,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = app.label.uppercase(),
                    color = NoemaColors.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
            Text(
                text = "-$apCost AP",
                color = if (currentAp >= apCost) NoemaColors.ObserveAmber else NoemaColors.AlertRose,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier
                    .border(1.dp, NoemaColors.Border, RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        // Phase Indicator
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (needsChain) {
                PhaseChip("0. CHAIN", step == GateStep.CHAIN, NoemaColors.AlertRose, Modifier.weight(1f))
            }
            PhaseChip("OBSERVE", step == GateStep.OBSERVE, NoemaColors.ObserveAmber, Modifier.weight(1f))
            PhaseChip("THINK", step == GateStep.THINK, NoemaColors.ThinkCyan, Modifier.weight(1f))
            PhaseChip("PREDICT", step == GateStep.PREDICT, NoemaColors.PredictEmerald, Modifier.weight(1f))
        }

        // Animated Step Transition
        AnimatedContent(
            targetState = step,
            transitionSpec = {
                (fadeIn(tween(220)) + slideInHorizontally(tween(240)) { it / 5 })
                    .togetherWith(fadeOut(tween(160)) + slideOutHorizontally(tween(180)) { -it / 6 })
            },
            label = "gate_step_morph"
        ) { currentStep ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(NoemaColors.Surface)
                    .border(1.dp, NoemaColors.Border, RoundedCornerShape(8.dp))
                    .padding(16.dp)
            ) {
                when (currentStep) {
                    GateStep.CHAIN -> {
                        val rule = chainRule
                        if (rule != null) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = rule.title,
                                    color = NoemaColors.AlertRose,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.3.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = rule.conditionPrompt,
                                    color = NoemaColors.TextPrimary,
                                    fontSize = 13.sp,
                                    lineHeight = 20.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                Button(
                                    onClick = { onChainPrerequisiteAction(rule) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NoemaColors.ObserveAmber,
                                        contentColor = NoemaColors.Background
                                    )
                                ) {
                                    Text(
                                        text = rule.prerequisiteAction,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    GateStep.OBSERVE -> ObserveStepContent(
                        challenge = driftChallenge,
                        feedback = observeFeedback,
                        onSelectCell = { index ->
                            if (index == driftChallenge.targetIndex) {
                                observeFeedback = null
                                step = GateStep.THINK
                            } else {
                                observeFeedback = "Not that node. ${driftChallenge.hint}"
                            }
                        }
                    )

                    GateStep.THINK -> ThinkStepContent(
                        challenge = thinkChallenge,
                        feedback = thinkFeedback,
                        isSolved = thinkSolved,
                        onSelectOption = { idx ->
                            if (thinkSolved) return@ThinkStepContent
                            if (idx == thinkChallenge.correctIndex) {
                                thinkSolved = true
                                thinkFeedback = thinkChallenge.explanation
                            } else {
                                thinkCorrectFirstTry = false
                                thinkFeedback = "Re-check the tell. ${thinkChallenge.explanation}"
                            }
                        },
                        onContinue = {
                            thinkFeedback = null
                            step = GateStep.PREDICT
                        }
                    )

                    GateStep.PREDICT -> PredictStepContent(
                        appLabel = app.label,
                        objective = objective,
                        predictedMinutes = predictedMinutes,
                        apCost = apCost,
                        currentAp = currentAp,
                        onObjectiveChange = { objective = it },
                        onMinutesChange = { predictedMinutes = it },
                        onLaunch = {
                            onComplete(
                                objective.trim().ifEmpty { "Check ${app.label}" },
                                predictedMinutes,
                                thinkCorrectFirstTry
                            )
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f, fill = false))

        OutlinedButton(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = NoemaColors.TextSecondary)
        ) {
            Text("ABORT & RETURN HOME", fontFamily = FontFamily.Monospace, fontSize = 12.sp)
        }
    }
}

@Composable
private fun PhaseChip(label: String, active: Boolean, accent: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(if (active) accent.copy(alpha = 0.16f) else NoemaColors.Surface)
            .border(1.dp, if (active) accent else NoemaColors.Border, RoundedCornerShape(4.dp))
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (active) accent else NoemaColors.TextSecondary,
            fontSize = 10.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun ObserveStepContent(
    challenge: DriftChallenge,
    feedback: String?,
    onSelectCell: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = challenge.prompt,
            color = NoemaColors.ObserveAmber,
            fontSize = 13.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold
        )
        for (r in 0 until challenge.gridRows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (c in 0 until challenge.gridCols) {
                    val idx = r * challenge.gridCols + c
                    val glyph = challenge.cells[idx]
                    val coord = DriftEngine.coordinateLabel(idx, challenge.gridCols)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(NoemaColors.SurfaceElevated)
                            .border(1.dp, NoemaColors.Border, RoundedCornerShape(6.dp))
                            .clickable { onSelectCell(idx) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = glyph, fontSize = 26.sp, color = NoemaColors.TextPrimary)
                            Text(text = coord, fontSize = 9.sp, color = NoemaColors.TextSecondary, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }
        if (feedback != null) {
            Text(text = feedback, color = NoemaColors.AlertRose, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
        }
    }
}

@Composable
private fun ThinkStepContent(
    challenge: ThinkChallenge,
    feedback: String?,
    isSolved: Boolean,
    onSelectOption: (Int) -> Unit,
    onContinue: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "THINK // ${challenge.categoryTag}",
            color = NoemaColors.ThinkCyan,
            fontSize = 10.sp,
            letterSpacing = 1.4.sp,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = challenge.prompt,
            color = NoemaColors.TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = FontFamily.Monospace,
            lineHeight = 21.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        challenge.options.forEachIndexed { idx, option ->
            val isCorrectOption = isSolved && idx == challenge.correctIndex
            val borderColor = if (isCorrectOption) NoemaColors.PredictEmerald else NoemaColors.Border
            val bgColor = if (isCorrectOption) NoemaColors.PredictEmerald.copy(alpha = 0.14f) else NoemaColors.SurfaceElevated
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(bgColor)
                    .border(1.dp, borderColor, RoundedCornerShape(6.dp))
                    .clickable(enabled = !isSolved) { onSelectOption(idx) }
                    .padding(vertical = 12.dp, horizontal = 14.dp)
            ) {
                Text(
                    text = "${'A' + idx}.\n$option".takeIf { option.contains('\n') } ?: "${'A' + idx}.  $option",
                    color = if (isCorrectOption) NoemaColors.PredictEmerald else NoemaColors.TextPrimary,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 19.sp
                )
            }
        }
        if (feedback != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        if (isSolved) NoemaColors.PredictEmerald.copy(alpha = 0.10f)
                        else NoemaColors.AlertRose.copy(alpha = 0.10f)
                    )
                    .border(
                        1.dp,
                        if (isSolved) NoemaColors.PredictEmerald else NoemaColors.AlertRose,
                        RoundedCornerShape(6.dp)
                    )
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (isSolved) "THE READ" else "RE-EVALUATE",
                    color = if (isSolved) NoemaColors.PredictEmerald else NoemaColors.AlertRose,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = feedback,
                    color = NoemaColors.TextPrimary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
        if (isSolved) {
            Button(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NoemaColors.PredictEmerald,
                    contentColor = NoemaColors.Background
                )
            ) {
                Text(
                    text = "CONTINUE TO PREDICT →",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun PredictStepContent(
    appLabel: String,
    objective: String,
    predictedMinutes: Int,
    apCost: Int,
    currentAp: Int,
    onObjectiveChange: (String) -> Unit,
    onMinutesChange: (Int) -> Unit,
    onLaunch: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = "PREDICT // DECLARE INTENT & EXIT",
            color = NoemaColors.PredictEmerald,
            fontSize = 10.sp,
            letterSpacing = 1.4.sp,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = "State why you are opening $appLabel and predict how many minutes you will stay.",
            color = NoemaColors.TextSecondary,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace
        )
        OutlinedTextField(
            value = objective,
            onValueChange = onObjectiveChange,
            label = { Text("Objective (1 concise line)", fontFamily = FontFamily.Monospace) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NoemaColors.PredictEmerald,
                unfocusedBorderColor = NoemaColors.Border,
                focusedTextColor = NoemaColors.TextPrimary,
                unfocusedTextColor = NoemaColors.TextPrimary,
                focusedLabelColor = NoemaColors.PredictEmerald,
                unfocusedLabelColor = NoemaColors.TextSecondary
            )
        )
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("PREDICTED EXIT TIME", color = NoemaColors.TextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                Text("$predictedMinutes MIN", color = NoemaColors.PredictEmerald, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            }
            Slider(
                value = predictedMinutes.toFloat(),
                onValueChange = { onMinutesChange(it.toInt().coerceAtLeast(1)) },
                valueRange = 1f..30f,
                colors = SliderDefaults.colors(
                    thumbColor = NoemaColors.PredictEmerald,
                    activeTrackColor = NoemaColors.PredictEmerald
                )
            )
        }
        val canAfford = currentAp >= apCost
        Button(
            onClick = onLaunch,
            enabled = objective.trim().length >= 3,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (canAfford) NoemaColors.PredictEmerald else NoemaColors.ObserveAmber,
                contentColor = NoemaColors.Background
            )
        ) {
            Text(
                text = if (canAfford) "COMMIT & LAUNCH ($appLabel)" else "OVERDRAFT & LAUNCH (PENALTY)",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
