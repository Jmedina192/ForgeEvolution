package com.fourleaftime.forgeevolution.shared.domain.engine

import com.fourleaftime.forgeevolution.shared.data.local.ExerciseMuscleMapEntity
import com.fourleaftime.forgeevolution.shared.data.local.ExerciseWithMuscles
import com.fourleaftime.forgeevolution.shared.data.seed.ForgeSeedData
import com.fourleaftime.forgeevolution.shared.model.MuscleGroup
import com.fourleaftime.forgeevolution.shared.model.MusclePriority
import com.fourleaftime.forgeevolution.shared.model.ProgressionScheme
import com.fourleaftime.forgeevolution.shared.model.SetRirPattern
import com.fourleaftime.forgeevolution.shared.model.TrainingDensity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ProgramGeneratorTest {

    private val fullCatalog: List<ExerciseWithMuscles> = ForgeSeedData.exercises.map { spec ->
        ExerciseWithMuscles(
            exercise = spec.entity,
            muscleMaps = spec.credits.map { (muscle, credit) ->
                ExerciseMuscleMapEntity(
                    exerciseId = spec.entity.id,
                    muscleGroup = muscle.name,
                    volumeCredit = credit
                )
            }
        )
    }

    @Test
    fun respects7QuestionCapabilityChecksWhenFilteringExercises() {
        val config = ProgramGenerationConfig(
            canDo5PullUps = false,
            canDo10Dips = false,
            canBarbellBench = false,
            canBarbellSquat = false,
            canBarbellOhp = false,
            trainingDaysPerCycle = 4,
            cycleLengthDays = 7
        )
        val plan = ProgramGenerator.generate(config, fullCatalog)
        val allExerciseIds = plan.days.flatMap { it.exercises }.map { it.exercise.exercise.id }.toSet()

        assertFalse("pull_up" in allExerciseIds)
        assertFalse("weighted_dip" in allExerciseIds)
        assertFalse("barbell_bench_press" in allExerciseIds)
        assertFalse("barbell_back_squat" in allExerciseIds)
        assertFalse("barbell_ohp" in allExerciseIds)
        assertEquals(4, plan.trainingDaysCount)
    }

    @Test
    fun homeGymPresetUsesOnlyAllowedEquipment() {
        val config = ProgramGenerationConfig(
            gymPreset = GymPreset.HOME,
            selectedEquipmentIds = GymPreset.HOME.defaultEquipmentIds(),
            trainingDaysPerCycle = 3,
            cycleLengthDays = 7
        )
        val plan = ProgramGenerator.generate(config, fullCatalog)
        val allExercises = plan.days.flatMap { it.exercises }.map { it.exercise.exercise }

        assertTrue(allExercises.isNotEmpty())
        assertTrue(allExercises.all { it.equipmentType in config.availableEquipmentTypes })
    }

    @Test
    fun supportsNonWeekly10DayMicroCycleAndDensityBudget() {
        val lowDensity = ProgramGenerationConfig(
            trainingDaysPerCycle = 5,
            cycleLengthDays = 10,
            sessionDurationCapMinutes = 45,
            trainingDensity = TrainingDensity.LOW,
            progressionScheme = ProgressionScheme.UNDULATING
        )
        val highDensity = lowDensity.copy(trainingDensity = TrainingDensity.HIGH)

        val lowPlan = ProgramGenerator.generate(lowDensity, fullCatalog)
        val highPlan = ProgramGenerator.generate(highDensity, fullCatalog)

        assertEquals(10, lowPlan.days.size)
        assertEquals(5, lowPlan.trainingDaysCount)
        val lowTotalSets = lowPlan.days.flatMap { it.exercises }.sumOf { it.targetSets }
        val highTotalSets = highPlan.days.flatMap { it.exercises }.sumOf { it.targetSets }
        assertTrue(highTotalSets > lowTotalSets, "Expected High density sets ($highTotalSets) > Low ($lowTotalSets)")
    }

    @Test
    fun setToSetRirPatternGeneratesDecreasingAndIncreasingRamps() {
        val decPlan = ProgramGenerator.generate(
            ProgramGenerationConfig(setRirPattern = SetRirPattern.DECREASING),
            fullCatalog
        )
        val incPlan = ProgramGenerator.generate(
            ProgramGenerationConfig(setRirPattern = SetRirPattern.INCREASING),
            fullCatalog
        )

        val decFirstEx = decPlan.days.first { !it.isRestDay }.exercises.first()
        val incFirstEx = incPlan.days.first { !it.isRestDay }.exercises.first()

        assertTrue(decFirstEx.setTargets.first().targetRir >= decFirstEx.setTargets.last().targetRir)
        assertTrue(incFirstEx.setTargets.first().targetRir <= incFirstEx.setTargets.last().targetRir)
        assertTrue(decPlan.days.first { !it.isRestDay }.targetMuscles.isNotEmpty())
    }

    @Test
    fun emphasizedMuscleReceivesMoreWeeklyVolumeThanDeprioritized() {
        val base = ProgramGenerationConfig(trainingDaysPerCycle = 4, cycleLengthDays = 7)
        val emphasizedChest = base.copy(
            musclePriorities = base.musclePriorities + (MuscleGroup.CHEST to MusclePriority.EMPHASIZE)
        )
        val deprioritizedChest = base.copy(
            musclePriorities = base.musclePriorities + (MuscleGroup.CHEST to MusclePriority.DEPRIORITIZE)
        )

        val highPlan = ProgramGenerator.generate(emphasizedChest, fullCatalog)
        val lowPlan = ProgramGenerator.generate(deprioritizedChest, fullCatalog)

        val highVol = highPlan.projectedWeeklyVolume[MuscleGroup.CHEST] ?: 0.0
        val lowVol = lowPlan.projectedWeeklyVolume[MuscleGroup.CHEST] ?: 0.0
        assertTrue(highVol > lowVol, "Expected emphasized chest ($highVol) > deprioritized ($lowVol)")
    }

    @Test
    fun schedulesCardioDaysWhenCardioExperienceIsEnabled() {
        val withCardio = ProgramGenerator.generate(
            ProgramGenerationConfig(
                trainingDaysPerCycle = 4,
                cycleLengthDays = 7,
                cardioExperience = com.fourleaftime.forgeevolution.shared.model.CardioExperience.INTERMEDIATE
            ),
            fullCatalog
        )
        val noCardio = ProgramGenerator.generate(
            ProgramGenerationConfig(
                trainingDaysPerCycle = 4,
                cycleLengthDays = 7,
                cardioExperience = com.fourleaftime.forgeevolution.shared.model.CardioExperience.NONE
            ),
            fullCatalog
        )

        assertEquals(4, withCardio.trainingDaysCount)
        assertTrue(withCardio.cardioDaysCount >= 1, "Expected at least 1 cardio day, got ${withCardio.cardioDaysCount}")
        assertTrue(withCardio.days.any { day -> day.exercises.any { it.exercise.exercise.movementPattern.isCardio } })
        assertEquals(0, noCardio.cardioDaysCount)
    }

    @Test
    fun emphasizedNewAndAccessoryMusclesGetDedicatedExercisesEvenWithinStandardTimeBudget() {
        val base = ProgramGenerationConfig(
            trainingDaysPerCycle = 4,
            cycleLengthDays = 7,
            sessionDurationCapMinutes = 55
        )
        val config = base.copy(
            musclePriorities = base.musclePriorities + mapOf(
                MuscleGroup.OBLIQUES to MusclePriority.EMPHASIZE,
                MuscleGroup.SERRATUS to MusclePriority.EMPHASIZE,
                MuscleGroup.ABDUCTORS to MusclePriority.EMPHASIZE,
                MuscleGroup.TIBIALIS to MusclePriority.EMPHASIZE,
                MuscleGroup.CALVES to MusclePriority.DEPRIORITIZE,
                MuscleGroup.BICEPS to MusclePriority.DEPRIORITIZE
            )
        )
        val plan = ProgramGenerator.generate(config, fullCatalog)
        val allPrescriptions = plan.days.flatMap { it.exercises }

        fun hasPrimaryFor(muscle: MuscleGroup): Boolean = allPrescriptions.any { p ->
            p.exercise.muscleMaps.any { it.muscleGroup == muscle.name && it.volumeCredit >= 1.0 }
        }

        assertTrue(hasPrimaryFor(MuscleGroup.OBLIQUES), "Expected dedicated Obliques exercise")
        assertTrue(hasPrimaryFor(MuscleGroup.SERRATUS), "Expected dedicated Serratus exercise")
        assertTrue(hasPrimaryFor(MuscleGroup.ABDUCTORS), "Expected dedicated Abductors exercise")
        assertTrue(hasPrimaryFor(MuscleGroup.TIBIALIS), "Expected dedicated Tibialis exercise")
        assertFalse(hasPrimaryFor(MuscleGroup.CALVES), "Deprioritized Calves isolation should be dropped")
        assertFalse(hasPrimaryFor(MuscleGroup.BICEPS), "Deprioritized Biceps isolation should be dropped")
    }

    @Test
    fun aiPersonalizationAppliesValidSwapsAndRejectsUnknownIds() {
        val config = ProgramGenerationConfig(trainingDaysPerCycle = 4, cycleLengthDays = 7)
        val base = ProgramGenerator.generate(config, fullCatalog)
        val firstDay = base.days.first { !it.isRestDay && !it.isCardioDay }
        val targetToReplace = firstDay.exercises.first().exercise.exercise.id
        val candidateReplacement = ProgramGenerator.eligibleStrengthCatalog(config, fullCatalog)
            .first { cand -> firstDay.exercises.none { it.exercise.exercise.id == cand.exercise.id } }
            .exercise.id

        val personalized = ProgramGenerator.applyAiPersonalization(
            basePlan = base,
            config = config,
            catalog = fullCatalog,
            customProgramName = "Combat Shoulder Armor",
            swaps = listOf(
                AiExerciseSwap(targetToReplace, candidateReplacement),
                AiExerciseSwap("non_existent_old", "hallucinated_exercise_id")
            ),
            rirDelta = 1,
            rationale = "Tailored for shoulder longevity and sparring recovery.",
            designedByBadge = "Gemini Nano · On-Device"
        )

        val updatedIds = personalized.days.flatMap { it.exercises }.map { it.exercise.exercise.id }.toSet()
        assertEquals("Combat Shoulder Armor", personalized.programName)
        assertEquals("Gemini Nano · On-Device", personalized.aiDesignedByBadge)
        assertTrue(candidateReplacement in updatedIds)
        assertFalse("hallucinated_exercise_id" in updatedIds)
    }
}
