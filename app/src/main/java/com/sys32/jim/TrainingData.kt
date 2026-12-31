package com.sys32.jim

data class Exercise(
    val id: String, val name: String, val muscle: String, val detail: String,
    val equipment: String, val modes: Set<String>, val instructions: String,
    val cues: String, val mistakes: String, val sets: Int = 3, val reps: String = "8–12", val timed: Boolean = false,
    /** Needs prior strength or skill; left out of beginner workouts. */
    val advanced: Boolean = false,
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
        Exercise("deadbug","Dead Bug","Core","Anti-extension • Stability","Bodyweight",setOf("GYM","HOME","CALISTHENICS"),"On your back, slowly extend opposite arm and leg while keeping lower back gently grounded.","Move slowly and exhale as limbs extend.","Rushing, back arching, excessive range."),
        Exercise("pushup_wide","Wide Push-up","Chest","Compound • Horizontal push","Bodyweight",setOf("GYM","HOME","CALISTHENICS"),"Set hands wider than shoulders, lower your chest, then press up.","Keep a straight line; elbows track over wrists.","Sagging hips, hands so wide the shoulders hurt."),
        Exercise("pushup_close","Close-grip Push-up","Triceps","Compound • Horizontal push","Bodyweight",setOf("GYM","HOME","CALISTHENICS"),"Place hands close under your chest, lower with control and press up.","Keep elbows near your ribs.","Flaring elbows, sagging hips."),
        Exercise("pushup_incline","Incline Push-up","Chest","Compound • Easier push-up","Sturdy bench or step",setOf("GYM","HOME","CALISTHENICS"),"With hands on a raised surface, lower your chest to the edge and press away.","A higher surface makes it easier.","Unstable support, hips dropping."),
        Exercise("pushup_decline","Decline Push-up","Chest","Compound • Feet elevated","Bench or step",setOf("GYM","HOME","CALISTHENICS"),"With feet raised and hands on the floor, lower your chest and press up.","Brace hard to stop your back arching.","Dropping the head, sagging hips."),
        Exercise("pushup_side","Side-to-side Push-up","Chest","Compound • Unilateral bias","Bodyweight",setOf("GYM","HOME","CALISTHENICS"),"Lower toward one hand, press up, then alternate sides.","Move slowly and keep hips square.","Twisting, collapsing onto one shoulder.", advanced = true),
        Exercise("pushup_hand","Handstand Push-up","Shoulders","Compound • Vertical push","Wall",setOf("GYM","HOME","CALISTHENICS"),"From a wall handstand, lower your head gently toward the floor and press up.","Only try once you can hold a wall handstand.","Dropping onto the head, arching the back.", advanced = true),
        Exercise("db_bench","Dumbbell Bench Press","Chest","Compound • Horizontal push","Dumbbells, bench",setOf("GYM","HOME"),"Press the dumbbells from chest level until arms are extended.","Wrists stacked over elbows.","Bouncing, uneven pressing."),
        Exercise("db_floor","Dumbbell Floor Press","Chest","Compound • Horizontal push","Dumbbells",setOf("GYM","HOME"),"Lying on the floor, press up and lower until upper arms touch down.","Pause softly on the floor.","Slamming elbows down."),
        Exercise("decline_bench","Decline Bench Press","Chest","Compound • Lower chest","Barbell, decline bench",setOf("GYM"),"Lower the bar to the lower chest and press up.","Secure your legs and use a spotter.","Bouncing the bar, lifting alone when heavy."),
        Exercise("incline_bar","Incline Barbell Press","Chest","Compound • Upper chest","Barbell, incline bench",setOf("GYM"),"Lower the bar to the upper chest and press up.","Keep shoulder blades set.","Flared elbows, excessive arch."),
        Exercise("db_fly","Dumbbell Fly","Chest","Isolation • Chest stretch","Dumbbells, bench",setOf("GYM","HOME"),"Open your arms in a wide arc, then bring them together.","Keep a soft bend in the elbows.","Going too deep, turning it into a press."),
        Exercise("crossover","Cable Crossover","Chest","Isolation • Cable","Cable machine",setOf("GYM"),"Bring both handles together in front of you in an arc.","Squeeze the chest, return slowly.","Leaning on momentum."),
        Exercise("dips","Parallel Bar Dips","Triceps","Compound • Vertical push","Dip bars",setOf("GYM","CALISTHENICS"),"Lower until elbows are about 90 degrees, then press up.","Keep shoulders down.","Dropping too deep, shrugging.", advanced = true),
        Exercise("bench_dips","Bench Dips","Triceps","Compound • Bodyweight","Bench or sturdy chair",setOf("GYM","HOME","CALISTHENICS"),"With hands on the bench behind you, bend elbows and press up.","Stay close to the bench.","Sinking past a comfortable shoulder depth."),
        Exercise("deadlift","Barbell Deadlift","Back","Compound • Hip hinge","Barbell",setOf("GYM"),"Grip the bar over mid-foot and stand by pushing the floor away.","Brace and keep the bar close.","Rounding the back, jerking the bar.", advanced = true),
        Exercise("bb_row","Barbell Row","Back","Compound • Horizontal pull","Barbell",setOf("GYM"),"Hinge forward and pull the bar to your lower ribs.","Hold the torso still.","Heaving, rounding the back."),
        Exercise("db_row","Bent-over Dumbbell Row","Back","Compound • Horizontal pull","Dumbbells",setOf("GYM","HOME"),"Hinge forward and row both dumbbells toward your hips.","Flat back, elbows back.","Shrugging, using momentum."),
        Exercise("cable_row","Seated Cable Row","Back","Compound • Horizontal pull","Cable machine",setOf("GYM"),"Pull the handle to your stomach and return slowly.","Sit tall, draw shoulder blades together.","Swinging the torso."),
        Exercise("inv_row","Inverted Row","Back","Compound • Horizontal pull","Low bar",setOf("GYM","CALISTHENICS"),"Hang under a low bar and pull your chest to it.","Body straight from head to heels.","Sagging hips, unsecured bar."),
        Exercise("tbar","T-bar Row","Back","Compound • Horizontal pull","T-bar or landmine",setOf("GYM"),"Hinge and row the handle toward your chest.","Keep the spine neutral.","Jerking the weight."),
        Exercise("straight_pull","Straight-arm Pulldown","Back","Isolation • Lats","Cable machine",setOf("GYM"),"With arms nearly straight, sweep the bar down to your thighs.","Move from the shoulders.","Bending elbows into a press."),
        Exercise("superman","Superman","Back","Stability • Lower back","Bodyweight",setOf("GYM","HOME","CALISTHENICS"),"Lying face down, lift arms and legs slightly, pause and lower.","Lengthen rather than lift high.","Cranking the neck or back."),
        Exercise("hyper","Back Extension","Back","Isolation • Lower back","Extension bench",setOf("GYM"),"Hinge down at the hips, then raise until your body is straight.","Stop at a straight line.","Over-arching at the top."),
        Exercise("db_press","Dumbbell Shoulder Press","Shoulders","Compound • Vertical push","Dumbbells",setOf("GYM","HOME"),"Press the dumbbells from shoulder height to overhead.","Ribs down, glutes tight.","Arching the lower back."),
        Exercise("arnold","Arnold Press","Shoulders","Compound • Rotating press","Dumbbells",setOf("GYM","HOME"),"Start palms facing you and rotate outward as you press.","Rotate smoothly.","Using too much weight."),
        Exercise("front_raise","Front Raise","Shoulders","Isolation • Front delts","Dumbbells",setOf("GYM","HOME"),"Raise the dumbbells forward to shoulder height and lower slowly.","Keep the torso still.","Swinging."),
        Exercise("rear_fly","Reverse Fly","Shoulders","Isolation • Rear delts","Dumbbells",setOf("GYM","HOME"),"Hinged forward, raise arms out to the sides.","Light weight, lead with elbows.","Shrugging, jerking."),
        Exercise("shrug","Dumbbell Shrug","Shoulders","Isolation • Upper traps","Dumbbells",setOf("GYM","HOME"),"Lift shoulders straight up, pause and lower.","Arms stay long.","Rolling the shoulders."),
        Exercise("bb_curl","Barbell Curl","Biceps","Isolation • Elbow flexion","Barbell",setOf("GYM"),"Curl the bar up without moving your upper arms.","Elbows by your sides.","Leaning back."),
        Exercise("hammer","Hammer Curl","Biceps","Isolation • Neutral grip","Dumbbells",setOf("GYM","HOME"),"Curl with palms facing each other.","Lower under control.","Swinging."),
        Exercise("incline_curl","Incline Curl","Biceps","Isolation • Long head","Dumbbells, incline bench",setOf("GYM"),"Lying back on an incline, curl from a full hang.","Keep shoulders back.","Elbows drifting forward."),
        Exercise("preacher","Preacher Curl","Biceps","Isolation • Supported","Preacher bench",setOf("GYM"),"With upper arms on the pad, curl up and lower slowly.","Control the bottom.","Snapping the elbows straight."),
        Exercise("conc_curl","Concentration Curl","Biceps","Isolation • Unilateral","Dumbbell",setOf("GYM","HOME"),"Seated, brace your elbow on your thigh and curl.","Move only the forearm.","Twisting the torso."),
        Exercise("pushdown","Triceps Pushdown","Triceps","Isolation • Cable","Cable machine",setOf("GYM"),"Push the bar down until arms are straight.","Elbows pinned.","Leaning over the weight."),
        Exercise("skull","Skull Crusher","Triceps","Isolation • Elbow extension","EZ bar, bench",setOf("GYM"),"Lower the bar toward your forehead and extend.","Start light; upper arms still.","Flaring elbows, losing grip control."),
        Exercise("close_bench","Close-grip Bench Press","Triceps","Compound • Horizontal push","Barbell, bench",setOf("GYM"),"Press with hands about shoulder width.","Elbows close to the body.","Gripping so narrow that wrists hurt."),
        Exercise("kickback","Triceps Kickback","Triceps","Isolation • Elbow extension","Dumbbell",setOf("GYM","HOME"),"Hinged forward, straighten your arm behind you.","Upper arm stays level.","Swinging the weight."),
        Exercise("wrist_curl","Wrist Curl","Forearms","Isolation • Wrist flexion","Barbell",setOf("GYM"),"Forearms on thighs, curl the wrists up and lower.","Use a light load.","Lifting the forearms."),
        Exercise("rev_curl","Reverse Curl","Forearms","Isolation • Overhand grip","Barbell",setOf("GYM"),"Curl with palms facing down.","Wrists straight.","Swinging."),
        Exercise("bw_squat","Bodyweight Squat","Quads","Compound • Squat pattern","Bodyweight",setOf("GYM","HOME","CALISTHENICS"),"Sit down and back, then stand through your whole foot.","Knees follow toes.","Heels lifting."),
        Exercise("bb_squat","Barbell Back Squat","Quads","Compound • Squat pattern","Barbell, rack",setOf("GYM"),"With the bar on your upper back, squat and stand.","Brace and use safety pins.","Knees caving, rounding the back."),
        Exercise("front_squat","Front Squat","Quads","Compound • Squat pattern","Barbell, rack",setOf("GYM"),"With the bar on the front of your shoulders, squat and stand.","Keep elbows high.","Elbows dropping.", advanced = true),
        Exercise("split_squat","Split Squat","Quads","Compound • Unilateral","Bodyweight",setOf("GYM","HOME","CALISTHENICS"),"In a split stance, lower the back knee and drive up.","Stay tall.","Front heel lifting."),
        Exercise("db_lunge","Dumbbell Lunge","Quads","Compound • Unilateral","Dumbbells",setOf("GYM","HOME"),"Step forward, lower both knees and push back.","Take a comfortable stride.","Knee collapsing inward."),
        Exercise("walk_lunge","Walking Lunge","Quads","Compound • Unilateral","Bodyweight",setOf("GYM","HOME","CALISTHENICS"),"Step into alternating lunges while moving forward.","Control each landing.","Short, rushed steps."),
        Exercise("step_up","Dumbbell Step-up","Quads","Compound • Unilateral","Dumbbells, bench",setOf("GYM","HOME"),"Step onto the bench and stand fully, then step down.","Push through the top foot.","Using an unstable box."),
        Exercise("leg_ext","Leg Extension","Quads","Isolation • Knee extension","Machine",setOf("GYM"),"Straighten your knees, pause and lower.","Align knees with the pivot.","Kicking the weight."),
        Exercise("leg_curl","Lying Leg Curl","Hamstrings","Isolation • Knee flexion","Machine",setOf("GYM"),"Curl your heels toward your hips.","Hips stay on the pad.","Lifting hips."),
        Exercise("seat_curl","Seated Leg Curl","Hamstrings","Isolation • Knee flexion","Machine",setOf("GYM"),"Pull your heels down and back, then return slowly.","Sit firmly.","Using momentum."),
        Exercise("good_morning","Good Morning","Hamstrings","Compound • Hip hinge","Barbell",setOf("GYM"),"With the bar on your back, hinge at the hips and return.","Start very light.","Rounding the back.", advanced = true),
        Exercise("hip_thrust","Barbell Hip Thrust","Glutes","Compound • Hip extension","Barbell, bench",setOf("GYM"),"Upper back on the bench, drive hips up.","Chin tucked, ribs down.","Arching the lower back."),
        Exercise("single_bridge","Single-leg Glute Bridge","Glutes","Compound • Unilateral","Bodyweight",setOf("GYM","HOME","CALISTHENICS"),"Lift hips using one leg, then lower.","Keep hips level.","Hips tilting."),
        Exercise("glute_kick","Glute Kickback","Glutes","Isolation • Hip extension","Bodyweight",setOf("GYM","HOME","CALISTHENICS"),"On all fours, press one leg back and up.","Keep the back still.","Arching to get higher."),
        Exercise("swing","Kettlebell Swing","Glutes","Compound • Power hinge","Kettlebell",setOf("GYM","HOME"),"Hinge and snap hips forward to float the bell to chest height.","Power comes from the hips.","Squatting or lifting with arms."),
        Exercise("db_calf","Dumbbell Calf Raise","Calves","Isolation • Plantar flexion","Dumbbells",setOf("GYM","HOME"),"Rise onto your toes, pause and lower.","Full range.","Bouncing."),
        Exercise("seat_calf","Seated Calf Raise","Calves","Isolation • Plantar flexion","Machine",setOf("GYM"),"With knees under the pad, raise and lower your heels.","Pause at the top.","Short bouncing reps."),
        Exercise("crunch","Crunch","Core","Isolation • Trunk flexion","Bodyweight",setOf("GYM","HOME","CALISTHENICS"),"Curl your shoulders off the floor and lower.","Exhale as you rise.","Pulling on the neck."),
        Exercise("side_plank","Side Plank","Core","Stability • Lateral","Bodyweight",setOf("GYM","HOME","CALISTHENICS"),"Support on one forearm with hips lifted; hold, then switch.","Straight line head to feet.","Hips dropping.", reps = "20–45", timed = true),
        Exercise("leg_raise","Lying Leg Raise","Core","Isolation • Lower abs","Bodyweight",setOf("GYM","HOME","CALISTHENICS"),"Raise your legs with control and lower without arching.","Bend knees to make it easier.","Lower back lifting."),
        Exercise("hang_raise","Hanging Leg Raise","Core","Compound • Hanging","Pull-up bar",setOf("GYM","HOME","CALISTHENICS"),"Hang and raise your legs without swinging.","Curl the pelvis up.","Kicking and swinging.", advanced = true),
        Exercise("russian","Russian Twist","Core","Isolation • Rotation","Bodyweight",setOf("GYM","HOME","CALISTHENICS"),"Seated and leaning back, rotate side to side.","Turn the ribs, not just hands.","Rounding and rushing."),
        Exercise("mountain","Mountain Climber","Core","Compound • Conditioning","Bodyweight",setOf("GYM","HOME","CALISTHENICS"),"From a push-up position, drive knees forward alternately.","Shoulders over hands.","Bouncing hips."),
        Exercise("bird_dog","Bird Dog","Core","Stability • Balance","Bodyweight",setOf("GYM","HOME","CALISTHENICS"),"On all fours, extend opposite arm and leg, then switch.","Hips stay level.","Rotating or arching."),
        Exercise("burpee","Burpee","Quads","Compound • Conditioning","Bodyweight",setOf("GYM","HOME","CALISTHENICS"),"Squat, step or jump to a plank, return and stand up.","Step back to reduce impact.","Landing stiffly, sagging in the plank.")
    )
}
