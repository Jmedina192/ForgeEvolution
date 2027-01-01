package com.fourleaftime.forgeevolution.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Domain
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Garage
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsGymnastics
import androidx.compose.material.icons.rounded.SportsMartialArts
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Warehouse
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fourleaftime.forgeevolution.shared.domain.engine.SplitPreference
import com.fourleaftime.forgeevolution.shared.model.BodySide
import com.fourleaftime.forgeevolution.shared.model.MuscleGroup
import com.fourleaftime.forgeevolution.ui.theme.ForgeAmber
import com.fourleaftime.forgeevolution.ui.theme.ForgeBorderSubtle
import com.fourleaftime.forgeevolution.ui.theme.ForgeCardBackground
import com.fourleaftime.forgeevolution.ui.theme.AccentElectricEmerald
import com.fourleaftime.forgeevolution.ui.theme.ForgeEmerald
import com.fourleaftime.forgeevolution.ui.theme.ForgeIconTileBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeIconTintActive
import com.fourleaftime.forgeevolution.ui.theme.ForgeObsidian
import com.fourleaftime.forgeevolution.ui.theme.ForgePrimaryAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeSelectedCardBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeSteelBlue
import com.fourleaftime.forgeevolution.ui.theme.ForgeSurfaceHigh
import com.fourleaftime.forgeevolution.ui.theme.ForgeTextPrimary
import com.fourleaftime.forgeevolution.ui.theme.ForgeTextSecondary
import com.fourleaftime.forgeevolution.ui.theme.rirPillColor
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Interactive horizontal tick-mark ruler matching the weight picker feel (00:30-00:32).
 */
