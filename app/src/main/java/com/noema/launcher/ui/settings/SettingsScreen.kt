package com.noema.launcher.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noema.launcher.data.AppCategory
import com.noema.launcher.data.DifficultyTier
import com.noema.launcher.data.LauncherApp
import com.noema.launcher.ui.theme.NoemaColors

@Composable
fun SettingsScreen(
    currentTier: DifficultyTier,
    apps: List<LauncherApp>,
    isDefaultLauncher: Boolean,
    onSetDefaultLauncher: () -> Unit,
    hasUsagePermission: Boolean,
    onOpenUsageSettings: () -> Unit,
    onSelectTier: (DifficultyTier) -> Unit,
    onCycleAppCategory: (LauncherApp) -> Unit,
    onResetBudget: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NoemaColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "SYSTEM // CALIBRATION RULES",
            color = NoemaColors.ObserveAmber,
            fontSize = 11.sp,
            letterSpacing = 1.5.sp,
            fontFamily = FontFamily.Monospace
        )

        DifficultyTier.entries.forEach { tier ->
            val selected = tier == currentTier
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (selected) NoemaColors.ObserveAmber.copy(alpha = 0.12f) else NoemaColors.Surface)
                    .border(
                        1.dp,
                        if (selected) NoemaColors.ObserveAmber else NoemaColors.Border,
                        RoundedCornerShape(6.dp)
                    )
                    .clickable { onSelectTier(tier) }
                    .padding(12.dp)
            ) {
                Text(
                    text = tier.title,
                    color = if (selected) NoemaColors.ObserveAmber else NoemaColors.TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = tier.subtitle,
                    color = NoemaColors.TextSecondary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        OutlinedButton(onClick = onResetBudget, modifier = Modifier.fillMaxWidth()) {
            Text("REFILL FOCUS BUDGET (AP)", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = NoemaColors.PredictEmerald)
        }

        OutlinedButton(onClick = onSetDefaultLauncher, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = if (isDefaultLauncher) "DEFAULT HOME LAUNCHER: ACTIVE" else "SET NOEMA AS DEFAULT HOME LAUNCHER",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = if (isDefaultLauncher) NoemaColors.PredictEmerald else NoemaColors.ObserveAmber
            )
        }

        OutlinedButton(onClick = onOpenUsageSettings, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = if (hasUsagePermission) "USAGE TRACKING: ACTIVE" else "ENABLE AUTOMATIC USAGE TRACKING",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = if (hasUsagePermission) NoemaColors.ThinkCyan else NoemaColors.ObserveAmber
            )
        }

        Text(
            text = "APP FRICTION CATEGORIES (TAP TO CYCLE)",
            color = NoemaColors.TextSecondary,
            fontSize = 10.sp,
            letterSpacing = 1.2.sp,
            fontFamily = FontFamily.Monospace
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(apps, key = { it.packageName }) { app ->
                val isEmergency = app.category == AppCategory.EMERGENCY
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(NoemaColors.Surface)
                        .border(1.dp, NoemaColors.Border, RoundedCornerShape(6.dp))
                        .clickable(enabled = !isEmergency) { onCycleAppCategory(app) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = app.label,
                        color = NoemaColors.TextPrimary,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = if (isEmergency) "SAFE (LOCKED)" else app.category.label,
                        color = when (app.category) {
                            AppCategory.EMERGENCY -> NoemaColors.PredictEmerald
                            AppCategory.UTILITY -> NoemaColors.TextSecondary
                            AppCategory.COMMS -> NoemaColors.ThinkCyan
                            AppCategory.DISTRACTION -> NoemaColors.ObserveAmber
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("BACK TO HOME", fontFamily = FontFamily.Monospace, color = NoemaColors.TextSecondary)
        }
    }
}
