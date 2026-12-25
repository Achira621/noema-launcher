package com.noema.launcher.ui.field

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noema.launcher.data.FieldPrompt
import com.noema.launcher.data.PredictionLogEntry
import com.noema.launcher.ui.theme.NoemaColors

@Composable
fun FieldScreen(
    prompt: FieldPrompt,
    history: List<PredictionLogEntry>,
    onLogFieldEntry: (predictionNote: String) -> Unit,
    onBack: () -> Unit
) {
    var note by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NoemaColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "FIELD MODE // REAL-WORLD TRANSFER",
            color = NoemaColors.PredictEmerald,
            fontSize = 11.sp,
            letterSpacing = 1.5.sp,
            fontFamily = FontFamily.Monospace
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(NoemaColors.Surface)
                .border(1.dp, NoemaColors.Border, RoundedCornerShape(8.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PromptLine("1. OBSERVE", prompt.observeTask, NoemaColors.ObserveAmber)
                PromptLine("2. THINK", prompt.thinkTask, NoemaColors.ThinkCyan)
                PromptLine("3. PREDICT", prompt.predictTask, NoemaColors.PredictEmerald)

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Record your prediction", fontFamily = FontFamily.Monospace) },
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

                Button(
                    onClick = {
                        onLogFieldEntry(note.trim())
                        note = ""
                    },
                    enabled = note.trim().length >= 3,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NoemaColors.PredictEmerald,
                        contentColor = NoemaColors.Background
                    )
                ) {
                    Text("LOG FIELD PREDICTION (+1 AP)", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        Text(
            text = "CALIBRATION LOG (${history.size})",
            color = NoemaColors.TextSecondary,
            fontSize = 10.sp,
            letterSpacing = 1.5.sp,
            fontFamily = FontFamily.Monospace
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(history, key = { it.id }) { entry ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(NoemaColors.Surface)
                        .border(1.dp, NoemaColors.Border, RoundedCornerShape(6.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(entry.title, color = NoemaColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace)
                        Text("${entry.accuracyPercent}%", color = if (entry.accuracyPercent >= 70) NoemaColors.PredictEmerald else NoemaColors.ObserveAmber, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                    }
                    Text("Pred: ${entry.predictedSummary}", color = NoemaColors.TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    Text("Actual: ${entry.actualSummary}", color = NoemaColors.TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }

        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("BACK TO HOME", fontFamily = FontFamily.Monospace, color = NoemaColors.TextSecondary)
        }
    }
}

@Composable
private fun PromptLine(tag: String, text: String, accent: androidx.compose.ui.graphics.Color) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(tag, color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        Text(text, color = NoemaColors.TextPrimary, fontSize = 12.sp, fontFamily = FontFamily.Monospace, lineHeight = 18.sp)
    }
}
