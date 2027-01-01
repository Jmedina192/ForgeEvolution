package com.fourleaftime.forgeevolution.shared.domain.engine

import com.fourleaftime.forgeevolution.shared.data.local.ExerciseWithMuscles
import com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayWithExercises
import com.fourleaftime.forgeevolution.shared.model.MuscleGroup
import com.fourleaftime.forgeevolution.shared.model.MusclePriority

/**
 * Equipment-verified, concrete workout plan modifications proposed by Forge AI Coach.
 * Every change is shown transparently to the user with a 1-tap "Apply to Program" button.
 */
sealed class CoachPlanChange {
    abstract val summary: String

    data class SwapDays(
        val firstDayId: Long,
        val secondDayId: Long,
        val firstDayLabel: String,
        val secondDayLabel: String
    ) : CoachPlanChange() {
        override val summary: String = "Swap $firstDayLabel ↔ $secondDayLabel"
    }

    data class MakeDayRest(
        val workoutDayId: Long,
        val dayLabel: String
    ) : CoachPlanChange() {
        override val summary: String = "Convert $dayLabel into Rest & Recovery"
    }

    data class SwapExercise(
        val workoutDayId: Long,
        val dayLabel: String,
        val oldExerciseId: String,
        val oldExerciseName: String,
        val newExerciseId: String,
        val newExerciseName: String
    ) : CoachPlanChange() {
        override val summary: String = "Swap $oldExerciseName → $newExerciseName ($dayLabel)"
    }

    data class AddExercise(
        val workoutDayId: Long,
        val dayLabel: String,
        val exerciseId: String,
        val exerciseName: String,
        val targetSets: Int = 3,
        val repRangeMin: Int = 8,
        val repRangeMax: Int = 12,
        val targetRir: Int = 2,
        val restSeconds: Int = 90
    ) : CoachPlanChange() {
        override val summary: String =
            "Add $exerciseName (${targetSets}×$repRangeMin–$repRangeMax @ $targetRir RIR) to $dayLabel"
    }

    data class RemoveExercise(
        val workoutDayId: Long,
        val dayLabel: String,
        val exerciseId: String,
        val exerciseName: String
    ) : CoachPlanChange() {
        override val summary: String = "Remove $exerciseName from $dayLabel"
    }

    data class TuneExercisePrescription(
        val workoutDayId: Long,
        val dayLabel: String,
        val exerciseId: String,
        val exerciseName: String,
        val targetSets: Int,
        val repRangeMin: Int,
        val repRangeMax: Int,
        val targetRir: Int,
        val restSeconds: Int
    ) : CoachPlanChange() {
        override val summary: String =
            "Update $exerciseName → ${targetSets}×$repRangeMin–$repRangeMax @ $targetRir RIR ($dayLabel)"
    }

    data class AdjustDayIntensity(
        val workoutDayId: Long,
        val dayLabel: String,
        val setsDelta: Int,
        val rirDelta: Int
    ) : CoachPlanChange() {
        override val summary: String = buildString {
            append("Tune $dayLabel: ")
            val parts = buildList {
                if (setsDelta != 0) add("${if (setsDelta > 0) "+" else ""}$setsDelta set/lift")
                if (rirDelta != 0) add("${if (rirDelta > 0) "+" else ""}$rirDelta RIR")
            }
            append(parts.joinToString(", "))
        }
    }

    data class SetMusclePriority(
        val muscleGroup: MuscleGroup,
        val priority: MusclePriority
    ) : CoachPlanChange() {
        override val summary: String = "Set ${muscleGroup.displayName} → ${priority.displayName}"
    }
}

data class ParsedAiCoachPlanResponse(
    val cleanMessage: String,
    val proposedChanges: List<CoachPlanChange>
)

/**
 * Pure Kotlin Multiplatform AI Plan Editor:
 * - Builds compact program context & ACTION protocol for Cloud AI & On-Device Gemini Nano
 * - Parses and strictly validates AI-emitted ACTION: lines against real program days & catalog exercises
 * - Infers natural-language plan changes locally (100% offline & fallback when AI omits ACTION tags)
 */
