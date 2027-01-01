package com.fourleaftime.forgeevolution.shared.data.local

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

data class ExerciseWithMuscles(
    @Embedded val exercise: ExerciseEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "exerciseId"
    )
    val muscleMaps: List<ExerciseMuscleMapEntity>
)

data class GymProfileWithPlates(
    @Embedded val profile: GymProfileEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "gymProfileId"
    )
    val plates: List<GymEquipmentPlateEntity>
)

data class WorkoutDayExerciseDetail(
    @Embedded val prescription: WorkoutDayExerciseEntity,
    @Relation(
        entity = ExerciseEntity::class,
        parentColumn = "exerciseId",
        entityColumn = "id"
    )
    val exerciseWithMuscles: ExerciseWithMuscles
)

data class WorkoutDayWithExercises(
    @Embedded val day: WorkoutDayEntity,
    @Relation(
        entity = WorkoutDayExerciseEntity::class,
        parentColumn = "id",
        entityColumn = "workoutDayId"
    )
    val exercises: List<WorkoutDayExerciseDetail>
)

data class MuscleVolumeRow(
    val muscleGroup: String,
    val totalVolumeSets: Double
)

data class SessionVolumeSummaryRow(
    val sessionId: Long,
    val title: String,
    val startTimeEpoch: Long,
    val endTimeEpoch: Long?,
    val completedSets: Int,
    val totalTonnage: Double
)

data class ExerciseHistorySetRow(
    val id: Long,
    val sessionId: Long,
    val exerciseId: String,
    val setOrder: Int,
    val setType: com.fourleaftime.forgeevolution.shared.model.SetType,
    val weight: Float,
    val reps: Int,
    val rir: Int?,
    val side: com.fourleaftime.forgeevolution.shared.model.Side,
    val isCompleted: Boolean,
    val sessionStartEpoch: Long,
    val sessionTitle: String
)

data class MuscleHistorySetRow(
    val setId: Long,
    val sessionId: Long,
    val sessionTitle: String,
    val sessionStartEpoch: Long,
    val exerciseId: String,
    val exerciseName: String,
    val volumeCredit: Double,
    val setOrder: Int,
    val weight: Float,
    val reps: Int,
    val rir: Int?
)

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfile(): UserProfileEntity?

    @Upsert
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM muscle_priorities")
    fun observeMusclePriorities(): Flow<List<MusclePriorityEntity>>

    @Query("SELECT * FROM muscle_priorities")
    suspend fun getAllMusclePriorities(): List<MusclePriorityEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMusclePriorities(priorities: List<MusclePriorityEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMusclePriority(priority: MusclePriorityEntity)

    @Query("DELETE FROM user_profile")
    suspend fun deleteProfile()

    @Query("DELETE FROM muscle_priorities")
    suspend fun deleteAllMusclePriorities()
}

@Dao
interface ExerciseDao {
    @Transaction
    @Query("SELECT * FROM exercises ORDER BY name ASC")
    fun observeAllExercisesWithMuscles(): Flow<List<ExerciseWithMuscles>>

    @Transaction
    @Query("SELECT * FROM exercises WHERE id = :exerciseId")
    suspend fun getExerciseWithMuscles(exerciseId: String): ExerciseWithMuscles?

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun countExercises(): Int

    @Query("SELECT * FROM exercises")
    suspend fun getAllExercises(): List<ExerciseEntity>

    @Query("SELECT * FROM exercise_muscle_map")
    suspend fun getAllExerciseMuscleMaps(): List<ExerciseMuscleMapEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertExercises(exercises: List<ExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMuscleMaps(maps: List<ExerciseMuscleMapEntity>)

    @Upsert
    suspend fun upsertExercise(exercise: ExerciseEntity)
}

@Dao
interface GymProfileDao {
    @Transaction
    @Query("SELECT * FROM gym_profiles ORDER BY isDefault DESC, name ASC")
    fun observeAllGymProfilesWithPlates(): Flow<List<GymProfileWithPlates>>

    @Transaction
    @Query("SELECT * FROM gym_profiles WHERE isDefault = 1 LIMIT 1")
    suspend fun getDefaultGymProfileWithPlates(): GymProfileWithPlates?

    @Transaction
    @Query("SELECT * FROM gym_profiles WHERE id = :id")
    suspend fun getGymProfileWithPlates(id: Long): GymProfileWithPlates?

