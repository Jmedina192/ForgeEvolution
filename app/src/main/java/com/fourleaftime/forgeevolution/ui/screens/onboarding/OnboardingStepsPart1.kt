package com.fourleaftime.forgeevolution.ui.screens.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.fourleaftime.forgeevolution.shared.data.seed.EquipmentCatalog
import com.fourleaftime.forgeevolution.shared.data.seed.EquipmentEditableKind
import com.fourleaftime.forgeevolution.shared.data.seed.EquipmentItemSpec
import com.fourleaftime.forgeevolution.shared.data.seed.EquipmentOverride
import com.fourleaftime.forgeevolution.shared.domain.engine.GymPreset
import com.fourleaftime.forgeevolution.shared.domain.engine.ProgramGenerationConfig
import com.fourleaftime.forgeevolution.shared.model.BiologicalSex
import com.fourleaftime.forgeevolution.shared.model.CardioExperience
import com.fourleaftime.forgeevolution.shared.model.EquipmentCategory
import com.fourleaftime.forgeevolution.shared.model.ExperienceLevel
import com.fourleaftime.forgeevolution.shared.model.WeightUnit
import com.fourleaftime.forgeevolution.ui.components.BodyFatTorsoGrid
import com.fourleaftime.forgeevolution.ui.components.EquipmentSelectionGrid
import com.fourleaftime.forgeevolution.ui.components.ForgeActionButton
import com.fourleaftime.forgeevolution.ui.components.ForgeIconActionButton
import com.fourleaftime.forgeevolution.ui.components.ForgeIconCatalog
import com.fourleaftime.forgeevolution.ui.components.VerticalWheelPicker
import com.fourleaftime.forgeevolution.ui.components.WeightTickRuler
import com.fourleaftime.forgeevolution.ui.components.formatWeight
import com.fourleaftime.forgeevolution.ui.theme.ForgeAmber
import com.fourleaftime.forgeevolution.ui.theme.ForgeAmberContainer
import com.fourleaftime.forgeevolution.ui.theme.ForgeBorderSubtle
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorderAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeCardBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeEmerald
import com.fourleaftime.forgeevolution.ui.theme.ForgeIconTileBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeIconTintActive
import com.fourleaftime.forgeevolution.ui.theme.ForgeIconTintInactive
import com.fourleaftime.forgeevolution.ui.theme.ForgePrimaryAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeSelectedCardBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeSurfaceHigh
import kotlin.math.roundToInt

/**
 * 3-Pillar Milestone Roadmap ("LET'S GET STARTED — 1. Basics -> 2. Gym & Equipment -> 3. Program").
 */
