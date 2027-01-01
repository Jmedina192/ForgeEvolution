package com.fourleaftime.forgeevolution.shared.domain.engine

import com.fourleaftime.forgeevolution.shared.data.local.ExerciseWithMuscles
import com.fourleaftime.forgeevolution.shared.data.seed.EquipmentCatalog
import com.fourleaftime.forgeevolution.shared.data.seed.EquipmentOverride
import com.fourleaftime.forgeevolution.shared.model.BiologicalSex
import com.fourleaftime.forgeevolution.shared.model.BodyRegion
import com.fourleaftime.forgeevolution.shared.model.CardioExperience
import com.fourleaftime.forgeevolution.shared.model.EquipmentType
import com.fourleaftime.forgeevolution.shared.model.ExperienceLevel
import com.fourleaftime.forgeevolution.shared.model.MovementPattern
import com.fourleaftime.forgeevolution.shared.model.MuscleGroup
import com.fourleaftime.forgeevolution.shared.model.MusclePriority
import com.fourleaftime.forgeevolution.shared.model.ProgressionScheme
import com.fourleaftime.forgeevolution.shared.model.RirCycling
import com.fourleaftime.forgeevolution.shared.model.SetRirPattern
import com.fourleaftime.forgeevolution.shared.model.TrainingArchetype
import com.fourleaftime.forgeevolution.shared.model.TrainingDensity
import com.fourleaftime.forgeevolution.shared.model.TrainingGoal
import com.fourleaftime.forgeevolution.shared.model.WeightUnit
import kotlin.math.roundToInt

enum class SplitPreference(val displayName: String, val subtitle: String) {
    AUTO("No preference", "We'll choose a recommended split for you."),
    FULL_BODY("Full Body", "Train your whole body each workout."),
    UPPER_LOWER("Upper / Lower", "Alternate upper, lower, and balanced sessions."),
    PUSH_PULL_LEGS("Push / Pull / Legs", "Train push, pull, and legs on separate days.")
}

enum class GymPreset(
    val displayName: String,
    val subtitle: String,
    val defaultIconKey: String,
    val defaultBarbellLb: Float,
    val defaultIncrementLb: Float,
    val defaultPlatePairsLb: Map<Float, Int>
) {
    EVERYTHING(
        displayName = "Everything Gym",
        subtitle = "A gym that includes every piece of equipment.",
        defaultIconKey = "domain",
        defaultBarbellLb = 45f,
        defaultIncrementLb = 5f,
        defaultPlatePairsLb = linkedMapOf(45f to 6, 35f to 2, 25f to 2, 10f to 3, 5f to 2, 2.5f to 2)
    ),
    COMMERCIAL(
        displayName = "Commercial Gym",
        subtitle = "Large chain gyms such as Planet Fitness, Anytime Fitness, Gold's Gym, and LA Fitness.",
        defaultIconKey = "apartment",
        defaultBarbellLb = 45f,
        defaultIncrementLb = 5f,
        defaultPlatePairsLb = linkedMapOf(45f to 4, 35f to 1, 25f to 2, 10f to 3, 5f to 2, 2.5f to 2)
    ),
    WAREHOUSE(
        displayName = "Warehouse Gym",
        subtitle = "Strength-focused space with racks, specialty bars, plates, benches, and heavy machines.",
        defaultIconKey = "warehouse",
        defaultBarbellLb = 45f,
        defaultIncrementLb = 5f,
        defaultPlatePairsLb = linkedMapOf(45f to 6, 35f to 2, 25f to 2, 10f to 3, 5f to 2, 2.5f to 2)
    ),
    LOCAL(
        displayName = "Local Gym",
        subtitle = "Gym with essential equipment like racks, barbells, dumbbells, benches, and cable machines.",
        defaultIconKey = "storefront",
        defaultBarbellLb = 45f,
        defaultIncrementLb = 5f,
        defaultPlatePairsLb = linkedMapOf(45f to 4, 25f to 2, 10f to 3, 5f to 2, 2.5f to 2)
    ),
    GARAGE(
        displayName = "Garage Gym",
        subtitle = "A home setup with a rack, barbell, plates, a bench, and dumbbells.",
        defaultIconKey = "garage",
        defaultBarbellLb = 45f,
        defaultIncrementLb = 5f,
        defaultPlatePairsLb = linkedMapOf(45f to 2, 25f to 1, 10f to 2, 5f to 2, 2.5f to 1)
    ),
    HOME(
        displayName = "Home Gym",
        subtitle = "A compact space with dumbbells, kettlebells, bands, and household furniture.",
        defaultIconKey = "home",
        defaultBarbellLb = 0f,
        defaultIncrementLb = 5f,
        defaultPlatePairsLb = emptyMap()
    ),
    CUSTOM(
        displayName = "Build Your Own",
        subtitle = "Start from scratch and add your own exact equipment.",
        defaultIconKey = "handyman",
        defaultBarbellLb = 45f,
        defaultIncrementLb = 5f,
        defaultPlatePairsLb = linkedMapOf(45f to 2, 25f to 1, 10f to 2, 5f to 2, 2.5f to 1)
    );

    fun defaultEquipmentIds(): Set<String> = EquipmentCatalog.defaultIdsForPreset(name)
}

