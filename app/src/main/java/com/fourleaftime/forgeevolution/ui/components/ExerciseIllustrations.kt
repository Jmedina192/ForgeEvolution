package com.fourleaftime.forgeevolution.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.fourleaftime.forgeevolution.shared.data.local.ExerciseEntity
import com.fourleaftime.forgeevolution.shared.data.local.ExerciseMuscleMapEntity
import com.fourleaftime.forgeevolution.shared.data.seed.ForgeSeedData
import com.fourleaftime.forgeevolution.shared.model.EquipmentType
import com.fourleaftime.forgeevolution.shared.model.MovementPattern
import com.fourleaftime.forgeevolution.shared.model.MuscleGroup
import com.fourleaftime.forgeevolution.ui.theme.ForgeBorderSubtle
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorder
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonSurface
import com.fourleaftime.forgeevolution.ui.theme.ForgeCardBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeEvolutionTheme
import com.fourleaftime.forgeevolution.ui.theme.ForgeIconTileBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeIconTintActive
import com.fourleaftime.forgeevolution.ui.theme.ForgeObsidian
import com.fourleaftime.forgeevolution.ui.theme.ForgePrimaryAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeTextPrimary
import com.fourleaftime.forgeevolution.ui.theme.ForgeTextSecondary
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private enum class ExercisePose {
    BENCH_PRESS,
    INCLINE_PRESS,
    PUSH_UP,
    DIP,
    OVERHEAD_PRESS,
    PULL_UP,
    LAT_PULLDOWN,
    BENT_ROW,
    SEATED_ROW,
    SQUAT,
    LEG_PRESS,
    LUNGE_SPLIT,
    HINGE_DEADLIFT,
    HIP_THRUST,
    LEG_EXTENSION,
    LEG_CURL,
    CALF_RAISE,
    LATERAL_RAISE,
    BICEP_CURL,
    TRICEP_OVERHEAD,
    TRICEP_PUSHDOWN,
    CHEST_FLY,
    FACE_PULL,
    CORE_CRUNCH,
    HANGING_LEG_RAISE,
    SHRUG,
    CARDIO_TREADMILL,
    CARDIO_RUN,
    CARDIO_BIKE,
    CARDIO_ROW_ERG,
    CARDIO_STAIRS,
    CARDIO_JUMP_ROPE
}

private fun resolvePose(exercise: ExerciseEntity): ExercisePose {
    val id = exercise.id.lowercase()
    return when {
        "treadmill" in id -> ExercisePose.CARDIO_TREADMILL
        "outdoor_zone2_run" in id || "bodyweight_hiit" in id -> ExercisePose.CARDIO_RUN
        "bike" in id -> ExercisePose.CARDIO_BIKE
        "rowing_erg" in id || "rowing_500m" in id -> ExercisePose.CARDIO_ROW_ERG
        "stair_climber" in id -> ExercisePose.CARDIO_STAIRS
        "jump_rope" in id -> ExercisePose.CARDIO_JUMP_ROPE
        "incline" in id && "curl" !in id -> ExercisePose.INCLINE_PRESS
        "push_up" in id -> ExercisePose.PUSH_UP
        "dip" in id -> ExercisePose.DIP
        "bench" in id || "floor_press" in id || "chest_press" in id -> ExercisePose.BENCH_PRESS
        "chest_fly" in id -> ExercisePose.CHEST_FLY
        "ohp" in id || "shoulder_press" in id -> ExercisePose.OVERHEAD_PRESS
        "pull_up" in id || "chin_up" in id -> ExercisePose.PULL_UP
        "pulldown" in id || "pullover" in id -> ExercisePose.LAT_PULLDOWN
        "seated_cable_row" in id -> ExercisePose.SEATED_ROW
        "row" in id -> ExercisePose.BENT_ROW
        "leg_press" in id -> ExercisePose.LEG_PRESS
        "split_squat" in id || "lunge" in id -> ExercisePose.LUNGE_SPLIT
        "squat" in id -> ExercisePose.SQUAT
        "hip_thrust" in id -> ExercisePose.HIP_THRUST
        "deadlift" in id || "swing" in id || "back_extension" in id -> ExercisePose.HINGE_DEADLIFT
        "leg_extension" in id || "adductor" in id || "abductor" in id -> ExercisePose.LEG_EXTENSION
        "leg_curl" in id -> ExercisePose.LEG_CURL
        "calf" in id || "tibialis" in id -> ExercisePose.CALF_RAISE
        "lateral_raise" in id || "rear_delt" in id || "pec_deck" in id -> ExercisePose.LATERAL_RAISE
        "face_pull" in id -> ExercisePose.FACE_PULL
        "curl" in id -> ExercisePose.BICEP_CURL
        "overhead" in id && "tricep" in id -> ExercisePose.TRICEP_OVERHEAD
        "pushdown" in id || "tricep" in id -> ExercisePose.TRICEP_PUSHDOWN
        "shrug" in id || "neck" in id -> ExercisePose.SHRUG
        "hanging_leg_raise" in id -> ExercisePose.HANGING_LEG_RAISE
        "crunch" in id || "dead_bug" in id || "plank" in id || "pallof" in id -> ExercisePose.CORE_CRUNCH
        "serratus" in id -> ExercisePose.PUSH_UP
        else -> when (exercise.movementPattern) {
            MovementPattern.HORIZONTAL_PUSH -> ExercisePose.BENCH_PRESS
            MovementPattern.VERTICAL_PUSH -> ExercisePose.OVERHEAD_PRESS
            MovementPattern.HORIZONTAL_PULL -> ExercisePose.BENT_ROW
            MovementPattern.VERTICAL_PULL -> ExercisePose.LAT_PULLDOWN
            MovementPattern.SQUAT -> ExercisePose.SQUAT
            MovementPattern.HINGE -> ExercisePose.HINGE_DEADLIFT
            MovementPattern.LUNGE -> ExercisePose.LUNGE_SPLIT
            MovementPattern.ISOLATION_UPPER -> ExercisePose.BICEP_CURL
            MovementPattern.ISOLATION_LOWER -> ExercisePose.LEG_EXTENSION
            MovementPattern.CORE -> ExercisePose.CORE_CRUNCH
            MovementPattern.CARDIO_LISS -> ExercisePose.CARDIO_TREADMILL
            MovementPattern.CARDIO_HIIT -> ExercisePose.CARDIO_RUN
        }
    }
}

/**
 * Shared color system for anatomical exercise diagrams and muscle role badges:
 * - Primary muscle (>= 1.0x): Vivid Coral-Red
 * - Secondary muscle (>= 0.5x): Warm Amber
 * - Stabilizer / Assisting (> 0x): Cool Steel Blue
 */
object AnatomicalMuscleColors {
    val primary = Color(0xFFF25F5C)        // Vivid Coral-Red for primary movers
    val secondary = Color(0xFFF59E0B)      // Warm Amber for secondary movers
    val stabilizer = Color(0xFF38BDF8)     // Cool Steel Blue for stabilizers

    val silhouette = Color(0xFF151F33)     // Deep anatomical navy silhouette
    val silhouetteBack = Color(0xFF101828) // Darker far-side limbs for depth
    val silhouetteStroke = Color(0xFF475C7A)
    val inactiveMuscle = Color(0xFF5A7296) // Clear slate-blue resting muscle plates
    val seam = Color(0xFF0E1626)           // Crisp dark muscle divider seams
    val motionArrow = Color(0xFFCBD5E1)    // Neutral silver-slate so arrows never clash with Amber muscles

    val equipMetal = Color(0xFF94A3B8)
    val equipDark = Color(0xFF334155)
    val pad = Color(0xFF2B3548)
    val floor = Color(0xFF2D3748)

    fun colorForCredit(credit: Double): Color = when {
        credit >= 1.0 -> primary
        credit >= 0.5 -> secondary
        credit > 0.0 -> stabilizer
        else -> inactiveMuscle
    }
}

// Fast lookup of built-in muscle credits so ExerciseThumbnail always highlights accurate muscles
// even when callers only pass an ExerciseEntity.
private val DefaultMuscleCreditsByExerciseId: Map<String, Map<MuscleGroup, Double>> by lazy {
    ForgeSeedData.exercises.associate { spec ->
        spec.entity.id to spec.credits.toMap()
    }
}

private fun resolveMuscleCredits(
    exercise: ExerciseEntity,
    muscleMaps: List<ExerciseMuscleMapEntity>
): Map<MuscleGroup, Double> {
    if (muscleMaps.isNotEmpty()) {
        return muscleMaps.mapNotNull { m ->
            MuscleGroup.fromKey(m.muscleGroup)?.let { it to m.volumeCredit }
        }.toMap()
    }
    return DefaultMuscleCreditsByExerciseId[exercise.id].orEmpty()
}

private fun Map<MuscleGroup, Double>.colorFor(vararg muscles: MuscleGroup): Color {
    val maxCredit = muscles.maxOfOrNull { this[it] ?: 0.0 } ?: 0.0
    return AnatomicalMuscleColors.colorForCredit(maxCredit)
}

/**
 * Splits a dense paragraph of form cues into crisp, numbered action steps for effortless scanning.
 */
fun parseFormCueSteps(rawCues: String): List<String> {
    val trimmed = rawCues.trim()
    if (trimmed.isEmpty()) return emptyList()

    val sentences = trimmed
        .split(Regex("""\n+|(?<=[.!?])\s+|;\s*"""))
        .map { it.trim().trimEnd('.') }
        .filter { it.isNotEmpty() }

    val rawSteps = mutableListOf<String>()
    for (sentence in sentences) {
        val clauses = sentence.split(Regex(""",\s+"""))
        if (clauses.size >= 2 && sentences.size <= 2) {
            val merged = mutableListOf<String>()
            for (clause in clauses) {
                val clean = clause.trim()
                if (clean.isEmpty()) continue
                if (merged.isNotEmpty() && clean.split(" ").size <= 2 && merged.last().length < 24) {
                    merged[merged.lastIndex] = "${merged.last()}, $clean"
                } else {
                    merged += clean
                }
            }
            rawSteps += merged
        } else {
            rawSteps += sentence
        }
    }

    return rawSteps
        .map { step ->
            val cleaned = step.trim().trimEnd('.', ',', ';')
            cleaned.replaceFirstChar { ch -> if (ch.isLowerCase()) ch.titlecase() else ch.toString() }
        }
        .filter { it.isNotEmpty() }
}

/**
 * Compact anatomical exercise illustration showing the athlete in the exact pose with
 * primary muscles highlighted in red, secondary in amber, and stabilizers in steel blue.
 */
@Composable
fun ExerciseThumbnail(
    exercise: ExerciseEntity,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp,
    accentColor: Color = AnatomicalMuscleColors.motionArrow,
    muscleMaps: List<ExerciseMuscleMapEntity> = emptyList()
) {
    val pose = remember(exercise.id, exercise.movementPattern) { resolvePose(exercise) }
    val credits = remember(exercise.id, muscleMaps) { resolveMuscleCredits(exercise, muscleMaps) }

    Surface(
        modifier = modifier.size(size),
        color = Color(0xFF1C212B),
        border = BorderStroke(1.dp, ForgeBorderSubtle),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawExercisePose(
                    pose = pose,
                    equipment = exercise.equipmentType,
                    credits = credits,
                    arrowColor = accentColor
                )
            }
        }
    }
}

