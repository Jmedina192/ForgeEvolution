package com.fourleaftime.forgeevolution.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fourleaftime.forgeevolution.data.sensors.ActivitySourceType
import com.fourleaftime.forgeevolution.data.sensors.DailyActivitySummary
import com.fourleaftime.forgeevolution.data.sensors.DirectPedometerSource
import com.fourleaftime.forgeevolution.data.sensors.HealthHubSource
import com.fourleaftime.forgeevolution.data.sensors.localTodayDateIso
import com.fourleaftime.forgeevolution.platform.GymFeedbackController
import com.fourleaftime.forgeevolution.shared.data.local.BodyMeasurementEntity
import com.fourleaftime.forgeevolution.shared.data.local.CoachMessageEntity
import com.fourleaftime.forgeevolution.shared.data.local.DailyActivityEntity
import com.fourleaftime.forgeevolution.shared.data.local.ExerciseHistorySetRow
import com.fourleaftime.forgeevolution.shared.data.local.ExerciseWithMuscles
import com.fourleaftime.forgeevolution.shared.data.local.GymProfileWithPlates
import com.fourleaftime.forgeevolution.shared.data.local.LoggedSetEntity
import com.fourleaftime.forgeevolution.shared.data.local.MuscleHistorySetRow
import com.fourleaftime.forgeevolution.shared.data.local.ProgramEntity
import com.fourleaftime.forgeevolution.shared.data.local.SessionVolumeSummaryRow
import com.fourleaftime.forgeevolution.shared.data.local.UserProfileEntity
import com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayWithExercises
import com.fourleaftime.forgeevolution.shared.data.repository.ActiveSessionSnapshot
import com.fourleaftime.forgeevolution.shared.data.repository.ForgeRepository
import com.fourleaftime.forgeevolution.shared.domain.engine.CoachPlanChange
import com.fourleaftime.forgeevolution.shared.domain.engine.GeneratedProgramPlan
import com.fourleaftime.forgeevolution.shared.domain.engine.MuscleVolumeStatus
import com.fourleaftime.forgeevolution.shared.domain.engine.ProgramGenerationConfig
import com.fourleaftime.forgeevolution.shared.domain.engine.WarmupSetPlan
import com.fourleaftime.forgeevolution.shared.model.CloudAiProvider
import com.fourleaftime.forgeevolution.shared.model.CoachEngineMode
import com.fourleaftime.forgeevolution.shared.model.CoachHistoryClearRange
import com.fourleaftime.forgeevolution.shared.model.MuscleGroup
import com.fourleaftime.forgeevolution.shared.model.MusclePriority
import com.fourleaftime.forgeevolution.shared.model.SetType
import com.fourleaftime.forgeevolution.shared.model.WeightUnit
import com.fourleaftime.forgeevolution.ui.components.CoachIntroResult
import com.fourleaftime.forgeevolution.ui.theme.AppThemeMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RestTimerState(
    val remainingSeconds: Int = 0,
    val totalSeconds: Int = 0,
    val isRunning: Boolean = false
) {
    val isActive: Boolean get() = totalSeconds > 0 && remainingSeconds > 0
}

data class ForgeUiState(
    val isLoaded: Boolean = false,
    val userProfile: UserProfileEntity? = null,
    val activeProgram: ProgramEntity? = null,
    val allPrograms: List<ProgramEntity> = emptyList(),
    val programDays: List<WorkoutDayWithExercises> = emptyList(),
    val activeSession: ActiveSessionSnapshot? = null,
    val weeklyMuscleVolumes: List<MuscleVolumeStatus> = emptyList(),
    val recentSessions: List<SessionVolumeSummaryRow> = emptyList(),
    val bodyMeasurements: List<BodyMeasurementEntity> = emptyList(),
    val todayActivity: DailyActivitySummary = DailyActivitySummary(
        dateIso = localTodayDateIso(),
        steps = 0L,
        distanceMeters = 0.0,
        source = ActivitySourceType.OFF,
        sourceLabel = "Off",
        lastUpdatedEpochMs = 0L
    ),
    val recentDailyActivity: List<DailyActivityEntity> = emptyList(),
    val gymProfiles: List<GymProfileWithPlates> = emptyList(),
    val exercises: List<ExerciseWithMuscles> = emptyList(),
    val restTimer: RestTimerState = RestTimerState(),
    val keepScreenAwake: Boolean = true,
    val syncWithHealthConnect: Boolean = true,
    val customStrideMeters: Double? = null,
    val dashboardConfig: DashboardConfig = DashboardConfig(),
    val coachCloudProvider: CloudAiProvider = CloudAiProvider.GEMINI,
    val coachCloudApiKey: String = ""
)

