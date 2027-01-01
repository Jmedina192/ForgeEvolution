package com.fourleaftime.forgeevolution.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fourleaftime.forgeevolution.shared.data.local.ExerciseHistorySetRow
import com.fourleaftime.forgeevolution.shared.data.local.LoggedSetEntity
import com.fourleaftime.forgeevolution.shared.data.local.MuscleHistorySetRow
import com.fourleaftime.forgeevolution.shared.data.local.ProgramEntity
import com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayExerciseEntity
import com.fourleaftime.forgeevolution.shared.domain.engine.CoachActionType
import com.fourleaftime.forgeevolution.shared.domain.engine.CoachContextSnapshot
import com.fourleaftime.forgeevolution.shared.domain.engine.CoachSuggestedAction
import com.fourleaftime.forgeevolution.shared.domain.engine.MuscleVolumeCalculator
import com.fourleaftime.forgeevolution.shared.domain.engine.ProgramGenerationConfig
import com.fourleaftime.forgeevolution.shared.domain.engine.WarmupSetPlan
import com.fourleaftime.forgeevolution.shared.model.CoachEngineMode
import com.fourleaftime.forgeevolution.shared.model.ExperienceLevel
import com.fourleaftime.forgeevolution.shared.model.MuscleGroup
import com.fourleaftime.forgeevolution.shared.model.MusclePriority
import com.fourleaftime.forgeevolution.shared.model.ProgressionScheme
import com.fourleaftime.forgeevolution.shared.model.RirCycling
import com.fourleaftime.forgeevolution.shared.model.SetType
import com.fourleaftime.forgeevolution.shared.model.TrainingArchetype
import com.fourleaftime.forgeevolution.shared.model.TrainingGoal
import com.fourleaftime.forgeevolution.shared.model.WeightUnit
import com.fourleaftime.forgeevolution.ui.components.CoachEnginePickerDialog
import com.fourleaftime.forgeevolution.ui.components.CoachIntroScreen
import com.fourleaftime.forgeevolution.ui.components.ForgeCoachChatDialog
import com.fourleaftime.forgeevolution.ui.screens.DashboardScreen
import com.fourleaftime.forgeevolution.ui.screens.LevelsScreen
import com.fourleaftime.forgeevolution.ui.screens.OnboardingWizardScreen
import com.fourleaftime.forgeevolution.ui.screens.ProfileScreen
import com.fourleaftime.forgeevolution.ui.screens.ProgramScreen
import com.fourleaftime.forgeevolution.ui.screens.WorkoutScreen
import com.fourleaftime.forgeevolution.ui.theme.AppThemeMode
import com.fourleaftime.forgeevolution.ui.theme.ForgeAmber
import com.fourleaftime.forgeevolution.ui.theme.ForgeAmberContainer
import com.fourleaftime.forgeevolution.ui.theme.ForgeBorderSubtle
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorderAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeCardBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeCyanAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeEvolutionTheme
import com.fourleaftime.forgeevolution.ui.theme.ForgeObsidian
import com.fourleaftime.forgeevolution.ui.theme.ForgeOnPrimary
import com.fourleaftime.forgeevolution.ui.theme.ForgePrimaryAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeTextSecondary
import kotlinx.coroutines.launch
import java.time.LocalTime

enum class ForgeTab(val label: String, val icon: ImageVector) {
    DASHBOARD("Today", Icons.Rounded.Today),
    WORKOUT("Train", Icons.Rounded.FitnessCenter),
    LEVELS("Progress", Icons.Rounded.Insights),
    PROFILE("Profile", Icons.Rounded.Person)
}