data class ProgramGenerationConfig(
    // Pillar 1: Basics
    val displayName: String = "Forge Athlete",
    val sex: BiologicalSex = BiologicalSex.UNSPECIFIED,
    val birthYear: Int = 1995,
    val birthMonth: Int = 6,
    val birthDay: Int = 15,
    val heightCm: Float = 178f,
    val bodyWeightKg: Float = 84f,
    val goalWeightKg: Float? = null,
    val bodyFatBracket: String = "18-23%",
    val trainingArchetype: TrainingArchetype = TrainingArchetype.BODYBUILDER,
    val experienceLevel: ExperienceLevel = ExperienceLevel.INTERMEDIATE,
    val cardioExperience: CardioExperience = CardioExperience.BEGINNER,
    val preferredUnit: WeightUnit = WeightUnit.LB,

    // Pillar 2: Gym & Equipment
    val gymPreset: GymPreset = GymPreset.COMMERCIAL,
    val gymName: String = GymPreset.COMMERCIAL.displayName,
    val gymIconKey: String = GymPreset.COMMERCIAL.defaultIconKey,
    val barbellWeight: Float = GymPreset.COMMERCIAL.defaultBarbellLb,
    val minWeightIncrement: Float = GymPreset.COMMERCIAL.defaultIncrementLb,
    val selectedEquipmentIds: Set<String> = GymPreset.COMMERCIAL.defaultEquipmentIds(),
    val equipmentOverrides: Map<String, EquipmentOverride> = emptyMap(),
    val platePairs: Map<Float, Int> = GymPreset.COMMERCIAL.defaultPlatePairsLb,

    // Pillar 3: Program & Science Rules
    val programName: String = "Forge Custom Split",
    val accentColorHex: String = "#F97316",
    val programIconKey: String = "fitness_center",
    val goal: TrainingGoal = TrainingGoal.HYPERTROPHY,
    val splitPreference: SplitPreference = SplitPreference.AUTO,
    val trainingDaysPerCycle: Int = 4,
    val cycleLengthDays: Int = 7,
    val sessionDurationCapMinutes: Int = 55,
    val customizeTimePerDay: Boolean = false,
    val perDayDurationMinutes: Map<Int, Int> = emptyMap(), // workout index 0..n -> minutes
    val trainingDensity: TrainingDensity = TrainingDensity.MODERATE,
    val progressionScheme: ProgressionScheme = ProgressionScheme.STATIC,
    val rirCycling: RirCycling = RirCycling.VARIED,
    val setRirPattern: SetRirPattern = SetRirPattern.DECREASING,
    val includeDeload: Boolean = true,
    val smartProgressionEnabled: Boolean = true,
    val optimizedWarmupsEnabled: Boolean = true,

    // 7-Question Movement Capability Check
    val canDo5PullUps: Boolean = true,
    val canDo10PullUps: Boolean = false,
    val canDo10Dips: Boolean = true,
    val canDo15PushUps: Boolean = true,
    val canBarbellBench: Boolean = true,
    val canBarbellSquat: Boolean = true,
    val canBarbellOhp: Boolean = true,

    // Muscle Priorities (22 muscles)
    val musclePriorities: Map<MuscleGroup, MusclePriority> = MuscleGroup.entries.associateWith { MusclePriority.NORMAL },

    // AI Coach Personalization Brief (injuries, sports schedule, weak points, favorite lifts)
    val aiPersonalBrief: String = "",
    val aiConstraintTags: Set<String> = emptySet()
) {
    val availableEquipmentTypes: Set<EquipmentType>
        get() = EquipmentCatalog.equipmentTypesForIds(selectedEquipmentIds)

    /**
     * Applies smart training defaults & muscle focus priorities tailored to [archetype].
     */
    fun withArchetypeDefaults(archetype: TrainingArchetype): ProgramGenerationConfig {
        val tunedPriorities = MuscleGroup.entries.associateWith { muscle ->
            if (muscle in archetype.emphasizedMuscles) MusclePriority.EMPHASIZE else MusclePriority.NORMAL
        }
        return copy(
            trainingArchetype = archetype,
            goal = archetype.defaultGoal,
            trainingDensity = archetype.defaultDensity,
            progressionScheme = archetype.defaultProgression,
            programName = "Forge ${archetype.shortLabel} Plan",
            musclePriorities = tunedPriorities
        )
    }
}

data class GeneratedSetTarget(
    val setNumber: Int,
    val repRangeMin: Int,
    val repRangeMax: Int,
    val targetRir: Int
)

data class DayMuscleSummary(
    val muscleGroup: MuscleGroup,
    val exerciseCount: Int,
    val totalSets: Double
)

data class GeneratedExercisePrescription(
    val exercise: ExerciseWithMuscles,
    val sortOrder: Int,
    val targetSets: Int,
    val repRangeMin: Int,
    val repRangeMax: Int,
    val targetRir: Int,
    val setTargets: List<GeneratedSetTarget>,
    val restSeconds: Int
) {
    val setRirSequenceCsv: String
        get() = setTargets.joinToString(",") { it.targetRir.toString() }
}

data class GeneratedWorkoutDay(
    val dayOrder: Int,
    val name: String,
    val isRestDay: Boolean,
    val isCardioDay: Boolean = false,
    val estimatedMinutes: Int,
    val targetMuscles: List<DayMuscleSummary>,
    val exercises: List<GeneratedExercisePrescription>
)

data class GeneratedProgramPlan(
    val programName: String,
    val resolvedSplit: SplitPreference,
    val cycleLengthDays: Int,
    val trainingDaysCount: Int,
    val cardioDaysCount: Int = 0,
    val includeDeload: Boolean,
    val days: List<GeneratedWorkoutDay>,
    val projectedWeeklyVolume: Map<MuscleGroup, Double>,
    val avgSessionMinutes: Int,
    val aiProgramRationale: String = "",
    val aiDesignedByBadge: String = ""
)

data class AiExerciseSwap(
    val oldExerciseId: String,
    val newExerciseId: String
)

object ProgramGenerator {

    private data class MovementSlot(
        val primaryMuscles: Set<MuscleGroup>,
        val preferredPatterns: List<MovementPattern>,
        val isCompound: Boolean
    )

    fun eligibleStrengthCatalog(
        config: ProgramGenerationConfig,
        catalog: List<ExerciseWithMuscles>
    ): List<ExerciseWithMuscles> = filterEligibleExercises(catalog, config)

