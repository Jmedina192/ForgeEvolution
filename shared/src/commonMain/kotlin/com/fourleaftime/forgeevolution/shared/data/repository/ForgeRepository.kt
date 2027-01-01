package com.fourleaftime.forgeevolution.shared.data.repository

import com.fourleaftime.forgeevolution.data.sensors.ActivityTracker
import com.fourleaftime.forgeevolution.data.sensors.DailyActivitySummary
import com.fourleaftime.forgeevolution.data.sensors.DirectPedometerSource
import com.fourleaftime.forgeevolution.data.sensors.HealthHubSource
import com.fourleaftime.forgeevolution.shared.data.backup.ForgeBackupSerializer
import com.fourleaftime.forgeevolution.shared.data.backup.ForgeBackupSnapshot
import com.fourleaftime.forgeevolution.shared.data.local.BodyMeasurementEntity
import com.fourleaftime.forgeevolution.shared.data.local.CoachMessageEntity
import com.fourleaftime.forgeevolution.shared.data.local.DailyActivityEntity
import com.fourleaftime.forgeevolution.shared.data.local.ExerciseHistorySetRow
import com.fourleaftime.forgeevolution.shared.data.local.ExerciseWithMuscles
import com.fourleaftime.forgeevolution.shared.data.local.ForgeDatabase
import com.fourleaftime.forgeevolution.shared.data.local.GymEquipmentPlateEntity
import com.fourleaftime.forgeevolution.shared.data.local.GymProfileEntity
import com.fourleaftime.forgeevolution.shared.data.local.GymProfileWithPlates
import com.fourleaftime.forgeevolution.shared.data.local.LoggedSetEntity
import com.fourleaftime.forgeevolution.shared.data.local.MuscleHistorySetRow
import com.fourleaftime.forgeevolution.shared.data.local.MusclePriorityEntity
import com.fourleaftime.forgeevolution.shared.data.local.ProgramEntity
import com.fourleaftime.forgeevolution.shared.data.local.SessionVolumeSummaryRow
import com.fourleaftime.forgeevolution.shared.data.local.UserProfileEntity
import com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayEntity
import com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayExerciseEntity
import com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayWithExercises
import com.fourleaftime.forgeevolution.shared.data.local.WorkoutSessionEntity
import com.fourleaftime.forgeevolution.shared.data.seed.ForgeDatabaseSeeder
import com.fourleaftime.forgeevolution.shared.domain.engine.CoachPlanChange
import com.fourleaftime.forgeevolution.shared.domain.engine.GeneratedProgramPlan
import com.fourleaftime.forgeevolution.shared.domain.engine.MuscleVolumeCalculator
import com.fourleaftime.forgeevolution.shared.domain.engine.MuscleVolumeStatus
import com.fourleaftime.forgeevolution.shared.domain.engine.ProgramGenerationConfig
import com.fourleaftime.forgeevolution.shared.domain.engine.ProgressionEngine
import com.fourleaftime.forgeevolution.shared.domain.engine.WarmupSetPlan
import com.fourleaftime.forgeevolution.shared.model.ExperienceLevel
import com.fourleaftime.forgeevolution.shared.model.MovementPattern
import com.fourleaftime.forgeevolution.shared.model.MuscleGroup
import com.fourleaftime.forgeevolution.shared.model.MusclePriority
import com.fourleaftime.forgeevolution.shared.model.CoachHistoryClearRange
import com.fourleaftime.forgeevolution.shared.model.ProgressionScheme
import com.fourleaftime.forgeevolution.shared.model.SetType
import com.fourleaftime.forgeevolution.shared.model.WeightUnit
import com.fourleaftime.forgeevolution.shared.platform.currentTimeMillis
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

data class ActiveSessionSnapshot(
    val session: WorkoutSessionEntity,
    val workoutDay: WorkoutDayWithExercises?,
    val sets: List<LoggedSetEntity>,
    val gymProfile: GymProfileWithPlates?,
    val previousSetsByExercise: Map<String, List<LoggedSetEntity>> = emptyMap()
)

