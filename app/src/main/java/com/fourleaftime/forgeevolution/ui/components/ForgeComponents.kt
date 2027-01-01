package com.fourleaftime.forgeevolution.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.core.net.toUri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.fourleaftime.forgeevolution.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fourleaftime.forgeevolution.shared.data.local.GymProfileWithPlates
import com.fourleaftime.forgeevolution.shared.domain.engine.MuscleVolumeStatus
import com.fourleaftime.forgeevolution.shared.domain.engine.PlateCalculator
import com.fourleaftime.forgeevolution.shared.domain.engine.VolumeZone
import com.fourleaftime.forgeevolution.shared.domain.engine.WarmupGenerator
import com.fourleaftime.forgeevolution.shared.domain.engine.WarmupSetPlan
import com.fourleaftime.forgeevolution.shared.model.EquipmentType
import com.fourleaftime.forgeevolution.shared.model.MovementPattern
import com.fourleaftime.forgeevolution.shared.model.MuscleGroup
import com.fourleaftime.forgeevolution.shared.model.SetType
import com.fourleaftime.forgeevolution.ui.theme.ForgeAmber
import com.fourleaftime.forgeevolution.ui.theme.ForgeBorderSubtle
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorder
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonSurface
import com.fourleaftime.forgeevolution.ui.theme.ForgeCyanAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeIconTileBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeIconTintActive
import com.fourleaftime.forgeevolution.ui.theme.ForgeOutline
import com.fourleaftime.forgeevolution.ui.theme.ForgePrimaryAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeSteelBlue
import com.fourleaftime.forgeevolution.ui.theme.ForgeSurfaceHigh
import com.fourleaftime.forgeevolution.ui.theme.ForgeSurfaceHighest
import com.fourleaftime.forgeevolution.ui.theme.ForgeTextPrimary
import com.fourleaftime.forgeevolution.ui.theme.rirPillColor
import com.fourleaftime.forgeevolution.ui.theme.volumeZoneColor

/**
 * Signature Forge Evolution smooth kinetic-glass panel shape.
 */
val ForgePanelShape: Shape = RoundedCornerShape(22.dp)

/**
 * Signature Forge Evolution soft-pill action shape.
 */
val ForgeBevelButtonShape: Shape = RoundedCornerShape(14.dp)

/**
 * Official Forge Evolution studio 3D Precision FE Shield Monogram brand mark.
 */
@Composable
fun ForgeAnvilMark(
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") accentColor: Color = ForgePrimaryAccent
) {
    Image(
        painter = painterResource(id = R.drawable.forge_brand_mark),
        contentDescription = "Forge Evolution logo",
        contentScale = ContentScale.Fit,
        modifier = modifier.size(34.dp)
    )
}

/**
 * Top-right circular profile avatar button with Midnight Emerald/Cyan ring border.
 * Keeps Profile, Gyms, Library & AI settings 1 tap away while keeping bottom navigation clean.
 */
