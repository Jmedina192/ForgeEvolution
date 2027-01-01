package com.fourleaftime.forgeevolution.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.fourleaftime.forgeevolution.shared.model.MuscleGroup

/**
 * Natural, average-build human anatomical body map rendered via mirrored cubic Bézier paths.
 * Designed with approachable everyday proportions (~1:7.2 head-to-height ratio, natural shoulders,
 * realistic arms and legs) that scale cleanly from 36dp mini badges to 260dp Levels maps.
 */
@Composable
fun SculptedBodyMapCanvas(
    showBack: Boolean,
    muscleColorProvider: (MuscleGroup) -> Color,
    modifier: Modifier = Modifier,
    selectedMuscle: MuscleGroup? = null,
    showMuscleOutlines: Boolean = true
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val baseSilhouette = Color(0xFF222A38)
        val baseStroke = Color(0xFF3A465A)
        val outlineStroke = if (showMuscleOutlines) Stroke(
            width = (w * 0.007f).coerceIn(0.55.dp.toPx(), 1.15.dp.toPx()),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        ) else null

        fun y(ny: Float): Float = ny * h
        fun mx(sign: Float, offsetFromCenter: Float): Float = (0.5f + sign * offsetFromCenter) * w

        fun drawSymmetric(
            muscle: MuscleGroup?,
            fillColor: Color,
            buildHalf: Path.(sign: Float) -> Unit
        ) {
            val isSelected = muscle != null && muscle == selectedMuscle
            for (sign in listOf(-1f, 1f)) {
                val path = Path().apply { buildHalf(sign) }
                drawPath(path, color = fillColor, style = Fill)
                if (isSelected) {
                    drawPath(
                        path,
                        color = Color.White.copy(alpha = 0.92f),
                        style = Stroke(width = (w * 0.014f).coerceIn(1.dp.toPx(), 2.dp.toPx()))
                    )
                } else if (outlineStroke != null) {
                    drawPath(path, color = Color(0xFF0C1017).copy(alpha = 0.58f), style = outlineStroke)
                }
            }
        }

        // 1. Slim, natural base body frame (Head, Neck, Hands, Knees, Feet, Pelvis)
        drawNaturalBaseSilhouette(w, h, baseSilhouette, baseStroke, showMuscleOutlines)

        if (!showBack) {
            // ================= FRONT VIEW (Natural Everyday Proportions) =================

            // Neck (sternocleidomastoid bands)
            drawSymmetric(MuscleGroup.NECK, muscleColorProvider(MuscleGroup.NECK)) { s ->
                moveTo(mx(s, 0.008f), y(0.158f))
                lineTo(mx(s, 0.044f), y(0.156f))
                lineTo(mx(s, 0.052f), y(0.208f))
                lineTo(mx(s, 0.008f), y(0.210f))
                close()
            }

            // Upper Traps (gentle natural slope)
            drawSymmetric(MuscleGroup.UPPER_TRAPS, muscleColorProvider(MuscleGroup.UPPER_TRAPS)) { s ->
                moveTo(mx(s, 0.044f), y(0.156f))
                cubicTo(mx(s, 0.095f), y(0.172f), mx(s, 0.145f), y(0.186f), mx(s, 0.182f), y(0.204f))
                lineTo(mx(s, 0.048f), y(0.212f))
                close()
            }

            // Side Delts (natural rounded shoulder)
            drawSymmetric(MuscleGroup.SIDE_DELTS, muscleColorProvider(MuscleGroup.SIDE_DELTS)) { s ->
                moveTo(mx(s, 0.178f), y(0.198f))
                cubicTo(mx(s, 0.242f), y(0.198f), mx(s, 0.272f), y(0.238f), mx(s, 0.264f), y(0.296f))
                lineTo(mx(s, 0.212f), y(0.286f))
                cubicTo(mx(s, 0.208f), y(0.248f), mx(s, 0.196f), y(0.216f), mx(s, 0.178f), y(0.198f))
                close()
            }

            // Front Delts
            drawSymmetric(MuscleGroup.FRONT_DELTS, muscleColorProvider(MuscleGroup.FRONT_DELTS)) { s ->
                moveTo(mx(s, 0.165f), y(0.204f))
                cubicTo(mx(s, 0.206f), y(0.214f), mx(s, 0.224f), y(0.248f), mx(s, 0.214f), y(0.292f))
                cubicTo(mx(s, 0.188f), y(0.286f), mx(s, 0.168f), y(0.260f), mx(s, 0.158f), y(0.224f))
                close()
            }

            // Chest (natural everyday pectorals)
            drawSymmetric(MuscleGroup.CHEST, muscleColorProvider(MuscleGroup.CHEST)) { s ->
                moveTo(mx(s, 0.010f), y(0.214f))
                cubicTo(mx(s, 0.075f), y(0.208f), mx(s, 0.135f), y(0.212f), mx(s, 0.168f), y(0.232f))
                cubicTo(mx(s, 0.178f), y(0.270f), mx(s, 0.162f), y(0.316f), mx(s, 0.122f), y(0.328f))
                cubicTo(mx(s, 0.072f), y(0.336f), mx(s, 0.022f), y(0.324f), mx(s, 0.010f), y(0.305f))
                close()
            }

            // Biceps (natural slender upper arm)
            drawSymmetric(MuscleGroup.BICEPS, muscleColorProvider(MuscleGroup.BICEPS)) { s ->
                moveTo(mx(s, 0.204f), y(0.295f))
                cubicTo(mx(s, 0.246f), y(0.294f), mx(s, 0.276f), y(0.338f), mx(s, 0.276f), y(0.415f))
                cubicTo(mx(s, 0.258f), y(0.432f), mx(s, 0.224f), y(0.430f), mx(s, 0.208f), y(0.405f))
                cubicTo(mx(s, 0.194f), y(0.365f), mx(s, 0.194f), y(0.325f), mx(s, 0.204f), y(0.295f))
                close()
            }

            // Forearms (slender taper to wrist)
            drawSymmetric(MuscleGroup.FOREARMS, muscleColorProvider(MuscleGroup.FOREARMS)) { s ->
                moveTo(mx(s, 0.214f), y(0.422f))
                cubicTo(mx(s, 0.254f), y(0.418f), mx(s, 0.292f), y(0.448f), mx(s, 0.304f), y(0.512f))
                cubicTo(mx(s, 0.312f), y(0.550f), mx(s, 0.306f), y(0.578f), mx(s, 0.294f), y(0.585f))
                lineTo(mx(s, 0.264f), y(0.582f))
                cubicTo(mx(s, 0.248f), y(0.538f), mx(s, 0.220f), y(0.478f), mx(s, 0.214f), y(0.422f))
                close()
            }

            // Obliques (natural straight-to-slightly-tapered waist)
            drawSymmetric(MuscleGroup.OBLIQUES, muscleColorProvider(MuscleGroup.OBLIQUES)) { s ->
                moveTo(mx(s, 0.095f), y(0.352f))
                cubicTo(mx(s, 0.138f), y(0.354f), mx(s, 0.160f), y(0.382f), mx(s, 0.158f), y(0.438f))
                cubicTo(mx(s, 0.156f), y(0.478f), mx(s, 0.168f), y(0.508f), mx(s, 0.155f), y(0.534f))
                lineTo(mx(s, 0.092f), y(0.512f))
                cubicTo(mx(s, 0.098f), y(0.455f), mx(s, 0.098f), y(0.402f), mx(s, 0.095f), y(0.352f))
                close()
            }

            // Serratus Anterior (lateral ribcage bands tucked under outer chest)
            drawSymmetric(MuscleGroup.SERRATUS, muscleColorProvider(MuscleGroup.SERRATUS)) { s ->
                moveTo(mx(s, 0.126f), y(0.324f))
                cubicTo(mx(s, 0.158f), y(0.312f), mx(s, 0.174f), y(0.324f), mx(s, 0.168f), y(0.362f))
                cubicTo(mx(s, 0.164f), y(0.392f), mx(s, 0.152f), y(0.404f), mx(s, 0.128f), y(0.388f))
                cubicTo(mx(s, 0.118f), y(0.368f), mx(s, 0.118f), y(0.342f), mx(s, 0.126f), y(0.324f))
                close()
            }

            // Abs (clean natural core panel)
            val absColor = muscleColorProvider(MuscleGroup.ABS)
            val abRows = listOf(
                0.338f to 0.392f,
                0.398f to 0.452f,
                0.458f to 0.520f
            )
            abRows.forEachIndexed { idx, (topY, botY) ->
                val outerW = if (idx == 2) 0.075f else 0.084f
                val bottomOuter = if (idx == 2) 0.048f else outerW
                drawSymmetric(MuscleGroup.ABS, absColor) { s ->
                    moveTo(mx(s, 0.008f), y(topY))
                    lineTo(mx(s, outerW), y(topY + 0.004f))
                    cubicTo(mx(s, outerW + 0.004f), y((topY + botY) / 2f), mx(s, bottomOuter + 0.003f), y(botY - 0.004f), mx(s, bottomOuter), y(botY))
                    lineTo(mx(s, 0.008f), y(botY))
                    close()
                }
            }

            // Adductors (inner thigh)
            drawSymmetric(MuscleGroup.ADDUCTORS, muscleColorProvider(MuscleGroup.ADDUCTORS)) { s ->
                moveTo(mx(s, 0.018f), y(0.556f))
                lineTo(mx(s, 0.078f), y(0.570f))
                cubicTo(mx(s, 0.074f), y(0.635f), mx(s, 0.068f), y(0.690f), mx(s, 0.058f), y(0.715f))
                cubicTo(mx(s, 0.038f), y(0.672f), mx(s, 0.024f), y(0.618f), mx(s, 0.018f), y(0.556f))
                close()
            }

            // Quads (natural proportionate thigh)
            drawSymmetric(MuscleGroup.QUADS, muscleColorProvider(MuscleGroup.QUADS)) { s ->
                moveTo(mx(s, 0.156f), y(0.548f))
                cubicTo(mx(s, 0.192f), y(0.598f), mx(s, 0.192f), y(0.675f), mx(s, 0.164f), y(0.752f))
                cubicTo(mx(s, 0.142f), y(0.768f), mx(s, 0.088f), y(0.766f), mx(s, 0.068f), y(0.742f))
                cubicTo(mx(s, 0.058f), y(0.708f), mx(s, 0.064f), y(0.642f), mx(s, 0.078f), y(0.568f))
                cubicTo(mx(s, 0.106f), y(0.548f), mx(s, 0.132f), y(0.542f), mx(s, 0.156f), y(0.548f))
                close()
            }

            // Abductors (outer lateral hip / TFL visible on front silhouette)
            drawSymmetric(MuscleGroup.ABDUCTORS, muscleColorProvider(MuscleGroup.ABDUCTORS)) { s ->
                moveTo(mx(s, 0.154f), y(0.516f))
                cubicTo(mx(s, 0.178f), y(0.530f), mx(s, 0.188f), y(0.564f), mx(s, 0.182f), y(0.600f))
                cubicTo(mx(s, 0.168f), y(0.590f), mx(s, 0.154f), y(0.562f), mx(s, 0.146f), y(0.530f))
                close()
            }

            // Calves (medial visible portion on front lower leg)
            drawSymmetric(MuscleGroup.CALVES, muscleColorProvider(MuscleGroup.CALVES)) { s ->
                moveTo(mx(s, 0.114f), y(0.804f))
                lineTo(mx(s, 0.112f), y(0.950f))
                lineTo(mx(s, 0.094f), y(0.952f))
                cubicTo(mx(s, 0.076f), y(0.895f), mx(s, 0.072f), y(0.842f), mx(s, 0.088f), y(0.802f))
                close()
            }

            // Tibialis Anterior (anterior lateral shin)
            drawSymmetric(MuscleGroup.TIBIALIS, muscleColorProvider(MuscleGroup.TIBIALIS)) { s ->
                moveTo(mx(s, 0.152f), y(0.802f))
                cubicTo(mx(s, 0.172f), y(0.840f), mx(s, 0.166f), y(0.892f), mx(s, 0.138f), y(0.952f))
                lineTo(mx(s, 0.114f), y(0.950f))
                lineTo(mx(s, 0.116f), y(0.804f))
                close()
            }
        } else {
            // ================= BACK VIEW (Natural Everyday Proportions) =================

            // Neck (posterior cervical / splenius)
            drawSymmetric(MuscleGroup.NECK, muscleColorProvider(MuscleGroup.NECK)) { s ->
                moveTo(mx(s, 0.008f), y(0.148f))
                lineTo(mx(s, 0.044f), y(0.150f))
                lineTo(mx(s, 0.048f), y(0.180f))
                lineTo(mx(s, 0.008f), y(0.180f))
                close()
            }

            // Upper Traps
            drawSymmetric(MuscleGroup.UPPER_TRAPS, muscleColorProvider(MuscleGroup.UPPER_TRAPS)) { s ->
                moveTo(mx(s, 0.008f), y(0.180f))
                lineTo(mx(s, 0.052f), y(0.178f))
                cubicTo(mx(s, 0.105f), y(0.186f), mx(s, 0.152f), y(0.194f), mx(s, 0.184f), y(0.212f))
                cubicTo(mx(s, 0.122f), y(0.228f), mx(s, 0.062f), y(0.236f), mx(s, 0.008f), y(0.240f))
                close()
            }

            // Rear Delts
            drawSymmetric(MuscleGroup.REAR_DELTS, muscleColorProvider(MuscleGroup.REAR_DELTS)) { s ->
                moveTo(mx(s, 0.180f), y(0.202f))
                cubicTo(mx(s, 0.244f), y(0.200f), mx(s, 0.274f), y(0.242f), mx(s, 0.264f), y(0.296f))
                cubicTo(mx(s, 0.224f), y(0.298f), mx(s, 0.188f), y(0.282f), mx(s, 0.174f), y(0.252f))
                close()
            }

            // Upper Back
            drawSymmetric(MuscleGroup.UPPER_BACK, muscleColorProvider(MuscleGroup.UPPER_BACK)) { s ->
                moveTo(mx(s, 0.008f), y(0.240f))
                cubicTo(mx(s, 0.080f), y(0.236f), mx(s, 0.146f), y(0.228f), mx(s, 0.176f), y(0.254f))
                cubicTo(mx(s, 0.176f), y(0.296f), mx(s, 0.142f), y(0.334f), mx(s, 0.084f), y(0.354f))
                lineTo(mx(s, 0.008f), y(0.364f))
                close()
            }

            // Lats (clean natural taper)
            drawSymmetric(MuscleGroup.LATS, muscleColorProvider(MuscleGroup.LATS)) { s ->
                moveTo(mx(s, 0.178f), y(0.280f))
                cubicTo(mx(s, 0.198f), y(0.320f), mx(s, 0.188f), y(0.405f), mx(s, 0.155f), y(0.470f))
                lineTo(mx(s, 0.084f), y(0.448f))
                cubicTo(mx(s, 0.092f), y(0.388f), mx(s, 0.132f), y(0.328f), mx(s, 0.178f), y(0.280f))
                close()
            }

            // Lower Back
            drawSymmetric(MuscleGroup.LOWER_BACK, muscleColorProvider(MuscleGroup.LOWER_BACK)) { s ->
                moveTo(mx(s, 0.010f), y(0.368f))
                lineTo(mx(s, 0.082f), y(0.364f))
                cubicTo(mx(s, 0.098f), y(0.415f), mx(s, 0.106f), y(0.462f), mx(s, 0.100f), y(0.498f))
                lineTo(mx(s, 0.010f), y(0.504f))
                close()
            }

            // Triceps (natural slender posterior upper arm)
            drawSymmetric(MuscleGroup.TRICEPS, muscleColorProvider(MuscleGroup.TRICEPS)) { s ->
                moveTo(mx(s, 0.204f), y(0.296f))
                cubicTo(mx(s, 0.248f), y(0.294f), mx(s, 0.278f), y(0.340f), mx(s, 0.276f), y(0.416f))
                cubicTo(mx(s, 0.256f), y(0.432f), mx(s, 0.222f), y(0.428f), mx(s, 0.206f), y(0.402f))
                cubicTo(mx(s, 0.192f), y(0.364f), mx(s, 0.194f), y(0.325f), mx(s, 0.204f), y(0.296f))
                close()
            }

            // Forearms (posterior)
            drawSymmetric(MuscleGroup.FOREARMS, muscleColorProvider(MuscleGroup.FOREARMS)) { s ->
                moveTo(mx(s, 0.214f), y(0.422f))
                cubicTo(mx(s, 0.254f), y(0.418f), mx(s, 0.292f), y(0.448f), mx(s, 0.304f), y(0.512f))
                cubicTo(mx(s, 0.312f), y(0.550f), mx(s, 0.306f), y(0.578f), mx(s, 0.294f), y(0.585f))
                lineTo(mx(s, 0.264f), y(0.582f))
                cubicTo(mx(s, 0.248f), y(0.538f), mx(s, 0.220f), y(0.478f), mx(s, 0.214f), y(0.422f))
                close()
            }

            // Abductors / Glute Medius (upper outer hip shelf)
            drawSymmetric(MuscleGroup.ABDUCTORS, muscleColorProvider(MuscleGroup.ABDUCTORS)) { s ->
                moveTo(mx(s, 0.112f), y(0.498f))
                cubicTo(mx(s, 0.154f), y(0.498f), mx(s, 0.178f), y(0.514f), mx(s, 0.184f), y(0.556f))
                cubicTo(mx(s, 0.162f), y(0.550f), mx(s, 0.136f), y(0.532f), mx(s, 0.112f), y(0.498f))
                close()
            }

            // Glutes (natural rounded hips)
            drawSymmetric(MuscleGroup.GLUTES, muscleColorProvider(MuscleGroup.GLUTES)) { s ->
                moveTo(mx(s, 0.010f), y(0.506f))
                cubicTo(mx(s, 0.088f), y(0.500f), mx(s, 0.168f), y(0.508f), mx(s, 0.180f), y(0.558f))
                cubicTo(mx(s, 0.188f), y(0.600f), mx(s, 0.160f), y(0.635f), mx(s, 0.105f), y(0.640f))
                cubicTo(mx(s, 0.048f), y(0.642f), mx(s, 0.014f), y(0.618f), mx(s, 0.010f), y(0.585f))
                close()
            }

            // Hamstrings
            drawSymmetric(MuscleGroup.HAMSTRINGS, muscleColorProvider(MuscleGroup.HAMSTRINGS)) { s ->
                moveTo(mx(s, 0.176f), y(0.628f))
                cubicTo(mx(s, 0.184f), y(0.682f), mx(s, 0.172f), y(0.742f), mx(s, 0.154f), y(0.774f))
                lineTo(mx(s, 0.078f), y(0.774f))
                cubicTo(mx(s, 0.058f), y(0.732f), mx(s, 0.052f), y(0.678f), mx(s, 0.064f), y(0.640f))
                cubicTo(mx(s, 0.104f), y(0.646f), mx(s, 0.144f), y(0.642f), mx(s, 0.176f), y(0.628f))
                close()
            }

            // Calves (natural gastrocnemius & Achilles)
            drawSymmetric(MuscleGroup.CALVES, muscleColorProvider(MuscleGroup.CALVES)) { s ->
                moveTo(mx(s, 0.152f), y(0.800f))
                cubicTo(mx(s, 0.176f), y(0.835f), mx(s, 0.172f), y(0.885f), mx(s, 0.144f), y(0.922f))
                lineTo(mx(s, 0.130f), y(0.955f))
                lineTo(mx(s, 0.098f), y(0.955f))
                lineTo(mx(s, 0.084f), y(0.922f))
                cubicTo(mx(s, 0.064f), y(0.882f), mx(s, 0.066f), y(0.835f), mx(s, 0.086f), y(0.800f))
                close()
            }
        }
    }
}

