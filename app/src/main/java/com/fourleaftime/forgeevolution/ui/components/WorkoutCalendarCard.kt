package com.fourleaftime.forgeevolution.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale as ComposeLocale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fourleaftime.forgeevolution.shared.data.local.SessionVolumeSummaryRow
import com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayEntity
import com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayWithExercises
import com.fourleaftime.forgeevolution.ui.theme.ForgeBorderSubtle
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorder
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonSurface
import com.fourleaftime.forgeevolution.ui.theme.ForgeCardBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeEmerald
import com.fourleaftime.forgeevolution.ui.theme.ForgeEvolutionTheme
import com.fourleaftime.forgeevolution.ui.theme.ForgeIconTileBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeIconTintActive
import com.fourleaftime.forgeevolution.ui.theme.ForgeObsidian
import com.fourleaftime.forgeevolution.ui.theme.ForgePrimaryAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeSelectedCardBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeTextMuted
import com.fourleaftime.forgeevolution.ui.theme.ForgeTextPrimary
import com.fourleaftime.forgeevolution.ui.theme.ForgeTextSecondary
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit

/**
 * Projects an active training cycle across calendar dates and overlays completed past workouts.
 */
internal fun projectProgramDayForDate(
    date: LocalDate,
    today: LocalDate,
    todayCycleIndex: Int,
    programDays: List<WorkoutDayWithExercises>
): Pair<Int, WorkoutDayWithExercises>? {
    if (programDays.isEmpty()) return null
    val deltaDays = ChronoUnit.DAYS.between(today, date).toInt()
    val size = programDays.size
    val idx = ((todayCycleIndex + deltaDays) % size + size) % size
    return idx to programDays[idx]
}

/**
 * Interactive Workout Schedule Calendar giving an overview of completed days and upcoming
 * scheduled workouts / rest days in both a compact 7-day strip and an expandable Month grid.
 */