@Composable
fun PillarRoadmapStep(
    activePillar: Int, // 0 = Basics, 1 = Gym & Equipment, 2 = Program
    displayName: String,
    onNameChange: (String) -> Unit
) {
    val pillars = listOf(
        Triple(
            "Basics",
            "We'll gather key details like your height, weight, body-fat bracket, and lifting experience to personalize your program.",
            activePillar > 0
        ),
        Triple(
            "Gym & Equipment",
            "Choose a gym preset and customize your exact bars, plates, dumbbells, cables, and machines.",
            activePillar > 1
        ),
        Triple(
            "Program",
            "Tell us about your goals, schedule, density, RIR progression, and muscle priorities so we can generate your custom cycle.",
            false
        )
    )

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "LET'S GET STARTED",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Your personalized 100% local program awaits",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (activePillar == 0) {
            OutlinedTextField(
                value = displayName,
                onValueChange = onNameChange,
                label = { Text("Your Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            pillars.forEachIndexed { idx, (title, description, completed) ->
                val isCurrent = idx == activePillar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(32.dp),
                        shape = CircleShape,
                        color = when {
                            completed -> ForgeEmerald
                            isCurrent -> Color.White
                            else -> ForgeSurfaceHigh
                        }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (completed) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                            } else {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCurrent) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            color = if (isCurrent || completed) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (isCurrent) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SexStep(
    selected: BiologicalSex,
    onSelect: (BiologicalSex) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("What is your sex?", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(4.dp))
        listOf(
            Triple(BiologicalSex.FEMALE, "Female", Icons.Rounded.Female),
            Triple(BiologicalSex.MALE, "Male", Icons.Rounded.Male),
            Triple(BiologicalSex.UNSPECIFIED, "Prefer not to say", Icons.Rounded.PersonOutline)
        ).forEach { (sex, label, icon) ->
            SelectableOptionCard(
                title = label,
                subtitle = null,
                selected = selected == sex,
                leadingIcon = icon,
                onClick = { onSelect(sex) }
            )
        }
    }
}

@Composable
fun DobStep(
    birthMonth: Int,
    birthDay: Int,
    birthYear: Int,
    onChange: (Int, Int, Int) -> Unit
) {
    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val days = (1..31).toList()
    val years = (1945..2012).toList()

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("When were you born?", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "Used locally to tune recovery and volume recommendations.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            VerticalWheelPicker(
                items = months,
                selectedIndex = (birthMonth - 1).coerceIn(0, 11),
                itemLabel = { it },
                onSelectIndex = { idx -> onChange(idx + 1, birthDay, birthYear) },
                modifier = Modifier.weight(1f)
            )
            VerticalWheelPicker(
                items = days,
                selectedIndex = (birthDay - 1).coerceIn(0, 30),
                itemLabel = { it.toString() },
                onSelectIndex = { idx -> onChange(birthMonth, idx + 1, birthYear) },
                modifier = Modifier.weight(0.8f)
            )
            VerticalWheelPicker(
                items = years,
                selectedIndex = years.indexOf(birthYear).coerceAtLeast(0),
                itemLabel = { it.toString() },
                onSelectIndex = { idx -> onChange(birthMonth, birthDay, years[idx]) },
                modifier = Modifier.weight(1.1f)
            )
        }
    }
}

@Composable
fun HeightStep(
    heightCm: Float,
    unit: WeightUnit,
    onUnitChange: (WeightUnit) -> Unit,
    onHeightCmChange: (Float) -> Unit
) {
    val isImperial = unit == WeightUnit.LB
    val inchesList = (56..84).toList() // 4'8" to 7'0"
    val cmList = (142..214).toList()

    Column(
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "What is your height?",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.fillMaxWidth()
        )

        SegmentedUnitToggle(
            leftLabel = "Feet and Inches",
            rightLabel = "Centimeters",
            leftSelected = isImperial,
            onSelectLeft = { onUnitChange(WeightUnit.LB) },
            onSelectRight = { onUnitChange(WeightUnit.KG) }
        )

        if (isImperial) {
            val currentInches = (heightCm / 2.54f).roundToInt().coerceIn(56, 84)
            VerticalWheelPicker(
                items = inchesList,
                selectedIndex = inchesList.indexOf(currentInches).coerceAtLeast(0),
                itemLabel = { ins -> "${ins / 12} ft ${ins % 12} in" },
                onSelectIndex = { idx -> onHeightCmChange(inchesList[idx] * 2.54f) },
                modifier = Modifier.fillMaxWidth(),
                height = 228.dp
            )
        } else {
            val currentCm = heightCm.roundToInt().coerceIn(142, 214)
            VerticalWheelPicker(
                items = cmList,
                selectedIndex = cmList.indexOf(currentCm).coerceAtLeast(0),
                itemLabel = { cm -> "$cm cm" },
                onSelectIndex = { idx -> onHeightCmChange(cmList[idx].toFloat()) },
                modifier = Modifier.fillMaxWidth(),
                height = 228.dp
            )
        }
    }
}