    /**
     * Applies AI-proposed customizations (unique title, validated exercise swaps from the user's
     * eligible gym catalog, RIR tuning, and personal rationale) onto a base [GeneratedProgramPlan],
     * recalculating per-day target muscles and weekly fractional volumes cleanly.
     */
    fun applyAiPersonalization(
        basePlan: GeneratedProgramPlan,
        config: ProgramGenerationConfig,
        catalog: List<ExerciseWithMuscles>,
        customProgramName: String? = null,
        swaps: List<AiExerciseSwap> = emptyList(),
        rirDelta: Int = 0,
        rationale: String = "",
        designedByBadge: String = ""
    ): GeneratedProgramPlan {
        val eligibleById = filterEligibleExercises(catalog, config).associateBy { it.exercise.id }
        val swapMap = swaps
            .filter { it.oldExerciseId != it.newExerciseId && it.newExerciseId in eligibleById }
            .associate { it.oldExerciseId to eligibleById.getValue(it.newExerciseId) }

        val clampedRirDelta = rirDelta.coerceIn(-1, 2)
        val updatedWeeklyVol = mutableMapOf<MuscleGroup, Double>()

        val updatedDays = basePlan.days.map { day ->
            if (day.isRestDay || day.isCardioDay) return@map day

            val usedIdsInDay = day.exercises.map { it.exercise.exercise.id }.toMutableSet()
            val updatedExercises = day.exercises.map { p ->
                val currentId = p.exercise.exercise.id
                val replacement = swapMap[currentId]?.takeIf { it.exercise.id !in usedIdsInDay }
                val finalEx = if (replacement != null) {
                    usedIdsInDay.remove(currentId)
                    usedIdsInDay.add(replacement.exercise.id)
                    replacement
                } else {
                    p.exercise
                }

                val adjustedTargets = if (clampedRirDelta != 0) {
                    p.setTargets.map { st ->
                        st.copy(targetRir = (st.targetRir + clampedRirDelta).coerceIn(0, 5))
                    }
                } else {
                    p.setTargets
                }
                val newTargetRir = (p.targetRir + clampedRirDelta).coerceIn(0, 5)
                p.copy(
                    exercise = finalEx,
                    targetRir = newTargetRir,
                    setTargets = adjustedTargets
                )
            }

            // Recompute day muscle summary and weekly volume map
            val daySets = mutableMapOf<MuscleGroup, Double>()
            val dayCounts = mutableMapOf<MuscleGroup, Int>()
            updatedExercises.forEach { p ->
                p.exercise.muscleMaps.forEach { map ->
                    val m = MuscleGroup.fromKey(map.muscleGroup) ?: return@forEach
                    val setsCredit = p.targetSets * map.volumeCredit
                    daySets[m] = (daySets[m] ?: 0.0) + setsCredit
                    updatedWeeklyVol[m] = (updatedWeeklyVol[m] ?: 0.0) + setsCredit
                    if (map.volumeCredit >= 0.5) {
                        dayCounts[m] = (dayCounts[m] ?: 0) + 1
                    }
                }
            }
            val summaries = daySets.entries
                .filter { it.value >= 1.0 }
                .sortedByDescending { it.value }
                .map { (m, s) -> DayMuscleSummary(m, dayCounts[m] ?: 1, s) }

            day.copy(
                exercises = updatedExercises,
                targetMuscles = summaries
            )
        }

        return basePlan.copy(
            programName = customProgramName?.trim()?.takeIf { it.length in 3..46 } ?: basePlan.programName,
            days = updatedDays,
            projectedWeeklyVolume = updatedWeeklyVol,
            aiProgramRationale = rationale.trim(),
            aiDesignedByBadge = designedByBadge.trim()
        )
    }

