package com.sys32.jim

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** A workout in progress, saved so it survives rotation and the app being closed. */
data class Session(
    val plan: List<Exercise>,
    val started: Long,
    val index: Int = 0,
    val sets: List<LoggedSet> = emptyList(),
    val restEndsAt: Long = 0L,
)

/** Local persistence. Keys and the log format match earlier versions. */
class TrainingStore(context: Context) {
    private val prefs = context.getSharedPreferences("jim_training", Context.MODE_PRIVATE)

    var theme: String
        get() = prefs.getString("theme", "lime") ?: "lime"
        set(v) = prefs.edit().putString("theme", v).apply()
    var mode: String
        get() = prefs.getString("mode", "GYM") ?: "GYM"
        set(v) = prefs.edit().putString("mode", v).apply()
    var goal: String
        get() = prefs.getString("goal", "Hypertrophy") ?: "Hypertrophy"
        set(v) = prefs.edit().putString("goal", v).apply()
    var level: String
        get() = prefs.getString("level", "Beginner") ?: "Beginner"
        set(v) = prefs.edit().putString("level", v).apply()
    var days: Int
        get() = prefs.getInt("days", 4)
        set(v) = prefs.edit().putInt("days", v).apply()
    var duration: Int
        get() = prefs.getInt("duration", 45)
        set(v) = prefs.edit().putInt("duration", v).apply()

    fun savePlan(plan: List<Exercise>) {
        prefs.edit().putString("plan", encodePlan(plan)).apply()
    }

    fun loadPlan(): List<Exercise> = decodePlan(prefs.getString("plan", "").orEmpty())

    // "id:sets:reps" per entry; older versions stored the id alone.
    private fun encodePlan(plan: List<Exercise>) = plan.joinToString(",") { "${it.id}:${it.sets}:${it.reps}" }

    private fun decodePlan(text: String): List<Exercise> = text.split(",").mapNotNull { entry ->
        val parts = entry.split(":")
        TrainingData.catalog.firstOrNull { it.id == parts[0] }?.let {
            it.copy(sets = parts.getOrNull(1)?.toIntOrNull() ?: it.sets, reps = parts.getOrNull(2) ?: it.reps)
        }
    }

    fun saveSession(session: Session?) {
        if (session == null) {
            prefs.edit().remove("session").apply()
            return
        }
        val json = JSONObject()
            .put("plan", encodePlan(session.plan))
            .put("started", session.started)
            .put("index", session.index)
            .put("sets", encodeSets(session.sets))
            .put("restEndsAt", session.restEndsAt)
        prefs.edit().putString("session", json.toString()).apply()
    }

    fun loadSession(): Session? = runCatching {
        val o = JSONObject(prefs.getString("session", null)!!)
        val plan = decodePlan(o.getString("plan"))
        Session(
            plan = plan,
            started = o.getLong("started"),
            index = o.getInt("index").coerceIn(0, plan.lastIndex),
            sets = decodeSets(o.getJSONArray("sets")),
            restEndsAt = o.getLong("restEndsAt"),
        )
    }.getOrNull()

    fun saveLogs(logs: List<WorkoutLog>) {
        val array = JSONArray()
        logs.forEach {
            array.put(
                JSONObject().put("date", it.date).put("title", it.title)
                    .put("duration", it.duration).put("sets", encodeSets(it.sets)),
            )
        }
        prefs.edit().putString("logs", array.toString()).apply()
    }

    fun loadLogs(): List<WorkoutLog> = runCatching {
        val array = JSONArray(prefs.getString("logs", "[]"))
        (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            WorkoutLog(o.getLong("date"), o.getString("title"), o.getInt("duration"), decodeSets(o.getJSONArray("sets")))
        }.sortedByDescending { it.date }
    }.getOrDefault(emptyList())

    private fun encodeSets(sets: List<LoggedSet>): JSONArray {
        val array = JSONArray()
        sets.forEach {
            array.put(
                JSONObject().put("id", it.exerciseId).put("name", it.exerciseName)
                    .put("set", it.set).put("reps", it.reps).put("weight", it.weight),
            )
        }
        return array
    }

    private fun decodeSets(array: JSONArray) = (0 until array.length()).map { i ->
        val o = array.getJSONObject(i)
        LoggedSet(o.getString("id"), o.getString("name"), o.getInt("set"), o.getInt("reps"), o.getDouble("weight"))
    }
}