object CoachPlanEditor {

    fun buildProgramEditingPromptSection(
        programDays: List<WorkoutDayWithExercises>,
        catalog: List<ExerciseWithMuscles>,
        compact: Boolean = false
    ): String {
        if (programDays.isEmpty()) return ""
        val daysSummary = programDays.sortedBy { it.day.dayOrder }.joinToString("\n") { d ->
            if (d.day.isRestDay) {
                "Day ${d.day.dayOrder}: REST (${d.day.name})"
            } else {
                val exStr = d.exercises.sortedBy { it.prescription.sortOrder }
                    .joinToString(", ") { ex ->
                        "${ex.exerciseWithMuscles.exercise.name} [${ex.exerciseWithMuscles.exercise.id}] ${ex.prescription.targetSets}x${ex.prescription.repRangeMin}-${ex.prescription.repRangeMax}@${ex.prescription.targetRir}RIR"
                    }
                "Day ${d.day.dayOrder}: ${d.day.name} -> $exStr"
            }
        }

        val sampleCatalog = if (!compact && catalog.isNotEmpty()) {
            val usedIds = programDays.flatMap { it.exercises }.map { it.exerciseWithMuscles.exercise.id }.toSet()
            catalog.filter { !it.exercise.movementPattern.isCardio && it.exercise.id !in usedIds }
                .take(40)
                .joinToString(", ") { "${it.exercise.name} [${it.exercise.id}]" }
        } else ""

        return buildString {
            appendLine()
            appendLine("Active Schedule:")
            appendLine(daysSummary)
            if (sampleCatalog.isNotEmpty()) {
                appendLine("Catalog Alternatives: $sampleCatalog")
            }
            appendLine()
            appendLine("PLAN EDITING CAPABILITY:")
            appendLine("When the athlete asks to modify their workout plan (swap a workout with a rest day, swap/add/remove an exercise, adjust sets/reps/RIR, make a day a rest day, deload/shorten a day, or change muscle focus), explain your edit briefly AND append one or more exact ACTION lines at the very end:")
            appendLine("ACTION: SWAP_DAYS | <dayOrderA> | <dayOrderB>")
            appendLine("ACTION: MAKE_REST | <dayOrder>")
            appendLine("ACTION: SWAP_EXERCISE | <dayOrder> | <oldExerciseNameOrId> | <newExerciseNameOrId>")
            appendLine("ACTION: ADD_EXERCISE | <dayOrder> | <exerciseNameOrId> | <sets> | <repMin>-<repMax> | <rir>")
            appendLine("ACTION: REMOVE_EXERCISE | <dayOrder> | <exerciseNameOrId>")
            appendLine("ACTION: TUNE_EXERCISE | <dayOrder> | <exerciseNameOrId> | <sets> | <repMin>-<repMax> | <rir>")
            appendLine("ACTION: TUNE_DAY | <dayOrder> | <setsDelta> | <rirDelta>")
            appendLine("ACTION: MUSCLE_PRIORITY | <MuscleGroupName> | <EMPHASIZE|NORMAL|DEPRIORITIZE>")
            appendLine("Only emit ACTION lines when the user actually wants to change their plan.")
        }
    }

