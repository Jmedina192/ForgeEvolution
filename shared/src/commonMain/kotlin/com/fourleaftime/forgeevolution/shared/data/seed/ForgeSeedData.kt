package com.fourleaftime.forgeevolution.shared.data.seed

import com.fourleaftime.forgeevolution.shared.data.local.ExerciseEntity
import com.fourleaftime.forgeevolution.shared.data.local.ExerciseMuscleMapEntity
import com.fourleaftime.forgeevolution.shared.model.EquipmentType
import com.fourleaftime.forgeevolution.shared.model.MovementPattern
import com.fourleaftime.forgeevolution.shared.model.MuscleGroup

data class SeedExerciseSpec(
    val entity: ExerciseEntity,
    val credits: List<Pair<MuscleGroup, Double>>
)

object ForgeSeedData {

    val exercises: List<SeedExerciseSpec> = listOf(
        // CHEST / HORIZONTAL PUSH
        spec(
            id = "barbell_bench_press",
            name = "Barbell Bench Press",
            pattern = MovementPattern.HORIZONTAL_PUSH,
            equipment = EquipmentType.BARBELL,
            cues = "Retract shoulder blades, arch lightly, lower bar to mid-sternum with 45° elbow tuck, drive feet into floor.",
            credits = listOf(MuscleGroup.CHEST to 1.0, MuscleGroup.TRICEPS to 0.5, MuscleGroup.FRONT_DELTS to 0.5)
        ),
        spec(
            id = "incline_db_press",
            name = "Incline Dumbbell Press",
            pattern = MovementPattern.HORIZONTAL_PUSH,
            equipment = EquipmentType.DUMBBELL,
            cues = "Set bench 25–30°. Lower dumbbells deep toward upper chest, pause briefly, press smoothly without clanging.",
            credits = listOf(MuscleGroup.CHEST to 1.0, MuscleGroup.FRONT_DELTS to 0.5, MuscleGroup.TRICEPS to 0.5)
        ),
        spec(
            id = "cable_chest_fly",
            name = "Seated Cable Chest Fly",
            pattern = MovementPattern.ISOLATION_UPPER,
            equipment = EquipmentType.CABLE,
            cues = "Keep soft bend in elbows, sweep handles together across chest line, control the stretch for 2 seconds.",
            credits = listOf(MuscleGroup.CHEST to 1.0, MuscleGroup.FRONT_DELTS to 0.25)
        ),
        spec(
            id = "weighted_dip",
            name = "Chest-Lean Dip",
            pattern = MovementPattern.HORIZONTAL_PUSH,
            equipment = EquipmentType.BODYWEIGHT,
            cues = "Lean torso forward 20–30°, descend until shoulders dip slightly below elbows, press back without shrugging.",
            credits = listOf(MuscleGroup.CHEST to 1.0, MuscleGroup.TRICEPS to 0.75, MuscleGroup.FRONT_DELTS to 0.5, MuscleGroup.SERRATUS to 0.25)
        ),
        spec(
            id = "machine_chest_press",
            name = "Converging Machine Chest Press",
            pattern = MovementPattern.HORIZONTAL_PUSH,
            equipment = EquipmentType.MACHINE,
            cues = "Align handles with mid-chest, keep shoulder blades pinned to pad, drive evenly through full ROM.",
            credits = listOf(MuscleGroup.CHEST to 1.0, MuscleGroup.TRICEPS to 0.5, MuscleGroup.FRONT_DELTS to 0.5)
        ),

        // BACK / PULLING
        spec(
            id = "pull_up",
            name = "Pull-Up",
            pattern = MovementPattern.VERTICAL_PULL,
            equipment = EquipmentType.BODYWEIGHT,
            cues = "Grip slightly outside shoulders, initiate by depressing scapulae, pull chest toward bar with controlled descent.",
            credits = listOf(MuscleGroup.LATS to 1.0, MuscleGroup.UPPER_BACK to 0.5, MuscleGroup.BICEPS to 0.5, MuscleGroup.FOREARMS to 0.25)
        ),
        spec(
            id = "lat_pulldown",
            name = "Wide-Grip Lat Pulldown",
            pattern = MovementPattern.VERTICAL_PULL,
            equipment = EquipmentType.CABLE,
            cues = "Lock thighs under pad, slight lean back, drive elbows down toward hips and pause at upper chest.",
            credits = listOf(MuscleGroup.LATS to 1.0, MuscleGroup.UPPER_BACK to 0.5, MuscleGroup.BICEPS to 0.5)
        ),
        spec(
            id = "chest_supported_row",
            name = "Chest-Supported T-Bar Row",
            pattern = MovementPattern.HORIZONTAL_PULL,
            equipment = EquipmentType.MACHINE,
            cues = "Keep chest glued to pad, let shoulders protract at bottom, squeeze shoulder blades together at top.",
            credits = listOf(MuscleGroup.UPPER_BACK to 1.0, MuscleGroup.LATS to 0.5, MuscleGroup.REAR_DELTS to 0.5, MuscleGroup.BICEPS to 0.5)
        ),
        spec(
            id = "seated_cable_row",
            name = "Seated Neutral-Grip Cable Row",
            pattern = MovementPattern.HORIZONTAL_PULL,
            equipment = EquipmentType.CABLE,
            cues = "Stay tall without excessive swinging, pull handle to lower sternum, pause 1 second on contraction.",
            credits = listOf(MuscleGroup.UPPER_BACK to 1.0, MuscleGroup.LATS to 0.75, MuscleGroup.BICEPS to 0.5, MuscleGroup.REAR_DELTS to 0.25)
        ),
        spec(
            id = "single_arm_db_row",
            name = "Single-Arm Dumbbell Row",
            pattern = MovementPattern.HORIZONTAL_PULL,
            equipment = EquipmentType.DUMBBELL,
            isUnilateral = true,
            cues = "Brace hand and knee on bench, sweep dumbbell back toward hip pocket to bias lats.",
            credits = listOf(MuscleGroup.LATS to 1.0, MuscleGroup.UPPER_BACK to 0.5, MuscleGroup.BICEPS to 0.5, MuscleGroup.FOREARMS to 0.25)
        ),
        spec(
            id = "barbell_row",
            name = "Pendlay Barbell Row",
            pattern = MovementPattern.HORIZONTAL_PULL,
            equipment = EquipmentType.BARBELL,
            cues = "Hinge torso near parallel, brace lats and abs, row explosively from floor to lower chest.",
            credits = listOf(MuscleGroup.UPPER_BACK to 1.0, MuscleGroup.LATS to 0.75, MuscleGroup.REAR_DELTS to 0.5, MuscleGroup.BICEPS to 0.5)
        ),

        // SHOULDERS
        spec(
            id = "barbell_ohp",
            name = "Standing Barbell Overhead Press",
            pattern = MovementPattern.VERTICAL_PUSH,
            equipment = EquipmentType.BARBELL,
            cues = "Squeeze glutes and brace ribs down, press bar straight up past chin, lock out stacked over midfoot.",
            credits = listOf(MuscleGroup.FRONT_DELTS to 1.0, MuscleGroup.SIDE_DELTS to 0.5, MuscleGroup.TRICEPS to 0.5, MuscleGroup.SERRATUS to 0.25)
        ),
        spec(
            id = "seated_db_shoulder_press",
            name = "Seated Dumbbell Shoulder Press",
            pattern = MovementPattern.VERTICAL_PUSH,
            equipment = EquipmentType.DUMBBELL,
            cues = "Set bench one notch below vertical, keep elbows slightly forward in scapular plane, press smoothly.",
            credits = listOf(MuscleGroup.FRONT_DELTS to 1.0, MuscleGroup.SIDE_DELTS to 0.5, MuscleGroup.TRICEPS to 0.5)
        ),
        spec(
            id = "cable_lateral_raise",
            name = "Cable Lateral Raise",
            pattern = MovementPattern.ISOLATION_UPPER,
            equipment = EquipmentType.CABLE,
            isUnilateral = true,
            cues = "Set pulley at wrist height, sweep arm out in slight forward plane to shoulder height without shrugging.",
            credits = listOf(MuscleGroup.SIDE_DELTS to 1.0)
        ),
        spec(
            id = "db_lateral_raise",
            name = "Dumbbell Lateral Raise",
            pattern = MovementPattern.ISOLATION_UPPER,
            equipment = EquipmentType.DUMBBELL,
            cues = "Lead with elbows, raise out to 30° scapular plane, lower under a 2-second eccentric.",
            credits = listOf(MuscleGroup.SIDE_DELTS to 1.0)
        ),
        spec(
            id = "face_pull",
            name = "Rope Face Pull",
            pattern = MovementPattern.ISOLATION_UPPER,
            equipment = EquipmentType.CABLE,
            cues = "Pull rope toward forehead while externally rotating thumbs behind ears; hold 1 second at peak.",
            credits = listOf(MuscleGroup.REAR_DELTS to 1.0, MuscleGroup.UPPER_BACK to 0.5)
        ),
        spec(
            id = "reverse_pec_deck",
            name = "Reverse Pec Deck Fly",
            pattern = MovementPattern.ISOLATION_UPPER,
            equipment = EquipmentType.MACHINE,
            cues = "Keep shoulders depressed and sweep arms wide rather than pinching traps together.",
            credits = listOf(MuscleGroup.REAR_DELTS to 1.0, MuscleGroup.UPPER_BACK to 0.5)
        ),

        // ARMS
        spec(
            id = "incline_db_curl",
            name = "Incline Dumbbell Curl",
            pattern = MovementPattern.ISOLATION_UPPER,
            equipment = EquipmentType.DUMBBELL,
            cues = "Set bench at 45°, let arms hang behind torso for a deep long-head stretch, curl without swinging elbows.",
            credits = listOf(MuscleGroup.BICEPS to 1.0, MuscleGroup.FOREARMS to 0.5)
        ),
        spec(
            id = "ez_bar_curl",
            name = "EZ-Bar Preacher Curl",
            pattern = MovementPattern.ISOLATION_UPPER,
            equipment = EquipmentType.BARBELL,
            cues = "Keep triceps flat on pad, lower under full control to near lockout, curl smoothly to peak squeeze.",
            credits = listOf(MuscleGroup.BICEPS to 1.0, MuscleGroup.FOREARMS to 0.5)
        ),
        spec(
            id = "hammer_curl",
            name = "Dumbbell Hammer Curl",
            pattern = MovementPattern.ISOLATION_UPPER,
            equipment = EquipmentType.DUMBBELL,
            cues = "Neutral thumbs-up grip, keep elbows tucked at sides, bias brachialis and forearms.",
            credits = listOf(MuscleGroup.BICEPS to 0.75, MuscleGroup.FOREARMS to 1.0)
        ),
        spec(
            id = "overhead_cable_tricep_ext",
            name = "Overhead Rope Tricep Extension",
            pattern = MovementPattern.ISOLATION_UPPER,
            equipment = EquipmentType.CABLE,
            cues = "Lean slightly forward, elbows pointed ahead, feel full long-head stretch behind head then lock out.",
            credits = listOf(MuscleGroup.TRICEPS to 1.0)
        ),
        spec(
            id = "tricep_rope_pushdown",
            name = "Cable Tricep Pushdown",
            pattern = MovementPattern.ISOLATION_UPPER,
            equipment = EquipmentType.CABLE,
            cues = "Pin elbows at ribs, extend down smoothly and split rope slightly at bottom.",
            credits = listOf(MuscleGroup.TRICEPS to 1.0)
        ),

        // QUADS & SQUAT
        spec(
            id = "barbell_back_squat",
            name = "Barbell Back Squat",
            pattern = MovementPattern.SQUAT,
            equipment = EquipmentType.BARBELL,
            cues = "Brace 360° into belt/abs, break knees and hips together, hit full depth with midfoot balance.",
            credits = listOf(MuscleGroup.QUADS to 1.0, MuscleGroup.GLUTES to 0.75, MuscleGroup.ABS to 0.25)
        ),
        spec(
            id = "hack_squat",
            name = "Machine Hack Squat",
            pattern = MovementPattern.SQUAT,
            equipment = EquipmentType.MACHINE,
            cues = "Place feet lower on sled for deep knee flexion, control bottom pause, drive smoothly without locking hard.",
            credits = listOf(MuscleGroup.QUADS to 1.0, MuscleGroup.GLUTES to 0.5)
        ),
        spec(
            id = "leg_press",
            name = "45° Leg Press",
            pattern = MovementPattern.SQUAT,
            equipment = EquipmentType.MACHINE,
            cues = "Keep lower back glued to seat, descend as deep as ankle/hip mobility allows without pelvis curling.",
            credits = listOf(MuscleGroup.QUADS to 1.0, MuscleGroup.GLUTES to 0.5)
        ),
        spec(
            id = "bulgarian_split_squat",
            name = "Bulgarian Split Squat",
            pattern = MovementPattern.LUNGE,
            equipment = EquipmentType.DUMBBELL,
            isUnilateral = true,
            cues = "Elevate rear foot comfortably, drop back knee down and slightly back, drive through front midfoot.",
            credits = listOf(MuscleGroup.QUADS to 1.0, MuscleGroup.GLUTES to 0.75)
        ),
        spec(
            id = "leg_extension",
            name = "Seated Leg Extension",
            pattern = MovementPattern.ISOLATION_LOWER,
            equipment = EquipmentType.MACHINE,
            cues = "Align knee joint with machine pivot, pause briefly at full lockout, control the lowering phase.",
            credits = listOf(MuscleGroup.QUADS to 1.0)
        ),

        // HAMSTRINGS & GLUTES / HINGE
        spec(
            id = "romanian_deadlift",
            name = "Barbell Romanian Deadlift",
            pattern = MovementPattern.HINGE,
            equipment = EquipmentType.BARBELL,
            cues = "Soft knees fixed in angle, push hips straight back keeping bar shaved over thighs, reverse when hamstrings tighten.",
            credits = listOf(MuscleGroup.HAMSTRINGS to 1.0, MuscleGroup.GLUTES to 0.75, MuscleGroup.UPPER_BACK to 0.25)
        ),
        spec(
            id = "conventional_deadlift",
            name = "Conventional Barbell Deadlift",
            pattern = MovementPattern.HINGE,
            equipment = EquipmentType.BARBELL,
            cues = "Bar over midfoot, pull slack out of bar, brace lats tight, push floor away and lock hips cleanly.",
            credits = listOf(MuscleGroup.HAMSTRINGS to 0.75, MuscleGroup.GLUTES to 1.0, MuscleGroup.UPPER_BACK to 0.5, MuscleGroup.FOREARMS to 0.5)
        ),
        spec(
            id = "seated_leg_curl",
            name = "Seated Leg Curl",
            pattern = MovementPattern.ISOLATION_LOWER,
            equipment = EquipmentType.MACHINE,
            cues = "Snug thigh pad tightly, curl heels all the way under seat, hold 1 second at full flexion.",
            credits = listOf(MuscleGroup.HAMSTRINGS to 1.0)
        ),
        spec(
            id = "lying_leg_curl",
            name = "Lying Leg Curl",
            pattern = MovementPattern.ISOLATION_LOWER,
            equipment = EquipmentType.MACHINE,
            cues = "Keep hips pressed into bench throughout curl to prevent lower-back arching.",
            credits = listOf(MuscleGroup.HAMSTRINGS to 1.0)
        ),
        spec(
            id = "barbell_hip_thrust",
            name = "Barbell Hip Thrust",
            pattern = MovementPattern.HINGE,
            equipment = EquipmentType.BARBELL,
            cues = "Upper back across bench, shins vertical at top, tuck chin and posteriorly tilt pelvis on lockout.",
            credits = listOf(MuscleGroup.GLUTES to 1.0, MuscleGroup.HAMSTRINGS to 0.25)
        ),

        // CALVES & CORE
        spec(
            id = "standing_calf_raise",
            name = "Standing Calf Raise",
            pattern = MovementPattern.ISOLATION_LOWER,
            equipment = EquipmentType.MACHINE,
            cues = "Pause 2 full seconds in the deep bottom stretch, drive high onto big toe ball, avoid bouncing.",
            credits = listOf(MuscleGroup.CALVES to 1.0)
        ),
        spec(
            id = "seated_calf_raise",
            name = "Seated Calf Raise",
            pattern = MovementPattern.ISOLATION_LOWER,
            equipment = EquipmentType.MACHINE,
            cues = "Full stretch at bottom with 1-second pause to target soleus, smooth controlled drive to peak.",
            credits = listOf(MuscleGroup.CALVES to 1.0)
        ),
        spec(
            id = "cable_crunch",
            name = "Kneeling Cable Crunch",
            pattern = MovementPattern.CORE,
            equipment = EquipmentType.CABLE,
            cues = "Keep hips locked in place, flex spine rounding ribs toward pelvis rather than hinging at hips.",
            credits = listOf(MuscleGroup.ABS to 1.0)
        ),
        spec(
            id = "hanging_leg_raise",
            name = "Hanging Leg Raise",
            pattern = MovementPattern.CORE,
            equipment = EquipmentType.BODYWEIGHT,
            cues = "Eliminate swing, curl pelvis upward at top of rep so abs actively flex.",
            credits = listOf(MuscleGroup.ABS to 1.0, MuscleGroup.FOREARMS to 0.25)
        ),

        // HOME / DUMBBELL / BODYWEIGHT EXPANSION
        spec(
            id = "flat_db_bench_press",
            name = "Flat Dumbbell Bench Press",
            pattern = MovementPattern.HORIZONTAL_PUSH,
            equipment = EquipmentType.DUMBBELL,
            cues = "Retract shoulder blades, lower dumbbells deep with 45° elbow angle, press evenly to soft lockout.",
            credits = listOf(MuscleGroup.CHEST to 1.0, MuscleGroup.TRICEPS to 0.5, MuscleGroup.FRONT_DELTS to 0.5)
        ),
        spec(
            id = "push_up",
            name = "Tempo Push-Up",
            pattern = MovementPattern.HORIZONTAL_PUSH,
            equipment = EquipmentType.BODYWEIGHT,
            cues = "Keep straight plank line from heels to head, touch chest lightly to floor with 2-second controlled descent.",
            credits = listOf(MuscleGroup.CHEST to 1.0, MuscleGroup.TRICEPS to 0.5, MuscleGroup.FRONT_DELTS to 0.5, MuscleGroup.ABS to 0.25)
        ),
        spec(
            id = "chest_supported_db_row",
            name = "Chest-Supported Dumbbell Row",
            pattern = MovementPattern.HORIZONTAL_PULL,
            equipment = EquipmentType.DUMBBELL,
            cues = "Lie chest-down on 30° incline bench, drive elbows back toward ribs, pause at top squeeze.",
            credits = listOf(MuscleGroup.UPPER_BACK to 1.0, MuscleGroup.LATS to 0.5, MuscleGroup.REAR_DELTS to 0.5, MuscleGroup.BICEPS to 0.5)
        ),
        spec(
            id = "db_pullover",
            name = "Dumbbell Lat Pullover",
            pattern = MovementPattern.VERTICAL_PULL,
            equipment = EquipmentType.DUMBBELL,
            cues = "Keep slight fixed elbow bend, reach dumbbell overhead for deep lat stretch, pull arc back over chest.",
            credits = listOf(MuscleGroup.LATS to 1.0, MuscleGroup.CHEST to 0.25, MuscleGroup.TRICEPS to 0.25)
        ),
        spec(
            id = "inverted_row",
            name = "Bodyweight Inverted Row",
            pattern = MovementPattern.HORIZONTAL_PULL,
            equipment = EquipmentType.BODYWEIGHT,
            cues = "Keep rigid body line, pull chest to bar or rings, squeeze shoulder blades together at top.",
            credits = listOf(MuscleGroup.UPPER_BACK to 1.0, MuscleGroup.LATS to 0.75, MuscleGroup.BICEPS to 0.5)
        ),
        spec(
            id = "db_rear_delt_fly",
            name = "Chest-Supported Rear Delt Fly",
            pattern = MovementPattern.ISOLATION_UPPER,
            equipment = EquipmentType.DUMBBELL,
            cues = "Sweep dumbbells wide in a T-arc with long arms, keep traps relaxed down away from ears.",
            credits = listOf(MuscleGroup.REAR_DELTS to 1.0, MuscleGroup.UPPER_BACK to 0.5)
        ),
        spec(
            id = "db_overhead_tricep_ext",
            name = "Dumbbell Overhead Tricep Extension",
            pattern = MovementPattern.ISOLATION_UPPER,
            equipment = EquipmentType.DUMBBELL,
            cues = "Keep elbows tucked near temples, lower deep behind head for long-head stretch, extend smoothly.",
            credits = listOf(MuscleGroup.TRICEPS to 1.0)
        ),
        spec(
            id = "db_goblet_squat",
            name = "Dumbbell Goblet Squat",
            pattern = MovementPattern.SQUAT,
            equipment = EquipmentType.DUMBBELL,
            cues = "Hold dumbbell tight to sternum, sit hips between heels keeping torso tall, drive knees out.",
            credits = listOf(MuscleGroup.QUADS to 1.0, MuscleGroup.GLUTES to 0.75, MuscleGroup.ABS to 0.25)
        ),
        spec(
            id = "db_romanian_deadlift",
            name = "Dumbbell Romanian Deadlift",
            pattern = MovementPattern.HINGE,
            equipment = EquipmentType.DUMBBELL,
            cues = "Keep dumbbells close to thighs, push hips straight back with soft knees until deep hamstring stretch.",
            credits = listOf(MuscleGroup.HAMSTRINGS to 1.0, MuscleGroup.GLUTES to 0.75)
        ),
        spec(
            id = "single_leg_calf_raise",
            name = "Single-Leg Dumbbell Calf Raise",
            pattern = MovementPattern.ISOLATION_LOWER,
            equipment = EquipmentType.DUMBBELL,
            isUnilateral = true,
            cues = "Stand on step edge, drop heel into 2-second stretch, press high onto big toe ball.",
            credits = listOf(MuscleGroup.CALVES to 1.0)
        ),
        spec(
            id = "dead_bug",
            name = "Weighted Dead Bug",
            pattern = MovementPattern.CORE,
            equipment = EquipmentType.BODYWEIGHT,
            cues = "Press lower back firmly into floor, extend opposite arm and leg slowly while exhaling.",
            credits = listOf(MuscleGroup.ABS to 1.0, MuscleGroup.OBLIQUES to 0.5)
        ),

        // ADDITIONAL GRANULAR EXERCISES (BANDS, FLOOR, TRAPS, LOWER BACK, ADDUCTORS, OBLIQUES)
        spec(
            id = "band_assisted_chin_up",
            name = "Band-Assisted Chin-Up",
            pattern = MovementPattern.VERTICAL_PULL,
            equipment = EquipmentType.BAND,
            cues = "Loop heavy resistance band under knee or foot, pull chest high to bar with full 2-second stretch.",
            credits = listOf(MuscleGroup.LATS to 1.0, MuscleGroup.BICEPS to 0.75, MuscleGroup.UPPER_BACK to 0.5, MuscleGroup.FOREARMS to 0.25)
        ),
        spec(
            id = "single_arm_db_floor_press",
            name = "Single-Arm Dumbbell Floor Press",
            pattern = MovementPattern.HORIZONTAL_PUSH,
            equipment = EquipmentType.DUMBBELL,
            isUnilateral = true,
            cues = "Brace core tightly to resist torso rotation, touch back of upper arm softly to floor, press straight up.",
            credits = listOf(MuscleGroup.CHEST to 1.0, MuscleGroup.TRICEPS to 0.5, MuscleGroup.FRONT_DELTS to 0.5, MuscleGroup.OBLIQUES to 0.25)
        ),
        spec(
            id = "slider_leg_curl",
            name = "Slider / Stability Ball Leg Curl",
            pattern = MovementPattern.ISOLATION_LOWER,
            equipment = EquipmentType.BODYWEIGHT,
            cues = "Bridge hips up off floor, slide heels out slowly under control, pull heels back while keeping hips elevated.",
            credits = listOf(MuscleGroup.HAMSTRINGS to 1.0, MuscleGroup.GLUTES to 0.5, MuscleGroup.CALVES to 0.25)
        ),
        spec(
            id = "db_shrug",
            name = "Dumbbell Trap Shrug",
            pattern = MovementPattern.ISOLATION_UPPER,
            equipment = EquipmentType.DUMBBELL,
            cues = "Slight forward torso lean, elevate shoulders straight up and slightly back toward ears, pause 1 second.",
            credits = listOf(MuscleGroup.UPPER_TRAPS to 1.0, MuscleGroup.FOREARMS to 0.5, MuscleGroup.NECK to 0.25)
        ),
        spec(
            id = "back_extension",
            name = "45° Back Extension",
            pattern = MovementPattern.HINGE,
            equipment = EquipmentType.MACHINE,
            cues = "Hinge over pad with neutral spine or controlled flexion, extend smoothly to parallel without hyperextending.",
            credits = listOf(MuscleGroup.LOWER_BACK to 1.0, MuscleGroup.GLUTES to 0.75, MuscleGroup.HAMSTRINGS to 0.5)
        ),
        spec(
            id = "hip_adductor_machine",
            name = "Seated Hip Adductor Machine",
            pattern = MovementPattern.ISOLATION_LOWER,
            equipment = EquipmentType.MACHINE,
            cues = "Control the stretch as pads open wide, squeeze thighs smoothly together and pause at peak contraction.",
            credits = listOf(MuscleGroup.ADDUCTORS to 1.0)
        ),
        spec(
            id = "hip_abductor_machine",
            name = "Seated Hip Abductor Machine",
            pattern = MovementPattern.ISOLATION_LOWER,
            equipment = EquipmentType.MACHINE,
            cues = "Sit upright or lean slightly forward, push outer thighs smoothly apart against pads, pause 1 second at full abduction.",
            credits = listOf(MuscleGroup.ABDUCTORS to 1.0, MuscleGroup.GLUTES to 0.5)
        ),
        spec(
            id = "tibialis_raise",
            name = "Standing Tibialis Raise",
            pattern = MovementPattern.ISOLATION_LOWER,
            equipment = EquipmentType.BODYWEIGHT,
            cues = "Lean back against a wall with heels 12–18 inches forward, pull toes up toward shins forcefully, lower with control.",
            credits = listOf(MuscleGroup.TIBIALIS to 1.0)
        ),
        spec(
            id = "cable_serratus_punch",
            name = "Cable Serratus Punch",
            pattern = MovementPattern.ISOLATION_UPPER,
            equipment = EquipmentType.CABLE,
            isUnilateral = true,
            cues = "Keep elbow locked straight in front of shoulder, reach forward to protract shoulder blade around ribcage, return smoothly.",
            credits = listOf(MuscleGroup.SERRATUS to 1.0, MuscleGroup.FRONT_DELTS to 0.25)
        ),
        spec(
            id = "neck_flexion_curl",
            name = "Plate Neck Flexion / Extension",
            pattern = MovementPattern.ISOLATION_UPPER,
            equipment = EquipmentType.BODYWEIGHT,
            cues = "Lie supported on a bench with head off edge, move chin smoothly through full controlled range without jerking.",
            credits = listOf(MuscleGroup.NECK to 1.0, MuscleGroup.UPPER_TRAPS to 0.25)
        ),
        spec(
            id = "cable_pallof_press",
            name = "Cable Woodchop / Pallof Press",
            pattern = MovementPattern.CORE,
            equipment = EquipmentType.CABLE,
            isUnilateral = true,
            cues = "Keep hips square and ribs stacked, rotate or resist rotation crisply through the obliques.",
            credits = listOf(MuscleGroup.OBLIQUES to 1.0, MuscleGroup.ABS to 0.5)
        ),
        spec(
            id = "side_plank_crunch",
            name = "Side Plank Hip Dip",
            pattern = MovementPattern.CORE,
            equipment = EquipmentType.BODYWEIGHT,
            isUnilateral = true,
            cues = "Stack elbow under shoulder, dip hip slowly toward floor and drive high squeezing lower oblique.",
            credits = listOf(MuscleGroup.OBLIQUES to 1.0, MuscleGroup.ABS to 0.5)
        ),
        spec(
            id = "copenhagen_adductor",
            name = "Copenhagen Adductor Hold",
            pattern = MovementPattern.ISOLATION_LOWER,
            equipment = EquipmentType.BODYWEIGHT,
            isUnilateral = true,
            cues = "Rest top inner knee/shin on bench, lift bottom leg to align hips straight and squeeze inner thigh.",
            credits = listOf(MuscleGroup.ADDUCTORS to 1.0, MuscleGroup.OBLIQUES to 0.5)
        ),
        spec(
            id = "kettlebell_swing",
            name = "Kettlebell Hinge Swing",
            pattern = MovementPattern.HINGE,
            equipment = EquipmentType.KETTLEBELL,
            cues = "Snap hips forcefully rather than squatting, let bell float to chest height, hike deep back between hips.",
            credits = listOf(MuscleGroup.GLUTES to 1.0, MuscleGroup.HAMSTRINGS to 0.75, MuscleGroup.LOWER_BACK to 0.5, MuscleGroup.FOREARMS to 0.25)
        ),

        // CARDIO & CONDITIONING (ZONE 2 LISS + HIIT INTERVALS)
        spec(
            id = "incline_treadmill_walk",
            name = "Incline Treadmill Power Walk",
            pattern = MovementPattern.CARDIO_LISS,
            equipment = EquipmentType.MACHINE,
            cues = "Set 8–12% incline at 3.0–3.5 mph. Walk tall without holding rails, keeping conversational Zone 2 breathing.",
            credits = listOf(MuscleGroup.GLUTES to 0.25, MuscleGroup.CALVES to 0.25)
        ),
        spec(
            id = "treadmill_interval_sprints",
            name = "Treadmill Interval Sprints",
            pattern = MovementPattern.CARDIO_HIIT,
            equipment = EquipmentType.MACHINE,
            cues = "Alternate 30–45s crisp high-effort runs with 60–90s easy recovery walks. Drive knees tall and land softly midfoot.",
            credits = listOf(MuscleGroup.QUADS to 0.25, MuscleGroup.HAMSTRINGS to 0.25, MuscleGroup.CALVES to 0.25)
        ),
        spec(
            id = "outdoor_zone2_run",
            name = "Zone 2 Easy Run / Jog",
            pattern = MovementPattern.CARDIO_LISS,
            equipment = EquipmentType.BODYWEIGHT,
            cues = "Maintain relaxed shoulders, quick light cadence (~170 spm), and a steady nose-breathable Zone 2 heart rate.",
            credits = listOf(MuscleGroup.QUADS to 0.25, MuscleGroup.CALVES to 0.25, MuscleGroup.TIBIALIS to 0.25)
        ),
        spec(
            id = "air_bike_intervals",
            name = "Air Bike / Cycling Intervals",
            pattern = MovementPattern.CARDIO_HIIT,
            equipment = EquipmentType.MACHINE,
            cues = "Push and pull evenly through arms and legs for 20–30s hard surges, then spin smoothly for 40–60s recovery.",
            credits = listOf(MuscleGroup.QUADS to 0.25, MuscleGroup.GLUTES to 0.25)
        ),
        spec(
            id = "stationary_bike_zone2",
            name = "Stationary Bike Zone 2 Ride",
            pattern = MovementPattern.CARDIO_LISS,
            equipment = EquipmentType.MACHINE,
            cues = "Set seat height for slight knee bend at bottom of stroke. Spin steadily at 80–90 RPM with light-moderate resistance.",
            credits = listOf(MuscleGroup.QUADS to 0.25)
        ),
        spec(
            id = "rowing_erg_steady",
            name = "Rowing Machine Steady State",
            pattern = MovementPattern.CARDIO_LISS,
            equipment = EquipmentType.MACHINE,
            cues = "Sequence every stroke: strong leg drive first, slight torso lean back, pull handle to lower ribs, then reverse smoothly.",
            credits = listOf(MuscleGroup.UPPER_BACK to 0.25, MuscleGroup.LATS to 0.25, MuscleGroup.QUADS to 0.25)
        ),
        spec(
            id = "rowing_500m_repeats",
            name = "Rowing Machine 500m Repeats",
            pattern = MovementPattern.CARDIO_HIIT,
            equipment = EquipmentType.MACHINE,
            cues = "Hold a crisp 26–30 strokes/min pace for each 500m effort with 90s easy paddling between rounds.",
            credits = listOf(MuscleGroup.UPPER_BACK to 0.25, MuscleGroup.QUADS to 0.25, MuscleGroup.HAMSTRINGS to 0.25)
        ),
        spec(
            id = "stair_climber_steady",
            name = "Stair Climber Conditioning",
            pattern = MovementPattern.CARDIO_LISS,
            equipment = EquipmentType.MACHINE,
            cues = "Keep chest upright with light fingertip balance only—avoid leaning weight onto handrails. Step through the full foot.",
            credits = listOf(MuscleGroup.GLUTES to 0.25, MuscleGroup.QUADS to 0.25, MuscleGroup.CALVES to 0.25)
        ),
        spec(
            id = "jump_rope_rounds",
            name = "Jump Rope Conditioning Rounds",
            pattern = MovementPattern.CARDIO_HIIT,
            equipment = EquipmentType.BODYWEIGHT,
            cues = "Keep elbows tucked near ribs, turn rope from the wrists, and bounce 1–2 inches softly off the balls of your feet.",
            credits = listOf(MuscleGroup.CALVES to 0.25, MuscleGroup.ABS to 0.25)
        ),
        spec(
            id = "bodyweight_hiit_circuit",
            name = "Bodyweight HIIT Circuit",
            pattern = MovementPattern.CARDIO_HIIT,
            equipment = EquipmentType.BODYWEIGHT,
            cues = "Cycle 40s work / 20s rest across burpees, mountain climbers, and high knees with crisp braced posture.",
            credits = listOf(MuscleGroup.QUADS to 0.25, MuscleGroup.ABS to 0.25)
        )
    )

    private fun spec(
        id: String,
        name: String,
        pattern: MovementPattern,
        equipment: EquipmentType,
        cues: String,
        credits: List<Pair<MuscleGroup, Double>>,
        isUnilateral: Boolean = false
    ): SeedExerciseSpec = SeedExerciseSpec(
        entity = ExerciseEntity(
            id = id,
            name = name,
            movementPattern = pattern,
            equipmentType = equipment,
            isUnilateral = isUnilateral,
            formCues = cues,
            isCustom = false
        ),
        credits = credits
    )

    fun muscleMaps(): List<ExerciseMuscleMapEntity> = exercises.flatMap { spec ->
        spec.credits.map { (muscle, credit) ->
            ExerciseMuscleMapEntity(
                exerciseId = spec.entity.id,
                muscleGroup = muscle.name,
                volumeCredit = credit
            )
        }
    }
}