    fun generate(
        config: ProgramGenerationConfig,
        catalog: List<ExerciseWithMuscles>
    ): GeneratedProgramPlan {
        val cycleLen = config.cycleLengthDays.coerceIn(7, 14)
        val trainDays = config.trainingDaysPerCycle.coerceIn(1, minOf(7, cycleLen))
        val resolvedSplit = resolveSplit(config.splitPreference, trainDays)
        val eligibleCatalog = filterEligibleExercises(catalog, config)

        val trainingDayIndices = distributeTrainingDays(trainDays, cycleLen)
        val cardioDayIndices = selectCardioDayIndices(
            cardioExperience = config.cardioExperience,
            cycleLength = cycleLen,
            liftingDayIndices = trainingDayIndices
        )
        val cardioPool = filterEligibleCardioExercises(catalog, config)
        val dayTemplates = buildSplitTemplates(resolvedSplit, trainDays)

        val usedCountsAcrossCycle = mutableMapOf<String, Int>()
        val emphasizedAssignedCounts = mutableMapOf<MuscleGroup, Int>()
        val deprioritizedAssignedCounts = mutableMapOf<MuscleGroup, Int>()
        val generatedDays = mutableListOf<GeneratedWorkoutDay>()
        var templateCursor = 0
        var cardioCursor = 0

        for (dayIndex in 0 until cycleLen) {
            val dayOrder = dayIndex + 1
            if (dayIndex !in trainingDayIndices) {
                if (dayIndex in cardioDayIndices && cardioPool.isNotEmpty()) {
                    val isIntervals = cardioCursor % 2 == 1 && config.cardioExperience != CardioExperience.BEGINNER
                    val cardioDay = buildCardioDay(
                        dayOrder = dayOrder,
                        isIntervals = isIntervals,
                        cardioExperience = config.cardioExperience,
                        cardioPool = cardioPool,
                        catalog = catalog,
                        usedCounts = usedCountsAcrossCycle
                    )
                    cardioCursor++
                    generatedDays += cardioDay
                } else {
                    generatedDays += GeneratedWorkoutDay(
                        dayOrder = dayOrder,
                        name = "Rest Day",
                        isRestDay = true,
                        isCardioDay = false,
                        estimatedMinutes = 0,
                        targetMuscles = emptyList(),
                        exercises = emptyList()
                    )
                }
                continue
            }

            val (dayTitle, baseSlots) = dayTemplates[templateCursor % dayTemplates.size]
            val sessionVariantIndex = templateCursor
            val dayBudgetMinutes = if (config.customizeTimePerDay) {
                config.perDayDurationMinutes[sessionVariantIndex] ?: config.sessionDurationCapMinutes
            } else {
                config.sessionDurationCapMinutes
            }.coerceIn(15, 140)
            templateCursor++

            // Total working set budget driven by both Time Budget and Training Density
            val targetSetBudget = ((dayBudgetMinutes / 60.0) * config.trainingDensity.setsPerHour)
                .roundToInt()
                .coerceIn(8, 32)
            val maxExercisesForBudget = (targetSetBudget / 3).coerceIn(3, 8)

            val prioritizedSlots = applyMusclePrioritiesToSlots(
                dayTitle = dayTitle,
                baseSlots = baseSlots,
                priorities = config.musclePriorities,
                maxSlots = maxExercisesForBudget,
                emphasizedAssignedCounts = emphasizedAssignedCounts,
                deprioritizedAssignedCounts = deprioritizedAssignedCounts
            )

            val usedToday = mutableSetOf<String>()
            val prescriptions = mutableListOf<GeneratedExercisePrescription>()
            var accumulatedSets = 0

            prioritizedSlots.forEachIndexed { slotIdx, slot ->
                if (accumulatedSets >= targetSetBudget && prescriptions.size >= 3) return@forEachIndexed

                val picked = pickExerciseForSlot(
                    slot = slot,
                    eligible = eligibleCatalog,
                    fallbackCatalog = catalog,
                    usedToday = usedToday,
                    usedCountsAcrossCycle = usedCountsAcrossCycle,
                    priorities = config.musclePriorities,
                    goal = config.goal
                ) ?: return@forEachIndexed

                usedToday += picked.exercise.id
                usedCountsAcrossCycle[picked.exercise.id] = (usedCountsAcrossCycle[picked.exercise.id] ?: 0) + 1

                val primaryMuscle = picked.muscleMaps
                    .maxByOrNull { it.volumeCredit }
                    ?.let { MuscleGroup.fromKey(it.muscleGroup) }
                val priority = primaryMuscle?.let { config.musclePriorities[it] } ?: MusclePriority.NORMAL

                var sets = computeTargetSets(
                    isCompound = slot.isCompound,
                    experience = config.experienceLevel,
                    priority = priority,
                    durationCap = dayBudgetMinutes
                )
                val remaining = (targetSetBudget - accumulatedSets).coerceAtLeast(2)
                if (prescriptions.size >= 3 && sets > remaining) {
                    sets = remaining.coerceIn(2, 5)
                }
                accumulatedSets += sets

                val (repMin, repMax) = computeRepRange(
                    goal = config.goal,
                    scheme = config.progressionScheme,
                    isCompound = slot.isCompound,
                    sessionVariantIndex = sessionVariantIndex
                )

                val setTargets = buildSetTargets(
                    setCount = sets,
                    repMin = repMin,
                    repMax = repMax,
                    goal = config.goal,
                    setRirPattern = config.setRirPattern,
                    isCompound = slot.isCompound,
                    slotIdx = slotIdx
                )

                val restSeconds = when (config.trainingDensity) {
                    TrainingDensity.HIGH -> if (slot.isCompound) 90 else 45
                    TrainingDensity.MODERATELY_HIGH -> if (slot.isCompound) 105 else 60
                    TrainingDensity.MODERATE -> if (slot.isCompound) 135 else 75
                    TrainingDensity.MODERATELY_LOW -> if (slot.isCompound) 165 else 90
                    TrainingDensity.LOW -> if (slot.isCompound) 195 else 105
                }

                prescriptions += GeneratedExercisePrescription(
                    exercise = picked,
                    sortOrder = prescriptions.size + 1,
                    targetSets = sets,
                    repRangeMin = repMin,
                    repRangeMax = repMax,
                    targetRir = setTargets.firstOrNull()?.targetRir ?: 2,
                    setTargets = setTargets,
                    restSeconds = restSeconds
                )
            }

            // Per-day target muscle summary for the carousel
            val muscleExerciseCount = mutableMapOf<MuscleGroup, Int>()
            val muscleSetTotals = mutableMapOf<MuscleGroup, Double>()
            prescriptions.forEach { p ->
                p.exercise.muscleMaps.filter { it.volumeCredit >= 0.5 }.forEach { map ->
                    val m = MuscleGroup.fromKey(map.muscleGroup) ?: return@forEach
                    muscleExerciseCount[m] = (muscleExerciseCount[m] ?: 0) + 1
                    muscleSetTotals[m] = (muscleSetTotals[m] ?: 0.0) + (p.targetSets * map.volumeCredit)
                }
            }
            val dayMuscles = muscleSetTotals.entries
                .sortedByDescending { it.value }
                .map { (m, sets) ->
                    DayMuscleSummary(
                        muscleGroup = m,
                        exerciseCount = muscleExerciseCount[m] ?: 1,
                        totalSets = (sets * 2.0).roundToInt() / 2.0
                    )
                }

            val estMinutes = ((accumulatedSets / config.trainingDensity.setsPerHour) * 60.0 + 6.0)
                .roundToInt()
                .coerceIn(15, dayBudgetMinutes + 8)

            generatedDays += GeneratedWorkoutDay(
                dayOrder = dayOrder,
                name = dayTitle,
                isRestDay = false,
                estimatedMinutes = estMinutes,
                targetMuscles = dayMuscles,
                exercises = prescriptions
            )
        }

        // Compute 7-day normalized fractional volume across the full cycle
        val rawCycleVolume = mutableMapOf<MuscleGroup, Double>()
        generatedDays.forEach { day ->
            day.exercises.forEach { p ->
                p.exercise.muscleMaps.forEach { map ->
                    val muscle = MuscleGroup.fromKey(map.muscleGroup) ?: return@forEach
                    rawCycleVolume[muscle] = (rawCycleVolume[muscle] ?: 0.0) + (p.targetSets * map.volumeCredit)
                }
            }
        }
        val weeklyScale = 7.0 / cycleLen.toDouble()
        val projectedWeekly = MuscleGroup.entries.associateWith { muscle ->
            val scaled = (rawCycleVolume[muscle] ?: 0.0) * weeklyScale
            (scaled * 2.0).roundToInt() / 2.0
        }

        val liftingDaysOnly = generatedDays.filter { !it.isRestDay && !it.isCardioDay }
        val cardioDaysOnly = generatedDays.filter { it.isCardioDay }
        val activeDays = generatedDays.filter { !it.isRestDay }
        val avgMinutes = if (activeDays.isNotEmpty()) {
            activeDays.map { it.estimatedMinutes }.average().roundToInt()
        } else 0

        val defaultProgramName = config.programName.ifBlank {
            "${config.experienceLevel.displayName} ${resolvedSplit.displayName}"
        }

        return GeneratedProgramPlan(
            programName = defaultProgramName,
            resolvedSplit = resolvedSplit,
            cycleLengthDays = cycleLen,
            trainingDaysCount = liftingDaysOnly.size,
            cardioDaysCount = cardioDaysOnly.size,
            includeDeload = config.includeDeload,
            days = generatedDays,
            projectedWeeklyVolume = projectedWeekly,
            avgSessionMinutes = avgMinutes
        )
    }

    private fun buildSetTargets(
        setCount: Int,
        repMin: Int,
        repMax: Int,
        goal: TrainingGoal,
        setRirPattern: SetRirPattern,
        isCompound: Boolean,
        slotIdx: Int
    ): List<GeneratedSetTarget> {
        val baseRir = if (isCompound) 2 else 1
        return (1..setCount).map { idx ->
            val setRir = when (setRirPattern) {
                SetRirPattern.STATIC -> if (goal == TrainingGoal.STRENGTH && isCompound) 2 else baseRir

                SetRirPattern.DECREASING -> {
                    when {
                        setCount == 1 -> baseRir
                        idx == 1 -> (baseRir + 1).coerceAtMost(3)
                        idx == setCount -> if (isCompound) 1 else 0
                        else -> baseRir
                    }
                }

                SetRirPattern.INCREASING -> {
                    when {
                        idx == 1 -> if (isCompound) 1 else 0
                        idx == setCount -> (baseRir + 1).coerceAtMost(3)
                        else -> baseRir
                    }
                }

                SetRirPattern.AUTO -> {
                    if (isCompound && slotIdx == 0) {
                        if (idx == setCount) 1 else 2
                    } else {
                        when {
                            idx == 1 -> 2
                            idx == setCount -> 0
                            else -> 1
                        }
                    }
                }
            }
            GeneratedSetTarget(
                setNumber = idx,
                repRangeMin = repMin,
                repRangeMax = repMax,
                targetRir = setRir.coerceIn(0, 6)
            )
        }
    }

