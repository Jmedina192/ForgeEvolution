package com.fourleaftime.forgeevolution.ui.screens.onboarding

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fourleaftime.forgeevolution.data.coach.AttachedPhysiquePhoto
import com.fourleaftime.forgeevolution.data.coach.ForgeAiProgramArchitect
import com.fourleaftime.forgeevolution.data.coach.PhysiqueAnalysisResult
import com.fourleaftime.forgeevolution.shared.domain.engine.GeneratedProgramPlan
import com.fourleaftime.forgeevolution.shared.domain.engine.ProgramGenerationConfig
import com.fourleaftime.forgeevolution.shared.domain.engine.SplitPreference
import com.fourleaftime.forgeevolution.shared.model.BodyRegion
import com.fourleaftime.forgeevolution.shared.model.CoachEngineMode
import com.fourleaftime.forgeevolution.shared.model.MuscleGroup
import com.fourleaftime.forgeevolution.shared.model.MusclePriority
import com.fourleaftime.forgeevolution.shared.model.ProgressionScheme
import com.fourleaftime.forgeevolution.shared.model.RirCycling
import com.fourleaftime.forgeevolution.shared.model.SetRirPattern
import com.fourleaftime.forgeevolution.shared.model.TrainingArchetype
import com.fourleaftime.forgeevolution.shared.model.TrainingDensity
import com.fourleaftime.forgeevolution.shared.model.TrainingGoal
import com.fourleaftime.forgeevolution.ui.components.CircularRirBadge
import com.fourleaftime.forgeevolution.ui.components.CoachAvatarBadge
import com.fourleaftime.forgeevolution.ui.components.ExerciseThumbnail
import com.fourleaftime.forgeevolution.ui.components.ForgeActionButton
import com.fourleaftime.forgeevolution.ui.components.ForgeIconCatalog
import com.fourleaftime.forgeevolution.ui.components.MiniMuscleBadgeCanvas
import com.fourleaftime.forgeevolution.ui.components.SplitDiagramCanvas
import com.fourleaftime.forgeevolution.ui.theme.ForgeAmber
import com.fourleaftime.forgeevolution.ui.theme.ForgeAmberContainer
import com.fourleaftime.forgeevolution.ui.theme.ForgeBorderSubtle
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorder
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorderAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonSurface
import com.fourleaftime.forgeevolution.ui.theme.ForgeCardBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeEmerald
import com.fourleaftime.forgeevolution.ui.theme.ForgeIconTintActive
import com.fourleaftime.forgeevolution.ui.theme.ForgeIconTileBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeOnPrimary
import com.fourleaftime.forgeevolution.ui.theme.ForgePrimaryAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeSelectedCardBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeSteelBlue
import com.fourleaftime.forgeevolution.ui.theme.ForgeSurfaceHigh
import com.fourleaftime.forgeevolution.ui.theme.ForgeTextPrimary
import com.fourleaftime.forgeevolution.ui.theme.ForgeTextSecondary
import kotlinx.coroutines.delay

val ProgramAccentSwatches = listOf(
    "#EF4444" to Color(0xFFEF4444),
    "#10B981" to Color(0xFF10B981),
    "#F59E0B" to Color(0xFFF59E0B),
    "#22C55E" to Color(0xFF22C55E),
    "#22D3EE" to Color(0xFF22D3EE),
    "#A855F7" to Color(0xFFA855F7)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrainingStyleStep(
    selected: TrainingArchetype,
    onSelect: (TrainingArchetype) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "What kind of workout style are you looking for?",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "Pick how you want to train — this shapes your exercise selection, muscle emphasis, and progression.",
            style = MaterialTheme.typography.bodySmall,
            color = ForgeTextSecondary
        )
        Spacer(modifier = Modifier.height(2.dp))
        TrainingArchetype.entries.forEach { archetype ->
            val isSelected = selected == archetype
            Surface(
                onClick = { onSelect(archetype) },
                color = if (isSelected) ForgeSelectedCardBackground else ForgeCardBackground,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) ForgePrimaryAccent else ForgeButtonBorder
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = archetype.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) ForgePrimaryAccent else ForgeTextPrimary
                        )
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(ForgePrimaryAccent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = ForgeOnPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = archetype.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = ForgeTextSecondary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        archetype.emphasizedMuscles.take(5).forEach { muscle ->
                            Surface(
                                color = ForgeIconTileBackground,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) ForgeButtonBorderAccent else ForgeBorderSubtle
                                ),
                                shape = CircleShape
                            ) {
                                Text(
                                    text = muscle.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) ForgePrimaryAccent else ForgeTextSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GoalStep(
    selected: TrainingGoal,
    onSelect: (TrainingGoal) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("What is your primary goal?", style = MaterialTheme.typography.headlineMedium)
        TrainingGoal.entries.forEach { goal ->
            SelectableOptionCard(
                title = goal.displayName,
                subtitle = goal.summary,
                selected = selected == goal,
                onClick = { onSelect(goal) }
            )
        }
    }
}