@Composable
fun WeightStep(
    bodyWeightKg: Float,
    unit: WeightUnit,
    onUnitChange: (WeightUnit) -> Unit,
    onBodyWeightKgChange: (Float) -> Unit
) {
    val isLb = unit == WeightUnit.LB
    val displayValue = if (isLb) bodyWeightKg * 2.20462f else bodyWeightKg

    Column(
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "What is your weight?",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.fillMaxWidth()
        )

        SegmentedUnitToggle(
            leftLabel = "Pounds",
            rightLabel = "Kilograms",
            leftSelected = isLb,
            onSelectLeft = { onUnitChange(WeightUnit.LB) },
            onSelectRight = { onUnitChange(WeightUnit.KG) }
        )

        Spacer(modifier = Modifier.height(6.dp))

        WeightTickRuler(
            value = displayValue,
            minValue = if (isLb) 80f else 36f,
            maxValue = if (isLb) 360f else 165f,
            step = if (isLb) 0.2f else 0.1f,
            unitLabel = unit.symbol,
            onValueChange = { newDisplay ->
                val newKg = if (isLb) newDisplay / 2.20462f else newDisplay
                onBodyWeightKgChange(newKg)
            }
        )

        // Quick +/- 1 lb/kg fine nudge buttons
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            FilledTonalIconButton(
                onClick = {
                    val deltaKg = if (isLb) 1f / 2.20462f else 1f
                    onBodyWeightKgChange((bodyWeightKg - deltaKg).coerceAtLeast(36f))
                }
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Decrease weight")
            }
            FilledTonalIconButton(
                onClick = {
                    val deltaKg = if (isLb) 1f / 2.20462f else 1f
                    onBodyWeightKgChange((bodyWeightKg + deltaKg).coerceAtMost(165f))
                }
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Increase weight")
            }
        }
    }
}

@Composable
fun BodyFatStep(
    selectedBracket: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Estimated body fat range (optional)", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "A rough estimate helps fine-tune training volume and recovery. Pick a ballpark range or select \"Not sure\" anytime.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        BodyFatTorsoGrid(
            selectedBracket = selectedBracket,
            onSelectBracket = onSelect
        )
    }
}

@Composable
fun LiftingExperienceStep(
    selected: ExperienceLevel,
    onSelect: (ExperienceLevel) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("What is your experience level with lifting?", style = MaterialTheme.typography.headlineMedium)
        ExperienceLevel.entries.forEach { level ->
            SelectableOptionCard(
                title = level.displayName,
                subtitle = level.subtitle,
                selected = selected == level,
                onClick = { onSelect(level) }
            )
        }
    }
}

@Composable
fun CardioExperienceStep(
    selected: CardioExperience,
    onSelect: (CardioExperience) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("What is your experience level with cardio?", style = MaterialTheme.typography.headlineMedium)
        CardioExperience.entries.forEach { level ->
            SelectableOptionCard(
                title = level.displayName,
                subtitle = level.subtitle,
                selected = selected == level,
                onClick = { onSelect(level) }
            )
        }
    }
}

