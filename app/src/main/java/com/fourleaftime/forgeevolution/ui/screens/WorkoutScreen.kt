package com.fourleaftime.forgeevolution.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fourleaftime.forgeevolution.shared.data.local.ExerciseHistorySetRow
import com.fourleaftime.forgeevolution.shared.data.local.ExerciseWithMuscles
import com.fourleaftime.forgeevolution.shared.data.local.LoggedSetEntity
import com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayExerciseDetail
import com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayWithExercises
import com.fourleaftime.forgeevolution.shared.data.repository.ActiveSessionSnapshot
import com.fourleaftime.forgeevolution.shared.domain.engine.ProgressionEngine
import com.fourleaftime.forgeevolution.shared.domain.engine.WarmupSetPlan
import com.fourleaftime.forgeevolution.shared.model.EquipmentType
import com.fourleaftime.forgeevolution.shared.model.MovementPattern
import com.fourleaftime.forgeevolution.shared.model.MuscleGroup
import com.fourleaftime.forgeevolution.shared.model.SetType
import com.fourleaftime.forgeevolution.ui.RestTimerState
import com.fourleaftime.forgeevolution.ui.components.AnatomicalMuscleColors
import com.fourleaftime.forgeevolution.ui.components.CircularRirBadge
import com.fourleaftime.forgeevolution.ui.components.CompactEquipmentChip
import com.fourleaftime.forgeevolution.ui.components.ExerciseHowToCard
import com.fourleaftime.forgeevolution.ui.components.ForgeActionButton
import com.fourleaftime.forgeevolution.ui.components.ForgeIconActionButton
import com.fourleaftime.forgeevolution.ui.components.PlateCalculatorDialog
import com.fourleaftime.forgeevolution.ui.components.RirPill
import com.fourleaftime.forgeevolution.ui.components.SetTypeBadge
import com.fourleaftime.forgeevolution.ui.components.WarmupGeneratorDialog
import com.fourleaftime.forgeevolution.ui.components.formatWeight
import com.fourleaftime.forgeevolution.ui.theme.ForgeAmber
import com.fourleaftime.forgeevolution.ui.theme.ForgeAmberContainer
import com.fourleaftime.forgeevolution.ui.theme.ForgeBorderSubtle
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorder
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorderAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorderDanger
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonSurface
import com.fourleaftime.forgeevolution.ui.theme.ForgeEmerald
import com.fourleaftime.forgeevolution.ui.theme.ForgeEmeraldContainer
import com.fourleaftime.forgeevolution.ui.theme.ForgeIconTintActive
import com.fourleaftime.forgeevolution.ui.theme.ForgePrimaryAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeSteelBlue
import com.fourleaftime.forgeevolution.ui.theme.ForgeSurfaceHigh
import kotlin.math.abs

