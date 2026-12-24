package com.noema.launcher.engine

import com.noema.launcher.data.AppCategory
import com.noema.launcher.data.DifficultyTier
import kotlin.math.abs
import kotlin.math.roundToInt

data class CalibrationResult(
    val predictedMinutes: Int,
    val actualMinutes: Double,
    val accuracyPercent: Int,
    val apDelta: Int,
    val newCalibrationScore: Int,
    val feedback: String
)

/**
 * PREDICT phase engine:
 * Scores how accurately you predict your own exit time and adjusts
 * Focus Budget (AP) and adaptive Calibration Score.
 */
object PredictEngine {

    fun calculateApCost(category: AppCategory, tier: DifficultyTier): Int {
        if (category == AppCategory.EMERGENCY) return 0
        return when (tier) {
            DifficultyTier.INTENTIONAL -> (category.baseApCost - 1).coerceAtLeast(0)
            DifficultyTier.TACTICIAN -> category.baseApCost
            DifficultyTier.ZERO_AUTOPILOT -> category.baseApCost + 1
        }
    }

    fun evaluateTimePrediction(
        predictedMinutes: Int,
        elapsedMillis: Long,
        currentCalibration: Int
    ): CalibrationResult {
        val safePredicted = predictedMinutes.coerceAtLeast(1)
        val actualMinutes = (elapsedMillis / 60_000.0).coerceAtLeast(0.1)
        val errorRatio = abs(actualMinutes - safePredicted) / safePredicted.toDouble()
        val accuracyPercent = ((1.0 - errorRatio.coerceAtMost(1.0)) * 100.0).roundToInt()

        val scoreDelta = when {
            accuracyPercent >= 80 -> 4
            accuracyPercent >= 60 -> 2
            accuracyPercent >= 40 -> 0
            else -> -3
        }
        val apDelta = when {
            accuracyPercent >= 80 -> 2
            actualMinutes > safePredicted * 1.5 -> -2
            else -> 0
        }

        val newCalibration = (currentCalibration + scoreDelta).coerceIn(10, 100)
        val feedback = when {
            accuracyPercent >= 80 -> "Sharp calibration. +2 AP recovered."
            actualMinutes > safePredicted * 1.5 -> "Overrun detected. Next gate tightened (-2 AP)."
            else -> "Logged. Observe why the actual duration differed."
        }

        return CalibrationResult(
            predictedMinutes = safePredicted,
            actualMinutes = (actualMinutes * 10.0).roundToInt() / 10.0,
            accuracyPercent = accuracyPercent,
            apDelta = apDelta,
            newCalibrationScore = newCalibration,
            feedback = feedback
        )
    }
}
