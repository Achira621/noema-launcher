package com.noema.launcher.engine

import com.noema.launcher.data.LauncherApp
import kotlin.random.Random

data class DriftChallenge(
    val prompt: String,
    val gridRows: Int,
    val gridCols: Int,
    val cells: List<String>,
    val targetIndex: Int,
    val hint: String
)

/**
 * OBSERVE phase engine:
 * Subtly mutates app matrix ordering per session seed and generates
 * fast visual-attention challenges to break autopilot muscle memory.
 */
object DriftEngine {

    private val baseGlyphs = listOf("◯", "□", "△", "◇")
    private val anomalyGlyphs = listOf("◉", "■", "▲", "◆")

    /**
     * Deterministically orders apps for the current session seed while keeping
     * emergency apps anchored at the top so safety never shifts unexpectedly.
     */
    fun applyDriftOrder(apps: List<LauncherApp>, sessionSeed: Int): List<LauncherApp> {
        val emergency = apps.filter { it.category.baseApCost == 0 }.sortedBy { it.label.lowercase() }
        val others = apps.filter { it.category.baseApCost > 0 }.sortedBy { it.packageName }
        val shuffled = others.toMutableList().shuffled(Random(sessionSeed.toLong() * 31L + 7L))
        return emergency + shuffled
    }

    /**
     * Generates a coordinate glyph representing an app slot on the matrix.
     */
    fun coordinateLabel(index: Int, cols: Int = 3): String {
        val row = (index / cols) + 1
        val col = ('A'.code + (index % cols)).toChar()
        return "$col$row"
    }

    /**
     * Builds an observation challenge: spot the single mutated node or
     * locate the target coordinate shifted by the session seed.
     */
    fun generateObservationChallenge(
        targetAppLabel: String,
        seed: Int,
        difficultyLevel: Int
    ): DriftChallenge {
        val random = Random(seed.toLong() * 97L + targetAppLabel.hashCode())
        val rows = if (difficultyLevel >= 3) 4 else 3
        val cols = 3
        val total = rows * cols
        val glyphIdx = random.nextInt(baseGlyphs.size)
        val normalGlyph = baseGlyphs[glyphIdx]
        val anomalyGlyph = anomalyGlyphs[glyphIdx]
        val anomalyIndex = random.nextInt(total)

        val cells = List(total) { idx ->
            if (idx == anomalyIndex) anomalyGlyph else normalGlyph
        }

        val coord = coordinateLabel(anomalyIndex, cols)
        return DriftChallenge(
            prompt = "OBSERVE: Tap the single drifted node before opening $targetAppLabel.",
            gridRows = rows,
            gridCols = cols,
            cells = cells,
            targetIndex = anomalyIndex,
            hint = "Look closely at the fill state of each glyph (coordinate $coord)."
        )
    }
}
