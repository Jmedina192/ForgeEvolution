package com.fourleaftime.forgeevolution.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fourleaftime.forgeevolution.data.sensors.ActivitySourceType
import com.fourleaftime.forgeevolution.data.sensors.DailyActivitySummary
import com.fourleaftime.forgeevolution.data.sensors.localTodayDateIso
import com.fourleaftime.forgeevolution.shared.data.local.BodyMeasurementEntity
import com.fourleaftime.forgeevolution.shared.data.local.DailyActivityEntity
import com.fourleaftime.forgeevolution.shared.data.local.ProgramEntity
import com.fourleaftime.forgeevolution.shared.data.local.SessionVolumeSummaryRow
import com.fourleaftime.forgeevolution.shared.data.local.UserProfileEntity
import com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayWithExercises
import com.fourleaftime.forgeevolution.shared.domain.engine.CoachActionType
import com.fourleaftime.forgeevolution.shared.domain.engine.CoachContextSnapshot
import com.fourleaftime.forgeevolution.shared.domain.engine.CoachSuggestedAction
import com.fourleaftime.forgeevolution.shared.domain.engine.ForgeCoachEngine
import com.fourleaftime.forgeevolution.shared.domain.engine.MuscleVolumeStatus
import com.fourleaftime.forgeevolution.shared.model.MusclePriority
import com.fourleaftime.forgeevolution.shared.model.WeightUnit
import com.fourleaftime.forgeevolution.ui.DashboardConfig
import com.fourleaftime.forgeevolution.ui.WeeklyTrackerMetric
import com.fourleaftime.forgeevolution.ui.WeeklyTrackerSlot
import com.fourleaftime.forgeevolution.ui.components.CoachAvatarBadge
import com.fourleaftime.forgeevolution.ui.components.ForgeActionButton
import com.fourleaftime.forgeevolution.ui.components.ForgeAnvilMark
import com.fourleaftime.forgeevolution.ui.components.ForgeIconActionButton
import com.fourleaftime.forgeevolution.ui.components.ForgePanelShape
import com.fourleaftime.forgeevolution.ui.components.ForgeProfileAvatarButton
import com.fourleaftime.forgeevolution.ui.components.formatSets
import com.fourleaftime.forgeevolution.ui.components.formatWeight
import com.fourleaftime.forgeevolution.ui.theme.AccentElectricEmerald
import com.fourleaftime.forgeevolution.ui.theme.AccentGlacialCyan
import com.fourleaftime.forgeevolution.ui.theme.AccentMintGlow
import com.fourleaftime.forgeevolution.ui.theme.ForgeAmber
import com.fourleaftime.forgeevolution.ui.theme.AccentElectricEmerald
import com.fourleaftime.forgeevolution.ui.theme.AccentGlacialCyan
import com.fourleaftime.forgeevolution.ui.theme.AccentMintGlow
import com.fourleaftime.forgeevolution.ui.theme.ForgeAmberContainer
import com.fourleaftime.forgeevolution.ui.theme.ForgeBorderSubtle
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorder
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorderAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorderCyan
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonSurface
import com.fourleaftime.forgeevolution.ui.theme.ForgeCardBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeCyanAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeEmerald
import com.fourleaftime.forgeevolution.ui.theme.ForgeHeroCoachTop
import com.fourleaftime.forgeevolution.ui.theme.ForgeHeroMomentumTop
import com.fourleaftime.forgeevolution.ui.theme.ForgeHeroSessionTop
import com.fourleaftime.forgeevolution.ui.theme.ForgeIconTileBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeObsidian
import com.fourleaftime.forgeevolution.ui.theme.ForgeOnPrimary
import com.fourleaftime.forgeevolution.ui.theme.ForgePrimaryAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeSteelBlue
import com.fourleaftime.forgeevolution.ui.theme.ForgeSteelContainer
import com.fourleaftime.forgeevolution.ui.theme.ForgeTelemetryNumberLarge
import com.fourleaftime.forgeevolution.ui.theme.ForgeTelemetryNumberMedium
import com.fourleaftime.forgeevolution.ui.theme.ForgeTextPrimary
import com.fourleaftime.forgeevolution.ui.theme.ForgeTextSecondary
import com.fourleaftime.forgeevolution.ui.theme.volumeZoneColor
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

private data class ResolvedTrackerSlot(
    val slotIndex: Int,
    val metric: WeeklyTrackerMetric,
    val current: Float,
    val target: Float,
    val formattedCurrent: String,
    val formattedLeft: String,
    val formattedTarget: String,
    val accentColor: Color
)

/**
 * Original "Today" Kinetic Hub — completely distinct from grid/ring fitness trackers.
 * Features:
 *  1. Personal header with Forge mark + Top-Right Profile Avatar
 *  2. Interactive 7-day horizontal training week strip (Mon–Sun)
 *  3. Swipeable 3-card Hero Deck (Today's Session · AI Coach Brief · Weekly Momentum)
 *  4. Horizontal Quick Pulse strip (Weight · Steps · Focus Muscles)
 *  5. Calm Recent Activity feed
 */