/**
 * Visual "How to Perform" guide card combining an anatomical muscle-highlighted demonstration,
 * color-coded target muscle chips, numbered step-by-step instructions, and a Watch Tutorial Video button.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseHowToCard(
    exercise: ExerciseEntity,
    modifier: Modifier = Modifier,
    muscleMaps: List<ExerciseMuscleMapEntity> = emptyList()
) {
    val context = LocalContext.current
    val pose = remember(exercise.id, exercise.movementPattern) { resolvePose(exercise) }
    val credits = remember(exercise.id, muscleMaps) { resolveMuscleCredits(exercise, muscleMaps) }
    val steps = remember(exercise.formCues) { parseFormCueSteps(exercise.formCues) }
    val sortedMuscles = remember(credits) {
        credits.entries.sortedByDescending { it.value }.map { it.key to it.value }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = ForgeCardBackground,
        border = BorderStroke(1.dp, ForgeBorderSubtle),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header row: Anatomical demonstration + metadata & color-matched muscle chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xFF1C212B),
                    border = BorderStroke(1.dp, ForgeBorderSubtle),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(110.dp)
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp)
                    ) {
                        drawExercisePose(
                            pose = pose,
                            equipment = exercise.equipmentType,
                            credits = credits,
                            arrowColor = AnatomicalMuscleColors.motionArrow
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "HOW TO PERFORM",
                        style = MaterialTheme.typography.labelSmall,
                        color = ForgePrimaryAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = exercise.movementPattern.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = ForgeTextPrimary
                    )
                    CompactEquipmentChip(exercise = exercise)
                    if (sortedMuscles.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            sortedMuscles.forEach { (muscle, credit) ->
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
            }

            // Compact muscle color legend matching the anatomical figure
            if (sortedMuscles.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MuscleRoleLegendDot(AnatomicalMuscleColors.primary, "Primary")
                    MuscleRoleLegendDot(AnatomicalMuscleColors.secondary, "Secondary")
                    MuscleRoleLegendDot(AnatomicalMuscleColors.stabilizer, "Stabilizer")
                }
            }

            if (steps.isNotEmpty()) {
                HorizontalDivider(color = ForgeBorderSubtle)

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    steps.forEachIndexed { index, step ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 1.dp)
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(ForgeIconTileBackground),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ForgeIconTintActive
                                )
                            }
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                color = ForgeTextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Watch Tutorial Video option
            OutlinedButton(
                onClick = {
                    val query = Uri.encode("how to do ${exercise.name} proper form tutorial")
                    val videoIntent = Intent(
                        Intent.ACTION_VIEW,
                        "https://www.youtube.com/results?search_query=$query".toUri()
                    )
                    runCatching { context.startActivity(videoIntent) }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = ForgeButtonSurface,
                    contentColor = ForgeTextPrimary
                ),
                border = BorderStroke(1.dp, ForgeButtonBorder),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayCircleOutline,
                    contentDescription = null,
                    tint = ForgePrimaryAccent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Watch Tutorial Video",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = ForgeTextPrimary
                )
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = ForgeTextSecondary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun MuscleRoleLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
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

// =========================================================================
// ANATOMICAL SILHOUETTE + MUSCLE-BELLY OVERLAY PRIMITIVES
// =========================================================================

private fun DrawScope.drawTaperedSegment(
    a: Offset,
    b: Offset,
    rA: Float,
    rB: Float,
    color: Color,
    bulgeFactor: Float = 0.08f,
    outlineColor: Color? = null,
    outlineWidth: Float = 1.1f
) {
    val dx = b.x - a.x
    val dy = b.y - a.y
    val len = hypot(dx, dy).coerceAtLeast(0.001f)
    val nx = -dy / len
    val ny = dx / len

    val midX = (a.x + b.x) * 0.5f
    val midY = (a.y + b.y) * 0.5f
    val midR = (rA + rB) * 0.5f * (1f + bulgeFactor)

    val path = Path().apply {
        moveTo(a.x + nx * rA, a.y + ny * rA)
        quadraticTo(midX + nx * midR, midY + ny * midR, b.x + nx * rB, b.y + ny * rB)
        lineTo(b.x - nx * rB, b.y - ny * rB)
        quadraticTo(midX - nx * midR, midY - ny * midR, a.x - nx * rA, a.y - ny * rA)
        close()
    }
    drawPath(path, color = color)
    drawCircle(color = color, radius = rA, center = a)
    drawCircle(color = color, radius = rB, center = b)
    if (outlineColor != null) {
        drawPath(
            path,
            color = outlineColor,
            style = Stroke(width = outlineWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/**
 * Draws a sculpted muscle belly (fusiform teardrop/spindle) along an axis [a]..[b] with a crisp dark seam.
 */
private fun DrawScope.drawMuscleBelly(
    a: Offset,
    b: Offset,
    width: Float,
    lateralShift: Float = 0f,
    color: Color
) {
    val dx = b.x - a.x
    val dy = b.y - a.y
    val len = hypot(dx, dy).coerceAtLeast(0.001f)
    val nx = -dy / len
    val ny = dx / len

    val midX = (a.x + b.x) * 0.5f + nx * lateralShift
    val midY = (a.y + b.y) * 0.5f + ny * lateralShift
    val startX = a.x + nx * (lateralShift * 0.4f)
    val startY = a.y + ny * (lateralShift * 0.4f)
    val endX = b.x + nx * (lateralShift * 0.4f)
    val endY = b.y + ny * (lateralShift * 0.4f)

    val path = Path().apply {
        moveTo(startX, startY)
        quadraticTo(midX + nx * width, midY + ny * width, endX, endY)
        quadraticTo(midX - nx * width, midY - ny * width, startX, startY)
        close()
    }
    drawPath(path, color = color)
    drawPath(
        path,
        color = AnatomicalMuscleColors.seam,
        style = Stroke(width = (size.minDimension * 0.011f).coerceIn(0.6f, 1.3f), join = StrokeJoin.Round)
    )
}

/**
 * Draws an anatomical arm silhouette with individually color-mapped Deltoid, Bicep, Tricep, and Forearm bellies.
 * Automatically places the Bicep on the inner elbow-flexion side and the Tricep on the outer side.
 */
private fun DrawScope.drawArm(
    shoulder: Offset,
    elbow: Offset,
    hand: Offset,
    scale: Float,
    credits: Map<MuscleGroup, Double>,
    isBack: Boolean = false
) {
    val base = if (isBack) AnatomicalMuscleColors.silhouetteBack else AnatomicalMuscleColors.silhouette
    val outline = if (isBack) null else AnatomicalMuscleColors.silhouetteStroke
    val outlineW = (scale * 0.011f).coerceIn(0.7f, 1.3f)

    // Base dark anatomical arm silhouette
    drawTaperedSegment(shoulder, elbow, scale * 0.056f, scale * 0.036f, base, bulgeFactor = 0.16f, outlineColor = outline, outlineWidth = outlineW)
    drawTaperedSegment(elbow, hand, scale * 0.035f, scale * 0.022f, base, bulgeFactor = 0.12f, outlineColor = outline, outlineWidth = outlineW)
    drawCircle(color = base, radius = scale * 0.026f, center = hand)

    if (!isBack) {
        val deltColor = credits.colorFor(MuscleGroup.FRONT_DELTS, MuscleGroup.SIDE_DELTS, MuscleGroup.REAR_DELTS)
        val bicepColor = credits.colorFor(MuscleGroup.BICEPS)
        val tricepColor = credits.colorFor(MuscleGroup.TRICEPS)
        val forearmColor = credits.colorFor(MuscleGroup.FOREARMS)

        // Compute elbow bend normal so Bicep always sits on the inner (anterior) flexion side
        val udx = elbow.x - shoulder.x
        val udy = elbow.y - shoulder.y
        val uLen = hypot(udx, udy).coerceAtLeast(0.001f)
        val nx = -udy / uLen
        val ny = udx / uLen
        val cross = nx * (hand.x - elbow.x) + ny * (hand.y - elbow.y)
        val bicepSign = when {
            cross > 0.5f -> 1f
            cross < -0.5f -> -1f
            else -> -1f
        }

        // Forearm muscle belly
        val forearmEnd = Offset(elbow.x + (hand.x - elbow.x) * 0.80f, elbow.y + (hand.y - elbow.y) * 0.80f)
        drawMuscleBelly(elbow, forearmEnd, width = scale * 0.027f, color = forearmColor)

        // Upper arm split: bold Bicep (inner) & Tricep (outer) bellies
        val upperStart = Offset(shoulder.x + udx * 0.24f, shoulder.y + udy * 0.24f)
        val upperEnd = Offset(shoulder.x + udx * 0.94f, shoulder.y + udy * 0.94f)
        drawMuscleBelly(upperStart, upperEnd, width = scale * 0.029f, lateralShift = bicepSign * scale * 0.017f, color = bicepColor)
        drawMuscleBelly(upperStart, upperEnd, width = scale * 0.030f, lateralShift = -bicepSign * scale * 0.017f, color = tricepColor)

        // Sculpted Deltoid cap over shoulder joint
        val deltStart = Offset(shoulder.x - udx * 0.06f, shoulder.y - udy * 0.06f)
        val deltTip = Offset(shoulder.x + udx * 0.44f, shoulder.y + udy * 0.44f)
        drawMuscleBelly(deltStart, deltTip, width = scale * 0.048f, color = deltColor)
    }
}

/**
 * Draws an anatomical leg silhouette with bold color-mapped Glute, Quad, Hamstring, Calf, and Tibialis bellies.
 */
private fun DrawScope.drawLeg(
    hip: Offset,
    knee: Offset,
    ankle: Offset,
    footTip: Offset,
    scale: Float,
    credits: Map<MuscleGroup, Double>,
    isBack: Boolean = false,
    facingRight: Boolean = true
) {
    val base = if (isBack) AnatomicalMuscleColors.silhouetteBack else AnatomicalMuscleColors.silhouette
    val outline = if (isBack) null else AnatomicalMuscleColors.silhouetteStroke
    val outlineW = (scale * 0.011f).coerceIn(0.7f, 1.3f)

    // Base dark anatomical leg & sleek silhouette
    drawTaperedSegment(hip, knee, scale * 0.068f, scale * 0.043f, base, bulgeFactor = 0.15f, outlineColor = outline, outlineWidth = outlineW)
    drawTaperedSegment(knee, ankle, scale * 0.042f, scale * 0.025f, base, bulgeFactor = 0.18f, outlineColor = outline, outlineWidth = outlineW)
    val heel = Offset(ankle.x - (footTip.x - ankle.x) * 0.22f, ankle.y + scale * 0.008f)
    drawTaperedSegment(heel, footTip, scale * 0.026f, scale * 0.018f, base, bulgeFactor = 0.06f, outlineColor = outline, outlineWidth = outlineW)

    if (!isBack) {
        val gluteColor = credits.colorFor(MuscleGroup.GLUTES, MuscleGroup.ABDUCTORS)
        val quadColor = credits.colorFor(MuscleGroup.QUADS, MuscleGroup.ADDUCTORS)
        val hamColor = credits.colorFor(MuscleGroup.HAMSTRINGS)
        val calfColor = credits.colorFor(MuscleGroup.CALVES)
        val tibColor = credits.colorFor(MuscleGroup.TIBIALIS)

        val dx = knee.x - hip.x
        val dy = knee.y - hip.y
        val len = hypot(dx, dy).coerceAtLeast(0.001f)
        val ux = dx / len
        val uy = dy / len

        // Direction sign so Quad is on anterior thigh and Hamstring/Glute are on posterior thigh
        val frontSign = if (facingRight) -1f else 1f
        val thighStart = Offset(hip.x + dx * 0.12f, hip.y + dy * 0.12f)
        val thighEnd = Offset(hip.x + dx * 0.92f, hip.y + dy * 0.92f)
        drawMuscleBelly(thighStart, thighEnd, width = scale * 0.036f, lateralShift = frontSign * scale * 0.022f, color = quadColor)
        drawMuscleBelly(thighStart, thighEnd, width = scale * 0.034f, lateralShift = -frontSign * scale * 0.022f, color = hamColor)

        // Bold sculpted Glute lobe wrapping rear of hip
        val gluteStart = Offset(hip.x - ux * scale * 0.032f, hip.y - uy * scale * 0.032f)
        val gluteEnd = Offset(hip.x + ux * scale * 0.058f, hip.y + uy * scale * 0.058f)
        drawMuscleBelly(gluteStart, gluteEnd, width = scale * 0.048f, lateralShift = -frontSign * scale * 0.026f, color = gluteColor)

        // Lower leg: bold Calf (posterior) & Tibialis (anterior)
        val shinStart = Offset(knee.x + (ankle.x - knee.x) * 0.08f, knee.y + (ankle.y - knee.y) * 0.08f)
        val shinEnd = Offset(knee.x + (ankle.x - knee.x) * 0.82f, knee.y + (ankle.y - knee.y) * 0.82f)
        drawMuscleBelly(shinStart, shinEnd, width = scale * 0.028f, lateralShift = -frontSign * scale * 0.015f, color = calfColor)
        drawMuscleBelly(shinStart, shinEnd, width = scale * 0.018f, lateralShift = frontSign * scale * 0.013f, color = tibColor)
    }
}

