package com.noema.launcher.engine

import kotlin.random.Random

data class ThinkChallenge(
    val categoryTag: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

/**
 * THINK phase engine:
 * Generates fast, offline procedural reasoning problems scaled to the active tier.
 */
object ThinkEngine {

    fun generate(seed: Int, difficultyLevel: Int, calibrationScore: Int): ThinkChallenge {
        val effectiveLevel = (difficultyLevel + if (calibrationScore >= 80) 1 else 0).coerceIn(1, 4)
        val random = Random(seed.toLong() * 131L + effectiveLevel * 17L)

        // Prioritize Patrick Jane-style situational reading & deduction (60%)
        // mixed with spatial rotation (20%) and analytical patterns/constraints (20%).
        return when (random.nextInt(10)) {
            in 0..5 -> DeductionCaseEngine.generate(seed)
            6, 7 -> buildSpatialRotationChallenge(random, effectiveLevel)
            8 -> buildAlternatingDeltaChallenge(random, effectiveLevel)
            else -> buildConstraintChallenge(random, effectiveLevel)
        }
    }

    private fun buildSequenceChallenge(random: Random, level: Int): ThinkChallenge {
        val start = random.nextInt(2, 12)
        val step = random.nextInt(2 + level, 6 + level * 2)
        val terms = List(4) { start + it * step }
        val answer = start + 4 * step

        val distractors = generateUniqueDistractors(
            answer = answer,
            candidates = listOf(
                answer + step / 2 + 1,
                answer - step / 2 - 1,
                answer + step,
                answer - step,
                answer + random.nextInt(2, 5)
            ),
            random = random
        )

        return packageChallenge(
            categoryTag = "PATTERN",
            prompt = "Next term: ${terms.joinToString(", ")}, ?",
            answer = answer.toString(),
            distractors = distractors.map { it.toString() },
            explanation = "Constant delta of +$step gives ${terms.last()} + $step = $answer.",
            random = random
        )
    }

    private fun buildAlternatingDeltaChallenge(random: Random, level: Int): ThinkChallenge {
        var current = random.nextInt(4, 15)
        val addA = random.nextInt(3, 6 + level)
        val subB = random.nextInt(1, 3 + level / 2)
        val terms = mutableListOf(current)
        repeat(4) { i ->
            current = if (i % 2 == 0) current + addA else current - subB
            terms.add(current)
        }
        val answer = current + addA

        val distractors = generateUniqueDistractors(
            answer = answer,
            candidates = listOf(
                current - subB,
                current + addA + subB,
                answer + 2,
                answer - 2,
                answer + 1
            ),
            random = random
        )

        return packageChallenge(
            categoryTag = "DEDUCTION",
            prompt = "Rule alternates: ${terms.joinToString(", ")}, ?",
            answer = answer.toString(),
            distractors = distractors.map { it.toString() },
            explanation = "Alternating +$addA then -$subB. Next step is +$addA → $answer.",
            random = random
        )
    }

    private fun generateUniqueDistractors(
        answer: Int,
        candidates: List<Int>,
        random: Random
    ): List<Int> {
        val result = candidates.filter { it != answer }.distinct().toMutableList()
        var offset = 1
        while (result.size < 3) {
            val candidate = if (random.nextBoolean()) answer + offset else answer - offset
            if (candidate != answer && candidate !in result) {
                result.add(candidate)
            }
            offset++
        }
        return result.take(3)
    }

    private fun buildConstraintChallenge(random: Random, level: Int): ThinkChallenge {
        val modulus = if (level >= 3) 4 else 3
        val remainder = random.nextInt(1, modulus)
        val base = random.nextInt(3, 9) * modulus + remainder
        val lower = base - 5
        val upper = base + 5

        val candidates = (lower..upper).filter { it > 0 && it % modulus == remainder }
        val answer = candidates.firstOrNull { it != lower && it != upper } ?: base
        val distractors = (lower..upper)
            .filter { it != answer && it % modulus != remainder }
            .shuffled(random)
            .take(3)

        return packageChallenge(
            categoryTag = "CONSTRAINT",
            prompt = "Pick the number between $lower and $upper that leaves remainder $remainder when ÷ $modulus.",
            answer = answer.toString(),
            distractors = distractors.map { it.toString() },
            explanation = "$answer ÷ $modulus has remainder $remainder.",
            random = random
        )
    }

    private fun buildSpatialRotationChallenge(random: Random, level: Int): ThinkChallenge {
        val glyphPool = listOf("▲", "◆", "●", "▪", "★", "⬡")
        val selected = glyphPool.shuffled(random).take(2)
        val markerA = selected[0]
        val markerB = selected[1]
        val empty = "·"

        // 2x2 grid stored row-major: [0=TL, 1=TR, 2=BL, 3=BR]
        val initial = listOf(markerA, empty, empty, markerB).shuffled(random)
        val turns = when {
            level >= 3 && random.nextBoolean() -> 2 // 180°
            random.nextBoolean() -> 1               // 90° CW
            else -> 3                               // 90° CCW
        }
        val rotationLabel = when (turns) {
            1 -> "90° CLOCKWISE"
            2 -> "180°"
            else -> "90° COUNTER-CLOCKWISE"
        }

        val rotated = rotate2x2(initial, turns)
        val answerStr = format2x2(rotated)

        val candidateDistractors = listOf(
            rotate2x2(initial, (turns + 1) % 4),
            rotate2x2(initial, (turns + 2) % 4),
            rotate2x2(initial, (turns + 3) % 4),
            initial.reversed(),
            listOf(initial[1], initial[0], initial[3], initial[2])
        ).map(::format2x2)
            .filter { it != answerStr }
            .distinct()

        return packageChallenge(
            categoryTag = "SPATIAL ROTATION",
            prompt = "Rotate $rotationLabel:\n${format2x2(initial)}",
            answer = answerStr,
            distractors = candidateDistractors.take(3),
            explanation = "After rotating $rotationLabel, the grid aligns to:\n$answerStr",
            random = random
        )
    }

    private fun rotate2x2(grid: List<String>, quarterTurnsCW: Int): List<String> {
        var current = grid
        repeat(((quarterTurnsCW % 4) + 4) % 4) {
            current = listOf(current[2], current[0], current[3], current[1])
        }
        return current
    }

    private fun format2x2(grid: List<String>): String =
        "${grid[0]} ${grid[1]}\n${grid[2]} ${grid[3]}"

    private fun packageChallenge(
        categoryTag: String,
        prompt: String,
        answer: String,
        distractors: List<String>,
        explanation: String,
        random: Random
    ): ThinkChallenge {
        val allOptions = (listOf(answer) + distractors.take(3)).shuffled(random)
        val correctIndex = allOptions.indexOf(answer)
        return ThinkChallenge(
            categoryTag = categoryTag,
            prompt = prompt,
            options = allOptions,
            correctIndex = correctIndex,
            explanation = explanation
        )
    }
}
