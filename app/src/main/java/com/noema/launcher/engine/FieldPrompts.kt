package com.noema.launcher.engine

import com.noema.launcher.data.FieldPrompt

/**
 * Real-world transfer prompts that train the Observe -> Think -> Predict
 * loop away from the screen.
 */
object FieldPrompts {
    val all: List<FieldPrompt> = listOf(
        FieldPrompt(
            id = "env_temp",
            observeTask = "Notice the light, wind, and air around you without checking any app.",
            thinkTask = "Compare it to yesterday at the same hour. What changed most?",
            predictTask = "Predict the exact temperature (°C) before opening Weather."
        ),
        FieldPrompt(
            id = "room_scan",
            observeTask = "Scan the room for 10 seconds and spot 3 details you normally ignore.",
            thinkTask = "Which detail shows the most recent human activity and why?",
            predictTask = "Predict which object in sight you will touch next."
        ),
        FieldPrompt(
            id = "message_timing",
            observeTask = "Recall the last person you messaged and their usual schedule.",
            thinkTask = "What are they likely doing right now?",
            predictTask = "Predict how many minutes until they reply."
        ),
        FieldPrompt(
            id = "time_sense",
            observeTask = "Look away from the screen and listen to ambient sounds.",
            thinkTask = "Anchor yourself using the last known milestone in your day.",
            predictTask = "Predict the current time to the nearest 5 minutes before checking."
        ),
        FieldPrompt(
            id = "friction_audit",
            observeTask = "Notice the exact impulse that made you pick up your phone just now.",
            thinkTask = "Is this solving a real problem or escaping boredom/uncertainty?",
            predictTask = "Predict how you will feel 10 minutes after closing this app."
        )
    )

    fun forSession(seed: Int): FieldPrompt {
        val index = ((seed % all.size) + all.size) % all.size
        return all[index]
    }
}