    private fun resolveSplit(pref: SplitPreference, trainingDays: Int): SplitPreference {
        if (pref != SplitPreference.AUTO) return pref
        return when {
            trainingDays <= 3 -> SplitPreference.FULL_BODY
            trainingDays == 4 -> SplitPreference.UPPER_LOWER
            else -> SplitPreference.PUSH_PULL_LEGS
        }
    }

    private fun distributeTrainingDays(trainingDays: Int, cycleLength: Int): Set<Int> {
        if (trainingDays >= cycleLength) return (0 until cycleLength).toSet()
        if (trainingDays == 4 && cycleLength == 7) return setOf(0, 1, 3, 4)
        if (trainingDays == 3 && cycleLength == 7) return setOf(0, 2, 4)
        if (trainingDays == 5 && cycleLength == 7) return setOf(0, 1, 2, 4, 5)
        if (trainingDays == 6 && cycleLength == 7) return setOf(0, 1, 2, 3, 4, 5)
        if (trainingDays == 2 && cycleLength == 7) return setOf(0, 3)
        if (trainingDays == 1 && cycleLength == 7) return setOf(0)

        val result = linkedSetOf<Int>()
        val step = cycleLength.toDouble() / trainingDays.toDouble()
        for (i in 0 until trainingDays) {
            var idx = (i * step).roundToInt().coerceIn(0, cycleLength - 1)
            while (idx in result && idx < cycleLength - 1) idx++
            while (idx in result && idx > 0) idx--
            result += idx
        }
        return result
    }

    private fun filterEligibleExercises(
        catalog: List<ExerciseWithMuscles>,
        config: ProgramGenerationConfig
    ): List<ExerciseWithMuscles> {
        val allowedTypes = config.availableEquipmentTypes
        val ids = config.selectedEquipmentIds

        return catalog.filter { item ->
            val ex = item.exercise
            if (ex.movementPattern.isCardio) return@filter false
            if (ex.equipmentType !in allowedTypes) return@filter false

            // Granular equipment checks when user customized specific items
            if (ids.isNotEmpty()) {
                when (ex.id) {
                    "barbell_back_squat" -> if ("power_rack" !in ids || "barbell" !in ids) return@filter false
                    "hack_squat" -> if ("plate_hack_squat" !in ids && "plate_pendulum_squat" !in ids) return@filter false
                    "leg_press" -> if ("plate_leg_press" !in ids) return@filter false
                    "leg_extension" -> if ("pin_leg_extension" !in ids) return@filter false
                    "seated_leg_curl" -> if ("pin_seated_leg_curl" !in ids) return@filter false
                    "lying_leg_curl" -> if ("pin_lying_leg_curl" !in ids) return@filter false
                    "hip_adductor_machine" -> if ("pin_hip_adductor" !in ids) return@filter false
                    "chest_supported_row" -> if ("plate_tbar_row" !in ids && "plate_high_low_row" !in ids) return@filter false
                    "machine_chest_press" -> if ("pin_chest_press" !in ids && "plate_incline_press" !in ids) return@filter false
                    "reverse_pec_deck" -> if ("pin_pec_deck" !in ids) return@filter false
                    "lat_pulldown" -> if ("cable_lat_pulldown" !in ids && "cable_tower" !in ids && "functional_trainer" !in ids) return@filter false
                    "seated_cable_row" -> if ("cable_seated_row" !in ids && "cable_tower" !in ids && "functional_trainer" !in ids) return@filter false
                    "pull_up", "hanging_leg_raise" -> if ("pull_up_bar" !in ids && "power_rack" !in ids) return@filter false
                    "band_assisted_chin_up" -> if ("long_bands" !in ids || ("pull_up_bar" !in ids && "power_rack" !in ids)) return@filter false
                    "weighted_dip" -> if ("dip_station" !in ids && "pin_assisted_pullup" !in ids) return@filter false
                    "ez_bar_curl" -> if ("ez_bar" !in ids && "barbell" !in ids) return@filter false
                    "standing_calf_raise" -> if ("plate_standing_calf" !in ids) return@filter false
                    "seated_calf_raise" -> if ("plate_seated_calf" !in ids) return@filter false
                    "back_extension" -> if ("pin_back_extension" !in ids && "ghd_bench" !in ids) return@filter false
                }
            }

            // 7-Question Movement Capability Checks
            if (!config.canDo5PullUps && ex.id == "pull_up") return@filter false
            if (!config.canDo10Dips && ex.id == "weighted_dip") return@filter false
            if (!config.canDo15PushUps && ex.id == "push_up") return@filter false
            if (!config.canBarbellBench && ex.id == "barbell_bench_press") return@filter false
            if (!config.canBarbellSquat && ex.id == "barbell_back_squat") return@filter false
            if (!config.canBarbellOhp && ex.id == "barbell_ohp") return@filter false
            true
        }
    }

    private fun selectCardioDayIndices(
        cardioExperience: CardioExperience,
        cycleLength: Int,
        liftingDayIndices: Set<Int>
    ): Set<Int> {
        val desiredCardioDays = when (cardioExperience) {
            CardioExperience.NONE -> 0
            CardioExperience.BEGINNER -> 1
            CardioExperience.INTERMEDIATE -> 2
            CardioExperience.ADVANCED -> 2
        }
        if (desiredCardioDays == 0) return emptySet()

        val freeDays = (0 until cycleLength).filter { it !in liftingDayIndices }
        // Always preserve at least 1 true Rest Day when possible
        val maxCardioSlots = (freeDays.size - 1).coerceAtLeast(0)
        val count = minOf(desiredCardioDays, maxCardioSlots)
        if (count <= 0) return emptySet()

        return if (count == 1) {
            setOf(freeDays[freeDays.size / 2])
        } else {
            val result = linkedSetOf<Int>()
            val step = freeDays.size.toDouble() / count.toDouble()
            for (i in 0 until count) {
                result += freeDays[(i * step).toInt().coerceIn(0, freeDays.lastIndex)]
            }
            result
        }
    }