    /**
     * Extracts structured ACTION: lines emitted by Cloud AI or Gemini Nano, strips them from the
     * visible chat prose, and validates every target day & exercise against real Room records.
     */
    fun parseAiActionResponse(
        rawResponse: String,
        programDays: List<WorkoutDayWithExercises>,
        catalog: List<ExerciseWithMuscles>
    ): ParsedAiCoachPlanResponse {
        val visibleLines = mutableListOf<String>()
        val changes = mutableListOf<CoachPlanChange>()
        val sortedDays = programDays.sortedBy { it.day.dayOrder }

        rawResponse.lines().forEach { line ->
            val trimmed = line.trim().removePrefix("-").removePrefix("*").trim().replace("**", "").trim('`')
            if (trimmed.startsWith("ACTION:", ignoreCase = true)) {
                val payload = trimmed.substringAfter(":").trim()
                parseSingleActionLine(payload, sortedDays, catalog)?.let { changes += it }
            } else {
                visibleLines += line
            }
        }

        val cleanText = visibleLines.joinToString("\n").trim()
        return ParsedAiCoachPlanResponse(
            cleanMessage = cleanText.ifEmpty {
                if (changes.isNotEmpty()) {
                    "I've prepared your requested workout plan update below. Tap Apply to save it to your schedule!"
                } else {
                    rawResponse.trim()
                }
            },
            proposedChanges = changes.distinctBy { it.summary }
        )
    }

