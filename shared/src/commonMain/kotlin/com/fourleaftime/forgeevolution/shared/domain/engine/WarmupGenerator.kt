package com.fourleaftime.forgeevolution.shared.domain.engine

import com.fourleaftime.forgeevolution.shared.model.EquipmentType
import com.fourleaftime.forgeevolution.shared.model.MovementPattern
import com.fourleaftime.forgeevolution.shared.model.MuscleGroup

data class WarmupSetPlan(
    val setNumber: Int,
    val weight: Float,
    val reps: Int,
    val percentOfWorking: Int,
    val cue: String
)

data class WarmupPrepDrill(
    val title: String,
    val prescription: String,
    val steps: List<String> = emptyList()
)

object WarmupGenerator {

    /**
     * Returns 2 movement- and muscle-specific dynamic mobility / activation drills
     * with concise step-by-step tutorials to perform before the first warm-up set.
     */
    fun generatePrepDrills(
        movementPattern: MovementPattern,
        primaryMuscle: MuscleGroup? = null
    ): List<WarmupPrepDrill> = when (movementPattern) {
        MovementPattern.HORIZONTAL_PUSH -> listOf(
            WarmupPrepDrill(
                title = "Band Pull-Aparts / Scapular Squeezes",
                prescription = "12–15 slow reps to set upper-back shelf",
                steps = listOf(
                    "Hold a light band (or extend arms) straight ahead at chest height with ribs stacked.",
                    "Pull hands apart smoothly until shoulder blades pinch down and together.",
                    "Pause 1 second at peak squeeze, then return slowly without shrugging."
                )
            ),
            WarmupPrepDrill(
                title = "Shoulder External Rotations & Arm Circles",
                prescription = "10/side to lubricate glenohumeral joint",
                steps = listOf(
                    "Pin elbow lightly to your ribcage bent at 90°, forearm pointing forward.",
                    "Rotate forearm outward smoothly without arching your lower back.",
                    "Finish with 10 small-to-medium controlled arm circles forward and back."
                )
            )
        )
        MovementPattern.VERTICAL_PUSH -> listOf(
            WarmupPrepDrill(
                title = "Wall Slides / Overhead Reach",
                prescription = "10 reps keeping ribs down",
                steps = listOf(
                    "Stand with upper back and wrists lightly touching a wall (or mimic upright in open space).",
                    "Slide forearms smoothly overhead while keeping lower ribs tucked down.",
                    "Lower back to shoulder height with elbows hugging slightly forward."
                )
            ),
            WarmupPrepDrill(
                title = "Thoracic Extensions & Scapular Upward Rotation",
                prescription = "8–10 controlled reps",
                steps = listOf(
                    "Clasp hands behind your head or rest elbows on a bench in front of you.",
                    "Exhale and gently extend your upper back without overarching the low back.",
                    "Return to neutral and repeat with smooth, unhurried breathing."
                )
            )
        )
        MovementPattern.HORIZONTAL_PULL -> listOf(
            WarmupPrepDrill(
                title = "Scapular Retraction / Band Rows",
                prescription = "12 reps pausing 1s at full squeeze",
                steps = listOf(
                    "Extend arms straight forward and let shoulder blades glide smoothly around ribs.",
                    "Pull shoulder blades back and down first before bending elbows.",
                    "Hold a crisp 1-second squeeze between shoulder blades, then release slowly."
                )
            ),
            WarmupPrepDrill(
                title = "Thoracic Open-Book Rotations",
                prescription = "6/side to free upper-back rotation",
                steps = listOf(
                    "Kneel or stand in a staggered stance with hands together out in front.",
                    "Sweep top arm open in a wide arc while following your hand with your eyes.",
                    "Exhale at the end range for 2 seconds, then close smoothly."
                )
            )
        )
        MovementPattern.VERTICAL_PULL -> listOf(
            WarmupPrepDrill(
                title = "Dead Hang Scapular Pulls",
                prescription = "8–10 reps depressing shoulders down",
                steps = listOf(
                    "Hang from a pull-up bar (or hold a light lat bar) with arms completely straight.",
                    "Without bending elbows, pull your shoulder blades down away from your ears.",
                    "Pause 1 second at the top of the shrug-down, then relax back into the stretch."
                )
            ),
            WarmupPrepDrill(
                title = "Overhead Lat Prayer Stretch",
                prescription = "20–30s gentle dynamic pulses",
                steps = listOf(
                    "Place hands or elbows on a bench/rack edge and step hips back.",
                    "Sink chest gently toward the floor until you feel a clean stretch along both lats.",
                    "Take slow deep breaths and pulse gently in and out of the stretch."
                )
            )
        )
        MovementPattern.SQUAT -> listOf(
            WarmupPrepDrill(
                title = "Knee-to-Wall Ankle Dorsiflexion Rocks",
                prescription = "10/side to open bottom depth",
                steps = listOf(
                    "Set one foot 3–4 inches from a wall or upright post with heel flat on the floor.",
                    "Drive your front knee smoothly forward over your middle toes toward the wall.",
                    "Keep the heel glued down, pause 1 second at end range, and rock back."
                )
            ),
            WarmupPrepDrill(
                title = "Bodyweight Pause Squats + Hip Pry",
                prescription = "6–8 reps, 2s pause at bottom",
                steps = listOf(
                    "Take your normal squat stance and sit smoothly to comfortable full depth.",
                    "Gently press elbows against inner knees for 2 seconds while keeping chest tall.",
                    "Stand up cleanly pushing through your whole midfoot."
                )
            )
        )
        MovementPattern.HINGE -> listOf(
            WarmupPrepDrill(
                title = "Bodyweight Hip Hinges (Good Mornings)",
                prescription = "10 reps pushing hips straight back",
                steps = listOf(
                    "Stand hip-width with soft knees and hands resting along your thighs or hips.",
                    "Push hips straight back while keeping your spine neutral until hamstrings feel taut.",
                    "Squeeze glutes to snap hips smoothly back to tall standing."
                )
            ),
            WarmupPrepDrill(
                title = "Glute Bridges / Hamstring Sweeps",
                prescription = "12 reps to fire posterior chain",
                steps = listOf(
                    "Lie on your back with knees bent and feet flat just outside hip-width (or hinge forward sweeping heels).",
                    "Drive through heels to lift hips until thighs and torso form a straight line.",
                    "Squeeze glutes hard for 1 second at the top without arching your lower back."
                )
            )
        )
        MovementPattern.LUNGE -> listOf(
            WarmupPrepDrill(
                title = "World's Greatest Stretch",
                prescription = "5/side opening hip flexors & T-spine",
                steps = listOf(
                    "Step into a long lunge with hands planted inside your front foot.",
                    "Drop back hip gently to feel the hip flexor open, then rotate inside arm up to the sky.",
                    "Bring hand down, shift hips back briefly to stretch front hamstring, and switch sides."
                )
            ),
            WarmupPrepDrill(
                title = "Bodyweight Split Squat Pulses",
                prescription = "8/side checking knee tracking",
                steps = listOf(
                    "Set up in a comfortable split stance with torso upright and core braced.",
                    "Lower back knee smoothly toward the floor while front knee tracks over toes.",
                    "Drive evenly through front midfoot back to the top."
                )
            )
        )
        MovementPattern.ISOLATION_UPPER -> when (primaryMuscle) {
            MuscleGroup.BICEPS, MuscleGroup.FOREARMS -> listOf(
                WarmupPrepDrill(
                    title = "Wrist Circles & Elbow Flexion/Extension",
                    prescription = "12 easy reps",
                    steps = listOf(
                        "Make loose fists and circle both wrists slowly in each direction.",
                        "Flex and straighten elbows smoothly through full pain-free range."
                    )
                ),
                WarmupPrepDrill(
                    title = "Light Band / Isometric Bicep Squeeze",
                    prescription = "10 reps focusing on peak contraction",
                    steps = listOf(
                        "Keep elbows tucked lightly at your sides with palms facing up.",
                        "Curl smoothly and squeeze the bicep for 1 second at the top without swinging."
                    )
                )
            )
            MuscleGroup.TRICEPS -> listOf(
                WarmupPrepDrill(
                    title = "Elbow Hinges & Overhead Tricep Reach",
                    prescription = "10–12 smooth reps",
                    steps = listOf(
                        "Reach one arm overhead and gently bend the elbow behind your head.",
                        "Extend smoothly to straight without snapping the elbow joint."
                    )
                ),
                WarmupPrepDrill(
                    title = "Light Band Pushdowns",
                    prescription = "12 fast blood-flow reps",
                    steps = listOf(
                        "Pin elbows to your sides and press hands smoothly down to full extension.",
                        "Keep shoulders relaxed down and pump warm blood into the elbow joint."
                    )
                )
            )
            MuscleGroup.SIDE_DELTS, MuscleGroup.REAR_DELTS, MuscleGroup.FRONT_DELTS -> listOf(
                WarmupPrepDrill(
                    title = "Arm Circles & Band Dislocates",
                    prescription = "10 forward + 10 backward",
                    steps = listOf(
                        "Start with small controlled shoulder circles and gradually widen the arc.",
                        "If holding a band or dowel, sweep overhead smoothly with straight arms."
                    )
                ),
                WarmupPrepDrill(
                    title = "Light Y-T-W Scapular Raises",
                    prescription = "8 reps per position",
                    steps = listOf(
                        "Hinge slightly forward with thumbs pointing upward.",
                        "Raise arms cleanly into a Y, then a T, then a W squeezing upper back softly."
                    )
                )
            )
            MuscleGroup.SERRATUS -> listOf(
                WarmupPrepDrill(
                    title = "Wall Scapular Push-Ups",
                    prescription = "12 reps protracting smoothly around ribs",
                    steps = listOf(
                        "Place hands on a wall at shoulder height with elbows completely straight.",
                        "Let chest sink slightly between shoulder blades, then push wall away to wrap blades forward."
                    )
                ),
                WarmupPrepDrill(
                    title = "Overhead Reach & Rib Tuck",
                    prescription = "8 controlled reps",
                    steps = listOf(
                        "Exhale gently to stack ribs over pelvis, then reach both arms upward at a 30° angle.",
                        "Feel the muscles along your outer ribs engage as shoulder blades glide up."
                    )
                )
            )
            MuscleGroup.NECK, MuscleGroup.UPPER_TRAPS -> listOf(
                WarmupPrepDrill(
                    title = "Controlled Cervical Nods & Rotations",
                    prescription = "6 slow pain-free reps each way",
                    steps = listOf(
                        "Sit or stand tall with relaxed shoulders.",
                        "Slowly nod chin down and up, then turn smoothly left and right within pain-free range."
                    )
                ),
                WarmupPrepDrill(
                    title = "Bodyweight Scapular Shrugs",
                    prescription = "12 smooth reps",
                    steps = listOf(
                        "Let arms hang relaxed at your sides and elevate shoulders straight toward ears.",
                        "Pause 1 second at top, then lower slowly all the way down."
                    )
                )
            )
            else -> listOf(
                WarmupPrepDrill(
                    title = "Target Joint Mobility Circles",
                    prescription = "10–12 smooth reps",
                    steps = listOf(
                        "Move the primary working joint slowly through full comfortable range of motion.",
                        "Keep breathing relaxed and avoid forcing any tight end ranges."
                    )
                ),
                WarmupPrepDrill(
                    title = "Light Blood-Flow Activation",
                    prescription = "12 controlled reps",
                    steps = listOf(
                        "Mimic the exact exercise path unloaded or with very light resistance.",
                        "Focus on feeling the target muscle contract smoothly."
                    )
                )
            )
        }
        MovementPattern.ISOLATION_LOWER -> when (primaryMuscle) {
            MuscleGroup.CALVES, MuscleGroup.TIBIALIS -> listOf(
                WarmupPrepDrill(
                    title = "Ankle Circles & Heel-to-Toe Rocks",
                    prescription = "15 alternating reps",
                    steps = listOf(
                        "Stand holding a wall or rack for balance.",
                        "Rock smoothly onto your toes, pause 1 second, then roll back onto heels lifting toes high."
                    )
                ),
                WarmupPrepDrill(
                    title = "Single-Leg Bodyweight Calf / Tib Raises",
                    prescription = "10/side full stretch",
                    steps = listOf(
                        "Lower slowly into a comfortable bottom stretch without bouncing.",
                        "Press smoothly up to full peak contraction and lower under control."
                    )
                )
            )
            MuscleGroup.ADDUCTORS, MuscleGroup.ABDUCTORS -> listOf(
                WarmupPrepDrill(
                    title = "90/90 Hip Switches & Lateral Leg Swings",
                    prescription = "8–10/side",
                    steps = listOf(
                        "Hold a post for balance and swing one leg gently across your body and out to the side.",
                        "Keep torso tall and gradually increase range as hips warm up."
                    )
                ),
                WarmupPrepDrill(
                    title = "Banded Clamshells / Adductor Squeezes",
                    prescription = "12 activation reps",
                    steps = listOf(
                        "Drive knees gently apart (abductors) or squeeze a light ball/pillow between knees (adductors).",
                        "Hold each contraction 1–2 seconds to wake up the target hip muscles."
                    )
                )
            )
            else -> listOf(
                WarmupPrepDrill(
                    title = "Leg Swings (Front-to-Back)",
                    prescription = "10/side smoothly",
                    steps = listOf(
                        "Hold a sturdy surface at your side and swing the outside leg forward and back.",
                        "Keep your torso upright and let momentum stay light and controlled."
                    )
                ),
                WarmupPrepDrill(
                    title = "Light Isometric Quad/Hamstring Squeeze",
                    prescription = "10 reps through full knee arc",
                    steps = listOf(
                        "Seated or standing, straighten and bend the knee smoothly through full comfortable range.",
                        "Pause 1 second at peak squeeze to warm the knee tendon."
                    )
                )
            )
        }
        MovementPattern.CORE -> listOf(
            WarmupPrepDrill(
                title = "Cat-Cow & Pelvic Tilts",
                prescription = "8–10 reps finding neutral ribs/pelvis",
                steps = listOf(
                    "On hands and knees (or standing with hands on thighs), round your upper/lower back gently on exhale.",
                    "Inhale to return to a comfortable neutral spine without crunching your neck."
                )
            ),
            WarmupPrepDrill(
                title = "Dead Bug Brace Practice",
                prescription = "6/side exhaling ribs down",
                steps = listOf(
                    "Lie on your back with knees bent at 90° and arms reaching toward the ceiling.",
                    "Exhale to press low back gently into floor, then extend opposite arm and leg slowly."
                )
            )
        )
        MovementPattern.CARDIO_LISS, MovementPattern.CARDIO_HIIT -> listOf(
            WarmupPrepDrill(
                title = "Easy Pace Ramp",
                prescription = "3–5 minutes building gradually to Zone 1–2",
                steps = listOf(
                    "Start at a relaxed conversational pace for 2 minutes.",
                    "Gradually nudge cadence up until breathing feels warm and rhythmic."
                )
            ),
            WarmupPrepDrill(
                title = "Ankle & Hip Mobility Swings",
                prescription = "10/side",
                steps = listOf(
                    "Perform 10 relaxed front-to-back leg swings per side holding a support.",
                    "Finish with 10 ankle circles each foot before starting your session."
                )
            )
        )
    }