    private fun filterEligibleCardioExercises(
        catalog: List<ExerciseWithMuscles>,
        config: ProgramGenerationConfig
    ): List<ExerciseWithMuscles> {
        val ids = config.selectedEquipmentIds
        val cardioItems = catalog.filter { it.exercise.movementPattern.isCardio }
        val filtered = cardioItems.filter { item ->
            when (item.exercise.id) {
                "incline_treadmill_walk", "treadmill_interval_sprints" -> ids.isEmpty() || "treadmill" in ids
                "air_bike_intervals", "stationary_bike_zone2" -> ids.isEmpty() || "air_bike" in ids
                "rowing_erg_steady", "rowing_500m_repeats" -> ids.isEmpty() || "rowing_machine" in ids
                "stair_climber_steady" -> ids.isEmpty() || "stair_climber" in ids
                "jump_rope_rounds" -> ids.isEmpty() || "jump_rope" in ids
                else -> true // Outdoor Zone 2 run & bodyweight HIIT always available
            }
        }
        return filtered.ifEmpty { cardioItems.filter { it.exercise.equipmentType == EquipmentType.BODYWEIGHT } }
    }

    private fun buildCardioDay(
        dayOrder: Int,
        isIntervals: Boolean,
        cardioExperience: CardioExperience,
        cardioPool: List<ExerciseWithMuscles>,
        catalog: List<ExerciseWithMuscles>,
        usedCounts: MutableMap<String, Int>
    ): GeneratedWorkoutDay {
        val preferredPattern = if (isIntervals) MovementPattern.CARDIO_HIIT else MovementPattern.CARDIO_LISS
        val primaryCardio = cardioPool
            .sortedWith(
                compareByDescending<ExerciseWithMuscles> { it.exercise.movementPattern == preferredPattern }
                    .thenBy { usedCounts[it.exercise.id] ?: 0 }
                    .thenByDescending { it.exercise.equipmentType == EquipmentType.MACHINE }
            )
            .first()
        usedCounts[primaryCardio.exercise.id] = (usedCounts[primaryCardio.exercise.id] ?: 0) + 1

        val prescriptions = mutableListOf<GeneratedExercisePrescription>()
        if (primaryCardio.exercise.movementPattern == MovementPattern.CARDIO_HIIT) {
            val rounds = when (cardioExperience) {
                CardioExperience.BEGINNER -> 5
                CardioExperience.INTERMEDIATE -> 7
                CardioExperience.ADVANCED -> 9
                CardioExperience.NONE -> 5
            }
            prescriptions += GeneratedExercisePrescription(
                exercise = primaryCardio,
                sortOrder = 1,
                targetSets = rounds,
                repRangeMin = 1,
                repRangeMax = 2,
                targetRir = 2,
                setTargets = (1..rounds).map { GeneratedSetTarget(it, 1, 2, 2) },
                restSeconds = 60
            )
        } else {
            val mins = when (cardioExperience) {
                CardioExperience.BEGINNER -> 25
                CardioExperience.INTERMEDIATE -> 35
                CardioExperience.ADVANCED -> 45
                CardioExperience.NONE -> 20
            }
            prescriptions += GeneratedExercisePrescription(
                exercise = primaryCardio,
                sortOrder = 1,
                targetSets = 1,
                repRangeMin = mins,
                repRangeMax = mins + 5,
                targetRir = 4,
                setTargets = listOf(GeneratedSetTarget(1, mins, mins + 5, 4)),
                restSeconds = 60
            )
        }

        // Pair with 1 gentle core movement to round out the conditioning day
        val coreItem = catalog.firstOrNull { it.exercise.movementPattern == MovementPattern.CORE && it.exercise.equipmentType == EquipmentType.BODYWEIGHT }
            ?: catalog.firstOrNull { it.exercise.movementPattern == MovementPattern.CORE }
        if (coreItem != null) {
            prescriptions += GeneratedExercisePrescription(
                exercise = coreItem,
                sortOrder = 2,
                targetSets = 3,
                repRangeMin = 10,
                repRangeMax = 15,
                targetRir = 2,
                setTargets = (1..3).map { GeneratedSetTarget(it, 10, 15, 2) },
                restSeconds = 60
            )
        }

        val estMin = if (isIntervals) 28 else when (cardioExperience) {
            CardioExperience.BEGINNER -> 30
            CardioExperience.INTERMEDIATE -> 40
            else -> 50
        }
        val title = if (isIntervals) "Cardio · Conditioning Intervals" else "Cardio · Zone 2 Aerobic"
        return GeneratedWorkoutDay(
            dayOrder = dayOrder,
            name = title,
            isRestDay = false,
            isCardioDay = true,
            estimatedMinutes = estMin,
            targetMuscles = listOf(DayMuscleSummary(MuscleGroup.ABS, 1, 3.0)),
            exercises = prescriptions
        )
    }

