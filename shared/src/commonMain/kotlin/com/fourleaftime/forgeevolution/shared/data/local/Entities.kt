package com.fourleaftime.forgeevolution.shared.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.fourleaftime.forgeevolution.shared.model.BiologicalSex
import com.fourleaftime.forgeevolution.shared.model.CardioExperience
import com.fourleaftime.forgeevolution.shared.model.CoachEngineMode
import com.fourleaftime.forgeevolution.shared.model.EquipmentType
import com.fourleaftime.forgeevolution.shared.model.ExperienceLevel
import com.fourleaftime.forgeevolution.shared.model.MovementPattern
import com.fourleaftime.forgeevolution.shared.model.MusclePriority
import com.fourleaftime.forgeevolution.shared.model.ProgressionScheme
import com.fourleaftime.forgeevolution.shared.model.RirCycling
import com.fourleaftime.forgeevolution.shared.model.SetRirPattern
import com.fourleaftime.forgeevolution.shared.model.SetType
import com.fourleaftime.forgeevolution.shared.model.Side
import com.fourleaftime.forgeevolution.shared.model.TrainingArchetype
import com.fourleaftime.forgeevolution.shared.model.TrainingDensity
import com.fourleaftime.forgeevolution.shared.model.TrainingGoal
import com.fourleaftime.forgeevolution.shared.model.WeightUnit

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "Forge Athlete",
    val sex: BiologicalSex = BiologicalSex.UNSPECIFIED,
    val birthYear: Int = 1995,
    val birthMonth: Int = 6,
    val birthDay: Int = 15,
    val heightCm: Float = 178f,
    val bodyWeightKg: Float = 80f,
    val goalWeightKg: Float? = null,
    val bodyFatBracket: String = "15-19%",
    val trainingArchetype: TrainingArchetype = TrainingArchetype.BODYBUILDER,
    val coachEngineMode: CoachEngineMode = CoachEngineMode.OFFLINE_SMART,
    val hasSeenCoachIntro: Boolean = false,
    val experienceLevel: ExperienceLevel = ExperienceLevel.INTERMEDIATE,
    val cardioExperience: CardioExperience = CardioExperience.BEGINNER,
    val preferredUnit: WeightUnit = WeightUnit.LB,
    val canDo5PullUps: Boolean = true,
    val canDo10PullUps: Boolean = false,
    val canDo10Dips: Boolean = true,
    val canDo15PushUps: Boolean = true,
    val canBarbellBench: Boolean = true,
    val canBarbellSquat: Boolean = true,
    val canBarbellOhp: Boolean = true,
    val hasCompletedOnboarding: Boolean = false,
    val updatedAtEpoch: Long = 0L
)

@Entity(tableName = "muscle_priorities")
data class MusclePriorityEntity(
    @PrimaryKey val muscleGroup: String,
    val priority: MusclePriority = MusclePriority.NORMAL
)

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val movementPattern: MovementPattern,
    val equipmentType: EquipmentType,
    val isUnilateral: Boolean = false,
    val formCues: String,
    val isCustom: Boolean = false
)

@Entity(
    tableName = "exercise_muscle_map",
    primaryKeys = ["exerciseId", "muscleGroup"],
    foreignKeys = [
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("muscleGroup")]
)
data class ExerciseMuscleMapEntity(
    val exerciseId: String,
    val muscleGroup: String,
    val volumeCredit: Double // 1.0 = primary, 0.5 = secondary
)

@Entity(tableName = "gym_profiles")
data class GymProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val presetType: String = "COMMERCIAL",
    val iconKey: String = "fitness_center",
    val availableBarbellWeight: Float = 45f,
    val minWeightIncrement: Float = 5f,
    val unit: WeightUnit = WeightUnit.LB,
    val availableEquipmentCsv: String = "BARBELL,DUMBBELL,CABLE,MACHINE,BODYWEIGHT",
    val equipmentItemsCsv: String = "",
    val isDefault: Boolean = false
)

@Entity(
    tableName = "gym_equipment_plates",
    foreignKeys = [
        ForeignKey(
            entity = GymProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["gymProfileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("gymProfileId")]
)
data class GymEquipmentPlateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gymProfileId: Long,
    val plateWeight: Float,
    val count: Int
)

@Entity(tableName = "programs")
data class ProgramEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val goal: TrainingGoal,
    val cycleLengthDays: Int = 7,
    val sessionDurationCapMinutes: Int = 60,
    val trainingDensity: TrainingDensity = TrainingDensity.MODERATE,
    val progressionScheme: ProgressionScheme,
    val rirCycling: RirCycling = RirCycling.VARIED,
    val setRirPattern: SetRirPattern = SetRirPattern.DECREASING,
    val includeDeload: Boolean = true,
    val smartProgressionEnabled: Boolean = true,
    val optimizedWarmupsEnabled: Boolean = true,
    val accentColorHex: String = "#F97316",
    val iconKey: String = "fitness_center",
    val isActive: Boolean = false
)

@Entity(
    tableName = "workout_days",
    foreignKeys = [
        ForeignKey(
            entity = ProgramEntity::class,
            parentColumns = ["id"],
            childColumns = ["programId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("programId")]
)
data class WorkoutDayEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val programId: Long,
    val dayOrder: Int,
    val name: String,
    val isRestDay: Boolean = false,
    val defaultGymProfileId: Long? = null
)

@Entity(
    tableName = "workout_day_exercises",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutDayEntity::class,
            parentColumns = ["id"],
            childColumns = ["workoutDayId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("workoutDayId"), Index("exerciseId")]
)
data class WorkoutDayExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutDayId: Long,
    val exerciseId: String,
    val sortOrder: Int,
    val targetSets: Int,
    val repRangeMin: Int,
    val repRangeMax: Int,
    val targetRir: Int,
    val setRirSequenceCsv: String = "",
    val restSeconds: Int = 120
)

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutDayId: Long?,
    val gymProfileId: Long?,
    val title: String = "Quick Session",
    val startTimeEpoch: Long,
    val endTimeEpoch: Long? = null,
    val notes: String = ""
)

@Entity(
    tableName = "logged_sets",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("exerciseId")]
)
data class LoggedSetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val exerciseId: String,
    val setOrder: Int,
    val setType: SetType = SetType.NORMAL,
    val weight: Float,
    val reps: Int,
    val rir: Int? = null, // 0..6+
    val side: Side = Side.BOTH,
    val isCompleted: Boolean = false
)

@Entity(tableName = "body_measurements")
data class BodyMeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampEpoch: Long,
    val metricType: String,
    val value: Float,
    val unit: String
)

@Entity(tableName = "daily_activity")
data class DailyActivityEntity(
    @PrimaryKey val dateIso: String, // e.g. "2026-12-28"
    val hubSteps: Long = 0L,
    val hubDistanceMeters: Double = 0.0,
    val hubLastUpdatedEpochMs: Long = 0L,
    val directSteps: Long = 0L,
    val directDistanceMeters: Double = 0.0,
    val directBaselineSinceReboot: Long? = null,
    val activeSourceLabel: String = "Off"
) {
    val mergedSteps: Long
        get() = maxOf(hubSteps, directSteps)

    val mergedDistanceMeters: Double
        get() = maxOf(hubDistanceMeters, directDistanceMeters)
}

@Entity(
    tableName = "coach_messages",
    indices = [Index("timestampEpoch")]
)
data class CoachMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val isUser: Boolean,
    val text: String,
    val engineBadge: String? = null,
    val timestampEpoch: Long
)