    @Query("SELECT COUNT(*) FROM gym_profiles")
    suspend fun countGymProfiles(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGymProfile(profile: GymProfileEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlates(plates: List<GymEquipmentPlateEntity>)

    @Query("UPDATE gym_profiles SET isDefault = CASE WHEN id = :profileId THEN 1 ELSE 0 END")
    suspend fun setDefaultGymProfile(profileId: Long)

    @Query("UPDATE gym_profiles SET isDefault = 0")
    suspend fun clearDefaultGymProfiles()

    @Query("SELECT * FROM gym_profiles ORDER BY isDefault DESC, id DESC")
    suspend fun getAllGymProfiles(): List<GymProfileEntity>

    @Query("SELECT * FROM gym_equipment_plates")
    suspend fun getAllPlates(): List<GymEquipmentPlateEntity>

    @Query("SELECT * FROM gym_profiles WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun findGymProfileByName(name: String): GymProfileEntity?

    @Update
    suspend fun updateGymProfile(profile: GymProfileEntity)

    @Query("DELETE FROM gym_equipment_plates WHERE gymProfileId = :gymProfileId")
    suspend fun deletePlatesForGym(gymProfileId: Long)

    @Query("DELETE FROM gym_profiles WHERE id = :profileId")
    suspend fun deleteGymProfile(profileId: Long)

    @Query("DELETE FROM gym_equipment_plates")
    suspend fun deleteAllPlates()

    @Query("DELETE FROM gym_profiles")
    suspend fun deleteAllGymProfiles()
}

@Dao
interface ProgramDao {
    @Query("SELECT * FROM programs WHERE isActive = 1 LIMIT 1")
    fun observeActiveProgram(): Flow<ProgramEntity?>

    @Query("SELECT * FROM programs ORDER BY isActive DESC, id ASC")
    fun observeAllPrograms(): Flow<List<ProgramEntity>>

    @Query("SELECT * FROM programs")
    suspend fun getAllPrograms(): List<ProgramEntity>

    @Query("SELECT * FROM workout_days")
    suspend fun getAllWorkoutDays(): List<WorkoutDayEntity>

    @Query("SELECT * FROM workout_day_exercises")
    suspend fun getAllWorkoutDayExercises(): List<WorkoutDayExerciseEntity>

    @Query("SELECT COUNT(*) FROM programs")
    suspend fun countPrograms(): Int

    @Transaction
    @Query("SELECT * FROM workout_days WHERE programId = :programId ORDER BY dayOrder ASC")
    fun observeWorkoutDaysWithExercises(programId: Long): Flow<List<WorkoutDayWithExercises>>

    @Transaction
    @Query("SELECT * FROM workout_days WHERE id = :workoutDayId")
    suspend fun getWorkoutDayWithExercises(workoutDayId: Long): WorkoutDayWithExercises?

    @Transaction
    @Query("SELECT * FROM workout_days WHERE programId = :programId ORDER BY dayOrder ASC")
    suspend fun getWorkoutDaysWithExercisesForProgram(programId: Long): List<WorkoutDayWithExercises>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgram(program: ProgramEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutDay(day: WorkoutDayEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutDayExercise(exercise: WorkoutDayExerciseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutDayExercises(exercises: List<WorkoutDayExerciseEntity>)

    @Update
    suspend fun updateWorkoutDay(day: WorkoutDayEntity)

    @Query("DELETE FROM workout_day_exercises WHERE workoutDayId = :workoutDayId")
    suspend fun deleteAllExercisesForDay(workoutDayId: Long)

    @Query("DELETE FROM workout_day_exercises WHERE id = :id")
    suspend fun deleteWorkoutDayExerciseById(id: Long)

    @Query("DELETE FROM workout_day_exercises WHERE workoutDayId = :workoutDayId AND exerciseId = :exerciseId")
    suspend fun deleteTemplateDayExercise(workoutDayId: Long, exerciseId: String)

    @Update
    suspend fun updateWorkoutDayExercise(exercise: WorkoutDayExerciseEntity)

    @Query("UPDATE programs SET isActive = 0")
    suspend fun deactivateAllPrograms()

    @Query("UPDATE programs SET isActive = CASE WHEN id = :programId THEN 1 ELSE 0 END")
    suspend fun setActiveProgram(programId: Long)

    @Query("DELETE FROM workout_day_exercises")
    suspend fun deleteAllWorkoutDayExercises()

    @Query("DELETE FROM workout_days")
    suspend fun deleteAllWorkoutDays()

    @Query("DELETE FROM programs")
    suspend fun deleteAllPrograms()
}

@Dao
interface WorkoutSessionDao {
    @Query("SELECT * FROM workout_sessions WHERE endTimeEpoch IS NULL ORDER BY startTimeEpoch DESC LIMIT 1")
    fun observeActiveSession(): Flow<WorkoutSessionEntity?>

    @Query("SELECT * FROM workout_sessions WHERE endTimeEpoch IS NULL ORDER BY startTimeEpoch DESC LIMIT 1")
    suspend fun getActiveSession(): WorkoutSessionEntity?

    @Query("SELECT * FROM logged_sets WHERE sessionId = :sessionId ORDER BY exerciseId ASC, setOrder ASC")
    fun observeSetsForSession(sessionId: Long): Flow<List<LoggedSetEntity>>

    @Query("SELECT * FROM logged_sets WHERE sessionId = :sessionId ORDER BY id ASC")
    suspend fun getSetsForSession(sessionId: Long): List<LoggedSetEntity>

    @Query("SELECT * FROM workout_sessions ORDER BY startTimeEpoch DESC")
    suspend fun getAllSessions(): List<WorkoutSessionEntity>

    @Query("SELECT * FROM logged_sets ORDER BY sessionId ASC, exerciseId ASC, setOrder ASC")
    suspend fun getAllLoggedSets(): List<LoggedSetEntity>

    @Query("UPDATE logged_sets SET setOrder = setOrder + :shift WHERE sessionId = :sessionId AND exerciseId = :exerciseId")
    suspend fun shiftSetOrdersForExercise(sessionId: Long, exerciseId: String, shift: Int)

    @Query("UPDATE workout_sessions SET endTimeEpoch = NULL WHERE id = :sessionId")
    suspend fun reopenSession(sessionId: Long)

    @Query(
        """
        SELECT ls.* FROM logged_sets ls
        INNER JOIN workout_sessions ws ON ws.id = ls.sessionId
        WHERE ls.exerciseId = :exerciseId
          AND ls.isCompleted = 1
          AND ls.setType != 'WARMUP'
          AND ws.endTimeEpoch IS NOT NULL
        ORDER BY ws.startTimeEpoch DESC, ls.setOrder ASC
        LIMIT :limit
        """
    )
    suspend fun getRecentCompletedWorkingSetsForExercise(
        exerciseId: String,
        limit: Int = 12
    ): List<LoggedSetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Update
    suspend fun updateSession(session: WorkoutSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSet(set: LoggedSetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSets(sets: List<LoggedSetEntity>)

    @Update
    suspend fun updateSet(set: LoggedSetEntity)

    @Query("DELETE FROM logged_sets WHERE id = :setId")
    suspend fun deleteSet(setId: Long)

    @Query("DELETE FROM logged_sets WHERE sessionId = :sessionId AND exerciseId = :exerciseId")
    suspend fun deleteSetsForExercise(sessionId: Long, exerciseId: String)

    @Query("UPDATE logged_sets SET exerciseId = :newExerciseId WHERE sessionId = :sessionId AND exerciseId = :oldExerciseId")
    suspend fun swapAllSetsExercise(sessionId: Long, oldExerciseId: String, newExerciseId: String)

    @Query("UPDATE workout_day_exercises SET exerciseId = :newExerciseId WHERE workoutDayId = :workoutDayId AND exerciseId = :oldExerciseId")
    suspend fun swapTemplateDayExercise(workoutDayId: Long, oldExerciseId: String, newExerciseId: String)

    @Query(
        """
        SELECT ls.id, ls.sessionId, ls.exerciseId, ls.setOrder, ls.setType,
               ls.weight, ls.reps, ls.rir, ls.side, ls.isCompleted,
               ws.startTimeEpoch AS sessionStartEpoch, ws.title AS sessionTitle
        FROM logged_sets ls
        INNER JOIN workout_sessions ws ON ws.id = ls.sessionId
        WHERE ls.exerciseId = :exerciseId
          AND ls.isCompleted = 1
          AND ls.setType != 'WARMUP'
          AND ws.endTimeEpoch IS NOT NULL
        ORDER BY ws.startTimeEpoch DESC, ls.setOrder ASC
        LIMIT :limit
        """
    )
    suspend fun getExerciseHistorySets(exerciseId: String, limit: Int = 24): List<ExerciseHistorySetRow>

    @Query(
        """
        SELECT ls.id AS setId,
               ls.sessionId AS sessionId,
               ws.title AS sessionTitle,
               ws.startTimeEpoch AS sessionStartEpoch,
               ls.exerciseId AS exerciseId,
               e.name AS exerciseName,
               emm.volumeCredit AS volumeCredit,
               ls.setOrder AS setOrder,
               ls.weight AS weight,
               ls.reps AS reps,
               ls.rir AS rir
        FROM logged_sets ls
        INNER JOIN workout_sessions ws ON ws.id = ls.sessionId
        INNER JOIN exercises e ON e.id = ls.exerciseId
        INNER JOIN exercise_muscle_map emm ON emm.exerciseId = ls.exerciseId
        WHERE emm.muscleGroup = :muscleGroupKey
          AND ls.isCompleted = 1
          AND ls.setType != 'WARMUP'
          AND ws.endTimeEpoch IS NOT NULL
        ORDER BY ws.startTimeEpoch DESC, ls.exerciseId ASC, ls.setOrder ASC
        LIMIT :limit
        """
    )
    suspend fun getMuscleHistorySets(muscleGroupKey: String, limit: Int = 120): List<MuscleHistorySetRow>

    @Query("UPDATE workout_sessions SET endTimeEpoch = :endTimeEpoch WHERE id = :sessionId")
    suspend fun completeSession(sessionId: Long, endTimeEpoch: Long)

    @Query("DELETE FROM logged_sets WHERE sessionId = :sessionId")
    suspend fun deleteSetsForSession(sessionId: Long)

    @Query("DELETE FROM workout_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: Long)

    @Query("DELETE FROM logged_sets")
    suspend fun deleteAllLoggedSets()

    @Query("DELETE FROM workout_sessions")
    suspend fun deleteAllSessions()
}

@Dao
interface AnalyticsDao {
    @Query(
        """
        SELECT emm.muscleGroup AS muscleGroup,
               SUM(emm.volumeCredit) AS totalVolumeSets
        FROM logged_sets ls
        INNER JOIN workout_sessions ws ON ws.id = ls.sessionId
        INNER JOIN exercise_muscle_map emm ON emm.exerciseId = ls.exerciseId
        WHERE ls.isCompleted = 1
          AND ls.setType != 'WARMUP'
          AND ws.startTimeEpoch >= :sinceEpoch
        GROUP BY emm.muscleGroup
        """
    )
    fun observeWeeklyMuscleVolume(sinceEpoch: Long): Flow<List<MuscleVolumeRow>>

    @Query(
        """
        SELECT ws.id AS sessionId,
               ws.title AS title,
               ws.startTimeEpoch AS startTimeEpoch,
               ws.endTimeEpoch AS endTimeEpoch,
               COUNT(CASE WHEN ls.isCompleted = 1 AND ls.setType != 'WARMUP' THEN 1 END) AS completedSets,
               COALESCE(SUM(CASE WHEN ls.isCompleted = 1 AND ls.setType != 'WARMUP' THEN ls.weight * ls.reps ELSE 0 END), 0.0) AS totalTonnage
        FROM workout_sessions ws
        LEFT JOIN logged_sets ls ON ls.sessionId = ws.id
        WHERE ws.endTimeEpoch IS NOT NULL
        GROUP BY ws.id
        ORDER BY ws.startTimeEpoch DESC
        LIMIT :limit
        """
    )
    fun observeRecentCompletedSessions(limit: Int = 10): Flow<List<SessionVolumeSummaryRow>>

    @Query("SELECT * FROM body_measurements ORDER BY timestampEpoch DESC LIMIT :limit")
    fun observeBodyMeasurements(limit: Int = 30): Flow<List<BodyMeasurementEntity>>

    @Query("SELECT * FROM body_measurements ORDER BY timestampEpoch DESC")
    suspend fun getAllBodyMeasurements(): List<BodyMeasurementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBodyMeasurement(measurement: BodyMeasurementEntity): Long

    @Query("DELETE FROM body_measurements")
    suspend fun deleteAllBodyMeasurements()
}

@Dao
interface DailyActivityDao {
    @Query("SELECT * FROM daily_activity WHERE dateIso = :dateIso LIMIT 1")
    fun observeByDate(dateIso: String): Flow<DailyActivityEntity?>

    @Query("SELECT * FROM daily_activity WHERE dateIso = :dateIso LIMIT 1")
    suspend fun getByDate(dateIso: String): DailyActivityEntity?

    @Query("SELECT * FROM daily_activity ORDER BY dateIso DESC LIMIT :limit")
    fun observeRecent(limit: Int = 30): Flow<List<DailyActivityEntity>>

    @Query("SELECT * FROM daily_activity ORDER BY dateIso DESC")
    suspend fun getAll(): List<DailyActivityEntity>

    @Upsert
    suspend fun upsert(entity: DailyActivityEntity)

    @Query("DELETE FROM daily_activity")
    suspend fun deleteAllDailyActivity()
}

@Dao
interface CoachMessageDao {
    @Query("SELECT * FROM coach_messages ORDER BY timestampEpoch ASC, id ASC")
    fun observeAllMessages(): Flow<List<CoachMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: CoachMessageEntity): Long

    @Query("DELETE FROM coach_messages WHERE timestampEpoch >= :sinceEpoch")
    suspend fun deleteMessagesSince(sinceEpoch: Long): Int

    @Query("DELETE FROM coach_messages")
    suspend fun deleteAllMessages(): Int
}