@Composable
fun ForgeEvolutionApp(
    viewModel: ForgeViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val coachMessages by viewModel.coachMessages.collectAsStateWithLifecycle()
    val appThemeMode by viewModel.appThemeMode.collectAsStateWithLifecycle()
    var currentTab by rememberSaveable { mutableStateOf(ForgeTab.DASHBOARD) }
    var showWizard by rememberSaveable { mutableStateOf(false) }
    var showCoachIntroManually by rememberSaveable { mutableStateOf(false) }
    var dismissedFirstLaunchIntro by rememberSaveable { mutableStateOf(false) }
    var showCoachChat by rememberSaveable { mutableStateOf(false) }
    var showCoachEnginePicker by rememberSaveable { mutableStateOf(false) }
    var pendingWizardArchetype by remember { mutableStateOf<TrainingArchetype?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val shouldAutoShowCoachIntro = uiState.isLoaded &&
        !dismissedFirstLaunchIntro &&
        uiState.userProfile != null &&
        !uiState.userProfile!!.hasSeenCoachIntro &&
        !uiState.userProfile!!.hasCompletedOnboarding

    if ((showCoachIntroManually || shouldAutoShowCoachIntro) && uiState.isLoaded) {
        CoachIntroScreen(
            initialProfile = uiState.userProfile,
            initialCloudProvider = uiState.coachCloudProvider,
            initialCloudApiKey = uiState.coachCloudApiKey,
            onSkip = {
                dismissedFirstLaunchIntro = true
                showCoachIntroManually = false
                viewModel.markCoachIntroSeen()
            },
            onFinishToDashboard = { result ->
                dismissedFirstLaunchIntro = true
                showCoachIntroManually = false
                viewModel.saveCoachIntro(result) {
                    currentTab = ForgeTab.DASHBOARD
                    scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(
                            message = "Coach configured for ${result.archetype.displayName}",
                            duration = SnackbarDuration.Short
                        )
                    }
                }
            },
            onFinishToProgramBuilder = { result ->
                dismissedFirstLaunchIntro = true
                showCoachIntroManually = false
                pendingWizardArchetype = result.archetype
                viewModel.saveCoachIntro(result) {
                    showWizard = true
                }
            }
        )
        return
    }

    if (showWizard && uiState.isLoaded) {
        val initialConfig = remember(uiState.userProfile, uiState.weeklyMuscleVolumes, uiState.gymProfiles, pendingWizardArchetype) {
            val profile = uiState.userProfile
            val defaultGym = uiState.gymProfiles.firstOrNull { it.profile.isDefault }?.profile
            val savedEquipmentIds = defaultGym?.equipmentItemsCsv
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.toSet()
                .orEmpty()
            val archetype = pendingWizardArchetype ?: profile?.trainingArchetype ?: TrainingArchetype.BODYBUILDER
            val baseConfig = ProgramGenerationConfig(
                displayName = profile?.displayName ?: "Forge Athlete",
                sex = profile?.sex ?: com.fourleaftime.forgeevolution.shared.model.BiologicalSex.UNSPECIFIED,
                birthYear = profile?.birthYear ?: 1995,
                birthMonth = profile?.birthMonth ?: 6,
                birthDay = profile?.birthDay ?: 15,
                heightCm = profile?.heightCm ?: 178f,
                bodyWeightKg = profile?.bodyWeightKg ?: 84f,
                goalWeightKg = profile?.goalWeightKg,
                bodyFatBracket = profile?.bodyFatBracket ?: "18-23%",
                trainingArchetype = archetype,
                experienceLevel = profile?.experienceLevel ?: ExperienceLevel.INTERMEDIATE,
                cardioExperience = profile?.cardioExperience ?: com.fourleaftime.forgeevolution.shared.model.CardioExperience.BEGINNER,
                preferredUnit = profile?.preferredUnit ?: WeightUnit.LB,
                selectedEquipmentIds = savedEquipmentIds.ifEmpty {
                    com.fourleaftime.forgeevolution.shared.domain.engine.GymPreset.COMMERCIAL.defaultEquipmentIds()
                },
                canDo5PullUps = profile?.canDo5PullUps ?: true,
                canDo10PullUps = profile?.canDo10PullUps ?: false,
                canDo10Dips = profile?.canDo10Dips ?: true,
                canDo15PushUps = profile?.canDo15PushUps ?: true,
                canBarbellBench = profile?.canBarbellBench ?: true,
                canBarbellSquat = profile?.canBarbellSquat ?: true,
                canBarbellOhp = profile?.canBarbellOhp ?: true,
                musclePriorities = uiState.weeklyMuscleVolumes.associate { it.muscleGroup to it.priority }
                    .ifEmpty { MuscleGroup.entries.associateWith { MusclePriority.NORMAL } }
            )
            if (pendingWizardArchetype != null) baseConfig.withArchetypeDefaults(archetype) else baseConfig
        }
        OnboardingWizardScreen(
            initialConfig = initialConfig,
            exerciseCatalog = uiState.exercises,
            skipAlreadyAnsweredBasics = uiState.userProfile?.hasSeenCoachIntro == true,
            coachEngineMode = uiState.userProfile?.coachEngineMode ?: CoachEngineMode.OFFLINE_SMART,
            cloudProvider = uiState.coachCloudProvider,
            cloudApiKey = uiState.coachCloudApiKey,
            onEditCoachStats = {
                showWizard = false
                showCoachIntroManually = true
            },
            onOpenCoachEnginePicker = { showCoachEnginePicker = true },
            onClose = {
                pendingWizardArchetype = null
                showWizard = false
            },
            onSaveAndActivate = { config, plan ->
                pendingWizardArchetype = null
                viewModel.saveGeneratedProgram(config, plan) {
                    showWizard = false
                    currentTab = ForgeTab.DASHBOARD
                }
            }
        )
        if (showCoachEnginePicker) {
            CoachEnginePickerDialog(
                currentMode = uiState.userProfile?.coachEngineMode ?: CoachEngineMode.OFFLINE_SMART,
                currentCloudProvider = uiState.coachCloudProvider,
                currentCloudApiKey = uiState.coachCloudApiKey,
                onSave = { mode, provider, key ->
                    viewModel.updateCoachEngine(mode, provider, key)
                    scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(
                            message = "AI Coach switched to ${mode.shortBadge}",
                            duration = SnackbarDuration.Short
                        )
                    }
                },
                onDismiss = { showCoachEnginePicker = false }
            )
        }
        return
    }

    val latestWeightDisplay = remember(uiState.bodyMeasurements) {
        uiState.bodyMeasurements
            .filter { it.metricType.equals("WEIGHT", ignoreCase = true) }
            .maxByOrNull { it.timestampEpoch }
            ?.value
    }
    val nextTrainingDay = remember(uiState.programDays) {
        uiState.programDays.firstOrNull { !it.day.isRestDay } ?: uiState.programDays.firstOrNull()
    }
    val coachSnapshot = remember(
        uiState.userProfile,
        uiState.activeProgram,
        nextTrainingDay,
        uiState.activeSession,
        uiState.weeklyMuscleVolumes,
        uiState.recentSessions,
        latestWeightDisplay,
        uiState.programDays,
        uiState.exercises
    ) {
        CoachContextSnapshot(
            userProfile = uiState.userProfile,
            activeProgram = uiState.activeProgram,
            nextWorkoutDay = nextTrainingDay,
            hasActiveSession = uiState.activeSession != null,
            activeSessionTitle = uiState.activeSession?.session?.title,
            weeklyVolumes = uiState.weeklyMuscleVolumes,
            recentCompletedSessions = uiState.recentSessions.size,
            latestWeightDisplay = latestWeightDisplay,
            hourOfDay = LocalTime.now().hour,
            programDays = uiState.programDays,
            exerciseCatalog = uiState.exercises
        )
    }

    val handleCoachAction: (CoachSuggestedAction) -> Unit = { action ->
        when (action.type) {
            CoachActionType.OPEN_COACH_CHAT -> showCoachChat = true
            CoachActionType.START_NEXT_WORKOUT -> {
                val targetDayId = action.workoutDayId ?: nextTrainingDay?.day?.id
                if (targetDayId != null) {
                    viewModel.startWorkoutDay(targetDayId) { currentTab = ForgeTab.WORKOUT }
                } else {
                    showWizard = true
                }
            }
            CoachActionType.RESUME_WORKOUT -> currentTab = ForgeTab.WORKOUT
            CoachActionType.OPEN_BODY_MAP -> currentTab = ForgeTab.LEVELS
            CoachActionType.OPEN_PROGRAM_BUILDER -> showWizard = true
            CoachActionType.OPEN_COACH_INTRO -> showCoachIntroManually = true
            CoachActionType.OPEN_ENGINE_PICKER -> showCoachEnginePicker = true
        }
    }

    ForgeEvolutionScaffold(
        uiState = uiState,
        currentTab = currentTab,
        snackbarHostState = snackbarHostState,
        onSelectTab = { currentTab = it },
        onLaunchProgramWizard = { showWizard = true },
        onSelectProgram = { progId -> viewModel.selectActiveProgram(progId) },
        onStartWorkoutDay = { dayId ->
            viewModel.startWorkoutDay(dayId) {
                currentTab = ForgeTab.WORKOUT
            }
        },
        onStartQuickCardio = { isIntervals ->
            viewModel.startQuickCardio(isIntervals) {
                currentTab = ForgeTab.WORKOUT
            }
        },
        onUpdateSet = { set, restSec -> viewModel.updateSet(set, restSec) },
        onAddSet = { sessionId, exId, type, weight, reps, rir ->
            viewModel.addSet(sessionId, exId, type, weight, reps, rir)
        },
        onPrependWarmups = { sessionId, exId, plans ->
            viewModel.prependWarmups(sessionId, exId, plans)
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(
                    message = "Added ${plans.size} warm-up sets at the top",
                    duration = SnackbarDuration.Short
                )
            }
        },
        onDeleteSet = { deletedSet ->
            viewModel.deleteSet(deletedSet)
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                val res = snackbarHostState.showSnackbar(
                    message = "Set removed",
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Short
                )
                if (res == SnackbarResult.ActionPerformed) {
                    viewModel.restoreSet(deletedSet)
                }
            }
        },
        onSwapExercise = { oldId, newId, updateTemplate ->
            viewModel.swapExerciseInActiveSession(oldId, newId, updateTemplate)
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar("Exercise swapped", duration = SnackbarDuration.Short)
            }
        },
        onRemoveExerciseFromSession = { exId, exName ->
            viewModel.removeExerciseFromActiveSession(exId) { removedSets ->
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    val res = snackbarHostState.showSnackbar(
                        message = "Removed $exName",
                        actionLabel = "Undo",
                        duration = SnackbarDuration.Long
                    )
                    if (res == SnackbarResult.ActionPerformed) {
                        viewModel.restoreSessionSets(removedSets)
                    }
                }
            }
        },
        onDeferExerciseFromSession = { exId, exName ->
            viewModel.deferExerciseFromActiveSession(exId) { outcome ->
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    if (outcome == null) {
                        snackbarHostState.showSnackbar(
                            message = "No other training day found in program to push to",
                            duration = SnackbarDuration.Short
                        )
                    } else {
                        val res = snackbarHostState.showSnackbar(
                            message = "Pushed $exName → ${outcome.targetDayName}",
                            actionLabel = "Undo",
                            duration = SnackbarDuration.Long
                        )
                        if (res == SnackbarResult.ActionPerformed) {
                            viewModel.undoDeferExercise(outcome)
                        }
                    }
                }
            }
        },
        onSwapProgramExercise = { dayId, oldId, newId ->
            viewModel.swapExerciseInProgramDay(dayId, oldId, newId)
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar("Swapped exercise in program", duration = SnackbarDuration.Short)
            }
        },
        onRemoveProgramExercise = { prescription, exName ->
            viewModel.removeExerciseFromProgramDay(prescription) {
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    val res = snackbarHostState.showSnackbar(
                        message = "Removed $exName from day",
                        actionLabel = "Undo",
                        duration = SnackbarDuration.Long
                    )
                    if (res == SnackbarResult.ActionPerformed) {
                        viewModel.restoreProgramDayExercise(prescription)
                    }
                }
            }
        },
        onDeferProgramExercise = { prescription, exName ->
            viewModel.deferExerciseInProgramDay(prescription) { outcome ->
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    if (outcome == null) {
                        snackbarHostState.showSnackbar(
                            message = "No other training day available in this program",
                            duration = SnackbarDuration.Short
                        )
                    } else {
                        val res = snackbarHostState.showSnackbar(
                            message = "Moved $exName → ${outcome.targetDayName}",
                            actionLabel = "Undo",
                            duration = SnackbarDuration.Long
                        )
                        if (res == SnackbarResult.ActionPerformed) {
                            viewModel.undoDeferExercise(outcome)
                        }
                    }
                }
            }
        },
        onLoadExerciseHistory = { exId, callback ->
            viewModel.loadExerciseHistory(exId, callback)
        },
        onLoadMuscleHistory = { muscle, callback ->
            viewModel.loadMuscleWorkoutHistory(muscle, callback)
        },
        onFinishSession = {
            viewModel.finishActiveSession { finishedId ->
                currentTab = ForgeTab.LEVELS
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    val res = snackbarHostState.showSnackbar(
                        message = "Workout saved to local log",
                        actionLabel = "Undo",
                        duration = SnackbarDuration.Long
                    )
                    if (res == SnackbarResult.ActionPerformed) {
                        viewModel.reopenSession(finishedId)
                        currentTab = ForgeTab.WORKOUT
                    }
                }
            }
        },
        onCancelSession = {
            viewModel.discardActiveSession {
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = "Workout cancelled",
                        duration = SnackbarDuration.Short
                    )
                }
            }
        },
        onAdjustRestTimer = { delta -> viewModel.adjustRestTimer(delta) },
        onStopRestTimer = { viewModel.stopRestTimer() },
        onCycleMusclePriority = { muscle, priority ->
            viewModel.cycleMusclePriority(muscle, priority)
        },
        onLogBodyWeight = { value, unit ->
            viewModel.logBodyWeight(value, unit)
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(
                    message = "Logged weigh-in: $value $unit",
                    duration = SnackbarDuration.Short
                )
            }
        },
        onLogActivityMetric = { metricKey, value, unit, displayLabel ->
            viewModel.logActivityMetric(metricKey, value, unit)
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(
                    message = "Logged $displayLabel",
                    duration = SnackbarDuration.Short
                )
            }
        },
        onSelectDefaultGym = { gymId -> viewModel.setDefaultGymProfile(gymId) },
        onDeleteGymProfile = { gymId -> viewModel.deleteGymProfile(gymId) },
        onUpdateGymEquipment = { gymId, ids -> viewModel.updateGymProfileEquipment(gymId, ids) },
        onToggleKeepScreenAwake = { enabled -> viewModel.setKeepScreenAwake(enabled) },
        appThemeMode = appThemeMode,
        onSelectAppThemeMode = { mode -> viewModel.setAppThemeMode(mode) },
        onToggleSyncWithHealthConnect = { enabled -> viewModel.setSyncWithHealthConnect(enabled) },
        onUpdateCustomStrideMeters = { meters -> viewModel.setCustomStrideMeters(meters) },
        onRefreshActivity = { viewModel.refreshDailyActivity() },
        onUpdatePreferredUnit = { unit -> viewModel.updatePreferredUnit(unit) },
        onUpdateDashboardConfig = { cfg -> viewModel.updateDashboardConfig(cfg) },
        onExportBackupJson = { onReady -> viewModel.exportBackupJson(onReady) },
        onExportCsv = { onReady -> viewModel.exportLoggedSetsCsv(onReady) },
        onRestoreBackupJson = { raw, onDone -> viewModel.restoreBackupJson(raw, onDone) },
        onLoadDemoData = {
            viewModel.loadDemoData {
                currentTab = ForgeTab.DASHBOARD
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = "Demo data loaded",
                        duration = SnackbarDuration.Short
                    )
                }
            }
        },
        onStartFresh = {
            viewModel.startFresh {
                dismissedFirstLaunchIntro = false
                currentTab = ForgeTab.DASHBOARD
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = "All data deleted — starting fresh",
                        duration = SnackbarDuration.Short
                    )
                }
            }
        },
        coachSnapshot = coachSnapshot,
        onCoachAction = handleCoachAction,
        onOpenCoachChat = { showCoachChat = true },
        onOpenCoachIntro = { showCoachIntroManually = true },
        onOpenCoachEnginePicker = { showCoachEnginePicker = true },
        onShowMessage = { msg ->
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
            }
        }
    )

    if (showCoachChat && uiState.isLoaded) {
        ForgeCoachChatDialog(
            snapshot = coachSnapshot,
            engineMode = uiState.userProfile?.coachEngineMode ?: CoachEngineMode.OFFLINE_SMART,
            cloudProvider = uiState.coachCloudProvider,
            cloudApiKey = uiState.coachCloudApiKey,
            persistedMessages = coachMessages,
            onSaveMessage = { isUser, text, badge ->
                viewModel.saveCoachMessage(isUser = isUser, text = text, engineBadge = badge)
            },
            onClearHistory = { range, onCleared ->
                viewModel.clearCoachHistory(range) { removed ->
                    onCleared(removed)
                    scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        val msg = if (removed == 0) {
                            "No messages found in ${range.displayName.lowercase()}"
                        } else {
                            "Deleted $removed message${if (removed == 1) "" else "s"} (${range.displayName})"
                        }
                        snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
                    }
                }
            },
            onApplyPlanChanges = { changes, onApplied ->
                viewModel.applyCoachPlanChanges(changes) { applied ->
                    onApplied(applied)
                    scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        val msg = if (applied.size == 1) {
                            "Updated plan: ${applied.first()}"
                        } else if (applied.isNotEmpty()) {
                            "Applied ${applied.size} updates to your workout plan"
                        } else {
                            "No matching program items found to update"
                        }
                        snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
                    }
                }
            },
            onAction = handleCoachAction,
            onOpenEnginePicker = { showCoachEnginePicker = true },
            onOpenIntro = { showCoachIntroManually = true },
            onDismiss = { showCoachChat = false }
        )
    }

    if (showCoachEnginePicker && uiState.isLoaded) {
        CoachEnginePickerDialog(
            currentMode = uiState.userProfile?.coachEngineMode ?: CoachEngineMode.OFFLINE_SMART,
            currentCloudProvider = uiState.coachCloudProvider,
            currentCloudApiKey = uiState.coachCloudApiKey,
            onSave = { mode, provider, key ->
                viewModel.updateCoachEngine(mode, provider, key)
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    val label = if (mode == CoachEngineMode.CLOUD_GEMINI) {
                        "In-App Cloud AI (${provider.shortName})"
                    } else {
                        mode.displayName
                    }
                    snackbarHostState.showSnackbar(
                        message = "AI Coach switched to $label",
                        duration = SnackbarDuration.Short
                    )
                }
            },
            onDismiss = { showCoachEnginePicker = false }
        )
    }
}