    private fun parseSingleActionLine(
        payload: String,
        sortedDays: List<WorkoutDayWithExercises>,
        catalog: List<ExerciseWithMuscles>
    ): CoachPlanChange? {
        val parts = payload.split("|").map { it.trim() }
        if (parts.size < 2) return null
        val cmd = parts[0].uppercase()

        return when (cmd) {
            "SWAP_DAYS" -> {
                if (parts.size < 3) return null
                val dayA = resolveDay(parts[1], sortedDays) ?: return null
                val dayB = resolveDay(parts[2], sortedDays) ?: return null
                if (dayA.day.id == dayB.day.id) return null
                CoachPlanChange.SwapDays(
                    firstDayId = dayA.day.id,
                    secondDayId = dayB.day.id,
                    firstDayLabel = formatDayLabel(dayA),
                    secondDayLabel = formatDayLabel(dayB)
                )
            }

            "MAKE_REST" -> {
                val day = resolveDay(parts[1], sortedDays) ?: return null
                if (day.day.isRestDay) return null
                CoachPlanChange.MakeDayRest(
                    workoutDayId = day.day.id,
                    dayLabel = formatDayLabel(day)
                )
            }

            "SWAP_EXERCISE" -> {
                if (parts.size < 4) return null
                val targetDay = resolveDay(parts[1], sortedDays)
                val matchPair = findExistingExercise(parts[2], targetDay, sortedDays) ?: return null
                val (day, oldEx) = matchPair
                val existingIds = day.exercises.map { it.exerciseWithMuscles.exercise.id }.toSet()
                val newEx = findCatalogExercise(parts[3], catalog, excludeIds = existingIds)
                    ?: pickBestAlternative(oldEx.exerciseWithMuscles, catalog, existingIds, jointFriendly = false)
                    ?: return null
                CoachPlanChange.SwapExercise(
                    workoutDayId = day.day.id,
                    dayLabel = formatDayLabel(day),
                    oldExerciseId = oldEx.exerciseWithMuscles.exercise.id,
                    oldExerciseName = oldEx.exerciseWithMuscles.exercise.name,
                    newExerciseId = newEx.exercise.id,
                    newExerciseName = newEx.exercise.name
                )
            }

            "ADD_EXERCISE" -> {
                if (parts.size < 3) return null
                val day = resolveDay(parts[1], sortedDays)?.takeIf { !it.day.isRestDay }
                    ?: sortedDays.firstOrNull { !it.day.isRestDay }
                    ?: return null
                val existingIds = day.exercises.map { it.exerciseWithMuscles.exercise.id }.toSet()
                val newEx = findCatalogExercise(parts[2], catalog, excludeIds = existingIds) ?: return null
                val sets = parts.getOrNull(3)?.toIntOrNull()?.coerceIn(1, 6) ?: 3
                val (repMin, repMax) = parseRepRange(parts.getOrNull(4)) ?: (8 to 12)
                val rir = parts.getOrNull(5)?.toIntOrNull()?.coerceIn(0, 5) ?: 2
                CoachPlanChange.AddExercise(
                    workoutDayId = day.day.id,
                    dayLabel = formatDayLabel(day),
                    exerciseId = newEx.exercise.id,
                    exerciseName = newEx.exercise.name,
                    targetSets = sets,
                    repRangeMin = repMin,
                    repRangeMax = repMax,
                    targetRir = rir
                )
            }

            "REMOVE_EXERCISE" -> {
                if (parts.size < 3) return null
                val targetDay = resolveDay(parts[1], sortedDays)
                val matchPair = findExistingExercise(parts[2], targetDay, sortedDays) ?: return null
                val (day, oldEx) = matchPair
                CoachPlanChange.RemoveExercise(
                    workoutDayId = day.day.id,
                    dayLabel = formatDayLabel(day),
                    exerciseId = oldEx.exerciseWithMuscles.exercise.id,
                    exerciseName = oldEx.exerciseWithMuscles.exercise.name
                )
            }

            "TUNE_EXERCISE" -> {
                if (parts.size < 4) return null
                val targetDay = resolveDay(parts[1], sortedDays)
                val matchPair = findExistingExercise(parts[2], targetDay, sortedDays) ?: return null
                val (day, detail) = matchPair
                val p = detail.prescription
                val sets = parts.getOrNull(3)?.toIntOrNull()?.coerceIn(1, 8) ?: p.targetSets
                val (repMin, repMax) = parseRepRange(parts.getOrNull(4)) ?: (p.repRangeMin to p.repRangeMax)
                val rir = parts.getOrNull(5)?.toIntOrNull()?.coerceIn(0, 6) ?: p.targetRir
                CoachPlanChange.TuneExercisePrescription(
                    workoutDayId = day.day.id,
                    dayLabel = formatDayLabel(day),
                    exerciseId = detail.exerciseWithMuscles.exercise.id,
                    exerciseName = detail.exerciseWithMuscles.exercise.name,
                    targetSets = sets,
                    repRangeMin = repMin,
                    repRangeMax = repMax,
                    targetRir = rir,
                    restSeconds = p.restSeconds
                )
            }

            "TUNE_DAY" -> {
                if (parts.size < 4) return null
                val day = resolveDay(parts[1], sortedDays)?.takeIf { !it.day.isRestDay }
                    ?: sortedDays.firstOrNull { !it.day.isRestDay }
                    ?: return null
                val setsDelta = parts[2].toIntOrNull()?.coerceIn(-2, 2) ?: 0
                val rirDelta = parts[3].toIntOrNull()?.coerceIn(-2, 2) ?: 0
                if (setsDelta == 0 && rirDelta == 0) return null
                CoachPlanChange.AdjustDayIntensity(
                    workoutDayId = day.day.id,
                    dayLabel = formatDayLabel(day),
                    setsDelta = setsDelta,
                    rirDelta = rirDelta
                )
            }

            "MUSCLE_PRIORITY" -> {
                if (parts.size < 3) return null
                val muscle = resolveMuscleGroup(parts[1]) ?: return null
                val prio = when (parts[2].uppercase()) {
                    "EMPHASIZE", "MORE", "HIGH", "FOCUS" -> MusclePriority.EMPHASIZE
                    "DEPRIORITIZE", "LESS", "LOW" -> MusclePriority.DEPRIORITIZE
                    else -> MusclePriority.NORMAL
                }
                CoachPlanChange.SetMusclePriority(muscle, prio)
            }

            else -> null
        }
    }