@Composable
fun ForgeProfileAvatarButton(
    displayName: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val initial = displayName?.trim()?.firstOrNull()?.uppercaseChar()?.toString()
    val ringBrush = Brush.linearGradient(listOf(ForgePrimaryAccent, ForgeCyanAccent))
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = ForgeButtonSurface,
        border = BorderStroke(1.5.dp, ringBrush),
        modifier = modifier.size(40.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (initial != null) {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = ForgeTextPrimary
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = "Profile & Settings",
                    tint = ForgeIconTintActive,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Reusable outlined interactive action button so tappable controls clearly stand out from static text/cards.
 */
@Composable
fun ForgeActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    contentColor: Color = ForgeTextPrimary,
    iconTint: Color = contentColor,
    borderColor: Color = ForgeButtonBorder,
    containerColor: Color = ForgeButtonSurface,
    shape: Shape = ForgeBevelButtonShape,
    horizontalPadding: Dp = 11.dp,
    verticalPadding: Dp = 7.dp,
    enabled: Boolean = true
) {
    val alpha = if (enabled) 1f else 0.45f
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        color = containerColor.copy(alpha = containerColor.alpha * alpha),
        border = BorderStroke(1.dp, borderColor.copy(alpha = borderColor.alpha * alpha)),
        shape = shape
    ) {
        Row(
            modifier = Modifier.padding(horizontal = horizontalPadding, vertical = verticalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = iconTint.copy(alpha = iconTint.alpha * alpha),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = contentColor.copy(alpha = contentColor.alpha * alpha),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = iconTint.copy(alpha = iconTint.alpha * alpha),
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

/**
 * Reusable outlined icon button so compact icon controls read unmistakably as interactive buttons.
 */
@Composable
fun ForgeIconActionButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    iconSize: Dp = 18.dp,
    tint: Color = ForgeTextPrimary,
    borderColor: Color = ForgeButtonBorder,
    containerColor: Color = ForgeButtonSurface,
    shape: Shape = RoundedCornerShape(10.dp),
    enabled: Boolean = true
) {
    val alpha = if (enabled) 1f else 0.4f
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.size(size),
        color = containerColor.copy(alpha = containerColor.alpha * alpha),
        border = BorderStroke(1.dp, borderColor.copy(alpha = borderColor.alpha * alpha)),
        shape = shape
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint.copy(alpha = tint.alpha * alpha),
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
fun RirPill(
    rir: Int,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val color = rirPillColor(rir)
    val label = if (rir >= 6) "6+ RIR" else "$rir RIR"
    Surface(
        modifier = modifier
            .heightIn(min = 34.dp)
            .clip(RoundedCornerShape(50))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        color = color.copy(alpha = if (onClick != null) 0.22f else 0.16f),
        border = BorderStroke(
            width = if (onClick != null) 1.25.dp else 1.dp,
            color = color.copy(alpha = if (onClick != null) 0.80f else 0.55f)
        ),
        shape = RoundedCornerShape(50)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = if (compact) (if (rir >= 6) "6+" else "$rir") else label,
                color = color,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
fun SetTypeBadge(
    setType: SetType,
    workingSetNumber: Int = 1,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val label = if (setType == SetType.NORMAL) "$workingSetNumber" else setType.shortLabel
    val accent = when (setType) {
        SetType.NORMAL -> MaterialTheme.colorScheme.onSurface
        SetType.WARMUP -> ForgeSteelBlue
        SetType.DROP -> ForgeAmber
        SetType.MYOREP -> Color(0xFFA855F7)
        SetType.REST_PAUSE -> Color(0xFF14B8A6)
        SetType.FAILURE -> Color(0xFFEF4444)
    }
    val container = when (setType) {
        SetType.NORMAL -> if (onClick != null) ForgeButtonSurface else MaterialTheme.colorScheme.surfaceContainerHighest
        else -> accent.copy(alpha = 0.20f)
    }
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        color = container,
        border = BorderStroke(
            width = if (onClick != null) 1.15.dp else 1.dp,
            color = if (setType == SetType.NORMAL) {
                if (onClick != null) ForgeButtonBorder else MaterialTheme.colorScheme.outlineVariant
            } else {
                accent.copy(alpha = 0.72f)
            }
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp)
        ) {
            Text(
                text = label,
                color = accent,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MuscleBodyMapCard(
    volumes: List<MuscleVolumeStatus>,
    selectedMuscle: MuscleGroup?,
    onSelectMuscle: (MuscleGroup) -> Unit,
    modifier: Modifier = Modifier
) {
    var showBack by remember { mutableStateOf(false) }
    val statusByMuscle = remember(volumes) { volumes.associateBy { it.muscleGroup } }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Anatomical Volume Map",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "7-day fractional sets",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = !showBack,
                        onClick = { showBack = false },
                        label = { Text("Front", maxLines = 1, softWrap = false) }
                    )
                    FilterChip(
                        selected = showBack,
                        onClick = { showBack = true },
                        label = { Text("Back", maxLines = 1, softWrap = false) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Stylized Sculpted Anatomical Vector Silhouette
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(255.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow),
                    contentAlignment = Alignment.Center
                ) {
                    SculptedBodyMapCanvas(
                        showBack = showBack,
                        selectedMuscle = selectedMuscle,
                        muscleColorProvider = { muscle ->
                            val st = statusByMuscle[muscle]
                            if (st == null || st.completedSets <= 0.0) {
                                Color(0xFF283244)
                            } else {
                                val base = volumeZoneColor(st.zone)
                                val alpha = if (selectedMuscle == muscle) 1f else (0.48f + st.heatIntensity * 0.52f).coerceIn(0.48f, 0.98f)
                                base.copy(alpha = alpha)
                            }
                        },
                        modifier = Modifier
                            .width(156.dp)
                            .height(238.dp)
                    )
                }

                // Quick-select muscle badges for the currently shown side
                val visibleMuscles = if (!showBack) {
                    listOf(
                        MuscleGroup.CHEST,
                        MuscleGroup.FRONT_DELTS,
                        MuscleGroup.SIDE_DELTS,
                        MuscleGroup.BICEPS,
                        MuscleGroup.ABS,
                        MuscleGroup.QUADS
                    )
                } else {
                    listOf(
                        MuscleGroup.UPPER_BACK,
                        MuscleGroup.LATS,
                        MuscleGroup.REAR_DELTS,
                        MuscleGroup.TRICEPS,
                        MuscleGroup.GLUTES,
                        MuscleGroup.HAMSTRINGS,
                        MuscleGroup.CALVES
                    )
                }

                Column(
                    modifier = Modifier.weight(1.05f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    visibleMuscles.forEach { muscle ->
                        val st = statusByMuscle[muscle]
                        val zoneColor = st?.let { volumeZoneColor(it.zone) } ?: ForgeOutline
                        val isSelected = selectedMuscle == muscle
                        val chipBg by animateColorAsState(
                            targetValue = if (isSelected) zoneColor.copy(alpha = 0.22f) else ForgeSurfaceHigh,
                            label = "muscleChipBg_${muscle.name}"
                        )
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectMuscle(muscle) },
                            color = chipBg,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) zoneColor else MaterialTheme.colorScheme.outlineVariant
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(zoneColor)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = muscle.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = formatSets(st?.completedSets ?: 0.0),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = zoneColor,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Legend row
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                VolumeZone.entries.forEach { zone ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(volumeZoneColor(zone))
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = zone.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlateCalculatorDialog(
    initialWeight: Float,
    gymProfile: GymProfileWithPlates?,
    onDismiss: () -> Unit
) {
    val barWeight = gymProfile?.profile?.availableBarbellWeight ?: 45f
    val increment = gymProfile?.profile?.minWeightIncrement ?: 5f
    val unitSymbol = gymProfile?.profile?.unit?.symbol ?: "lb"
    var targetWeight by remember { mutableFloatStateOf(initialWeight.coerceAtLeast(barWeight)) }

    val loadout = remember(targetWeight, gymProfile) {
        PlateCalculator.calculateBarbellLoadout(
            targetWeight = targetWeight,
            barbellWeight = barWeight,
            availablePlates = gymProfile?.plates.orEmpty()
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Plate Calculator", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${gymProfile?.profile?.name ?: "Default Gym"} · ${formatWeight(barWeight)} $unitSymbol bar",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ForgeIconActionButton(
                        onClick = { targetWeight = (targetWeight - increment).coerceAtLeast(barWeight) },
                        icon = Icons.Rounded.Remove,
                        contentDescription = "Decrease weight",
                        size = 40.dp,
                        iconSize = 20.dp
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${formatWeight(targetWeight)} $unitSymbol",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ForgeAmber
                        )
                        if (!loadout.isExact) {
                            Text(
                                text = "Closest achievable: ${formatWeight(loadout.achievedWeight)} $unitSymbol",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    ForgeIconActionButton(
                        onClick = { targetWeight += increment },
                        icon = Icons.Rounded.Add,
                        contentDescription = "Increase weight",
                        size = 40.dp,
                        iconSize = 20.dp
                    )
                }

                // Visual barbell sleeve preview (one side)
                Surface(
                    color = ForgeSurfaceHigh,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp, horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(34.dp)
                                .height(8.dp)
                                .background(Color(0xFF94A3B8), RoundedCornerShape(4.dp))
                        )
                        if (loadout.platesPerSide.isEmpty()) {
                            Text(
                                text = "  Empty Barbell",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            loadout.platesPerSide.forEach { plate ->
                                repeat(plate.countPerSide.coerceAtMost(5)) {
                                    val heightDp = when {
                                        plate.plateWeight >= 45f -> 56.dp
                                        plate.plateWeight >= 35f -> 48.dp
                                        plate.plateWeight >= 25f -> 42.dp
                                        plate.plateWeight >= 10f -> 32.dp
                                        else -> 24.dp
                                    }
                                    val plateColor = when {
                                        plate.plateWeight >= 45f -> Color(0xFFEF4444)
                                        plate.plateWeight >= 35f -> Color(0xFF3B82F6)
                                        plate.plateWeight >= 25f -> Color(0xFFF59E0B)
                                        plate.plateWeight >= 10f -> Color(0xFF22C55E)
                                        else -> Color(0xFF94A3B8)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .padding(horizontal = 2.dp)
                                            .width(12.dp)
                                            .height(heightDp)
                                            .background(plateColor, RoundedCornerShape(3.dp))
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .width(18.dp)
                                    .height(8.dp)
                                    .background(Color(0xFF94A3B8), RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }

                // Per-side plate list
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Load per side:",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (loadout.platesPerSide.isEmpty()) {
                        Text(
                            text = "No plates needed — use empty bar.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        loadout.platesPerSide.forEach { plate ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${formatWeight(plate.plateWeight)} $unitSymbol plate",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = "× ${plate.countPerSide} per side",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = ForgeAmber
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            ForgeActionButton(text = "Done", onClick = onDismiss)
        }
    )
}

@Composable
fun WarmupGeneratorDialog(
    exerciseName: String,
    workingWeight: Float,
    barbellWeight: Float,
    minIncrement: Float,
    unitSymbol: String,
    isBarbell: Boolean,
    movementPattern: MovementPattern = MovementPattern.HORIZONTAL_PUSH,
    equipmentType: EquipmentType = if (isBarbell) EquipmentType.BARBELL else EquipmentType.DUMBBELL,
    primaryMuscle: MuscleGroup? = null,
    onInsertWarmups: (List<WarmupSetPlan>) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isBodyweight = equipmentType == EquipmentType.BODYWEIGHT
    var targetWeight by remember(workingWeight) { mutableFloatStateOf(workingWeight.coerceAtLeast(0f)) }
    var expandedDrillIndex by remember(movementPattern, primaryMuscle) { mutableStateOf<Int?>(null) }

    val prepDrills = remember(movementPattern, primaryMuscle) {
        WarmupGenerator.generatePrepDrills(
            movementPattern = movementPattern,
            primaryMuscle = primaryMuscle
        )
    }
    val plans = remember(targetWeight, barbellWeight, minIncrement, isBarbell, movementPattern, equipmentType, primaryMuscle) {
        WarmupGenerator.generateWarmups(
            workingWeight = targetWeight,
            barbellWeight = barbellWeight,
            minIncrement = minIncrement,
            isBarbellExercise = isBarbell,
            movementPattern = movementPattern,
            equipmentType = equipmentType,
            primaryMuscle = primaryMuscle
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Exercise Warm-Up Plan", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = buildString {
                        append(exerciseName)
                        primaryMuscle?.let { append(" · ${it.displayName}") }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = ForgeIconTintActive
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Live working-weight adjuster (for loaded exercises)
                if (!isBodyweight) {
                    Surface(
                        color = ForgeIconTileBackground,
                        border = BorderStroke(1.dp, ForgeBorderSubtle),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Target Working Weight",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (targetWeight > 0f) "${formatWeight(targetWeight)} $unitSymbol" else "Bodyweight / Unloaded",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ForgeIconActionButton(
                                    onClick = { targetWeight = (targetWeight - minIncrement).coerceAtLeast(0f) },
                                    icon = Icons.Rounded.Remove,
                                    contentDescription = "Decrease weight",
                                    size = 34.dp,
                                    iconSize = 16.dp
                                )
                                ForgeIconActionButton(
                                    onClick = {
                                        val step = if (targetWeight <= 0f && isBarbell) barbellWeight else minIncrement
                                        targetWeight += step
                                    },
                                    icon = Icons.Rounded.Add,
                                    contentDescription = "Increase weight",
                                    size = 34.dp,
                                    iconSize = 16.dp
                                )
                            }
                        }
                    }
                }

                // Movement-specific dynamic prep drills (tap any drill for step-by-step + video tutorial)
                if (prepDrills.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "MOBILITY & ACTIVATION",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = ForgePrimaryAccent
                        )
                        Text(
                            text = "Tap for how-to",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    prepDrills.forEachIndexed { idx, drill ->
                        val isExpanded = expandedDrillIndex == idx
                        Surface(
                            onClick = { expandedDrillIndex = if (isExpanded) null else idx },
                            color = ForgeButtonSurface,
                            border = BorderStroke(
                                1.dp,
                                if (isExpanded) ForgePrimaryAccent.copy(alpha = 0.72f) else ForgeButtonBorder
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = drill.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = drill.prescription,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = if (isExpanded) "Hide tutorial" else "Show tutorial",
                                        tint = if (isExpanded) ForgeIconTintActive else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                AnimatedVisibility(visible = isExpanded) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        HorizontalDivider(color = ForgeBorderSubtle)
                                        drill.steps.forEachIndexed { stepIdx, stepText ->
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .padding(top = 1.dp)
                                                        .size(18.dp)
                                                        .clip(CircleShape)
                                                        .background(ForgePrimaryAccent.copy(alpha = 0.16f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "${stepIdx + 1}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = ForgeIconTintActive
                                                    )
                                                }
                                                Text(
                                                    text = stepText,
                                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                        // Compact Watch Video Tutorial link
                                        Surface(
                                            onClick = {
                                                val query = Uri.encode("how to do ${drill.title} warmup tutorial")
                                                val intent = Intent(
                                                    Intent.ACTION_VIEW,
                                                    "https://www.youtube.com/results?search_query=$query".toUri()
                                                )
                                                runCatching { context.startActivity(intent) }
                                            },
                                            color = MaterialTheme.colorScheme.surfaceContainer,
                                            border = BorderStroke(1.dp, ForgeBorderSubtle),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.PlayCircleOutline,
                                                    contentDescription = null,
                                                    tint = ForgePrimaryAccent,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "Watch Drill Tutorial",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Tailored warm-up ramp sets
                Text(
                    text = "WARM-UP RAMP SETS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = ForgeSteelBlue
                )
                plans.forEach { plan ->
                    Surface(
                        color = ForgeIconTileBackground,
                        border = BorderStroke(1.dp, ForgeBorderSubtle),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (plan.weight > 0f) "WU ${plan.setNumber} · ${plan.percentOfWorking}%" else "WU ${plan.setNumber} · Bodyweight",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ForgeSteelBlue,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = plan.cue,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (plan.weight > 0f) "${formatWeight(plan.weight)} × ${plan.reps}" else "BW × ${plan.reps}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        },
        dismissButton = {
            ForgeActionButton(text = "Close", onClick = onDismiss)
        },
        confirmButton = {
            Button(
                onClick = {
                    onInsertWarmups(plans)
                    onDismiss()
                },
                enabled = plans.isNotEmpty()
            ) {
                Text("Add ${plans.size} Warm-Ups", fontWeight = FontWeight.Bold)
            }
        }
    )
}

fun formatWeight(weight: Float): String {
    return if (weight % 1f == 0f) weight.toInt().toString() else "%.1f".format(weight)
}

fun formatSets(sets: Double): String {
    return if (sets % 1.0 == 0.0) "${sets.toInt()} sets" else "%.1f sets".format(sets)
}

@Preview(name = "Interactive Button Outlines", widthDp = 380)
@Composable
private fun ForgeActionButtonPreview() {
    com.fourleaftime.forgeevolution.ui.theme.ForgeEvolutionTheme(darkTheme = true) {
        Surface(color = com.fourleaftime.forgeevolution.ui.theme.ForgeObsidian) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = com.fourleaftime.forgeevolution.ui.theme.ForgeCardBackground),
                    border = BorderStroke(1.dp, ForgeBorderSubtle),
                    shape = RoundedCornerShape(16.dp)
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
                            Text("Barbell Bench Press", style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                ForgeIconActionButton(
                                    onClick = {},
                                    icon = Icons.Rounded.Remove,
                                    contentDescription = "Decrease"
                                )
                                ForgeIconActionButton(
                                    onClick = {},
                                    icon = Icons.Rounded.Add,
                                    contentDescription = "Increase"
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ForgeActionButton(
                                text = "Warm-Up",
                                onClick = {},
                                contentColor = ForgeIconTintActive,
                                borderColor = com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorderAccent,
                                modifier = Modifier.weight(1f)
                            )
                            ForgeActionButton(
                                text = "Add Set",
                                onClick = {},
                                leadingIcon = Icons.Rounded.Add,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ForgeActionButton(text = "Swap", onClick = {})
                            ForgeActionButton(
                                text = "Push Next",
                                onClick = {},
                                contentColor = ForgeSteelBlue,
                                borderColor = ForgeSteelBlue.copy(alpha = 0.55f)
                            )
                            ForgeActionButton(
                                text = "Remove",
                                onClick = {},
                                contentColor = MaterialTheme.colorScheme.error,
                                borderColor = com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorderDanger
                            )
                        }
                    }
                }
            }
        }
    }
}