    /**
     * Generates exercise-specific warm-up sets tailored to working weight, movement pattern,
     * equipment type, and target muscle group. Never returns an empty list for bodyweight or
     * light exercises.
     */
    fun generateWarmups(
        workingWeight: Float,
        barbellWeight: Float = 45f,
        minIncrement: Float = 5f,
        isBarbellExercise: Boolean = true,
        movementPattern: MovementPattern = MovementPattern.HORIZONTAL_PUSH,
        equipmentType: EquipmentType = if (isBarbellExercise) EquipmentType.BARBELL else EquipmentType.DUMBBELL,
        primaryMuscle: MuscleGroup? = null
    ): List<WarmupSetPlan> {
        val isBodyweight = equipmentType == EquipmentType.BODYWEIGHT || workingWeight <= 0f
        if (isBodyweight) {
            return generateBodyweightWarmups(movementPattern, primaryMuscle)
        }

        val isIsolation = movementPattern in setOf(
            MovementPattern.ISOLATION_UPPER,
            MovementPattern.ISOLATION_LOWER,
            MovementPattern.CORE
        )
        val floorWeight = if (isBarbellExercise || equipmentType == EquipmentType.BARBELL) {
            barbellWeight
        } else {
            minIncrement
        }

        val cues = cuesForPattern(movementPattern, primaryMuscle)

        // Very light working weight: single focused feeder set
        if (workingWeight <= floorWeight * 1.15f) {
            return listOf(
                WarmupSetPlan(
                    setNumber = 1,
                    weight = floorWeight,
                    reps = if (isIsolation) 10 else 8,
                    percentOfWorking = ((floorWeight / workingWeight) * 100f).toInt().coerceIn(50, 100),
                    cue = cues.first
                )
            )
        }

        // Streamlined 2-set feeder ramp for isolations/core vs 3–4 set ramp for heavy compounds
        val rawPercentages = when {
            isIsolation -> listOf(
                Triple(0.55f, 10, cues.first),
                Triple(0.80f, 5, cues.third)
            )
            workingWeight >= floorWeight * 2.5f -> listOf(
                Triple(0.45f, 8, cues.first),
                Triple(0.65f, 5, cues.second),
                Triple(0.80f, 3, cues.third),
                Triple(0.90f, 1, cues.fourth)
            )
            else -> listOf(
                Triple(0.50f, 8, cues.first),
                Triple(0.72f, 4, cues.second),
                Triple(0.86f, 2, cues.third)
            )
        }

        val plans = mutableListOf<WarmupSetPlan>()
        var lastWeight = -1f

        rawPercentages.forEach { (pct, reps, cue) ->
            val target = (workingWeight * pct).coerceAtLeast(floorWeight)
            val rounded = PlateCalculator.roundToIncrement(target, minIncrement)
                .coerceAtLeast(floorWeight)
                .coerceAtMost((workingWeight - minIncrement).coerceAtLeast(floorWeight))

            if (rounded > lastWeight) {
                plans += WarmupSetPlan(
                    setNumber = plans.size + 1,
                    weight = rounded,
                    reps = reps,
                    percentOfWorking = ((rounded / workingWeight) * 100f).toInt().coerceIn(1, 99),
                    cue = cue
                )
                lastWeight = rounded
            }
        }

        return plans
    }

