package com.sys32.jim

/** A selectable muscle of the 3D body; [key] matches the mesh name in body.bin. */
data class Muscle(val key: String, val name: String, val role: String, val exerciseIds: List<String>) {
    val exercises: List<Exercise>
        get() = exerciseIds.mapNotNull { id -> TrainingData.catalog.firstOrNull { it.id == id } }
}

object Anatomy {
    private fun muscle(key: String, name: String, role: String, exercises: String) =
        Muscle(key, name, role, exercises.split(" "))

    val muscles = listOf(
        muscle("pec_upper", "Upper chest", "Pectoralis major, clavicular part. Raises and draws the arm across.", "incline_bar incline_db pushup_decline"),
        muscle("pec_mid", "Middle chest", "Pectoralis major, sternal part. Brings the arms together.", "bench db_bench pushup pushup_wide db_fly crossover"),
        muscle("pec_lower", "Lower chest", "Pectoralis major, abdominal part. Presses down and forward.", "decline_bench dips pushup_incline crossover"),
        muscle("delt_front", "Front deltoid", "Lifts the arm forward.", "ohp db_press arnold front_raise pushup_hand"),
        muscle("delt_side", "Side deltoid", "Lifts the arm out to the side.", "lateral db_press ohp arnold"),
        muscle("delt_rear", "Rear deltoid", "Draws the arm back.", "rear_fly facepull cable_row"),
        muscle("trap_upper", "Upper trapezius", "Shrugs and supports the shoulders.", "shrug deadlift facepull"),
        muscle("trap_middle", "Middle trapezius", "Pulls the shoulder blades together.", "cable_row facepull rear_fly bb_row"),
        muscle("trap_lower", "Lower trapezius", "Pulls the shoulder blades down.", "pullup facepull inv_row"),
        muscle("lats", "Latissimus dorsi", "Pulls the arm down and back.", "pullup latpulldown chinup row straight_pull bb_row"),
        muscle("teres_major", "Teres major", "Helps the lats pull the arm down.", "pullup latpulldown row straight_pull"),
        muscle("infraspinatus", "Infraspinatus", "Rotator cuff: turns the arm outward.", "facepull rear_fly"),
        muscle("rhomboid", "Rhomboids", "Under the trapezius. Retracts the shoulder blades.", "cable_row inv_row db_row tbar"),
        muscle("erector", "Spinal erectors", "Keep the back straight and extend it.", "deadlift hyper superman good_morning"),
        muscle("serratus", "Serratus anterior", "Holds the shoulder blade against the ribs.", "pushup ohp pushup_hand"),
        muscle("abs", "Abdominals", "Rectus abdominis. Curls the trunk and resists arching.", "crunch leg_raise hang_raise plank deadbug"),
        muscle("obliques", "Obliques", "Rotate the trunk and resist side bending.", "russian side_plank mountain bird_dog"),
        muscle("neck", "Sternocleidomastoid", "Turns and tilts the head. It gets light work from bracing exercises.", "deadbug crunch"),
        muscle("biceps_long", "Biceps, long head", "Bends the elbow and turns the palm up.", "incline_curl chinup curl bb_curl"),
        muscle("biceps_short", "Biceps, short head", "Bends the elbow and turns the palm up.", "preacher conc_curl chinup bb_curl"),
        muscle("brachialis", "Brachialis", "The main elbow bender, under the biceps.", "hammer rev_curl preacher"),
        muscle("triceps_long", "Triceps, long head", "Straightens the elbow and helps draw the arm back.", "triceps skull close_bench pushup_close"),
        muscle("triceps_lateral", "Triceps, lateral head", "Straightens the elbow.", "pushdown dips close_bench kickback"),
        muscle("triceps_medial", "Triceps, medial head", "Straightens the elbow in every arm position.", "pushdown pushup_close bench_dips kickback"),
        muscle("brachioradialis", "Brachioradialis", "Bends the elbow with a neutral grip.", "hammer rev_curl"),
        muscle("wrist_flexor", "Wrist flexors", "Bend the wrist and support grip.", "wrist_curl deadlift pullup"),
        muscle("wrist_extensor", "Wrist extensors", "Straighten the wrist and fingers.", "rev_curl hammer"),
        muscle("glute_max", "Gluteus maximus", "Drives the hips forward.", "hip_thrust bridge single_bridge rdl glute_kick swing"),
        muscle("glute_med", "Gluteus medius", "Keeps the pelvis level on one leg.", "single_bridge split_squat step_up"),
        muscle("tfl", "Tensor fasciae latae", "Helps lift and steady the hip.", "walk_lunge step_up side_plank"),
        muscle("sartorius", "Sartorius", "Crosses hip and knee; helps turn the leg out.", "db_lunge split_squat walk_lunge"),
        muscle("rectus_femoris", "Rectus femoris", "Quadriceps: straightens the knee and lifts the hip.", "leg_ext squat front_squat leg_raise"),
        muscle("vastus_lateral", "Vastus lateralis", "Outer quadriceps. Straightens the knee.", "legpress bb_squat squat leg_ext"),
        muscle("vastus_medial", "Vastus medialis", "Inner quadriceps. Straightens the knee.", "leg_ext split_squat bw_squat step_up"),
        muscle("adductor_long", "Adductor longus", "Draws the thigh inward.", "split_squat db_lunge squat"),
        muscle("adductor_magnus", "Adductor magnus", "Draws the thigh inward and extends the hip.", "bb_squat deadlift rdl"),
        muscle("gracilis", "Gracilis", "Draws the leg inward and helps bend the knee.", "split_squat walk_lunge leg_curl"),
        muscle("biceps_femoris", "Biceps femoris", "Outer hamstring. Bends the knee and extends the hip.", "leg_curl rdl seat_curl good_morning"),
        muscle("semitendinosus", "Semitendinosus", "Inner hamstring. Bends the knee and extends the hip.", "seat_curl leg_curl rdl"),
        muscle("semimembranosus", "Semimembranosus", "Inner hamstring, under the semitendinosus.", "rdl seat_curl good_morning"),
        muscle("gastroc_medial", "Calf, inner head", "Gastrocnemius. Points the foot, strongest with a straight knee.", "calf db_calf"),
        muscle("gastroc_lateral", "Calf, outer head", "Gastrocnemius. Points the foot, strongest with a straight knee.", "calf db_calf"),
        muscle("soleus", "Soleus", "Deep calf. Works most with a bent knee.", "seat_calf calf"),
        muscle("tibialis", "Tibialis anterior", "Lifts the foot. Lunges and squats work it as a stabiliser.", "walk_lunge bw_squat"),
        muscle("fibularis", "Fibularis longus", "Steadies the ankle.", "calf split_squat"),
    )

    fun find(key: String) = muscles.firstOrNull { it.key == key }
}
