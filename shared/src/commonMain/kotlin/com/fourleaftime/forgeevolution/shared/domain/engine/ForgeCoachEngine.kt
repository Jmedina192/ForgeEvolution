package com.fourleaftime.forgeevolution.shared.domain.engine

import com.fourleaftime.forgeevolution.shared.data.local.ExerciseWithMuscles
import com.fourleaftime.forgeevolution.shared.data.local.ProgramEntity
import com.fourleaftime.forgeevolution.shared.data.local.UserProfileEntity
import com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayWithExercises
import com.fourleaftime.forgeevolution.shared.model.CoachEngineMode
import com.fourleaftime.forgeevolution.shared.model.MusclePriority
import com.fourleaftime.forgeevolution.shared.model.TrainingArchetype
import com.fourleaftime.forgeevolution.shared.model.WeightUnit
import kotlin.math.abs
import kotlin.math.roundToInt

enum class CoachActionType {
    OPEN_COACH_CHAT,
    START_NEXT_WORKOUT,
    RESUME_WORKOUT,
    OPEN_BODY_MAP,
    OPEN_PROGRAM_BUILDER,
    OPEN_COACH_INTRO,
    OPEN_ENGINE_PICKER
}

data class CoachSuggestedAction(
    val label: String,
    val type: CoachActionType,
    val workoutDayId: Long? = null
)

data class CoachContextSnapshot(
    val userProfile: UserProfileEntity?,
    val activeProgram: ProgramEntity?,
    val nextWorkoutDay: WorkoutDayWithExercises?,
    val hasActiveSession: Boolean,
    val activeSessionTitle: String?,
    val weeklyVolumes: List<MuscleVolumeStatus>,
    val recentCompletedSessions: Int,
    val latestWeightDisplay: Float? = null,
    val hourOfDay: Int = 12,
    val programDays: List<WorkoutDayWithExercises> = emptyList(),
    val exerciseCatalog: List<ExerciseWithMuscles> = emptyList()
)

data class CoachGreeting(
    val headline: String,
    val subheadline: String,
    val goalWeightSummary: String?,
    val archetype: TrainingArchetype,
    val engineMode: CoachEngineMode,
    val quickActions: List<CoachSuggestedAction>
)

data class CoachReply(
    val message: String,
    val engineBadge: String,
    val suggestedActions: List<CoachSuggestedAction> = emptyList(),
    val proposedPlanChanges: List<CoachPlanChange> = emptyList()
)

/**
 * Pure Kotlin Multiplatform coaching engine that inspects live training data
 * (archetype, current/goal weight, 22-muscle weekly volume, upcoming session)
 * to deliver personalized greetings, 100% offline smart coaching, and Cloud/Nano system prompts.
 */
object ForgeCoachEngine {

    val defaultPromptChips: List<String> = listOf(
        "Swap workout with rest day",
        "Make today's workout lighter",
        "What should I train today?",
        "Which muscles are lagging?",
        "Check my goal weight"
    )

    fun buildGreeting(snapshot: CoachContextSnapshot): CoachGreeting {
        val profile = snapshot.userProfile
        val archetype = profile?.trainingArchetype ?: TrainingArchetype.BODYBUILDER
        val engineMode = profile?.coachEngineMode ?: CoachEngineMode.OFFLINE_SMART
        val firstName = profile?.displayName
            ?.trim()
            ?.takeIf { it.isNotEmpty() && !it.equals("Forge Athlete", ignoreCase = true) }
            ?.substringBefore(" ")

        val salutation = when (snapshot.hourOfDay) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..21 -> "Good evening"
            else -> "Late-night grind"
        }
        val headline = if (firstName != null) "$salutation, $firstName" else "$salutation, Athlete"

        val goalWeightSummary = formatGoalWeightProgress(profile, snapshot.latestWeightDisplay)

        val underMuscles = laggingEmphasizedMuscles(snapshot.weeklyVolumes)
        val nextDay = snapshot.nextWorkoutDay?.day

        val subheadline = when {
            snapshot.hasActiveSession ->
                "You have \"${snapshot.activeSessionTitle ?: "Active Workout"}\" in progress. Want to jump back in or adjust anything?"
            nextDay != null && !nextDay.isRestDay ->
                "Next up: ${nextDay.name} (${snapshot.nextWorkoutDay.exercises.size} lifts). Need help warming up, scaling intensity, or swapping a lift?"
            underMuscles.isNotEmpty() ->
                "Your ${underMuscles.take(2).joinToString(" & ") { it.muscleGroup.displayName }} could use more volume this week. How can I help?"
            snapshot.activeProgram == null ->
                "Let's dial in your stats, goal weight, and ${archetype.shortLabel} training plan whenever you're ready."
            else ->
                "Ready to train like a ${archetype.displayName}? Ask me about today's plan, recovery, or muscle balance."
        }