    private fun buildSplitTemplates(
        split: SplitPreference,
        trainingDays: Int
    ): List<Pair<String, List<MovementSlot>>> {
        val chestPush = MovementSlot(setOf(MuscleGroup.CHEST), listOf(MovementPattern.HORIZONTAL_PUSH), true)
        val chestIso = MovementSlot(setOf(MuscleGroup.CHEST), listOf(MovementPattern.ISOLATION_UPPER, MovementPattern.HORIZONTAL_PUSH), false)
        val verticalPush = MovementSlot(setOf(MuscleGroup.FRONT_DELTS), listOf(MovementPattern.VERTICAL_PUSH), true)
        val sideDelts = MovementSlot(setOf(MuscleGroup.SIDE_DELTS), listOf(MovementPattern.ISOLATION_UPPER), false)
        val rearDelts = MovementSlot(setOf(MuscleGroup.REAR_DELTS), listOf(MovementPattern.ISOLATION_UPPER), false)
        val vertPull = MovementSlot(setOf(MuscleGroup.LATS), listOf(MovementPattern.VERTICAL_PULL), true)
        val horizPull = MovementSlot(setOf(MuscleGroup.UPPER_BACK, MuscleGroup.LATS), listOf(MovementPattern.HORIZONTAL_PULL), true)
        val biceps = MovementSlot(setOf(MuscleGroup.BICEPS), listOf(MovementPattern.ISOLATION_UPPER), false)
        val triceps = MovementSlot(setOf(MuscleGroup.TRICEPS), listOf(MovementPattern.ISOLATION_UPPER), false)
        val squat = MovementSlot(setOf(MuscleGroup.QUADS), listOf(MovementPattern.SQUAT), true)
        val lunge = MovementSlot(setOf(MuscleGroup.QUADS, MuscleGroup.GLUTES), listOf(MovementPattern.LUNGE, MovementPattern.SQUAT), true)
        val hinge = MovementSlot(setOf(MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES), listOf(MovementPattern.HINGE), true)
        val quadIso = MovementSlot(setOf(MuscleGroup.QUADS), listOf(MovementPattern.ISOLATION_LOWER, MovementPattern.LUNGE), false)
        val hamIso = MovementSlot(setOf(MuscleGroup.HAMSTRINGS), listOf(MovementPattern.ISOLATION_LOWER, MovementPattern.HINGE), false)
        val calves = MovementSlot(setOf(MuscleGroup.CALVES), listOf(MovementPattern.ISOLATION_LOWER), false)
        val core = MovementSlot(setOf(MuscleGroup.ABS, MuscleGroup.OBLIQUES), listOf(MovementPattern.CORE), false)

        return when (split) {
            SplitPreference.FULL_BODY -> listOf(
                "Workout A · Full Body" to listOf(chestPush, vertPull, lunge, calves, sideDelts, biceps, core),
                "Workout B · Full Body" to listOf(verticalPush, squat, horizPull, biceps, hamIso, triceps, core),
                "Workout C · Full Body" to listOf(hinge, chestPush, vertPull, triceps, sideDelts, rearDelts, calves)
            ).take(trainingDays.coerceAtLeast(1))

            SplitPreference.UPPER_LOWER -> listOf(
                "Workout A · Upper" to listOf(chestPush, horizPull, verticalPush, vertPull, sideDelts, triceps, biceps),
                "Workout B · Lower" to listOf(squat, hinge, quadIso, hamIso, calves, core, lunge),
                "Workout C · Upper" to listOf(vertPull, chestPush, horizPull, sideDelts, rearDelts, biceps, triceps),
                "Workout D · Lower" to listOf(hinge, squat, hamIso, lunge, calves, core, quadIso)
            )

            SplitPreference.PUSH_PULL_LEGS, SplitPreference.AUTO -> listOf(
                "Workout A · Push" to listOf(chestPush, verticalPush, chestIso, sideDelts, triceps, triceps),
                "Workout B · Pull" to listOf(vertPull, horizPull, horizPull, rearDelts, biceps, biceps),
                "Workout C · Legs" to listOf(squat, hinge, quadIso, hamIso, calves, core),
                "Workout D · Push" to listOf(verticalPush, chestPush, chestIso, sideDelts, triceps, sideDelts),
                "Workout E · Pull" to listOf(horizPull, vertPull, vertPull, rearDelts, biceps, core),
                "Workout F · Legs" to listOf(hinge, lunge, hamIso, quadIso, calves, core)
            )
        }
    }

    private fun preferredPatternFor(muscle: MuscleGroup): MovementPattern = when (muscle) {
        MuscleGroup.QUADS, MuscleGroup.HAMSTRINGS, MuscleGroup.CALVES,
        MuscleGroup.GLUTES, MuscleGroup.ADDUCTORS, MuscleGroup.ABDUCTORS,
        MuscleGroup.TIBIALIS -> MovementPattern.ISOLATION_LOWER
        MuscleGroup.ABS, MuscleGroup.OBLIQUES -> MovementPattern.CORE
        MuscleGroup.LOWER_BACK -> MovementPattern.HINGE
        else -> MovementPattern.ISOLATION_UPPER
    }

    private fun isMuscleCompatibleWithDay(muscle: MuscleGroup, dayTitle: String): Boolean {
        val t = dayTitle.lowercase()
        return when {
            "full body" in t -> true
            "lower" in t || "legs" in t -> muscle.region == BodyRegion.LOWER ||
                muscle in setOf(MuscleGroup.ABS, MuscleGroup.OBLIQUES, MuscleGroup.LOWER_BACK)
            "push" in t -> muscle in setOf(
                MuscleGroup.CHEST, MuscleGroup.FRONT_DELTS, MuscleGroup.SIDE_DELTS,
                MuscleGroup.TRICEPS, MuscleGroup.SERRATUS, MuscleGroup.ABS, MuscleGroup.OBLIQUES
            )
            "pull" in t -> muscle in setOf(
                MuscleGroup.LATS, MuscleGroup.UPPER_BACK, MuscleGroup.REAR_DELTS,
                MuscleGroup.UPPER_TRAPS, MuscleGroup.BICEPS, MuscleGroup.FOREARMS,
                MuscleGroup.NECK, MuscleGroup.LOWER_BACK
            )
            "upper" in t -> muscle.region == BodyRegion.UPPER
            else -> true
        }
    }

    private fun applyMusclePrioritiesToSlots(
        dayTitle: String,
        baseSlots: List<MovementSlot>,
        priorities: Map<MuscleGroup, MusclePriority>,
        maxSlots: Int,
        emphasizedAssignedCounts: MutableMap<MuscleGroup, Int>,
        deprioritizedAssignedCounts: MutableMap<MuscleGroup, Int>
    ): List<MovementSlot> {
        val emphasized = priorities.filterValues { it == MusclePriority.EMPHASIZE }.keys
        val deprioritized = priorities.filterValues { it == MusclePriority.DEPRIORITIZE }.keys

        // 1. Trim Less-Focus (deprioritized) slots: drop isolations and cap compounds to maintenance frequency
        val keptNormal = mutableListOf<MovementSlot>()
        val keptDeprioritized = mutableListOf<MovementSlot>()
        val droppedFallback = mutableListOf<MovementSlot>()

        baseSlots.forEach { slot ->
            val allDeprioritized = slot.primaryMuscles.isNotEmpty() && slot.primaryMuscles.all { it in deprioritized }
            if (!allDeprioritized) {
                keptNormal += slot
            } else {
                val primaryKey = slot.primaryMuscles.first()
                val alreadyScheduled = deprioritizedAssignedCounts[primaryKey] ?: 0
                if (slot.isCompound && alreadyScheduled == 0) {
                    // Keep at most 1 light maintenance compound across the cycle
                    keptDeprioritized += slot
                    deprioritizedAssignedCounts[primaryKey] = alreadyScheduled + 1
                } else {
                    droppedFallback += slot
                }
            }
        }

        val working = (keptNormal + keptDeprioritized).toMutableList()
        // If user deprioritized almost everything, backfill minimally to keep at least 3 exercises
        while (working.size < 3 && droppedFallback.isNotEmpty()) {
            working += droppedFallback.removeAt(0)
        }

        // Fit base plan into the day's exercise budget before injecting More-Focus slots
        while (working.size > maxSlots) {
            working.removeAt(working.lastIndex)
        }

        // 2. Actively schedule More-Focus (emphasized) muscles, replacing lower-priority slots when at capacity
        if (emphasized.isNotEmpty()) {
            val compatible = emphasized
                .filter { isMuscleCompatibleWithDay(it, dayTitle) }
                .ifEmpty { emphasized.toList() }
                .sortedWith(
                    compareBy<MuscleGroup>(
                        { emphasizedAssignedCounts[it] ?: 0 },
                        { m -> if (working.any { m in it.primaryMuscles && it.primaryMuscles.size == 1 }) 1 else 0 }
                    )
                )

            val slotsToInject = compatible.take(2)
            for (muscle in slotsToInject) {
                // Skip if today already has an explicit single-muscle slot for this emphasized muscle
                // AND we already gave it at least one emphasized bonus earlier in the cycle
                val alreadyExplicitToday = working.any { it.primaryMuscles == setOf(muscle) }
                val timesAssigned = emphasizedAssignedCounts[muscle] ?: 0
                if (alreadyExplicitToday && timesAssigned > 0) continue

                val newSlot = MovementSlot(
                    primaryMuscles = setOf(muscle),
                    preferredPatterns = listOf(preferredPatternFor(muscle)),
                    isCompound = false
                )

                if (working.size < maxSlots) {
                    working += newSlot
                    emphasizedAssignedCounts[muscle] = timesAssigned + 1
                } else {
                    // Replace lowest-priority slot: deprioritized first, then non-emphasized isolation, then last non-emphasized slot
                    val replaceIdx = working.indexOfLast { s ->
                        s.primaryMuscles.all { it in deprioritized }
                    }.takeIf { it >= 0 }
                        ?: working.indexOfLast { s ->
                            !s.isCompound && s.primaryMuscles.none { it in emphasized }
                        }.takeIf { it >= 0 }
                        ?: working.indexOfLast { s ->
                            s.primaryMuscles.none { it in emphasized }
                        }

                    if (replaceIdx >= 0) {
                        working[replaceIdx] = newSlot
                        emphasizedAssignedCounts[muscle] = timesAssigned + 1
                    }
                }
            }
        }

        return working
    }

