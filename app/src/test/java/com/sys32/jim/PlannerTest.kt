package com.sys32.jim

import java.io.File
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlannerTest {
    private fun plan(targets: Set<String>, minutes: Int = 45, mode: String = "GYM") =
        Planner.plan(mode, "Hypertrophy", "Beginner", targets, minutes, Random(1))

    private fun exercise(id: String) = TrainingData.catalog.first { it.id == id }

    private fun log(id: String, vararg sets: Pair<Int, Double>) =
        WorkoutLog(1L, "t", 1, sets.mapIndexed { i, (reps, weight) -> LoggedSet(id, id, i + 1, reps, weight) })

    @Test fun armsAndLegsProduceExercises() {
        assertTrue(plan(setOf("Arms")).isNotEmpty())
        assertTrue(plan(setOf("Legs")).isNotEmpty())
    }

    @Test fun fullBodyCoversEveryGroup() {
        val muscles = plan(emptySet()).map { it.muscle }.toSet()
        Planner.groups.values.forEach { group -> assertTrue(muscles.any { it in group }) }
    }

    @Test fun lengthSetsExerciseCount() {
        assertEquals(4, plan(emptySet(), 30).size)
        assertEquals(8, plan(emptySet(), 60).size)
    }

    @Test fun plankStaysTimed() {
        assertEquals("20–45", Planner.prescribe(exercise("plank"), "Strength", "Beginner").reps)
    }

    @Test fun suggestsMoreWeightAtTopOfRange() {
        val target = Planner.suggest(exercise("bench"), listOf(log("bench", 12 to 40.0, 12 to 40.0)))
        assertEquals(Planner.Target(8, 42.5), target)
    }

    @Test fun suggestsOneMoreRepBelowTop() {
        val target = Planner.suggest(exercise("bench"), listOf(log("bench", 10 to 40.0, 9 to 40.0)))
        assertEquals(Planner.Target(10, 40.0), target)
    }

    @Test fun startsAtBottomOfRangeWithoutHistory() {
        assertEquals(Planner.Target(8, 0.0), Planner.suggest(exercise("bench"), emptyList()))
    }

    @Test fun everyExerciseHasExactlyOneAnimation() {
        val mapped = File("exercise-media.txt").readLines().map { it.substringBefore('|') }
        assertEquals(TrainingData.catalog.map { it.id }.sorted(), mapped.sorted())
    }

    @Test fun beginnersGetNoAdvancedMovements() {
        repeat(50) { seed ->
            val plan = Planner.plan("CALISTHENICS", "Strength", "Beginner", emptySet(), 60, Random(seed))
            assertTrue(plan.none { it.advanced })
        }
    }

    @Test fun bodyModelAndMuscleListMatch() {
        val bytes = File("src/main/assets/body/body.bin").readBytes()
        val length = (0..3).sumOf { (bytes[it].toInt() and 0xFF) shl (8 * it) }
        val header = String(bytes, 4, length)
        val meshes = Regex("\"key\":\"(\\w+)\"").findAll(header).map { it.groupValues[1] }.toSet()
        assertEquals(meshes - "bone", Anatomy.muscles.map { it.key }.toSet())
    }

    @Test fun everyMuscleExerciseExists() {
        Anatomy.muscles.forEach { assertEquals(it.key, it.exerciseIds.size, it.exercises.size) }
    }
}