    /**
     * Natural-language intent detector that works 100% offline AND serves as a safety net
     * when an AI model replies in prose without emitting ACTION: lines.
     */
    fun inferChangesFromPrompt(
        userPrompt: String,
        programDays: List<WorkoutDayWithExercises>,
        catalog: List<ExerciseWithMuscles>
    ): List<CoachPlanChange> {
        val q = userPrompt.lowercase().trim()
        if (q.isEmpty()) return emptyList()
        val sortedDays = programDays.sortedBy { it.day.dayOrder }
        val changes = mutableListOf<CoachPlanChange>()

        // 1. Swap workout day with rest day (or swap two numbered days: "swap day 2 and day 4")
        val wantsSwap = listOf("swap", "switch", "move", "trade").any { it in q }
        val mentionsRest = "rest" in q || "off day" in q || "recovery day" in q
        if (wantsSwap && sortedDays.size >= 2) {
            val dayNumbers = Regex("""\bday\s*(\d+)\b""").findAll(q)
                .mapNotNull { it.groupValues[1].toIntOrNull() }
                .distinct()
                .toList()

            if (dayNumbers.size >= 2) {
                val d1 = sortedDays.firstOrNull { it.day.dayOrder == dayNumbers[0] }
                val d2 = sortedDays.firstOrNull { it.day.dayOrder == dayNumbers[1] }
                if (d1 != null && d2 != null && d1.day.id != d2.day.id) {
                    changes += CoachPlanChange.SwapDays(d1.day.id, d2.day.id, formatDayLabel(d1), formatDayLabel(d2))
                    return changes
                }
            }

            if (mentionsRest) {
                val restDay = sortedDays.firstOrNull { it.day.isRestDay }
                val workoutDay = dayNumbers.firstOrNull()?.let { num ->
                    sortedDays.firstOrNull { it.day.dayOrder == num && !it.day.isRestDay }
                } ?: findMentionedDayByName(q, sortedDays.filter { !it.day.isRestDay })
                    ?: sortedDays.firstOrNull { !it.day.isRestDay }

                if (restDay != null && workoutDay != null) {
                    changes += CoachPlanChange.SwapDays(
                        firstDayId = workoutDay.day.id,
                        secondDayId = restDay.day.id,
                        firstDayLabel = formatDayLabel(workoutDay),
                        secondDayLabel = formatDayLabel(restDay)
                    )
                    return changes
                }
            }
        }

        // 2. Convert a workout day into a Rest Day ("make day 3 a rest day" / "turn today into rest")
        if (mentionsRest && listOf("make", "turn", "change", "set", "convert").any { it in q }) {
            val targetNum = Regex("""\bday\s*(\d+)\b""").find(q)?.groupValues?.get(1)?.toIntOrNull()
            val workoutDay = targetNum?.let { n -> sortedDays.firstOrNull { it.day.dayOrder == n && !it.day.isRestDay } }
                ?: findMentionedDayByName(q, sortedDays.filter { !it.day.isRestDay })
                ?: sortedDays.firstOrNull { !it.day.isRestDay }
            if (workoutDay != null) {
                changes += CoachPlanChange.MakeDayRest(workoutDay.day.id, formatDayLabel(workoutDay))
                return changes
            }
        }

        // 3. Replace / swap an exercise ("replace bench press with incline dumbbell press" or "swap squat")
        if (listOf("replace", "swap", "change", "switch", "substitute").any { it in q } && !mentionsRest) {
            val matchedExisting = findExerciseMentionedInPrompt(q, sortedDays)
            if (matchedExisting != null) {
                val (day, oldDetail) = matchedExisting
                val existingIds = day.exercises.map { it.exerciseWithMuscles.exercise.id }.toSet()
                val afterWith = Regex("""\b(?:with|for|to)\s+(.+)""").find(q)?.groupValues?.get(1)?.trim()
                val jointFriendly = listOf("shoulder", "knee", "back", "pain", "hurt", "easier", "joint", "gentle").any { it in q }
                val newEx = afterWith?.let { target ->
                    findCatalogExercise(target, catalog, excludeIds = existingIds)
                } ?: pickBestAlternative(oldDetail.exerciseWithMuscles, catalog, existingIds, jointFriendly)
                if (newEx != null) {
                    changes += CoachPlanChange.SwapExercise(
                        workoutDayId = day.day.id,
                        dayLabel = formatDayLabel(day),
                        oldExerciseId = oldDetail.exerciseWithMuscles.exercise.id,
                        oldExerciseName = oldDetail.exerciseWithMuscles.exercise.name,
                        newExerciseId = newEx.exercise.id,
                        newExerciseName = newEx.exercise.name
                    )
                    return changes
                }
            }
        }

        // 4. Remove an exercise ("remove deadlifts", "delete hip thrusts")
        if (listOf("remove", "delete", "drop", "take out", "cut out").any { it in q }) {
            val matchedExisting = findExerciseMentionedInPrompt(q, sortedDays)
            if (matchedExisting != null) {
                val (day, oldDetail) = matchedExisting
                changes += CoachPlanChange.RemoveExercise(
                    workoutDayId = day.day.id,
                    dayLabel = formatDayLabel(day),
                    exerciseId = oldDetail.exerciseWithMuscles.exercise.id,
                    exerciseName = oldDetail.exerciseWithMuscles.exercise.name
                )
                return changes
            }
        }

        // 5. Add an exercise ("add face pulls to day 1", "add calf raises")
        if (listOf("add ", "include ", "put ").any { it in q } && !q.contains("add 1 set") && !q.contains("add a set")) {
            val targetNum = Regex("""\bday\s*(\d+)\b""").find(q)?.groupValues?.get(1)?.toIntOrNull()
            val targetDay = targetNum?.let { n -> sortedDays.firstOrNull { it.day.dayOrder == n && !it.day.isRestDay } }
                ?: findMentionedDayByName(q, sortedDays.filter { !it.day.isRestDay })
                ?: sortedDays.firstOrNull { !it.day.isRestDay }
            if (targetDay != null) {
                val existingIds = targetDay.exercises.map { it.exerciseWithMuscles.exercise.id }.toSet()
                val newEx = findExerciseInCatalogMentionedInSentence(q, catalog, excludeIds = existingIds)
                if (newEx != null) {
                    changes += CoachPlanChange.AddExercise(
                        workoutDayId = targetDay.day.id,
                        dayLabel = formatDayLabel(targetDay),
                        exerciseId = newEx.exercise.id,
                        exerciseName = newEx.exercise.name
                    )
                    return changes
                }
            }
        }

        // 6. Scale intensity / deload / shorten workout ("deload", "lighter", "sore", "shorten", "quicker")
        val targetNum = Regex("""\bday\s*(\d+)\b""").find(q)?.groupValues?.get(1)?.toIntOrNull()
        val targetDay = targetNum?.let { n -> sortedDays.firstOrNull { it.day.dayOrder == n && !it.day.isRestDay } }
            ?: findMentionedDayByName(q, sortedDays.filter { !it.day.isRestDay })
            ?: sortedDays.firstOrNull { !it.day.isRestDay }

        if (targetDay != null && listOf("deload", "lighter", "easier", "shorten", "shorter", "less sets", "drop a set", "too tired", "really sore").any { it in q }) {
            val isShorten = "short" in q || "quick" in q || "less set" in q || "drop a set" in q
            changes += CoachPlanChange.AdjustDayIntensity(
                workoutDayId = targetDay.day.id,
                dayLabel = formatDayLabel(targetDay),
                setsDelta = -1,
                rirDelta = if (isShorten) 0 else 1
            )
            return changes
        }

        if (targetDay != null && listOf("harder", "more volume", "add a set", "add 1 set", "extra set", "push harder").any { it in q }) {
            changes += CoachPlanChange.AdjustDayIntensity(
                workoutDayId = targetDay.day.id,
                dayLabel = formatDayLabel(targetDay),
                setsDelta = 1,
                rirDelta = if ("harder" in q) -1 else 0
            )
            return changes
        }

        // 7. Muscle focus priority ("focus more on side delts", "deprioritize quads")
        val wantsMore = listOf("more focus", "focus on", "prioritize", "emphasize", "grow my", "bring up").any { it in q }
        val wantsLess = listOf("less focus", "deprioritize", "reduce volume on").any { it in q }
        if (wantsMore || wantsLess) {
            val targetPrio = if (wantsLess) MusclePriority.DEPRIORITIZE else MusclePriority.EMPHASIZE
            val mentionedMuscles = MuscleGroup.entries.filter { mg ->
                q.contains(mg.displayName.lowercase()) || q.contains(mg.name.lowercase().replace("_", " "))
            }.take(3)
            mentionedMuscles.forEach { mg ->
                changes += CoachPlanChange.SetMusclePriority(mg, targetPrio)
            }
        }

        return changes
    }

