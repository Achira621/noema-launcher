package com.noema.launcher.engine

import com.noema.launcher.data.FieldPrompt

/**
 * Real-world transfer prompts modeled on Patrick Jane-style observation:
 * notice baselines, spot anomalies, read incentives, and predict outcomes offline.
 */
object FieldPrompts {
    val all: List<FieldPrompt> = listOf(
        FieldPrompt(
            id = "baseline_read",
            observeTask = "Pick the nearest person or room detail and note its normal baseline (posture, tone, clutter, light).",
            thinkTask = "Spot ONE subtle detail that breaks that baseline. What caused it?",
            predictTask = "Predict what that person will do next (or what happened here in the last 10 min)."
        ),
        FieldPrompt(
            id = "omission_scan",
            observeTask = "Think of the last message or conversation you had today.",
            thinkTask = "What obvious detail was conspicuously left out or glossed over?",
            predictTask = "Predict the hidden reason it wasn't mentioned — then verify later."
        ),
        FieldPrompt(
            id = "hierarchy_read",
            observeTask = "Watch a group interaction without speaking for 20 seconds.",
            thinkTask = "Whose eyes do others check right after a joke, pause, or decision?",
            predictTask = "Predict who holds the real influence on the next group choice."
        ),
        FieldPrompt(
            id = "env_reverse",
            observeTask = "Scan the space around you for wear, position, or temperature clues.",
            thinkTask = "Reconstruct the last 2 actions someone took in this room before you arrived.",
            predictTask = "Predict the exact temperature or time before checking any app."
        ),
        FieldPrompt(
            id = "impulse_cold_read",
            observeTask = "Treat yourself like a suspect: why did your hand reach for the phone just now?",
            thinkTask = "Separate the stated excuse from the real emotional incentive.",
            predictTask = "Predict whether you'll feel sharper or more drained 10 minutes from now."
        )
    )

    fun forSession(seed: Int): FieldPrompt {
        val index = ((seed % all.size) + all.size) % all.size
        return all[index]
    }
}
