package com.fourleaftime.forgeevolution.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.intl.Locale as ComposeLocale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fourleaftime.forgeevolution.data.sensors.ActivitySourceType
import com.fourleaftime.forgeevolution.data.sensors.DailyActivitySummary
import com.fourleaftime.forgeevolution.data.sensors.localTodayDateIso
import com.fourleaftime.forgeevolution.shared.data.local.BodyMeasurementEntity
import com.fourleaftime.forgeevolution.shared.data.local.DailyActivityEntity
import com.fourleaftime.forgeevolution.shared.data.local.MuscleHistorySetRow
import com.fourleaftime.forgeevolution.shared.data.local.SessionVolumeSummaryRow
import com.fourleaftime.forgeevolution.shared.data.local.UserProfileEntity
import com.fourleaftime.forgeevolution.shared.domain.engine.MuscleVolumeStatus
import com.fourleaftime.forgeevolution.shared.model.BodyRegion
import com.fourleaftime.forgeevolution.shared.model.MuscleGroup
import com.fourleaftime.forgeevolution.shared.model.MusclePriority
import com.fourleaftime.forgeevolution.shared.model.WeightUnit
import com.fourleaftime.forgeevolution.ui.WeeklyTrackerMetric
import com.fourleaftime.forgeevolution.ui.components.CircularRirBadge
import com.fourleaftime.forgeevolution.ui.components.ForgeActionButton
import com.fourleaftime.forgeevolution.ui.components.ForgeIconActionButton
import com.fourleaftime.forgeevolution.ui.components.ForgePanelShape
import com.fourleaftime.forgeevolution.ui.components.MiniMuscleBadgeCanvas
import com.fourleaftime.forgeevolution.ui.components.ForgeProfileAvatarButton
import com.fourleaftime.forgeevolution.ui.components.MuscleBodyMapCard
import com.fourleaftime.forgeevolution.ui.components.formatSets
import com.fourleaftime.forgeevolution.ui.components.formatWeight
import com.fourleaftime.forgeevolution.ui.theme.ForgeAmber
import com.fourleaftime.forgeevolution.ui.theme.ForgeAmberContainer
import com.fourleaftime.forgeevolution.ui.theme.ForgeBorderSubtle
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorder
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorderAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorderCyan
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonSurface
import com.fourleaftime.forgeevolution.ui.theme.ForgeCardBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeCyanAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeEmerald
import com.fourleaftime.forgeevolution.ui.theme.ForgeIconTileBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeObsidian
import com.fourleaftime.forgeevolution.ui.theme.ForgePrimaryAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeSteelBlue
import com.fourleaftime.forgeevolution.ui.theme.ForgeSurfaceHighest
import com.fourleaftime.forgeevolution.ui.theme.ForgeTelemetryNumberLarge
import com.fourleaftime.forgeevolution.ui.theme.ForgeTelemetryNumberMedium
import com.fourleaftime.forgeevolution.ui.theme.ForgeTextPrimary
import com.fourleaftime.forgeevolution.ui.theme.ForgeTextSecondary
import com.fourleaftime.forgeevolution.ui.theme.volumeZoneColor
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

