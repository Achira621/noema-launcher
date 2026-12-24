package com.noema.launcher.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class LauncherStore(context: Context) {
    private val prefs = context.getSharedPreferences("noema_launcher_state", Context.MODE_PRIVATE)

    fun load(): LauncherState {
        val tierName = prefs.getString("tier", DifficultyTier.TACTICIAN.name)
        val tier = DifficultyTier.entries.firstOrNull { it.name == tierName }
            ?: DifficultyTier.TACTICIAN

        val ap = prefs.getInt("ap", 12)
        val maxAp = prefs.getInt("max_ap", 12)
        val calibration = prefs.getInt("calibration", 60)
        val streak = prefs.getInt("streak", 0)
        val seed = prefs.getInt("session_seed", 1)
        val fieldCount = prefs.getInt("field_entries_logged", 0)
        val prereqSet = prefs.getStringSet("completed_prereqs", emptySet())?.toSet() ?: emptySet()

        val activeSession = prefs.getString("active_session", null)?.let { raw ->
            runCatching {
                val obj = JSONObject(raw)
                ActiveSession(
                    packageName = obj.getString("pkg"),
                    appLabel = obj.getString("label"),
                    objective = obj.getString("objective"),
                    predictedMinutes = obj.getInt("predicted_min"),
                    startedAtMillis = obj.getLong("started_at")
                )
            }.getOrNull()
        }

        val overrides = mutableMapOf<String, AppCategory>()
        prefs.getString("category_overrides", null)?.let { raw ->
            runCatching {
                val obj = JSONObject(raw)
                obj.keys().forEach { key ->
                    val cat = AppCategory.entries.firstOrNull { it.name == obj.getString(key) }
                    if (cat != null) overrides[key] = cat
                }
            }
        }

        val history = mutableListOf<PredictionLogEntry>()
        prefs.getString("prediction_history", null)?.let { raw ->
            runCatching {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    history.add(
                        PredictionLogEntry(
                            id = obj.getLong("id"),
                            title = obj.getString("title"),
                            phase = obj.getString("phase"),
                            predictedSummary = obj.getString("predicted"),
                            actualSummary = obj.getString("actual"),
                            accuracyPercent = obj.getInt("accuracy"),
                            timestampMillis = obj.getLong("timestamp")
                        )
                    )
                }
            }
        }

        return LauncherState(
            tier = tier,
            actionPoints = ap,
            maxActionPoints = maxAp,
            calibrationScore = calibration,
            streakCount = streak,
            sessionSeed = seed,
            fieldEntriesLogged = fieldCount,
            completedPrereqPackages = prereqSet,
            activeSession = activeSession,
            categoryOverrides = overrides,
            predictionHistory = history
        )
    }

    fun save(state: LauncherState) {
        val editor = prefs.edit()
            .putString("tier", state.tier.name)
            .putInt("ap", state.actionPoints)
            .putInt("max_ap", state.maxActionPoints)
            .putInt("calibration", state.calibrationScore)
            .putInt("streak", state.streakCount)
            .putInt("session_seed", state.sessionSeed)
            .putInt("field_entries_logged", state.fieldEntriesLogged)
            .putStringSet("completed_prereqs", state.completedPrereqPackages)

        if (state.activeSession != null) {
            val s = state.activeSession
            val obj = JSONObject()
                .put("pkg", s.packageName)
                .put("label", s.appLabel)
                .put("objective", s.objective)
                .put("predicted_min", s.predictedMinutes)
                .put("started_at", s.startedAtMillis)
            editor.putString("active_session", obj.toString())
        } else {
            editor.remove("active_session")
        }

        val overrideObj = JSONObject()
        state.categoryOverrides.forEach { (k, v) -> overrideObj.put(k, v.name) }
        editor.putString("category_overrides", overrideObj.toString())

        val historyArr = JSONArray()
        state.predictionHistory.take(40).forEach { entry ->
            historyArr.put(
                JSONObject()
                    .put("id", entry.id)
                    .put("title", entry.title)
                    .put("phase", entry.phase)
                    .put("predicted", entry.predictedSummary)
                    .put("actual", entry.actualSummary)
                    .put("accuracy", entry.accuracyPercent)
                    .put("timestamp", entry.timestampMillis)
            )
        }
        editor.putString("prediction_history", historyArr.toString())
        editor.apply()
    }
}