@Composable
fun FrequencyStep(
    trainingDays: Int,
    cycleLengthDays: Int,
    onTrainingDaysChange: (Int) -> Unit,
    onCycleLengthChange: (Int) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "How many times per cycle would you like to train?",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            FilledTonalIconButton(
                onClick = { onTrainingDaysChange((trainingDays - 1).coerceAtLeast(1)) },
                modifier = Modifier.size(52.dp)
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Decrease frequency")
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$trainingDays",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = if (cycleLengthDays == 7) "times per week" else "workouts / $cycleLengthDays days",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            FilledTonalIconButton(
                onClick = { onTrainingDaysChange((trainingDays + 1).coerceAtMost(minOf(7, cycleLengthDays))) },
                modifier = Modifier.size(52.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Increase frequency")
            }
        }

        // Optional Non-Weekly Micro-Cycle control (7–14 days)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Micro-Cycle Length", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (cycleLengthDays == 7) "Standard 7-day week" else "Custom $cycleLengthDays-day rotation",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalIconButton(
                        onClick = { onCycleLengthChange((cycleLengthDays - 1).coerceAtLeast(7)) },
                        modifier = Modifier.size(32.dp)
                    ) { Icon(Icons.Rounded.Remove, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    Text("$cycleLengthDays d", style = MaterialTheme.typography.titleMedium, color = ForgeAmber)
                    FilledTonalIconButton(
                        onClick = { onCycleLengthChange((cycleLengthDays + 1).coerceAtMost(14)) },
                        modifier = Modifier.size(32.dp)
                    ) { Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp)) }
                }
            }
        }
    }
}