@Composable
fun DashboardScreen(
    config: DashboardConfig,
    userProfile: UserProfileEntity?,
    activeProgram: ProgramEntity?,
    allPrograms: List<ProgramEntity>,
    programDays: List<WorkoutDayWithExercises>,
    weeklyVolumes: List<MuscleVolumeStatus>,
    recentSessions: List<SessionVolumeSummaryRow>,
    bodyMeasurements: List<BodyMeasurementEntity>,
    todayActivity: DailyActivitySummary = DailyActivitySummary(
        dateIso = localTodayDateIso(),
        steps = 0L,
        distanceMeters = 0.0,
        source = ActivitySourceType.OFF,
        sourceLabel = "Off",
        lastUpdatedEpochMs = 0L
    ),
    recentDailyActivity: List<DailyActivityEntity> = emptyList(),
    hasActiveSession: Boolean,
    activeSessionTitle: String?,
    activeSessionWorkoutDayId: Long?,
    unitSymbol: String,
    onUpdateConfig: (DashboardConfig) -> Unit,
    onLogActivityMetric: (String, Float, String, String) -> Unit = { _, _, _, _ -> },
    onStartWorkoutDay: (Long) -> Unit,
    onResumeActiveSession: () -> Unit,
    onSelectProgram: (Long) -> Unit,
    onLaunchProgramWizard: () -> Unit,
    onOpenLevels: () -> Unit,
    onOpenLibrary: () -> Unit,
    coachSnapshot: CoachContextSnapshot? = null,
    onCoachAction: (CoachSuggestedAction) -> Unit = {},
    onOpenCoachChat: () -> Unit = {},
    onOpenCoachEnginePicker: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var showEditTrackerDialog by remember { mutableStateOf(false) }
    var quickLogTargetMetric by remember { mutableStateOf<WeeklyTrackerMetric?>(null) }

    val nowMs = remember(recentSessions, bodyMeasurements) { System.currentTimeMillis() }
    val dayMs = 86_400_000L
    val weekCutoff = nowMs - 7L * dayMs
    val today = remember { LocalDate.now() }
    val zone = remember { ZoneId.systemDefault() }

    // Build Mon..Sun week strip
    val weekDates = remember(today) {
        val monday = today.with(DayOfWeek.MONDAY)
        (0..6).map { monday.plusDays(it.toLong()) }
    }
    val completedDates = remember(recentSessions) {
        recentSessions.mapNotNull { row ->
            runCatching {
                Instant.ofEpochMilli(row.endTimeEpoch ?: row.startTimeEpoch)
                    .atZone(zone)
                    .toLocalDate()
            }.getOrNull()
        }.toSet()
    }

    var selectedDayIndex by remember(programDays) {
        val firstTraining = programDays.indexOfFirst { !it.day.isRestDay }.coerceAtLeast(0)
        mutableIntStateOf(firstTraining)
    }
    var selectedWeekDate by remember { mutableStateOf(today) }

    // Resolve Weekly Momentum 3 slots
    val trainingDays = remember(programDays) { programDays.filter { !it.day.isRestDay } }
    val autoTargetSets = remember(trainingDays) {
        trainingDays.sumOf { d -> d.exercises.sumOf { it.prescription.targetSets } }.coerceAtLeast(12).toFloat()
    }
    val autoTargetMuscles = remember(weeklyVolumes) {
        weeklyVolumes.count { it.optimalMinSets > 0.0 }.coerceAtLeast(8).toFloat()
    }
    val autoTargetExercises = remember(trainingDays) {
        trainingDays.flatMap { it.exercises }.map { it.prescription.exerciseId }.distinct().size.coerceAtLeast(6).toFloat()
    }
    val autoTargetWorkouts = remember(trainingDays) { trainingDays.size.coerceAtLeast(3).toFloat() }

    val completedSets = remember(weeklyVolumes) { weeklyVolumes.sumOf { it.completedSets }.toFloat() }
    val completedMuscles = remember(weeklyVolumes) { weeklyVolumes.count { it.completedSets >= 0.5 }.toFloat() }
    val completedExercises = remember(recentSessions) {
        val weekSets = recentSessions.filter { (it.endTimeEpoch ?: it.startTimeEpoch) >= weekCutoff }.sumOf { it.completedSets }
        (weekSets / 3f).coerceAtMost(autoTargetExercises)
    }
    val completedWorkouts = remember(recentSessions) {
        recentSessions.count { (it.endTimeEpoch ?: it.startTimeEpoch) >= weekCutoff }.toFloat()
    }
    val completedTonnageK = remember(recentSessions) {
        (recentSessions.filter { (it.endTimeEpoch ?: it.startTimeEpoch) >= weekCutoff }
            .sumOf { it.totalTonnage } / 1000.0).toFloat()
    }
    val weekMeasurements = remember(bodyMeasurements, weekCutoff) {
        bodyMeasurements.filter { it.timestampEpoch >= weekCutoff }
    }
    val weightEntries = remember(bodyMeasurements) {
        bodyMeasurements.filter { it.metricType.equals("WEIGHT", ignoreCase = true) }.sortedBy { it.timestampEpoch }
    }
    val weighInsThisWeek = remember(weightEntries, weekCutoff) {
        weightEntries.count { it.timestampEpoch >= weekCutoff }
    }
    val useMetricDistance = userProfile?.preferredUnit == WeightUnit.KG
    val recent7DailyActivity = remember(recentDailyActivity) { recentDailyActivity.take(7) }
    val sensorWeekSteps = remember(recent7DailyActivity, todayActivity) {
        val todayIso = todayActivity.dateIso
        val pastSteps = recent7DailyActivity.filter { it.dateIso != todayIso }.sumOf { it.mergedSteps }
        val todayStored = recent7DailyActivity.firstOrNull { it.dateIso == todayIso }?.mergedSteps ?: 0L
        pastSteps + maxOf(todayStored, todayActivity.steps)
    }
    val sensorWeekDistanceUnits = remember(recent7DailyActivity, todayActivity, useMetricDistance) {
        val todayIso = todayActivity.dateIso
        val pastMeters = recent7DailyActivity.filter { it.dateIso != todayIso }.sumOf { it.mergedDistanceMeters }
        val todayStored = recent7DailyActivity.firstOrNull { it.dateIso == todayIso }?.mergedDistanceMeters ?: 0.0
        val totalMeters = pastMeters + maxOf(todayStored, todayActivity.distanceMeters)
        if (useMetricDistance) (totalMeters / 1000.0).toFloat() else (totalMeters / 1609.344).toFloat()
    }

    val slots = remember(
        config.weeklySlots,
        completedSets, completedMuscles, completedExercises, completedWorkouts, completedTonnageK,
        autoTargetSets, autoTargetMuscles, autoTargetExercises, autoTargetWorkouts,
        weekMeasurements, weighInsThisWeek, unitSymbol, sensorWeekSteps, sensorWeekDistanceUnits
    ) {
        val rawSlots = if (config.weeklySlots.size == 3) config.weeklySlots else DashboardConfig.defaultWeeklySlots()
        rawSlots.mapIndexed { idx, slot ->
            resolveWeeklySlot(
                slotIndex = idx,
                slot = slot,
                completedSets = completedSets,
                autoTargetSets = autoTargetSets,
                completedMuscles = completedMuscles,
                autoTargetMuscles = autoTargetMuscles,
                completedExercises = completedExercises,
                autoTargetExercises = autoTargetExercises,
                completedWorkouts = completedWorkouts,
                autoTargetWorkouts = autoTargetWorkouts,
                completedTonnageK = completedTonnageK,
                weighInsThisWeek = weighInsThisWeek,
                weekMeasurements = weekMeasurements,
                sensorWeekSteps = sensorWeekSteps,
                sensorWeekDistanceUnits = sensorWeekDistanceUnits,
                unitSymbol = unitSymbol
            )
        }
    }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 3 })
    val heroTabLabels = listOf("Session", "AI Coach", "Momentum")

    val focusMuscles = remember(weeklyVolumes) {
        weeklyVolumes.sortedWith(
            compareByDescending<MuscleVolumeStatus> { it.priority == MusclePriority.EMPHASIZE }
                .thenByDescending { it.completedSets }
        ).take(4)
    }

    val firstName = userProfile?.displayName?.trim()?.substringBefore(" ")?.takeIf { it.isNotBlank() }
    val timeGreeting = remember {
        when (LocalTime.now().hour) {
            in 5..11 -> "Good morning"
            in 12..17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Clean Top Header + Top-Right Profile Avatar
        item(key = "today_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ForgeAnvilMark(modifier = Modifier.size(36.dp))
                    Column {
                        Text(
                            text = if (firstName != null) "$timeGreeting, $firstName" else timeGreeting,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = (userProfile?.trainingArchetype?.displayName ?: "Forge Evolution").uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = ForgeCyanAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                ForgeProfileAvatarButton(
                    displayName = userProfile?.displayName,
                    onClick = onOpenLibrary
                )
            }
        }

        // Active Session Live Banner
        if (hasActiveSession) {
            item(key = "active_session_live_pill") {
                Surface(
                    onClick = onResumeActiveSession,
                    color = ForgeAmberContainer,
                    border = BorderStroke(1.2.dp, ForgePrimaryAccent),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(ForgePrimaryAccent)
                            )
                            Column {
                                Text(
                                    text = "LIVE SESSION",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ForgePrimaryAccent
                                )
                                Text(
                                    text = activeSessionTitle ?: "Active Workout",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Text(
                            text = "Resume →",
                            style = MaterialTheme.typography.labelLarge,
                            color = ForgePrimaryAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 2. Interactive 7-Day Horizontal Week Strip (Mon – Sun)
        item(key = "week_strip") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                weekDates.forEachIndexed { idx, date ->
                    val isToday = date == today
                    val isSelected = date == selectedWeekDate
                    val isDone = date in completedDates
                    val plannedDay = programDays.getOrNull(idx % programDays.size.coerceAtLeast(1))
                    val isRest = plannedDay?.day?.isRestDay == true

                    val borderBrush = when {
                        isSelected -> Brush.linearGradient(listOf(ForgePrimaryAccent, ForgeCyanAccent))
                        isToday -> Brush.linearGradient(listOf(ForgePrimaryAccent.copy(alpha = 0.6f), ForgePrimaryAccent.copy(alpha = 0.6f)))
                        else -> Brush.linearGradient(listOf(ForgeBorderSubtle, ForgeBorderSubtle))
                    }

                    Surface(
                        onClick = {
                            selectedWeekDate = date
                            if (programDays.isNotEmpty()) {
                                selectedDayIndex = idx % programDays.size
                            }
                        },
                        color = if (isSelected) ForgeAmberContainer else ForgeCardBackground,
                        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderBrush),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 9.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH).take(2).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) ForgePrimaryAccent else ForgeTextSecondary
                            )
                            Text(
                                text = date.dayOfMonth.toString(),
                                style = ForgeTelemetryNumberMedium,
                                color = if (isSelected || isToday) ForgeTextPrimary else ForgeTextSecondary
                            )
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isDone -> ForgePrimaryAccent
                                            !isRest && programDays.isNotEmpty() -> ForgeCyanAccent.copy(alpha = 0.75f)
                                            else -> ForgeBorderSubtle
                                        }
                                    )
                            )
                        }
                    }
                }
            }
        }

        // 3. Swipeable 3-Card Hero Deck (Session · AI Coach · Momentum)
        item(key = "swipeable_hero_deck") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Sleek top pill selector synced with HorizontalPager
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    heroTabLabels.forEachIndexed { index, label ->
                        val active = pagerState.currentPage == index
                        Surface(
                            onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                            color = if (active) ForgeAmberContainer else Color.Transparent,
                            border = BorderStroke(
                                1.dp,
                                if (active) ForgeButtonBorderAccent else ForgeBorderSubtle
                            ),
                            shape = CircleShape
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) ForgePrimaryAccent else ForgeTextSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    pageSpacing = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    when (page) {
                        0 -> TodaySessionHeroCard(
                            activeProgram = activeProgram,
                            allPrograms = allPrograms,
                            programDays = programDays,
                            selectedDayIndex = selectedDayIndex,
                            onSelectDayIndex = { selectedDayIndex = it },
                            hasActiveSession = hasActiveSession,
                            activeSessionTitle = activeSessionTitle,
                            activeSessionWorkoutDayId = activeSessionWorkoutDayId,
                            onStartWorkoutDay = onStartWorkoutDay,
                            onResumeActiveSession = onResumeActiveSession,
                            onSelectProgram = onSelectProgram,
                            onLaunchProgramWizard = onLaunchProgramWizard
                        )

                        1 -> TodayCoachBriefHeroCard(
                            coachSnapshot = coachSnapshot,
                            onOpenCoachChat = onOpenCoachChat,
                            onLaunchProgramWizard = onLaunchProgramWizard,
                            onCoachAction = onCoachAction
                        )

                        else -> TodayMomentumHeroCard(
                            slots = slots,
                            onEditSlots = { showEditTrackerDialog = true },
                            onTapSlot = { resolved ->
                                when {
                                    resolved.metric.isQuickLoggable -> quickLogTargetMetric = resolved.metric
                                    resolved.metric == WeeklyTrackerMetric.WEIGH_INS -> onOpenLevels()
                                    else -> showEditTrackerDialog = true
                                }
                            }
                        )
                    }
                }

                // Minimal glowing page indicator dots
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                ) {
                    repeat(3) { idx ->
                        val active = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .height(5.dp)
                                .width(if (active) 22.dp else 6.dp)
                                .clip(CircleShape)
                                .background(if (active) ForgePrimaryAccent else ForgeBorderSubtle)
                        )
                    }
                }
            }
        }

        // 4. Quick Pulse Horizontal Strip (Weight · Steps · Top Focus Muscles)
        item(key = "quick_pulse_strip") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "QUICK PULSE",
                    style = MaterialTheme.typography.labelSmall,
                    color = ForgeTextSecondary
                )
                val latestWeight = weightEntries.lastOrNull()
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    item(key = "pulse_weight") {
                        QuickPulseChip(
                            label = "SCALE WEIGHT",
                            value = latestWeight?.let { "${formatWeight(it.value)} ${it.unit}" } ?: "-- $unitSymbol",
                            accentColor = ForgePrimaryAccent,
                            onClick = onOpenLevels
                        )
                    }
                    item(key = "pulse_steps") {
                        val todaySteps = maxOf(todayActivity.steps, 0L)
                        QuickPulseChip(
                            label = "STEPS TODAY",
                            value = if (todaySteps > 0L) "%,d".format(todaySteps) else "+ Log",
                            accentColor = ForgeCyanAccent,
                            onClick = { quickLogTargetMetric = WeeklyTrackerMetric.STEPS }
                        )
                    }
                    items(focusMuscles, key = { "pulse_${it.muscleGroup.name}" }) { muscle ->
                        QuickPulseChip(
                            label = muscle.muscleGroup.displayName.uppercase(),
                            value = if (muscle.completedSets > 0.0) formatSets(muscle.completedSets) else "0 sets",
                            accentColor = volumeZoneColor(muscle.zone),
                            onClick = onOpenLevels
                        )
                    }
                }
            }
        }

        // 5. Calm Recent Activity Feed
        item(key = "recent_activity_section") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RECENT SESSIONS",
                        style = MaterialTheme.typography.labelSmall,
                        color = ForgeTextSecondary
                    )
                    if (recentSessions.isNotEmpty()) {
                        Text(
                            text = "View Progress →",
                            style = MaterialTheme.typography.labelMedium,
                            color = ForgeCyanAccent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable(onClick = onOpenLevels)
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }

                if (recentSessions.isEmpty()) {
                    Surface(
                        color = ForgeCardBackground,
                        border = BorderStroke(1.dp, ForgeBorderSubtle),
                        shape = ForgePanelShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ForgeIconTileBackground),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FitnessCenter,
                                    contentDescription = null,
                                    tint = ForgePrimaryAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Ready for your first logged session",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Start a workout above or tap the glowing AI Coach orb anytime.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForgeTextSecondary
                                )
                            }
                        }
                    }
                } else {
                    recentSessions.take(2).forEach { session ->
                        val dateLabel = remember(session.startTimeEpoch) {
                            runCatching {
                                Instant.ofEpochMilli(session.endTimeEpoch ?: session.startTimeEpoch)
                                    .atZone(zone)
                                    .format(DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()))
                            }.getOrDefault("")
                        }
                        Surface(
                            onClick = onOpenLevels,
                            color = ForgeCardBackground,
                            border = BorderStroke(1.dp, ForgeBorderSubtle),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = session.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$dateLabel · ${session.completedSets} working sets",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ForgeTextSecondary
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${formatTonnageCompact(session.totalTonnage.toFloat())} $unitSymbol",
                                        style = ForgeTelemetryNumberMedium,
                                        color = ForgePrimaryAccent
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = ForgeTextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditTrackerDialog) {
        EditWeeklyTrackerDialog(
            config = config,
            onUpdateConfig = onUpdateConfig,
            onDismiss = { showEditTrackerDialog = false }
        )
    }

    quickLogTargetMetric?.let { metric ->
        QuickLogMetricDialog(
            metric = metric,
            onSave = { amount ->
                val storageKey = metric.metricStorageKey
                if (storageKey != null) {
                    val label = "${formatMetricNumber(amount, metric.isInteger)} ${metric.unitLabel}"
                    onLogActivityMetric(storageKey, amount, metric.unitLabel, label)
                }
                quickLogTargetMetric = null
            },
            onDismiss = { quickLogTargetMetric = null }
        )
    }
}

