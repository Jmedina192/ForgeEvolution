package com.fourleaftime.forgeevolution.shared.data.local

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

const val FORGE_DATABASE_NAME = "forge_evolution.db"

@Database(
    entities = [
        UserProfileEntity::class,
        MusclePriorityEntity::class,
        ExerciseEntity::class,
        ExerciseMuscleMapEntity::class,
        GymProfileEntity::class,
        GymEquipmentPlateEntity::class,
        ProgramEntity::class,
        WorkoutDayEntity::class,
        WorkoutDayExerciseEntity::class,
        WorkoutSessionEntity::class,
        LoggedSetEntity::class,
        BodyMeasurementEntity::class,
        DailyActivityEntity::class,
        CoachMessageEntity::class
    ],
    version = 6,
    exportSchema = true
)
@ConstructedBy(ForgeDatabaseConstructor::class)
abstract class ForgeDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun gymProfileDao(): GymProfileDao
    abstract fun programDao(): ProgramDao
    abstract fun workoutSessionDao(): WorkoutSessionDao
    abstract fun analyticsDao(): AnalyticsDao
    abstract fun dailyActivityDao(): DailyActivityDao
    abstract fun coachMessageDao(): CoachMessageDao
}

// Room KMP compiler generates platform actuals for Android & iOS
@Suppress("KotlinNoActualForExpect", "NO_ACTUAL_FOR_EXPECT")
expect object ForgeDatabaseConstructor : RoomDatabaseConstructor<ForgeDatabase> {
    override fun initialize(): ForgeDatabase
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "ALTER TABLE user_profile ADD COLUMN hasCompletedOnboarding INTEGER NOT NULL DEFAULT 0"
        )
        connection.execSQL(
            "ALTER TABLE gym_profiles ADD COLUMN availableEquipmentCsv TEXT NOT NULL DEFAULT 'BARBELL,DUMBBELL,CABLE,MACHINE,BODYWEIGHT'"
        )
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE user_profile ADD COLUMN birthYear INTEGER NOT NULL DEFAULT 1995")
        connection.execSQL("ALTER TABLE user_profile ADD COLUMN birthMonth INTEGER NOT NULL DEFAULT 6")
        connection.execSQL("ALTER TABLE user_profile ADD COLUMN birthDay INTEGER NOT NULL DEFAULT 15")
        connection.execSQL("ALTER TABLE user_profile ADD COLUMN cardioExperience TEXT NOT NULL DEFAULT 'BEGINNER'")
        connection.execSQL("ALTER TABLE user_profile ADD COLUMN canDo10PullUps INTEGER NOT NULL DEFAULT 0")
        connection.execSQL("ALTER TABLE user_profile ADD COLUMN canDo10Dips INTEGER NOT NULL DEFAULT 1")
        connection.execSQL("ALTER TABLE user_profile ADD COLUMN canBarbellSquat INTEGER NOT NULL DEFAULT 1")

        connection.execSQL("ALTER TABLE gym_profiles ADD COLUMN iconKey TEXT NOT NULL DEFAULT 'fitness_center'")
        connection.execSQL("ALTER TABLE gym_profiles ADD COLUMN equipmentItemsCsv TEXT NOT NULL DEFAULT ''")

        connection.execSQL("ALTER TABLE programs ADD COLUMN trainingDensity TEXT NOT NULL DEFAULT 'MODERATE'")
        connection.execSQL("ALTER TABLE programs ADD COLUMN setRirPattern TEXT NOT NULL DEFAULT 'DECREASING'")
        connection.execSQL("ALTER TABLE programs ADD COLUMN includeDeload INTEGER NOT NULL DEFAULT 1")
        connection.execSQL("ALTER TABLE programs ADD COLUMN smartProgressionEnabled INTEGER NOT NULL DEFAULT 1")
        connection.execSQL("ALTER TABLE programs ADD COLUMN optimizedWarmupsEnabled INTEGER NOT NULL DEFAULT 1")

        connection.execSQL("ALTER TABLE workout_day_exercises ADD COLUMN setRirSequenceCsv TEXT NOT NULL DEFAULT ''")
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `daily_activity` (
                `dateIso` TEXT NOT NULL,
                `hubSteps` INTEGER NOT NULL DEFAULT 0,
                `hubDistanceMeters` REAL NOT NULL DEFAULT 0.0,
                `hubLastUpdatedEpochMs` INTEGER NOT NULL DEFAULT 0,
                `directSteps` INTEGER NOT NULL DEFAULT 0,
                `directDistanceMeters` REAL NOT NULL DEFAULT 0.0,
                `directBaselineSinceReboot` INTEGER,
                `activeSourceLabel` TEXT NOT NULL DEFAULT 'Off',
                PRIMARY KEY(`dateIso`)
            )
            """.trimIndent()
        )
    }
}

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE user_profile ADD COLUMN goalWeightKg REAL")
        connection.execSQL("ALTER TABLE user_profile ADD COLUMN trainingArchetype TEXT NOT NULL DEFAULT 'BODYBUILDER'")
        connection.execSQL("ALTER TABLE user_profile ADD COLUMN coachEngineMode TEXT NOT NULL DEFAULT 'OFFLINE_SMART'")
        connection.execSQL("ALTER TABLE user_profile ADD COLUMN hasSeenCoachIntro INTEGER NOT NULL DEFAULT 0")
    }
}

val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `coach_messages` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `isUser` INTEGER NOT NULL,
                `text` TEXT NOT NULL,
                `engineBadge` TEXT,
                `timestampEpoch` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        connection.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_coach_messages_timestampEpoch` ON `coach_messages` (`timestampEpoch`)"
        )
    }
}

fun buildForgeDatabase(builder: RoomDatabase.Builder<ForgeDatabase>): ForgeDatabase {
    return builder
        .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}