/**
 * Draws a sleek anatomical side-profile silhouette head rotated smoothly to match the athlete's real posture.
 */
private fun DrawScope.drawAnatomicalProfileHead(
    headCenter: Offset,
    scale: Float,
    facingRight: Boolean,
    headTiltDeg: Float
) {
    val r = scale * 0.075f
    withTransform({
        rotate(degrees = headTiltDeg, pivot = headCenter)
        if (!facingRight) {
            scale(scaleX = -1f, scaleY = 1f, pivot = headCenter)
        }
    }) {
        val cx = headCenter.x
        val cy = headCenter.y

        val headPath = Path().apply {
            moveTo(cx - r * 0.56f, cy + r * 0.76f)
            cubicTo(cx - r * 1.08f, cy + r * 0.30f, cx - r * 1.02f, cy - r * 0.96f, cx - r * 0.02f, cy - r * 1.06f)
            cubicTo(cx + r * 0.64f, cy - r * 1.06f, cx + r * 0.90f, cy - r * 0.64f, cx + r * 0.88f, cy - r * 0.18f)
            lineTo(cx + r * 1.08f, cy + r * 0.12f)
            lineTo(cx + r * 0.86f, cy + r * 0.25f)
            cubicTo(cx + r * 0.90f, cy + r * 0.56f, cx + r * 0.74f, cy + r * 0.88f, cx + r * 0.34f, cy + r * 0.96f)
            cubicTo(cx + r * 0.02f, cy + r * 0.96f, cx - r * 0.32f, cy + r * 0.86f, cx - r * 0.56f, cy + r * 0.76f)
            close()
        }
        drawPath(headPath, color = AnatomicalMuscleColors.silhouette)
        drawPath(
            headPath,
            color = AnatomicalMuscleColors.silhouetteStroke,
            style = Stroke(width = (scale * 0.010f).coerceIn(0.6f, 1.2f), join = StrokeJoin.Round)
        )
    }
}

/**
 * Draws a sculpted anatomical side-profile torso with individual Chest, Lats/Upper Back,
 * Serratus, Abs/Obliques, Lower Back, Traps, and Neck muscle overlays.
 */
private fun DrawScope.drawTorsoAndHead(
    shoulder: Offset,
    hip: Offset,
    headCenter: Offset,
    scale: Float,
    credits: Map<MuscleGroup, Double>,
    facingRight: Boolean = true,
    headTiltDeg: Float = 0f
) {
    val base = AnatomicalMuscleColors.silhouette
    val outline = AnatomicalMuscleColors.silhouetteStroke
    val outlineW = (scale * 0.010f).coerceIn(0.6f, 1.2f)

    // Neck base silhouette + Neck muscle overlay
    val neckStart = Offset(shoulder.x + (headCenter.x - shoulder.x) * 0.16f, shoulder.y + (headCenter.y - shoulder.y) * 0.16f)
    val neckEnd = Offset(shoulder.x + (headCenter.x - shoulder.x) * 0.74f, shoulder.y + (headCenter.y - shoulder.y) * 0.74f)
    drawTaperedSegment(neckStart, neckEnd, scale * 0.036f, scale * 0.027f, base, bulgeFactor = 0.04f, outlineColor = outline, outlineWidth = outlineW)
    drawMuscleBelly(neckStart, neckEnd, width = scale * 0.020f, color = credits.colorFor(MuscleGroup.NECK, MuscleGroup.UPPER_TRAPS))

    // Torso base silhouette
    val waist = Offset(shoulder.x + (hip.x - shoulder.x) * 0.72f, shoulder.y + (hip.y - shoulder.y) * 0.72f)
    drawTaperedSegment(shoulder, waist, scale * 0.088f, scale * 0.064f, base, bulgeFactor = 0.12f, outlineColor = outline, outlineWidth = outlineW)
    drawTaperedSegment(waist, hip, scale * 0.066f, scale * 0.072f, base, bulgeFactor = 0.08f, outlineColor = outline, outlineWidth = outlineW)

    // Compute torso axis & front-side normal (pointing toward chest/abs)
    val dx = hip.x - shoulder.x
    val dy = hip.y - shoulder.y
    val len = hypot(dx, dy).coerceAtLeast(0.001f)
    val ux = dx / len
    val uy = dy / len
    // For upright torso (ux=0, uy=1): normal (-uy, ux) = (-1, 0) points LEFT; (+uy, -ux) = (+1, 0) points RIGHT.
    val frontSign = if (facingRight) 1f else -1f
    val fx = uy * frontSign
    val fy = -ux * frontSign

    fun torsoPt(tAlong: Float, tFront: Float): Offset = Offset(
        shoulder.x + ux * (len * tAlong) + fx * (scale * tFront),
        shoulder.y + uy * (len * tAlong) + fy * (scale * tFront)
    )

    // Bold Pectoral / Chest muscle plate (upper front)
    drawMuscleBelly(
        a = torsoPt(0.04f, 0.040f),
        b = torsoPt(0.47f, 0.048f),
        width = scale * 0.046f,
        color = credits.colorFor(MuscleGroup.CHEST)
    )

    // Bold Upper Back / Traps & Lats plates (upper/mid back)
    drawMuscleBelly(
        a = torsoPt(0.00f, -0.040f),
        b = torsoPt(0.40f, -0.046f),
        width = scale * 0.036f,
        color = credits.colorFor(MuscleGroup.UPPER_BACK, MuscleGroup.UPPER_TRAPS)
    )
    drawMuscleBelly(
        a = torsoPt(0.26f, -0.032f),
        b = torsoPt(0.70f, -0.036f),
        width = scale * 0.036f,
        color = credits.colorFor(MuscleGroup.LATS)
    )

    // Serratus patch (mid-front lateral ribs below pec)
    drawMuscleBelly(
        a = torsoPt(0.36f, 0.008f),
        b = torsoPt(0.56f, 0.006f),
        width = scale * 0.024f,
        color = credits.colorFor(MuscleGroup.SERRATUS)
    )

    // Segmented Abs / Obliques abdominal wall (mid-to-lower front)
    val absColor = credits.colorFor(MuscleGroup.ABS, MuscleGroup.OBLIQUES)
    drawMuscleBelly(
        a = torsoPt(0.46f, 0.038f),
        b = torsoPt(0.88f, 0.032f),
        width = scale * 0.036f,
        color = absColor
    )
    // Subtle anatomical ab segmentation seams
    val seamW = (scale * 0.010f).coerceIn(0.6f, 1.2f)
    drawLine(AnatomicalMuscleColors.seam, torsoPt(0.60f, 0.006f), torsoPt(0.60f, 0.068f), seamW)
    drawLine(AnatomicalMuscleColors.seam, torsoPt(0.74f, 0.006f), torsoPt(0.74f, 0.064f), seamW)

    // Lower Back / Erector plate (lower rear)
    drawMuscleBelly(
        a = torsoPt(0.60f, -0.036f),
        b = torsoPt(0.90f, -0.030f),
        width = scale * 0.028f,
        color = credits.colorFor(MuscleGroup.LOWER_BACK)
    )

    // Properly oriented anatomical profile head
    drawAnatomicalProfileHead(
        headCenter = headCenter,
        scale = scale,
        facingRight = facingRight,
        headTiltDeg = headTiltDeg
    )
}

/**
 * Draws a sculpted front-facing anatomical silhouette with color-mapped Traps, Neck,
 * Chest, Lats, Serratus, Abs, and Obliques plates.
 */
private fun DrawScope.drawFrontTorsoAndHead(
    cx: Float,
    shoulderY: Float,
    hipY: Float,
    scale: Float,
    credits: Map<MuscleGroup, Double>
) {
    val shW = scale * 0.128f
    val waistW = scale * 0.082f
    val hipW = scale * 0.098f
    val torsoH = hipY - shoulderY
    val waistY = shoulderY + torsoH * 0.74f
    val outlineW = (scale * 0.010f).coerceIn(0.6f, 1.2f)
    val seamW = (scale * 0.011f).coerceIn(0.6f, 1.3f)

    // Base dark silhouette torso + traps
    val bodyPath = Path().apply {
        moveTo(cx - scale * 0.032f, shoulderY - scale * 0.09f)
        lineTo(cx + scale * 0.032f, shoulderY - scale * 0.09f)
        quadraticTo(cx + scale * 0.062f, shoulderY - scale * 0.036f, cx + shW, shoulderY + scale * 0.01f)
        quadraticTo(cx + shW * 0.90f, shoulderY + torsoH * 0.36f, cx + waistW, waistY)
        lineTo(cx + hipW, hipY + scale * 0.045f)
        lineTo(cx - hipW, hipY + scale * 0.045f)
        lineTo(cx - waistW, waistY)
        quadraticTo(cx - shW * 0.90f, shoulderY + torsoH * 0.36f, cx - shW, shoulderY + scale * 0.01f)
        quadraticTo(cx - scale * 0.062f, shoulderY - scale * 0.036f, cx - scale * 0.032f, shoulderY - scale * 0.09f)
        close()
    }
    drawPath(bodyPath, color = AnatomicalMuscleColors.silhouette)
    drawPath(bodyPath, color = AnatomicalMuscleColors.silhouetteStroke, style = Stroke(width = outlineW, join = StrokeJoin.Round))

    val trapColor = credits.colorFor(MuscleGroup.UPPER_TRAPS, MuscleGroup.NECK)
    val chestColor = credits.colorFor(MuscleGroup.CHEST)
    val latColor = credits.colorFor(MuscleGroup.LATS, MuscleGroup.UPPER_BACK)
    val serratusColor = credits.colorFor(MuscleGroup.SERRATUS)
    val absColor = credits.colorFor(MuscleGroup.ABS)
    val obliqueColor = credits.colorFor(MuscleGroup.OBLIQUES)

    for (s in listOf(-1f, 1f)) {
        // Upper Traps slope
        val trap = Path().apply {
            moveTo(cx + s * scale * 0.010f, shoulderY - scale * 0.062f)
            lineTo(cx + s * scale * 0.034f, shoulderY - scale * 0.058f)
            lineTo(cx + s * shW * 0.72f, shoulderY - scale * 0.004f)
            lineTo(cx + s * scale * 0.010f, shoulderY + scale * 0.004f)
            close()
        }
        drawPath(trap, color = trapColor)
        drawPath(trap, color = AnatomicalMuscleColors.seam, style = Stroke(width = seamW, join = StrokeJoin.Round))

        // Sculpted Pectoral plate
        val pec = Path().apply {
            moveTo(cx + s * scale * 0.008f, shoulderY + torsoH * 0.06f)
            cubicTo(cx + s * shW * 0.45f, shoulderY + torsoH * 0.02f, cx + s * shW * 0.84f, shoulderY + torsoH * 0.08f, cx + s * shW * 0.82f, shoulderY + torsoH * 0.30f)
            cubicTo(cx + s * shW * 0.65f, shoulderY + torsoH * 0.42f, cx + s * shW * 0.16f, shoulderY + torsoH * 0.42f, cx + s * scale * 0.008f, shoulderY + torsoH * 0.34f)
            close()
        }
        drawPath(pec, color = chestColor)
        drawPath(pec, color = AnatomicalMuscleColors.seam, style = Stroke(width = seamW, join = StrokeJoin.Round))

        // Prominent Lateral Lats wing flaring under armpit
        val lat = Path().apply {
            moveTo(cx + s * shW * 0.72f, shoulderY + torsoH * 0.22f)
            cubicTo(cx + s * shW * 1.04f, shoulderY + torsoH * 0.36f, cx + s * waistW * 1.18f, shoulderY + torsoH * 0.54f, cx + s * waistW * 0.94f, shoulderY + torsoH * 0.68f)
            lineTo(cx + s * waistW * 0.66f, shoulderY + torsoH * 0.54f)
            close()
        }
        drawPath(lat, color = latColor)
        drawPath(lat, color = AnatomicalMuscleColors.seam, style = Stroke(width = seamW, join = StrokeJoin.Round))

        // Serratus rib patch
        drawMuscleBelly(
            a = Offset(cx + s * waistW * 0.76f, shoulderY + torsoH * 0.38f),
            b = Offset(cx + s * waistW * 0.82f, shoulderY + torsoH * 0.55f),
            width = scale * 0.015f,
            color = serratusColor
        )

        // Obliques side waist
        drawMuscleBelly(
            a = Offset(cx + s * waistW * 0.78f, shoulderY + torsoH * 0.55f),
            b = Offset(cx + s * waistW * 0.86f, waistY + torsoH * 0.10f),
            width = scale * 0.018f,
            color = obliqueColor
        )

        // Abs (2 clean vertical segmented blocks per side)
        val abTop = Path().apply {
            moveTo(cx + s * scale * 0.008f, shoulderY + torsoH * 0.44f)
            lineTo(cx + s * waistW * 0.58f, shoulderY + torsoH * 0.44f)
            lineTo(cx + s * waistW * 0.54f, shoulderY + torsoH * 0.66f)
            lineTo(cx + s * scale * 0.008f, shoulderY + torsoH * 0.66f)
            close()
        }
        drawPath(abTop, color = absColor)
        drawPath(abTop, color = AnatomicalMuscleColors.seam, style = Stroke(width = seamW, join = StrokeJoin.Round))

        val abBot = Path().apply {
            moveTo(cx + s * scale * 0.008f, shoulderY + torsoH * 0.68f)
            lineTo(cx + s * waistW * 0.52f, shoulderY + torsoH * 0.68f)
            lineTo(cx + s * waistW * 0.34f, waistY + torsoH * 0.12f)
            lineTo(cx + s * scale * 0.008f, waistY + torsoH * 0.12f)
            close()
        }
        drawPath(abBot, color = absColor)
        drawPath(abBot, color = AnatomicalMuscleColors.seam, style = Stroke(width = seamW, join = StrokeJoin.Round))
    }

    // Sleek anatomical front-facing head silhouette
    val headCenter = Offset(cx, shoulderY - scale * 0.150f)
    val rx = scale * 0.064f
    val ry = scale * 0.078f
    val headPath = Path().apply {
        moveTo(cx, headCenter.y - ry)
        cubicTo(cx + rx * 1.05f, headCenter.y - ry, cx + rx * 1.05f, headCenter.y + ry * 0.22f, cx + rx * 0.62f, headCenter.y + ry * 0.78f)
        quadraticTo(cx, headCenter.y + ry * 1.06f, cx - rx * 0.62f, headCenter.y + ry * 0.78f)
        cubicTo(cx - rx * 1.05f, headCenter.y + ry * 0.22f, cx - rx * 1.05f, headCenter.y - ry, cx, headCenter.y - ry)
        close()
    }
    drawPath(headPath, color = AnatomicalMuscleColors.silhouette)
    drawPath(headPath, color = AnatomicalMuscleColors.silhouetteStroke, style = Stroke(width = outlineW, join = StrokeJoin.Round))
}