@Composable
private fun TodaySessionHeroCard(
    activeProgram: ProgramEntity?,
    allPrograms: List<ProgramEntity>,
    programDays: List<WorkoutDayWithExercises>,
    selectedDayIndex: Int,
    onSelectDayIndex: (Int) -> Unit,
    hasActiveSession: Boolean,
    activeSessionTitle: String?,
    activeSessionWorkoutDayId: Long?,
    onStartWorkoutDay: (Long) -> Unit,
    onResumeActiveSession: () -> Unit,
    onSelectProgram: (Long) -> Unit,
    onLaunchProgramWizard: () -> Unit
) {
    var showLifts by remember { mutableStateOf(false) }
    val selectedDay = programDays.getOrNull(selectedDayIndex.coerceIn(0, (programDays.size - 1).coerceAtLeast(0)))
    val heroGradient = Brush.verticalGradient(
        colors = listOf(ForgeHeroSessionTop, ForgeCardBackground)
    )

    Surface(
        color = Color.Transparent,
        border = BorderStroke(1.dp, ForgeButtonBorderAccent.copy(alpha = 0.65f)),
        shape = ForgePanelShape,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(heroGradient)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TODAY'S SESSION",
                        style = MaterialTheme.typography.labelSmall,
                        color = ForgePrimaryAccent
                    )
                    Text(
                        text = selectedDay?.day?.name ?: activeProgram?.name ?: "Build Your Split",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (activeProgram != null) {
                        Text(
                            text = activeProgram.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = ForgeTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                ForgeActionButton(
                    text = "Builder",
                    onClick = onLaunchProgramWizard,
                    leadingIcon = Icons.Rounded.AutoAwesome,
                    contentColor = ForgeCyanAccent,
                    iconTint = ForgeCyanAccent,
                    borderColor = ForgeButtonBorderCyan,
                    containerColor = ForgeSteelContainer,
                    shape = CircleShape,
                    horizontalPadding = 11.dp,
                    verticalPadding = 6.dp
                )
            }

            if (allPrograms.size > 1) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(allPrograms, key = { it.id }) { prog ->
                        FilterChip(
                            selected = prog.id == activeProgram?.id,
                            onClick = { onSelectProgram(prog.id) },
                            label = { Text(prog.name, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ForgeAmberContainer,
                                selectedLabelColor = ForgePrimaryAccent
                            )
                        )
                    }
                }
            }

            if (programDays.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(programDays.size) { index ->
                        val day = programDays[index].day
                        val isSel = index == selectedDayIndex
                        Surface(
                            onClick = { onSelectDayIndex(index) },
                            color = if (isSel) ForgeAmberContainer else ForgeIconTileBackground,
                            border = BorderStroke(
                                1.dp,
                                if (isSel) ForgePrimaryAccent else ForgeBorderSubtle
                            ),
                            shape = CircleShape
                        ) {
                            Text(
                                text = if (day.isRestDay) "D${day.dayOrder} Rest" else "D${day.dayOrder} ${day.name.substringBefore(" ·")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSel) ForgePrimaryAccent else ForgeTextSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            when {
                selectedDay == null -> {
                    Button(
                        onClick = onLaunchProgramWizard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ForgePrimaryAccent,
                            contentColor = ForgeOnPrimary
                        )
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Create AI Program", fontWeight = FontWeight.Bold)
                    }
                }

                selectedDay.day.isRestDay -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SelfImprovement,
                            contentDescription = null,
                            tint = ForgeCyanAccent,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "Active recovery day — get your steps, hydrate, and come back strong tomorrow.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ForgeTextSecondary
                        )
                    }
                }

                else -> {
                    val isSameDayActive = hasActiveSession && activeSessionWorkoutDayId == selectedDay.day.id
                    val totalSets = selectedDay.exercises.sumOf { it.prescription.targetSets }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                if (hasActiveSession) onResumeActiveSession()
                                else onStartWorkoutDay(selectedDay.day.id)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ForgePrimaryAccent,
                                contentColor = ForgeOnPrimary
                            )
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = when {
                                    isSameDayActive -> "Resume Session"
                                    hasActiveSession -> "Resume ${activeSessionTitle?.substringBefore(" ·") ?: "Workout"}"
                                    else -> "Start Workout"
                                },
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        ForgeActionButton(
                            text = if (showLifts) "Hide" else "${selectedDay.exercises.size} lifts · ${totalSets}s",
                            onClick = { showLifts = !showLifts },
                            horizontalPadding = 11.dp,
                            verticalPadding = 11.dp,
                            shape = RoundedCornerShape(14.dp)
                        )
                    }

                    AnimatedVisibility(visible = showLifts) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            HorizontalDivider(color = ForgeBorderSubtle)
                            selectedDay.exercises.sortedBy { it.prescription.sortOrder }.forEach { ex ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = ex.exerciseWithMuscles.exercise.name,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ForgeTextPrimary,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${ex.prescription.targetSets}×${ex.prescription.repRangeMin}-${ex.prescription.repRangeMax}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ForgeCyanAccent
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

@Composable
private fun TodayCoachBriefHeroCard(
    coachSnapshot: CoachContextSnapshot?,
    onOpenCoachChat: () -> Unit,
    onLaunchProgramWizard: () -> Unit,
    onCoachAction: (CoachSuggestedAction) -> Unit
) {
    val greeting = remember(coachSnapshot) {
        coachSnapshot?.let { ForgeCoachEngine.buildGreeting(it) }
    }
    val coachGradient = Brush.verticalGradient(
        colors = listOf(ForgeHeroCoachTop, ForgeCardBackground)
    )

    Surface(
        color = Color.Transparent,
        border = BorderStroke(1.dp, ForgeButtonBorderCyan),
        shape = ForgePanelShape,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(coachGradient)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CoachAvatarBadge(size = 38.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AI COACH BRIEF",
                        style = MaterialTheme.typography.labelSmall,
                        color = ForgeCyanAccent
                    )
                    Text(
                        text = greeting?.headline ?: "Forge AI Coach",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Text(
                text = greeting?.subheadline
                    ?: "Ask about form, upload physique photos to spot lagging muscles, or tune your split.",
                style = MaterialTheme.typography.bodySmall,
                color = ForgeTextPrimary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            greeting?.goalWeightSummary?.let { goalSummary ->
                Text(
                    text = goalSummary,
                    style = MaterialTheme.typography.labelSmall,
                    color = ForgePrimaryAccent
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenCoachChat,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ForgeCyanAccent,
                        contentColor = ForgeOnPrimary
                    )
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ask Coach", fontWeight = FontWeight.Bold)
                }
                ForgeActionButton(
                    text = "AI Builder",
                    onClick = {
                        val builderAct = greeting?.quickActions?.firstOrNull { it.type == CoachActionType.OPEN_PROGRAM_BUILDER }
                        if (builderAct != null) onCoachAction(builderAct) else onLaunchProgramWizard()
                    },
                    horizontalPadding = 12.dp,
                    verticalPadding = 10.dp,
                    shape = RoundedCornerShape(14.dp)
                )
            }
        }
    }
}

@Composable
private fun TodayMomentumHeroCard(
    slots: List<ResolvedTrackerSlot>,
    onEditSlots: () -> Unit,
    onTapSlot: (ResolvedTrackerSlot) -> Unit
) {
    val momentumGradient = Brush.verticalGradient(
        colors = listOf(ForgeHeroMomentumTop, ForgeCardBackground)
    )
    val barBrush = Brush.horizontalGradient(listOf(ForgePrimaryAccent, ForgeCyanAccent))

    Surface(
        color = Color.Transparent,
        border = BorderStroke(1.dp, ForgeBorderSubtle),
        shape = ForgePanelShape,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(momentumGradient)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "WEEKLY MOMENTUM",
                        style = MaterialTheme.typography.labelSmall,
                        color = ForgePrimaryAccent
                    )
                    Text(
                        text = "7-Day Targets",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                ForgeActionButton(
                    text = "Edit",
                    onClick = onEditSlots,
                    leadingIcon = Icons.Rounded.Edit,
                    contentColor = ForgeCyanAccent,
                    iconTint = ForgeCyanAccent,
                    borderColor = ForgeButtonBorderCyan,
                    shape = CircleShape,
                    horizontalPadding = 10.dp,
                    verticalPadding = 5.dp
                )
            }

            slots.forEach { slot ->
                val rawProgress = (slot.current / slot.target.coerceAtLeast(0.1f)).coerceIn(0f, 1f)
                val progress by animateFloatAsState(targetValue = rawProgress, label = "mom_${slot.metric.name}")

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onTapSlot(slot) }
                        .padding(vertical = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = slot.metric.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = ForgeTextPrimary
                            )
                            if (slot.metric.isQuickLoggable) {
                                Text(
                                    text = "+ Log",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ForgeCyanAccent
                                )
                            }
                        }
                        Text(
                            text = "${slot.formattedCurrent} / ${slot.formattedTarget.removeSuffix(" target")}",
                            style = ForgeTelemetryNumberMedium,
                            color = ForgePrimaryAccent
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape)
                            .background(ForgeIconTileBackground)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress.coerceAtLeast(0.03f))
                                .height(7.dp)
                                .clip(CircleShape)
                                .background(barBrush)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickPulseChip(
    label: String,
    value: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = ForgeCardBackground,
        border = BorderStroke(1.dp, ForgeBorderSubtle),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = ForgeTextSecondary,
                    maxLines = 1
                )
            }
            Text(
                text = value,
                style = ForgeTelemetryNumberLarge,
                color = ForgeTextPrimary,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditWeeklyTrackerDialog(
    config: DashboardConfig,
    onUpdateConfig: (DashboardConfig) -> Unit,
    onDismiss: () -> Unit
) {
    var activeSlotIndex by remember { mutableIntStateOf(0) }
    val slots = if (config.weeklySlots.size == 3) config.weeklySlots else DashboardConfig.defaultWeeklySlots()
    val currentSlot = slots[activeSlotIndex]
    var targetText by remember(activeSlotIndex, currentSlot.metric, currentSlot.customTarget) {
        mutableStateOf(
            currentSlot.customTarget?.let { formatMetricNumber(it, currentSlot.metric.isInteger) } ?: ""
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Edit Weekly Momentum")
                ForgeIconActionButton(
                    onClick = { onUpdateConfig(config.copy(weeklySlots = DashboardConfig.defaultWeeklySlots())) },
                    icon = Icons.Rounded.RestartAlt,
                    contentDescription = "Reset slots",
                    size = 34.dp,
                    iconSize = 18.dp,
                    shape = CircleShape
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Choose any 3 metrics to track on your Weekly Momentum card.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ForgeTextSecondary
                )

                val slotLabels = listOf("Slot 1", "Slot 2", "Slot 3")
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    slotLabels.forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = activeSlotIndex == idx,
                            onClick = { activeSlotIndex = idx },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = ForgeAmberContainer,
                                activeContentColor = ForgeAmber
                            ),
                            label = {
                                Text(
                                    text = "$label · ${slots[idx].metric.shortLabel}",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = targetText,
                        onValueChange = { raw ->
                            targetText = raw
                            val parsed = raw.trim().toFloatOrNull()?.takeIf { it > 0f }
                            onUpdateConfig(config.updateWeeklySlot(activeSlotIndex, currentSlot.metric, parsed))
                        },
                        label = { Text("Weekly target (${currentSlot.metric.unitLabel})") },
                        placeholder = {
                            Text("Default: ${formatMetricNumber(currentSlot.metric.defaultTarget, currentSlot.metric.isInteger)}")
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    if (currentSlot.customTarget != null) {
                        ForgeActionButton(
                            text = "Auto",
                            onClick = {
                                targetText = ""
                                onUpdateConfig(config.updateWeeklySlot(activeSlotIndex, currentSlot.metric, null))
                            },
                            horizontalPadding = 10.dp,
                            verticalPadding = 8.dp
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WeeklyTrackerMetric.entries.forEach { metric ->
                        val selected = currentSlot.metric == metric
                        FilterChip(
                            selected = selected,
                            onClick = {
                                targetText = ""
                                onUpdateConfig(config.updateWeeklySlot(activeSlotIndex, metric, null))
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ForgeAmberContainer,
                                selectedLabelColor = ForgeAmber
                            ),
                            label = {
                                Text(
                                    text = if (metric.isQuickLoggable) "${metric.displayName} +" else metric.displayName,
                                    maxLines = 1
                                )
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = ForgePrimaryAccent, contentColor = ForgeObsidian),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Done", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickLogMetricDialog(
    metric: WeeklyTrackerMetric,
    onSave: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    val parsed = input.trim().toFloatOrNull()?.takeIf { it > 0f }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Quick Log ${metric.displayName}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (metric.quickPresets.isNotEmpty()) {
                    Text(
                        text = "One-tap add:",
                        style = MaterialTheme.typography.labelMedium,
                        color = ForgeTextSecondary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        metric.quickPresets.forEach { preset ->
                            ForgeActionButton(
                                text = "+${formatMetricNumber(preset, metric.isInteger)} ${metric.unitLabel}",
                                onClick = { onSave(preset) },
                                leadingIcon = Icons.Rounded.Add,
                                contentColor = ForgePrimaryAccent,
                                iconTint = ForgePrimaryAccent,
                                borderColor = ForgeButtonBorderAccent,
                                containerColor = ForgeAmberContainer,
                                shape = CircleShape
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("Custom amount (${metric.unitLabel})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = {
            ForgeActionButton(text = "Cancel", onClick = onDismiss)
        },
        confirmButton = {
            Button(
                onClick = { parsed?.let(onSave) },
                enabled = parsed != null,
                colors = ButtonDefaults.buttonColors(containerColor = ForgePrimaryAccent, contentColor = ForgeObsidian),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Log", fontWeight = FontWeight.Bold)
            }
        }
    )
}

private fun resolveWeeklySlot(
    slotIndex: Int,
    slot: WeeklyTrackerSlot,
    completedSets: Float,
    autoTargetSets: Float,
    completedMuscles: Float,
    autoTargetMuscles: Float,
    completedExercises: Float,
    autoTargetExercises: Float,
    completedWorkouts: Float,
    autoTargetWorkouts: Float,
    completedTonnageK: Float,
    weighInsThisWeek: Int,
    weekMeasurements: List<BodyMeasurementEntity>,
    sensorWeekSteps: Long,
    sensorWeekDistanceUnits: Float,
    unitSymbol: String
): ResolvedTrackerSlot {
    val metric = slot.metric
    val sumForKey: (String?) -> Float = { key ->
        if (key == null) 0f
        else weekMeasurements.filter { it.metricType == key }.sumOf { it.value.toDouble() }.toFloat()
    }

    val current: Float = when (metric) {
        WeeklyTrackerMetric.SETS -> completedSets
        WeeklyTrackerMetric.MUSCLES -> completedMuscles
        WeeklyTrackerMetric.EXERCISES -> completedExercises
        WeeklyTrackerMetric.WORKOUTS -> completedWorkouts
        WeeklyTrackerMetric.TONNAGE -> completedTonnageK
        WeeklyTrackerMetric.WEIGH_INS -> weighInsThisWeek.toFloat()
        WeeklyTrackerMetric.STEPS -> maxOf(sumForKey(metric.metricStorageKey), sensorWeekSteps.toFloat())
        WeeklyTrackerMetric.DISTANCE -> maxOf(sumForKey(metric.metricStorageKey), sensorWeekDistanceUnits)
        else -> sumForKey(metric.metricStorageKey)
    }

    val defaultTarget: Float = when (metric) {
        WeeklyTrackerMetric.SETS -> autoTargetSets
        WeeklyTrackerMetric.MUSCLES -> autoTargetMuscles
        WeeklyTrackerMetric.EXERCISES -> autoTargetExercises
        WeeklyTrackerMetric.WORKOUTS -> autoTargetWorkouts
        else -> metric.defaultTarget
    }
    val target = (slot.customTarget ?: defaultTarget).coerceAtLeast(1f)
    val left = (target - current).coerceAtLeast(0f)

    val formattedCurrent = when (metric) {
        WeeklyTrackerMetric.STEPS -> formatCompactK(current)
        WeeklyTrackerMetric.TONNAGE -> "${"%.1f".format(current)}k"
        else -> formatMetricNumber(current, metric.isInteger)
    }
    val formattedLeft = when {
        left <= 0.01f -> "Goal hit!"
        metric == WeeklyTrackerMetric.STEPS -> "${formatCompactK(left)} left"
        metric == WeeklyTrackerMetric.TONNAGE -> "${"%.1f".format(left)}k left"
        else -> "${formatMetricNumber(left, metric.isInteger)} left"
    }
    val formattedTarget = when (metric) {
        WeeklyTrackerMetric.STEPS -> "${formatCompactK(target)} target"
        WeeklyTrackerMetric.TONNAGE -> "${formatMetricNumber(target, false)}k $unitSymbol"
        WeeklyTrackerMetric.DISTANCE -> "${formatMetricNumber(target, false)} ${metric.unitLabel}"
        else -> "${formatMetricNumber(target, metric.isInteger)} ${if (metric.isQuickLoggable) metric.unitLabel else "target"}"
    }

    val accentColor = when (metric) {
        WeeklyTrackerMetric.SETS, WeeklyTrackerMetric.STEPS -> AccentElectricEmerald
        WeeklyTrackerMetric.MUSCLES, WeeklyTrackerMetric.WATER_OZ, WeeklyTrackerMetric.TONNAGE -> AccentGlacialCyan
        WeeklyTrackerMetric.EXERCISES, WeeklyTrackerMetric.WORKOUTS, WeeklyTrackerMetric.PROTEIN_DAYS, WeeklyTrackerMetric.WEIGH_INS -> AccentMintGlow
        WeeklyTrackerMetric.DISTANCE, WeeklyTrackerMetric.CARDIO_MIN -> Color(0xFFFB7185)
        WeeklyTrackerMetric.SLEEP_HRS, WeeklyTrackerMetric.MOBILITY_MIN -> Color(0xFFA78BFA)
    }

    return ResolvedTrackerSlot(
        slotIndex = slotIndex,
        metric = metric,
        current = current,
        target = target,
        formattedCurrent = formattedCurrent,
        formattedLeft = formattedLeft,
        formattedTarget = formattedTarget,
        accentColor = accentColor
    )
}

private fun formatMetricNumber(value: Float, isInteger: Boolean): String {
    return if (isInteger) value.roundToInt().toString() else "%.1f".format(value)
}

private fun formatCompactK(value: Float): String {
    return if (value >= 1000f) "${"%.1f".format(value / 1000f)}k" else value.roundToInt().toString()
}

private fun formatTonnageCompact(tonnage: Float): String {
    return if (tonnage >= 1000f) "${"%.1f".format(tonnage / 1000f)}k" else tonnage.roundToInt().toString()
}
