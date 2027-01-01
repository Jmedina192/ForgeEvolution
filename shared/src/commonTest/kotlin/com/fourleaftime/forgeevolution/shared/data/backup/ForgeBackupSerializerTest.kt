package com.fourleaftime.forgeevolution.shared.data.backup

import com.fourleaftime.forgeevolution.shared.data.local.ExerciseEntity
import com.fourleaftime.forgeevolution.shared.data.local.GymProfileEntity
import com.fourleaftime.forgeevolution.shared.data.local.LoggedSetEntity
import com.fourleaftime.forgeevolution.shared.data.local.UserProfileEntity
import com.fourleaftime.forgeevolution.shared.data.local.WorkoutSessionEntity
import com.fourleaftime.forgeevolution.shared.model.EquipmentType
import com.fourleaftime.forgeevolution.shared.model.MovementPattern
import com.fourleaftime.forgeevolution.shared.model.SetType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ForgeBackupSerializerTest {

    @Test
    fun jsonBackupRoundTripPreservesProfileGymsAndSets() {
        val original = ForgeBackupSnapshot(
            exportedAtEpoch = 1_750_000_000_000L,
            userProfile = UserProfileEntity(displayName = "Julio", bodyWeightKg = 86.5f),
            musclePriorities = emptyList(),
            exercises = listOf(
                ExerciseEntity(
                    id = "custom_1",
                    name = "Belt Squat",
                    movementPattern = MovementPattern.SQUAT,
                    equipmentType = EquipmentType.MACHINE,
                    formCues = "Stay upright",
                    isCustom = true
                )
            ),
            exerciseMuscleMaps = emptyList(),
            gymProfiles = listOf(GymProfileEntity(id = 1, name = "Home Garage", isDefault = true)),
            gymPlates = emptyList(),
            programs = emptyList(),
            workoutDays = emptyList(),
            workoutDayExercises = emptyList(),
            workoutSessions = listOf(WorkoutSessionEntity(id = 42, workoutDayId = null, gymProfileId = 1, title = "Upper A", startTimeEpoch = 1_750_000_000_000L)),
            loggedSets = listOf(LoggedSetEntity(id = 9, sessionId = 42, exerciseId = "barbell_bench_press", setOrder = 1, setType = SetType.NORMAL, weight = 185f, reps = 8, rir = 2, isCompleted = true)),
            bodyMeasurements = emptyList()
        )

        val json = ForgeBackupSerializer.toJson(original)
        val restored = ForgeBackupSerializer.fromJson(json)

        assertEquals("Julio", restored.userProfile?.displayName)
        assertEquals(1, restored.gymProfiles.size)
        assertEquals("Home Garage", restored.gymProfiles.first().name)
        assertEquals(1, restored.loggedSets.size)
        assertEquals(185f, restored.loggedSets.first().weight)
        assertEquals(2, restored.loggedSets.first().rir)
    }

    @Test
    fun csvExportProducesValidHeadersAndEstimated1RM() {
        val sessions = listOf(WorkoutSessionEntity(id = 1, workoutDayId = null, gymProfileId = null, title = "Upper A, Push", startTimeEpoch = 1000L))
        val sets = listOf(LoggedSetEntity(id = 1, sessionId = 1, exerciseId = "barbell_bench_press", setOrder = 1, weight = 200f, reps = 8, rir = 2, isCompleted = true))
        val exMap = mapOf(
            "barbell_bench_press" to ExerciseEntity("barbell_bench_press", "Barbell Bench Press", MovementPattern.HORIZONTAL_PUSH, EquipmentType.BARBELL, formCues = "")
        )

        val csv = ForgeBackupSerializer.toCsv(sessions, sets, exMap)
        val lines = csv.trim().lines()
        assertEquals(2, lines.size)
        assertTrue(lines[0].contains("est_1rm"))
        assertTrue(lines[1].contains("\"Upper A, Push\""))
        assertTrue(lines[1].contains("Barbell Bench Press"))
    }
}