        val actions = buildList {
            add(CoachSuggestedAction("Ask Coach", CoachActionType.OPEN_COACH_CHAT))
            when {
                snapshot.hasActiveSession ->
                    add(CoachSuggestedAction("Resume Workout", CoachActionType.RESUME_WORKOUT))
                nextDay != null && !nextDay.isRestDay ->
                    add(
                        CoachSuggestedAction(
                            label = "Start ${nextDay.name.substringBefore(" ·")}",
                            type = CoachActionType.START_NEXT_WORKOUT,
                            workoutDayId = nextDay.id
                        )
                    )
                else ->
                    add(CoachSuggestedAction("Build Program", CoachActionType.OPEN_PROGRAM_BUILDER))
            }
            add(CoachSuggestedAction("Stats & Goal", CoachActionType.OPEN_COACH_INTRO))
        }

        return CoachGreeting(
            headline = headline,
            subheadline = subheadline,
            goalWeightSummary = goalWeightSummary,
            archetype = archetype,
            engineMode = engineMode,
            quickActions = actions
        )
    }

    fun respondOffline(
        userPrompt: String,
        snapshot: CoachContextSnapshot,
        engineBadgeOverride: String? = null
    ): CoachReply {
        val q = userPrompt.lowercase().trim()
        val profile = snapshot.userProfile
        val archetype = profile?.trainingArchetype ?: TrainingArchetype.BODYBUILDER
        val badge = engineBadgeOverride ?: CoachEngineMode.OFFLINE_SMART.shortBadge
        val nextDay = snapshot.nextWorkoutDay
        val lagging = laggingEmphasizedMuscles(snapshot.weeklyVolumes)

        // First check if the athlete asked to edit their workout plan directly
        val inferredEdits = CoachPlanEditor.inferChangesFromPrompt(
            userPrompt = userPrompt,
            programDays = snapshot.programDays,
            catalog = snapshot.exerciseCatalog
        )
        if (inferredEdits.isNotEmpty()) {
            val bullets = inferredEdits.joinToString("\n") { "• ${it.summary}" }
            return CoachReply(
                message = "Got it! I prepared this update for your active program:\n\n$bullets\n\nReview it below and tap Apply to update your schedule right away.",
                engineBadge = badge,
                proposedPlanChanges = inferredEdits
            )
        }

        return when {
            listOf("today", "train", "workout", "next", "session", "do now").any { it in q } -> {
                val msg = when {
                    snapshot.hasActiveSession ->
                        "You already have \"${snapshot.activeSessionTitle ?: "Active Session"}\" running! Finish your remaining working sets cleanly, use the Warm-Up button on any new movement, and hit your target RIR."
                    nextDay != null && !nextDay.day.isRestDay -> {
                        val liftNames = nextDay.exercises
                            .sortedBy { it.prescription.sortOrder }
                            .take(4)
                            .joinToString(", ") { it.exerciseWithMuscles.exercise.name }
                        "Your next session is **${nextDay.day.name}** (${nextDay.exercises.size} exercises: $liftNames).\n\n" +
                            "Coach cue for ${archetype.displayName}: ${archetype.coachingStyleNote}"
                    }
                    else ->
                        "You don't have an active training day scheduled yet. Open the Program Builder and I'll tailor a ${archetype.displayName} split around your gym equipment."
                }
                val actions = buildList {
                    if (snapshot.hasActiveSession) {
                        add(CoachSuggestedAction("Resume Workout", CoachActionType.RESUME_WORKOUT))
                    } else if (nextDay != null && !nextDay.day.isRestDay) {
                        add(CoachSuggestedAction("Start ${nextDay.day.name.substringBefore(" ·")}", CoachActionType.START_NEXT_WORKOUT, nextDay.day.id))
                    } else {
                        add(CoachSuggestedAction("Build Program", CoachActionType.OPEN_PROGRAM_BUILDER))
                    }
                }
                CoachReply(msg, badge, actions)
            }

            listOf("lag", "weak", "muscle", "volume", "under", "missing", "balance", "body map").any { it in q } -> {
                val msg = if (lagging.isEmpty()) {
                    "Your 7-day volume looks solid across your priority muscles! Check the Levels Body Map to inspect individual muscle history or boost a specific area."
                } else {
                    val breakdown = lagging.take(4).joinToString("\n") { st ->
                        val gap = (st.optimalMinSets - st.completedSets).coerceAtLeast(0.5)
                        "• ${st.muscleGroup.displayName}: ${formatShortNum(st.completedSets)}/${st.optimalMinSets.roundToInt()} min sets (~${formatShortNum(gap)} sets needed)"
                    }
                    "Here are your highest-priority muscles currently below weekly target:\n\n$breakdown\n\nTap any muscle on the Body Map to see what workouts hit it or toggle More Focus."
                }
                CoachReply(
                    message = msg,
                    engineBadge = badge,
                    suggestedActions = listOf(CoachSuggestedAction("Open Body Map", CoachActionType.OPEN_BODY_MAP))
                )
            }

            listOf("weight", "goal", "cut", "bulk", "lean", "gain", "lose", "diet", "calorie", "macro").any { it in q } -> {
                val unit = profile?.preferredUnit ?: WeightUnit.LB
                val currentDisplay = snapshot.latestWeightDisplay ?: profile?.bodyWeightKg?.let { kgToDisplay(it, unit) }
                val goalDisplay = profile?.goalWeightKg?.let { kgToDisplay(it, unit) }

                val msg = if (currentDisplay != null && goalDisplay != null) {
                    val diff = goalDisplay - currentDisplay
                    val absDiff = abs(diff)
                    val unitLbl = unit.symbol
                    when {
                        absDiff < 1.5f ->
                            "You're right around your goal weight (${formatShortNum(currentDisplay.toDouble())} $unitLbl vs. ${formatShortNum(goalDisplay.toDouble())} $unitLbl)! Focus on recomposition: keep protein high (~0.8–1.0g/lb) and push progressive overload on your ${archetype.shortLabel} lifts."
                        diff < 0f -> {
                            val weeklyRate = if (unit == WeightUnit.LB) 1.0 else 0.45
                            val estWeeks = (absDiff / weeklyRate).roundToInt().coerceAtLeast(1)
                            "Current: ${formatShortNum(currentDisplay.toDouble())} $unitLbl → Goal: ${formatShortNum(goalDisplay.toDouble())} $unitLbl (${formatShortNum(absDiff.toDouble())} $unitLbl to lose).\n\n" +
                                "• Sustainable pace: ~${formatShortNum(weeklyRate)} $unitLbl/week (~$estWeeks weeks).\n" +
                                "• Keep lifting intensity high (1–3 RIR) so you preserve muscle while cutting, and pair with daily steps / Zone 2 cardio."
                        }
                        else -> {
                            val weeklyRate = if (unit == WeightUnit.LB) 0.5 else 0.25
                            val estWeeks = (absDiff / weeklyRate).roundToInt().coerceAtLeast(1)
                            "Current: ${formatShortNum(currentDisplay.toDouble())} $unitLbl → Goal: ${formatShortNum(goalDisplay.toDouble())} $unitLbl (+${formatShortNum(absDiff.toDouble())} $unitLbl lean gain).\n\n" +
                                "• Lean bulk pace: ~${formatShortNum(weeklyRate)} $unitLbl/week (~$estWeeks weeks) to maximize muscle with minimal fat gain.\n" +
                                "• Focus on hitting your weekly optimal set zones and sleeping 7.5–8.5 hrs."
                        }
                    }
                } else {
                    "You haven't set a Goal Weight yet! Tap below to add your target weight and I'll calculate a realistic weekly pace for your ${archetype.displayName} plan."
                }
                CoachReply(
                    message = msg,
                    engineBadge = badge,
                    suggestedActions = listOf(CoachSuggestedAction("Update Stats & Goal", CoachActionType.OPEN_COACH_INTRO))
                )
            }

            listOf("tired", "sore", "fatigue", "exhaust", "low energy", "recovery", "deload", "hurt", "sleep").any { it in q } -> {
                val msg = "Smart call listening to your body. Here's how to run a **Low-Energy / Auto-Regulated Session** without losing momentum:\n\n" +
                    "• Keep your main movement weight the same, but **cut working sets by 1** per exercise.\n" +
                    "• Stay at **3–4 RIR** (leave 3–4 clean reps in reserve) instead of grinding near failure.\n" +
                    "• Use the **Warm-Up** mobility drills first—if you feel better after ramp set 2, run the normal plan; if still drained, stop early and prioritize sleep + hydration."
                val actions = buildList {
                    if (nextDay != null && !nextDay.day.isRestDay && !snapshot.hasActiveSession) {
                        add(CoachSuggestedAction("Start Lighter Session", CoachActionType.START_NEXT_WORKOUT, nextDay.day.id))
                    }
                }
                CoachReply(msg, badge, actions)
            }

            listOf("archetype", "combat", "athlete", "bodybuild", "powerlift", "strength", "hybrid", "style", "tip").any { it in q } -> {
                val focusList = archetype.emphasizedMuscles.joinToString(", ") { it.displayName }
                val msg = "Your current training style is **${archetype.displayName}**.\n\n" +
                    "• Strategy: ${archetype.coachingStyleNote}\n" +
                    "• Key emphasized muscles: $focusList.\n\n" +
                    "Want to switch aspirations (e.g., Combat Athlete, Athlete, Bodybuilder, Strength, or Hybrid) or rebuild your split?"
                CoachReply(
                    message = msg,
                    engineBadge = badge,
                    suggestedActions = listOf(
                        CoachSuggestedAction("Change Aspiration", CoachActionType.OPEN_COACH_INTRO),
                        CoachSuggestedAction("Program Builder", CoachActionType.OPEN_PROGRAM_BUILDER)
                    )
                )
            }

            listOf("engine", "gemini", "cloud", "nano", "offline", "ai model", "switch ai").any { it in q } -> {
                val mode = profile?.coachEngineMode ?: CoachEngineMode.OFFLINE_SMART
                CoachReply(
                    message = "You're currently using **${mode.displayName}**. You can switch anytime between Offline Smart Coach, On-Device Gemini Nano, and Cloud Gemini API—with all pros & cons shown side-by-side.",
                    engineBadge = badge,
                    suggestedActions = listOf(CoachSuggestedAction("Choose AI Engine", CoachActionType.OPEN_ENGINE_PICKER))
                )
            }

            else -> {
                val nextSummary = nextDay?.day?.name?.let { "Next workout: $it." } ?: "No program built yet."
                val goalSummary = formatGoalWeightProgress(profile, snapshot.latestWeightDisplay)
                    ?.let { " Goal track: $it." }
                    .orEmpty()
                CoachReply(
                    message = "Got it! As your **${archetype.displayName}** coach, here's where you stand: $nextSummary$goalSummary\n\n" +
                        "Ask me about **today's workout**, **lagging muscles**, **goal weight pace**, **low-energy adjustments**, or **training tips**—or switch to **Cloud Gemini** in Coach Engine settings for open-ended Q&A.",
                    engineBadge = badge,
                    suggestedActions = buildList {
                        if (nextDay != null && !nextDay.day.isRestDay && !snapshot.hasActiveSession) {
                            add(CoachSuggestedAction("Start ${nextDay.day.name.substringBefore(" ·")}", CoachActionType.START_NEXT_WORKOUT, nextDay.day.id))
                        }
                        add(CoachSuggestedAction("Choose AI Engine", CoachActionType.OPEN_ENGINE_PICKER))
                    }
                )
            }
        }
    }

    fun buildCloudSystemPrompt(snapshot: CoachContextSnapshot): String {
        val profile = snapshot.userProfile
        val archetype = profile?.trainingArchetype ?: TrainingArchetype.BODYBUILDER
        val unit = profile?.preferredUnit ?: WeightUnit.LB
        val weightLine = formatGoalWeightProgress(profile, snapshot.latestWeightDisplay) ?: "Not set"
        val nextDayName = snapshot.nextWorkoutDay?.day?.name ?: "None scheduled"
        val lagging = laggingEmphasizedMuscles(snapshot.weeklyVolumes)
            .take(4)
            .joinToString(", ") { "${it.muscleGroup.displayName} (${formatShortNum(it.completedSets)}/${it.optimalMinSets.roundToInt()})" }
            .ifBlank { "All priority muscles on track" }

        val editingSection = CoachPlanEditor.buildProgramEditingPromptSection(
            programDays = snapshot.programDays,
            catalog = snapshot.exerciseCatalog,
            compact = false
        )

        return """
            You are Forge Coach, a concise, evidence-based strength & conditioning coach inside the Forge Evolution app.
            Athlete profile:
            - Training aspiration: ${archetype.displayName} (${archetype.subtitle})
            - Preferred unit: ${unit.symbol}
            - Weight & Goal: $weightLine
            - Active program: ${snapshot.activeProgram?.name ?: "None"}
            - Next workout day: $nextDayName
            - Lagging muscles (7-day sets): $lagging
            Keep answers practical, encouraging, structured with short bullets, and under 140 words.
            $editingSection
        """.trimIndent()
    }

    /**
     * Builds a clean, self-contained coaching prompt pre-loaded with live Forge Evolution
     * athlete stats, goal weight, workout split, and lagging muscles so the user can hand it
     * straight into their own signed-in AI app (Gemini, ChatGPT, Claude, Perplexity) with 1 tap.
     */
    fun buildExternalAiHandoffPrompt(
        userQuestion: String,
        snapshot: CoachContextSnapshot
    ): String {
        val profile = snapshot.userProfile
        val archetype = profile?.trainingArchetype ?: TrainingArchetype.BODYBUILDER
        val unit = profile?.preferredUnit ?: WeightUnit.LB
        val heightLine = if (profile != null) {
            if (unit == WeightUnit.LB) {
                val totalIn = (profile.heightCm / 2.54f).roundToInt()
                "${totalIn / 12}'${totalIn % 12}\""
            } else {
                "${profile.heightCm.roundToInt()} cm"
            }
        } else "Not set"
        val weightLine = formatGoalWeightProgress(profile, snapshot.latestWeightDisplay) ?: "Not set"
        val nextDay = snapshot.nextWorkoutDay
        val nextWorkoutLine = if (nextDay != null && !nextDay.day.isRestDay) {
            val lifts = nextDay.exercises.sortedBy { it.prescription.sortOrder }
                .take(6)
                .joinToString(", ") { it.exerciseWithMuscles.exercise.name }
            "${nextDay.day.name} ($lifts)"
        } else {
            "None scheduled"
        }
        val lagging = laggingEmphasizedMuscles(snapshot.weeklyVolumes)
            .take(4)
            .joinToString(", ") { "${it.muscleGroup.displayName} (${formatShortNum(it.completedSets)}/${it.optimalMinSets.roundToInt()} sets)" }
            .ifBlank { "All priority muscles on track" }

        val question = userQuestion.trim().ifEmpty {
            "Review my current stats, training style, and upcoming workout — what should I focus on today?"
        }

        return """
            Act as my strength & conditioning coach. Here is my live profile from Forge Evolution:
            - Training style: ${archetype.displayName}
            - Height: $heightLine | Weight & Goal: $weightLine
            - Program: ${snapshot.activeProgram?.name ?: "Building new program"}
            - Next workout: $nextWorkoutLine
            - Lagging muscles this week: $lagging

            My question: $question
        """.trimIndent()
    }

    fun formatGoalWeightProgress(profile: UserProfileEntity?, latestWeightDisplay: Float?): String? {
        if (profile == null) return null
        val unit = profile.preferredUnit
        val current = latestWeightDisplay ?: kgToDisplay(profile.bodyWeightKg, unit)
        val goal = profile.goalWeightKg?.let { kgToDisplay(it, unit) } ?: return "${formatShortNum(current.toDouble())} ${unit.symbol}"
        val diff = goal - current
        val trend = when {
            abs(diff) < 1.5f -> "At goal"
            diff < 0f -> "${formatShortNum(abs(diff).toDouble())} ${unit.symbol} to cut"
            else -> "+${formatShortNum(diff.toDouble())} ${unit.symbol} to gain"
        }
        return "${formatShortNum(current.toDouble())} → ${formatShortNum(goal.toDouble())} ${unit.symbol} ($trend)"
    }

    private fun laggingEmphasizedMuscles(volumes: List<MuscleVolumeStatus>): List<MuscleVolumeStatus> {
        return volumes
            .filter { it.completedSets < it.optimalMinSets }
            .sortedWith(
                compareByDescending<MuscleVolumeStatus> { it.priority == MusclePriority.EMPHASIZE }
                    .thenBy { it.completedSets / it.optimalMinSets.coerceAtLeast(1.0) }
            )
    }

    private fun kgToDisplay(kg: Float, unit: WeightUnit): Float {
        return if (unit == WeightUnit.LB) kg * 2.20462f else kg
    }

    private fun formatShortNum(value: Double): String {
        val rounded = (value * 10.0).roundToInt() / 10.0
        return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
    }
}