private fun DrawScope.drawFloorLine(y: Float) {
    drawLine(
        color = AnatomicalMuscleColors.floor,
        start = Offset(size.width * 0.06f, y),
        end = Offset(size.width * 0.94f, y),
        strokeWidth = 2f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawBench(leftX: Float, rightX: Float, topY: Float, floorY: Float) {
    val padH = size.height * 0.065f
    drawRoundRect(
        color = AnatomicalMuscleColors.pad,
        topLeft = Offset(leftX, topY),
        size = Size(rightX - leftX, padH),
        cornerRadius = CornerRadius(4f, 4f)
    )
    val legStroke = (size.minDimension * 0.036f).coerceAtLeast(2f)
    drawLine(AnatomicalMuscleColors.equipMetal, Offset(leftX + (rightX - leftX) * 0.18f, topY + padH), Offset(leftX + (rightX - leftX) * 0.14f, floorY), legStroke, StrokeCap.Round)
    drawLine(AnatomicalMuscleColors.equipMetal, Offset(rightX - (rightX - leftX) * 0.18f, topY + padH), Offset(rightX - (rightX - leftX) * 0.14f, floorY), legStroke, StrokeCap.Round)
}

private fun DrawScope.drawBarbellWithPlates(left: Offset, right: Offset, plateRadius: Float) {
    val barStroke = (size.minDimension * 0.032f).coerceAtLeast(2f)
    drawLine(AnatomicalMuscleColors.equipMetal, left, right, barStroke, StrokeCap.Round)
    drawCircle(AnatomicalMuscleColors.equipDark, radius = plateRadius, center = left)
    drawCircle(AnatomicalMuscleColors.equipMetal, radius = plateRadius, center = left, style = Stroke(width = 2f))
    drawCircle(AnatomicalMuscleColors.equipDark, radius = plateRadius, center = right)
    drawCircle(AnatomicalMuscleColors.equipMetal, radius = plateRadius, center = right, style = Stroke(width = 2f))
}

private fun DrawScope.drawDumbbellAt(center: Offset, scale: Float, vertical: Boolean = false) {
    val w = scale * 0.095f
    val r = scale * 0.032f
    val a = if (vertical) Offset(center.x, center.y - w * 0.5f) else Offset(center.x - w * 0.5f, center.y)
    val b = if (vertical) Offset(center.x, center.y + w * 0.5f) else Offset(center.x + w * 0.5f, center.y)
    drawLine(AnatomicalMuscleColors.equipMetal, a, b, (scale * 0.026f).coerceAtLeast(2f), StrokeCap.Round)
    drawCircle(AnatomicalMuscleColors.equipDark, radius = r, center = a)
    drawCircle(AnatomicalMuscleColors.equipMetal, radius = r, center = a, style = Stroke(1.5f))
    drawCircle(AnatomicalMuscleColors.equipDark, radius = r, center = b)
    drawCircle(AnatomicalMuscleColors.equipMetal, radius = r, center = b, style = Stroke(1.5f))
}

private fun DrawScope.drawMotionArrow(from: Offset, to: Offset, color: Color) {
    val stroke = (size.minDimension * 0.026f).coerceAtLeast(1.5f)
    val subtleColor = color.copy(alpha = 0.72f)
    drawLine(color = subtleColor, start = from, end = to, strokeWidth = stroke, cap = StrokeCap.Round)
    val angle = atan2(to.y - from.y, to.x - from.x)
    val headLen = size.minDimension * 0.072f
    val spread = (PI / 5.5).toFloat()
    val p1 = Offset(to.x - headLen * cos(angle - spread), to.y - headLen * sin(angle - spread))
    val p2 = Offset(to.x - headLen * cos(angle + spread), to.y - headLen * sin(angle + spread))
    drawLine(color = subtleColor, start = to, end = p1, strokeWidth = stroke, cap = StrokeCap.Round)
    drawLine(color = subtleColor, start = to, end = p2, strokeWidth = stroke, cap = StrokeCap.Round)
}

// =========================================================================
// ALL 32 ANATOMICAL EXERCISE & CARDIO POSES WITH DYNAMIC MUSCLE COLORING
// =========================================================================

private fun DrawScope.drawExercisePose(
    pose: ExercisePose,
    equipment: EquipmentType,
    credits: Map<MuscleGroup, Double>,
    arrowColor: Color
) {
    val w = size.width
    val h = size.height
    val s = minOf(w, h)
    val floorY = h * 0.88f

    when (pose) {
        ExercisePose.BENCH_PRESS -> {
            drawFloorLine(floorY)
            drawBench(w * 0.14f, w * 0.72f, h * 0.64f, floorY)
            drawLeg(Offset(w * 0.60f, h * 0.59f), Offset(w * 0.76f, h * 0.62f), Offset(w * 0.78f, floorY - s * 0.03f), Offset(w * 0.85f, floorY - s * 0.03f), s, credits, isBack = true)
            drawArm(Offset(w * 0.34f, h * 0.57f), Offset(w * 0.36f, h * 0.43f), Offset(w * 0.37f, h * 0.30f), s, credits, isBack = true)
            drawTorsoAndHead(
                shoulder = Offset(w * 0.32f, h * 0.58f),
                hip = Offset(w * 0.60f, h * 0.59f),
                headCenter = Offset(w * 0.19f, h * 0.57f),
                scale = s,
                credits = credits,
                facingRight = true,
                headTiltDeg = -85f
            )
            drawLeg(Offset(w * 0.61f, h * 0.60f), Offset(w * 0.74f, h * 0.64f), Offset(w * 0.74f, floorY - s * 0.02f), Offset(w * 0.82f, floorY - s * 0.02f), s, credits)
            val hand = Offset(w * 0.39f, h * 0.28f)
            drawArm(Offset(w * 0.33f, h * 0.58f), Offset(w * 0.39f, h * 0.44f), hand, s, credits)
            if (equipment == EquipmentType.DUMBBELL) {
                drawDumbbellAt(hand, s)
            } else {
                drawCircle(AnatomicalMuscleColors.equipDark, radius = s * 0.115f, center = hand)
                drawCircle(AnatomicalMuscleColors.equipMetal, radius = s * 0.115f, center = hand, style = Stroke(2.2f))
                drawCircle(AnatomicalMuscleColors.equipMetal, radius = s * 0.025f, center = hand)
            }
            drawMotionArrow(Offset(w * 0.57f, h * 0.44f), Offset(w * 0.57f, h * 0.22f), arrowColor)
        }

        ExercisePose.INCLINE_PRESS -> {
            drawFloorLine(floorY)
            drawLine(AnatomicalMuscleColors.pad, Offset(w * 0.24f, h * 0.36f), Offset(w * 0.56f, h * 0.66f), s * 0.075f, StrokeCap.Round)
            drawLine(AnatomicalMuscleColors.pad, Offset(w * 0.56f, h * 0.66f), Offset(w * 0.73f, h * 0.66f), s * 0.075f, StrokeCap.Round)
            drawLine(AnatomicalMuscleColors.equipMetal, Offset(w * 0.38f, h * 0.52f), Offset(w * 0.34f, floorY), s * 0.034f, StrokeCap.Round)
            drawLine(AnatomicalMuscleColors.equipMetal, Offset(w * 0.64f, h * 0.68f), Offset(w * 0.64f, floorY), s * 0.034f, StrokeCap.Round)

            drawTorsoAndHead(
                shoulder = Offset(w * 0.38f, h * 0.42f),
                hip = Offset(w * 0.59f, h * 0.61f),
                headCenter = Offset(w * 0.29f, h * 0.31f),
                scale = s,
                credits = credits,
                facingRight = true,
                headTiltDeg = -45f
            )
            drawLeg(Offset(w * 0.60f, h * 0.61f), Offset(w * 0.75f, h * 0.65f), Offset(w * 0.76f, floorY - s * 0.02f), Offset(w * 0.84f, floorY - s * 0.02f), s, credits)
            val hand = Offset(w * 0.52f, h * 0.19f)
            drawArm(Offset(w * 0.40f, h * 0.43f), Offset(w * 0.49f, h * 0.33f), hand, s, credits)
            drawDumbbellAt(hand, s)
            drawMotionArrow(Offset(w * 0.67f, h * 0.38f), Offset(w * 0.67f, h * 0.17f), arrowColor)
        }

        ExercisePose.PUSH_UP -> {
            drawFloorLine(floorY)
            drawArm(Offset(w * 0.70f, h * 0.50f), Offset(w * 0.71f, h * 0.68f), Offset(w * 0.77f, floorY - s * 0.02f), s, credits, isBack = true)
            drawLeg(Offset(w * 0.37f, h * 0.62f), Offset(w * 0.24f, h * 0.73f), Offset(w * 0.12f, floorY - s * 0.05f), Offset(w * 0.15f, floorY - s * 0.02f), s, credits, isBack = true)
            drawTorsoAndHead(
                shoulder = Offset(w * 0.66f, h * 0.50f),
                hip = Offset(w * 0.38f, h * 0.62f),
                headCenter = Offset(w * 0.81f, h * 0.45f),
                scale = s,
                credits = credits,
                facingRight = true,
                headTiltDeg = 68f
            )
            drawLeg(Offset(w * 0.38f, h * 0.63f), Offset(w * 0.25f, h * 0.74f), Offset(w * 0.13f, floorY - s * 0.04f), Offset(w * 0.16f, floorY - s * 0.01f), s, credits)
            drawArm(Offset(w * 0.68f, h * 0.51f), Offset(w * 0.69f, h * 0.69f), Offset(w * 0.75f, floorY - s * 0.02f), s, credits)
            drawMotionArrow(Offset(w * 0.48f, h * 0.42f), Offset(w * 0.48f, h * 0.22f), arrowColor)
        }

        ExercisePose.DIP -> {
            drawFloorLine(floorY)
            drawLine(AnatomicalMuscleColors.equipMetal, Offset(w * 0.24f, h * 0.48f), Offset(w * 0.76f, h * 0.48f), s * 0.036f, StrokeCap.Round)
            drawLine(AnatomicalMuscleColors.equipDark, Offset(w * 0.28f, h * 0.48f), Offset(w * 0.28f, floorY), s * 0.038f, StrokeCap.Round)
            drawLine(AnatomicalMuscleColors.equipDark, Offset(w * 0.72f, h * 0.48f), Offset(w * 0.72f, floorY), s * 0.038f, StrokeCap.Round)

            drawTorsoAndHead(
                shoulder = Offset(w * 0.53f, h * 0.34f),
                hip = Offset(w * 0.47f, h * 0.56f),
                headCenter = Offset(w * 0.56f, h * 0.21f),
                scale = s,
                credits = credits,
                facingRight = true,
                headTiltDeg = 14f
            )
            drawLeg(Offset(w * 0.47f, h * 0.56f), Offset(w * 0.51f, h * 0.72f), Offset(w * 0.42f, h * 0.79f), Offset(w * 0.38f, h * 0.81f), s, credits)
            drawArm(Offset(w * 0.52f, h * 0.35f), Offset(w * 0.44f, h * 0.43f), Offset(w * 0.50f, h * 0.48f), s, credits)
            drawMotionArrow(Offset(w * 0.80f, h * 0.40f), Offset(w * 0.80f, h * 0.20f), arrowColor)
        }

        ExercisePose.OVERHEAD_PRESS -> {
            drawFloorLine(floorY)
            drawLeg(Offset(w * 0.43f, h * 0.59f), Offset(w * 0.41f, h * 0.74f), Offset(w * 0.41f, floorY - s * 0.02f), Offset(w * 0.37f, floorY - s * 0.02f), s, credits)
            drawLeg(Offset(w * 0.57f, h * 0.59f), Offset(w * 0.59f, h * 0.74f), Offset(w * 0.59f, floorY - s * 0.02f), Offset(w * 0.63f, floorY - s * 0.02f), s, credits)
            drawFrontTorsoAndHead(cx = w * 0.50f, shoulderY = h * 0.38f, hipY = h * 0.58f, scale = s, credits = credits)
            val lHand = Offset(w * 0.30f, h * 0.19f)
            val rHand = Offset(w * 0.70f, h * 0.19f)
            drawArm(Offset(w * 0.38f, h * 0.38f), Offset(w * 0.29f, h * 0.31f), lHand, s, credits)
            drawArm(Offset(w * 0.62f, h * 0.38f), Offset(w * 0.71f, h * 0.31f), rHand, s, credits)
            if (equipment == EquipmentType.DUMBBELL) {
                drawDumbbellAt(lHand, s)
                drawDumbbellAt(rHand, s)
            } else {
                drawBarbellWithPlates(Offset(w * 0.15f, h * 0.19f), Offset(w * 0.85f, h * 0.19f), s * 0.068f)
            }
            drawMotionArrow(Offset(w * 0.86f, h * 0.42f), Offset(w * 0.86f, h * 0.22f), arrowColor)
        }

        ExercisePose.PULL_UP -> {
            drawLine(AnatomicalMuscleColors.equipMetal, Offset(w * 0.12f, h * 0.14f), Offset(w * 0.88f, h * 0.14f), s * 0.042f, StrokeCap.Round)
            drawLeg(Offset(w * 0.44f, h * 0.58f), Offset(w * 0.44f, h * 0.74f), Offset(w * 0.48f, h * 0.85f), Offset(w * 0.51f, h * 0.86f), s, credits)
            drawLeg(Offset(w * 0.56f, h * 0.58f), Offset(w * 0.56f, h * 0.74f), Offset(w * 0.52f, h * 0.85f), Offset(w * 0.49f, h * 0.86f), s, credits)
            drawFrontTorsoAndHead(cx = w * 0.50f, shoulderY = h * 0.37f, hipY = h * 0.57f, scale = s, credits = credits)
            drawArm(Offset(w * 0.38f, h * 0.37f), Offset(w * 0.28f, h * 0.26f), Offset(w * 0.31f, h * 0.15f), s, credits)
            drawArm(Offset(w * 0.62f, h * 0.37f), Offset(w * 0.72f, h * 0.26f), Offset(w * 0.69f, h * 0.15f), s, credits)
            drawMotionArrow(Offset(w * 0.86f, h * 0.50f), Offset(w * 0.86f, h * 0.28f), arrowColor)
        }

        ExercisePose.LAT_PULLDOWN -> {
            drawFloorLine(floorY)
            drawLine(AnatomicalMuscleColors.equipMetal, Offset(w * 0.50f, h * 0.08f), Offset(w * 0.50f, h * 0.22f), 2.2f, StrokeCap.Round)
            drawLine(AnatomicalMuscleColors.equipMetal, Offset(w * 0.22f, h * 0.22f), Offset(w * 0.78f, h * 0.22f), s * 0.036f, StrokeCap.Round)
            drawRoundRect(AnatomicalMuscleColors.pad, Offset(w * 0.34f, h * 0.64f), Size(w * 0.32f, h * 0.06f), CornerRadius(4f, 4f))
            drawLine(AnatomicalMuscleColors.equipDark, Offset(w * 0.50f, h * 0.70f), Offset(w * 0.50f, floorY), s * 0.04f, StrokeCap.Round)

            drawLeg(Offset(w * 0.43f, h * 0.62f), Offset(w * 0.36f, h * 0.72f), Offset(w * 0.37f, floorY - s * 0.02f), Offset(w * 0.33f, floorY - s * 0.02f), s, credits)
            drawLeg(Offset(w * 0.57f, h * 0.62f), Offset(w * 0.64f, h * 0.72f), Offset(w * 0.63f, floorY - s * 0.02f), Offset(w * 0.67f, floorY - s * 0.02f), s, credits)
            drawFrontTorsoAndHead(cx = w * 0.50f, shoulderY = h * 0.42f, hipY = h * 0.61f, scale = s, credits = credits)
            drawArm(Offset(w * 0.38f, h * 0.42f), Offset(w * 0.24f, h * 0.34f), Offset(w * 0.28f, h * 0.23f), s, credits)
            drawArm(Offset(w * 0.62f, h * 0.42f), Offset(w * 0.76f, h * 0.34f), Offset(w * 0.72f, h * 0.23f), s, credits)
            drawMotionArrow(Offset(w * 0.87f, h * 0.24f), Offset(w * 0.87f, h * 0.45f), arrowColor)
        }

        ExercisePose.SEATED_ROW -> {
            drawFloorLine(floorY)
            drawLine(AnatomicalMuscleColors.equipDark, Offset(w * 0.86f, h * 0.14f), Offset(w * 0.86f, floorY), s * 0.05f, StrokeCap.Round)
            drawBench(w * 0.16f, w * 0.58f, h * 0.67f, floorY)
            drawLine(AnatomicalMuscleColors.equipMetal, Offset(w * 0.85f, h * 0.50f), Offset(w * 0.54f, h * 0.50f), 2.2f, StrokeCap.Round)

            drawLeg(Offset(w * 0.39f, h * 0.63f), Offset(w * 0.60f, h * 0.63f), Offset(w * 0.78f, h * 0.67f), Offset(w * 0.80f, h * 0.60f), s, credits, isBack = true)
            drawTorsoAndHead(
                shoulder = Offset(w * 0.34f, h * 0.38f),
                hip = Offset(w * 0.38f, h * 0.63f),
                headCenter = Offset(w * 0.34f, h * 0.24f),
                scale = s,
                credits = credits,
                facingRight = true,
                headTiltDeg = 0f
            )
            drawLeg(Offset(w * 0.40f, h * 0.64f), Offset(w * 0.61f, h * 0.65f), Offset(w * 0.79f, h * 0.69f), Offset(w * 0.81f, h * 0.62f), s, credits)
            drawArm(Offset(w * 0.35f, h * 0.40f), Offset(w * 0.26f, h * 0.53f), Offset(w * 0.52f, h * 0.50f), s, credits)
            drawMotionArrow(Offset(w * 0.72f, h * 0.37f), Offset(w * 0.50f, h * 0.37f), arrowColor)
        }

        ExercisePose.BENT_ROW -> {
            drawFloorLine(floorY)
            drawLeg(Offset(w * 0.37f, h * 0.54f), Offset(w * 0.43f, h * 0.71f), Offset(w * 0.38f, floorY - s * 0.02f), Offset(w * 0.46f, floorY - s * 0.02f), s, credits, isBack = true)
            drawArm(Offset(w * 0.63f, h * 0.42f), Offset(w * 0.56f, h * 0.54f), Offset(w * 0.64f, h * 0.66f), s, credits, isBack = true)
            drawTorsoAndHead(
                shoulder = Offset(w * 0.63f, h * 0.41f),
                hip = Offset(w * 0.37f, h * 0.54f),
                headCenter = Offset(w * 0.74f, h * 0.33f),
                scale = s,
                credits = credits,
                facingRight = true,
                headTiltDeg = 42f
            )
            drawLeg(Offset(w * 0.38f, h * 0.55f), Offset(w * 0.46f, h * 0.72f), Offset(w * 0.42f, floorY - s * 0.02f), Offset(w * 0.50f, floorY - s * 0.02f), s, credits)
            val hand = Offset(w * 0.62f, h * 0.66f)
            drawArm(Offset(w * 0.62f, h * 0.42f), Offset(w * 0.52f, h * 0.52f), hand, s, credits)
            if (equipment == EquipmentType.DUMBBELL) {
                drawDumbbellAt(hand, s)
            } else {
                drawCircle(AnatomicalMuscleColors.equipDark, radius = s * 0.095f, center = hand)
                drawCircle(AnatomicalMuscleColors.equipMetal, radius = s * 0.095f, center = hand, style = Stroke(2.2f))
            }
            drawMotionArrow(Offset(w * 0.84f, h * 0.66f), Offset(w * 0.84f, h * 0.46f), arrowColor)
        }

        ExercisePose.SQUAT -> {
            drawFloorLine(floorY)
            drawLeg(Offset(w * 0.37f, h * 0.60f), Offset(w * 0.61f, h * 0.63f), Offset(w * 0.52f, floorY - s * 0.02f), Offset(w * 0.61f, floorY - s * 0.02f), s, credits, isBack = true)
            drawTorsoAndHead(
                shoulder = Offset(w * 0.50f, h * 0.35f),
                hip = Offset(w * 0.36f, h * 0.60f),
                headCenter = Offset(w * 0.57f, h * 0.22f),
                scale = s,
                credits = credits,
                facingRight = true,
                headTiltDeg = 14f
            )
            drawLeg(Offset(w * 0.38f, h * 0.61f), Offset(w * 0.64f, h * 0.65f), Offset(w * 0.55f, floorY - s * 0.02f), Offset(w * 0.64f, floorY - s * 0.02f), s, credits)
            val barPos = Offset(w * 0.46f, h * 0.32f)
            drawArm(Offset(w * 0.50f, h * 0.36f), Offset(w * 0.42f, h * 0.44f), barPos, s, credits)
            if (equipment == EquipmentType.DUMBBELL || equipment == EquipmentType.KETTLEBELL) {
                drawDumbbellAt(Offset(w * 0.60f, h * 0.42f), s, vertical = true)
            } else {
                drawCircle(AnatomicalMuscleColors.equipDark, radius = s * 0.11f, center = barPos)
                drawCircle(AnatomicalMuscleColors.equipMetal, radius = s * 0.11f, center = barPos, style = Stroke(2.2f))
                drawCircle(AnatomicalMuscleColors.equipMetal, radius = s * 0.024f, center = barPos)
            }
            drawMotionArrow(Offset(w * 0.82f, h * 0.56f), Offset(w * 0.82f, h * 0.32f), arrowColor)
        }

        ExercisePose.LEG_PRESS -> {
            drawFloorLine(floorY)
            drawLine(AnatomicalMuscleColors.pad, Offset(w * 0.16f, h * 0.50f), Offset(w * 0.36f, h * 0.74f), s * 0.075f, StrokeCap.Round)
            drawLine(AnatomicalMuscleColors.equipDark, Offset(w * 0.36f, h * 0.74f), Offset(w * 0.82f, h * 0.26f), s * 0.036f, StrokeCap.Round)
            drawLine(AnatomicalMuscleColors.equipMetal, Offset(w * 0.64f, h * 0.22f), Offset(w * 0.82f, h * 0.40f), s * 0.055f, StrokeCap.Round)

            drawTorsoAndHead(
                shoulder = Offset(w * 0.28f, h * 0.56f),
                hip = Offset(w * 0.41f, h * 0.70f),
                headCenter = Offset(w * 0.21f, h * 0.44f),
                scale = s,
                credits = credits,
                facingRight = true,
                headTiltDeg = -42f
            )
            drawLeg(Offset(w * 0.41f, h * 0.70f), Offset(w * 0.56f, h * 0.56f), Offset(w * 0.69f, h * 0.36f), Offset(w * 0.73f, h * 0.31f), s, credits)
            drawArm(Offset(w * 0.29f, h * 0.57f), Offset(w * 0.34f, h * 0.67f), Offset(w * 0.42f, h * 0.72f), s, credits)
            drawMotionArrow(Offset(w * 0.56f, h * 0.26f), Offset(w * 0.70f, h * 0.14f), arrowColor)
        }

        ExercisePose.LUNGE_SPLIT -> {
            drawFloorLine(floorY)
            drawLeg(Offset(w * 0.46f, h * 0.54f), Offset(w * 0.36f, h * 0.77f), Offset(w * 0.21f, floorY - s * 0.04f), Offset(w * 0.18f, floorY - s * 0.02f), s, credits, isBack = true)
            drawArm(Offset(w * 0.50f, h * 0.33f), Offset(w * 0.54f, h * 0.48f), Offset(w * 0.55f, h * 0.60f), s, credits, isBack = true)
            drawTorsoAndHead(
                shoulder = Offset(w * 0.49f, h * 0.32f),
                hip = Offset(w * 0.46f, h * 0.54f),
                headCenter = Offset(w * 0.51f, h * 0.18f),
                scale = s,
                credits = credits,
                facingRight = true,
                headTiltDeg = 4f
            )
            drawLeg(Offset(w * 0.47f, h * 0.55f), Offset(w * 0.68f, h * 0.63f), Offset(w * 0.68f, floorY - s * 0.02f), Offset(w * 0.77f, floorY - s * 0.02f), s, credits)
            val hand = Offset(w * 0.47f, h * 0.62f)
            drawArm(Offset(w * 0.48f, h * 0.33f), Offset(w * 0.47f, h * 0.48f), hand, s, credits)
            drawDumbbellAt(hand, s)
            drawMotionArrow(Offset(w * 0.84f, h * 0.54f), Offset(w * 0.84f, h * 0.30f), arrowColor)
        }

        ExercisePose.HINGE_DEADLIFT -> {
            drawFloorLine(floorY)
            drawLeg(Offset(w * 0.33f, h * 0.50f), Offset(w * 0.41f, h * 0.70f), Offset(w * 0.39f, floorY - s * 0.02f), Offset(w * 0.47f, floorY - s * 0.02f), s, credits, isBack = true)
            drawTorsoAndHead(
                shoulder = Offset(w * 0.61f, h * 0.42f),
                hip = Offset(w * 0.34f, h * 0.50f),
                headCenter = Offset(w * 0.73f, h * 0.35f),
                scale = s,
                credits = credits,
                facingRight = true,
                headTiltDeg = 46f
            )
            drawLeg(Offset(w * 0.35f, h * 0.51f), Offset(w * 0.44f, h * 0.71f), Offset(w * 0.42f, floorY - s * 0.02f), Offset(w * 0.50f, floorY - s * 0.02f), s, credits)
            val hand = Offset(w * 0.59f, h * 0.74f)
            drawArm(Offset(w * 0.60f, h * 0.43f), Offset(w * 0.60f, h * 0.59f), hand, s, credits)
            if (equipment == EquipmentType.DUMBBELL || equipment == EquipmentType.KETTLEBELL) {
                drawDumbbellAt(hand, s)
            } else {
                drawCircle(AnatomicalMuscleColors.equipDark, radius = s * 0.115f, center = hand)
                drawCircle(AnatomicalMuscleColors.equipMetal, radius = s * 0.115f, center = hand, style = Stroke(2.2f))
            }
            drawMotionArrow(Offset(w * 0.86f, h * 0.66f), Offset(w * 0.86f, h * 0.44f), arrowColor)
        }

        ExercisePose.HIP_THRUST -> {
            drawFloorLine(floorY)
            drawBench(w * 0.10f, w * 0.36f, h * 0.58f, floorY)
            drawTorsoAndHead(
                shoulder = Offset(w * 0.32f, h * 0.52f),
                hip = Offset(w * 0.58f, h * 0.50f),
                headCenter = Offset(w * 0.21f, h * 0.43f),
                scale = s,
                credits = credits,
                facingRight = true,
                headTiltDeg = -28f
            )
            drawLeg(Offset(w * 0.58f, h * 0.51f), Offset(w * 0.76f, h * 0.58f), Offset(w * 0.76f, floorY - s * 0.02f), Offset(w * 0.84f, floorY - s * 0.02f), s, credits)
            drawArm(Offset(w * 0.34f, h * 0.53f), Offset(w * 0.45f, h * 0.55f), Offset(w * 0.58f, h * 0.48f), s, credits)
            // Translucent plate ring so the glowing primary Glute stays clearly visible behind the bar
            val plateCenter = Offset(w * 0.61f, h * 0.46f)
            drawCircle(AnatomicalMuscleColors.equipDark.copy(alpha = 0.38f), radius = s * 0.088f, center = plateCenter)
            drawCircle(AnatomicalMuscleColors.equipMetal, radius = s * 0.088f, center = plateCenter, style = Stroke(2.2f))
            drawCircle(AnatomicalMuscleColors.equipMetal, radius = s * 0.022f, center = plateCenter)
            drawMotionArrow(Offset(w * 0.58f, h * 0.34f), Offset(w * 0.58f, h * 0.16f), arrowColor)
        }

        ExercisePose.LEG_EXTENSION -> {
            drawFloorLine(floorY)
            drawLine(AnatomicalMuscleColors.pad, Offset(w * 0.24f, h * 0.36f), Offset(w * 0.28f, h * 0.64f), s * 0.075f, StrokeCap.Round)
            drawBench(w * 0.26f, w * 0.58f, h * 0.64f, floorY)

            drawTorsoAndHead(
                shoulder = Offset(w * 0.32f, h * 0.37f),
                hip = Offset(w * 0.36f, h * 0.60f),
                headCenter = Offset(w * 0.33f, h * 0.22f),
                scale = s,
                credits = credits,
                facingRight = true,
                headTiltDeg = 0f
            )
            drawLeg(Offset(w * 0.37f, h * 0.60f), Offset(w * 0.59f, h * 0.59f), Offset(w * 0.78f, h * 0.54f), Offset(w * 0.81f, h * 0.47f), s, credits)
            drawArm(Offset(w * 0.33f, h * 0.40f), Offset(w * 0.37f, h * 0.54f), Offset(w * 0.45f, h * 0.64f), s, credits)
            drawCircle(AnatomicalMuscleColors.equipMetal, radius = s * 0.045f, center = Offset(w * 0.77f, h * 0.50f))
            drawMotionArrow(Offset(w * 0.74f, h * 0.72f), Offset(w * 0.82f, h * 0.56f), arrowColor)
        }

        ExercisePose.LEG_CURL -> {
            drawFloorLine(floorY)
            drawBench(w * 0.16f, w * 0.72f, h * 0.66f, floorY)
            drawTorsoAndHead(
                shoulder = Offset(w * 0.28f, h * 0.60f),
                hip = Offset(w * 0.54f, h * 0.60f),
                headCenter = Offset(w * 0.16f, h * 0.56f),
                scale = s,
                credits = credits,
                facingRight = false,
                headTiltDeg = -72f
            )
            drawLeg(Offset(w * 0.55f, h * 0.60f), Offset(w * 0.74f, h * 0.60f), Offset(w * 0.65f, h * 0.42f), Offset(w * 0.60f, h * 0.38f), s, credits, facingRight = false)
            drawArm(Offset(w * 0.28f, h * 0.61f), Offset(w * 0.24f, h * 0.69f), Offset(w * 0.28f, h * 0.74f), s, credits)
            drawCircle(AnatomicalMuscleColors.equipMetal, radius = s * 0.042f, center = Offset(w * 0.69f, h * 0.42f))
            drawMotionArrow(Offset(w * 0.84f, h * 0.56f), Offset(w * 0.74f, h * 0.36f), arrowColor)
        }

        ExercisePose.CALF_RAISE -> {
            drawFloorLine(floorY)
            drawRoundRect(AnatomicalMuscleColors.equipDark, Offset(w * 0.34f, h * 0.80f), Size(w * 0.32f, h * 0.08f), CornerRadius(3f, 3f))
            drawLeg(Offset(w * 0.47f, h * 0.54f), Offset(w * 0.49f, h * 0.69f), Offset(w * 0.48f, h * 0.77f), Offset(w * 0.56f, h * 0.80f), s, credits, isBack = true)
            drawTorsoAndHead(
                shoulder = Offset(w * 0.48f, h * 0.31f),
                hip = Offset(w * 0.48f, h * 0.54f),
                headCenter = Offset(w * 0.49f, h * 0.17f),
                scale = s,
                credits = credits,
                facingRight = true,
                headTiltDeg = 0f
            )
            drawLeg(Offset(w * 0.49f, h * 0.54f), Offset(w * 0.51f, h * 0.69f), Offset(w * 0.50f, h * 0.77f), Offset(w * 0.58f, h * 0.80f), s, credits)
            drawArm(Offset(w * 0.49f, h * 0.33f), Offset(w * 0.50f, h * 0.48f), Offset(w * 0.51f, h * 0.60f), s, credits)
            drawMotionArrow(Offset(w * 0.74f, h * 0.78f), Offset(w * 0.74f, h * 0.56f), arrowColor)
        }

        ExercisePose.LATERAL_RAISE -> {
            drawFloorLine(floorY)
            drawLeg(Offset(w * 0.44f, h * 0.59f), Offset(w * 0.43f, h * 0.74f), Offset(w * 0.42f, floorY - s * 0.02f), Offset(w * 0.38f, floorY - s * 0.02f), s, credits)
            drawLeg(Offset(w * 0.56f, h * 0.59f), Offset(w * 0.57f, h * 0.74f), Offset(w * 0.58f, floorY - s * 0.02f), Offset(w * 0.62f, floorY - s * 0.02f), s, credits)
            drawFrontTorsoAndHead(cx = w * 0.50f, shoulderY = h * 0.38f, hipY = h * 0.58f, scale = s, credits = credits)
            val lHand = Offset(w * 0.15f, h * 0.39f)
            val rHand = Offset(w * 0.85f, h * 0.39f)
            drawArm(Offset(w * 0.38f, h * 0.38f), Offset(w * 0.26f, h * 0.38f), lHand, s, credits)
            drawArm(Offset(w * 0.62f, h * 0.38f), Offset(w * 0.74f, h * 0.38f), rHand, s, credits)
            drawDumbbellAt(lHand, s, vertical = true)
            drawDumbbellAt(rHand, s, vertical = true)
            drawMotionArrow(Offset(w * 0.18f, h * 0.56f), Offset(w * 0.16f, h * 0.45f), arrowColor)
            drawMotionArrow(Offset(w * 0.82f, h * 0.56f), Offset(w * 0.84f, h * 0.45f), arrowColor)
        }

        ExercisePose.BICEP_CURL -> {
            drawFloorLine(floorY)
            drawLeg(Offset(w * 0.43f, h * 0.56f), Offset(w * 0.44f, h * 0.72f), Offset(w * 0.43f, floorY - s * 0.02f), Offset(w * 0.51f, floorY - s * 0.02f), s, credits, isBack = true)
            drawTorsoAndHead(
                shoulder = Offset(w * 0.45f, h * 0.32f),
                hip = Offset(w * 0.44f, h * 0.56f),
                headCenter = Offset(w * 0.46f, h * 0.18f),
                scale = s,
                credits = credits,
                facingRight = true,
                headTiltDeg = 4f
            )
            drawLeg(Offset(w * 0.45f, h * 0.56f), Offset(w * 0.47f, h * 0.72f), Offset(w * 0.46f, floorY - s * 0.02f), Offset(w * 0.54f, floorY - s * 0.02f), s, credits)
            val hand = Offset(w * 0.64f, h * 0.40f)
            drawArm(Offset(w * 0.46f, h * 0.34f), Offset(w * 0.49f, h * 0.50f), hand, s, credits)
            drawDumbbellAt(hand, s)
            drawMotionArrow(Offset(w * 0.74f, h * 0.56f), Offset(w * 0.70f, h * 0.38f), arrowColor)
        }

        ExercisePose.TRICEP_OVERHEAD -> {
            drawFloorLine(floorY)
            drawLeg(Offset(w * 0.44f, h * 0.57f), Offset(w * 0.45f, h * 0.73f), Offset(w * 0.44f, floorY - s * 0.02f), Offset(w * 0.52f, floorY - s * 0.02f), s, credits, isBack = true)
            drawTorsoAndHead(
                shoulder = Offset(w * 0.46f, h * 0.34f),
                hip = Offset(w * 0.45f, h * 0.57f),
                headCenter = Offset(w * 0.49f, h * 0.21f),
                scale = s,
                credits = credits,
                facingRight = true,
                headTiltDeg = 0f
            )
            drawLeg(Offset(w * 0.46f, h * 0.57f), Offset(w * 0.48f, h * 0.73f), Offset(w * 0.47f, floorY - s * 0.02f), Offset(w * 0.55f, floorY - s * 0.02f), s, credits)
            val hand = Offset(w * 0.58f, h * 0.14f)
            drawArm(Offset(w * 0.46f, h * 0.34f), Offset(w * 0.44f, h * 0.20f), hand, s, credits)
            drawDumbbellAt(hand, s)
            drawMotionArrow(Offset(w * 0.72f, h * 0.30f), Offset(w * 0.72f, h * 0.12f), arrowColor)
        }

        ExercisePose.TRICEP_PUSHDOWN -> {
            drawFloorLine(floorY)
            drawLine(AnatomicalMuscleColors.equipDark, Offset(w * 0.82f, h * 0.10f), Offset(w * 0.82f, floorY), s * 0.045f, StrokeCap.Round)
            drawLine(AnatomicalMuscleColors.equipMetal, Offset(w * 0.81f, h * 0.14f), Offset(w * 0.65f, h * 0.58f), 2.2f, StrokeCap.Round)

            drawLeg(Offset(w * 0.40f, h * 0.56f), Offset(w * 0.42f, h * 0.72f), Offset(w * 0.40f, floorY - s * 0.02f), Offset(w * 0.48f, floorY - s * 0.02f), s, credits, isBack = true)
            drawTorsoAndHead(
                shoulder = Offset(w * 0.43f, h * 0.32f),
                hip = Offset(w * 0.41f, h * 0.56f),
                headCenter = Offset(w * 0.45f, h * 0.18f),
                scale = s,
                credits = credits,
                facingRight = true,
                headTiltDeg = 8f
            )
            drawLeg(Offset(w * 0.42f, h * 0.56f), Offset(w * 0.44f, h * 0.72f), Offset(w * 0.43f, floorY - s * 0.02f), Offset(w * 0.51f, floorY - s * 0.02f), s, credits)
            drawArm(Offset(w * 0.44f, h * 0.34f), Offset(w * 0.48f, h * 0.48f), Offset(w * 0.64f, h * 0.58f), s, credits)
            drawMotionArrow(Offset(w * 0.66f, h * 0.38f), Offset(w * 0.66f, h * 0.58f), arrowColor)
        }

        ExercisePose.CHEST_FLY -> {
            drawFloorLine(floorY)
            drawLine(AnatomicalMuscleColors.equipDark, Offset(w * 0.12f, h * 0.14f), Offset(w * 0.12f, floorY), s * 0.04f, StrokeCap.Round)
            drawLine(AnatomicalMuscleColors.equipDark, Offset(w * 0.88f, h * 0.14f), Offset(w * 0.88f, floorY), s * 0.04f, StrokeCap.Round)
            drawLine(AnatomicalMuscleColors.equipMetal, Offset(w * 0.12f, h * 0.38f), Offset(w * 0.34f, h * 0.44f), 2f, StrokeCap.Round)
            drawLine(AnatomicalMuscleColors.equipMetal, Offset(w * 0.88f, h * 0.38f), Offset(w * 0.66f, h * 0.44f), 2f, StrokeCap.Round)

            drawLeg(Offset(w * 0.44f, h * 0.59f), Offset(w * 0.43f, h * 0.74f), Offset(w * 0.42f, floorY - s * 0.02f), Offset(w * 0.38f, floorY - s * 0.02f), s, credits)
            drawLeg(Offset(w * 0.56f, h * 0.59f), Offset(w * 0.57f, h * 0.74f), Offset(w * 0.58f, floorY - s * 0.02f), Offset(w * 0.62f, floorY - s * 0.02f), s, credits)
            drawFrontTorsoAndHead(cx = w * 0.50f, shoulderY = h * 0.38f, hipY = h * 0.58f, scale = s, credits = credits)
            drawArm(Offset(w * 0.38f, h * 0.38f), Offset(w * 0.28f, h * 0.44f), Offset(w * 0.36f, h * 0.45f), s, credits)
            drawArm(Offset(w * 0.62f, h * 0.38f), Offset(w * 0.72f, h * 0.44f), Offset(w * 0.64f, h * 0.45f), s, credits)
            drawMotionArrow(Offset(w * 0.24f, h * 0.56f), Offset(w * 0.42f, h * 0.52f), arrowColor)
            drawMotionArrow(Offset(w * 0.76f, h * 0.56f), Offset(w * 0.58f, h * 0.52f), arrowColor)
        }

        ExercisePose.FACE_PULL -> {
            drawFloorLine(floorY)
            drawLine(AnatomicalMuscleColors.equipDark, Offset(w * 0.84f, h * 0.10f), Offset(w * 0.84f, floorY), s * 0.045f, StrokeCap.Round)
            drawLine(AnatomicalMuscleColors.equipMetal, Offset(w * 0.83f, h * 0.26f), Offset(w * 0.54f, h * 0.26f), 2.2f, StrokeCap.Round)

            drawLeg(Offset(w * 0.38f, h * 0.56f), Offset(w * 0.40f, h * 0.72f), Offset(w * 0.38f, floorY - s * 0.02f), Offset(w * 0.46f, floorY - s * 0.02f), s, credits, isBack = true)
            drawTorsoAndHead(
                shoulder = Offset(w * 0.40f, h * 0.33f),
                hip = Offset(w * 0.39f, h * 0.56f),
                headCenter = Offset(w * 0.42f, h * 0.19f),
                scale = s,
                credits = credits,
                facingRight = true,
                headTiltDeg = 0f
            )
            drawLeg(Offset(w * 0.40f, h * 0.56f), Offset(w * 0.43f, h * 0.72f), Offset(w * 0.42f, floorY - s * 0.02f), Offset(w * 0.50f, floorY - s * 0.02f), s, credits)
            drawArm(Offset(w * 0.41f, h * 0.34f), Offset(w * 0.48f, h * 0.34f), Offset(w * 0.54f, h * 0.26f), s, credits)
            drawMotionArrow(Offset(w * 0.74f, h * 0.36f), Offset(w * 0.54f, h * 0.36f), arrowColor)
        }

        ExercisePose.CORE_CRUNCH -> {
            drawFloorLine(floorY)
            drawTorsoAndHead(
                shoulder = Offset(w * 0.40f, h * 0.56f),
                hip = Offset(w * 0.56f, h * 0.74f),
                headCenter = Offset(w * 0.31f, h * 0.45f),
                scale = s,
                credits = credits,
                facingRight = true,
                headTiltDeg = -32f
            )
            drawLeg(Offset(w * 0.57f, h * 0.74f), Offset(w * 0.72f, h * 0.56f), Offset(w * 0.80f, floorY - s * 0.02f), Offset(w * 0.86f, floorY - s * 0.02f), s, credits)
            drawArm(Offset(w * 0.40f, h * 0.56f), Offset(w * 0.48f, h * 0.51f), Offset(w * 0.38f, h * 0.44f), s, credits)
            drawMotionArrow(Offset(w * 0.28f, h * 0.34f), Offset(w * 0.46f, h * 0.34f), arrowColor)
        }

        ExercisePose.HANGING_LEG_RAISE -> {
            drawLine(AnatomicalMuscleColors.equipMetal, Offset(w * 0.20f, h * 0.14f), Offset(w * 0.80f, h * 0.14f), s * 0.04f, StrokeCap.Round)
            drawTorsoAndHead(
                shoulder = Offset(w * 0.42f, h * 0.38f),
                hip = Offset(w * 0.42f, h * 0.60f),
                headCenter = Offset(w * 0.44f, h * 0.26f),
                scale = s,
                credits = credits,
                facingRight = true,
                headTiltDeg = 6f
            )
            drawArm(Offset(w * 0.42f, h * 0.37f), Offset(w * 0.43f, h * 0.26f), Offset(w * 0.44f, h * 0.15f), s, credits)
            drawLeg(Offset(w * 0.43f, h * 0.60f), Offset(w * 0.62f, h * 0.58f), Offset(w * 0.78f, h * 0.56f), Offset(w * 0.82f, h * 0.51f), s, credits)
            drawMotionArrow(Offset(w * 0.70f, h * 0.78f), Offset(w * 0.76f, h * 0.62f), arrowColor)
        }

        ExercisePose.SHRUG -> {
            drawFloorLine(floorY)
            drawLeg(Offset(w * 0.44f, h * 0.59f), Offset(w * 0.43f, h * 0.74f), Offset(w * 0.42f, floorY - s * 0.02f), Offset(w * 0.38f, floorY - s * 0.02f), s, credits)
            drawLeg(Offset(w * 0.56f, h * 0.59f), Offset(w * 0.57f, h * 0.74f), Offset(w * 0.58f, floorY - s * 0.02f), Offset(w * 0.62f, floorY - s * 0.02f), s, credits)
            drawFrontTorsoAndHead(cx = w * 0.50f, shoulderY = h * 0.35f, hipY = h * 0.58f, scale = s, credits = credits)
            val lHand = Offset(w * 0.34f, h * 0.62f)
            val rHand = Offset(w * 0.66f, h * 0.62f)
            drawArm(Offset(w * 0.38f, h * 0.35f), Offset(w * 0.35f, h * 0.49f), lHand, s, credits)
            drawArm(Offset(w * 0.62f, h * 0.35f), Offset(w * 0.65f, h * 0.49f), rHand, s, credits)
            drawDumbbellAt(lHand, s)
            drawDumbbellAt(rHand, s)
            drawMotionArrow(Offset(w * 0.24f, h * 0.39f), Offset(w * 0.24f, h * 0.24f), arrowColor)
            drawMotionArrow(Offset(w * 0.76f, h * 0.39f), Offset(w * 0.76f, h * 0.24f), arrowColor)
        }

        // =============================================================
        // CARDIO & CONDITIONING POSES
        // =============================================================

        ExercisePose.CARDIO_TREADMILL -> {
            drawFloorLine(floorY)
            drawLine(AnatomicalMuscleColors.equipDark, Offset(w * 0.14f, floorY - s * 0.02f), Offset(w * 0.80f, floorY - s * 0.09f), s * 0.065f, StrokeCap.Round)
            drawLine(AnatomicalMuscleColors.equipMetal, Offset(w * 0.78f, floorY - s * 0.08f), Offset(w * 0.84f, h * 0.38f), s * 0.042f, StrokeCap.Round)
            drawLine(AnatomicalMuscleColors.equipMetal, Offset(w * 0.75f, h * 0.38f), Offset(w * 0.87f, h * 0.34f), s * 0.05f, StrokeCap.Round)

            drawLeg(Offset(w * 0.44f, h * 0.50f), Offset(w * 0.34f, h * 0.65f), Offset(w * 0.24f, h * 0.77f), Offset(w * 0.29f, h * 0.81f), s, credits, isBack = true)
            drawArm(Offset(w * 0.48f, h * 0.28f), Offset(w * 0.56f, h * 0.40f), Offset(w * 0.65f, h * 0.38f), s, credits, isBack = true)
            drawTorsoAndHead(
                shoulder = Offset(w * 0.48f, h * 0.28f),
                hip = Offset(w * 0.44f, h * 0.50f),
                headCenter = Offset(w * 0.51f, h * 0.15f),
                scale = s,
                credits = credits,
                facingRight = true,
                headTiltDeg = 4f
            )
            drawLeg(Offset(w * 0.45f, h * 0.50f), Offset(w * 0.58f, h * 0.62f), Offset(w * 0.59f, h * 0.76f), Offset(w * 0.67f, h * 0.76f), s, credits)
            drawArm(Offset(w * 0.47f, h * 0.29f), Offset(w * 0.38f, h * 0.41f), Offset(w * 0.46f, h * 0.46f), s, credits)
            drawMotionArrow(Offset(w * 0.18f, h * 0.28f), Offset(w * 0.34f, h * 0.28f), arrowColor)
        }

        ExercisePose.CARDIO_RUN -> {
            drawFloorLine(floorY)
            drawLeg(Offset(w * 0.44f, h * 0.52f), Offset(w * 0.32f, h * 0.66f), Offset(w * 0.17f, h * 0.72f), Offset(w * 0.15f, h * 0.78f), s, credits, isBack = true)
            drawArm(Offset(w * 0.52f, h * 0.31f), Offset(w * 0.61f, h * 0.41f), Offset(w * 0.72f, h * 0.36f), s, credits, isBack = true)
            drawTorsoAndHead(
                shoulder = Offset(w * 0.52f, h * 0.31f),
                hip = Offset(w * 0.44f, h * 0.52f),
                headCenter = Offset(w * 0.58f, h * 0.18f),
                scale = s,
                credits = credits,
                facingRight = true,
                headTiltDeg = 10f
            )
            drawLeg(Offset(w * 0.45f, h * 0.52f), Offset(w * 0.64f, h * 0.61f), Offset(w * 0.61f, floorY - s * 0.03f), Offset(w * 0.70f, floorY - s * 0.03f), s, credits)
            drawArm(Offset(w * 0.50f, h * 0.32f), Offset(w * 0.39f, h * 0.43f), Offset(w * 0.45f, h * 0.50f), s, credits)
            drawMotionArrow(Offset(w * 0.16f, h * 0.32f), Offset(w * 0.34f, h * 0.32f), arrowColor)
        }

        ExercisePose.CARDIO_BIKE -> {
            drawFloorLine(floorY)
            val wheelCenter = Offset(w * 0.70f, h * 0.72f)
            drawCircle(AnatomicalMuscleColors.equipDark, radius = s * 0.15f, center = wheelCenter)
            drawCircle(AnatomicalMuscleColors.equipMetal, radius = s * 0.15f, center = wheelCenter, style = Stroke(2.2f))
            drawLine(AnatomicalMuscleColors.equipMetal, Offset(w * 0.26f, floorY), Offset(w * 0.80f, floorY), s * 0.038f, StrokeCap.Round)
            drawLine(AnatomicalMuscleColors.equipDark, Offset(w * 0.34f, floorY), Offset(w * 0.36f, h * 0.58f), s * 0.04f, StrokeCap.Round)
            drawLine(AnatomicalMuscleColors.equipMetal, Offset(w * 0.66f, h * 0.58f), Offset(w * 0.63f, h * 0.35f), s * 0.036f, StrokeCap.Round)

            drawLeg(Offset(w * 0.36f, h * 0.55f), Offset(w * 0.46f, h * 0.69f), Offset(w * 0.44f, h * 0.79f), Offset(w * 0.50f, h * 0.81f), s, credits, isBack = true)
            drawTorsoAndHead(
                shoulder = Offset(w * 0.48f, h * 0.33f),
                hip = Offset(w * 0.36f, h * 0.55f),
                headCenter = Offset(w * 0.55f, h * 0.21f),
                scale = s,
                credits = credits,
                facingRight = true,
                headTiltDeg = 24f
            )
            drawLeg(Offset(w * 0.37f, h * 0.55f), Offset(w * 0.55f, h * 0.58f), Offset(w * 0.54f, h * 0.72f), Offset(w * 0.62f, h * 0.72f), s, credits)
            drawArm(Offset(w * 0.49f, h * 0.34f), Offset(w * 0.57f, h * 0.40f), Offset(w * 0.64f, h * 0.36f), s, credits)
            drawMotionArrow(Offset(w * 0.78f, h * 0.42f), Offset(w * 0.84f, h * 0.54f), arrowColor)
        }

        ExercisePose.CARDIO_ROW_ERG -> {
            drawFloorLine(floorY)
            drawLine(AnatomicalMuscleColors.equipMetal, Offset(w * 0.14f, h * 0.76f), Offset(w * 0.78f, h * 0.76f), s * 0.04f, StrokeCap.Round)
            drawCircle(AnatomicalMuscleColors.equipDark, radius = s * 0.11f, center = Offset(w * 0.80f, h * 0.64f))
            drawCircle(AnatomicalMuscleColors.equipMetal, radius = s * 0.11f, center = Offset(w * 0.80f, h * 0.64f), style = Stroke(2.2f))
            drawLine(AnatomicalMuscleColors.equipMetal, Offset(w * 0.75f, h * 0.56f), Offset(w * 0.48f, h * 0.50f), 2.2f, StrokeCap.Round)

            drawTorsoAndHead(
                shoulder = Offset(w * 0.30f, h * 0.42f),
                hip = Offset(w * 0.39f, h * 0.67f),
                headCenter = Offset(w * 0.27f, h * 0.28f),
                scale = s,
                credits = credits,
                facingRight = true,
                headTiltDeg = -14f
            )
            drawLeg(Offset(w * 0.40f, h * 0.68f), Offset(w * 0.57f, h * 0.65f), Offset(w * 0.70f, h * 0.73f), Offset(w * 0.72f, h * 0.66f), s, credits)
            drawArm(Offset(w * 0.31f, h * 0.43f), Offset(w * 0.25f, h * 0.55f), Offset(w * 0.47f, h * 0.50f), s, credits)
            drawMotionArrow(Offset(w * 0.64f, h * 0.37f), Offset(w * 0.44f, h * 0.37f), arrowColor)
        }

        ExercisePose.CARDIO_STAIRS -> {
            drawFloorLine(floorY)
            val stepColor = AnatomicalMuscleColors.equipDark
            drawRoundRect(stepColor, Offset(w * 0.22f, h * 0.78f), Size(w * 0.24f, h * 0.08f), CornerRadius(3f, 3f))
            drawRoundRect(stepColor, Offset(w * 0.40f, h * 0.68f), Size(w * 0.24f, h * 0.08f), CornerRadius(3f, 3f))
            drawRoundRect(stepColor, Offset(w * 0.58f, h * 0.58f), Size(w * 0.24f, h * 0.08f), CornerRadius(3f, 3f))

            drawLeg(Offset(w * 0.40f, h * 0.48f), Offset(w * 0.37f, h * 0.64f), Offset(w * 0.32f, h * 0.75f), Offset(w * 0.40f, h * 0.76f), s, credits, isBack = true)
            drawTorsoAndHead(
                shoulder = Offset(w * 0.46f, h * 0.26f),
                hip = Offset(w * 0.40f, h * 0.48f),
                headCenter = Offset(w * 0.49f, h * 0.14f),
                scale = s,
                credits = credits,
                facingRight = true,
                headTiltDeg = 10f
            )
            drawLeg(Offset(w * 0.41f, h * 0.48f), Offset(w * 0.58f, h * 0.52f), Offset(w * 0.52f, h * 0.66f), Offset(w * 0.60f, h * 0.66f), s, credits)
            drawArm(Offset(w * 0.47f, h * 0.28f), Offset(w * 0.54f, h * 0.39f), Offset(w * 0.65f, h * 0.39f), s, credits)
            drawMotionArrow(Offset(w * 0.76f, h * 0.48f), Offset(w * 0.86f, h * 0.32f), arrowColor)
        }

        ExercisePose.CARDIO_JUMP_ROPE -> {
            drawFloorLine(floorY)
            val ropePath = Path().apply {
                moveTo(w * 0.24f, h * 0.50f)
                cubicTo(w * 0.06f, h * 0.10f, w * 0.94f, h * 0.10f, w * 0.76f, h * 0.50f)
            }
            drawPath(ropePath, color = arrowColor.copy(alpha = 0.75f), style = Stroke(width = 2.4f, cap = StrokeCap.Round))

            drawLeg(Offset(w * 0.44f, h * 0.55f), Offset(w * 0.43f, h * 0.69f), Offset(w * 0.43f, h * 0.79f), Offset(w * 0.39f, h * 0.82f), s, credits)
            drawLeg(Offset(w * 0.56f, h * 0.55f), Offset(w * 0.57f, h * 0.69f), Offset(w * 0.57f, h * 0.79f), Offset(w * 0.61f, h * 0.82f), s, credits)
            drawFrontTorsoAndHead(cx = w * 0.50f, shoulderY = h * 0.34f, hipY = h * 0.54f, scale = s, credits = credits)
            drawArm(Offset(w * 0.38f, h * 0.35f), Offset(w * 0.33f, h * 0.47f), Offset(w * 0.24f, h * 0.50f), s, credits)
            drawArm(Offset(w * 0.62f, h * 0.35f), Offset(w * 0.67f, h * 0.47f), Offset(w * 0.76f, h * 0.50f), s, credits)
            drawMotionArrow(Offset(w * 0.50f, h * 0.86f), Offset(w * 0.50f, h * 0.79f), arrowColor)
        }
    }
}

@Preview(name = "Anatomical Exercise How-To Card", widthDp = 380)
@Composable
private fun ExerciseHowToCardPreview() {
    val benchSpec = ForgeSeedData.exercises.first { it.entity.id == "barbell_bench_press" }
    val maps = benchSpec.credits.map { (m, c) -> ExerciseMuscleMapEntity(benchSpec.entity.id, m.name, c) }
    ForgeEvolutionTheme(darkTheme = true) {
        Surface(color = ForgeObsidian) {
            Box(modifier = Modifier.padding(14.dp)) {
                ExerciseHowToCard(exercise = benchSpec.entity, muscleMaps = maps)
            }
        }
    }
}

@Preview(name = "Anatomical Muscle Highlighting Grid", widthDp = 400)
@Composable
private fun HumanPoseAuditPreview() {
    val ids = listOf(
        "barbell_bench_press",
        "push_up",
        "pull_up",
        "barbell_back_squat",
        "romanian_deadlift",
        "lying_leg_curl",
        "barbell_hip_thrust",
        "incline_db_curl",
        "cable_crunch"
    )
    val items = ids.mapNotNull { id -> ForgeSeedData.exercises.firstOrNull { it.entity.id == id }?.entity }
    ForgeEvolutionTheme(darkTheme = true) {
        Surface(color = ForgeObsidian) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items.chunked(3).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { ex ->
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                ExerciseThumbnail(exercise = ex, size = 104.dp)
                                Text(
                                    text = ex.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ForgeTextSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