    private fun resolveDay(token: String, sortedDays: List<WorkoutDayWithExercises>): WorkoutDayWithExercises? {
        val clean = token.trim().lowercase()
        val num = Regex("""(\d+)""").find(clean)?.groupValues?.get(1)?.toIntOrNull()
        if (num != null) {
            sortedDays.firstOrNull { it.day.dayOrder == num }?.let { return it }
        }
        if ("rest" in clean) {
            sortedDays.firstOrNull { it.day.isRestDay }?.let { return it }
        }
        return sortedDays.firstOrNull { it.day.name.lowercase().contains(clean) }
    }

    private fun findMentionedDayByName(q: String, days: List<WorkoutDayWithExercises>): WorkoutDayWithExercises? {
        return days.firstOrNull { d ->
            val shortName = d.day.name.substringBefore(" ·").lowercase().trim()
            shortName.length >= 3 && q.contains(shortName)
        }
    }

    private fun findExistingExercise(
        query: String,
        preferredDay: WorkoutDayWithExercises?,
        allDays: List<WorkoutDayWithExercises>
    ): Pair<WorkoutDayWithExercises, com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayExerciseDetail>? {
        val clean = query.trim().lowercase()
        val searchDays = if (preferredDay != null) listOf(preferredDay) + allDays.filter { it.day.id != preferredDay.day.id } else allDays
        for (day in searchDays) {
            day.exercises.firstOrNull {
                it.exerciseWithMuscles.exercise.id.equals(clean, ignoreCase = true) ||
                    it.exerciseWithMuscles.exercise.name.equals(clean, ignoreCase = true)
            }?.let { return day to it }
        }
        val tokens = clean.split(Regex("\\W+")).filter { it.length >= 3 }
        for (day in searchDays) {
            val best = day.exercises.maxByOrNull { d ->
                val name = d.exerciseWithMuscles.exercise.name.lowercase()
                tokens.count { name.contains(it) }
            }
            if (best != null && tokens.isNotEmpty()) {
                val score = tokens.count { best.exerciseWithMuscles.exercise.name.lowercase().contains(it) }
                if (score >= 1) return day to best
            }
        }
        return null
    }