private enum class LevelsSection(val label: String) {
    MAP("Body Map"),
    HISTORY("History"),
    DATA("Data")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LevelsScreen(
    weeklyVolumes: List<MuscleVolumeStatus>,
    recentSessions: List<SessionVolumeSummaryRow>,
    bodyMeasurements: List<BodyMeasurementEntity> = emptyList(),
    userProfile: UserProfileEntity? = null,
    todayActivity: DailyActivitySummary = DailyActivitySummary(
        dateIso = localTodayDateIso(),
        steps = 0L,
        distanceMeters = 0.0,
        source = ActivitySourceType.OFF,
        sourceLabel = "Off",
        lastUpdatedEpochMs = 0L
    ),
    recentDailyActivity: List<DailyActivityEntity> = emptyList(),
    unitSymbol: String,
    onCycleMusclePriority: (MuscleGroup, MusclePriority) -> Unit,
    onLoadMuscleHistory: (MuscleGroup, (List<MuscleHistorySetRow>) -> Unit) -> Unit = { _, _ -> },
    onLogBodyWeight: (Float, String) -> Unit = { _, _ -> },
    onLogActivityMetric: (String, Float, String, String) -> Unit = { _, _, _, _ -> },
    onStartFirstWorkout: () -> Unit = {},
    userDisplayName: String? = null,
    onOpenProfile: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var activeSection by rememberSaveable { mutableStateOf(LevelsSection.MAP) }
    var selectedMuscle by remember { mutableStateOf<MuscleGroup?>(null) }
    var historyTargetStatus by remember { mutableStateOf<MuscleVolumeStatus?>(null) }
    var showAllMuscles by rememberSaveable { mutableStateOf(false) }
    var showWeighInDialog by remember { mutableStateOf(false) }
    var showWeightHistoryRows by rememberSaveable { mutableStateOf(false) }
    var quickLogMetric by remember { mutableStateOf<WeeklyTrackerMetric?>(null) }

    val nowMs = remember(recentSessions, bodyMeasurements) { System.currentTimeMillis() }
    val dayMs = 86_400_000L
    val weekCutoff = nowMs - 7L * dayMs

    val totalWorkingSets = remember(recentSessions) { recentSessions.sumOf { it.completedSets } }
    val totalTonnage = remember(recentSessions) { recentSessions.sumOf { it.totalTonnage } }
    val weeklyWorkingSets = remember(weeklyVolumes) { weeklyVolumes.sumOf { it.completedSets }.roundToInt() }
    val workoutsThisWeek = remember(recentSessions, weekCutoff) {
        recentSessions.count { (it.endTimeEpoch ?: it.startTimeEpoch) >= weekCutoff }
    }
    val weightEntries = remember(bodyMeasurements) {
        bodyMeasurements
            .filter { it.metricType.equals("WEIGHT", ignoreCase = true) }
            .sortedBy { it.timestampEpoch }
    }
    val weighInsThisWeek = remember(weightEntries, weekCutoff) {
        weightEntries.count { it.timestampEpoch >= weekCutoff }
    }
    val dailyTonnage7 = remember(recentSessions, nowMs) {
        (6 downTo 0).map { daysAgo ->
            val dayStart = nowMs - (daysAgo + 1L) * dayMs
            val dayEnd = nowMs - daysAgo * dayMs
            recentSessions
                .filter { s ->
                    val t = s.endTimeEpoch ?: s.startTimeEpoch
                    t in dayStart until dayEnd
                }
                .sumOf { it.totalTonnage }
                .toFloat()
        }
    }
    val recent7DailyActivity = remember(recentDailyActivity) { recentDailyActivity.take(7) }
    val dailySteps7 = remember(bodyMeasurements, recent7DailyActivity, todayActivity, nowMs) {
        val sensorByIdx = recent7DailyActivity.reversed().map { it.mergedSteps.toFloat() }
        (6 downTo 0).mapIndexed { idx, daysAgo ->
            val dayStart = nowMs - (daysAgo + 1L) * dayMs
            val dayEnd = nowMs - daysAgo * dayMs
            val manual = bodyMeasurements
                .filter { m -> m.metricType == WeeklyTrackerMetric.STEPS.metricStorageKey && m.timestampEpoch in dayStart until dayEnd }
                .sumOf { it.value.toDouble() }
                .toFloat()
            val sensorVal = if (daysAgo == 0) {
                todayActivity.steps.toFloat()
            } else {
                val offset = idx - (7 - sensorByIdx.size)
                if (offset in sensorByIdx.indices) sensorByIdx[offset] else 0f
            }
            maxOf(manual, sensorVal)
        }
    }
    val workoutDays30 = remember(recentSessions, nowMs) {
        (29 downTo 0).map { daysAgo ->
            val start = nowMs - (daysAgo + 1L) * dayMs
            val end = nowMs - daysAgo * dayMs
            recentSessions.any { (it.endTimeEpoch ?: it.startTimeEpoch) in start until end }
        }
    }
    val weighInDays30 = remember(weightEntries, nowMs) {
        (29 downTo 0).map { daysAgo ->
            val start = nowMs - (daysAgo + 1L) * dayMs
            val end = nowMs - daysAgo * dayMs
            weightEntries.any { it.timestampEpoch in start until end }
        }
    }
    val selectedStatus = remember(weeklyVolumes, selectedMuscle) {
        selectedMuscle?.let { target -> weeklyVolumes.firstOrNull { it.muscleGroup == target } }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Progress Header + Top-Right Profile Avatar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Progress",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "BODY ATLAS · LOGS · DATA",
                            style = MaterialTheme.typography.labelSmall,
                            color = ForgeAmber
                        )
                    }
                    if (onOpenProfile != null) {
                        ForgeProfileAvatarButton(
                            displayName = userDisplayName,
                            onClick = onOpenProfile
                        )
                    }
                }
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    LevelsSection.entries.forEachIndexed { idx, section ->
                        SegmentedButton(
                            selected = activeSection == section,
                            onClick = { activeSection = section },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = idx,
                                count = LevelsSection.entries.size
                            ),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = ForgeAmberContainer,
                                activeContentColor = ForgeAmber
                            ),
                            label = { Text(section.label, maxLines = 1, softWrap = false) }
                        )
                    }
                }
            }
        }

        when (activeSection) {
            LevelsSection.MAP -> {
                // Anatomical Body Map
                item {
                    MuscleBodyMapCard(
                        volumes = weeklyVolumes,
                        selectedMuscle = selectedMuscle,
                        onSelectMuscle = { muscle ->
                            selectedMuscle = if (selectedMuscle == muscle) null else muscle
                        }
                    )
                }

                // Progressive Disclosure: show ONLY the tapped muscle detail right below the map
                if (selectedStatus != null) {
                    item(key = "selected_${selectedStatus.muscleGroup.name}") {
                        MuscleVolumeRowCard(
                            status = selectedStatus,
                            isHighlighted = true,
                            onCyclePriority = {
                                onCycleMusclePriority(selectedStatus.muscleGroup, selectedStatus.priority)
                            },
                            onClick = { historyTargetStatus = selectedStatus }
                        )
                    }
                }

                // Collapsible Toggle for the full muscle breakdown
                item {
                    Surface(
                        onClick = { showAllMuscles = !showAllMuscles },
                        color = ForgeButtonSurface,
                        border = BorderStroke(1.dp, ForgeButtonBorder),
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
                                    text = "All Muscle Targets (${weeklyVolumes.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (showAllMuscles) "Tap a priority button to adjust weekly targets"
                                    else "Tap to inspect or prioritize individual muscles",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, ForgeButtonBorder),
                                shape = CircleShape
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = if (showAllMuscles) "Hide" else "Show",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Icon(
                                        imageVector = if (showAllMuscles) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (showAllMuscles) {
                    val upperMuscles = weeklyVolumes
                        .filter { it.muscleGroup.region == BodyRegion.UPPER }
                        .sortedByDescending { it.completedSets }
                    val lowerMuscles = weeklyVolumes
                        .filter { it.muscleGroup.region == BodyRegion.LOWER }
                        .sortedByDescending { it.completedSets }

                    item(key = "header_upper_levels") {
                        Text(
                            text = "Upper Body Levels (${upperMuscles.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(
                        items = upperMuscles,
                        key = { it.muscleGroup.name }
                    ) { status ->
                        MuscleVolumeRowCard(
                            status = status,
                            isHighlighted = selectedMuscle == status.muscleGroup,
                            onCyclePriority = { onCycleMusclePriority(status.muscleGroup, status.priority) },
                            onClick = { historyTargetStatus = status }
                        )
                    }

                    item(key = "header_lower_levels") {
                        Text(
                            text = "Lower Body Levels (${lowerMuscles.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                    items(
                        items = lowerMuscles,
                        key = { it.muscleGroup.name }
                    ) { status ->
                        MuscleVolumeRowCard(
                            status = status,
                            isHighlighted = selectedMuscle == status.muscleGroup,
                            onCyclePriority = { onCycleMusclePriority(status.muscleGroup, status.priority) },
                            onClick = { historyTargetStatus = status }
                        )
                    }
                }
            }

            LevelsSection.HISTORY -> {
                // Compact KPI Summary Strip
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiTile(
                            label = "Sessions",
                            value = "${recentSessions.size}",
                            modifier = Modifier.weight(1f)
                        )
                        KpiTile(
                            label = "Sets",
                            value = "$totalWorkingSets",
                            modifier = Modifier.weight(1f)
                        )
                        KpiTile(
                            label = "Volume ($unitSymbol)",
                            value = formatTonnage(totalTonnage),
                            modifier = Modifier.weight(1.2f)
                        )
                    }
                }

                if (recentSessions.isEmpty()) {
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
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    color = ForgeAmberContainer,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = ForgeAmber)
                                    }
                                }
                                Text(
                                    text = "No workouts logged yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Complete your first session to see your training history and weekly tonnage.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = onStartFirstWorkout,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ForgeAmber)
                                ) {
                                    Text("Start Workout", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    items(items = recentSessions, key = { it.sessionId }) { session ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = session.title, style = MaterialTheme.typography.titleMedium)
                                    val durationMin = session.endTimeEpoch?.let {
                                        ((it - session.startTimeEpoch) / 60_000L).coerceAtLeast(1L)
                                    } ?: 0L
                                    Text(
                                        text = "${session.completedSets} sets · $durationMin min",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${formatTonnage(session.totalTonnage)} $unitSymbol",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ForgeAmber
                                )
                            }
                        }
                    }
                }
            }

            LevelsSection.DATA -> {
                // 1. Overall 7-Day Data KPI Strip
                item(key = "data_kpi_strip") {
                    val weekTonnageTotal = dailyTonnage7.sum().toDouble()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DataKpiTile(
                            label = "7D SETS",
                            value = "$weeklyWorkingSets",
                            accent = ForgePrimaryAccent,
                            modifier = Modifier.weight(1f)
                        )
                        DataKpiTile(
                            label = "7D VOLUME",
                            value = "${formatTonnage(weekTonnageTotal)} $unitSymbol",
                            accent = ForgeCyanAccent,
                            modifier = Modifier.weight(1.25f)
                        )
                        DataKpiTile(
                            label = "7D SESSIONS",
                            value = "$workoutsThisWeek",
                            accent = ForgeEmerald,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 2. Body Metrics & Weight Trend (replaces standalone Weight tab inside overall Data)
                item(key = "data_body_weight") {
                    val bfBracket = userProfile?.bodyFatBracket?.takeIf { it.isNotBlank() } ?: "--"
                    val goalLabel = userProfile?.goalWeightKg?.let { kg ->
                        val disp = if (userProfile.preferredUnit == WeightUnit.LB) {
                            "${(kg * 2.20462f).roundToInt()} lb"
                        } else {
                            "${kg.roundToInt()} kg"
                        }
                        "Goal $disp"
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        BodyWeightTrendCard(
                            entries = weightEntries,
                            unitSymbol = unitSymbol,
                            onLogClick = { showWeighInDialog = true }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = ForgeCardBackground,
                                border = BorderStroke(1.dp, ForgeBorderSubtle),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text("EST. BODY FAT", style = MaterialTheme.typography.labelSmall, color = ForgeTextSecondary)
                                    Text(bfBracket, style = ForgeTelemetryNumberMedium, color = ForgeTextPrimary)
                                }
                            }
                            Surface(
                                color = ForgeCardBackground,
                                border = BorderStroke(1.dp, ForgeBorderSubtle),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text("TARGET PACE", style = MaterialTheme.typography.labelSmall, color = ForgeTextSecondary)
                                    Text(goalLabel ?: "Not set", style = ForgeTelemetryNumberMedium, color = ForgePrimaryAccent)
                                }
                            }
                        }
                        if (weightEntries.isNotEmpty()) {
                            ForgeActionButton(
                                text = if (showWeightHistoryRows) "Hide Weigh-In Log" else "View Weigh-In Log (${weightEntries.size})",
                                onClick = { showWeightHistoryRows = !showWeightHistoryRows },
                                trailingIcon = if (showWeightHistoryRows) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                horizontalPadding = 12.dp,
                                verticalPadding = 7.dp
                            )
                        }
                    }
                }

                if (showWeightHistoryRows && weightEntries.isNotEmpty()) {
                    items(items = weightEntries.reversed().take(10), key = { "w_${it.id}" }) { entry ->
                        val dateText = remember(entry.timestampEpoch) {
                            runCatching {
                                Instant.ofEpochMilli(entry.timestampEpoch)
                                    .atZone(ZoneId.systemDefault())
                                    .format(DateTimeFormatter.ofPattern("MMM d", java.util.Locale.ENGLISH))
                            }.getOrDefault("Weigh-In #${entry.id}")
                        }
                        Surface(
                            color = ForgeCardBackground,
                            border = BorderStroke(1.dp, ForgeBorderSubtle),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = dateText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ForgeTextSecondary
                                )
                                Text(
                                    text = "${formatWeight(entry.value)} ${entry.unit}",
                                    style = ForgeTelemetryNumberMedium,
                                    color = ForgeTextPrimary
                                )
                            }
                        }
                    }
                }

                // 3. 7-Day Training Load & Activity Steps Charts
                item(key = "data_activity_and_load") {
                    val todayStepsDisplay = maxOf(todayActivity.steps, dailySteps7.lastOrNull()?.toLong() ?: 0L)
                    val weekTonnageTotal = dailyTonnage7.sum().toDouble()
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        DataBarChartCard(
                            categoryLabel = "TRAINING OUTPUT · LAST 7 DAYS",
                            title = "Daily Volume",
                            valueText = "${formatTonnage(weekTonnageTotal)} $unitSymbol",
                            values = dailyTonnage7,
                            barColor = ForgePrimaryAccent
                        )
                        DataBarChartCard(
                            categoryLabel = "DAILY ACTIVITY · ${todayActivity.sourceLabel.uppercase()}",
                            title = "Steps",
                            valueText = "%,d today".format(todayStepsDisplay),
                            values = dailySteps7,
                            barColor = ForgeCyanAccent,
                            actionLabel = "+ Log",
                            onActionClick = { quickLogMetric = WeeklyTrackerMetric.STEPS }
                        )
                    }
                }

                // 4. 30-Day Consistency Cadence (Workouts & Weigh-Ins)
                item(key = "data_consistency_cadence") {
                    Surface(
                        color = ForgeCardBackground,
                        border = BorderStroke(1.dp, ForgeBorderSubtle),
                        shape = ForgePanelShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "30-DAY CONSISTENCY",
                                style = MaterialTheme.typography.labelSmall,
                                color = ForgeCyanAccent
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ConsistencyMatrixBlock(
                                    title = "Workouts",
                                    statLabel = "$workoutsThisWeek this week",
                                    bits = workoutDays30,
                                    activeColor = ForgePrimaryAccent,
                                    modifier = Modifier.weight(1f)
                                )
                                ConsistencyMatrixBlock(
                                    title = "Weigh-Ins",
                                    statLabel = "$weighInsThisWeek/7 this week",
                                    bits = weighInDays30,
                                    activeColor = ForgeCyanAccent,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // 5. Quick-Log Health & Recovery Data Strip
                item(key = "data_quick_log_strip") {
                    Surface(
                        color = ForgeCardBackground,
                        border = BorderStroke(1.dp, ForgeBorderSubtle),
                        shape = ForgePanelShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "QUICK LOG DATA",
                                style = MaterialTheme.typography.labelSmall,
                                color = ForgeTextSecondary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    WeeklyTrackerMetric.STEPS,
                                    WeeklyTrackerMetric.CARDIO_MIN,
                                    WeeklyTrackerMetric.SLEEP_HRS,
                                    WeeklyTrackerMetric.WATER_OZ,
                                    WeeklyTrackerMetric.MOBILITY_MIN
                                ).forEach { metric ->
                                    ForgeActionButton(
                                        text = metric.shortLabel,
                                        onClick = { quickLogMetric = metric },
                                        leadingIcon = Icons.Rounded.Add,
                                        contentColor = ForgeTextPrimary,
                                        iconTint = ForgeCyanAccent,
                                        borderColor = ForgeButtonBorderCyan,
                                        shape = CircleShape,
                                        horizontalPadding = 11.dp,
                                        verticalPadding = 6.dp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showWeighInDialog) {
        val suggestedDefault = weightEntries.lastOrNull()?.value
        LogWeighInDialog(
            unitSymbol = unitSymbol,
            initialWeight = suggestedDefault,
            onSave = { value ->
                onLogBodyWeight(value, unitSymbol)
                showWeighInDialog = false
            },
            onDismiss = { showWeighInDialog = false }
        )
    }

    quickLogMetric?.let { metric ->
        DataQuickLogDialog(
            metric = metric,
            onSave = { amount ->
                val key = metric.metricStorageKey
                if (key != null) {
                    val fmt = if (metric.isInteger) amount.roundToInt().toString() else "%.1f".format(amount)
                    onLogActivityMetric(key, amount, metric.unitLabel, "$fmt ${metric.unitLabel}")
                }
                quickLogMetric = null
            },
            onDismiss = { quickLogMetric = null }
        )
    }

    historyTargetStatus?.let { target ->
        MuscleWorkoutHistoryDialog(
            status = target,
            unitSymbol = unitSymbol,
            onLoadHistory = { callback -> onLoadMuscleHistory(target.muscleGroup, callback) },
            onDismiss = { historyTargetStatus = null }
        )
    }
}

@Composable
private fun BodyWeightTrendCard(
    entries: List<BodyMeasurementEntity>,
    unitSymbol: String,
    onLogClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    Icon(Icons.Rounded.MonitorWeight, contentDescription = null, tint = ForgeSteelBlue)
                    Text(
                        text = "Body Weight",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                ForgeActionButton(
                    text = "Weigh-In",
                    onClick = onLogClick,
                    leadingIcon = Icons.Rounded.Add,
                    contentColor = ForgeAmber,
                    iconTint = ForgeAmber,
                    borderColor = ForgeButtonBorderAccent,
                    containerColor = ForgeAmberContainer,
                    shape = CircleShape,
                    horizontalPadding = 12.dp,
                    verticalPadding = 6.dp
                )
            }

            if (entries.isEmpty()) {
                Text(
                    text = "Log your first weigh-in ($unitSymbol) to start tracking your trend over time.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val latest = entries.last()
                val delta = if (entries.size >= 2) latest.value - entries.first().value else 0f
                val deltaLabel = when {
                    entries.size < 2 -> "1 entry recorded"
                    delta > 0.05f -> "+${"%.1f".format(delta)} ${latest.unit} since start"
                    delta < -0.05f -> "${"%.1f".format(delta)} ${latest.unit} since start"
                    else -> "Holding steady"
                }

                Column {
                    Text(
                        text = "${formatWeight(latest.value)} ${latest.unit}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = deltaLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (delta <= 0f) ForgeEmerald else ForgeSteelBlue
                    )
                }

                AnimatedVisibility(visible = entries.size >= 2) {
                    val dotColor = ForgeAmber
                    val lineColor = ForgeSteelBlue
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                    ) {
                        val minVal = entries.minOf { it.value }
                        val maxVal = entries.maxOf { it.value }
                        val span = (maxVal - minVal).coerceAtLeast(1f)
                        val padX = 12f
                        val padY = 10f
                        val w = size.width - padX * 2
                        val h = size.height - padY * 2
                        val path = Path()
                        entries.forEachIndexed { idx, item ->
                            val x = padX + (idx.toFloat() / (entries.size - 1).coerceAtLeast(1)) * w
                            val normY = (item.value - minVal) / span
                            val y = padY + (1f - normY) * h
                            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            drawCircle(
                                color = dotColor,
                                radius = 4.5f,
                                center = Offset(x, y)
                            )
                        }
                        drawPath(
                            path = path,
                            color = lineColor,
                            style = Stroke(width = 4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LogWeighInDialog(
    unitSymbol: String,
    initialWeight: Float?,
    onSave: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    var input by remember { mutableStateOf(initialWeight?.let { formatWeight(it) } ?: "") }
    val parsed = input.trim().toFloatOrNull()
    val valid = parsed != null && parsed in 30f..600f

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Body Weight ($unitSymbol)") },
        text = {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Weight ($unitSymbol)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
        },
        dismissButton = {
            ForgeActionButton(text = "Cancel", onClick = onDismiss)
        },
        confirmButton = {
            Button(
                onClick = { parsed?.let(onSave) },
                enabled = valid,
                colors = ButtonDefaults.buttonColors(containerColor = ForgeAmber)
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun KpiTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun MuscleVolumeRowCard(
    status: MuscleVolumeStatus,
    isHighlighted: Boolean,
    onCyclePriority: () -> Unit,
    onClick: () -> Unit
) {
    val zoneColor = volumeZoneColor(status.zone)
    val priorityColor = when (status.priority) {
        MusclePriority.EMPHASIZE -> ForgeAmber
        MusclePriority.NORMAL -> MaterialTheme.colorScheme.onSurfaceVariant
        MusclePriority.DEPRIORITIZE -> ForgeSteelBlue
    }
    val animatedProgress by animateFloatAsState(
        targetValue = status.heatIntensity.coerceIn(0f, 1f),
        label = "muscleVolumeBar_${status.muscleGroup.name}"
    )

    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = if (isHighlighted) BorderStroke(1.2.dp, zoneColor) else BorderStroke(1.dp, ForgeBorderSubtle),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MiniMuscleBadgeCanvas(
                muscle = status.muscleGroup,
                accentColor = zoneColor,
                modifier = Modifier.size(width = 34.dp, height = 42.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = status.muscleGroup.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onCyclePriority),
                            color = if (status.priority == MusclePriority.NORMAL) ForgeButtonSurface else priorityColor.copy(alpha = 0.18f),
                            border = BorderStroke(
                                1.dp,
                                if (status.priority == MusclePriority.NORMAL) ForgeButtonBorder else priorityColor.copy(alpha = 0.72f)
                            ),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = status.priority.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (status.priority == MusclePriority.NORMAL) MaterialTheme.colorScheme.onSurface else priorityColor,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${formatSets(status.completedSets)} / ${status.optimalMinSets.toInt()}–${status.optimalMaxSets.toInt()}",
                        style = MaterialTheme.typography.labelLarge,
                        color = zoneColor,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = zoneColor,
                    trackColor = ForgeSurfaceHighest
                )

                Text(
                    text = "Tap to view workouts targeting ${status.muscleGroup.displayName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "View workouts",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun MuscleWorkoutHistoryDialog(
    status: MuscleVolumeStatus,
    unitSymbol: String,
    onLoadHistory: ((List<MuscleHistorySetRow>) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    var rows by remember(status.muscleGroup) { mutableStateOf<List<MuscleHistorySetRow>?>(null) }
    val locale = ComposeLocale.current.platformLocale
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("EEE, MMM d", locale) }
    val zone = remember { ZoneId.systemDefault() }
    val zoneColor = volumeZoneColor(status.zone)

    LaunchedEffect(status.muscleGroup) {
        onLoadHistory { loaded -> rows = loaded }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MiniMuscleBadgeCanvas(
                    muscle = status.muscleGroup,
                    accentColor = zoneColor,
                    modifier = Modifier.size(width = 30.dp, height = 38.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${status.muscleGroup.displayName} Workouts",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "7-day: ${formatSets(status.completedSets)} · Target ${status.optimalMinSets.toInt()}–${status.optimalMaxSets.toInt()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = zoneColor
                    )
                }
                ForgeIconActionButton(
                    onClick = onDismiss,
                    icon = Icons.Rounded.Close,
                    contentDescription = "Close",
                    size = 34.dp,
                    iconSize = 18.dp,
                    shape = CircleShape
                )
            }
        },
        text = {
            val loaded = rows
            when {
                loaded == null -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = ForgePrimaryAccent,
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 2.5.dp
                        )
                    }
                }
                loaded.isEmpty() -> {
                    Text(
                        text = "No completed workouts targeting ${status.muscleGroup.displayName} yet. Complete a session with exercises that hit ${status.muscleGroup.displayName} to see your workout breakdown here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                else -> {
                    val sessions = remember(loaded) {
                        loaded.groupBy { it.sessionId }.values.toList()
                    }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(sessions, key = { it.first().sessionId }) { sessionRows ->
                            val first = sessionRows.first()
                            val dateStr = Instant.ofEpochMilli(first.sessionStartEpoch)
                                .atZone(zone)
                                .toLocalDate()
                                .format(dateFormatter)
                            val sessionCreditSets = sessionRows.sumOf { it.volumeCredit }
                            val byExercise = sessionRows.groupBy { it.exerciseId }.values.toList()

                            Surface(
                                color = ForgeIconTileBackground,
                                border = BorderStroke(1.dp, ForgeBorderSubtle),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = first.sessionTitle,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = dateStr,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "+${formatSets(sessionCreditSets)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = ForgePrimaryAccent
                                        )
                                    }

                                    HorizontalDivider(color = ForgeBorderSubtle)

                                    byExercise.forEach { exSets ->
                                        val exFirst = exSets.first()
                                        val isPrimary = exFirst.volumeCredit >= 1.0
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = exFirst.exerciseName,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (isPrimary) "Primary" else "${exFirst.volumeCredit}x",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isPrimary) ForgePrimaryAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            exSets.sortedBy { it.setOrder }.forEachIndexed { idx, setRow ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    val weightPart = if (setRow.weight > 0f) {
                                                        "${formatWeight(setRow.weight)} $unitSymbol × ${setRow.reps}"
                                                    } else {
                                                        "BW × ${setRow.reps}"
                                                    }
                                                    Text(
                                                        text = "Set ${idx + 1} · $weightPart",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    CircularRirBadge(rir = setRow.rir ?: 2, size = 20.dp)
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
        },
        confirmButton = {
            ForgeActionButton(text = "Close", onClick = onDismiss)
        }
    )
}

@Composable
private fun DataKpiTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ForgeCardBackground,
        border = BorderStroke(1.dp, ForgeBorderSubtle),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = ForgeTextSecondary,
                maxLines = 1
            )
            Text(
                text = value,
                style = ForgeTelemetryNumberMedium,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DataBarChartCard(
    categoryLabel: String,
    title: String,
    valueText: String,
    values: List<Float>,
    barColor: Color,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Surface(
        color = ForgeCardBackground,
        border = BorderStroke(1.dp, ForgeBorderSubtle),
        shape = ForgePanelShape,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = categoryLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = barColor
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = valueText,
                        style = ForgeTelemetryNumberLarge,
                        color = ForgeTextPrimary
                    )
                    if (actionLabel != null && onActionClick != null) {
                        ForgeActionButton(
                            text = actionLabel,
                            onClick = onActionClick,
                            contentColor = barColor,
                            borderColor = barColor.copy(alpha = 0.65f),
                            shape = CircleShape,
                            horizontalPadding = 10.dp,
                            verticalPadding = 4.dp
                        )
                    }
                }
            }

            val emptyTrackColor = ForgeIconTileBackground
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            ) {
                val data = if (values.isEmpty()) List(7) { 0f } else values
                val maxVal = (data.maxOrNull() ?: 1f).coerceAtLeast(1f)
                val gap = 8.dp.toPx()
                val barW = ((size.width - gap * (data.size - 1)) / data.size).coerceAtLeast(6.dp.toPx())
                val radius = CornerRadius(4.dp.toPx(), 4.dp.toPx())

                data.forEachIndexed { idx, v ->
                    val x = idx * (barW + gap)
                    drawRoundRect(
                        color = emptyTrackColor,
                        topLeft = Offset(x, 0f),
                        size = Size(barW, size.height),
                        cornerRadius = radius
                    )
                    val ratio = (v / maxVal).coerceIn(0f, 1f)
                    if (ratio > 0.01f) {
                        val h = (size.height * ratio).coerceAtLeast(6.dp.toPx())
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(x, size.height - h),
                            size = Size(barW, h),
                            cornerRadius = radius
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConsistencyMatrixBlock(
    title: String,
    statLabel: String,
    bits: List<Boolean>,
    activeColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = ForgeTextPrimary
            )
            Text(
                text = statLabel,
                style = MaterialTheme.typography.labelSmall,
                color = activeColor
            )
        }
        val emptyCellColor = ForgeIconTileBackground
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            val cols = 10
            val rows = 3
            val gap = 4.dp.toPx()
            val cellW = ((size.width - gap * (cols - 1)) / cols).coerceAtLeast(4.dp.toPx())
            val cellH = ((size.height - gap * (rows - 1)) / rows).coerceAtLeast(4.dp.toPx())
            val r = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            for (i in 0 until (cols * rows)) {
                val row = i / cols
                val col = i % cols
                val active = bits.getOrNull(i) == true
                drawRoundRect(
                    color = if (active) activeColor else emptyCellColor,
                    topLeft = Offset(col * (cellW + gap), row * (cellH + gap)),
                    size = Size(cellW, cellH),
                    cornerRadius = r
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DataQuickLogDialog(
    metric: WeeklyTrackerMetric,
    onSave: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    val parsed = input.trim().toFloatOrNull()?.takeIf { it > 0f }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log ${metric.displayName}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (metric.quickPresets.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        metric.quickPresets.forEach { preset ->
                            val fmt = if (metric.isInteger) preset.roundToInt().toString() else "%.1f".format(preset)
                            ForgeActionButton(
                                text = "+$fmt ${metric.unitLabel}",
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
                    label = { Text("Custom (${metric.unitLabel})") },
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

private fun formatTonnage(tonnage: Double): String {
    return if (tonnage >= 10_000) {
        "%.1fk".format(tonnage / 1000.0)
    } else {
        "%,d".format(tonnage.toInt())
    }
}