@Composable
fun SplitStep(
    selected: SplitPreference,
    onSelect: (SplitPreference) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("How do you prefer to structure your training?", style = MaterialTheme.typography.headlineMedium)
        SplitPreference.entries.forEach { split ->
            SelectableOptionCard(
                title = split.displayName,
                subtitle = split.subtitle,
                selected = selected == split,
                onClick = { onSelect(split) },
                leadingContent = {
                    SplitDiagramCanvas(
                        split = split,
                        modifier = Modifier.size(width = 34.dp, height = 42.dp)
                    )
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TimeBudgetStep(
    config: ProgramGenerationConfig,
    onConfigChange: (ProgramGenerationConfig) -> Unit
) {
    val buckets = listOf(
        20 to "Up to 20 minutes",
        35 to "20 to 40 minutes",
        55 to "40 to 60 minutes",
        75 to "60 to 90 minutes",
        105 to "90 to 120 minutes",
        130 to "Over 120 minutes"
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("How much time would you like to budget per session?", style = MaterialTheme.typography.headlineMedium)

        buckets.forEach { (minutes, label) ->
            SelectableOptionCard(
                title = label,
                subtitle = null,
                selected = config.sessionDurationCapMinutes == minutes,
                onClick = { onConfigChange(config.copy(sessionDurationCapMinutes = minutes)) }
            )
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Customize time per day", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (config.customizeTimePerDay) "Set custom duration for each workout" else "Keep each day consistent",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = config.customizeTimePerDay,
                        onCheckedChange = { onConfigChange(config.copy(customizeTimePerDay = it)) },
                        colors = SwitchDefaults.colors(checkedTrackColor = ForgeAmber)
                    )
                }

                if (config.customizeTimePerDay) {
                    repeat(config.trainingDaysPerCycle) { idx ->
                        val dayMins = config.perDayDurationMinutes[idx] ?: config.sessionDurationCapMinutes
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Workout ${('A' + idx)}", style = MaterialTheme.typography.bodyLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(30, 45, 60, 75, 90).forEach { opt ->
                                    FilterChip(
                                        selected = dayMins == opt,
                                        onClick = {
                                            onConfigChange(
                                                config.copy(
                                                    perDayDurationMinutes = config.perDayDurationMinutes + (idx to opt)
                                                )
                                            )
                                        },
                                        label = { Text("${opt}m") }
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
fun TrainingDensityStep(
    selected: TrainingDensity,
    onSelect: (TrainingDensity) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Do you prefer a higher or lower training density within your workouts?", style = MaterialTheme.typography.headlineMedium)
        TrainingDensity.entries.forEach { density ->
            SelectableOptionCard(
                title = density.displayName,
                subtitle = density.subtitle,
                selected = selected == density,
                onClick = { onSelect(density) }
            )
        }
    }
}

@Composable
fun RepProgressionStep(
    selected: ProgressionScheme,
    onSelect: (ProgressionScheme) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("How do you prefer your rep ranges to update each week?", style = MaterialTheme.typography.headlineMedium)
        ProgressionScheme.entries.forEach { scheme ->
            SelectableOptionCard(
                title = scheme.displayName,
                subtitle = scheme.description,
                selected = selected == scheme,
                onClick = { onSelect(scheme) }
            )
        }
    }
}

@Composable
fun WeekRirStep(
    selected: RirCycling,
    onSelect: (RirCycling) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("How do you prefer your RIR targets to change from week to week?", style = MaterialTheme.typography.headlineMedium)
        RirCycling.entries.forEach { mode ->
            SelectableOptionCard(
                title = mode.displayName,
                subtitle = mode.description,
                selected = selected == mode,
                onClick = { onSelect(mode) }
            )
        }
    }
}

@Composable
fun SetRirStep(
    selected: SetRirPattern,
    onSelect: (SetRirPattern) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("How do you prefer your RIR targets to change from set to set?", style = MaterialTheme.typography.headlineMedium)
        SetRirPattern.entries.forEach { pattern ->
            SelectableOptionCard(
                title = pattern.displayName,
                subtitle = pattern.description,
                selected = selected == pattern,
                onClick = { onSelect(pattern) }
            )
        }
    }
}

@Composable
fun MuscleFocusStep(
    priorities: Map<MuscleGroup, MusclePriority>,
    onChangePriority: (MuscleGroup, MusclePriority) -> Unit
) {
    val upperMuscles = remember { MuscleGroup.entries.filter { it.region == BodyRegion.UPPER } }
    val lowerMuscles = remember { MuscleGroup.entries.filter { it.region == BodyRegion.LOWER } }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Which muscles should get more or less focus?", style = MaterialTheme.typography.headlineMedium)

        Text(
            text = "Upper",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )
        upperMuscles.forEach { muscle ->
            MuscleFocusVisualRow(
                muscle = muscle,
                priority = priorities[muscle] ?: MusclePriority.NORMAL,
                onSelect = { onChangePriority(muscle, it) }
            )
        }

        Text(
            text = "Lower",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp)
        )
        lowerMuscles.forEach { muscle ->
            MuscleFocusVisualRow(
                muscle = muscle,
                priority = priorities[muscle] ?: MusclePriority.NORMAL,
                onSelect = { onChangePriority(muscle, it) }
            )
        }
    }
}

@Composable
private fun MuscleFocusVisualRow(
    muscle: MuscleGroup,
    priority: MusclePriority,
    onSelect: (MusclePriority) -> Unit
) {
    val highlight = when (priority) {
        MusclePriority.EMPHASIZE -> ForgeAmber
        MusclePriority.DEPRIORITIZE -> Color(0xFF64748B)
        MusclePriority.NORMAL -> ForgeSteelBlue
    }
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            width = if (priority != MusclePriority.NORMAL) 1.25.dp else 1.dp,
            color = if (priority == MusclePriority.EMPHASIZE) ForgeAmber.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                MiniMuscleBadgeCanvas(
                    muscle = muscle,
                    accentColor = highlight,
                    modifier = Modifier.size(width = 36.dp, height = 44.dp)
                )
                Column {
                    Text(muscle.displayName, style = MaterialTheme.typography.titleMedium)
                    if (priority != MusclePriority.NORMAL) {
                        Text(
                            text = priority.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = highlight
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable {
                            onSelect(if (priority == MusclePriority.DEPRIORITIZE) MusclePriority.NORMAL else MusclePriority.DEPRIORITIZE)
                        },
                    color = if (priority == MusclePriority.DEPRIORITIZE) Color.White else ForgeSurfaceHigh,
                    shape = CircleShape
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.ThumbDown,
                            contentDescription = "Less focus ${muscle.displayName}",
                            tint = if (priority == MusclePriority.DEPRIORITIZE) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable {
                            onSelect(if (priority == MusclePriority.EMPHASIZE) MusclePriority.NORMAL else MusclePriority.EMPHASIZE)
                        },
                    color = if (priority == MusclePriority.EMPHASIZE) ForgeAmber else ForgeSurfaceHigh,
                    shape = CircleShape
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.ThumbUp,
                            contentDescription = "More focus ${muscle.displayName}",
                            tint = if (priority == MusclePriority.EMPHASIZE) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DeloadStep(
    includeDeload: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Would you like to add a deload to your program block?", style = MaterialTheme.typography.headlineMedium)

        Card(
            onClick = { onToggle(!includeDeload) },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(
                width = if (includeDeload) 1.5.dp else 1.dp,
                color = if (includeDeload) Color.White else MaterialTheme.colorScheme.outlineVariant
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.NightsStay, contentDescription = null, tint = ForgeSteelBlue, modifier = Modifier.size(28.dp))
                    Switch(
                        checked = includeDeload,
                        onCheckedChange = onToggle,
                        colors = SwitchDefaults.colors(checkedTrackColor = ForgeAmber)
                    )
                }
                Text("Deload Week", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "This program's training block will end with a lighter week to dissipate fatigue and prime recovery for the next phase (Recommended).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun Capabilities7Step(
    config: ProgramGenerationConfig,
    onConfigChange: (ProgramGenerationConfig) -> Unit
) {
    val questions = listOf(
        Triple("Can you do at least 5 strict, unassisted pull-ups or chin-ups?", config.canDo5PullUps) { v: Boolean ->
            config.copy(canDo5PullUps = v, canDo10PullUps = if (!v) false else config.canDo10PullUps)
        },
        Triple("Can you do at least 10 strict, unassisted pull-ups or chin-ups?", config.canDo10PullUps) { v: Boolean ->
            config.copy(canDo10PullUps = v, canDo5PullUps = if (v) true else config.canDo5PullUps)
        },
        Triple("Can you perform at least 10 bodyweight dips?", config.canDo10Dips) { v: Boolean ->
            config.copy(canDo10Dips = v)
        },
        Triple("Can you do at least 15 strict bodyweight push-ups?", config.canDo15PushUps) { v: Boolean ->
            config.copy(canDo15PushUps = v)
        },
        Triple("Can you bench press a barbell for at least 10 reps?", config.canBarbellBench) { v: Boolean ->
            config.copy(canBarbellBench = v)
        },
        Triple("Can you back squat a barbell for at least 10 reps?", config.canBarbellSquat) { v: Boolean ->
            config.copy(canBarbellSquat = v)
        },
        Triple("Can you overhead press (shoulder press) a barbell for at least 10 reps?", config.canBarbellOhp) { v: Boolean ->
            config.copy(canBarbellOhp = v)
        }
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("A few questions about your experience with the following exercises", style = MaterialTheme.typography.headlineMedium)
        questions.forEach { (prompt, checked, updater) ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onConfigChange(updater(!checked)) },
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f).padding(end = 10.dp)
                    )
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { onConfigChange(updater(it)) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Color.White,
                            checkmarkColor = Color.Black
                        )
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgramAppearanceStep(
    programName: String,
    accentHex: String,
    iconKey: String,
    onNameChange: (String) -> Unit,
    onColorChange: (String) -> Unit,
    onIconChange: (String) -> Unit
) {
    val activeAccent = ProgramAccentSwatches.firstOrNull { it.first == accentHex }?.second ?: ForgeAmber

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Name and style your program", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = programName,
            onValueChange = onNameChange,
            label = { Text("Program Name") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Color", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ProgramAccentSwatches.forEach { (hex, color) ->
                val selected = accentHex == hex
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(color)
                        .then(
                            if (selected) Modifier.border(2.5.dp, Color.White, RoundedCornerShape(12.dp))
                            else Modifier
                        )
                        .clickable { onColorChange(hex) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = ForgeIconCatalog.resolve(iconKey),
                        contentDescription = null,
                        tint = Color.Black.copy(alpha = 0.8f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Text("Icon", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ForgeIconCatalog.programIcons.forEach { (key, vector) ->
                val selected = iconKey == key
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onIconChange(key) },
                    color = if (selected) activeAccent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) activeAccent else MaterialTheme.colorScheme.outlineVariant
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = vector,
                            contentDescription = key,
                            tint = if (selected) activeAccent else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiCoachBriefStep(
    config: ProgramGenerationConfig,
    coachEngineMode: CoachEngineMode,
    onToggleTag: (String) -> Unit,
    onBriefChange: (String) -> Unit,
    onOpenEnginePicker: () -> Unit,
    attachedPhotos: List<AttachedPhysiquePhoto> = emptyList(),
    isAnalyzingPhotos: Boolean = false,
    physiqueAnalysis: PhysiqueAnalysisResult? = null,
    onAddPhotos: (List<Uri>) -> Unit = {},
    onRemovePhoto: (Long) -> Unit = {},
    onAnalyzePhotos: () -> Unit = {},
    onToggleEmphasizeMuscle: (MuscleGroup) -> Unit = {}
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 3)
    ) { uris ->
        if (uris.isNotEmpty()) {
            onAddPhotos(uris)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Coach header + engine pill
        Surface(
            color = ForgeCardBackground,
            border = BorderStroke(1.dp, ForgeButtonBorderAccent),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        CoachAvatarBadge(size = 36.dp)
                        Column {
                            Text(
                                text = "AI PROGRAM ARCHITECT",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = ForgePrimaryAccent
                            )
                            Text(
                                text = coachEngineMode.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = ForgeTextPrimary
                            )
                        }
                    }
                    ForgeActionButton(
                        text = "Switch",
                        onClick = onOpenEnginePicker,
                        contentColor = ForgeAmber,
                        borderColor = ForgeButtonBorderAccent,
                        horizontalPadding = 10.dp,
                        verticalPadding = 5.dp,
                        shape = CircleShape
                    )
                }
                Text(
                    text = "Share your focus areas, notes, or optional physique photos—I'll customize your ${config.trainingArchetype.displayName} split specifically around where you want to grow.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ForgeTextSecondary
                )
            }
        }

        // Optional Physique Photo Weak-Point Assessment Card
        Surface(
            color = ForgeCardBackground,
            border = BorderStroke(
                width = 1.dp,
                color = if (physiqueAnalysis?.usedRealVision == true) ForgeEmerald.copy(alpha = 0.65f) else ForgeBorderSubtle
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Physique Check (Optional)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ForgeTextPrimary
                        )
                        Text(
                            text = "Upload up to 3 photos so AI can spot lagging muscles & boost their sets.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ForgeTextSecondary
                        )
                    }
                }

                // Selected photo thumbnails
                if (attachedPhotos.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(attachedPhotos, key = { it.id }) { photo ->
                            Box(
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, ForgeButtonBorder, RoundedCornerShape(12.dp))
                            ) {
                                Image(
                                    bitmap = photo.bitmap.asImageBitmap(),
                                    contentDescription = photo.poseLabel,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Surface(
                                    color = Color.Black.copy(alpha = 0.68f),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(4.dp)
                                ) {
                                    Text(
                                        text = photo.poseLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                                Surface(
                                    onClick = { onRemovePhoto(photo.id) },
                                    color = Color.Black.copy(alpha = 0.72f),
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(22.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Remove photo",
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ForgeActionButton(
                        text = if (attachedPhotos.isEmpty()) "Upload Photos" else "Add / Change (${attachedPhotos.size}/3)",
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        leadingIcon = Icons.Rounded.AddPhotoAlternate,
                        enabled = !isAnalyzingPhotos,
                        horizontalPadding = 12.dp,
                        verticalPadding = 7.dp
                    )

                    if (attachedPhotos.isNotEmpty()) {
                        ForgeActionButton(
                            text = if (isAnalyzingPhotos) "Analyzing…" else "Analyze Weak Points",
                            onClick = onAnalyzePhotos,
                            leadingIcon = Icons.Rounded.AutoAwesome,
                            enabled = !isAnalyzingPhotos,
                            contentColor = ForgeAmber,
                            iconTint = ForgeAmber,
                            borderColor = ForgeButtonBorderAccent,
                            containerColor = ForgeAmberContainer,
                            horizontalPadding = 12.dp,
                            verticalPadding = 7.dp
                        )
                    }
                }

                if (isAnalyzingPhotos) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = ForgeAmber
                        )
                        Text(
                            text = "AI Coach is reviewing muscular balance & weak points…",
                            style = MaterialTheme.typography.labelSmall,
                            color = ForgeTextSecondary
                        )
                    }
                }

                physiqueAnalysis?.let { result ->
                    Surface(
                        color = if (result.usedRealVision) ForgeEmerald.copy(alpha = 0.10f) else ForgeButtonSurface,
                        border = BorderStroke(
                            1.dp,
                            if (result.usedRealVision) ForgeEmerald.copy(alpha = 0.45f) else ForgeBorderSubtle
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (result.usedRealVision) "✓ ${result.engineBadge}" else result.engineBadge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (result.usedRealVision) ForgeEmerald else ForgeAmber
                            )
                            Text(
                                text = result.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = ForgeTextPrimary
                            )
                            if (result.lackingMuscles.isNotEmpty()) {
                                Text(
                                    text = "BOOSTED IN YOUR PLAN (TAP TO TOGGLE)",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ForgeTextSecondary
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    result.lackingMuscles.forEach { mg ->
                                        val boosted = config.musclePriorities[mg] == MusclePriority.EMPHASIZE
                                        ForgeActionButton(
                                            text = if (boosted) "+ ${mg.displayName}" else mg.displayName,
                                            onClick = { onToggleEmphasizeMuscle(mg) },
                                            contentColor = if (boosted) ForgeAmber else ForgeTextSecondary,
                                            borderColor = if (boosted) ForgeButtonBorderAccent else ForgeButtonBorder,
                                            containerColor = if (boosted) ForgeAmberContainer else ForgeButtonSurface,
                                            shape = CircleShape,
                                            horizontalPadding = 10.dp,
                                            verticalPadding = 5.dp
                                        )
                                    }
                                }
                            } else if (!result.usedRealVision) {
                                ForgeActionButton(
                                    text = "Switch to Vision AI",
                                    onClick = onOpenEnginePicker,
                                    contentColor = ForgeAmber,
                                    borderColor = ForgeButtonBorderAccent,
                                    containerColor = ForgeAmberContainer,
                                    horizontalPadding = 11.dp,
                                    verticalPadding = 6.dp
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Private & temporary — photos are never stored on disk.",
                    style = MaterialTheme.typography.labelSmall,
                    color = ForgeTextSecondary.copy(alpha = 0.78f)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "QUICK FOCUS & JOINT PROTECTION",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = ForgeTextSecondary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ForgeAiProgramArchitect.quickConstraintTags.forEach { tag ->
                    val selected = tag in config.aiConstraintTags
                    ForgeActionButton(
                        text = tag,
                        onClick = { onToggleTag(tag) },
                        leadingIcon = if (selected) Icons.Rounded.Check else null,
                        contentColor = if (selected) ForgeIconTintActive else ForgeTextPrimary,
                        iconTint = ForgePrimaryAccent,
                        borderColor = if (selected) ForgePrimaryAccent else ForgeButtonBorder,
                        containerColor = if (selected) ForgeAmberContainer else ForgeButtonSurface,
                        shape = CircleShape,
                        horizontalPadding = 11.dp,
                        verticalPadding = 6.dp
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "CUSTOM NOTES FOR YOUR AI COACH (OPTIONAL)",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = ForgeTextSecondary
            )
            OutlinedTextField(
                value = config.aiPersonalBrief,
                onValueChange = onBriefChange,
                placeholder = {
                    Text(
                        "e.g. \"I spar BJJ Tue/Thu nights, my right shoulder clicks on flat bench, and I want thicker upper back & forearms.\""
                    )
                },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun GeneratingScienceStep(
    engineBadgeLabel: String = "Offline Smart Coach",
    isAiDone: Boolean = true,
    onFinishedAnimation: () -> Unit
) {
    val stages = listOf(
        "Experience & recovery profile",
        "Muscle prioritization & volume targets",
        "Granular equipment availability",
        "Biomechanically matched exercise selection",
        "Muscle strength & rep-range focus",
        "Time efficiency & training density",
        "Periodization & deload structure",
        "AI Coach personalizing lifts ($engineBadgeLabel)"
    )
    var completedCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        // Animate first 7 science stages quickly; hold stage 8 until real AI architect finishes
        for (i in 1 until stages.size) {
            delay(190L)
            completedCount = i
        }
    }

    LaunchedEffect(completedCount, isAiDone) {
        if (completedCount >= stages.size - 1 && isAiDone) {
            completedCount = stages.size
            delay(260L)
            onFinishedAnimation()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = "Building your unique AI-powered program",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(6.dp))

        stages.forEachIndexed { idx, label ->
            val done = idx < completedCount
            val inProgress = idx == completedCount
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (done || inProgress) Color.White else ForgeSurfaceHigh)
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (done || inProgress) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                    )
                }

                when {
                    done -> Surface(
                        modifier = Modifier.size(24.dp),
                        shape = CircleShape,
                        color = Color.White
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(15.dp))
                        }
                    }

                    inProgress -> CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = ForgeAmber
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UpcomingCyclePreviewStep(
    config: ProgramGenerationConfig,
    plan: GeneratedProgramPlan,
    onTweakWithAi: (() -> Unit)? = null
) {
    var selectedDayIdx by remember(plan) {
        mutableIntStateOf(plan.days.indexOfFirst { !it.isRestDay }.coerceAtLeast(0))
    }
    val activeAccent = ProgramAccentSwatches.firstOrNull { it.first == config.accentColorHex }?.second ?: ForgeAmber
    val selectedDay = plan.days.getOrNull(selectedDayIdx)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Column {
            Text("Upcoming program cycle", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "${plan.programName} · ${plan.trainingDaysCount} workouts / ${plan.cycleLengthDays}-day cycle" +
                    if (plan.includeDeload) " · Deload enabled" else "",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Personalized AI Coach Blueprint Card
        if (plan.aiProgramRationale.isNotBlank()) {
            Surface(
                color = ForgeCardBackground,
                border = BorderStroke(1.dp, ForgeButtonBorderAccent),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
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
                            CoachAvatarBadge(size = 28.dp)
                            Text(
                                text = plan.aiDesignedByBadge.ifBlank { "AI Coach Blueprint" },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = ForgePrimaryAccent
                            )
                        }
                        if (onTweakWithAi != null) {
                            ForgeActionButton(
                                text = "Tweak",
                                onClick = onTweakWithAi,
                                contentColor = ForgeAmber,
                                borderColor = ForgeButtonBorderAccent,
                                horizontalPadding = 9.dp,
                                verticalPadding = 4.dp,
                                shape = CircleShape
                            )
                        }
                    }
                    Text(
                        text = plan.aiProgramRationale,
                        style = MaterialTheme.typography.bodySmall,
                        color = ForgeTextPrimary
                    )
                }
            }
        }

        // Workout A | Rest | Workout B | Rest horizontal tabs
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(plan.days.size) { idx ->
                val day = plan.days[idx]
                val selected = idx == selectedDayIdx
                val tabLabel = if (day.isRestDay) "Rest" else day.name.substringBefore(" ·")
                FilterChip(
                    selected = selected,
                    onClick = { selectedDayIdx = idx },
                    label = { Text(tabLabel, maxLines = 1, softWrap = false) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = activeAccent.copy(alpha = 0.24f),
                        selectedLabelColor = activeAccent
                    )
                )
            }
        }

        if (selectedDay != null) {
            if (selectedDay.isRestDay) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(Icons.Rounded.SelfImprovement, contentDescription = null, tint = ForgeSteelBlue, modifier = Modifier.size(30.dp))
                        Column {
                            Text("Rest Day", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "No exercises planned for Day ${selectedDay.dayOrder}. Recover and grow.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                // Target Muscles horizontal carousel with mini illuminated body maps (02:56)
                if (selectedDay.targetMuscles.isNotEmpty()) {
                    Text("Target Muscles", style = MaterialTheme.typography.titleMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(selectedDay.targetMuscles, key = { it.muscleGroup.name }) { summary ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    MiniMuscleBadgeCanvas(
                                        muscle = summary.muscleGroup,
                                        accentColor = ForgeSteelBlue,
                                        modifier = Modifier.size(width = 34.dp, height = 42.dp)
                                    )
                                    Column {
                                        Text(summary.muscleGroup.displayName, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = "${summary.exerciseCount} ex · ${if (summary.totalSets % 1.0 == 0.0) summary.totalSets.toInt() else summary.totalSets} sets",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Exercise count & estimated time header
                Column {
                    Text("${selectedDay.exercises.size} Exercises", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Estimated workout time: ~${selectedDay.estimatedMinutes} min · ${selectedDay.name}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Exercise Cards with Set-by-Set Rep Ranges & Circular RIR Badges (02:56)
                selectedDay.exercises.forEach { prescription ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ExerciseThumbnail(
                                    exercise = prescription.exercise.exercise,
                                    size = 52.dp,
                                    accentColor = activeAccent
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(prescription.exercise.exercise.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${prescription.exercise.exercise.equipmentType.displayName} · ${prescription.restSeconds}s rest",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Per-set rows (1: 7–9 reps  [2], 2: 7–9 reps [1], ...)
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                prescription.setTargets.forEach { setTarget ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text(
                                                text = "${setTarget.setNumber}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.width(16.dp)
                                            )
                                            Text(
                                                text = "${setTarget.repRangeMin}–${setTarget.repRangeMax} reps",
                                                style = MaterialTheme.typography.bodyLarge
                                            )
                                        }
                                        CircularRirBadge(rir = setTarget.targetRir)
                                    }
                                }
                            }

                            // Muscle tag footer
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                prescription.exercise.muscleMaps
                                    .sortedByDescending { it.volumeCredit }
                                    .take(4)
                                    .mapNotNull { MuscleGroup.fromKey(it.muscleGroup)?.displayName }
                                    .forEach { mName ->
                                        Surface(
                                            color = ForgeSurfaceHigh,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = mName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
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

@Composable
fun SmartAutomationAndRirScaleStep(
    smartProgression: Boolean,
    optimizedWarmups: Boolean,
    onToggleSmartProgression: (Boolean) -> Unit,
    onToggleOptimizedWarmups: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Smart automation & RIR scale", style = MaterialTheme.typography.headlineMedium)

        Card(
            onClick = { onToggleSmartProgression(!smartProgression) },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, if (smartProgression) ForgeAmber.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ForgeAmber)
                    Switch(
                        checked = smartProgression,
                        onCheckedChange = onToggleSmartProgression,
                        colors = SwitchDefaults.colors(checkedTrackColor = ForgeAmber)
                    )
                }
                Text("Smart Progression", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Automatically adjust weights and reps before and during workouts based on your logged RIR and progression rules.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Card(
            onClick = { onToggleOptimizedWarmups(!optimizedWarmups) },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, if (optimizedWarmups) ForgeSteelBlue.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = ForgeSteelBlue)
                    Switch(
                        checked = optimizedWarmups,
                        onCheckedChange = onToggleOptimizedWarmups,
                        colors = SwitchDefaults.colors(checkedTrackColor = ForgeSteelBlue)
                    )
                }
                Text("Optimized Warm-Ups", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Generate submaximal ramp-up sets matched to your barbell and gym increments before heavy working sets.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // RIR Scale Explainer (03:38)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Understanding your RIR scale", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Hardest", style = MaterialTheme.typography.labelLarge)
                        Text("No reps in reserve", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Easiest", style = MaterialTheme.typography.labelLarge)
                        Text("More reps in reserve", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    (0..6).forEach { rir ->
                        CircularRirBadge(rir = rir, size = 34.dp)
                    }
                }
                Text(
                    text = "RIR stands for Reps in Reserve — how many extra reps you could have performed at the end of a set. Logging RIR powers Forge's 100% local auto-progression engine.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