@Composable
fun ForgeEvolutionScaffold(
    uiState: ForgeUiState,
    currentTab: ForgeTab,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onSelectTab: (ForgeTab) -> Unit,
    onLaunchProgramWizard: () -> Unit,
    onSelectProgram: (Long) -> Unit,
    onStartWorkoutDay: (Long) -> Unit,
    onStartQuickCardio: (Boolean) -> Unit,
    onUpdateSet: (LoggedSetEntity, Int?) -> Unit,
    onAddSet: (Long, String, SetType, Float, Int, Int?) -> Unit,
    onPrependWarmups: (Long, String, List<WarmupSetPlan>) -> Unit,
    onDeleteSet: (LoggedSetEntity) -> Unit,
    onSwapExercise: (String, String, Boolean) -> Unit,
    onRemoveExerciseFromSession: (String, String) -> Unit,
    onDeferExerciseFromSession: (String, String) -> Unit,
    onSwapProgramExercise: (Long, String, String) -> Unit,
    onRemoveProgramExercise: (WorkoutDayExerciseEntity, String) -> Unit,
    onDeferProgramExercise: (WorkoutDayExerciseEntity, String) -> Unit,
    onLoadExerciseHistory: (String, (List<ExerciseHistorySetRow>) -> Unit) -> Unit,
    onLoadMuscleHistory: (MuscleGroup, (List<MuscleHistorySetRow>) -> Unit) -> Unit = { _, _ -> },
    onFinishSession: () -> Unit,
    onCancelSession: () -> Unit = {},
    onAdjustRestTimer: (Int) -> Unit,
    onStopRestTimer: () -> Unit,
    onCycleMusclePriority: (MuscleGroup, MusclePriority) -> Unit,
    onLogBodyWeight: (Float, String) -> Unit,
    onLogActivityMetric: (String, Float, String, String) -> Unit,
    onSelectDefaultGym: (Long) -> Unit,
    onDeleteGymProfile: (Long) -> Unit,
    onUpdateGymEquipment: (Long, Set<String>) -> Unit = { _, _ -> },
    onToggleKeepScreenAwake: (Boolean) -> Unit,
    appThemeMode: AppThemeMode = AppThemeMode.SYSTEM,
    onSelectAppThemeMode: (AppThemeMode) -> Unit = {},
    onToggleSyncWithHealthConnect: (Boolean) -> Unit,
    onUpdateCustomStrideMeters: (Double?) -> Unit,
    onRefreshActivity: () -> Unit,
    onUpdatePreferredUnit: (WeightUnit) -> Unit,
    onUpdateDashboardConfig: (DashboardConfig) -> Unit,
    onExportBackupJson: ((Result<String>) -> Unit) -> Unit,
    onExportCsv: ((Result<String>) -> Unit) -> Unit,
    onRestoreBackupJson: (String, (Result<Int>) -> Unit) -> Unit,
    onLoadDemoData: () -> Unit = {},
    onStartFresh: () -> Unit = {},
    coachSnapshot: CoachContextSnapshot? = null,
    onCoachAction: (CoachSuggestedAction) -> Unit = {},
    onOpenCoachChat: () -> Unit = {},
    onOpenCoachIntro: () -> Unit = {},
    onOpenCoachEnginePicker: () -> Unit = {},
    onShowMessage: (String) -> Unit
) {
    val unitSymbol = uiState.userProfile?.preferredUnit?.symbol ?: "lb"
    var previousMainTab by rememberSaveable { mutableStateOf(ForgeTab.DASHBOARD) }
    val selectTabTracked: (ForgeTab) -> Unit = { target ->
        if (target != ForgeTab.PROFILE && currentTab != ForgeTab.PROFILE) {
            previousMainTab = currentTab
        } else if (target == ForgeTab.PROFILE && currentTab != ForgeTab.PROFILE) {
            previousMainTab = currentTab
        }
        onSelectTab(target)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (currentTab != ForgeTab.PROFILE) {
                // Original 3-Tab Floating Midnight Glass Pill (Today · Train · Progress)
                // paired with a glowing Emerald-to-Cyan AI Coach Orb — zero overlap, perfect symmetry
                val orbGradient = Brush.linearGradient(listOf(ForgePrimaryAccent, ForgeCyanAccent))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = ForgeCardBackground.copy(alpha = 0.96f),
                        border = BorderStroke(1.dp, ForgeBorderSubtle),
                        shape = RoundedCornerShape(28.dp),
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(62.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 6.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ForgeDockItem(
                                tab = ForgeTab.DASHBOARD,
                                selected = currentTab == ForgeTab.DASHBOARD,
                                showLiveDot = false,
                                onClick = { selectTabTracked(ForgeTab.DASHBOARD) },
                                modifier = Modifier.weight(1f)
                            )
                            ForgeDockItem(
                                tab = ForgeTab.WORKOUT,
                                selected = currentTab == ForgeTab.WORKOUT,
                                showLiveDot = uiState.activeSession != null,
                                onClick = { selectTabTracked(ForgeTab.WORKOUT) },
                                modifier = Modifier.weight(1f)
                            )
                            ForgeDockItem(
                                tab = ForgeTab.LEVELS,
                                selected = currentTab == ForgeTab.LEVELS,
                                showLiveDot = false,
                                onClick = { selectTabTracked(ForgeTab.LEVELS) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Glowing Emerald-to-Cyan AI Coach Orb (always 1 tap away from any screen)
                    Surface(
                        onClick = onOpenCoachChat,
                        shape = CircleShape,
                        color = Color.Transparent,
                        border = BorderStroke(1.5.dp, ForgeCyanAccent.copy(alpha = 0.85f)),
                        shadowElevation = 12.dp,
                        modifier = Modifier.size(60.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(orbGradient, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "Open Forge AI Coach",
                                tint = ForgeOnPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (!uiState.isLoaded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = ForgeAmber)
            }
        } else {
            val contentModifier = Modifier.padding(innerPadding)
            when (currentTab) {
                ForgeTab.DASHBOARD -> DashboardScreen(
                    config = uiState.dashboardConfig,
                    userProfile = uiState.userProfile,
                    activeProgram = uiState.activeProgram,
                    allPrograms = uiState.allPrograms,
                    programDays = uiState.programDays,
                    weeklyVolumes = uiState.weeklyMuscleVolumes,
                    recentSessions = uiState.recentSessions,
                    bodyMeasurements = uiState.bodyMeasurements,
                    todayActivity = uiState.todayActivity,
                    recentDailyActivity = uiState.recentDailyActivity,
                    hasActiveSession = uiState.activeSession != null,
                    activeSessionTitle = uiState.activeSession?.session?.title,
                    activeSessionWorkoutDayId = uiState.activeSession?.session?.workoutDayId,
                    unitSymbol = unitSymbol,
                    onUpdateConfig = onUpdateDashboardConfig,
                    onLogActivityMetric = onLogActivityMetric,
                    onStartWorkoutDay = onStartWorkoutDay,
                    onResumeActiveSession = { onSelectTab(ForgeTab.WORKOUT) },
                    onSelectProgram = onSelectProgram,
                    onLaunchProgramWizard = onLaunchProgramWizard,
                    onOpenLevels = { selectTabTracked(ForgeTab.LEVELS) },
                    onOpenLibrary = { selectTabTracked(ForgeTab.PROFILE) },
                    coachSnapshot = coachSnapshot,
                    onCoachAction = onCoachAction,
                    onOpenCoachChat = onOpenCoachChat,
                    onOpenCoachEnginePicker = onOpenCoachEnginePicker,
                    modifier = contentModifier
                )

                ForgeTab.WORKOUT -> if (uiState.activeSession == null) {
                    ProgramScreen(
                        activeProgram = uiState.activeProgram,
                        allPrograms = uiState.allPrograms,
                        programDays = uiState.programDays,
                        recentSessions = uiState.recentSessions,
                        allExercises = uiState.exercises,
                        hasCompletedOnboarding = uiState.userProfile?.hasCompletedOnboarding ?: false,
                        hasActiveSession = false,
                        activeSessionTitle = null,
                        activeSessionWorkoutDayId = null,
                        onStartWorkoutDay = onStartWorkoutDay,
                        onStartQuickCardio = onStartQuickCardio,
                        onSwapProgramExercise = onSwapProgramExercise,
                        onRemoveProgramExercise = onRemoveProgramExercise,
                        onDeferProgramExercise = onDeferProgramExercise,
                        onResumeActiveSession = {},
                        onLaunchProgramWizard = onLaunchProgramWizard,
                        onLoadDemoData = onLoadDemoData,
                        onSelectProgram = onSelectProgram,
                        userDisplayName = uiState.userProfile?.displayName,
                        onOpenProfile = { selectTabTracked(ForgeTab.PROFILE) },
                        modifier = contentModifier
                    )
                } else {
                    WorkoutScreen(
                        activeSession = uiState.activeSession,
                        programDays = uiState.programDays,
                        allExercises = uiState.exercises,
                        restTimer = uiState.restTimer,
                        onStartWorkoutDay = onStartWorkoutDay,
                        onUpdateSet = onUpdateSet,
                        onAddSet = onAddSet,
                        onPrependWarmups = onPrependWarmups,
                        onDeleteSet = onDeleteSet,
                        onSwapExercise = onSwapExercise,
                        onRemoveExercise = onRemoveExerciseFromSession,
                        onDeferExercise = onDeferExerciseFromSession,
                        onLoadExerciseHistory = onLoadExerciseHistory,
                        onFinishSession = onFinishSession,
                        onCancelSession = onCancelSession,
                        onAdjustRestTimer = onAdjustRestTimer,
                        onStopRestTimer = onStopRestTimer,
                        modifier = contentModifier
                    )
                }

                ForgeTab.LEVELS -> LevelsScreen(
                    weeklyVolumes = uiState.weeklyMuscleVolumes,
                    recentSessions = uiState.recentSessions,
                    bodyMeasurements = uiState.bodyMeasurements,
                    userProfile = uiState.userProfile,
                    todayActivity = uiState.todayActivity,
                    recentDailyActivity = uiState.recentDailyActivity,
                    unitSymbol = unitSymbol,
                    onCycleMusclePriority = onCycleMusclePriority,
                    onLoadMuscleHistory = onLoadMuscleHistory,
                    onLogBodyWeight = onLogBodyWeight,
                    onLogActivityMetric = onLogActivityMetric,
                    onStartFirstWorkout = { selectTabTracked(ForgeTab.WORKOUT) },
                    userDisplayName = uiState.userProfile?.displayName,
                    onOpenProfile = { selectTabTracked(ForgeTab.PROFILE) },
                    modifier = contentModifier
                )

                ForgeTab.PROFILE -> ProfileScreen(
                    userProfile = uiState.userProfile,
                    gymProfiles = uiState.gymProfiles,
                    exercises = uiState.exercises,
                    keepScreenAwake = uiState.keepScreenAwake,
                    syncWithHealthConnect = uiState.syncWithHealthConnect,
                    customStrideMeters = uiState.customStrideMeters,
                    activeActivitySourceLabel = uiState.todayActivity.sourceLabel,
                    onToggleKeepScreenAwake = onToggleKeepScreenAwake,
                    appThemeMode = appThemeMode,
                    onSelectAppThemeMode = onSelectAppThemeMode,
                    onToggleSyncWithHealthConnect = onToggleSyncWithHealthConnect,
                    onUpdateCustomStrideMeters = onUpdateCustomStrideMeters,
                    onRefreshActivity = onRefreshActivity,
                    onUpdatePreferredUnit = onUpdatePreferredUnit,
                    onSelectDefaultGym = onSelectDefaultGym,
                    onDeleteGymProfile = onDeleteGymProfile,
                    onUpdateGymEquipment = onUpdateGymEquipment,
                    onLaunchProgramWizard = onLaunchProgramWizard,
                    onExportBackupJson = onExportBackupJson,
                    onExportCsv = onExportCsv,
                    onRestoreBackupJson = onRestoreBackupJson,
                    onLoadDemoData = onLoadDemoData,
                    onStartFresh = onStartFresh,
                    onOpenCoachIntro = onOpenCoachIntro,
                    onOpenCoachEnginePicker = onOpenCoachEnginePicker,
                    onShowMessage = onShowMessage,
                    onBack = { onSelectTab(previousMainTab) },
                    modifier = contentModifier
                )
            }
        }
    }
}

@Composable
private fun ForgeDockItem(
    tab: ForgeTab,
    selected: Boolean,
    showLiveDot: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) ForgeAmberContainer else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, ForgeButtonBorderAccent) else null,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .padding(horizontal = 3.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Box {
                Icon(
                    imageVector = tab.icon,
                    contentDescription = tab.label,
                    tint = if (selected) ForgePrimaryAccent else ForgeTextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                if (showLiveDot) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(ForgeCyanAccent)
                    )
                }
            }
            Text(
                text = tab.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) ForgePrimaryAccent else ForgeTextSecondary,
                maxLines = 1
            )
        }
    }
}