@OptIn(ExperimentalCoroutinesApi::class)
class ForgeRepository(
    private val db: ForgeDatabase
) {
    private val seeder = ForgeDatabaseSeeder(db)

    suspend fun ensureSeeded() {
        seeder.seedIfEmpty()
        deduplicateGymProfiles()
    }

    suspend fun startFresh() {
        seeder.resetToFreshState()
    }

    suspend fun loadDemoData() {
        seeder.seedDemoData()
    }

    suspend fun deduplicateGymProfiles() {
        val all = db.gymProfileDao().getAllGymProfiles() // Ordered isDefault DESC, id DESC
        val seenNames = mutableSetOf<String>()
        all.forEach { profile ->
            val key = profile.name.trim().lowercase()
            if (!seenNames.add(key)) {
                db.gymProfileDao().deleteGymProfile(profile.id)
            }
        }
    }

    suspend fun deleteGymProfile(profileId: Long) {
        val all = db.gymProfileDao().getAllGymProfiles()
        if (all.size <= 1) return // Always keep at least one gym profile
        val deletingDefault = all.firstOrNull { it.id == profileId }?.isDefault == true
        db.gymProfileDao().deleteGymProfile(profileId)
        if (deletingDefault) {
            val replacement = all.firstOrNull { it.id != profileId }
            if (replacement != null) {
                db.gymProfileDao().setDefaultGymProfile(replacement.id)
            }
        }
    }

    fun observeUserProfile(): Flow<UserProfileEntity?> = db.userProfileDao().observeProfile()

    fun observeMusclePriorities(): Flow<List<MusclePriorityEntity>> =
        db.userProfileDao().observeMusclePriorities()

    fun observeAllExercises(): Flow<List<ExerciseWithMuscles>> =
        db.exerciseDao().observeAllExercisesWithMuscles()

    fun observeGymProfiles(): Flow<List<GymProfileWithPlates>> =
        db.gymProfileDao().observeAllGymProfilesWithPlates()

    fun observeActiveProgram(): Flow<ProgramEntity?> =
        db.programDao().observeActiveProgram()

    fun observeAllPrograms(): Flow<List<ProgramEntity>> =
        db.programDao().observeAllPrograms()

    suspend fun setActiveProgram(programId: Long) {
        db.programDao().setActiveProgram(programId)
    }

    suspend fun applyOnboardingAndActivateProgram(
        config: ProgramGenerationConfig,
        plan: GeneratedProgramPlan
    ): Long {
        val now = currentTimeMillis()

        // 1. Save User Profile & 7-Question Capability Flags (preserving Coach engine choice)
        val existingProfile = db.userProfileDao().getProfile()
        db.userProfileDao().upsertProfile(
            UserProfileEntity(
                id = 1,
                displayName = config.displayName.ifBlank { "Forge Athlete" },
                sex = config.sex,
                birthYear = config.birthYear,
                birthMonth = config.birthMonth,
                birthDay = config.birthDay,
                heightCm = config.heightCm,
                bodyWeightKg = config.bodyWeightKg,
                goalWeightKg = config.goalWeightKg ?: existingProfile?.goalWeightKg,
                bodyFatBracket = config.bodyFatBracket,
                trainingArchetype = config.trainingArchetype,
                coachEngineMode = existingProfile?.coachEngineMode ?: com.fourleaftime.forgeevolution.shared.model.CoachEngineMode.OFFLINE_SMART,
                hasSeenCoachIntro = true,
                experienceLevel = config.experienceLevel,
                cardioExperience = config.cardioExperience,
                preferredUnit = config.preferredUnit,
                canDo5PullUps = config.canDo5PullUps,
                canDo10PullUps = config.canDo10PullUps,
                canDo10Dips = config.canDo10Dips,
                canDo15PushUps = config.canDo15PushUps,
                canBarbellBench = config.canBarbellBench,
                canBarbellSquat = config.canBarbellSquat,
                canBarbellOhp = config.canBarbellOhp,
                hasCompletedOnboarding = true,
                updatedAtEpoch = now
            )
        )

        // 2. Save Muscle Priorities
        db.userProfileDao().upsertMusclePriorities(
            MuscleGroup.entries.map { muscle ->
                MusclePriorityEntity(
                    muscleGroup = muscle.name,
                    priority = config.musclePriorities[muscle] ?: MusclePriority.NORMAL
                )
            }
        )

        // 3. Upsert (by name) & activate configured Gym Profile + Granular Equipment + Plate Inventory
        val targetGymName = config.gymName.ifBlank { config.gymPreset.displayName }.trim()
        db.gymProfileDao().clearDefaultGymProfiles()
        val existingGym = db.gymProfileDao().findGymProfileByName(targetGymName)
        val gymId = if (existingGym != null) {
            db.gymProfileDao().updateGymProfile(
                existingGym.copy(
                    name = targetGymName,
                    presetType = config.gymPreset.name,
                    iconKey = config.gymIconKey,
                    availableBarbellWeight = config.barbellWeight,
                    minWeightIncrement = config.minWeightIncrement,
                    unit = config.preferredUnit,
                    availableEquipmentCsv = config.availableEquipmentTypes.joinToString(",") { it.name },
                    equipmentItemsCsv = config.selectedEquipmentIds.joinToString(","),
                    isDefault = true
                )
            )
            db.gymProfileDao().deletePlatesForGym(existingGym.id)
            existingGym.id
        } else {
            db.gymProfileDao().insertGymProfile(
                GymProfileEntity(
                    name = targetGymName,
                    presetType = config.gymPreset.name,
                    iconKey = config.gymIconKey,
                    availableBarbellWeight = config.barbellWeight,
                    minWeightIncrement = config.minWeightIncrement,
                    unit = config.preferredUnit,
                    availableEquipmentCsv = config.availableEquipmentTypes.joinToString(",") { it.name },
                    equipmentItemsCsv = config.selectedEquipmentIds.joinToString(","),
                    isDefault = true
                )
            )
        }
        val plateEntities = config.platePairs
            .filterValues { pairs -> pairs > 0 }
            .map { (weight, pairs) ->
                GymEquipmentPlateEntity(
                    gymProfileId = gymId,
                    plateWeight = weight,
                    count = pairs * 2
                )
            }
        if (plateEntities.isNotEmpty()) {
            db.gymProfileDao().insertPlates(plateEntities)
        }

        // 4. Deactivate previous programs & insert the newly generated active program
        db.programDao().deactivateAllPrograms()
        val programId = db.programDao().insertProgram(
            ProgramEntity(
                name = plan.programName,
                goal = config.goal,
                cycleLengthDays = plan.cycleLengthDays,
                sessionDurationCapMinutes = config.sessionDurationCapMinutes,
                trainingDensity = config.trainingDensity,
                progressionScheme = config.progressionScheme,
                rirCycling = config.rirCycling,
                setRirPattern = config.setRirPattern,
                includeDeload = config.includeDeload,
                smartProgressionEnabled = config.smartProgressionEnabled,
                optimizedWarmupsEnabled = config.optimizedWarmupsEnabled,
                accentColorHex = config.accentColorHex,
                iconKey = config.programIconKey,
                isActive = true
            )
        )

        // 5. Persist all generated workout days and set-by-set exercise prescriptions
        plan.days.forEach { generatedDay ->
            val dayId = db.programDao().insertWorkoutDay(
                WorkoutDayEntity(
                    programId = programId,
                    dayOrder = generatedDay.dayOrder,
                    name = generatedDay.name,
                    isRestDay = generatedDay.isRestDay,
                    defaultGymProfileId = if (generatedDay.isRestDay) null else gymId
                )
            )
            if (!generatedDay.isRestDay && generatedDay.exercises.isNotEmpty()) {
                db.programDao().insertWorkoutDayExercises(
                    generatedDay.exercises.map { p ->
                        WorkoutDayExerciseEntity(
                            workoutDayId = dayId,
                            exerciseId = p.exercise.exercise.id,
                            sortOrder = p.sortOrder,
                            targetSets = p.targetSets,
                            repRangeMin = p.repRangeMin,
                            repRangeMax = p.repRangeMax,
                            targetRir = p.targetRir,
                            setRirSequenceCsv = p.setRirSequenceCsv,
                            restSeconds = p.restSeconds
                        )
                    }
                )
            }
        }

        return programId
    }

    fun observeActiveProgramDays(): Flow<List<WorkoutDayWithExercises>> =
        db.programDao().observeActiveProgram().flatMapLatest { program ->
            if (program == null) flowOf(emptyList())
            else db.programDao().observeWorkoutDaysWithExercises(program.id)
        }

    fun observeActiveSessionSnapshot(): Flow<ActiveSessionSnapshot?> =
        db.workoutSessionDao().observeActiveSession().flatMapLatest { session ->
            if (session == null) {
                flowOf(null)
            } else {
                combine(
                    db.workoutSessionDao().observeSetsForSession(session.id),
                    db.gymProfileDao().observeAllGymProfilesWithPlates(),
                    observeActiveProgramDays()
                ) { sets, gyms, days ->
                    val matchingDay = session.workoutDayId?.let { dayId ->
                        days.firstOrNull { it.day.id == dayId }
                            ?: db.programDao().getWorkoutDayWithExercises(dayId)
                    }
                    val matchingGym = gyms.firstOrNull { it.profile.id == session.gymProfileId }
                        ?: gyms.firstOrNull { it.profile.isDefault }
                        ?: gyms.firstOrNull()

                    val exerciseIds = sets.map { it.exerciseId }.distinct()
                    val prevMap = mutableMapOf<String, List<LoggedSetEntity>>()
                    exerciseIds.forEach { exId ->
                        val recent = db.workoutSessionDao().getRecentCompletedWorkingSetsForExercise(exId, limit = 12)
                        val latestPrevSessionId = recent.firstOrNull()?.sessionId
                        if (latestPrevSessionId != null) {
                            prevMap[exId] = recent
                                .filter { it.sessionId == latestPrevSessionId }
                                .sortedBy { it.setOrder }
                        }
                    }

                    ActiveSessionSnapshot(
                        session = session,
                        workoutDay = matchingDay,
                        sets = sets,
                        gymProfile = matchingGym,
                        previousSetsByExercise = prevMap
                    )
                }
            }
        }

    fun observeWeeklyMuscleVolumeStatus(windowDays: Int = 7): Flow<List<MuscleVolumeStatus>> {
        val sinceEpoch = currentTimeMillis() - windowDays.toLong() * 24 * 60 * 60 * 1000
        return combine(
            db.analyticsDao().observeWeeklyMuscleVolume(sinceEpoch),
            db.userProfileDao().observeMusclePriorities(),
            db.userProfileDao().observeProfile()
        ) { volumeRows, priorities, profile ->
            val volumeMap = volumeRows.associate { it.muscleGroup to it.totalVolumeSets }
            val priorityMap = priorities.associate { it.muscleGroup to it.priority }
            MuscleVolumeCalculator.evaluateWeeklyVolume(
                volumeByMuscleKey = volumeMap,
                prioritiesByMuscleKey = priorityMap,
                experienceLevel = profile?.experienceLevel ?: ExperienceLevel.INTERMEDIATE
            )
        }
    }

    fun observeRecentCompletedSessions(limit: Int = 10): Flow<List<SessionVolumeSummaryRow>> =
        db.analyticsDao().observeRecentCompletedSessions(limit)

    fun observeBodyMeasurements(limit: Int = 20): Flow<List<BodyMeasurementEntity>> =
        db.analyticsDao().observeBodyMeasurements(limit)

    fun observeDailyActivity(dateIso: String): Flow<DailyActivityEntity?> =
        db.dailyActivityDao().observeByDate(dateIso)

    fun observeRecentDailyActivity(limit: Int = 30): Flow<List<DailyActivityEntity>> =
        db.dailyActivityDao().observeRecent(limit)

    suspend fun syncDailyActivity(
        dateIso: String,
        syncWithHubEnabled: Boolean,
        hubSource: HealthHubSource?,
        directSource: DirectPedometerSource?,
        customStrideMeters: Double?
    ): DailyActivitySummary {
        val now = currentTimeMillis()
        val existing = db.dailyActivityDao().getByDate(dateIso)
        val profile = db.userProfileDao().getProfile()
        val resolved = ActivityTracker.syncFromSources(
            dateIso = dateIso,
            nowEpochMs = now,
            existing = existing,
            syncWithHubEnabled = syncWithHubEnabled,
            hubSource = hubSource,
            directSource = directSource,
            heightCm = profile?.heightCm ?: 178f,
            sex = profile?.sex ?: com.fourleaftime.forgeevolution.shared.model.BiologicalSex.UNSPECIFIED,
            customStrideMeters = customStrideMeters
        )
        db.dailyActivityDao().upsert(resolved.updatedEntity)
        return resolved.summary
    }

    suspend fun startWorkoutDay(workoutDayId: Long): Long {
        val existingActive = db.workoutSessionDao().getActiveSession()
        if (existingActive != null) return existingActive.id

        val dayWithExercises = db.programDao().getWorkoutDayWithExercises(workoutDayId)
            ?: error("Workout day $workoutDayId not found")
        val gym = dayWithExercises.day.defaultGymProfileId?.let {
            db.gymProfileDao().getGymProfileWithPlates(it)
        } ?: db.gymProfileDao().getDefaultGymProfileWithPlates()

        val minIncrement = gym?.profile?.minWeightIncrement ?: 5f
        val barWeight = gym?.profile?.availableBarbellWeight ?: 45f

        val sessionId = db.workoutSessionDao().insertSession(
            WorkoutSessionEntity(
                workoutDayId = workoutDayId,
                gymProfileId = gym?.profile?.id,
                title = dayWithExercises.day.name,
                startTimeEpoch = currentTimeMillis(),
                endTimeEpoch = null
            )
        )

        val initialSets = mutableListOf<LoggedSetEntity>()
        dayWithExercises.exercises.sortedBy { it.prescription.sortOrder }.forEach { detail ->
            val p = detail.prescription
            val isCardio = detail.exerciseWithMuscles.exercise.movementPattern.isCardio
            val history = db.workoutSessionDao().getRecentCompletedWorkingSetsForExercise(p.exerciseId)
            val suggested = ProgressionEngine.suggestNextSessionTarget(
                recentWorkingSets = history,
                repRangeMin = p.repRangeMin,
                repRangeMax = p.repRangeMax,
                targetRir = p.targetRir,
                scheme = ProgressionScheme.STATIC,
                minWeightIncrement = if (isCardio) 1f else minIncrement,
                defaultWeight = if (isCardio) 5f else barWeight
            )

            val perSetRirs = p.setRirSequenceCsv
                .split(",")
                .mapNotNull { it.trim().toIntOrNull() }

            repeat(p.targetSets) { idx ->
                initialSets += LoggedSetEntity(
                    sessionId = sessionId,
                    exerciseId = p.exerciseId,
                    setOrder = idx + 1,
                    setType = SetType.NORMAL,
                    weight = suggested.recommendedWeight,
                    reps = suggested.recommendedReps,
                    rir = perSetRirs.getOrElse(idx) { p.targetRir },
                    isCompleted = false
                )
            }
        }

        if (initialSets.isNotEmpty()) {
            db.workoutSessionDao().insertSets(initialSets)
        }
        return sessionId
    }

    suspend fun updateLoggedSet(set: LoggedSetEntity) {
        db.workoutSessionDao().updateSet(set)
    }

    suspend fun addSetToExercise(
        sessionId: Long,
        exerciseId: String,
        setType: SetType = SetType.NORMAL,
        weight: Float,
        reps: Int,
        rir: Int?
    ) {
        val current = db.workoutSessionDao().getSetsForSession(sessionId)
            .filter { it.exerciseId == exerciseId }
        val nextOrder = (current.maxOfOrNull { it.setOrder } ?: 0) + 1
        db.workoutSessionDao().insertSet(
            LoggedSetEntity(
                sessionId = sessionId,
                exerciseId = exerciseId,
                setOrder = nextOrder,
                setType = setType,
                weight = weight,
                reps = reps,
                rir = rir,
                isCompleted = false
            )
        )
    }

    /**
     * Prepends warm-up sets at the TOP of the exercise (setOrder 1..N) above Working Set 1.
     */
    suspend fun prependWarmupSets(
        sessionId: Long,
        exerciseId: String,
        plans: List<WarmupSetPlan>
    ) {
        if (plans.isEmpty()) return
        db.workoutSessionDao().shiftSetOrdersForExercise(sessionId, exerciseId, plans.size)
        val warmups = plans.mapIndexed { idx, plan ->
            LoggedSetEntity(
                sessionId = sessionId,
                exerciseId = exerciseId,
                setOrder = idx + 1,
                setType = SetType.WARMUP,
                weight = plan.weight,
                reps = plan.reps,
                rir = null,
                isCompleted = false
            )
        }
        db.workoutSessionDao().insertSets(warmups)
    }

    suspend fun restoreSet(set: LoggedSetEntity) {
        db.workoutSessionDao().insertSet(set)
    }

    suspend fun reopenSession(sessionId: Long) {
        db.workoutSessionDao().reopenSession(sessionId)
    }

    suspend fun updatePreferredUnit(unit: WeightUnit) {
        val current = db.userProfileDao().getProfile() ?: UserProfileEntity(updatedAtEpoch = currentTimeMillis())
        db.userProfileDao().upsertProfile(
            current.copy(preferredUnit = unit, updatedAtEpoch = currentTimeMillis())
        )
    }

    suspend fun saveCoachIntroProfile(
        displayName: String,
        birthYear: Int,
        heightCm: Float,
        bodyWeightKg: Float,
        goalWeightKg: Float?,
        preferredUnit: WeightUnit,
        archetype: com.fourleaftime.forgeevolution.shared.model.TrainingArchetype,
        coachEngineMode: com.fourleaftime.forgeevolution.shared.model.CoachEngineMode
    ) {
        val now = currentTimeMillis()
        val current = db.userProfileDao().getProfile() ?: UserProfileEntity(updatedAtEpoch = now)
        db.userProfileDao().upsertProfile(
            current.copy(
                displayName = displayName.ifBlank { current.displayName.ifBlank { "Forge Athlete" } },
                birthYear = birthYear,
                heightCm = heightCm,
                bodyWeightKg = bodyWeightKg,
                goalWeightKg = goalWeightKg,
                preferredUnit = preferredUnit,
                trainingArchetype = archetype,
                coachEngineMode = coachEngineMode,
                hasSeenCoachIntro = true,
                updatedAtEpoch = now
            )
        )
        // Also apply archetype's default muscle priorities so the volume map & generator reflect it
        db.userProfileDao().upsertMusclePriorities(
            MuscleGroup.entries.map { muscle ->
                MusclePriorityEntity(
                    muscleGroup = muscle.name,
                    priority = if (muscle in archetype.emphasizedMuscles) {
                        MusclePriority.EMPHASIZE
                    } else {
                        MusclePriority.NORMAL
                    }
                )
            }
        )
        // Log current body weight entry so trends & Dashboard reflect the Coach Intro baseline
        val displayWeight = if (preferredUnit == WeightUnit.LB) bodyWeightKg * 2.20462f else bodyWeightKg
        db.analyticsDao().insertBodyMeasurement(
            BodyMeasurementEntity(
                timestampEpoch = now,
                metricType = "WEIGHT",
                value = (displayWeight * 10f).toInt() / 10f,
                unit = preferredUnit.symbol
            )
        )
    }

    suspend fun updateCoachEngineMode(mode: com.fourleaftime.forgeevolution.shared.model.CoachEngineMode) {
        val now = currentTimeMillis()
        val current = db.userProfileDao().getProfile() ?: UserProfileEntity(updatedAtEpoch = now)
        db.userProfileDao().upsertProfile(
            current.copy(coachEngineMode = mode, updatedAtEpoch = now)
        )
    }

    suspend fun markCoachIntroSeen() {
        val now = currentTimeMillis()
        val current = db.userProfileDao().getProfile() ?: UserProfileEntity(updatedAtEpoch = now)
        if (!current.hasSeenCoachIntro) {
            db.userProfileDao().upsertProfile(
                current.copy(hasSeenCoachIntro = true, updatedAtEpoch = now)
            )
        }
    }

    suspend fun exportFullBackupJson(): String {
        val snapshot = ForgeBackupSnapshot(
            exportedAtEpoch = currentTimeMillis(),
            userProfile = db.userProfileDao().getProfile(),
            musclePriorities = db.userProfileDao().getAllMusclePriorities(),
            exercises = db.exerciseDao().getAllExercises(),
            exerciseMuscleMaps = db.exerciseDao().getAllExerciseMuscleMaps(),
            gymProfiles = db.gymProfileDao().getAllGymProfiles(),
            gymPlates = db.gymProfileDao().getAllPlates(),
            programs = db.programDao().getAllPrograms(),
            workoutDays = db.programDao().getAllWorkoutDays(),
            workoutDayExercises = db.programDao().getAllWorkoutDayExercises(),
            workoutSessions = db.workoutSessionDao().getAllSessions(),
            loggedSets = db.workoutSessionDao().getAllLoggedSets(),
            bodyMeasurements = db.analyticsDao().getAllBodyMeasurements()
        )
        return ForgeBackupSerializer.toJson(snapshot)
    }

    suspend fun exportLoggedSetsCsv(): String {
        val sessions = db.workoutSessionDao().getAllSessions()
        val sets = db.workoutSessionDao().getAllLoggedSets()
        val exercises = db.exerciseDao().getAllExercises().associateBy { it.id }
        return ForgeBackupSerializer.toCsv(sessions, sets, exercises)
    }

    suspend fun restoreFromBackupJson(rawJson: String): Int {
        val snapshot = ForgeBackupSerializer.fromJson(rawJson)
        snapshot.userProfile?.let { db.userProfileDao().upsertProfile(it) }
        if (snapshot.musclePriorities.isNotEmpty()) {
            db.userProfileDao().upsertMusclePriorities(snapshot.musclePriorities)
        }
        if (snapshot.exercises.isNotEmpty()) {
            db.exerciseDao().insertExercises(snapshot.exercises)
        }
        snapshot.gymProfiles.forEach { db.gymProfileDao().insertGymProfile(it) }
        if (snapshot.gymPlates.isNotEmpty()) {
            db.gymProfileDao().insertPlates(snapshot.gymPlates)
        }
        snapshot.programs.forEach { db.programDao().insertProgram(it) }
        snapshot.workoutDays.forEach { db.programDao().insertWorkoutDay(it) }
        if (snapshot.workoutDayExercises.isNotEmpty()) {
            db.programDao().insertWorkoutDayExercises(snapshot.workoutDayExercises)
        }
        snapshot.workoutSessions.forEach { db.workoutSessionDao().insertSession(it) }
        if (snapshot.loggedSets.isNotEmpty()) {
            db.workoutSessionDao().insertSets(snapshot.loggedSets)
        }
        snapshot.bodyMeasurements.forEach { db.analyticsDao().insertBodyMeasurement(it) }
        deduplicateGymProfiles()
        return snapshot.loggedSets.size
    }

    suspend fun deleteSet(setId: Long) {
        db.workoutSessionDao().deleteSet(setId)
    }

    /**
     * Cleanly replaces ALL sets of [oldExerciseId] with [newExerciseId] so the old exercise is
     * completely removed from the active session (and template when requested) without duplicates.
     */
    suspend fun swapExerciseInSession(
        sessionId: Long,
        workoutDayId: Long?,
        oldExerciseId: String,
        newExerciseId: String,
        updateProgramTemplate: Boolean
    ) {
        if (oldExerciseId == newExerciseId) return
        val existingSets = db.workoutSessionDao().getSetsForSession(sessionId)
        val alreadyInSession = existingSets.any { it.exerciseId == newExerciseId }
        if (alreadyInSession) {
            db.workoutSessionDao().deleteSetsForExercise(sessionId, oldExerciseId)
        } else {
            db.workoutSessionDao().swapAllSetsExercise(sessionId, oldExerciseId, newExerciseId)
        }
        if (updateProgramTemplate && workoutDayId != null) {
            swapExerciseInProgramDay(workoutDayId, oldExerciseId, newExerciseId)
        }
    }

    suspend fun swapExerciseInProgramDay(
        workoutDayId: Long,
        oldExerciseId: String,
        newExerciseId: String
    ) {
        if (oldExerciseId == newExerciseId) return
        val day = db.programDao().getWorkoutDayWithExercises(workoutDayId) ?: return
        val alreadyOnDay = day.exercises.any { it.prescription.exerciseId == newExerciseId }
        if (alreadyOnDay) {
            db.programDao().deleteTemplateDayExercise(workoutDayId, oldExerciseId)
        } else {
            db.workoutSessionDao().swapTemplateDayExercise(workoutDayId, oldExerciseId, newExerciseId)
        }
    }

    suspend fun removeExerciseFromSession(
        sessionId: Long,
        exerciseId: String,
        workoutDayId: Long? = null,
        alsoRemoveFromTemplate: Boolean = false
    ): List<LoggedSetEntity> {
        val removed = db.workoutSessionDao().getSetsForSession(sessionId)
            .filter { it.exerciseId == exerciseId }
        db.workoutSessionDao().deleteSetsForExercise(sessionId, exerciseId)
        if (alsoRemoveFromTemplate && workoutDayId != null) {
            db.programDao().deleteTemplateDayExercise(workoutDayId, exerciseId)
        }
        return removed
    }

    suspend fun restoreSessionSets(sets: List<LoggedSetEntity>) {
        if (sets.isNotEmpty()) {
            db.workoutSessionDao().insertSets(sets)
        }
    }

    suspend fun removeExerciseFromProgramDay(prescriptionId: Long) {
        db.programDao().deleteWorkoutDayExerciseById(prescriptionId)
    }

    suspend fun restoreProgramDayExercise(prescription: WorkoutDayExerciseEntity) {
        db.programDao().insertWorkoutDayExercise(prescription)
    }

    data class DeferExerciseOutcome(
        val targetDayName: String,
        val removedSessionSets: List<LoggedSetEntity> = emptyList(),
        val insertedPrescriptionId: Long? = null,
        val removedTemplatePrescription: WorkoutDayExerciseEntity? = null
    )

    /**
     * Pushes an exercise out of the active session and schedules it onto the next upcoming
     * training day in the active program that trains the same primary muscle group / body region
     * (or the very next non-rest day if no body-part match exists).
     */
    suspend fun deferExerciseFromSession(
        sessionId: Long,
        currentWorkoutDayId: Long?,
        exerciseId: String
    ): DeferExerciseOutcome? {
        val targetDay = findNextMatchingTrainingDay(currentWorkoutDayId, exerciseId) ?: return null
        val removedSets = db.workoutSessionDao().getSetsForSession(sessionId)
            .filter { it.exerciseId == exerciseId }
        db.workoutSessionDao().deleteSetsForExercise(sessionId, exerciseId)

        val alreadyOnTarget = targetDay.exercises.any { it.prescription.exerciseId == exerciseId }
        val insertedId = if (!alreadyOnTarget) {
            val currentDay = currentWorkoutDayId?.let { db.programDao().getWorkoutDayWithExercises(it) }
            val sourcePrescription = currentDay?.exercises
                ?.firstOrNull { it.prescription.exerciseId == exerciseId }
                ?.prescription
            val nextSort = (targetDay.exercises.maxOfOrNull { it.prescription.sortOrder } ?: 0) + 1
            val workingSetCount = removedSets.count { it.setType.countsTowardVolume }.coerceIn(2, 5)
            db.programDao().insertWorkoutDayExercise(
                WorkoutDayExerciseEntity(
                    workoutDayId = targetDay.day.id,
                    exerciseId = exerciseId,
                    sortOrder = nextSort,
                    targetSets = sourcePrescription?.targetSets ?: workingSetCount,
                    repRangeMin = sourcePrescription?.repRangeMin ?: 8,
                    repRangeMax = sourcePrescription?.repRangeMax ?: 12,
                    targetRir = sourcePrescription?.targetRir ?: 2,
                    setRirSequenceCsv = sourcePrescription?.setRirSequenceCsv ?: "",
                    restSeconds = sourcePrescription?.restSeconds ?: 120
                )
            )
        } else {
            null
        }
        return DeferExerciseOutcome(
            targetDayName = targetDay.day.name,
            removedSessionSets = removedSets,
            insertedPrescriptionId = insertedId
        )
    }

    /**
     * Moves a planned exercise from its current WorkoutDay to the next upcoming matching
     * body-part day in the program cycle.
     */
    suspend fun deferExerciseInProgramDay(
        prescription: WorkoutDayExerciseEntity
    ): DeferExerciseOutcome? {
        val targetDay = findNextMatchingTrainingDay(prescription.workoutDayId, prescription.exerciseId)
            ?: return null
        db.programDao().deleteWorkoutDayExerciseById(prescription.id)
        val alreadyOnTarget = targetDay.exercises.any { it.prescription.exerciseId == prescription.exerciseId }
        val insertedId = if (!alreadyOnTarget) {
            val nextSort = (targetDay.exercises.maxOfOrNull { it.prescription.sortOrder } ?: 0) + 1
            db.programDao().insertWorkoutDayExercise(
                prescription.copy(
                    id = 0,
                    workoutDayId = targetDay.day.id,
                    sortOrder = nextSort
                )
            )
        } else {
            null
        }
        return DeferExerciseOutcome(
            targetDayName = targetDay.day.name,
            insertedPrescriptionId = insertedId,
            removedTemplatePrescription = prescription
        )
    }

    private suspend fun findNextMatchingTrainingDay(
        currentWorkoutDayId: Long?,
        exerciseId: String
    ): WorkoutDayWithExercises? {
        val currentDay = currentWorkoutDayId?.let { db.programDao().getWorkoutDayWithExercises(it) }
        val programId = currentDay?.day?.programId
            ?: db.programDao().getAllPrograms().firstOrNull { it.isActive }?.id
            ?: return null

        val allDays = db.programDao().getWorkoutDaysWithExercisesForProgram(programId)
        val trainingDays = allDays.filter { !it.day.isRestDay }
        if (trainingDays.size <= 1) return null

        val currentIdx = trainingDays.indexOfFirst { it.day.id == currentWorkoutDayId }
        // Order candidates starting from the very next training day in the cycle (wrapping around)
        val orderedCandidates = if (currentIdx >= 0) {
            trainingDays.drop(currentIdx + 1) + trainingDays.take(currentIdx)
        } else {
            trainingDays
        }

        val muscleMaps = db.exerciseDao().getAllExerciseMuscleMaps()
            .filter { it.exerciseId == exerciseId }
        val primaryMuscles = muscleMaps
            .sortedByDescending { it.volumeCredit }
            .filter { it.volumeCredit >= 0.5 }
            .mapNotNull { MuscleGroup.fromKey(it.muscleGroup) }
            .toSet()
        val primaryRegions = primaryMuscles.map { it.region }.toSet()

        // 1. Prefer the next training day that already targets the same primary muscle group
        val sameMuscleDay = orderedCandidates.firstOrNull { day ->
            day.exercises.any { ex ->
                ex.exerciseWithMuscles.muscleMaps.any { map ->
                    map.volumeCredit >= 0.5 && MuscleGroup.fromKey(map.muscleGroup) in primaryMuscles
                }
            }
        }
        if (sameMuscleDay != null) return sameMuscleDay

        // 2. Otherwise prefer the next training day for the same body region (Upper vs Lower)
        val sameRegionDay = orderedCandidates.firstOrNull { day ->
            day.exercises.any { ex ->
                ex.exerciseWithMuscles.muscleMaps.any { map ->
                    map.volumeCredit >= 1.0 && MuscleGroup.fromKey(map.muscleGroup)?.region in primaryRegions
                }
            }
        }
        return sameRegionDay ?: orderedCandidates.firstOrNull()
    }

    suspend fun getExerciseHistory(exerciseId: String): List<ExerciseHistorySetRow> {
        return db.workoutSessionDao().getExerciseHistorySets(exerciseId, limit = 24)
    }

    suspend fun getMuscleWorkoutHistory(muscleGroup: MuscleGroup): List<MuscleHistorySetRow> {
        return db.workoutSessionDao().getMuscleHistorySets(muscleGroup.name, limit = 120)
    }

    suspend fun startQuickCardioSession(isIntervals: Boolean): Long {
        val existingActive = db.workoutSessionDao().getActiveSession()
        if (existingActive != null) return existingActive.id

        val gym = db.gymProfileDao().getDefaultGymProfileWithPlates()
        val gymEquipIds = gym?.profile?.equipmentItemsCsv
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.toSet()
            .orEmpty()

        val allExercises = db.exerciseDao().getAllExercises()
        val desiredPattern = if (isIntervals) MovementPattern.CARDIO_HIIT else MovementPattern.CARDIO_LISS
        val cardioCandidates = allExercises.filter { it.movementPattern.isCardio }
        val matchingEquipment = cardioCandidates.filter { ex ->
            when (ex.id) {
                "incline_treadmill_walk", "treadmill_interval_sprints" -> gymEquipIds.isEmpty() || "treadmill" in gymEquipIds
                "air_bike_intervals", "stationary_bike_zone2" -> gymEquipIds.isEmpty() || "air_bike" in gymEquipIds
                "rowing_erg_steady", "rowing_500m_repeats" -> gymEquipIds.isEmpty() || "rowing_machine" in gymEquipIds
                "stair_climber_steady" -> gymEquipIds.isEmpty() || "stair_climber" in gymEquipIds
                "jump_rope_rounds" -> gymEquipIds.isEmpty() || "jump_rope" in gymEquipIds
                else -> true
            }
        }.ifEmpty { cardioCandidates }

        val picked = matchingEquipment
            .sortedByDescending { it.movementPattern == desiredPattern }
            .take(2)
            .ifEmpty { allExercises.filter { it.movementPattern.isCardio }.take(2) }

        val title = if (isIntervals) "Quick Cardio · HIIT Intervals" else "Quick Cardio · Zone 2 Aerobic"
        val sessionId = db.workoutSessionDao().insertSession(
            WorkoutSessionEntity(
                workoutDayId = null,
                gymProfileId = gym?.profile?.id,
                title = title,
                startTimeEpoch = currentTimeMillis(),
                endTimeEpoch = null
            )
        )

        val initialSets = mutableListOf<LoggedSetEntity>()
        picked.forEachIndexed { idx, ex ->
            if (ex.movementPattern == MovementPattern.CARDIO_HIIT) {
                val rounds = if (idx == 0) 6 else 4
                repeat(rounds) { r ->
                    initialSets += LoggedSetEntity(
                        sessionId = sessionId,
                        exerciseId = ex.id,
                        setOrder = r + 1,
                        setType = SetType.NORMAL,
                        weight = 6f, // Resistance / Speed Level
                        reps = 1,    // Minutes per interval
                        rir = 2,
                        isCompleted = false
                    )
                }
            } else {
                initialSets += LoggedSetEntity(
                    sessionId = sessionId,
                    exerciseId = ex.id,
                    setOrder = 1,
                    setType = SetType.NORMAL,
                    weight = 5f, // Incline / Resistance Level
                    reps = if (idx == 0) 25 else 15, // Duration in minutes
                    rir = 4,
                    isCompleted = false
                )
            }
        }
        if (initialSets.isNotEmpty()) {
            db.workoutSessionDao().insertSets(initialSets)
        }
        return sessionId
    }

    suspend fun completeActiveSession(sessionId: Long) {
        val now = currentTimeMillis()
        db.workoutSessionDao().completeSession(sessionId, now)

        // Automatically credit completed cardio minutes to the Weekly Tracker
        val sets = db.workoutSessionDao().getSetsForSession(sessionId).filter { it.isCompleted }
        if (sets.isNotEmpty()) {
            val exById = db.exerciseDao().getAllExercises().associateBy { it.id }
            val cardioMinutes = sets
                .filter { exById[it.exerciseId]?.movementPattern?.isCardio == true }
                .sumOf { it.reps }
            if (cardioMinutes > 0) {
                db.analyticsDao().insertBodyMeasurement(
                    BodyMeasurementEntity(
                        timestampEpoch = now,
                        metricType = "CARDIO_MIN",
                        value = cardioMinutes.toFloat(),
                        unit = "min"
                    )
                )
            }
        }
    }

    suspend fun setDefaultGymProfile(profileId: Long) {
        db.gymProfileDao().setDefaultGymProfile(profileId)
    }

    suspend fun discardActiveSession(sessionId: Long) {
        db.workoutSessionDao().deleteSetsForSession(sessionId)
        db.workoutSessionDao().deleteSession(sessionId)
    }

    suspend fun updateGymProfileEquipment(profileId: Long, equipmentIds: Set<String>) {
        val existing = db.gymProfileDao().getGymProfileWithPlates(profileId)?.profile ?: return
        db.gymProfileDao().updateGymProfile(
            existing.copy(equipmentItemsCsv = equipmentIds.joinToString(","))
        )
    }

    suspend fun updateMusclePriority(muscleGroup: MuscleGroup, priority: MusclePriority) {
        db.userProfileDao().upsertMusclePriority(
            MusclePriorityEntity(muscleGroup = muscleGroup.name, priority = priority)
        )
    }

    suspend fun logBodyWeight(weightValue: Float, unit: String) {
        logMeasurement(metricType = "WEIGHT", value = weightValue, unit = unit)
    }

    suspend fun logMeasurement(metricType: String, value: Float, unit: String) {
        db.analyticsDao().insertBodyMeasurement(
            BodyMeasurementEntity(
                timestampEpoch = currentTimeMillis(),
                metricType = metricType,
                value = value,
                unit = unit
            )
        )
    }

    // ---------------------------------------------------------------------
    // Persistent Forge Coach Conversations & Browser-Style Range Clearing
    // ---------------------------------------------------------------------

    fun observeCoachMessages(): Flow<List<CoachMessageEntity>> =
        db.coachMessageDao().observeAllMessages()

    suspend fun saveCoachMessage(
        isUser: Boolean,
        text: String,
        engineBadge: String? = null,
        timestampEpoch: Long = currentTimeMillis()
    ): Long {
        return db.coachMessageDao().insertMessage(
            CoachMessageEntity(
                isUser = isUser,
                text = text,
                engineBadge = engineBadge,
                timestampEpoch = timestampEpoch
            )
        )
    }

    suspend fun clearCoachHistory(range: CoachHistoryClearRange): Int {
        val window = range.windowMillis ?: return db.coachMessageDao().deleteAllMessages()
        val cutoff = (currentTimeMillis() - window).coerceAtLeast(0L)
        return db.coachMessageDao().deleteMessagesSince(cutoff)
    }

    /**
     * Executes a validated batch of AI Coach plan modifications directly against Room
     * (day/rest swaps, exercise swaps/adds/removals, set/rep/RIR tuning, day deloads, muscle focus).
     */
    suspend fun applyCoachPlanChanges(changes: List<CoachPlanChange>): List<String> {
        val appliedSummaries = mutableListOf<String>()
        for (change in changes) {
            when (change) {
                is CoachPlanChange.SwapDays -> {
                    val d1 = db.programDao().getWorkoutDayWithExercises(change.firstDayId)?.day ?: continue
                    val d2 = db.programDao().getWorkoutDayWithExercises(change.secondDayId)?.day ?: continue
                    db.programDao().updateWorkoutDay(d1.copy(dayOrder = d2.dayOrder))
                    db.programDao().updateWorkoutDay(d2.copy(dayOrder = d1.dayOrder))
                    appliedSummaries += change.summary
                }

                is CoachPlanChange.MakeDayRest -> {
                    val d = db.programDao().getWorkoutDayWithExercises(change.workoutDayId)?.day ?: continue
                    db.programDao().deleteAllExercisesForDay(d.id)
                    db.programDao().updateWorkoutDay(
                        d.copy(
                            name = "Rest & Active Recovery",
                            isRestDay = true
                        )
                    )
                    appliedSummaries += change.summary
                }

                is CoachPlanChange.SwapExercise -> {
                    swapExerciseInProgramDay(
                        workoutDayId = change.workoutDayId,
                        oldExerciseId = change.oldExerciseId,
                        newExerciseId = change.newExerciseId
                    )
                    appliedSummaries += change.summary
                }

                is CoachPlanChange.AddExercise -> {
                    val dayWithEx = db.programDao().getWorkoutDayWithExercises(change.workoutDayId) ?: continue
                    val alreadyExists = dayWithEx.exercises.any {
                        it.prescription.exerciseId == change.exerciseId
                    }
                    if (!alreadyExists) {
                        val nextOrder = (dayWithEx.exercises.maxOfOrNull { it.prescription.sortOrder } ?: 0) + 1
                        db.programDao().insertWorkoutDayExercise(
                            WorkoutDayExerciseEntity(
                                workoutDayId = change.workoutDayId,
                                exerciseId = change.exerciseId,
                                sortOrder = nextOrder,
                                targetSets = change.targetSets.coerceIn(1, 6),
                                repRangeMin = change.repRangeMin.coerceIn(1, 30),
                                repRangeMax = change.repRangeMax.coerceIn(change.repRangeMin, 40),
                                targetRir = change.targetRir.coerceIn(0, 6),
                                restSeconds = change.restSeconds.coerceIn(30, 300)
                            )
                        )
                        appliedSummaries += change.summary
                    }
                }

                is CoachPlanChange.RemoveExercise -> {
                    db.programDao().deleteTemplateDayExercise(change.workoutDayId, change.exerciseId)
                    appliedSummaries += change.summary
                }

                is CoachPlanChange.TuneExercisePrescription -> {
                    val dayWithEx = db.programDao().getWorkoutDayWithExercises(change.workoutDayId) ?: continue
                    val target = dayWithEx.exercises.firstOrNull {
                        it.prescription.exerciseId == change.exerciseId
                    }?.prescription ?: continue
                    db.programDao().updateWorkoutDayExercise(
                        target.copy(
                            targetSets = change.targetSets.coerceIn(1, 8),
                            repRangeMin = change.repRangeMin.coerceIn(1, 30),
                            repRangeMax = change.repRangeMax.coerceIn(change.repRangeMin, 40),
                            targetRir = change.targetRir.coerceIn(0, 6),
                            restSeconds = change.restSeconds.coerceIn(30, 300)
                        )
                    )
                    appliedSummaries += change.summary
                }

                is CoachPlanChange.AdjustDayIntensity -> {
                    val dayWithEx = db.programDao().getWorkoutDayWithExercises(change.workoutDayId) ?: continue
                    dayWithEx.exercises.forEach { detail ->
                        val p = detail.prescription
                        db.programDao().updateWorkoutDayExercise(
                            p.copy(
                                targetSets = (p.targetSets + change.setsDelta).coerceIn(1, 6),
                                targetRir = (p.targetRir + change.rirDelta).coerceIn(0, 5)
                            )
                        )
                    }
                    appliedSummaries += change.summary
                }

                is CoachPlanChange.SetMusclePriority -> {
                    updateMusclePriority(change.muscleGroup, change.priority)
                    appliedSummaries += change.summary
                }
            }
        }
        return appliedSummaries
    }
}