private fun DrawScope.drawNaturalBaseSilhouette(
    w: Float,
    h: Float,
    fill: Color,
    strokeColor: Color,
    showOutline: Boolean
) {
    val cx = w * 0.5f
    val stroke = Stroke(width = (w * 0.009f).coerceIn(0.7.dp.toPx(), 1.25.dp.toPx()))

    // Natural head proportion (~13.5% height)
    val head = Path().apply {
        moveTo(cx, h * 0.028f)
        cubicTo(cx + w * 0.088f, h * 0.028f, cx + w * 0.092f, h * 0.100f, cx + w * 0.064f, h * 0.140f)
        cubicTo(cx + w * 0.036f, h * 0.164f, cx - w * 0.036f, h * 0.164f, cx - w * 0.064f, h * 0.140f)
        cubicTo(cx - w * 0.092f, h * 0.100f, cx - w * 0.088f, h * 0.028f, cx, h * 0.028f)
        close()
    }
    drawPath(head, color = fill)
    if (showOutline) drawPath(head, color = strokeColor.copy(alpha = 0.55f), style = stroke)

    // Natural slender neck
    val neck = Path().apply {
        moveTo(cx - w * 0.044f, h * 0.155f)
        lineTo(cx + w * 0.044f, h * 0.155f)
        lineTo(cx + w * 0.056f, h * 0.212f)
        lineTo(cx - w * 0.056f, h * 0.212f)
        close()
    }
    drawPath(neck, color = fill)

    // Hands, Knees & Feet
    for (sign in listOf(-1f, 1f)) {
        val hand = Path().apply {
            moveTo(cx + sign * w * 0.264f, h * 0.582f)
            lineTo(cx + sign * w * 0.304f, h * 0.585f)
            cubicTo(cx + sign * w * 0.326f, h * 0.618f, cx + sign * w * 0.322f, h * 0.650f, cx + sign * w * 0.292f, h * 0.654f)
            cubicTo(cx + sign * w * 0.268f, h * 0.648f, cx + sign * w * 0.260f, h * 0.616f, cx + sign * w * 0.264f, h * 0.582f)
            close()
        }
        drawPath(hand, color = fill)

        drawCircle(
            color = fill,
            radius = w * 0.038f,
            center = Offset(cx + sign * w * 0.120f, h * 0.782f)
        )

        val foot = Path().apply {
            moveTo(cx + sign * w * 0.094f, h * 0.952f)
            lineTo(cx + sign * w * 0.138f, h * 0.952f)
            cubicTo(cx + sign * w * 0.168f, h * 0.972f, cx + sign * w * 0.170f, h * 0.990f, cx + sign * w * 0.122f, h * 0.990f)
            cubicTo(cx + sign * w * 0.084f, h * 0.990f, cx + sign * w * 0.080f, h * 0.972f, cx + sign * w * 0.094f, h * 0.952f)
            close()
        }
        drawPath(foot, color = fill)
    }

    // Pelvis connector
    val pelvis = Path().apply {
        moveTo(cx - w * 0.155f, h * 0.522f)
        lineTo(cx + w * 0.155f, h * 0.522f)
        lineTo(cx + w * 0.078f, h * 0.580f)
        lineTo(cx - w * 0.078f, h * 0.580f)
        close()
    }
    drawPath(pelvis, color = fill)
}