@Preview(showSystemUi = true, name = "Levels Body Map Preview")
@Composable
private fun ForgeLevelsPreview() {
    val sampleVolumes = MuscleVolumeCalculator.evaluateWeeklyVolume(
        volumeByMuscleKey = mapOf(
            MuscleGroup.CHEST.name to 12.0,
            MuscleGroup.QUADS.name to 14.0,
            MuscleGroup.LATS.name to 9.5,
            MuscleGroup.UPPER_BACK.name to 11.0,
            MuscleGroup.SIDE_DELTS.name to 12.0,
            MuscleGroup.TRICEPS.name to 10.0,
            MuscleGroup.HAMSTRINGS.name to 7.0,
            MuscleGroup.BICEPS.name to 4.0
        ),
        prioritiesByMuscleKey = emptyMap(),
        experienceLevel = ExperienceLevel.INTERMEDIATE
    )
    ForgeEvolutionTheme {
        ForgeEvolutionScaffold(
            uiState = ForgeUiState(
                isLoaded = true,
                activeProgram = ProgramEntity(
                    id = 1,
                    name = "Forge Upper / Lower",
                    goal = TrainingGoal.HYPERTROPHY,
                    progressionScheme = ProgressionScheme.STATIC,
                    rirCycling = RirCycling.VARIED,
                    isActive = true
                ),
                weeklyMuscleVolumes = sampleVolumes
            ),
            currentTab = ForgeTab.LEVELS,
            onSelectTab = {},
            onLaunchProgramWizard = {},
            onSelectProgram = {},
            onStartWorkoutDay = {},
            onStartQuickCardio = {},
            onUpdateSet = { _, _ -> },
            onAddSet = { _, _, _, _, _, _ -> },
            onPrependWarmups = { _, _, _ -> },
            onDeleteSet = {},
            onSwapExercise = { _, _, _ -> },
            onRemoveExerciseFromSession = { _, _ -> },
            onDeferExerciseFromSession = { _, _ -> },
            onSwapProgramExercise = { _, _, _ -> },
            onRemoveProgramExercise = { _, _ -> },
            onDeferProgramExercise = { _, _ -> },
            onLoadExerciseHistory = { _, _ -> },
            onFinishSession = {},
            onAdjustRestTimer = {},
            onStopRestTimer = {},
            onCycleMusclePriority = { _, _ -> },
            onLogBodyWeight = { _, _ -> },
            onLogActivityMetric = { _, _, _, _ -> },
            onSelectDefaultGym = {},
            onDeleteGymProfile = {},
            onToggleKeepScreenAwake = {},
            onToggleSyncWithHealthConnect = {},
            onUpdateCustomStrideMeters = {},
            onRefreshActivity = {},
            onUpdatePreferredUnit = {},
            onUpdateDashboardConfig = {},
            onExportBackupJson = {},
            onExportCsv = {},
            onRestoreBackupJson = { _, _ -> },
            onShowMessage = {}
        )
    }
}
