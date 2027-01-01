package com.fourleaftime.forgeevolution.shared.domain.engine

import com.fourleaftime.forgeevolution.shared.data.local.GymEquipmentPlateEntity
import com.fourleaftime.forgeevolution.shared.data.local.LoggedSetEntity
import com.fourleaftime.forgeevolution.shared.model.EquipmentType
import com.fourleaftime.forgeevolution.shared.model.ExperienceLevel
import com.fourleaftime.forgeevolution.shared.model.MovementPattern
import com.fourleaftime.forgeevolution.shared.model.MuscleGroup
import com.fourleaftime.forgeevolution.shared.model.MusclePriority
import com.fourleaftime.forgeevolution.shared.model.ProgressionScheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ForgeEngineTest {

    private val commercialPlates = listOf(
        GymEquipmentPlateEntity(gymProfileId = 1, plateWeight = 45f, count = 8),
        GymEquipmentPlateEntity(gymProfileId = 1, plateWeight = 35f, count = 2),
        GymEquipmentPlateEntity(gymProfileId = 1, plateWeight = 25f, count = 4),
        GymEquipmentPlateEntity(gymProfileId = 1, plateWeight = 10f, count = 6),
        GymEquipmentPlateEntity(gymProfileId = 1, plateWeight = 5f, count = 4),
        GymEquipmentPlateEntity(gymProfileId = 1, plateWeight = 2.5f, count = 4)
    )

    @Test
    fun plateCalculatorComputesExact225LbLoadout() {
        val loadout = PlateCalculator.calculateBarbellLoadout(
            targetWeight = 225f,
            barbellWeight = 45f,
            availablePlates = commercialPlates
        )
        assertTrue(loadout.isExact)
        assertEquals(225f, loadout.achievedWeight)
        assertEquals(listOf(PlateCount(45f, 2)), loadout.platesPerSide)
    }

    @Test
    fun plateCalculatorRespectsLimitedGaragePlateCount() {
        val limitedGarage = listOf(
            GymEquipmentPlateEntity(gymProfileId = 2, plateWeight = 45f, count = 2), // only 1 pair
            GymEquipmentPlateEntity(gymProfileId = 2, plateWeight = 25f, count = 2),
            GymEquipmentPlateEntity(gymProfileId = 2, plateWeight = 10f, count = 4)
        )
        val loadout = PlateCalculator.calculateBarbellLoadout(
            targetWeight = 225f,
            barbellWeight = 45f,
            availablePlates = limitedGarage
        )
        // 45 bar + 2*(45 + 25 + 20) = 225
        assertTrue(loadout.isExact)
        assertEquals(3, loadout.platesPerSide.size)
        assertEquals(PlateCount(45f, 1), loadout.platesPerSide[0])
        assertEquals(PlateCount(25f, 1), loadout.platesPerSide[1])
        assertEquals(PlateCount(10f, 2), loadout.platesPerSide[2])
    }

    @Test
    fun warmupGeneratorProducesAscendingSubmaximalSets() {
        val warmups = WarmupGenerator.generateWarmups(
            workingWeight = 225f,
            barbellWeight = 45f,
            minIncrement = 5f,
            isBarbellExercise = true,
            movementPattern = MovementPattern.SQUAT,
            primaryMuscle = MuscleGroup.QUADS
        )
        assertTrue(warmups.size >= 3)
        assertTrue(warmups.all { it.weight in 45f..220f })
        assertTrue(warmups.zipWithNext().all { (a, b) -> a.weight < b.weight })
    }

    @Test
    fun warmupGeneratorCustomizesByMovementAndSupportsBodyweight() {
        val benchDrills = WarmupGenerator.generatePrepDrills(MovementPattern.HORIZONTAL_PUSH, MuscleGroup.CHEST)
        val squatDrills = WarmupGenerator.generatePrepDrills(MovementPattern.SQUAT, MuscleGroup.QUADS)
        assertTrue(benchDrills.isNotEmpty() && squatDrills.isNotEmpty())
        assertTrue(benchDrills.first().title != squatDrills.first().title)

        val benchWarmups = WarmupGenerator.generateWarmups(
            workingWeight = 185f,
            movementPattern = MovementPattern.HORIZONTAL_PUSH,
            primaryMuscle = MuscleGroup.CHEST
        )
        val squatWarmups = WarmupGenerator.generateWarmups(
            workingWeight = 185f,
            movementPattern = MovementPattern.SQUAT,
            primaryMuscle = MuscleGroup.QUADS
        )
        assertTrue(benchWarmups.first().cue != squatWarmups.first().cue)

        val bwWarmups = WarmupGenerator.generateWarmups(
            workingWeight = 0f,
            isBarbellExercise = false,
            movementPattern = MovementPattern.VERTICAL_PULL,
            equipmentType = EquipmentType.BODYWEIGHT,
            primaryMuscle = MuscleGroup.LATS
        )
        assertEquals(2, bwWarmups.size)
        assertTrue(bwWarmups.all { it.reps > 0 })
    }

    @Test
    fun intraWorkoutProgressionIncreasesWeightWhenOvershootingRir() {
        val next = ProgressionEngine.suggestNextSetIntraWorkout(
            previousWeight = 185f,
            previousReps = 8,
            previousRir = 4, // felt much easier than target 2 RIR
            repRangeMin = 6,
            repRangeMax = 8,
            targetRir = 2,
            minWeightIncrement = 5f
        )
        assertTrue(next.recommendedWeight > 185f)
        assertEquals(5f, next.deltaWeight)
    }

    @Test
    fun intraWorkoutProgressionReducesWeightWhenFatigued() {
        val next = ProgressionEngine.suggestNextSetIntraWorkout(
            previousWeight = 200f,
            previousReps = 5, // below repRangeMin = 6
            previousRir = 0,
            repRangeMin = 6,
            repRangeMax = 8,
            targetRir = 2,
            minWeightIncrement = 5f
        )
        assertTrue(next.recommendedWeight < 200f)
        assertTrue(next.deltaWeight < 0f)
    }

    @Test
    fun interWorkoutProgressionBumpsWeightAtRepCeiling() {
        val history = listOf(
            LoggedSetEntity(sessionId = 10, exerciseId = "barbell_bench_press", setOrder = 1, weight = 185f, reps = 8, rir = 2, isCompleted = true),
            LoggedSetEntity(sessionId = 10, exerciseId = "barbell_bench_press", setOrder = 2, weight = 185f, reps = 8, rir = 2, isCompleted = true),
            LoggedSetEntity(sessionId = 10, exerciseId = "barbell_bench_press", setOrder = 3, weight = 185f, reps = 8, rir = 2, isCompleted = true)
        )
        val recommendation = ProgressionEngine.suggestNextSessionTarget(
            recentWorkingSets = history,
            repRangeMin = 6,
            repRangeMax = 8,
            targetRir = 2,
            scheme = ProgressionScheme.STATIC,
            minWeightIncrement = 5f
        )
        assertEquals(190f, recommendation.recommendedWeight)
        assertEquals(6, recommendation.recommendedReps)
    }

    @Test
    fun muscleVolumeCalculatorScalesTargetsByPriorityAndExperience() {
        val statuses = MuscleVolumeCalculator.evaluateWeeklyVolume(
            volumeByMuscleKey = mapOf(
                MuscleGroup.CHEST.name to 12.0,
                MuscleGroup.BICEPS.name to 2.0
            ),
            prioritiesByMuscleKey = mapOf(
                MuscleGroup.CHEST.name to MusclePriority.EMPHASIZE
            ),
            experienceLevel = ExperienceLevel.INTERMEDIATE
        )
        val chest = statuses.first { it.muscleGroup == MuscleGroup.CHEST }
        val biceps = statuses.first { it.muscleGroup == MuscleGroup.BICEPS }

        // Emphasized Chest min optimal = 10 * 1.25 = 12.5, so 12.0 is MAINTENANCE
        assertEquals(12.5, chest.optimalMinSets)
        assertEquals(VolumeZone.MAINTENANCE, chest.zone)
        assertEquals(VolumeZone.UNDER, biceps.zone)
    }
}