@Composable
fun GymPresetStep(
    selectedPreset: GymPreset,
    onSelectPreset: (GymPreset) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Where do you work out?", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "Choose a location before customizing your available equipment.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        GymPreset.entries.forEach { preset ->
            SelectableOptionCard(
                title = preset.displayName,
                subtitle = preset.subtitle,
                selected = selectedPreset == preset,
                leadingIcon = ForgeIconCatalog.resolve(preset.defaultIconKey),
                onClick = { onSelectPreset(preset) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GymNicknameStep(
    gymName: String,
    gymIconKey: String,
    onNameChange: (String) -> Unit,
    onIconChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Would you like to give this gym a nickname?", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = gymName,
            onValueChange = onNameChange,
            label = { Text("Gym Nickname") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Icon", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ForgeIconCatalog.gymIcons.forEach { (key, icon) ->
                val selected = gymIconKey == key
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onIconChange(key) },
                    color = ForgeIconTileBackground,
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) ForgePrimaryAccent else ForgeBorderSubtle
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = key,
                            tint = if (selected) ForgeIconTintActive else ForgeIconTintInactive
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EquipmentCustomizeStep(
    config: ProgramGenerationConfig,
    onConfigChange: (ProgramGenerationConfig) -> Unit
) {
    var editingItem by remember { mutableStateOf<EquipmentItemSpec?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Optionally customize equipment selections", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "${config.selectedEquipmentIds.size} of ${EquipmentCatalog.allItems.size} items selected for ${config.gymName}",
            style = MaterialTheme.typography.bodyMedium,
            color = ForgePrimaryAccent
        )

        EquipmentSelectionGrid(
            selectedIds = config.selectedEquipmentIds,
            onToggleItem = { itemId ->
                val next = if (itemId in config.selectedEquipmentIds) {
                    config.selectedEquipmentIds - itemId
                } else {
                    config.selectedEquipmentIds + itemId
                }
                onConfigChange(config.copy(selectedEquipmentIds = next))
            },
            onToggleCategory = { categoryIds, selectAll ->
                val updated = if (selectAll) {
                    config.selectedEquipmentIds + categoryIds
                } else {
                    config.selectedEquipmentIds - categoryIds
                }
                onConfigChange(config.copy(selectedEquipmentIds = updated))
            },
            detailProvider = { item ->
                config.equipmentOverrides[item.id]?.customNote ?: item.defaultSummary
            },
            onEditItem = { item -> editingItem = item }
        )
    }

    editingItem?.let { item ->
        EquipmentEditDialog(
            item = item,
            config = config,
            onSave = { updatedConfig ->
                onConfigChange(updatedConfig)
                editingItem = null
            },
            onDismiss = { editingItem = null }
        )
    }
}

@Composable
private fun EquipmentEditDialog(
    item: EquipmentItemSpec,
    config: ProgramGenerationConfig,
    onSave: (ProgramGenerationConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val unitSymbol = config.preferredUnit.symbol
    val existing = config.equipmentOverrides[item.id]
    var baseWeight by remember { mutableFloatStateOf(existing?.baseWeightLb ?: item.defaultBaseWeightLb.coerceAtLeast(if (item.id == "barbell") config.barbellWeight else 0f)) }
    var increment by remember { mutableFloatStateOf(existing?.incrementLb ?: item.defaultIncrementLb) }
    var maxWeight by remember { mutableFloatStateOf(existing?.maxWeightLb ?: item.defaultMaxWeightLb) }
    var platePairs by remember { mutableStateOf(config.platePairs) }

    val isPlatesItem = item.id == "weight_plates" || item.id == "bumper_plates"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(item.name, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (isPlatesItem) {
                    Text("Configure available plate pairs ($unitSymbol):", style = MaterialTheme.typography.bodyMedium)
                    val stdWeights = if (config.preferredUnit == WeightUnit.KG) {
                        listOf(25f, 20f, 15f, 10f, 5f, 2.5f)
                    } else {
                        listOf(45f, 35f, 25f, 10f, 5f, 2.5f)
                    }
                    stdWeights.forEach { pw ->
                        val pairs = platePairs[pw] ?: 0
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${formatWeight(pw)} $unitSymbol", style = MaterialTheme.typography.bodyLarge)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ForgeIconActionButton(
                                    onClick = { platePairs = platePairs + (pw to (pairs - 1).coerceAtLeast(0)) },
                                    icon = Icons.Rounded.Remove,
                                    contentDescription = "Decrease pairs",
                                    size = 32.dp,
                                    iconSize = 16.dp
                                )
                                Text("$pairs pairs", style = MaterialTheme.typography.labelLarge, color = ForgeAmber)
                                ForgeIconActionButton(
                                    onClick = { platePairs = platePairs + (pw to (pairs + 1).coerceAtMost(10)) },
                                    icon = Icons.Rounded.Add,
                                    contentDescription = "Increase pairs",
                                    size = 32.dp,
                                    iconSize = 16.dp
                                )
                            }
                        }
                    }
                } else {
                    if (item.editableKind == EquipmentEditableKind.BASE_WEIGHT || baseWeight > 0f) {
                        NumberStepperRow(
                            label = "Base / Bar Weight ($unitSymbol)",
                            value = baseWeight,
                            step = 5f,
                            min = 0f,
                            onChange = { baseWeight = it }
                        )
                    }
                    if (item.editableKind == EquipmentEditableKind.MACHINE || item.editableKind == EquipmentEditableKind.WEIGHTS) {
                        NumberStepperRow(
                            label = "Weight Increment ($unitSymbol)",
                            value = increment,
                            step = 2.5f,
                            min = 2.5f,
                            onChange = { increment = it }
                        )
                        if (maxWeight > 0f) {
                            NumberStepperRow(
                                label = "Max Weight ($unitSymbol)",
                                value = maxWeight,
                                step = 10f,
                                min = 20f,
                                onChange = { maxWeight = it }
                            )
                        }
                    }
                }
            }
        },
        dismissButton = {
            ForgeActionButton(text = "Cancel", onClick = onDismiss)
        },
        confirmButton = {
            ForgeActionButton(
                text = "Save",
                onClick = {
                    val summary = when {
                        isPlatesItem -> platePairs.filterValues { it > 0 }
                            .entries.sortedByDescending { it.key }
                            .joinToString(", ") { "${formatWeight(it.key)} $unitSymbol ×${it.value * 2}" }
                            .ifBlank { "No plates configured" }
                        item.editableKind == EquipmentEditableKind.BASE_WEIGHT -> "${formatWeight(baseWeight)} $unitSymbol base"
                        maxWeight > 0f -> "Up to ${formatWeight(maxWeight)} $unitSymbol, ${formatWeight(increment)} $unitSymbol step"
                        else -> "${formatWeight(increment)} $unitSymbol increments"
                    }
                    val updatedOverrides = config.equipmentOverrides + (
                        item.id to EquipmentOverride(
                            baseWeightLb = baseWeight,
                            incrementLb = increment,
                            maxWeightLb = maxWeight,
                            customNote = summary
                        )
                        )
                    val updatedBar = if (item.id == "barbell" && baseWeight > 0f) baseWeight else config.barbellWeight
                    val updatedInc = if (item.id == "weight_plates" || item.id == "dumbbells") increment else config.minWeightIncrement
                    onSave(
                        config.copy(
                            barbellWeight = updatedBar,
                            minWeightIncrement = updatedInc,
                            platePairs = if (isPlatesItem) platePairs else config.platePairs,
                            equipmentOverrides = updatedOverrides,
                            selectedEquipmentIds = config.selectedEquipmentIds + item.id
                        )
                    )
                },
                contentColor = ForgeAmber,
                borderColor = ForgeButtonBorderAccent,
                containerColor = ForgeAmberContainer
            )
        }
    )
}