    private fun findExerciseMentionedInPrompt(
        q: String,
        allDays: List<WorkoutDayWithExercises>
    ): Pair<WorkoutDayWithExercises, com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayExerciseDetail>? {
        // Exact substring match against any exercise currently in the program
        val candidates = allDays.flatMap { day -> day.exercises.map { day to it } }
        candidates.maxByOrNull { (_, ex) ->
            val name = ex.exerciseWithMuscles.exercise.name.lowercase()
            when {
                q.contains(name) -> name.length + 100
                else -> {
                    val words = name.split(Regex("\\W+")).filter { it.length >= 4 }
                    val hits = words.count { q.contains(it) }
                    if (hits >= 2 || (words.size == 1 && hits == 1)) hits * 10 else 0
                }
            }
        }?.let { best ->
            val name = best.second.exerciseWithMuscles.exercise.name.lowercase()
            val words = name.split(Regex("\\W+")).filter { it.length >= 4 }
            val matched = q.contains(name) || words.count { q.contains(it) } >= 2 ||
                (words.any { it in listOf("squat", "deadlift", "bench", "pull-up", "pulldown", "dip", "lunge", "curl", "press") && q.contains(it) })
            if (matched) return best
        }
        return null
    }

    private fun findCatalogExercise(
        query: String,
        catalog: List<ExerciseWithMuscles>,
        excludeIds: Set<String>
    ): ExerciseWithMuscles? {
        val clean = query.trim().lowercase()
        val pool = catalog.filter { it.exercise.id !in excludeIds }
        pool.firstOrNull {
            it.exercise.id.equals(clean, ignoreCase = true) ||
                it.exercise.name.equals(clean, ignoreCase = true)
        }?.let { return it }

        val tokens = clean.split(Regex("\\W+")).filter { it.length >= 3 && it !in setOf("the", "with", "for", "and", "day") }
        if (tokens.isEmpty()) return null
        return pool
            .map { ex ->
                val name = ex.exercise.name.lowercase()
                val score = tokens.count { name.contains(it) }
                ex to score
            }
            .filter { it.second > 0 }
            .maxByOrNull { it.second }
            ?.first
    }

