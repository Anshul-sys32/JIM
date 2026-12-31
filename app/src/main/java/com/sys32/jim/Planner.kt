package com.sys32.jim

import kotlin.random.Random

/** Pure training logic: no Android dependencies, so it is unit tested. */
object Planner {
    val groups: Map<String, Set<String>> = linkedMapOf(
        "Chest" to setOf("Chest"),
        "Back" to setOf("Back"),
        "Shoulders" to setOf("Shoulders"),
        "Arms" to setOf("Biceps", "Triceps", "Forearms"),
        "Legs" to setOf("Quads", "Hamstrings", "Glutes", "Calves"),
        "Core" to setOf("Core"),
    )

    private fun suits(exercise: Exercise, mode: String, level: String) =
        mode in exercise.modes && !(exercise.advanced && level == "Beginner")

    fun available(mode: String, group: String, level: String): List<Exercise> =
        TrainingData.catalog.filter { suits(it, mode, level) && it.muscle in groups[group].orEmpty() }

    /** Alternates muscles, so a "Legs" slot is not spent on calves twice in a row. */
    private fun spread(exercises: List<Exercise>, random: Random): List<Exercise> =
        exercises.shuffled(random).groupBy { it.muscle }.values
            .flatMap { sameMuscle -> sameMuscle.mapIndexed { turn, exercise -> turn to exercise } }
            .sortedBy { it.first }
            .map { it.second }

    fun exerciseCount(minutes: Int): Int = when {
        minutes <= 30 -> 4
        minutes <= 45 -> 6
        else -> 8
    }

    /** Applies the sets and rep range that suit a goal and experience level. */
    fun prescribe(exercise: Exercise, goal: String, level: String): Exercise {
        val sets = (if (goal == "Strength") 4 else 3) + (if (level == "Advanced") 1 else 0)
        val reps = when {
            exercise.timed -> exercise.reps
            goal == "Strength" -> "4–6"
            goal == "Endurance" -> "12–20"
            else -> "8–12"
        }
        return exercise.copy(sets = sets, reps = reps)
    }

    /**
     * Builds a routine that rotates through the chosen body groups, so one group
     * cannot crowd out the others. No groups selected means full body.
     */
    fun plan(
        mode: String,
        goal: String,
        level: String,
        targets: Set<String>,
        minutes: Int,
        random: Random = Random.Default,
    ): List<Exercise> {
        val wanted = groups.keys.filter { targets.isEmpty() || it in targets }
        val queues = wanted.shuffled(random)
            .map { ArrayDeque(spread(available(mode, it, level), random)) }
            .filter { it.isNotEmpty() }
        val count = exerciseCount(minutes)
        val chosen = mutableListOf<Exercise>()
        while (chosen.size < count && queues.any { it.isNotEmpty() }) {
            for (queue in queues) {
                if (chosen.size < count) queue.removeFirstOrNull()?.let { chosen += it }
            }
        }
        // Multi-joint lifts first, while the athlete is fresh.
        return chosen.sortedBy { if ("Isolation" in it.detail || "Stability" in it.detail) 1 else 0 }
            .map { prescribe(it, goal, level) }
    }

    /** A different movement for the same muscle, else the same body group. */
    fun alternative(current: Exercise, plan: List<Exercise>, mode: String, level: String, random: Random = Random.Default): Exercise? {
        val used = plan.map { it.id }.toSet()
        val pool = TrainingData.catalog.filter { suits(it, mode, level) && it.id !in used }
        val group = groups.values.firstOrNull { current.muscle in it }.orEmpty()
        val match = pool.filter { it.muscle == current.muscle }.ifEmpty { pool.filter { it.muscle in group } }
        val pick = match.randomOrNull(random) ?: return null
        val reps = when {
            pick.timed -> pick.reps
            current.timed -> "8–12"
            else -> current.reps
        }
        return pick.copy(sets = current.sets, reps = reps)
    }

    data class Target(val reps: Int, val weight: Double)

    /**
     * Conservative double progression from the last session: add a rep until every
     * set reaches the top of the range, then add 2.5 kg and restart at the bottom.
     * [logs] must be newest first.
     */
    fun suggest(exercise: Exercise, logs: List<WorkoutLog>): Target {
        val range = exercise.repRange
        val last = logs.firstNotNullOfOrNull { log ->
            log.sets.filter { it.exerciseId == exercise.id }.ifEmpty { null }
        } ?: return Target(range.first, 0.0)
        val weight = last.maxOf { it.weight }
        val worst = last.filter { it.weight == weight }.minOf { it.reps }
        val step = if (exercise.timed) 5 else 1
        return when {
            worst >= range.last && weight > 0 -> Target(range.first, weight + 2.5)
            else -> Target((worst + step).coerceIn(range.first, range.last), weight)
        }
    }

    fun setsPerGroup(logs: List<WorkoutLog>): Map<String, Int> {
        val muscleById = TrainingData.catalog.associate { it.id to it.muscle }
        val muscles = logs.flatMap { it.sets }.mapNotNull { muscleById[it.exerciseId] }
        return groups.mapValues { (_, members) -> muscles.count { it in members } }
    }
}