    private fun pickExerciseForSlot(
        slot: MovementSlot,
        eligible: List<ExerciseWithMuscles>,
        fallbackCatalog: List<ExerciseWithMuscles>,
        usedToday: Set<String>,
        usedCountsAcrossCycle: Map<String, Int>,
        priorities: Map<MuscleGroup, MusclePriority>,
        goal: TrainingGoal
    ): ExerciseWithMuscles? {
        fun scoreCandidate(item: ExerciseWithMuscles): Double {
            val primaryHit = item.muscleMaps
                .filter { MuscleGroup.fromKey(it.muscleGroup) in slot.primaryMuscles }
                .maxOfOrNull { it.volumeCredit } ?: 0.0
            if (primaryHit <= 0.0) return -1000.0

            var score = primaryHit * 100.0
            val patternIndex = slot.preferredPatterns.indexOf(item.exercise.movementPattern)
            if (patternIndex >= 0) {
                score += (30.0 - patternIndex * 8.0)
            }
            // Prefer exercises targeting emphasized muscles and avoid deprioritized ones in multi-muscle slots
            val topMuscles = item.muscleMaps
                .filter { it.volumeCredit >= 0.75 }
                .mapNotNull { MuscleGroup.fromKey(it.muscleGroup) }
            if (topMuscles.any { priorities[it] == MusclePriority.EMPHASIZE }) {
                score += 45.0
            }
            if (topMuscles.isNotEmpty() && topMuscles.all { priorities[it] == MusclePriority.DEPRIORITIZE } &&
                !slot.primaryMuscles.all { priorities[it] == MusclePriority.DEPRIORITIZE }
            ) {
                score -= 45.0
            }
            if (goal == TrainingGoal.STRENGTH && slot.isCompound && item.exercise.equipmentType == EquipmentType.BARBELL) {
                score += 18.0
            }
            if (goal == TrainingGoal.HYPERTROPHY && !slot.isCompound &&
                (item.exercise.equipmentType == EquipmentType.CABLE || item.exercise.equipmentType == EquipmentType.MACHINE)
            ) {
                score += 10.0
            }
            val timesUsed = usedCountsAcrossCycle[item.exercise.id] ?: 0
            score -= timesUsed * 24.0
            return score
        }

        val availableNow = eligible.filter { it.exercise.id !in usedToday }
        val bestEligible = availableNow
            .map { it to scoreCandidate(it) }
            .filter { it.second > 0.0 }
            .maxByOrNull { it.second }
            ?.first

        if (bestEligible != null) return bestEligible

        // Fallback preferring bodyweight exercises before general catalog
        val bodyweightFallback = fallbackCatalog
            .filter { it.exercise.id !in usedToday && it.exercise.equipmentType == EquipmentType.BODYWEIGHT }
            .map { it to scoreCandidate(it) }
            .filter { it.second > 0.0 }
            .maxByOrNull { it.second }
            ?.first
        if (bodyweightFallback != null) return bodyweightFallback

        return fallbackCatalog
            .filter { it.exercise.id !in usedToday }
            .map { it to scoreCandidate(it) }
            .filter { it.second > 0.0 }
            .maxByOrNull { it.second }
            ?.first
    }

    private fun computeTargetSets(
        isCompound: Boolean,
        experience: ExperienceLevel,
        priority: MusclePriority,
        durationCap: Int
    ): Int {
        var sets = when (experience) {
            ExperienceLevel.NONE -> 2
            ExperienceLevel.BEGINNER -> 3
            ExperienceLevel.INTERMEDIATE -> 3
            ExperienceLevel.ADVANCED -> if (isCompound) 4 else 3
        }
        when (priority) {
            MusclePriority.EMPHASIZE -> sets += 1
            MusclePriority.DEPRIORITIZE -> sets -= 1
            MusclePriority.NORMAL -> Unit
        }
        if (durationCap <= 25) {
            sets = sets.coerceAtMost(2)
        } else if (durationCap <= 40) {
            sets = sets.coerceAtMost(3)
        }
        return sets.coerceIn(2, 5)
    }

    private fun computeRepRange(
        goal: TrainingGoal,
        scheme: ProgressionScheme,
        isCompound: Boolean,
        sessionVariantIndex: Int
    ): Pair<Int, Int> {
        if (scheme == ProgressionScheme.UNDULATING) {
            return when (sessionVariantIndex % 3) {
                0 -> if (isCompound) 5 to 7 else 8 to 12
                1 -> if (isCompound) 8 to 10 else 10 to 15
                else -> if (isCompound) 10 to 12 else 12 to 16
            }
        }
        return when (goal) {
            TrainingGoal.STRENGTH -> if (isCompound) 4 to 6 else 8 to 10
            TrainingGoal.BALANCED -> if (isCompound) 5 to 8 else 10 to 14
            TrainingGoal.HYPERTROPHY -> if (isCompound) 6 to 10 else 10 to 15
        }
    }
}
