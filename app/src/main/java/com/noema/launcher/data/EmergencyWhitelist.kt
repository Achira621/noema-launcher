package com.noema.launcher.data

/**
 * Guarantees critical phone, emergency, and clock apps never incur cognitive friction.
 */
object EmergencyWhitelist {
    private val exactPackages = setOf(
        "com.android.dialer",
        "com.google.android.dialer",
        "com.samsung.android.dialer",
        "com.android.phone",
        "com.android.emergency",
        "com.google.android.apps.safetyhub",
        "com.android.deskclock",
        "com.google.android.deskclock"
    )

    private val keywordMarkers = listOf(
        "dialer",
        "emergency",
        "incallui",
        "deskclock"
    )

    fun isEmergency(packageName: String): Boolean {
        val normalized = packageName.lowercase()
        if (normalized in exactPackages) return true
        return keywordMarkers.any { normalized.contains(it) }
    }

    fun inferDefaultCategory(packageName: String, label: String): AppCategory {
        val pkg = packageName.lowercase()
        val name = label.lowercase()

        if (isEmergency(pkg)) return AppCategory.EMERGENCY

        val distractionKeywords = listOf(
            "instagram", "youtube", "tiktok", "reddit", "twitter", "x.", "facebook",
            "snapchat", "netflix", "twitch", "game", "pinterest", "threads", "discord"
        )
        if (distractionKeywords.any { pkg.contains(it) || name.contains(it) }) {
            return AppCategory.DISTRACTION
        }

        val commsKeywords = listOf(
            "whatsapp", "telegram", "signal", "messages", "mms", "gmail", "mail", "outlook", "slack", "teams", "meet"
        )
        if (commsKeywords.any { pkg.contains(it) || name.contains(it) }) {
            return AppCategory.COMMS
        }

        return AppCategory.UTILITY
    }
}