@Composable
private fun NumberStepperRow(
    label: String,
    value: Float,
    step: Float,
    min: Float,
    onChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ForgeIconActionButton(
                onClick = { onChange((value - step).coerceAtLeast(min)) },
                icon = Icons.Rounded.Remove,
                contentDescription = "Decrease $label",
                size = 32.dp,
                iconSize = 16.dp
            )
            Text(formatWeight(value), style = MaterialTheme.typography.titleMedium, color = ForgeAmber)
            ForgeIconActionButton(
                onClick = { onChange(value + step) },
                icon = Icons.Rounded.Add,
                contentDescription = "Increase $label",
                size = 32.dp,
                iconSize = 16.dp
            )
        }
    }
}

@Composable
fun SegmentedUnitToggle(
    leftLabel: String,
    rightLabel: String,
    leftSelected: Boolean,
    onSelectLeft: () -> Unit,
    onSelectRight: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(modifier = Modifier.padding(4.dp)) {
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .clickable(onClick = onSelectLeft),
                color = if (leftSelected) Color.White else Color.Transparent,
                shape = RoundedCornerShape(9.dp)
            ) {
                Text(
                    text = leftLabel,
                    color = if (leftSelected) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .clickable(onClick = onSelectRight),
                color = if (!leftSelected) Color.White else Color.Transparent,
                shape = RoundedCornerShape(9.dp)
            ) {
                Text(
                    text = rightLabel,
                    color = if (!leftSelected) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun SelectableOptionCard(
    title: String,
    subtitle: String?,
    selected: Boolean,
    onClick: () -> Unit,
    leadingIcon: ImageVector? = null,
    leadingContent: (@Composable () -> Unit)? = null
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = if (selected) ForgeSelectedCardBackground else ForgeCardBackground,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) ForgePrimaryAccent else ForgeBorderSubtle
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (leadingContent != null) {
                leadingContent()
            } else if (leadingIcon != null) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ForgeIconTileBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = if (selected) ForgeIconTintActive else ForgeIconTintInactive,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = ForgePrimaryAccent,
                    unselectedColor = ForgeBorderSubtle
                )
            )
        }
    }
}