    private fun findExerciseInCatalogMentionedInSentence(
        q: String,
        catalog: List<ExerciseWithMuscles>,
        excludeIds: Set<String>
    ): ExerciseWithMuscles? {
        val pool = catalog.filter { it.exercise.id !in excludeIds }
        // Exact full name match first
        pool.filter { q.contains(it.exercise.name.lowercase()) }
            .maxByOrNull { it.exercise.name.length }
            ?.let { return it }

        // Multi-word token match
        return pool
            .map { ex ->
                val words = ex.exercise.name.lowercase().split(Regex("\\W+")).filter { it.length >= 3 }
                val hits = words.count { q.contains(it) }
                ex to (if (hits >= 2 || (words.size == 1 && hits == 1)) hits * 10 - words.size else 0)
            }
            .filter { it.second > 0 }
            .maxByOrNull { it.second }
            ?.first
    }

    private fun pickBestAlternative(
        oldEx: ExerciseWithMuscles,
        catalog: List<ExerciseWithMuscles>,
        excludeIds: Set<String>,
        jointFriendly: Boolean
    ): ExerciseWithMuscles? {
        val primaryMuscle = oldEx.muscleMaps.maxByOrNull { it.volumeCredit }?.muscleGroup
        val sameMusclePool = catalog.filter { candidate ->
            candidate.exercise.id !in excludeIds &&
                candidate.exercise.id != oldEx.exercise.id &&
                !candidate.exercise.movementPattern.isCardio &&
                candidate.muscleMaps.any { it.muscleGroup == primaryMuscle && it.volumeCredit >= 0.5 }
        }
        if (sameMusclePool.isEmpty()) return null
        return if (jointFriendly) {
            sameMusclePool.firstOrNull {
                it.exercise.equipmentType.name in setOf("CABLE", "MACHINE", "DUMBBELL")
            } ?: sameMusclePool.first()
        } else {
            sameMusclePool.firstOrNull {
                it.exercise.movementPattern == oldEx.exercise.movementPattern
            } ?: sameMusclePool.first()
        }
    }

    private fun resolveMuscleGroup(token: String): MuscleGroup? {
        val clean = token.trim().uppercase().replace(" ", "_")
        return MuscleGroup.entries.firstOrNull {
            it.name == clean || it.displayName.equals(token.trim(), ignoreCase = true)
        }
    }

    private fun parseRepRange(token: String?): Pair<Int, Int>? {
        if (token.isNullOrBlank()) return null
        val nums = Regex("""(\d+)""").findAll(token).mapNotNull { it.groupValues[1].toIntOrNull() }.toList()
        return when {
            nums.size >= 2 -> nums[0].coerceIn(1, 30) to nums[1].coerceIn(nums[0].coerceIn(1, 30), 40)
            nums.size == 1 -> nums[0].coerceIn(1, 30) to (nums[0] + 2).coerceIn(1, 40)
            else -> null
        }
    }

    private fun formatDayLabel(day: WorkoutDayWithExercises): String {
        val shortName = day.day.name.substringBefore(" ·").trim()
        return "Day ${day.day.dayOrder} ($shortName)"
    }
}
