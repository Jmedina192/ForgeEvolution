package com.fourleaftime.forgeevolution.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fourleaftime.forgeevolution.shared.data.local.ExerciseWithMuscles
import com.fourleaftime.forgeevolution.shared.data.local.ProgramEntity
import com.fourleaftime.forgeevolution.shared.data.local.SessionVolumeSummaryRow
import com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayExerciseDetail
import com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayExerciseEntity
import com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayWithExercises
import com.fourleaftime.forgeevolution.shared.model.MuscleGroup
import com.fourleaftime.forgeevolution.ui.components.ExerciseHowToCard
import com.fourleaftime.forgeevolution.ui.components.ExerciseThumbnail
import com.fourleaftime.forgeevolution.ui.components.ForgeActionButton
import com.fourleaftime.forgeevolution.ui.components.ForgeBevelButtonShape
import com.fourleaftime.forgeevolution.ui.components.ForgePanelShape
import com.fourleaftime.forgeevolution.ui.components.ForgeProfileAvatarButton
import com.fourleaftime.forgeevolution.ui.components.RirPill
import com.fourleaftime.forgeevolution.ui.components.WorkoutCalendarCard
import com.fourleaftime.forgeevolution.ui.theme.ForgeAmber
import com.fourleaftime.forgeevolution.ui.theme.ForgeAmberContainer
import com.fourleaftime.forgeevolution.ui.theme.ForgeBorderSubtle
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorder
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorderAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorderDanger
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonSurface
import com.fourleaftime.forgeevolution.ui.theme.ForgeCardBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeIconTileBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeIconTintActive
import com.fourleaftime.forgeevolution.ui.theme.ForgeSteelBlue

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgramScreen(
    activeProgram: ProgramEntity?,
    allPrograms: List<ProgramEntity>,
    programDays: List<WorkoutDayWithExercises>,
    recentSessions: List<SessionVolumeSummaryRow> = emptyList(),
    allExercises: List<ExerciseWithMuscles> = emptyList(),
    hasCompletedOnboarding: Boolean,
    hasActiveSession: Boolean,
    activeSessionTitle: String?,
    activeSessionWorkoutDayId: Long? = null,
    onStartWorkoutDay: (Long) -> Unit,
    onStartQuickCardio: (Boolean) -> Unit = {},
    onSwapProgramExercise: (Long, String, String) -> Unit = { _, _, _ -> },
    onRemoveProgramExercise: (WorkoutDayExerciseEntity, String) -> Unit = { _, _ -> },
    onDeferProgramExercise: (WorkoutDayExerciseEntity, String) -> Unit = { _, _ -> },
    onResumeActiveSession: () -> Unit,
    onLaunchProgramWizard: () -> Unit,
    onLoadDemoData: () -> Unit = {},
    onSelectProgram: (Long) -> Unit,
    userDisplayName: String? = null,
    onOpenProfile: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var selectedDayIndex by remember(programDays) {
        mutableIntStateOf(
            programDays.indexOfFirst { !it.day.isRestDay }.coerceAtLeast(0)
        )
    }
    var swapTargetDetail by remember { mutableStateOf<WorkoutDayExerciseDetail?>(null) }
    var showCalendar by rememberSaveable { mutableStateOf(false) }
    var hiddenPrescriptionIds by remember(activeProgram?.id) { mutableStateOf<Set<Long>>(emptySet()) }
    var expandHiddenDrawer by remember { mutableStateOf(false) }
    val selectedDay = programDays.getOrNull(selectedDayIndex)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Clean Program Header (merges title + key summary into one calm block)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = activeProgram?.name ?: "Training Program",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (activeProgram != null) {
                        Text(
                            text = "${activeProgram.goal.displayName} · ${activeProgram.cycleLengthDays}-day cycle · ~${activeProgram.sessionDurationCapMinutes} min",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ForgeActionButton(
                        text = if (hasCompletedOnboarding) "Builder" else "Setup",
                        onClick = onLaunchProgramWizard,
                        leadingIcon = Icons.Rounded.AutoAwesome,
                        contentColor = ForgeAmber,
                        iconTint = ForgeAmber,
                        borderColor = ForgeButtonBorderAccent,
                        containerColor = ForgeAmberContainer,
                        shape = CircleShape,
                        horizontalPadding = 12.dp,
                        verticalPadding = 7.dp
                    )
                    if (onOpenProfile != null) {
                        ForgeProfileAvatarButton(
                            displayName = userDisplayName,
                            onClick = onOpenProfile
                        )
                    }
                }
            }
        }

        // Compact Saved Program Switcher (only shown when 2+ programs exist)
        if (allPrograms.size > 1) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(allPrograms, key = { it.id }) { prog ->
                        FilterChip(
                            selected = prog.id == activeProgram?.id,
                            onClick = { onSelectProgram(prog.id) },
                            label = { Text(prog.name, maxLines = 1) }
                        )
                    }
                }
            }
        }

        // Slim Active Session Resume Strip
        if (hasActiveSession) {
            item {
                Surface(
                    onClick = onResumeActiveSession,
                    color = ForgeAmberContainer,
                    border = BorderStroke(1.dp, ForgeAmber.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "IN PROGRESS",
                                style = MaterialTheme.typography.labelSmall,
                                color = ForgeAmber,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = activeSessionTitle ?: "Active Workout",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Resume →",
                            style = MaterialTheme.typography.labelLarge,
                            color = ForgeAmber,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Interactive Workout Schedule Calendar (collapsible after viewing)
        if (programDays.isNotEmpty()) {
            item(key = "workout_schedule_calendar") {
                if (showCalendar) {
                    WorkoutCalendarCard(
                        programDays = programDays,
                        recentSessions = recentSessions,
                        selectedDayIndex = selectedDayIndex,
                        onSelectProgramDayIndex = { idx ->
                            selectedDayIndex = idx.coerceIn(0, programDays.lastIndex)
                        },
                        onHide = { showCalendar = false }
                    )
                } else {
                    Surface(
                        onClick = { showCalendar = true },
                        color = ForgeCardBackground,
                        border = BorderStroke(1.dp, ForgeBorderSubtle),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ForgeIconTileBackground),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = null,
                                        tint = ForgeIconTintActive,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = "Schedule Calendar",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Surface(
                                color = ForgeButtonSurface,
                                border = BorderStroke(1.dp, ForgeButtonBorderAccent),
                                shape = CircleShape
                            ) {
                                Text(
                                    text = "Show",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ForgeIconTintActive,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Day Selector Strip
        if (programDays.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(programDays.size) { index ->
                        val day = programDays[index].day
                        val selected = index == selectedDayIndex
                        FilterChip(
                            selected = selected,
                            onClick = { selectedDayIndex = index },
                            label = {
                                Text(
                                    text = if (day.isRestDay) "D${day.dayOrder} Rest" else "D${day.dayOrder} ${day.name.substringBefore(" ·")}",
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ForgeAmber.copy(alpha = 0.22f),
                                selectedLabelColor = ForgeAmber
                            )
                        )
                    }
                }
            }
        }

        // Empty State when no program exists yet (e.g. after Start Fresh)
        if (programDays.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "No Active Program Yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Build a custom training split tailored to your goals and gym equipment, or load realistic demo data to explore.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onLaunchProgramWizard,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ForgeAmber)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Build Your Program", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onLoadDemoData,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = ForgeButtonSurface),
                            border = BorderStroke(1.dp, ForgeButtonBorder)
                        ) {
                            Text("Load Demo Data", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Selected Day Focus Area
        if (selectedDay != null) {
            if (selectedDay.day.isRestDay) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SelfImprovement,
                                contentDescription = null,
                                tint = ForgeSteelBlue,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = selectedDay.day.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Rest & recover. Hit your steps and sleep well for your next session.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                item {
                    val totalSets = selectedDay.exercises.sumOf { it.prescription.targetSets }
                    val isSelectedDayActive = hasActiveSession && activeSessionWorkoutDayId == selectedDay.day.id

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = selectedDay.day.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${selectedDay.exercises.size} lifts · $totalSets sets",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Button(
                            onClick = {
                                if (hasActiveSession) onResumeActiveSession()
                                else onStartWorkoutDay(selectedDay.day.id)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = ForgeBevelButtonShape,
                            colors = ButtonDefaults.buttonColors(containerColor = ForgeAmber)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    isSelectedDayActive -> "Resume ${selectedDay.day.name.substringBefore(" ·")}"
                                    hasActiveSession -> "Resume ${activeSessionTitle?.substringBefore(" ·") ?: "Active Workout"}"
                                    else -> "Launch Workout"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }

                        // Compact Quick Cardio row so Start Workout stays the clear primary action
                        if (!hasActiveSession) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Or quick cardio:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                ForgeActionButton(
                                    text = "Zone 2",
                                    onClick = { onStartQuickCardio(false) },
                                    leadingIcon = Icons.AutoMirrored.Rounded.DirectionsRun,
                                    iconTint = ForgeSteelBlue,
                                    shape = CircleShape,
                                    horizontalPadding = 10.dp,
                                    verticalPadding = 5.dp
                                )
                                ForgeActionButton(
                                    text = "HIIT",
                                    onClick = { onStartQuickCardio(true) },
                                    leadingIcon = Icons.AutoMirrored.Rounded.DirectionsRun,
                                    iconTint = ForgeAmber,
                                    shape = CircleShape,
                                    horizontalPadding = 10.dp,
                                    verticalPadding = 5.dp
                                )
                            }
                        }
                    }
                }

                // Clean Scannable Exercise Rows (tap any row to reveal how-to, Swap, Push Next, Hide, Remove)
                val sortedDetails = selectedDay.exercises.sortedBy { it.prescription.sortOrder }
                val visibleDetails = sortedDetails.filter { it.prescription.id !in hiddenPrescriptionIds }
                val hiddenDetails = sortedDetails.filter { it.prescription.id in hiddenPrescriptionIds }

                items(
                    items = visibleDetails,
                    key = { it.prescription.id }
                ) { detail ->
                    ProgramExerciseRow(
                        detail = detail,
                        onSwap = { swapTargetDetail = detail },
                        onPushNext = {
                            onDeferProgramExercise(detail.prescription, detail.exerciseWithMuscles.exercise.name)
                        },
                        onHide = { hiddenPrescriptionIds = hiddenPrescriptionIds + detail.prescription.id },
                        onRemove = {
                            onRemoveProgramExercise(detail.prescription, detail.exerciseWithMuscles.exercise.name)
                        }
                    )
                }

                if (hiddenDetails.isNotEmpty()) {
                    item(key = "program_hidden_drawer") {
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
                                            text = "Hidden (${hiddenDetails.size})",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        color = ForgeButtonSurface,
                                        border = BorderStroke(1.dp, ForgeButtonBorderAccent),
                                        shape = CircleShape
                                    ) {
                                        Text(
                                            text = if (expandHiddenDrawer) "Collapse" else "Show",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = ForgeAmber,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                AnimatedVisibility(visible = expandHiddenDrawer) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        hiddenDetails.forEach { hidden ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = hidden.exerciseWithMuscles.exercise.name,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    modifier = Modifier.weight(1f),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                ForgeActionButton(
                                                    text = "Unhide",
                                                    onClick = { hiddenPrescriptionIds = hiddenPrescriptionIds - hidden.prescription.id },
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
        }
    }

    swapTargetDetail?.let { target ->
        ExerciseSwapDialog(
            currentExercise = target.exerciseWithMuscles,
            allExercises = allExercises,
            showTemplateCheckbox = false,
            onSwap = { newId, _ ->
                onSwapProgramExercise(target.prescription.workoutDayId, target.prescription.exerciseId, newId)
                swapTargetDetail = null
            },
            onDismiss = { swapTargetDetail = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProgramExerciseRow(
    detail: WorkoutDayExerciseDetail,
    onSwap: () -> Unit,
    onPushNext: () -> Unit,
    onHide: () -> Unit,
    onRemove: () -> Unit
) {
    val exercise = detail.exerciseWithMuscles.exercise
    val p = detail.prescription
    var expanded by remember { mutableStateOf(false) }

    val primaryMuscles = remember(detail) {
        detail.exerciseWithMuscles.muscleMaps
            .sortedByDescending { it.volumeCredit }
            .take(3)
            .mapNotNull { MuscleGroup.fromKey(it.muscleGroup)?.displayName }
    }

    Card(
        onClick = { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, ForgeBorderSubtle),
        shape = ForgePanelShape
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExerciseThumbnail(
                    exercise = exercise,
                    size = 48.dp
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (exercise.movementPattern.isCardio) {
                            if (p.targetSets == 1) "${p.repRangeMin}–${p.repRangeMax} min · ${exercise.movementPattern.displayName}"
                            else "${p.targetSets} rounds × ${p.repRangeMin}–${p.repRangeMax} min · ${exercise.movementPattern.displayName}"
                        } else {
                            "${p.targetSets} × ${p.repRangeMin}–${p.repRangeMax} · ${exercise.equipmentType.displayName}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                RirPill(rir = p.targetRir, compact = true)
                Icon(
                    imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse" else "Expand details",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ExerciseHowToCard(
                        exercise = exercise,
                        muscleMaps = detail.exerciseWithMuscles.muscleMaps
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            primaryMuscles.forEach { muscleName ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = muscleName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "${p.restSeconds}s rest",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Outlined Exercise Management Actions (Swap · Push Next · Hide · Remove)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ForgeActionButton(
                            text = "Swap",
                            onClick = onSwap,
                            leadingIcon = Icons.Rounded.SwapHoriz,
                            horizontalPadding = 10.dp,
                            verticalPadding = 6.dp
                        )
                        ForgeActionButton(
                            text = "Push Next",
                            onClick = onPushNext,
                            leadingIcon = Icons.Rounded.EventRepeat,
                            contentColor = ForgeSteelBlue,
                            iconTint = ForgeSteelBlue,
                            borderColor = ForgeSteelBlue.copy(alpha = 0.55f),
                            horizontalPadding = 10.dp,
                            verticalPadding = 6.dp
                        )
                        ForgeActionButton(
                            text = "Hide",
                            onClick = onHide,
                            leadingIcon = Icons.Rounded.VisibilityOff,
                            horizontalPadding = 10.dp,
                            verticalPadding = 6.dp
                        )
                        ForgeActionButton(
                            text = "Remove",
                            onClick = onRemove,
                            leadingIcon = Icons.Rounded.DeleteOutline,
                            contentColor = MaterialTheme.colorScheme.error,
                            iconTint = MaterialTheme.colorScheme.error,
                            borderColor = ForgeButtonBorderDanger,
                            horizontalPadding = 10.dp,
                            verticalPadding = 6.dp
                        )
                    }
                }
            }
        }
    }
}