    private fun generateBodyweightWarmups(
        movementPattern: MovementPattern,
        primaryMuscle: MuscleGroup?
    ): List<WarmupSetPlan> {
        val cues = cuesForPattern(movementPattern, primaryMuscle)
        return listOf(
            WarmupSetPlan(
                setNumber = 1,
                weight = 0f,
                reps = 6,
                percentOfWorking = 50,
                cue = "Controlled tempo (3s eccentric) — ${cues.first.replaceFirstChar { it.lowercase() }}"
            ),
            WarmupSetPlan(
                setNumber = 2,
                weight = 0f,
                reps = 4,
                percentOfWorking = 75,
                cue = "Crisp full-ROM primer — stay completely fresh"
            )
        )
    }

    private data class PatternCues(
        val first: String,
        val second: String,
        val third: String,
        val fourth: String
    )

    private fun cuesForPattern(
        pattern: MovementPattern,
        primaryMuscle: MuscleGroup?
    ): PatternCues = when (pattern) {
        MovementPattern.HORIZONTAL_PUSH -> PatternCues(
            first = "Set shoulder blades & groove bar path to mid-chest",
            second = "Controlled 2s lower, drive feet firmly into floor",
            third = "Explosive concentric — lock in elbow angle",
            fourth = "Heavy feeler single — prime CNS without fatigue"
        )
        MovementPattern.VERTICAL_PUSH -> PatternCues(
            first = "Brace abs/glutes, groove clean vertical path past chin",
            second = "Smooth tempo, stack bar directly over midfoot",
            third = "Fast drive off shoulders, crisp lockout",
            fourth = "Potentiation single — stay tall & tight"
        )
        MovementPattern.HORIZONTAL_PULL -> PatternCues(
            first = "Feel full scapular stretch & controlled squeeze",
            second = "Lead with elbows toward hips, zero torso swing",
            third = "Crisp pull with 1s pause at peak contraction",
            fourth = "Primer rep — lock in upper-back tension"
        )
        MovementPattern.VERTICAL_PULL -> PatternCues(
            first = "Depress shoulder blades first, groove full overhead stretch",
            second = "Drive elbows down toward ribs, smooth negative",
            third = "Strong lat engagement, pause cleanly at chest",
            fourth = "Primer rep — zero grip fatigue"
        )
        MovementPattern.SQUAT -> PatternCues(
            first = "Open hips & ankles — brief 1s pause in bottom hole",
            second = "360° core brace, track knees evenly over toes",
            third = "Fast drive out of the bottom, balanced midfoot pressure",
            fourth = "Heavy walkout & crisp single — stay fresh"
        )
        MovementPattern.HINGE -> PatternCues(
            first = "Pack lats, sweep load close to legs, feel hamstring stretch",
            second = "Pull slack before lifting, lock hips smoothly at top",
            third = "Snappy hip drive, neutral spine throughout",
            fourth = "Potentiation single — crisp speed off floor"
        )
        MovementPattern.LUNGE -> PatternCues(
            first = "Dial stance balance & front-foot midfoot stability",
            second = "Smooth controlled descent, drive through front glute/quad",
            third = "Crisp unilateral primer reps — stay steady",
            fourth = "Quick feeler rep per side"
        )
        MovementPattern.ISOLATION_UPPER -> {
            val target = primaryMuscle?.displayName?.lowercase() ?: "target muscle"
            PatternCues(
                first = "Pump blood into $target with full controlled range",
                second = "Eliminate momentum — isolate peak contraction",
                third = "Feeler reps to dial in mind-muscle connection",
                fourth = "Ready for working load"
            )
        }
        MovementPattern.ISOLATION_LOWER -> {
            val target = primaryMuscle?.displayName?.lowercase() ?: "target muscle"
            PatternCues(
                first = "Warm joints & stretch $target smoothly",
                second = "Control the eccentric, pause at peak squeeze",
                third = "Short feeler reps — zero burn before set 1",
                fourth = "Ready for working load"
            )
        }
        MovementPattern.CORE -> PatternCues(
            first = "Exhale ribs down, groove spinal flexion / anti-rotation",
            second = "Controlled brace under tension",
            third = "Quick primer reps — stay crisp",
            fourth = "Ready for working sets"
        )
        MovementPattern.CARDIO_LISS, MovementPattern.CARDIO_HIIT -> PatternCues(
            first = "Easy rhythmic cadence to raise heart rate gradually",
            second = "Build toward target working effort",
            third = "Short pace pickup",
            fourth = "Ready to begin"
        )
    }
}
