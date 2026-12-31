package com.sys32.jim

data class Exercise(
    val id: String, val name: String, val muscle: String, val detail: String,
    val equipment: String, val modes: Set<String>, val instructions: String,
    val cues: String, val mistakes: String, val sets: Int = 3, val reps: String = "8–12", val timed: Boolean = false
) {
    /** Target rep (or seconds) range parsed from [reps]. */
    val repRange: IntRange
        get() {
            val numbers = Regex("\\d+").findAll(reps).map { it.value.toInt() }.toList()
            return (numbers.firstOrNull() ?: 8)..(numbers.lastOrNull() ?: 12)
        }
}

data class LoggedSet(val exerciseId: String, val exerciseName: String, val set: Int, val reps: Int, val weight: Double)
data class WorkoutLog(val date: Long, val title: String, val duration: Int, val sets: List<LoggedSet>) {
    val volume: Double get() = sets.sumOf { it.reps * it.weight }
}

object TrainingData {
    val muscles = listOf("Chest", "Back", "Shoulders", "Biceps", "Triceps", "Forearms", "Quads", "Hamstrings", "Glutes", "Calves", "Core")
    val catalog = listOf(
        Exercise("bench","Barbell Bench Press","Chest","Compound • Horizontal push","Barbell, bench",setOf("GYM"),"Lower the bar under control to mid-chest, then press up without bouncing.","Keep shoulder blades gently retracted; wrists stacked over elbows.","Bouncing the bar, flared elbows, lifting hips."),
        Exercise("pushup","Push-up","Chest","Compound • Horizontal push","Bodyweight",setOf("HOME","CALISTHENICS","GYM"),"Keep a straight line from head to heels. Lower chest between hands and press away.","Brace your core; elbows travel diagonally, not straight sideways.","Sagging hips, half reps, craning the neck."),
        Exercise("incline_db","Incline Dumbbell Press","Chest","Upper chest • Compound","Dumbbells, incline bench",setOf("GYM"),"Press dumbbells from upper chest level while keeping forearms vertical.","Use a modest incline and controlled range.","Excessive arch, clanking dumbbells, bouncing."),
        Exercise("pullup","Pull-up","Back","Lats • Vertical pull","Pull-up bar",setOf("GYM","HOME","CALISTHENICS"),"Hang with control, pull elbows toward ribs, then lower to a full comfortable hang.","Avoid swinging; initiate by drawing shoulder blades down.","Kipping unintentionally, shrugging, partial range."),
        Exercise("row","One-arm Dumbbell Row","Back","Lats • Horizontal pull","Dumbbell, bench",setOf("GYM","HOME"),"Hinge with a stable torso and pull the dumbbell toward your hip.","Keep torso quiet and shoulder away from ear.","Twisting to lift, shrugging, jerking."),
        Exercise("latpulldown","Lat Pulldown","Back","Lats • Vertical pull","Cable machine",setOf("GYM"),"Pull the bar toward upper chest with a slight lean; return slowly.","Drive elbows down; don't pull behind the neck.","Excessive swinging, pulling behind neck."),
        Exercise("ohp","Overhead Press","Shoulders","Front delts • Compound","Barbell or dumbbells",setOf("GYM","HOME"),"Press overhead while keeping ribs stacked over pelvis.","Squeeze glutes and move head through naturally.","Overarching lower back, bouncing knees."),
        Exercise("lateral","Dumbbell Lateral Raise","Shoulders","Lateral delts • Isolation","Dumbbells",setOf("GYM","HOME"),"Raise arms out to the sides to around shoulder height, then lower slowly.","Lead with elbows; use a load you can control.","Swinging, shrugging, raising too high."),
        Exercise("facepull","Cable Face Pull","Shoulders","Rear delts • Upper back","Cable, rope",setOf("GYM"),"Pull rope toward forehead while separating the ends.","Keep shoulders down and elbows high but comfortable.","Leaning back, turning it into a row."),
        Exercise("curl","Dumbbell Curl","Biceps","Elbow flexion • Isolation","Dumbbells",setOf("GYM","HOME"),"Curl without moving upper arms, then lower under control.","Keep wrists neutral and elbows near sides.","Swinging torso, moving elbows forward."),
        Exercise("chinup","Chin-up","Biceps","Biceps + lats • Compound","Pull-up bar",setOf("GYM","HOME","CALISTHENICS"),"Use a supinated grip, pull chin over bar and lower steadily.","Avoid momentum; scale with assistance if needed.","Kipping, neck reaching, uncontrolled drops."),
        Exercise("triceps","Overhead Triceps Extension","Triceps","Long head • Isolation","Dumbbell",setOf("GYM","HOME"),"Bend elbows to lower weight behind head, then extend.","Keep upper arms mostly still.","Flaring elbows excessively, arching back."),
        Exercise("squat","Goblet Squat","Quads","Squat pattern • Compound","Dumbbell or kettlebell",setOf("GYM","HOME"),"Sit between hips with whole foot grounded; stand by driving the floor away.","Brace before descent; knees track with toes.","Heels lifting, collapsing knees, rushing depth."),
        Exercise("legpress","Leg Press","Quads","Squat pattern • Compound","Leg press machine",setOf("GYM"),"Lower platform until thighs reach a comfortable depth, then press without locking hard.","Keep pelvis supported and feet planted.","Pelvis rolling off pad, knees collapsing, hard lockout."),
        Exercise("rdl","Romanian Deadlift","Hamstrings","Hip hinge • Compound","Barbell or dumbbells",setOf("GYM","HOME"),"Push hips back with soft knees, lower along legs, then stand by driving hips forward.","Maintain a neutral spine; stop when hamstrings limit range.","Squatting the movement, rounding back, reaching too low."),
        Exercise("bridge","Glute Bridge","Glutes","Hip extension • Compound","Bodyweight",setOf("GYM","HOME","CALISTHENICS"),"Drive through feet and lift hips until torso and thighs align; lower slowly.","Finish with glutes, not lower-back arch.","Overarching, pushing through toes only."),
        Exercise("calf","Standing Calf Raise","Calves","Plantar flexion • Isolation","Step or machine",setOf("GYM","HOME"),"Rise onto balls of feet, pause, then lower through a comfortable stretch.","Use full controlled range and avoid bouncing.","Bouncing, partial reps."),
        Exercise("plank","Forearm Plank","Core","Anti-extension • Stability","Bodyweight",setOf("GYM","HOME","CALISTHENICS"),"Support on forearms and toes with a straight body line; breathe steadily.","Brace as if preparing for a gentle tap.","Sagging hips, holding breath, piking.", reps = "20–45", timed = true),
        Exercise("deadbug","Dead Bug","Core","Anti-extension • Stability","Bodyweight",setOf("GYM","HOME","CALISTHENICS"),"On your back, slowly extend opposite arm and leg while keeping lower back gently grounded.","Move slowly and exhale as limbs extend.","Rushing, back arching, excessive range.")
    )
}