@Composable
fun WorkoutCalendarCard(
    programDays: List<WorkoutDayWithExercises>,
    recentSessions: List<SessionVolumeSummaryRow>,
    selectedDayIndex: Int,
    onSelectProgramDayIndex: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onHide: (() -> Unit)? = null,
    today: LocalDate = remember { LocalDate.now() }
) {
    if (programDays.isEmpty()) return

    var isMonthExpanded by remember { mutableStateOf(true) }
    var visibleMonth by remember(today) { mutableStateOf(YearMonth.from(today)) }
    var selectedDate by remember(today) { mutableStateOf(today) }

    val locale = ComposeLocale.current.platformLocale
    val monthYearFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMMM yyyy", locale) }
    val shortDateFormatter = remember(locale) { DateTimeFormatter.ofPattern("EEE, MMM d", locale) }

    val zone = remember { ZoneId.systemDefault() }
    val completedByDate = remember(recentSessions) {
        recentSessions.groupBy { session ->
            Instant.ofEpochMilli(session.startTimeEpoch).atZone(zone).toLocalDate()
        }
    }

    // Align today's cycle index using the most recent completed session if it matches a day in this program,
    // otherwise align cleanly to day-of-week (Mon = D1).
    val todayCycleIndex = remember(programDays, recentSessions, today) {
        val lastSession = recentSessions.firstOrNull()
        val matchedIdx = lastSession?.let { s ->
            val match = programDays.indexOfFirst { d ->
                !d.day.isRestDay && d.day.name.equals(s.title, ignoreCase = true)
            }
            if (match >= 0) {
                val sessionDate = Instant.ofEpochMilli(s.startTimeEpoch).atZone(zone).toLocalDate()
                val daysSince = ChronoUnit.DAYS.between(sessionDate, today).toInt().coerceAtLeast(0)
                (match + daysSince) % programDays.size
            } else null
        }
        matchedIdx ?: ((today.dayOfWeek.value - 1) % programDays.size)
    }

    val selectedProjection = remember(selectedDate, today, todayCycleIndex, programDays) {
        projectProgramDayForDate(selectedDate, today, todayCycleIndex, programDays)
    }
    val completedOnSelected = completedByDate[selectedDate].orEmpty()
    val trainingDaysPerCycle = remember(programDays) { programDays.count { !it.day.isRestDay } }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ForgeCardBackground),
        border = BorderStroke(1.dp, ForgeBorderSubtle),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Row: Title + Month Navigation + Week/Month Toggle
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
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ForgeIconTileBackground),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = ForgeIconTintActive,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (isMonthExpanded) visibleMonth.format(monthYearFormatter) else "Upcoming 7 Days",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ForgeTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$trainingDaysPerCycle workouts / ${programDays.size}-day cycle",
                            style = MaterialTheme.typography.labelSmall,
                            color = ForgeTextSecondary,
                            maxLines = 1
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (isMonthExpanded) {
                        ForgeIconActionButton(
                            onClick = { visibleMonth = visibleMonth.minusMonths(1) },
                            icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Previous month",
                            size = 30.dp,
                            iconSize = 18.dp,
                            shape = CircleShape
                        )
                        ForgeIconActionButton(
                            onClick = { visibleMonth = visibleMonth.plusMonths(1) },
                            icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Next month",
                            size = 30.dp,
                            iconSize = 18.dp,
                            shape = CircleShape
                        )
                    }
                    ForgeActionButton(
                        text = if (isMonthExpanded) "7-Day" else "Month",
                        onClick = {
                            isMonthExpanded = !isMonthExpanded
                            if (isMonthExpanded) {
                                visibleMonth = YearMonth.from(selectedDate)
                            }
                        },
                        shape = CircleShape,
                        horizontalPadding = 10.dp,
                        verticalPadding = 5.dp
                    )
                    if (onHide != null) {
                        ForgeActionButton(
                            text = "Hide",
                            onClick = onHide,
                            contentColor = ForgeTextSecondary,
                            shape = CircleShape,
                            horizontalPadding = 9.dp,
                            verticalPadding = 5.dp
                        )
                    }
                }
            }

            if (isMonthExpanded) {
                // Full Month Grid (Sun..Sat)
                val dayHeaders = listOf("S", "M", "T", "W", "T", "F", "S")
                Row(modifier = Modifier.fillMaxWidth()) {
                    dayHeaders.forEach { label ->
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = ForgeTextMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                val firstOfMonth = visibleMonth.atDay(1)
                val leadingBlanks = firstOfMonth.dayOfWeek.value % 7 // Sunday = 0, Monday = 1 ... Saturday = 6
                val daysInMonth = visibleMonth.lengthOfMonth()
                val totalCells = ((leadingBlanks + daysInMonth + 6) / 7) * 7

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    (0 until totalCells step 7).forEach { weekStart ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (offset in 0 until 7) {
                                val cellIndex = weekStart + offset
                                val dayNum = cellIndex - leadingBlanks + 1
                                if (dayNum !in 1..daysInMonth) {
                                    Spacer(modifier = Modifier.weight(1f))
                                } else {
                                    val date = visibleMonth.atDay(dayNum)
                                    val isToday = date == today
                                    val isSelected = date == selectedDate
                                    val isPast = date.isBefore(today)
                                    val completed = !completedByDate[date].isNullOrEmpty()
                                    val projected = if (!isPast) {
                                        projectProgramDayForDate(date, today, todayCycleIndex, programDays)
                                    } else null
                                    val isScheduledWorkout = projected != null && !projected.second.day.isRestDay

                                    CalendarMonthCell(
                                        dayNumber = dayNum,
                                        isToday = isToday,
                                        isSelected = isSelected,
                                        isPast = isPast,
                                        isCompleted = completed,
                                        isScheduledWorkout = isScheduledWorkout,
                                        onClick = {
                                            selectedDate = date
                                            projected?.let { (idx, _) ->
                                                if (idx != selectedDayIndex) {
                                                    onSelectProgramDayIndex(idx)
                                                }
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Compact 7-Day Upcoming Strip (Today + Next 6 Days)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (0L..6L).forEach { dayOffset ->
                        val date = today.plusDays(dayOffset)
                        val isToday = dayOffset == 0L
                        val isSelected = date == selectedDate
                        val completed = !completedByDate[date].isNullOrEmpty()
                        val projected = projectProgramDayForDate(date, today, todayCycleIndex, programDays)
                        val daySpec = projected?.second?.day
                        val isRest = daySpec?.isRestDay == true
                        val shortTag = when {
                            daySpec == null -> ""
                            isRest -> "Rest"
                            else -> daySpec.name.substringBefore(" ·").take(7)
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedDate = date
                                    projected?.let { (idx, _) ->
                                        onSelectProgramDayIndex(idx)
                                    }
                                },
                            color = if (isSelected) ForgeSelectedCardBackground else ForgeIconTileBackground,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = when {
                                    isSelected -> ForgePrimaryAccent
                                    isToday -> ForgePrimaryAccent.copy(alpha = 0.55f)
                                    else -> ForgeBorderSubtle
                                }
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale).take(3),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isToday) ForgePrimaryAccent else ForgeTextSecondary,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${date.dayOfMonth}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ForgeTextPrimary
                                )
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                completed -> ForgeEmerald
                                                !isRest -> ForgePrimaryAccent
                                                else -> ForgeBorderSubtle
                                            }
                                        )
                                )
                                Text(
                                    text = shortTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isRest) ForgeTextMuted else ForgeTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = ForgeBorderSubtle)

            // Selected Date Overview Banner
            val dateLabel = when (selectedDate) {
                today -> "Today · ${selectedDate.format(shortDateFormatter)}"
                today.plusDays(1) -> "Tomorrow · ${selectedDate.format(shortDateFormatter)}"
                else -> selectedDate.format(shortDateFormatter)
            }
            val overviewTitle: String
            val overviewMeta: String
            val dotColor: Color

            when {
                completedOnSelected.isNotEmpty() -> {
                    val first = completedOnSelected.first()
                    overviewTitle = first.title
                    overviewMeta = "Completed · ${first.completedSets} sets logged"
                    dotColor = ForgeEmerald
                }
                selectedDate.isBefore(today) -> {
                    overviewTitle = "No Workout Logged"
                    overviewMeta = "Rest or unlogged day"
                    dotColor = ForgeTextMuted
                }
                selectedProjection != null -> {
                    val dayWithEx = selectedProjection.second
                    if (dayWithEx.day.isRestDay) {
                        overviewTitle = dayWithEx.day.name
                        overviewMeta = "Scheduled recovery · Light walking or mobility"
                        dotColor = ForgeTextMuted
                    } else {
                        val totalSets = dayWithEx.exercises.sumOf { it.prescription.targetSets }
                        overviewTitle = dayWithEx.day.name
                        overviewMeta = "Upcoming · ${dayWithEx.exercises.size} exercises · $totalSets sets"
                        dotColor = ForgePrimaryAccent
                    }
                }
                else -> {
                    overviewTitle = "Rest Day"
                    overviewMeta = "No scheduled session"
                    dotColor = ForgeTextMuted
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$dateLabel — $overviewTitle",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = ForgeTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = overviewMeta,
                        style = MaterialTheme.typography.labelSmall,
                        color = ForgeTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (selectedDate != today) {
                    Text(
                        text = "Today",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = ForgePrimaryAccent,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                selectedDate = today
                                visibleMonth = YearMonth.from(today)
                                onSelectProgramDayIndex(todayCycleIndex)
                            }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }

            // Compact Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CalendarLegendDot(color = ForgeEmerald, label = "Completed")
                CalendarLegendDot(color = ForgePrimaryAccent, label = "Upcoming Workout")
                CalendarLegendDot(color = ForgeBorderSubtle, label = "Rest")
            }
        }
    }
}

@Composable
private fun CalendarMonthCell(
    dayNumber: Int,
    isToday: Boolean,
    isSelected: Boolean,
    isPast: Boolean,
    isCompleted: Boolean,
    isScheduledWorkout: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        isSelected -> ForgeSelectedCardBackground
        isToday -> ForgeIconTileBackground
        else -> Color.Transparent
    }
    val borderColor = when {
        isSelected -> ForgePrimaryAccent
        isToday -> ForgePrimaryAccent.copy(alpha = 0.55f)
        else -> Color.Transparent
    }

    Box(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .then(
                if (borderColor != Color.Transparent) {
                    Modifier.border(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(10.dp)
                    )
                } else Modifier
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "$dayNumber",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                color = when {
                    isToday -> ForgePrimaryAccent
                    isSelected -> ForgeTextPrimary
                    isPast -> ForgeTextMuted
                    else -> ForgeTextPrimary.copy(alpha = 0.90f)
                }
            )
            val dotColor = when {
                isCompleted -> ForgeEmerald
                isScheduledWorkout -> ForgePrimaryAccent
                !isPast -> ForgeBorderSubtle
                else -> Color.Transparent
            }
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
    }
}

