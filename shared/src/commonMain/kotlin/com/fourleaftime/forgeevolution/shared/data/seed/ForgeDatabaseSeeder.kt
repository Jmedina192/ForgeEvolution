package com.fourleaftime.forgeevolution.shared.data.seed

import com.fourleaftime.forgeevolution.shared.data.local.BodyMeasurementEntity
import com.fourleaftime.forgeevolution.shared.data.local.ForgeDatabase
import com.fourleaftime.forgeevolution.shared.data.local.GymEquipmentPlateEntity
import com.fourleaftime.forgeevolution.shared.data.local.GymProfileEntity
import com.fourleaftime.forgeevolution.shared.data.local.LoggedSetEntity
import com.fourleaftime.forgeevolution.shared.data.local.MusclePriorityEntity
import com.fourleaftime.forgeevolution.shared.data.local.ProgramEntity
import com.fourleaftime.forgeevolution.shared.data.local.UserProfileEntity
import com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayEntity
import com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayExerciseEntity
import com.fourleaftime.forgeevolution.shared.data.local.WorkoutSessionEntity
import com.fourleaftime.forgeevolution.shared.model.BiologicalSex
import com.fourleaftime.forgeevolution.shared.model.ExperienceLevel
import com.fourleaftime.forgeevolution.shared.model.MuscleGroup
import com.fourleaftime.forgeevolution.shared.model.MusclePriority
import com.fourleaftime.forgeevolution.shared.model.ProgressionScheme
import com.fourleaftime.forgeevolution.shared.model.RirCycling
import com.fourleaftime.forgeevolution.shared.model.SetType
import com.fourleaftime.forgeevolution.shared.model.TrainingGoal
import com.fourleaftime.forgeevolution.shared.model.WeightUnit
import com.fourleaftime.forgeevolution.shared.platform.currentTimeMillis
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ForgeDatabaseSeeder(private val db: ForgeDatabase) {

    private val seedMutex = Mutex()

    suspend fun seedIfEmpty() = seedMutex.withLock {
        ensureExerciseCatalogSeeded()

        // Only populate initial data on a true brand-new install (no user profile yet).
        // If the user explicitly chose "Start Fresh", user_profile exists with hasCompletedOnboarding = false
        // so we must NOT overwrite their clean slate on app restart.
        if (db.userProfileDao().getProfile() == null) {
            seedDemoDataLocked()
        }
    }

    /**
     * Deletes all user training data (workouts, sets, programs, gyms, measurements, daily activity)
     * while preserving the built-in exercise library so the user can start from a completely clean slate.
     */
    suspend fun resetToFreshState() = seedMutex.withLock {
        val now = currentTimeMillis()
        clearAllUserDataLocked()
        ensureExerciseCatalogSeeded()

        db.userProfileDao().upsertProfile(
            UserProfileEntity(
                id = 1,
                displayName = "Forge Athlete",
                sex = BiologicalSex.UNSPECIFIED,
                heightCm = 178f,
                bodyWeightKg = 80f,
                bodyFatBracket = "13-17%",
                experienceLevel = ExperienceLevel.INTERMEDIATE,
                preferredUnit = WeightUnit.LB,
                hasCompletedOnboarding = false,
                updatedAtEpoch = now
            )
        )
        db.userProfileDao().upsertMusclePriorities(
            MuscleGroup.entries.map { muscle ->
                MusclePriorityEntity(
                    muscleGroup = muscle.name,
                    priority = MusclePriority.NORMAL
                )
            }
        )
    }

    /**
     * Replaces current user data with a complete, realistic demo dataset (2 gym profiles,
     * active 4-day Upper/Lower program, 4 completed sessions from this week, and 14-day body
     * weight + activity trends) so every Dashboard, Levels, and Workout feature can be explored.
     */
    suspend fun seedDemoData() = seedMutex.withLock {
        clearAllUserDataLocked()
        ensureExerciseCatalogSeeded()
        seedDemoDataLocked()
    }

    private suspend fun ensureExerciseCatalogSeeded() {
        if (db.exerciseDao().countExercises() < ForgeSeedData.exercises.size) {
            db.exerciseDao().insertExercises(ForgeSeedData.exercises.map { it.entity })
            db.exerciseDao().insertMuscleMaps(ForgeSeedData.muscleMaps())
        }
    }

    private suspend fun clearAllUserDataLocked() {
        db.workoutSessionDao().deleteAllLoggedSets()
        db.workoutSessionDao().deleteAllSessions()
        db.programDao().deleteAllWorkoutDayExercises()
        db.programDao().deleteAllWorkoutDays()
        db.programDao().deleteAllPrograms()
        db.analyticsDao().deleteAllBodyMeasurements()
        db.dailyActivityDao().deleteAllDailyActivity()
        db.coachMessageDao().deleteAllMessages()
        db.gymProfileDao().deleteAllPlates()
        db.gymProfileDao().deleteAllGymProfiles()
        db.userProfileDao().deleteAllMusclePriorities()
        db.userProfileDao().deleteProfile()
    }

    private suspend fun seedDemoDataLocked() {
        val now = currentTimeMillis()
        val dayMs = 24L * 60 * 60 * 1000

        // 1. Demo User Profile & Muscle Priorities
        db.userProfileDao().upsertProfile(
            UserProfileEntity(
                id = 1,
                displayName = "Forge Athlete",
                sex = BiologicalSex.UNSPECIFIED,
                heightCm = 178f,
                bodyWeightKg = 80f,
                bodyFatBracket = "13-17%",
                experienceLevel = ExperienceLevel.INTERMEDIATE,
                preferredUnit = WeightUnit.LB,
                canDo5PullUps = true,
                canDo15PushUps = true,
                canBarbellBench = true,
                canBarbellOhp = true,
                hasCompletedOnboarding = true,
                updatedAtEpoch = now
            )
        )
        db.userProfileDao().upsertMusclePriorities(
            MuscleGroup.entries.map { muscle ->
                MusclePriorityEntity(
                    muscleGroup = muscle.name,
                    priority = MusclePriority.NORMAL
                )
            }
        )

        // 2. Demo Body Weight Trend (14 days) + Weekly Activity Measurements
        val weightSamples = listOf(
            13 to 178.4f,
            11 to 178.0f,
            9 to 177.8f,
            7 to 177.3f,
            5 to 177.1f,
            3 to 176.8f,
            1 to 176.6f,
            0 to 176.4f
        )
        weightSamples.forEach { (daysAgo, lbs) ->
            db.analyticsDao().insertBodyMeasurement(
                BodyMeasurementEntity(
                    timestampEpoch = now - daysAgo * dayMs,
                    metricType = "WEIGHT",
                    value = lbs,
                    unit = "LB"
                )
            )
        }
        // Recent cardio, sleep, hydration, and protein tracker entries
        db.analyticsDao().insertBodyMeasurement(
            BodyMeasurementEntity(timestampEpoch = now - 3 * dayMs, metricType = "CARDIO_MIN", value = 35f, unit = "min")
        )
        db.analyticsDao().insertBodyMeasurement(
            BodyMeasurementEntity(timestampEpoch = now - 1 * dayMs, metricType = "CARDIO_MIN", value = 30f, unit = "min")
        )
        for (d in 0..4) {
            db.analyticsDao().insertBodyMeasurement(
                BodyMeasurementEntity(timestampEpoch = now - d * dayMs, metricType = "SLEEP_HRS", value = if (d % 2 == 0) 7.5f else 8.0f, unit = "hrs")
            )
            db.analyticsDao().insertBodyMeasurement(
                BodyMeasurementEntity(timestampEpoch = now - d * dayMs, metricType = "PROTEIN_DAY", value = 1f, unit = "days")
            )
        }

        // 3. Demo Gym Profiles & Plate Inventories
        val commercialGymId = db.gymProfileDao().insertGymProfile(
            GymProfileEntity(
                name = "Commercial Gym",
                presetType = "COMMERCIAL",
                availableBarbellWeight = 45f,
                minWeightIncrement = 5f,
                unit = WeightUnit.LB,
                isDefault = true,
                equipmentItemsCsv = EquipmentCatalog.defaultIdsForPreset("COMMERCIAL").joinToString(",")
            )
        )
        db.gymProfileDao().insertPlates(
            listOf(
                GymEquipmentPlateEntity(gymProfileId = commercialGymId, plateWeight = 45f, count = 8),
                GymEquipmentPlateEntity(gymProfileId = commercialGymId, plateWeight = 35f, count = 2),
                GymEquipmentPlateEntity(gymProfileId = commercialGymId, plateWeight = 25f, count = 4),
                GymEquipmentPlateEntity(gymProfileId = commercialGymId, plateWeight = 10f, count = 6),
                GymEquipmentPlateEntity(gymProfileId = commercialGymId, plateWeight = 5f, count = 4),
                GymEquipmentPlateEntity(gymProfileId = commercialGymId, plateWeight = 2.5f, count = 4)
            )
        )

        val garageGymId = db.gymProfileDao().insertGymProfile(
            GymProfileEntity(
                name = "Garage Gym",
                presetType = "GARAGE",
                availableBarbellWeight = 45f,
                minWeightIncrement = 5f,
                unit = WeightUnit.LB,
                isDefault = false,
                equipmentItemsCsv = EquipmentCatalog.defaultIdsForPreset("GARAGE").joinToString(",")
            )
        )
        db.gymProfileDao().insertPlates(
            listOf(
                GymEquipmentPlateEntity(gymProfileId = garageGymId, plateWeight = 45f, count = 4),
                GymEquipmentPlateEntity(gymProfileId = garageGymId, plateWeight = 25f, count = 2),
                GymEquipmentPlateEntity(gymProfileId = garageGymId, plateWeight = 10f, count = 4),
                GymEquipmentPlateEntity(gymProfileId = garageGymId, plateWeight = 5f, count = 4),
                GymEquipmentPlateEntity(gymProfileId = garageGymId, plateWeight = 2.5f, count = 2)
            )
        )

        // 4. Demo Active Program (4-Day Upper / Lower Hypertrophy)
        val programId = db.programDao().insertProgram(
            ProgramEntity(
                name = "Forge Upper / Lower",
                goal = TrainingGoal.HYPERTROPHY,
                cycleLengthDays = 7,
                sessionDurationCapMinutes = 60,
                progressionScheme = ProgressionScheme.STATIC,
                rirCycling = RirCycling.VARIED,
                accentColorHex = "#F97316",
                iconKey = "fitness_center",
                isActive = true
            )
        )

        val upperAId = db.programDao().insertWorkoutDay(
            WorkoutDayEntity(
                programId = programId,
                dayOrder = 1,
                name = "Upper A · Push & Pull",
                isRestDay = false,
                defaultGymProfileId = commercialGymId
            )
        )
        db.programDao().insertWorkoutDayExercises(
            listOf(
                WorkoutDayExerciseEntity(workoutDayId = upperAId, exerciseId = "barbell_bench_press", sortOrder = 1, targetSets = 3, repRangeMin = 6, repRangeMax = 8, targetRir = 2, restSeconds = 150),
                WorkoutDayExerciseEntity(workoutDayId = upperAId, exerciseId = "chest_supported_row", sortOrder = 2, targetSets = 3, repRangeMin = 8, repRangeMax = 10, targetRir = 2, restSeconds = 120),
                WorkoutDayExerciseEntity(workoutDayId = upperAId, exerciseId = "incline_db_press", sortOrder = 3, targetSets = 3, repRangeMin = 8, repRangeMax = 12, targetRir = 2, restSeconds = 120),
                WorkoutDayExerciseEntity(workoutDayId = upperAId, exerciseId = "lat_pulldown", sortOrder = 4, targetSets = 3, repRangeMin = 8, repRangeMax = 12, targetRir = 2, restSeconds = 120),
                WorkoutDayExerciseEntity(workoutDayId = upperAId, exerciseId = "cable_lateral_raise", sortOrder = 5, targetSets = 3, repRangeMin = 12, repRangeMax = 15, targetRir = 1, restSeconds = 75),
                WorkoutDayExerciseEntity(workoutDayId = upperAId, exerciseId = "overhead_cable_tricep_ext", sortOrder = 6, targetSets = 3, repRangeMin = 10, repRangeMax = 14, targetRir = 1, restSeconds = 75)
            )
        )

        val lowerAId = db.programDao().insertWorkoutDay(
            WorkoutDayEntity(
                programId = programId,
                dayOrder = 2,
                name = "Lower A · Quad Focus",
                isRestDay = false,
                defaultGymProfileId = commercialGymId
            )
        )
        db.programDao().insertWorkoutDayExercises(
            listOf(
                WorkoutDayExerciseEntity(workoutDayId = lowerAId, exerciseId = "barbell_back_squat", sortOrder = 1, targetSets = 3, repRangeMin = 6, repRangeMax = 8, targetRir = 2, restSeconds = 180),
                WorkoutDayExerciseEntity(workoutDayId = lowerAId, exerciseId = "romanian_deadlift", sortOrder = 2, targetSets = 3, repRangeMin = 8, repRangeMax = 10, targetRir = 2, restSeconds = 150),
                WorkoutDayExerciseEntity(workoutDayId = lowerAId, exerciseId = "leg_extension", sortOrder = 3, targetSets = 3, repRangeMin = 10, repRangeMax = 15, targetRir = 1, restSeconds = 90),
                WorkoutDayExerciseEntity(workoutDayId = lowerAId, exerciseId = "seated_leg_curl", sortOrder = 4, targetSets = 3, repRangeMin = 10, repRangeMax = 14, targetRir = 1, restSeconds = 90),
                WorkoutDayExerciseEntity(workoutDayId = lowerAId, exerciseId = "standing_calf_raise", sortOrder = 5, targetSets = 4, repRangeMin = 10, repRangeMax = 15, targetRir = 1, restSeconds = 75),
                WorkoutDayExerciseEntity(workoutDayId = lowerAId, exerciseId = "cable_crunch", sortOrder = 6, targetSets = 3, repRangeMin = 12, repRangeMax = 15, targetRir = 1, restSeconds = 75)
            )
        )

        db.programDao().insertWorkoutDay(
            WorkoutDayEntity(
                programId = programId,
                dayOrder = 3,
                name = "Active Recovery / Rest",
                isRestDay = true,
                defaultGymProfileId = null
            )
        )

        val upperBId = db.programDao().insertWorkoutDay(
            WorkoutDayEntity(
                programId = programId,
                dayOrder = 4,
                name = "Upper B · Shoulders & Back",
                isRestDay = false,
                defaultGymProfileId = commercialGymId
            )
        )
        db.programDao().insertWorkoutDayExercises(
            listOf(
                WorkoutDayExerciseEntity(workoutDayId = upperBId, exerciseId = "seated_db_shoulder_press", sortOrder = 1, targetSets = 3, repRangeMin = 8, repRangeMax = 10, targetRir = 2, restSeconds = 150),
                WorkoutDayExerciseEntity(workoutDayId = upperBId, exerciseId = "pull_up", sortOrder = 2, targetSets = 3, repRangeMin = 6, repRangeMax = 10, targetRir = 2, restSeconds = 150),
                WorkoutDayExerciseEntity(workoutDayId = upperBId, exerciseId = "machine_chest_press", sortOrder = 3, targetSets = 3, repRangeMin = 8, repRangeMax = 12, targetRir = 1, restSeconds = 120),
                WorkoutDayExerciseEntity(workoutDayId = upperBId, exerciseId = "seated_cable_row", sortOrder = 4, targetSets = 3, repRangeMin = 10, repRangeMax = 12, targetRir = 2, restSeconds = 120),
                WorkoutDayExerciseEntity(workoutDayId = upperBId, exerciseId = "face_pull", sortOrder = 5, targetSets = 3, repRangeMin = 12, repRangeMax = 16, targetRir = 2, restSeconds = 75),
                WorkoutDayExerciseEntity(workoutDayId = upperBId, exerciseId = "incline_db_curl", sortOrder = 6, targetSets = 3, repRangeMin = 10, repRangeMax = 14, targetRir = 1, restSeconds = 75)
            )
        )

        val lowerBId = db.programDao().insertWorkoutDay(
            WorkoutDayEntity(
                programId = programId,
                dayOrder = 5,
                name = "Lower B · Posterior Chain",
                isRestDay = false,
                defaultGymProfileId = commercialGymId
            )
        )
        db.programDao().insertWorkoutDayExercises(
            listOf(
                WorkoutDayExerciseEntity(workoutDayId = lowerBId, exerciseId = "hack_squat", sortOrder = 1, targetSets = 3, repRangeMin = 8, repRangeMax = 10, targetRir = 2, restSeconds = 150),
                WorkoutDayExerciseEntity(workoutDayId = lowerBId, exerciseId = "barbell_hip_thrust", sortOrder = 2, targetSets = 3, repRangeMin = 8, repRangeMax = 12, targetRir = 2, restSeconds = 120),
                WorkoutDayExerciseEntity(workoutDayId = lowerBId, exerciseId = "lying_leg_curl", sortOrder = 3, targetSets = 3, repRangeMin = 10, repRangeMax = 14, targetRir = 1, restSeconds = 90),
                WorkoutDayExerciseEntity(workoutDayId = lowerBId, exerciseId = "bulgarian_split_squat", sortOrder = 4, targetSets = 3, repRangeMin = 8, repRangeMax = 12, targetRir = 2, restSeconds = 120),
                WorkoutDayExerciseEntity(workoutDayId = lowerBId, exerciseId = "seated_calf_raise", sortOrder = 5, targetSets = 4, repRangeMin = 12, repRangeMax = 16, targetRir = 1, restSeconds = 75),
                WorkoutDayExerciseEntity(workoutDayId = lowerBId, exerciseId = "hanging_leg_raise", sortOrder = 6, targetSets = 3, repRangeMin = 10, repRangeMax = 15, targetRir = 1, restSeconds = 75)
            )
        )

        db.programDao().insertWorkoutDay(
            WorkoutDayEntity(programId = programId, dayOrder = 6, name = "Rest Day", isRestDay = true)
        )
        db.programDao().insertWorkoutDay(
            WorkoutDayEntity(programId = programId, dayOrder = 7, name = "Rest Day", isRestDay = true)
        )

        // 5. Four completed demo sessions from this week (lights up Front & Back Anatomical Volume Map)
        val fiveDaysAgo = now - 5L * dayMs
        val fourDaysAgo = now - 4L * dayMs
        val twoDaysAgo = now - 2L * dayMs
        val oneDayAgo = now - 1L * dayMs

        val upperASessionId = db.workoutSessionDao().insertSession(
            WorkoutSessionEntity(
                workoutDayId = upperAId,
                gymProfileId = commercialGymId,
                title = "Upper A · Push & Pull",
                startTimeEpoch = fiveDaysAgo,
                endTimeEpoch = fiveDaysAgo + 52 * 60 * 1000,
                notes = "Strong bar speed on bench press"
            )
        )
        db.workoutSessionDao().insertSets(
            listOf(
                LoggedSetEntity(sessionId = upperASessionId, exerciseId = "barbell_bench_press", setOrder = 1, setType = SetType.NORMAL, weight = 185f, reps = 8, rir = 2, isCompleted = true),
                LoggedSetEntity(sessionId = upperASessionId, exerciseId = "barbell_bench_press", setOrder = 2, setType = SetType.NORMAL, weight = 185f, reps = 8, rir = 2, isCompleted = true),
                LoggedSetEntity(sessionId = upperASessionId, exerciseId = "barbell_bench_press", setOrder = 3, setType = SetType.NORMAL, weight = 185f, reps = 8, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = upperASessionId, exerciseId = "chest_supported_row", setOrder = 1, setType = SetType.NORMAL, weight = 115f, reps = 10, rir = 2, isCompleted = true),
                LoggedSetEntity(sessionId = upperASessionId, exerciseId = "chest_supported_row", setOrder = 2, setType = SetType.NORMAL, weight = 115f, reps = 10, rir = 2, isCompleted = true),
                LoggedSetEntity(sessionId = upperASessionId, exerciseId = "chest_supported_row", setOrder = 3, setType = SetType.NORMAL, weight = 115f, reps = 9, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = upperASessionId, exerciseId = "incline_db_press", setOrder = 1, setType = SetType.NORMAL, weight = 65f, reps = 11, rir = 2, isCompleted = true),
                LoggedSetEntity(sessionId = upperASessionId, exerciseId = "incline_db_press", setOrder = 2, setType = SetType.NORMAL, weight = 65f, reps = 10, rir = 2, isCompleted = true),
                LoggedSetEntity(sessionId = upperASessionId, exerciseId = "incline_db_press", setOrder = 3, setType = SetType.NORMAL, weight = 65f, reps = 10, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = upperASessionId, exerciseId = "lat_pulldown", setOrder = 1, setType = SetType.NORMAL, weight = 140f, reps = 11, rir = 2, isCompleted = true),
                LoggedSetEntity(sessionId = upperASessionId, exerciseId = "lat_pulldown", setOrder = 2, setType = SetType.NORMAL, weight = 140f, reps = 10, rir = 2, isCompleted = true),
                LoggedSetEntity(sessionId = upperASessionId, exerciseId = "lat_pulldown", setOrder = 3, setType = SetType.NORMAL, weight = 140f, reps = 10, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = upperASessionId, exerciseId = "cable_lateral_raise", setOrder = 1, setType = SetType.NORMAL, weight = 20f, reps = 14, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = upperASessionId, exerciseId = "cable_lateral_raise", setOrder = 2, setType = SetType.NORMAL, weight = 20f, reps = 13, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = upperASessionId, exerciseId = "cable_lateral_raise", setOrder = 3, setType = SetType.NORMAL, weight = 20f, reps = 12, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = upperASessionId, exerciseId = "overhead_cable_tricep_ext", setOrder = 1, setType = SetType.NORMAL, weight = 50f, reps = 13, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = upperASessionId, exerciseId = "overhead_cable_tricep_ext", setOrder = 2, setType = SetType.NORMAL, weight = 50f, reps = 12, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = upperASessionId, exerciseId = "overhead_cable_tricep_ext", setOrder = 3, setType = SetType.NORMAL, weight = 50f, reps = 12, rir = 0, isCompleted = true)
            )
        )

        val lowerASessionId = db.workoutSessionDao().insertSession(
            WorkoutSessionEntity(
                workoutDayId = lowerAId,
                gymProfileId = commercialGymId,
                title = "Lower A · Quad Focus",
                startTimeEpoch = fourDaysAgo,
                endTimeEpoch = fourDaysAgo + 58 * 60 * 1000,
                notes = "Crisp squat depth, hamstrings felt recovered"
            )
        )
        db.workoutSessionDao().insertSets(
            listOf(
                LoggedSetEntity(sessionId = lowerASessionId, exerciseId = "barbell_back_squat", setOrder = 1, setType = SetType.NORMAL, weight = 245f, reps = 7, rir = 2, isCompleted = true),
                LoggedSetEntity(sessionId = lowerASessionId, exerciseId = "barbell_back_squat", setOrder = 2, setType = SetType.NORMAL, weight = 245f, reps = 7, rir = 2, isCompleted = true),
                LoggedSetEntity(sessionId = lowerASessionId, exerciseId = "barbell_back_squat", setOrder = 3, setType = SetType.NORMAL, weight = 245f, reps = 6, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = lowerASessionId, exerciseId = "romanian_deadlift", setOrder = 1, setType = SetType.NORMAL, weight = 205f, reps = 9, rir = 2, isCompleted = true),
                LoggedSetEntity(sessionId = lowerASessionId, exerciseId = "romanian_deadlift", setOrder = 2, setType = SetType.NORMAL, weight = 205f, reps = 9, rir = 2, isCompleted = true),
                LoggedSetEntity(sessionId = lowerASessionId, exerciseId = "romanian_deadlift", setOrder = 3, setType = SetType.NORMAL, weight = 205f, reps = 8, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = lowerASessionId, exerciseId = "leg_extension", setOrder = 1, setType = SetType.NORMAL, weight = 130f, reps = 13, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = lowerASessionId, exerciseId = "leg_extension", setOrder = 2, setType = SetType.NORMAL, weight = 130f, reps = 12, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = lowerASessionId, exerciseId = "leg_extension", setOrder = 3, setType = SetType.NORMAL, weight = 130f, reps = 12, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = lowerASessionId, exerciseId = "seated_leg_curl", setOrder = 1, setType = SetType.NORMAL, weight = 115f, reps = 12, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = lowerASessionId, exerciseId = "seated_leg_curl", setOrder = 2, setType = SetType.NORMAL, weight = 115f, reps = 12, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = lowerASessionId, exerciseId = "seated_leg_curl", setOrder = 3, setType = SetType.NORMAL, weight = 115f, reps = 11, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = lowerASessionId, exerciseId = "standing_calf_raise", setOrder = 1, setType = SetType.NORMAL, weight = 160f, reps = 14, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = lowerASessionId, exerciseId = "standing_calf_raise", setOrder = 2, setType = SetType.NORMAL, weight = 160f, reps = 13, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = lowerASessionId, exerciseId = "standing_calf_raise", setOrder = 3, setType = SetType.NORMAL, weight = 160f, reps = 12, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = lowerASessionId, exerciseId = "cable_crunch", setOrder = 1, setType = SetType.NORMAL, weight = 70f, reps = 15, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = lowerASessionId, exerciseId = "cable_crunch", setOrder = 2, setType = SetType.NORMAL, weight = 70f, reps = 14, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = lowerASessionId, exerciseId = "cable_crunch", setOrder = 3, setType = SetType.NORMAL, weight = 70f, reps = 14, rir = 1, isCompleted = true)
            )
        )

        val upperBSessionId = db.workoutSessionDao().insertSession(
            WorkoutSessionEntity(
                workoutDayId = upperBId,
                gymProfileId = commercialGymId,
                title = "Upper B · Shoulders & Back",
                startTimeEpoch = twoDaysAgo,
                endTimeEpoch = twoDaysAgo + 55 * 60 * 1000,
                notes = "Great upper-back pump and smooth overhead press"
            )
        )
        db.workoutSessionDao().insertSets(
            listOf(
                LoggedSetEntity(sessionId = upperBSessionId, exerciseId = "seated_db_shoulder_press", setOrder = 1, setType = SetType.NORMAL, weight = 55f, reps = 10, rir = 2, isCompleted = true),
                LoggedSetEntity(sessionId = upperBSessionId, exerciseId = "seated_db_shoulder_press", setOrder = 2, setType = SetType.NORMAL, weight = 55f, reps = 9, rir = 2, isCompleted = true),
                LoggedSetEntity(sessionId = upperBSessionId, exerciseId = "seated_db_shoulder_press", setOrder = 3, setType = SetType.NORMAL, weight = 55f, reps = 9, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = upperBSessionId, exerciseId = "pull_up", setOrder = 1, setType = SetType.NORMAL, weight = 0f, reps = 10, rir = 2, isCompleted = true),
                LoggedSetEntity(sessionId = upperBSessionId, exerciseId = "pull_up", setOrder = 2, setType = SetType.NORMAL, weight = 0f, reps = 9, rir = 2, isCompleted = true),
                LoggedSetEntity(sessionId = upperBSessionId, exerciseId = "pull_up", setOrder = 3, setType = SetType.NORMAL, weight = 0f, reps = 8, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = upperBSessionId, exerciseId = "machine_chest_press", setOrder = 1, setType = SetType.NORMAL, weight = 150f, reps = 11, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = upperBSessionId, exerciseId = "machine_chest_press", setOrder = 2, setType = SetType.NORMAL, weight = 150f, reps = 10, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = upperBSessionId, exerciseId = "machine_chest_press", setOrder = 3, setType = SetType.NORMAL, weight = 150f, reps = 10, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = upperBSessionId, exerciseId = "seated_cable_row", setOrder = 1, setType = SetType.NORMAL, weight = 135f, reps = 12, rir = 2, isCompleted = true),
                LoggedSetEntity(sessionId = upperBSessionId, exerciseId = "seated_cable_row", setOrder = 2, setType = SetType.NORMAL, weight = 135f, reps = 11, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = upperBSessionId, exerciseId = "seated_cable_row", setOrder = 3, setType = SetType.NORMAL, weight = 135f, reps = 11, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = upperBSessionId, exerciseId = "face_pull", setOrder = 1, setType = SetType.NORMAL, weight = 45f, reps = 15, rir = 2, isCompleted = true),
                LoggedSetEntity(sessionId = upperBSessionId, exerciseId = "face_pull", setOrder = 2, setType = SetType.NORMAL, weight = 45f, reps = 15, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = upperBSessionId, exerciseId = "face_pull", setOrder = 3, setType = SetType.NORMAL, weight = 45f, reps = 14, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = upperBSessionId, exerciseId = "incline_db_curl", setOrder = 1, setType = SetType.NORMAL, weight = 30f, reps = 13, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = upperBSessionId, exerciseId = "incline_db_curl", setOrder = 2, setType = SetType.NORMAL, weight = 30f, reps = 12, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = upperBSessionId, exerciseId = "incline_db_curl", setOrder = 3, setType = SetType.NORMAL, weight = 30f, reps = 11, rir = 0, isCompleted = true)
            )
        )

        val lowerBSessionId = db.workoutSessionDao().insertSession(
            WorkoutSessionEntity(
                workoutDayId = lowerBId,
                gymProfileId = commercialGymId,
                title = "Lower B · Posterior Chain",
                startTimeEpoch = oneDayAgo,
                endTimeEpoch = oneDayAgo + 56 * 60 * 1000,
                notes = "Locked in glute & hamstring tension"
            )
        )
        db.workoutSessionDao().insertSets(
            listOf(
                LoggedSetEntity(sessionId = lowerBSessionId, exerciseId = "hack_squat", setOrder = 1, setType = SetType.NORMAL, weight = 225f, reps = 10, rir = 2, isCompleted = true),
                LoggedSetEntity(sessionId = lowerBSessionId, exerciseId = "hack_squat", setOrder = 2, setType = SetType.NORMAL, weight = 225f, reps = 9, rir = 2, isCompleted = true),
                LoggedSetEntity(sessionId = lowerBSessionId, exerciseId = "hack_squat", setOrder = 3, setType = SetType.NORMAL, weight = 225f, reps = 9, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = lowerBSessionId, exerciseId = "barbell_hip_thrust", setOrder = 1, setType = SetType.NORMAL, weight = 225f, reps = 11, rir = 2, isCompleted = true),
                LoggedSetEntity(sessionId = lowerBSessionId, exerciseId = "barbell_hip_thrust", setOrder = 2, setType = SetType.NORMAL, weight = 225f, reps = 10, rir = 2, isCompleted = true),
                LoggedSetEntity(sessionId = lowerBSessionId, exerciseId = "barbell_hip_thrust", setOrder = 3, setType = SetType.NORMAL, weight = 225f, reps = 10, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = lowerBSessionId, exerciseId = "lying_leg_curl", setOrder = 1, setType = SetType.NORMAL, weight = 100f, reps = 13, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = lowerBSessionId, exerciseId = "lying_leg_curl", setOrder = 2, setType = SetType.NORMAL, weight = 100f, reps = 12, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = lowerBSessionId, exerciseId = "lying_leg_curl", setOrder = 3, setType = SetType.NORMAL, weight = 100f, reps = 11, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = lowerBSessionId, exerciseId = "bulgarian_split_squat", setOrder = 1, setType = SetType.NORMAL, weight = 40f, reps = 10, rir = 2, isCompleted = true),
                LoggedSetEntity(sessionId = lowerBSessionId, exerciseId = "bulgarian_split_squat", setOrder = 2, setType = SetType.NORMAL, weight = 40f, reps = 10, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = lowerBSessionId, exerciseId = "bulgarian_split_squat", setOrder = 3, setType = SetType.NORMAL, weight = 40f, reps = 9, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = lowerBSessionId, exerciseId = "seated_calf_raise", setOrder = 1, setType = SetType.NORMAL, weight = 90f, reps = 15, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = lowerBSessionId, exerciseId = "seated_calf_raise", setOrder = 2, setType = SetType.NORMAL, weight = 90f, reps = 14, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = lowerBSessionId, exerciseId = "seated_calf_raise", setOrder = 3, setType = SetType.NORMAL, weight = 90f, reps = 14, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = lowerBSessionId, exerciseId = "hanging_leg_raise", setOrder = 1, setType = SetType.NORMAL, weight = 0f, reps = 14, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = lowerBSessionId, exerciseId = "hanging_leg_raise", setOrder = 2, setType = SetType.NORMAL, weight = 0f, reps = 13, rir = 1, isCompleted = true),
                LoggedSetEntity(sessionId = lowerBSessionId, exerciseId = "hanging_leg_raise", setOrder = 3, setType = SetType.NORMAL, weight = 0f, reps = 12, rir = 1, isCompleted = true)
            )
        )
    }
}