class ForgeViewModel(
    private val repository: ForgeRepository,
    private val feedbackController: GymFeedbackController,
    private val healthHubSource: HealthHubSource? = null,
    private val directPedometerSource: DirectPedometerSource? = null
) : ViewModel() {

    private val restTimerFlow = MutableStateFlow(RestTimerState())
    private val keepScreenAwakeFlow = MutableStateFlow(feedbackController.keepScreenAwake)
    private val syncHealthConnectFlow = MutableStateFlow(feedbackController.syncWithHealthConnect)
    private val customStrideFlow = MutableStateFlow(feedbackController.customStrideMeters)
    private val dashboardConfigFlow = MutableStateFlow(
        DashboardConfig.deserialize(feedbackController.dashboardConfigRaw)
    )
    private val coachCloudProviderFlow = MutableStateFlow(
        CloudAiProvider.fromKey(feedbackController.coachCloudProviderKey)
    )
    private val coachCloudApiKeyFlow = MutableStateFlow(feedbackController.coachCloudApiKey)
    private val appThemeModeFlow = MutableStateFlow(
        AppThemeMode.fromKey(feedbackController.appThemeModeKey)
    )
    val appThemeMode: StateFlow<AppThemeMode> = appThemeModeFlow

    fun setAppThemeMode(mode: AppThemeMode) {
        feedbackController.appThemeModeKey = mode.name
        appThemeModeFlow.value = mode
    }
    private val liveTodayActivityFlow = MutableStateFlow<DailyActivitySummary?>(null)
    private var restTimerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            refreshDailyActivityInternal()
        }
        // Restore any active rest timer that survived process death
        feedbackController.loadSavedRestTimerRemaining()?.let { (remaining, total) ->
            resumeRestTimer(remainingSeconds = remaining, totalSeconds = total)
        }
    }

    private val coreProgramFlow = combine(
        repository.observeUserProfile(),
        repository.observeActiveProgram(),
        repository.observeAllPrograms(),
        repository.observeActiveProgramDays(),
        repository.observeActiveSessionSnapshot()
    ) { profile, program, allPrograms, days, activeSession ->
        CoreBundle(profile, program, allPrograms, days, activeSession)
    }

    private val analyticsAndCatalogFlow = combine(
        repository.observeWeeklyMuscleVolumeStatus(),
        repository.observeRecentCompletedSessions(),
        repository.observeBodyMeasurements(limit = 200),
        repository.observeGymProfiles(),
        repository.observeAllExercises()
    ) { volumes, recentSessions, measurements, gyms, exercises ->
        CatalogBundle(volumes, recentSessions, measurements, gyms, exercises)
    }

    private val prefsFlow = combine(
        restTimerFlow,
        keepScreenAwakeFlow,
        syncHealthConnectFlow,
        customStrideFlow,
        combine(dashboardConfigFlow, coachCloudProviderFlow, coachCloudApiKeyFlow) { dash, provider, key ->
            Triple(dash, provider, key)
        }
    ) { timer, keepAwake, syncHub, customStride, (dashConfig, provider, apiKey) ->
        PrefsBundle(timer, keepAwake, syncHub, customStride, dashConfig, provider, apiKey)
    }

    private val activityFlow = combine(
        repository.observeRecentDailyActivity(limit = 30),
        liveTodayActivityFlow
    ) { recentDays, liveSummary ->
        val todayIso = localTodayDateIso()
        val persistedToday = recentDays.firstOrNull { it.dateIso == todayIso }
        val summary = liveSummary ?: if (persistedToday != null) {
            val sourceType = when {
                persistedToday.activeSourceLabel.contains("Health", ignoreCase = true) -> ActivitySourceType.HEALTH_HUB
                persistedToday.activeSourceLabel.contains("Sensor", ignoreCase = true) ||
                    persistedToday.activeSourceLabel.contains("Pedometer", ignoreCase = true) -> ActivitySourceType.DIRECT_SENSOR
                else -> ActivitySourceType.OFF
            }
            DailyActivitySummary(
                dateIso = persistedToday.dateIso,
                steps = persistedToday.mergedSteps,
                distanceMeters = persistedToday.mergedDistanceMeters,
                source = sourceType,
                sourceLabel = persistedToday.activeSourceLabel,
                lastUpdatedEpochMs = persistedToday.hubLastUpdatedEpochMs
            )
        } else {
            DailyActivitySummary(
                dateIso = todayIso,
                steps = 0L,
                distanceMeters = 0.0,
                source = ActivitySourceType.OFF,
                sourceLabel = "Off",
                lastUpdatedEpochMs = 0L
            )
        }
        ActivityBundle(today = summary, recent = recentDays)
    }

    val uiState: StateFlow<ForgeUiState> = combine(
        coreProgramFlow,
        analyticsAndCatalogFlow,
        prefsFlow,
        activityFlow
    ) { core, catalog, prefs, activity ->
        ForgeUiState(
            isLoaded = true,
            userProfile = core.profile,
            activeProgram = core.program,
            allPrograms = core.allPrograms,
            programDays = core.days,
            activeSession = core.activeSession,
            weeklyMuscleVolumes = catalog.volumes,
            recentSessions = catalog.recentSessions,
            bodyMeasurements = catalog.measurements,
            todayActivity = activity.today,
            recentDailyActivity = activity.recent,
            gymProfiles = catalog.gyms,
            exercises = catalog.exercises,
            restTimer = prefs.timer,
            keepScreenAwake = prefs.keepAwake,
            syncWithHealthConnect = prefs.syncHub,
            customStrideMeters = prefs.customStride,
            dashboardConfig = prefs.dashConfig,
            coachCloudProvider = prefs.coachCloudProvider,
            coachCloudApiKey = prefs.coachCloudApiKey
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ForgeUiState(
            keepScreenAwake = feedbackController.keepScreenAwake,
            syncWithHealthConnect = feedbackController.syncWithHealthConnect,
            customStrideMeters = feedbackController.customStrideMeters,
            dashboardConfig = DashboardConfig.deserialize(feedbackController.dashboardConfigRaw),
            coachCloudProvider = CloudAiProvider.fromKey(feedbackController.coachCloudProviderKey),
            coachCloudApiKey = feedbackController.coachCloudApiKey
        )
    )

    fun refreshDailyActivity() {
        viewModelScope.launch {
            refreshDailyActivityInternal()
        }
    }

    private suspend fun refreshDailyActivityInternal() {
        val summary = runCatching {
            repository.syncDailyActivity(
                dateIso = localTodayDateIso(),
                syncWithHubEnabled = syncHealthConnectFlow.value,
                hubSource = healthHubSource,
                directSource = directPedometerSource,
                customStrideMeters = customStrideFlow.value
            )
        }.getOrNull()
        if (summary != null) {
            liveTodayActivityFlow.value = summary
        }
    }

    fun setSyncWithHealthConnect(enabled: Boolean) {
        feedbackController.syncWithHealthConnect = enabled
        syncHealthConnectFlow.value = enabled
        refreshDailyActivity()
    }

    fun setCustomStrideMeters(meters: Double?) {
        feedbackController.customStrideMeters = meters
        customStrideFlow.value = meters
        refreshDailyActivity()
    }

    fun startWorkoutDay(workoutDayId: Long, onStarted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.startWorkoutDay(workoutDayId)
            onStarted()
        }
    }

    fun startQuickCardio(isIntervals: Boolean, onStarted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.startQuickCardioSession(isIntervals)
            onStarted()
        }
    }

    fun updateSet(set: LoggedSetEntity, startRestSeconds: Int? = null) {
        viewModelScope.launch {
            repository.updateLoggedSet(set)
            if (startRestSeconds != null && set.isCompleted) {
                startRestTimer(startRestSeconds)
            }
        }
    }

    fun addSet(
        sessionId: Long,
        exerciseId: String,
        setType: SetType,
        weight: Float,
        reps: Int,
        rir: Int?
    ) {
        viewModelScope.launch {
            repository.addSetToExercise(
                sessionId = sessionId,
                exerciseId = exerciseId,
                setType = setType,
                weight = weight,
                reps = reps,
                rir = rir
            )
        }
    }

    fun prependWarmups(
        sessionId: Long,
        exerciseId: String,
        plans: List<WarmupSetPlan>
    ) {
        viewModelScope.launch {
            repository.prependWarmupSets(sessionId, exerciseId, plans)
        }
    }

    fun deleteSet(set: LoggedSetEntity) {
        viewModelScope.launch {
            repository.deleteSet(set.id)
        }
    }

    fun restoreSet(set: LoggedSetEntity) {
        viewModelScope.launch {
            repository.restoreSet(set)
        }
    }

    fun finishActiveSession(onFinished: (Long) -> Unit = {}) {
        val activeId = uiState.value.activeSession?.session?.id ?: return
        stopRestTimer()
        viewModelScope.launch {
            repository.completeActiveSession(activeId)
            onFinished(activeId)
        }
    }

    fun discardActiveSession(onDiscarded: () -> Unit = {}) {
        val activeId = uiState.value.activeSession?.session?.id ?: return
        stopRestTimer()
        viewModelScope.launch {
            repository.discardActiveSession(activeId)
            onDiscarded()
        }
    }

    fun reopenSession(sessionId: Long) {
        viewModelScope.launch {
            repository.reopenSession(sessionId)
        }
    }

    fun setKeepScreenAwake(enabled: Boolean) {
        feedbackController.keepScreenAwake = enabled
        keepScreenAwakeFlow.value = enabled
    }

    fun updateDashboardConfig(config: DashboardConfig) {
        feedbackController.dashboardConfigRaw = config.serialize()
        dashboardConfigFlow.value = config
    }

    fun updatePreferredUnit(unit: WeightUnit) {
        viewModelScope.launch {
            repository.updatePreferredUnit(unit)
        }
    }

    fun logBodyWeight(weightValue: Float, unit: String) {
        viewModelScope.launch {
            repository.logBodyWeight(weightValue, unit)
        }
    }

    fun logActivityMetric(metricType: String, value: Float, unit: String) {
        viewModelScope.launch {
            repository.logMeasurement(metricType, value, unit)
        }
    }

    fun exportBackupJson(onResult: (Result<String>) -> Unit) {
        viewModelScope.launch {
            onResult(runCatching { repository.exportFullBackupJson() })
        }
    }

    fun exportLoggedSetsCsv(onResult: (Result<String>) -> Unit) {
        viewModelScope.launch {
            onResult(runCatching { repository.exportLoggedSetsCsv() })
        }
    }

    fun restoreBackupJson(rawJson: String, onResult: (Result<Int>) -> Unit) {
        viewModelScope.launch {
            onResult(runCatching { repository.restoreFromBackupJson(rawJson) })
        }
    }

    fun startFresh(onDone: () -> Unit = {}) {
        stopRestTimer()
        updateDashboardConfig(DashboardConfig())
        liveTodayActivityFlow.value = null
        viewModelScope.launch {
            repository.startFresh()
            onDone()
        }
    }

    fun loadDemoData(onDone: () -> Unit = {}) {
        stopRestTimer()
        viewModelScope.launch {
            repository.loadDemoData()
            refreshDailyActivityInternal()
            onDone()
        }
    }

    fun setDefaultGymProfile(profileId: Long) {
        viewModelScope.launch {
            repository.setDefaultGymProfile(profileId)
        }
    }

    fun deleteGymProfile(profileId: Long) {
        viewModelScope.launch {
            repository.deleteGymProfile(profileId)
        }
    }

    fun updateGymProfileEquipment(profileId: Long, equipmentIds: Set<String>) {
        viewModelScope.launch {
            repository.updateGymProfileEquipment(profileId, equipmentIds)
        }
    }

    fun swapExerciseInActiveSession(
        oldExerciseId: String,
        newExerciseId: String,
        updateProgramTemplate: Boolean
    ) {
        val active = uiState.value.activeSession?.session ?: return
        viewModelScope.launch {
            repository.swapExerciseInSession(
                sessionId = active.id,
                workoutDayId = active.workoutDayId,
                oldExerciseId = oldExerciseId,
                newExerciseId = newExerciseId,
                updateProgramTemplate = updateProgramTemplate
            )
        }
    }

    fun removeExerciseFromActiveSession(
        exerciseId: String,
        alsoRemoveFromTemplate: Boolean = false,
        onRemoved: (List<LoggedSetEntity>) -> Unit = {}
    ) {
        val active = uiState.value.activeSession?.session ?: return
        viewModelScope.launch {
            val removed = repository.removeExerciseFromSession(
                sessionId = active.id,
                exerciseId = exerciseId,
                workoutDayId = active.workoutDayId,
                alsoRemoveFromTemplate = alsoRemoveFromTemplate
            )
            onRemoved(removed)
        }
    }

    fun restoreSessionSets(sets: List<LoggedSetEntity>) {
        viewModelScope.launch {
            repository.restoreSessionSets(sets)
        }
    }

    fun deferExerciseFromActiveSession(
        exerciseId: String,
        onDeferred: (ForgeRepository.DeferExerciseOutcome?) -> Unit = {}
    ) {
        val active = uiState.value.activeSession?.session ?: return
        viewModelScope.launch {
            val outcome = repository.deferExerciseFromSession(
                sessionId = active.id,
                currentWorkoutDayId = active.workoutDayId,
                exerciseId = exerciseId
            )
            onDeferred(outcome)
        }
    }

    fun undoDeferExercise(outcome: ForgeRepository.DeferExerciseOutcome) {
        viewModelScope.launch {
            outcome.insertedPrescriptionId?.let { repository.removeExerciseFromProgramDay(it) }
            if (outcome.removedSessionSets.isNotEmpty()) {
                repository.restoreSessionSets(outcome.removedSessionSets)
            }
            outcome.removedTemplatePrescription?.let { repository.restoreProgramDayExercise(it) }
        }
    }

    fun swapExerciseInProgramDay(
        workoutDayId: Long,
        oldExerciseId: String,
        newExerciseId: String
    ) {
        viewModelScope.launch {
            repository.swapExerciseInProgramDay(workoutDayId, oldExerciseId, newExerciseId)
        }
    }

    fun removeExerciseFromProgramDay(
        prescription: com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayExerciseEntity,
        onRemoved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.removeExerciseFromProgramDay(prescription.id)
            onRemoved()
        }
    }

    fun restoreProgramDayExercise(
        prescription: com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayExerciseEntity
    ) {
        viewModelScope.launch {
            repository.restoreProgramDayExercise(prescription)
        }
    }

    fun deferExerciseInProgramDay(
        prescription: com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayExerciseEntity,
        onDeferred: (ForgeRepository.DeferExerciseOutcome?) -> Unit = {}
    ) {
        viewModelScope.launch {
            val outcome = repository.deferExerciseInProgramDay(prescription)
            onDeferred(outcome)
        }
    }

    fun loadExerciseHistory(
        exerciseId: String,
        onLoaded: (List<ExerciseHistorySetRow>) -> Unit
    ) {
        viewModelScope.launch {
            onLoaded(repository.getExerciseHistory(exerciseId))
        }
    }

    fun loadMuscleWorkoutHistory(
        muscleGroup: MuscleGroup,
        onLoaded: (List<MuscleHistorySetRow>) -> Unit
    ) {
        viewModelScope.launch {
            onLoaded(repository.getMuscleWorkoutHistory(muscleGroup))
        }
    }

    fun selectActiveProgram(programId: Long) {
        viewModelScope.launch {
            repository.setActiveProgram(programId)
        }
    }

    fun saveGeneratedProgram(
        config: ProgramGenerationConfig,
        plan: GeneratedProgramPlan,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.applyOnboardingAndActivateProgram(config, plan)
            onSaved()
        }
    }

    fun saveCoachIntro(result: CoachIntroResult, onSaved: () -> Unit = {}) {
        val cleanKey = com.fourleaftime.forgeevolution.data.coach.ForgeCoachService.sanitizeApiKey(result.cloudApiKey)
        val effectiveProvider = CloudAiProvider.detectFromApiKey(cleanKey) ?: result.cloudProvider
        feedbackController.coachCloudProviderKey = effectiveProvider.name
        feedbackController.coachCloudApiKey = cleanKey
        coachCloudProviderFlow.value = effectiveProvider
        coachCloudApiKeyFlow.value = cleanKey
        viewModelScope.launch {
            repository.saveCoachIntroProfile(
                displayName = result.displayName,
                birthYear = result.birthYear,
                heightCm = result.heightCm,
                bodyWeightKg = result.bodyWeightKg,
                goalWeightKg = result.goalWeightKg,
                preferredUnit = result.preferredUnit,
                archetype = result.archetype,
                coachEngineMode = result.coachEngineMode
            )
            onSaved()
        }
    }

    fun updateCoachEngine(mode: CoachEngineMode, provider: CloudAiProvider, rawApiKey: String) {
        val cleanKey = com.fourleaftime.forgeevolution.data.coach.ForgeCoachService.sanitizeApiKey(rawApiKey)
        val effectiveProvider = CloudAiProvider.detectFromApiKey(cleanKey) ?: provider
        feedbackController.coachCloudProviderKey = effectiveProvider.name
        feedbackController.coachCloudApiKey = cleanKey
        coachCloudProviderFlow.value = effectiveProvider
        coachCloudApiKeyFlow.value = cleanKey
        viewModelScope.launch {
            repository.updateCoachEngineMode(mode)
        }
    }

    fun markCoachIntroSeen() {
        viewModelScope.launch {
            repository.markCoachIntroSeen()
        }
    }

    val coachMessages: StateFlow<List<CoachMessageEntity>> = repository
        .observeCoachMessages()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun saveCoachMessage(
        isUser: Boolean,
        text: String,
        engineBadge: String? = null
    ) {
        viewModelScope.launch {
            repository.saveCoachMessage(
                isUser = isUser,
                text = text,
                engineBadge = engineBadge
            )
        }
    }

    fun clearCoachHistory(
        range: CoachHistoryClearRange,
        onCleared: (Int) -> Unit = {}
    ) {
        viewModelScope.launch {
            val removedCount = repository.clearCoachHistory(range)
            onCleared(removedCount)
        }
    }

    fun applyCoachPlanChanges(
        changes: List<CoachPlanChange>,
        onApplied: (List<String>) -> Unit = {}
    ) {
        viewModelScope.launch {
            val applied = repository.applyCoachPlanChanges(changes)
            onApplied(applied)
        }
    }

    fun cycleMusclePriority(muscleGroup: MuscleGroup, current: MusclePriority) {
        val next = when (current) {
            MusclePriority.NORMAL -> MusclePriority.EMPHASIZE
            MusclePriority.EMPHASIZE -> MusclePriority.DEPRIORITIZE
            MusclePriority.DEPRIORITIZE -> MusclePriority.NORMAL
        }
        viewModelScope.launch {
            repository.updateMusclePriority(muscleGroup, next)
        }
    }

    fun startRestTimer(seconds: Int) {
        resumeRestTimer(remainingSeconds = seconds, totalSeconds = seconds)
    }

    private fun resumeRestTimer(remainingSeconds: Int, totalSeconds: Int) {
        restTimerJob?.cancel()
        if (remainingSeconds <= 0) {
            stopRestTimer()
            return
        }
        val deadlineMs = System.currentTimeMillis() + remainingSeconds * 1_000L
        feedbackController.saveRestTimerDeadline(deadlineMs, totalSeconds)
        restTimerFlow.value = RestTimerState(
            remainingSeconds = remainingSeconds,
            totalSeconds = totalSeconds,
            isRunning = true
        )
        val title = uiState.value.activeSession?.session?.title ?: "Active Workout"
        feedbackController.updateLockScreenRestNotification(remainingSeconds, totalSeconds, title)

        restTimerJob = viewModelScope.launch {
            while (restTimerFlow.value.remainingSeconds > 0 && restTimerFlow.value.isRunning) {
                delay(1_000L)
                val current = restTimerFlow.value
                val next = (current.remainingSeconds - 1).coerceAtLeast(0)
                restTimerFlow.value = current.copy(
                    remainingSeconds = next,
                    isRunning = next > 0
                )
                if (next > 0) {
                    val sessionTitle = uiState.value.activeSession?.session?.title ?: "Active Workout"
                    feedbackController.updateLockScreenRestNotification(next, current.totalSeconds, sessionTitle)
                } else {
                    feedbackController.playRestCompleteChimeAndVibrate()
                }
            }
        }
    }

    fun adjustRestTimer(deltaSeconds: Int) {
        val current = restTimerFlow.value
        val nextRemaining = (current.remainingSeconds + deltaSeconds).coerceAtLeast(0)
        val nextTotal = maxOf(current.totalSeconds, nextRemaining)
        if (nextRemaining == 0) {
            stopRestTimer()
        } else {
            resumeRestTimer(remainingSeconds = nextRemaining, totalSeconds = nextTotal)
        }
    }

    fun stopRestTimer() {
        restTimerJob?.cancel()
        restTimerFlow.value = RestTimerState()
        feedbackController.clearRestTimerDeadline()
        feedbackController.clearRestNotification()
    }

    override fun onCleared() {
        super.onCleared()
        com.fourleaftime.forgeevolution.data.coach.OnDeviceGeminiNanoCoach.close()
    }

    private data class CoreBundle(
        val profile: UserProfileEntity?,
        val program: ProgramEntity?,
        val allPrograms: List<ProgramEntity>,
        val days: List<WorkoutDayWithExercises>,
        val activeSession: ActiveSessionSnapshot?
    )

    private data class CatalogBundle(
        val volumes: List<MuscleVolumeStatus>,
        val recentSessions: List<SessionVolumeSummaryRow>,
        val measurements: List<BodyMeasurementEntity>,
        val gyms: List<GymProfileWithPlates>,
        val exercises: List<ExerciseWithMuscles>
    )

    private data class PrefsBundle(
        val timer: RestTimerState,
        val keepAwake: Boolean,
        val syncHub: Boolean,
        val customStride: Double?,
        val dashConfig: DashboardConfig,
        val coachCloudProvider: CloudAiProvider,
        val coachCloudApiKey: String
    )

    private data class ActivityBundle(
        val today: DailyActivitySummary,
        val recent: List<DailyActivityEntity>
    )

    class Factory(
        private val repository: ForgeRepository,
        private val feedbackController: GymFeedbackController,
        private val healthHubSource: HealthHubSource? = null,
        private val directPedometerSource: DirectPedometerSource? = null
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ForgeViewModel(
                repository = repository,
                feedbackController = feedbackController,
                healthHubSource = healthHubSource,
                directPedometerSource = directPedometerSource
            ) as T
        }
    }
}