@Composable
private fun CalendarLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ForgeTextSecondary
        )
    }
}

@Preview(name = "Workout Schedule Calendar (Month)", widthDp = 390)
@Composable
private fun WorkoutCalendarPreview() {
    val sampleDays = listOf(
        WorkoutDayWithExercises(WorkoutDayEntity(1, 1, 1, "Upper A · Push & Pull", false), emptyList()),
        WorkoutDayWithExercises(WorkoutDayEntity(2, 1, 2, "Lower A · Quad Focus", false), emptyList()),
        WorkoutDayWithExercises(WorkoutDayEntity(3, 1, 3, "Active Recovery / Rest", true), emptyList()),
        WorkoutDayWithExercises(WorkoutDayEntity(4, 1, 4, "Upper B · Shoulders & Back", false), emptyList()),
        WorkoutDayWithExercises(WorkoutDayEntity(5, 1, 5, "Lower B · Posterior Chain", false), emptyList()),
        WorkoutDayWithExercises(WorkoutDayEntity(6, 1, 6, "Rest Day", true), emptyList()),
        WorkoutDayWithExercises(WorkoutDayEntity(7, 1, 7, "Rest Day", true), emptyList())
    )
    val today = LocalDate.of(2026, 12, 29)
    val zone = ZoneId.systemDefault()
    val sampleSessions = listOf(
        SessionVolumeSummaryRow(1, "Upper A · Push & Pull", today.minusDays(2).atTime(9, 0).atZone(zone).toInstant().toEpochMilli(), null, 18, 18400.0),
        SessionVolumeSummaryRow(2, "Lower A · Quad Focus", today.minusDays(1).atTime(9, 0).atZone(zone).toInstant().toEpochMilli(), null, 18, 22100.0)
    )
    ForgeEvolutionTheme(darkTheme = true) {
        Surface(color = ForgeObsidian) {
            Box(modifier = Modifier.padding(14.dp)) {
                WorkoutCalendarCard(
                    programDays = sampleDays,
                    recentSessions = sampleSessions,
                    selectedDayIndex = 2,
                    onSelectProgramDayIndex = {},
                    today = today
                )
            }
        }
    }
}