@Composable
fun WeightTickRuler(
    value: Float,
    minValue: Float,
    maxValue: Float,
    step: Float,
    unitLabel: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val latestValue by rememberUpdatedState(value)
    val latestCallback by rememberUpdatedState(onValueChange)
    var dragRemainderPx by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "${"%.1f".format(value)} $unitLabel",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .pointerInput(minValue, maxValue, step) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, dragAmount ->
                            val pxPerStep = 14f
                            dragRemainderPx -= dragAmount
                            val stepsDelta = (dragRemainderPx / pxPerStep).toInt()
                            if (stepsDelta != 0) {
                                dragRemainderPx -= stepsDelta * pxPerStep
                                val next = (latestValue + stepsDelta * step)
                                    .coerceIn(minValue, maxValue)
                                val snapped = ((next / step).roundToInt() * step)
                                latestCallback(snapped)
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val baselineY = size.height * 0.56f
                val pxPerStep = 14f
                val visibleStepsEachSide = (size.width / 2f / pxPerStep).toInt() + 2
                val currentStepIndex = (value / step).roundToInt()
                val minIdx = (minValue / step).roundToInt()
                val maxIdx = (maxValue / step).roundToInt()

                for (offset in -visibleStepsEachSide..visibleStepsEachSide) {
                    val idx = currentStepIndex + offset
                    if (idx < minIdx || idx > maxIdx) continue
                    val x = cx + offset * pxPerStep
                    val isMajor = idx % 10 == 0
                    val isMid = idx % 5 == 0
                    val tickHeight = when {
                        isMajor -> 32.dp.toPx()
                        isMid -> 22.dp.toPx()
                        else -> 13.dp.toPx()
                    }
                    val distanceFade = (1f - (abs(x - cx) / (size.width * 0.55f))).coerceIn(0.15f, 1f)
                    drawLine(
                        color = Color(0xFF94A3B8).copy(alpha = if (isMajor) 0.85f * distanceFade else 0.45f * distanceFade),
                        start = Offset(x, baselineY - tickHeight / 2f),
                        end = Offset(x, baselineY + tickHeight / 2f),
                        strokeWidth = if (isMajor) 2.2.dp.toPx() else 1.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Glowing center indicator needle
                drawLine(
                    color = AccentElectricEmerald,
                    start = Offset(cx, size.height * 0.14f),
                    end = Offset(cx, size.height * 0.86f),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Swipe ruler left or right to dial exact weight",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Clean centered vertical picker for DOB and Height (00:24-00:28).
 */
@Composable
fun <T> VerticalWheelPicker(
    items: List<T>,
    selectedIndex: Int,
    itemLabel: (T) -> String,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 190.dp
) {
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (selectedIndex - 2).coerceAtLeast(0)
    )

    LaunchedEffect(selectedIndex) {
        val target = (selectedIndex - 2).coerceAtLeast(0)
        if (abs(listState.firstVisibleItemIndex - target) > 2) {
            listState.scrollToItem(target)
        }
    }

    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer),
        contentAlignment = Alignment.Center
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            itemsIndexed(items) { index, item ->
                val isSelected = index == selectedIndex
                val distance = abs(index - selectedIndex)
                val alpha = when (distance) {
                    0 -> 1f
                    1 -> 0.58f
                    2 -> 0.34f
                    else -> 0.18f
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .background(
                            if (isSelected) ForgeSurfaceHigh else Color.Transparent
                        )
                        .clickable { onSelectIndex(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = itemLabel(item),
                        style = if (isSelected) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Supportive, neutral 3x3 body-fat range picker using abstract composition spectrum bars
 * instead of body-shaming torso illustrations, plus an optional "Not sure" choice.
 */
data class BodyFatBracketSpec(
    val id: String,
    val label: String,
    val tag: String,
    val fillFraction: Float
)

val BodyFatBracketSpecs = listOf(
    BodyFatBracketSpec("3-4%", "3–4%", "Stage Lean", 0.12f),
    BodyFatBracketSpec("5-7%", "5–7%", "Very Lean", 0.22f),
    BodyFatBracketSpec("8-12%", "8–12%", "Athletic", 0.34f),
    BodyFatBracketSpec("13-17%", "13–17%", "Lean / Fit", 0.46f),
    BodyFatBracketSpec("18-23%", "18–23%", "Balanced", 0.58f),
    BodyFatBracketSpec("24-29%", "24–29%", "Moderate", 0.70f),
    BodyFatBracketSpec("30-34%", "30–34%", "Moderate+", 0.80f),
    BodyFatBracketSpec("35-39%", "35–39%", "Higher", 0.90f),
    BodyFatBracketSpec("40%+", "40%+", "40%+ Range", 1.00f)
)

val VisualBodyFatBrackets = BodyFatBracketSpecs.map { it.id }

@Composable
fun BodyFatTorsoGrid(
    selectedBracket: String,
    onSelectBracket: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BodyFatBracketSpecs.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { spec ->
                    val selected = selectedBracket == spec.id
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectBracket(spec.id) },
                        color = if (selected) ForgeSelectedCardBackground else ForgeCardBackground,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) ForgePrimaryAccent else ForgeBorderSubtle
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 12.dp)
                        ) {
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(ForgePrimaryAccent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = ForgeObsidian,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = spec.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) ForgeTextPrimary else ForgeTextPrimary.copy(alpha = 0.92f)
                                )
                                Text(
                                    text = spec.tag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) ForgeIconTintActive else ForgeTextSecondary,
                                    maxLines = 1
                                )
                                // Abstract neutral spectrum bar (zero body imagery)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(CircleShape)
                                        .background(ForgeIconTileBackground)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(spec.fillFraction)
                                            .height(5.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (selected) ForgePrimaryAccent else ForgeTextSecondary.copy(alpha = 0.45f)
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Supportive opt-out / skip choice
        val isUnsure = selectedBracket.equals("Not sure", ignoreCase = true)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { onSelectBracket("Not sure") },
            color = if (isUnsure) ForgeSelectedCardBackground else ForgeCardBackground,
            border = BorderStroke(
                width = if (isUnsure) 1.5.dp else 1.dp,
                color = if (isUnsure) ForgePrimaryAccent else ForgeBorderSubtle
            ),
            shape = RoundedCornerShape(14.dp)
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
                        text = "Not sure / Prefer not to say",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = ForgeTextPrimary
                    )
                    Text(
                        text = "No problem — Forge will use standard recovery defaults",
                        style = MaterialTheme.typography.bodySmall,
                        color = ForgeTextSecondary
                    )
                }
                if (isUnsure) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(ForgePrimaryAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = ForgeObsidian,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Mini sculpted anatomical silhouette highlighting a single muscle group (02:24, 02:56).
 */
@Composable
fun MiniMuscleBadgeCanvas(
    muscle: MuscleGroup,
    accentColor: Color = ForgeSteelBlue,
    modifier: Modifier = Modifier
) {
    SculptedBodyMapCanvas(
        showBack = muscle.bodySide == BodySide.BACK,
        showMuscleOutlines = false,
        muscleColorProvider = { m ->
            if (m == muscle) accentColor else Color(0xFF2B3548)
        },
        modifier = modifier
    )
}

/**
 * Natural sculpted split diagram icon for the Split Preference screen (02:06).
 */
@Composable
fun SplitDiagramCanvas(
    split: SplitPreference,
    modifier: Modifier = Modifier
) {
    val red = Color(0xFFEF4444)
    val blue = ForgeSteelBlue
    val green = ForgeEmerald
    val amber = ForgeAmber
    val muted = Color(0xFF3A465A)

    SculptedBodyMapCanvas(
        showBack = false,
        showMuscleOutlines = false,
        muscleColorProvider = { muscle ->
            when (split) {
                SplitPreference.AUTO -> muted
                SplitPreference.FULL_BODY -> blue
                SplitPreference.UPPER_LOWER -> when (muscle) {
                    MuscleGroup.QUADS, MuscleGroup.ADDUCTORS, MuscleGroup.ABDUCTORS,
                    MuscleGroup.CALVES, MuscleGroup.TIBIALIS,
                    MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES -> blue
                    else -> red
                }
                SplitPreference.PUSH_PULL_LEGS -> when (muscle) {
                    MuscleGroup.CHEST, MuscleGroup.FRONT_DELTS, MuscleGroup.SIDE_DELTS,
                    MuscleGroup.TRICEPS, MuscleGroup.SERRATUS -> red
                    MuscleGroup.BICEPS, MuscleGroup.FOREARMS, MuscleGroup.UPPER_TRAPS,
                    MuscleGroup.NECK, MuscleGroup.LATS, MuscleGroup.UPPER_BACK -> green
                    MuscleGroup.ABS, MuscleGroup.OBLIQUES -> amber
                    else -> blue
                }
            }
        },
        modifier = modifier
    )
}

/**
 * Circular color-coded RIR badge matching the set-by-set cycle preview & RIR scale explainer (02:56, 03:38).
 */
@Composable
fun CircularRirBadge(
    rir: Int,
    modifier: Modifier = Modifier,
    size: Dp = 26.dp
) {
    val color = rirPillColor(rir)
    val text = if (rir >= 6) "6+" else "$rir"
    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = color.copy(alpha = 0.24f),
        border = BorderStroke(1.5.dp, color)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                color = color,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

object ForgeIconCatalog {
    val gymIcons: List<Pair<String, ImageVector>> = listOf(
        "domain" to Icons.Rounded.Domain,
        "apartment" to Icons.Rounded.Apartment,
        "warehouse" to Icons.Rounded.Warehouse,
        "storefront" to Icons.Rounded.Storefront,
        "garage" to Icons.Rounded.Garage,
        "home" to Icons.Rounded.Home,
        "handyman" to Icons.Rounded.Handyman,
        "fitness_center" to Icons.Rounded.FitnessCenter
    )

    val programIcons: List<Pair<String, ImageVector>> = listOf(
        "fitness_center" to Icons.Rounded.FitnessCenter,
        "bolt" to Icons.Rounded.Bolt,
        "whatshot" to Icons.Rounded.Whatshot,
        "local_fire" to Icons.Rounded.LocalFireDepartment,
        "trophy" to Icons.Rounded.EmojiEvents,
        "shield" to Icons.Rounded.Shield,
        "rocket" to Icons.Rounded.RocketLaunch,
        "star" to Icons.Rounded.Star,
        "trending" to Icons.Rounded.TrendingUp,
        "gymnastics" to Icons.Rounded.SportsGymnastics,
        "martial" to Icons.Rounded.SportsMartialArts,
        "mma" to Icons.Rounded.SportsMma,
        "run" to Icons.Rounded.DirectionsRun,
        "medal" to Icons.Rounded.MilitaryTech,
        "premium" to Icons.Rounded.WorkspacePremium,
        "heart" to Icons.Rounded.MonitorHeart,
        "flash" to Icons.Rounded.FlashOn,
        "timer" to Icons.Rounded.Timer,
        "flag" to Icons.Rounded.Flag,
        "awesome" to Icons.Rounded.AutoAwesome,
        "favorite" to Icons.Rounded.Favorite,
        "accessibility" to Icons.Rounded.AccessibilityNew,
        "zen" to Icons.Rounded.SelfImprovement,
        "home" to Icons.Rounded.Home
    )

    fun resolve(key: String): ImageVector {
        return (programIcons + gymIcons).firstOrNull { it.first == key }?.second
            ?: Icons.Rounded.FitnessCenter
    }
}