@Composable
fun WorkoutScreen(
    activeSession: ActiveSessionSnapshot?,
    programDays: List<WorkoutDayWithExercises>,
    allExercises: List<ExerciseWithMuscles>,
    restTimer: RestTimerState,
    onStartWorkoutDay: (Long) -> Unit,
    onUpdateSet: (LoggedSetEntity, Int?) -> Unit,
    onAddSet: (Long, String, SetType, Float, Int, Int?) -> Unit,
    onPrependWarmups: (Long, String, List<WarmupSetPlan>) -> Unit,
    onDeleteSet: (LoggedSetEntity) -> Unit,
    onSwapExercise: (String, String, Boolean) -> Unit,
    onRemoveExercise: (String, String) -> Unit = { _, _ -> },
    onDeferExercise: (String, String) -> Unit = { _, _ -> },
    onLoadExerciseHistory: (String, (List<ExerciseHistorySetRow>) -> Unit) -> Unit,
    onFinishSession: () -> Unit,
    onCancelSession: () -> Unit = {},
    onAdjustRestTimer: (Int) -> Unit,
    onStopRestTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeSession == null) {
        StartWorkoutPicker(
            programDays = programDays.filter { !it.day.isRestDay },
            onStartWorkoutDay = onStartWorkoutDay,
            modifier = modifier
        )
        return
    }

    val gym = activeSession.gymProfile
    val minIncrement = gym?.profile?.minWeightIncrement ?: 5f
    val barWeight = gym?.profile?.availableBarbellWeight ?: 45f
    val unitSymbol = gym?.profile?.unit?.symbol ?: "lb"

    var plateCalcWeight by remember { mutableStateOf<Float?>(null) }
    var warmupTarget by remember { mutableStateOf<Triple<String, String, Float>?>(null) }
    var swapTargetExerciseId by remember { mutableStateOf<String?>(null) }
    var historyTargetExerciseId by remember { mutableStateOf<String?>(null) }
    var showCancelSessionDialog by remember { mutableStateOf(false) }
    var hiddenExerciseIds by remember(activeSession.session.id) { mutableStateOf<Set<String>>(emptySet()) }
    var expandHiddenDrawer by remember { mutableStateOf(false) }

    val exerciseLookup = remember(allExercises) { allExercises.associateBy { it.exercise.id } }
    val prescriptionByExerciseId = remember(activeSession.workoutDay) {
        activeSession.workoutDay?.exercises?.associateBy { it.prescription.exerciseId }.orEmpty()
    }

    val orderedExerciseIds = remember(activeSession.workoutDay, activeSession.sets) {
        val fromSets = activeSession.sets.map { it.exerciseId }.distinct()
        val fromPlan = activeSession.workoutDay?.exercises
            ?.sortedBy { it.prescription.sortOrder }
            ?.map { it.prescription.exerciseId }
            ?.filter { it in fromSets }
            .orEmpty()
        (fromPlan + fromSets).distinct()
    }

    val completedWorkingSets = activeSession.sets.count { it.isCompleted && it.setType.countsTowardVolume }
    val totalWorkingSets = activeSession.sets.count { it.setType.countsTowardVolume }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Slim Active Session Header
        item {
            val sessionProgress by animateFloatAsState(
                targetValue = if (totalWorkingSets > 0) completedWorkingSets.toFloat() / totalWorkingSets else 0f,
                label = "sessionProgress"
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeSession.session.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$completedWorkingSets of $totalWorkingSets sets" +
                                (gym?.profile?.name?.let { " · $it" } ?: ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { showCancelSessionDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = ForgeButtonSurface),
                            border = BorderStroke(1.dp, ForgeButtonBorder),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Cancel",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        Button(
                            onClick = onFinishSession,
                            colors = ButtonDefaults.buttonColors(containerColor = ForgeEmerald),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text("Finish", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                    }
                }
                LinearProgressIndicator(
                    progress = { sessionProgress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(50)),
                    color = ForgeEmerald,
                    trackColor = ForgeSurfaceHigh
                )
            }
        }

        // Live Rest Timer Banner (animated)
        item(key = "rest_timer_banner") {
            AnimatedVisibility(
                visible = restTimer.isActive,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                val mins = restTimer.remainingSeconds / 60
                val secs = restTimer.remainingSeconds % 60
                val rawProgress = if (restTimer.totalSeconds > 0) {
                    restTimer.remainingSeconds.toFloat() / restTimer.totalSeconds.toFloat()
                } else 0f
                val animatedProgress by animateFloatAsState(
                    targetValue = rawProgress.coerceIn(0f, 1f),
                    label = "restTimerProgress"
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = ForgeAmberContainer),
                    border = BorderStroke(1.dp, ForgeAmber),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Timer, contentDescription = null, tint = ForgeAmber)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Rest  %d:%02d".format(mins, secs),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ForgeAmber
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                ForgeActionButton(
                                    text = "-15s",
                                    onClick = { onAdjustRestTimer(-15) },
                                    borderColor = ForgeButtonBorderAccent,
                                    horizontalPadding = 9.dp,
                                    verticalPadding = 5.dp
                                )
                                ForgeActionButton(
                                    text = "+30s",
                                    onClick = { onAdjustRestTimer(30) },
                                    borderColor = ForgeButtonBorderAccent,
                                    horizontalPadding = 9.dp,
                                    verticalPadding = 5.dp
                                )
                                ForgeActionButton(
                                    text = "Skip",
                                    onClick = onStopRestTimer,
                                    contentColor = ForgeAmber,
                                    borderColor = ForgeButtonBorderAccent,
                                    horizontalPadding = 9.dp,
                                    verticalPadding = 5.dp
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(50)),
                            color = ForgeAmber,
                            trackColor = ForgeSurfaceHigh
                        )
                    }
                }
            }
        }

        // Visible Exercise Cards (hidden exercises tuck cleanly into the Hidden drawer below)
        val visibleExerciseIds = orderedExerciseIds.filter { it !in hiddenExerciseIds }
        val activeHiddenIds = orderedExerciseIds.filter { it in hiddenExerciseIds }

        items(items = visibleExerciseIds, key = { it }) { exerciseId ->
            val sets = activeSession.sets.filter { it.exerciseId == exerciseId }.sortedBy { it.setOrder }
            val detail = prescriptionByExerciseId[exerciseId]
            val exerciseMeta = detail?.exerciseWithMuscles ?: exerciseLookup[exerciseId]
            val previousSets = activeSession.previousSetsByExercise[exerciseId].orEmpty()
            val exName = exerciseMeta?.exercise?.name ?: exerciseId

            ActiveExerciseCard(
                sessionId = activeSession.session.id,
                exerciseId = exerciseId,
                exerciseMeta = exerciseMeta,
                prescriptionDetail = detail,
                sets = sets,
                previousSets = previousSets,
                minIncrement = minIncrement,
                unitSymbol = unitSymbol,
                onUpdateSet = onUpdateSet,
                onAddSet = onAddSet,
                onDeleteSet = onDeleteSet,
                onOpenPlateCalc = { w -> plateCalcWeight = w },
                onOpenWarmup = { w ->
                    warmupTarget = Triple(exerciseId, exName, w)
                },
                onOpenSwap = { swapTargetExerciseId = exerciseId },
                onOpenHistory = { historyTargetExerciseId = exerciseId },
                onHideExercise = { hiddenExerciseIds = hiddenExerciseIds + exerciseId },
                onDeferExercise = { onDeferExercise(exerciseId, exName) },
                onRemoveExercise = { onRemoveExercise(exerciseId, exName) }
            )
        }

        // Hidden Exercises Drawer (unhide anytime without losing sets)
        if (activeHiddenIds.isNotEmpty()) {
            item(key = "hidden_exercises_drawer") {
                Card(
                    onClick = { expandHiddenDrawer = !expandHiddenDrawer },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VisibilityOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Hidden Exercises (${activeHiddenIds.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = if (expandHiddenDrawer) "Collapse" else "Show",
                                style = MaterialTheme.typography.labelLarge,
                                color = ForgeAmber
                            )
                        }
                        AnimatedVisibility(visible = expandHiddenDrawer) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                activeHiddenIds.forEach { hiddenId ->
                                    val hiddenName = exerciseLookup[hiddenId]?.exercise?.name ?: hiddenId
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = hiddenName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        ForgeActionButton(
                                            text = "Unhide",
                                            onClick = { hiddenExerciseIds = hiddenExerciseIds - hiddenId },
                                            leadingIcon = Icons.Rounded.Visibility,
                                            contentColor = ForgeAmber,
                                            borderColor = ForgeButtonBorderAccent,
                                            horizontalPadding = 10.dp,
                                            verticalPadding = 5.dp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    plateCalcWeight?.let { weight ->
        PlateCalculatorDialog(
            initialWeight = weight,
            gymProfile = gym,
            onDismiss = { plateCalcWeight = null }
        )
    }

    warmupTarget?.let { (exId, exName, workWeight) ->
        val exWithMuscles = exerciseLookup[exId]
        val exEntity = exWithMuscles?.exercise
        val equipType = exEntity?.equipmentType ?: EquipmentType.BARBELL
        val isBarbell = equipType == EquipmentType.BARBELL
        val pattern = exEntity?.movementPattern ?: MovementPattern.HORIZONTAL_PUSH
        val primaryMuscle = exWithMuscles?.muscleMaps
            ?.maxByOrNull { it.volumeCredit }
            ?.let { MuscleGroup.fromKey(it.muscleGroup) }

        WarmupGeneratorDialog(
            exerciseName = exName,
            workingWeight = workWeight,
            barbellWeight = barWeight,
            minIncrement = minIncrement,
            unitSymbol = unitSymbol,
            isBarbell = isBarbell,
            movementPattern = pattern,
            equipmentType = equipType,
            primaryMuscle = primaryMuscle,
            onInsertWarmups = { plans ->
                onPrependWarmups(activeSession.session.id, exId, plans)
            },
            onDismiss = { warmupTarget = null }
        )
    }

    swapTargetExerciseId?.let { oldId ->
        ExerciseSwapDialog(
            currentExercise = exerciseLookup[oldId],
            allExercises = allExercises,
            onSwap = { newId, updateTemplate ->
                onSwapExercise(oldId, newId, updateTemplate)
                swapTargetExerciseId = null
            },
            onDismiss = { swapTargetExerciseId = null }
        )
    }

    historyTargetExerciseId?.let { exId ->
        ExerciseHistoryDialog(
            exercise = exerciseLookup[exId],
            unitSymbol = unitSymbol,
            onLoadHistory = { callback -> onLoadExerciseHistory(exId, callback) },
            onDismiss = { historyTargetExerciseId = null }
        )
    }

    if (showCancelSessionDialog) {
        AlertDialog(
            onDismissRequest = { showCancelSessionDialog = false },
            title = { Text("Cancel Workout?") },
            text = {
                Text(
                    "Discard \"${activeSession.session.title}\"? Any sets logged during this session will be deleted and won't be saved to your history."
                )
            },
            dismissButton = {
                ForgeActionButton(
                    text = "Keep Training",
                    onClick = { showCancelSessionDialog = false }
                )
            },
            confirmButton = {
                ForgeActionButton(
                    text = "Discard",
                    onClick = {
                        showCancelSessionDialog = false
                        onCancelSession()
                    },
                    contentColor = MaterialTheme.colorScheme.error,
                    borderColor = ForgeButtonBorderDanger
                )
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActiveExerciseCard(
    sessionId: Long,
    exerciseId: String,
    exerciseMeta: ExerciseWithMuscles?,
    prescriptionDetail: WorkoutDayExerciseDetail?,
    sets: List<LoggedSetEntity>,
    previousSets: List<LoggedSetEntity>,
    minIncrement: Float,
    unitSymbol: String,
    onUpdateSet: (LoggedSetEntity, Int?) -> Unit,
    onAddSet: (Long, String, SetType, Float, Int, Int?) -> Unit,
    onDeleteSet: (LoggedSetEntity) -> Unit,
    onOpenPlateCalc: (Float) -> Unit,
    onOpenWarmup: (Float) -> Unit,
    onOpenSwap: () -> Unit,
    onOpenHistory: () -> Unit,
    onHideExercise: () -> Unit,
    onDeferExercise: () -> Unit,
    onRemoveExercise: () -> Unit
) {
    val p = prescriptionDetail?.prescription
    val repMin = p?.repRangeMin ?: 8
    val repMax = p?.repRangeMax ?: 12
    val targetRir = p?.targetRir ?: 2
    val restSeconds = p?.restSeconds ?: 120
    val isCardio = exerciseMeta?.exercise?.movementPattern?.isCardio == true
    val effectiveIncrement = if (isCardio) 1f else minIncrement
    val hasWarmups = remember(sets) { sets.any { it.setType == SetType.WARMUP } }
    val targetMuscles = remember(exerciseMeta) {
        exerciseMeta?.muscleMaps
            ?.sortedByDescending { it.volumeCredit }
            ?.mapNotNull { map -> MuscleGroup.fromKey(map.muscleGroup)?.let { it to map.volumeCredit } }
            .orEmpty()
    }
    var showCues by remember { mutableStateOf(false) }
    var showToolsMenu by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    val lastCompletedWorking = sets.lastOrNull { it.isCompleted && it.setType.countsTowardVolume }
    val nextUncompletedWorking = sets.firstOrNull { !it.isCompleted && it.setType.countsTowardVolume }
    val nextRecommendation = remember(lastCompletedWorking, repMin, repMax, targetRir, minIncrement) {
        lastCompletedWorking?.let { prev ->
            ProgressionEngine.suggestNextSetIntraWorkout(
                previousWeight = prev.weight,
                previousReps = prev.reps,
                previousRir = prev.rir,
                repRangeMin = repMin,
                repRangeMax = repMax,
                targetRir = targetRir,
                minWeightIncrement = minIncrement
            )
        }
    }

    // Pre-compute working set display numbers (1, 2, 3...) skipping Warm-up/Drop/etc.
    val workingNumberById = remember(sets) {
        var counter = 0
        sets.associate { set ->
            if (set.setType == SetType.NORMAL) {
                counter++
                set.id to counter
            } else {
                set.id to 0
            }
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Clean Exercise Header + Compact Equipment Chip + Single Overflow Menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showCues = !showCues },
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = exerciseMeta?.exercise?.name ?: exerciseId,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (exerciseMeta != null) {
                            CompactEquipmentChip(exercise = exerciseMeta.exercise)
                        }
                        Text(
                            text = if (isCardio) {
                                "${exerciseMeta?.exercise?.movementPattern?.displayName ?: "Cardio"} · Effort $targetRir RIR"
                            } else {
                                "$repMin–$repMax reps · $targetRir RIR"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (targetMuscles.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            targetMuscles.forEach { (muscle, credit) ->
                                val roleColor = AnatomicalMuscleColors.colorForCredit(credit)
                                Surface(
                                    color = roleColor.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, roleColor.copy(alpha = 0.50f)),
                                    shape = CircleShape
                                ) {
                                    Text(
                                        text = muscle.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (credit >= 1.0) FontWeight.SemiBold else FontWeight.Normal,
                                        color = roleColor,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                Box {
                    ForgeIconActionButton(
                        onClick = { showToolsMenu = true },
                        icon = Icons.Rounded.MoreVert,
                        contentDescription = "Exercise tools",
                        size = 36.dp,
                        iconSize = 18.dp
                    )
                    DropdownMenu(
                        expanded = showToolsMenu,
                        onDismissRequest = { showToolsMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(if (showCues) "Hide How-To" else "How-To & Form Cues") },
                            leadingIcon = { Icon(Icons.Rounded.Info, contentDescription = null) },
                            onClick = {
                                showToolsMenu = false
                                showCues = !showCues
                            }
                        )
                        if (!isCardio) {
                            DropdownMenuItem(
                                text = { Text("Generate Warm-Ups") },
                                leadingIcon = { Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null) },
                                onClick = {
                                    showToolsMenu = false
                                    onOpenWarmup(sets.firstOrNull { it.setType == SetType.NORMAL }?.weight ?: 135f)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Plate Calculator") },
                                leadingIcon = { Icon(Icons.Rounded.Calculate, contentDescription = null) },
                                onClick = {
                                    showToolsMenu = false
                                    onOpenPlateCalc(sets.firstOrNull { it.setType.countsTowardVolume }?.weight ?: 135f)
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = {
                                Text(if (previousSets.isNotEmpty()) "History (${previousSets.size})" else "Exercise History")
                            },
                            leadingIcon = { Icon(Icons.Rounded.History, contentDescription = null) },
                            onClick = {
                                showToolsMenu = false
                                onOpenHistory()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Swap Exercise") },
                            leadingIcon = { Icon(Icons.Rounded.SwapHoriz, contentDescription = null) },
                            onClick = {
                                showToolsMenu = false
                                onOpenSwap()
                            }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("Push to Next Session") },
                            leadingIcon = { Icon(Icons.Rounded.EventRepeat, contentDescription = null, tint = ForgeSteelBlue) },
                            onClick = {
                                showToolsMenu = false
                                onDeferExercise()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Hide Exercise") },
                            leadingIcon = { Icon(Icons.Rounded.VisibilityOff, contentDescription = null) },
                            onClick = {
                                showToolsMenu = false
                                onHideExercise()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Remove Exercise", color = MaterialTheme.colorScheme.error) },
                            leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                            onClick = {
                                showToolsMenu = false
                                onRemoveExercise()
                            }
                        )
                    }
                }
            }

            AnimatedVisibility(visible = showCues && exerciseMeta != null) {
                if (exerciseMeta != null) {
                    ExerciseHowToCard(
                        exercise = exerciseMeta.exercise,
                        muscleMaps = exerciseMeta.muscleMaps
                    )
                }
            }

            // Sleek Single-Line Intra-Workout Suggestion Strip (lifting only)
            if (!isCardio && nextRecommendation != null && nextUncompletedWorking != null) {
                val alreadyApplied = abs(nextUncompletedWorking.weight - nextRecommendation.recommendedWeight) < 0.05f &&
                    nextUncompletedWorking.reps == nextRecommendation.recommendedReps

                Surface(
                    color = ForgeEmeraldContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = ForgeEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Suggested: ${formatWeight(nextRecommendation.recommendedWeight)} $unitSymbol × ${nextRecommendation.recommendedReps}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ForgeEmerald,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(enabled = !alreadyApplied) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onUpdateSet(
                                        nextUncompletedWorking.copy(
                                            weight = nextRecommendation.recommendedWeight,
                                            reps = nextRecommendation.recommendedReps,
                                            rir = nextRecommendation.targetRir
                                        ),
                                        null
                                    )
                                },
                            color = if (alreadyApplied) ForgeEmerald.copy(alpha = 0.18f) else ForgeEmerald,
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (alreadyApplied) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = ForgeEmerald, modifier = Modifier.size(13.dp))
                                }
                                Text(
                                    text = if (alreadyApplied) "Applied" else "Apply",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (alreadyApplied) ForgeEmerald else Color.Black
                                )
                            }
                        }
                    }
                }
            }

            // Column headers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (isCardio) "RND" else "SET", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(34.dp))
                Text(if (isCardio) "LEVEL / SPD" else "WEIGHT ($unitSymbol)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1.1f))
                Text(if (isCardio) "MIN" else "REPS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.82f))
                Text("RIR", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(42.dp))
                Text("DONE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(38.dp))
            }

            // Logged set rows
            sets.forEach { set ->
                val workNum = workingNumberById[set.id] ?: 1
                val matchingPrev = if (set.setType == SetType.NORMAL && workNum > 0) {
                    previousSets.getOrNull(workNum - 1)
                } else null

                LoggedSetRow(
                    set = set,
                    workingSetNumber = workNum.coerceAtLeast(1),
                    previousSet = matchingPrev,
                    minIncrement = effectiveIncrement,
                    restSeconds = restSeconds,
                    onUpdateSet = onUpdateSet,
                    onDeleteSet = onDeleteSet
                )
            }

            // Action Footer: Visible Warm-Up button (for non-cardio) + Add Set / Round
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isCardio) {
                    OutlinedButton(
                        onClick = {
                            val workingWeight = sets.firstOrNull { it.setType == SetType.NORMAL }?.weight
                                ?: sets.firstOrNull()?.weight
                                ?: 0f
                            onOpenWarmup(workingWeight)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = ForgeButtonSurface
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (hasWarmups) ForgeButtonBorder else ForgeButtonBorderAccent
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = if (hasWarmups) MaterialTheme.colorScheme.onSurface else ForgeIconTintActive,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (hasWarmups) "Warm-Up Again" else "Warm-Up",
                            color = if (hasWarmups) MaterialTheme.colorScheme.onSurface else ForgeIconTintActive,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        val template = sets.lastOrNull()
                        onAddSet(
                            sessionId,
                            exerciseId,
                            SetType.NORMAL,
                            nextRecommendation?.recommendedWeight ?: template?.weight ?: if (isCardio) 5f else 95f,
                            nextRecommendation?.recommendedReps ?: template?.reps ?: repMin,
                            targetRir
                        )
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = ForgeButtonSurface
                    ),
                    border = BorderStroke(1.dp, ForgeButtonBorder),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isCardio) "Add Round" else "Add Set",
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun LoggedSetRow(
    set: LoggedSetEntity,
    workingSetNumber: Int,
    previousSet: LoggedSetEntity?,
    minIncrement: Float,
    restSeconds: Int,
    onUpdateSet: (LoggedSetEntity, Int?) -> Unit,
    onDeleteSet: (LoggedSetEntity) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val rowBg by animateColorAsState(
        targetValue = if (set.isCompleted) ForgeEmerald.copy(alpha = 0.13f) else ForgeSurfaceHigh,
        label = "setRowBg"
    )
    val isNewPr = remember(set.isCompleted, set.weight, set.reps, previousSet) {
        if (!set.isCompleted || !set.setType.countsTowardVolume || previousSet == null) {
            false
        } else {
            val currentE1rm = set.weight * (1f + set.reps / 30f)
            val prevE1rm = previousSet.weight * (1f + previousSet.reps / 30f)
            currentE1rm > prevE1rm + 0.5f
        }
    }

    Surface(
        color = rowBg,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Working set number (1, 2, 3...) OR special set badge (W, D, M, R, F)
                SetTypeBadge(
                    setType = set.setType,
                    workingSetNumber = workingSetNumber,
                    modifier = Modifier.width(34.dp),
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val types = SetType.entries
                        val nextType = types[(types.indexOf(set.setType) + 1) % types.size]
                        onUpdateSet(set.copy(setType = nextType), null)
                    }
                )

                // Weight stepper
                Row(
                    modifier = Modifier.weight(1.1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    SmallStepButton("-") {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onUpdateSet(set.copy(weight = (set.weight - minIncrement).coerceAtLeast(0f)), null)
                    }
                    Text(
                        text = formatWeight(set.weight),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 3.dp)
                    )
                    SmallStepButton("+") {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onUpdateSet(set.copy(weight = set.weight + minIncrement), null)
                    }
                }

                // Reps stepper
                Row(
                    modifier = Modifier.weight(0.82f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    SmallStepButton("-") {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onUpdateSet(set.copy(reps = (set.reps - 1).coerceAtLeast(1)), null)
                    }
                    Text(
                        text = "${set.reps}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 3.dp)
                    )
                    SmallStepButton("+") {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onUpdateSet(set.copy(reps = set.reps + 1), null)
                    }
                }

                // RIR Pill cycler (0..6)
                RirPill(
                    rir = set.rir ?: 2,
                    compact = true,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val nextRir = ((set.rir ?: 2) + 1) % 7
                        onUpdateSet(set.copy(rir = nextRir), null)
                    }
                )

                // Completion checkbox & delete option (generous gym-proof touch targets)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            val nowDone = !set.isCompleted
                            haptics.performHapticFeedback(
                                if (nowDone) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                            )
                            onUpdateSet(
                                set.copy(isCompleted = nowDone),
                                if (nowDone && set.setType.countsTowardVolume) restSeconds else null
                            )
                        },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = if (set.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = if (set.isCompleted) "Completed" else "Mark set complete",
                            tint = if (set.isCompleted) ForgeEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    if (!set.isCompleted && (set.setOrder > 1 || set.setType == SetType.WARMUP)) {
                        ForgeIconActionButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDeleteSet(set)
                            },
                            icon = Icons.Rounded.DeleteOutline,
                            contentDescription = "Remove set",
                            size = 30.dp,
                            iconSize = 16.dp,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }
            }

            // Inline Last Session Reference ("Last: 185 × 8 @ 2 RIR") + PR badge
            if (previousSet != null || isNewPr) {
                Row(
                    modifier = Modifier.padding(start = 38.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (previousSet != null) {
                        Text(
                            text = "Last: ${formatWeight(previousSet.weight)} × ${previousSet.reps}" +
                                (previousSet.rir?.let { " @ $it RIR" } ?: ""),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isNewPr) {
                        Surface(
                            color = ForgeAmber.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "PR!",
                                style = MaterialTheme.typography.labelSmall,
                                color = ForgeAmber,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ExerciseSwapDialog(
    currentExercise: ExerciseWithMuscles?,
    allExercises: List<ExerciseWithMuscles>,
    showTemplateCheckbox: Boolean = true,
    onSwap: (String, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var updateProgramTemplate by remember { mutableStateOf(true) }

    val primaryMuscleKey = currentExercise?.muscleMaps?.maxByOrNull { it.volumeCredit }?.muscleGroup
    val currentPattern = currentExercise?.exercise?.movementPattern

    val rankedCandidates = remember(currentExercise, allExercises, query) {
        allExercises
            .filter { it.exercise.id != currentExercise?.exercise?.id }
            .filter { item ->
                query.isBlank() ||
                    item.exercise.name.contains(query, ignoreCase = true) ||
                    item.exercise.equipmentType.displayName.contains(query, ignoreCase = true)
            }
            .sortedByDescending { item ->
                var score = 0
                if (primaryMuscleKey != null && item.muscleMaps.any { it.muscleGroup == primaryMuscleKey && it.volumeCredit >= 0.75 }) {
                    score += 100
                }
                if (currentPattern != null && item.exercise.movementPattern == currentPattern) {
                    score += 40
                }
                score
            }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Swap Exercise", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "Replacing: ${currentExercise?.exercise?.name ?: "Exercise"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search replacement…") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (showTemplateCheckbox) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { updateProgramTemplate = !updateProgramTemplate }
                    ) {
                        Checkbox(
                            checked = updateProgramTemplate,
                            onCheckedChange = { updateProgramTemplate = it }
                        )
                        Text(
                            text = "Also update program template permanently",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 310.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(rankedCandidates, key = { it.exercise.id }) { candidate ->
                        val isSmartMatch = primaryMuscleKey != null &&
                            candidate.muscleMaps.any { it.muscleGroup == primaryMuscleKey && it.volumeCredit >= 0.75 }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSwap(candidate.exercise.id, updateProgramTemplate) },
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                1.dp,
                                if (isSmartMatch) ForgeAmber.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = candidate.exercise.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val primaryName = candidate.muscleMaps.maxByOrNull { it.volumeCredit }
                                        ?.let { MuscleGroup.fromKey(it.muscleGroup)?.displayName }
                                        .orEmpty()
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CompactEquipmentChip(exercise = candidate.exercise)
                                        if (primaryName.isNotEmpty()) {
                                            Text(
                                                text = primaryName,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                if (isSmartMatch) {
                                    Text(
                                        text = "Best Match",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ForgeAmber,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            ForgeActionButton(text = "Cancel", onClick = onDismiss)
        }
    )
}

@Composable
private fun ExerciseHistoryDialog(
    exercise: ExerciseWithMuscles?,
    unitSymbol: String,
    onLoadHistory: ((List<ExerciseHistorySetRow>) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    var historyRows by remember { mutableStateOf<List<ExerciseHistorySetRow>?>(null) }

    LaunchedEffect(exercise?.exercise?.id) {
        onLoadHistory { rows -> historyRows = rows }
    }

    val bestE1rm = remember(historyRows) {
        historyRows.orEmpty().maxOfOrNull { row ->
            ProgressionEngine.estimateOneRepMax(row.weight, row.reps, row.rir)
        } ?: 0f
    }

    val groupedBySession = remember(historyRows) {
        historyRows.orEmpty().groupBy { it.sessionId }.values.toList()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(exercise?.exercise?.name ?: "Exercise History", style = MaterialTheme.typography.titleLarge)
                if (bestE1rm > 0f) {
                    Text(
                        text = "Best Est. 1RM: ${formatWeight(bestE1rm)} $unitSymbol",
                        style = MaterialTheme.typography.labelLarge,
                        color = ForgeAmber
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val rows = historyRows
                when {
                    rows == null -> Text("Loading history…", style = MaterialTheme.typography.bodyMedium)
                    rows.isEmpty() -> Text(
                        text = "No completed sets logged for this exercise yet. Complete a session to start tracking PRs and smart progression.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 320.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(groupedBySession) { sessionSets ->
                                val title = sessionSets.first().sessionTitle
                                Surface(
                                    color = ForgeSurfaceHigh,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(title, style = MaterialTheme.typography.labelLarge, color = ForgeSteelBlue)
                                        sessionSets.sortedBy { it.setOrder }.forEachIndexed { idx, row ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Set ${idx + 1} · ${formatWeight(row.weight)} $unitSymbol × ${row.reps}",
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                                CircularRirBadge(rir = row.rir ?: 2, size = 22.dp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            ForgeActionButton(text = "Close", onClick = onDismiss)
        }
    )
}

@Composable
private fun SmallStepButton(symbol: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .width(30.dp)
            .heightIn(min = 38.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        color = ForgeButtonSurface,
        border = BorderStroke(1.dp, ForgeButtonBorder),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = symbol,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun StartWorkoutPicker(
    programDays: List<WorkoutDayWithExercises>,
    onStartWorkoutDay: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "LIVE LOGGER",
                    style = MaterialTheme.typography.labelMedium,
                    color = ForgeAmber,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Start a Workout",
                    style = MaterialTheme.typography.headlineLarge
                )
                Text(
                    text = "Select any session from your active program. Forge pre-loads weights using your last logged sets and RIR progression rules.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(items = programDays, key = { it.day.id }) { dayWithEx ->
            Card(
                onClick = { onStartWorkoutDay(dayWithEx.day.id) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = ForgeAmberContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = ForgeAmber)
                            }
                        }
                        Column {
                            Text(
                                text = "Day ${dayWithEx.day.dayOrder} · ${dayWithEx.day.name}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${dayWithEx.exercises.size} exercises · ${dayWithEx.exercises.sumOf { it.prescription.targetSets }} sets",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Start", tint = ForgeAmber)
                }
            }
        }
    }
}
