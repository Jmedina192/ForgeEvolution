package com.fourleaftime.forgeevolution.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.fourleaftime.forgeevolution.shared.data.local.ExerciseEntity
import com.fourleaftime.forgeevolution.shared.model.EquipmentType

/**
 * Cohesive, zero-duplicate monochrome outline equipment icon library for Forge Evolution.
 *
 * Every single one of the 57 items in EquipmentCatalog maps to its own distinct, minimal
 * silhouette built with generous breathing room so strokes stay razor-sharp at 14.dp–24.dp.
 *
 * Design spec:
 * - 24x24 dp viewport
 * - 1.75 dp uniform stroke width
 * - Round stroke caps & joins
 * - Pure line-art only (tinted via Compose Icon(tint = ...))
 */
object ForgeEquipmentIcons {

    private const val VIEWPORT = 24f
    private const val STROKE_WIDTH = 1.75f
    private val StrokeBrush = SolidColor(Color.Black)

    private fun buildOutlineIcon(
        name: String,
        block: ImageVector.Builder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = "ForgeEquipment.$name",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = VIEWPORT,
        viewportHeight = VIEWPORT
    ).apply(block).build()

    private fun ImageVector.Builder.stroke(block: PathBuilder.() -> Unit) {
        path(
            fill = null,
            stroke = StrokeBrush,
            strokeLineWidth = STROKE_WIDTH,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block
        )
    }

    private fun PathBuilder.line(x1: Float, y1: Float, x2: Float, y2: Float) {
        moveTo(x1, y1)
        lineTo(x2, y2)
    }

    private fun PathBuilder.circle(cx: Float, cy: Float, r: Float) {
        moveTo(cx + r, cy)
        arcTo(r, r, 0f, isMoreThanHalf = true, isPositiveArc = true, cx - r, cy)
        arcTo(r, r, 0f, isMoreThanHalf = true, isPositiveArc = true, cx + r, cy)
        close()
    }

    private fun PathBuilder.roundRect(x: Float, y: Float, w: Float, h: Float, r: Float) {
        val rad = r.coerceAtMost(minOf(w, h) / 2f)
        moveTo(x + rad, y)
        lineTo((x + w) - rad, y)
        quadTo(x + w, y, x + w, y + rad)
        lineTo(x + w, (y + h) - rad)
        quadTo(x + w, y + h, (x + w) - rad, y + h)
        lineTo(x + rad, y + h)
        quadTo(x, y + h, x, (y + h) - rad)
        lineTo(x, y + rad)
        quadTo(x, y, x + rad, y)
        close()
    }

    // =========================================================================
    // 1. FREE WEIGHTS (5 unique icons)
    // =========================================================================

    val BumperPlate: ImageVector by lazy {
        buildOutlineIcon("BumperPlate") {
            stroke {
                // Solid rubber Olympic bumper disc: clean outer rim + inner steel hub ring
                circle(12f, 12f, 8.5f)
                circle(12f, 12f, 3.25f)
            }
        }
    }

    val WeightPlate: ImageVector by lazy {
        buildOutlineIcon("WeightPlate") {
            stroke {
                // Classic 3-spoke iron grip plate
                circle(12f, 12f, 8.5f)
                circle(12f, 12f, 2.5f)
                // 3 clean radial spokes (top, bottom-right, bottom-left)
                line(12f, 3.5f, 12f, 9.5f)
                line(14.15f, 13.25f, 19.35f, 16.25f)
                line(9.85f, 13.25f, 4.65f, 16.25f)
            }
        }
    }

    val Dumbbell: ImageVector by lazy {
        buildOutlineIcon("Dumbbell") {
            stroke {
                // Center grip handle
                line(8.25f, 12f, 15.75f, 12f)
                // Left & right chunky hex heads
                roundRect(4.5f, 7f, 3.75f, 10f, 1.25f)
                roundRect(15.75f, 7f, 3.75f, 10f, 1.25f)
                // Short end caps
                line(2.5f, 9.5f, 2.5f, 14.5f)
                line(21.5f, 9.5f, 21.5f, 14.5f)
            }
        }
    }

    val Kettlebell: ImageVector by lazy {
        buildOutlineIcon("Kettlebell") {
            stroke {
                // Top arched handle
                moveTo(8.5f, 9.75f)
                lineTo(8.5f, 6.75f)
                arcTo(3.5f, 3.25f, 0f, isMoreThanHalf = false, isPositiveArc = true, 15.5f, 6.75f)
                lineTo(15.5f, 9.75f)
                // Flat-bottomed bell body
                moveTo(8f, 9.75f)
                lineTo(16f, 9.75f)
                curveTo(19f, 10.75f, 19.75f, 14.25f, 18.25f, 17.5f)
                curveTo(17.5f, 19.25f, 16.5f, 20.25f, 15.25f, 20.25f)
                lineTo(8.75f, 20.25f)
                curveTo(7.5f, 20.25f, 6.5f, 19.25f, 5.75f, 17.5f)
                curveTo(4.25f, 14.25f, 5f, 10.75f, 8f, 9.75f)
                close()
            }
        }
    }

    val MedicineBall: ImageVector by lazy {
        buildOutlineIcon("MedicineBall") {
            stroke {
                circle(12f, 12f, 8.25f)
                // Opposing curved sphere seam lines
                moveTo(6.75f, 5.75f)
                curveTo(10f, 9.25f, 10f, 14.75f, 6.75f, 18.25f)
                moveTo(17.25f, 5.75f)
                curveTo(14f, 9.25f, 14f, 14.75f, 17.25f, 18.25f)
            }
        }
    }

    // =========================================================================
    // 2. LOADABLE BARS (6 unique icons)
    // =========================================================================

    val Barbell: ImageVector by lazy {
        buildOutlineIcon("Barbell") {
            stroke {
                line(2.25f, 12f, 21.75f, 12f)
                line(6.75f, 7f, 6.75f, 17f)
                line(17.25f, 7f, 17.25f, 17f)
                line(4.25f, 8.75f, 4.25f, 15.25f)
                line(19.75f, 8.75f, 19.75f, 15.25f)
            }
        }
    }

    val EzCurlBar: ImageVector by lazy {
        buildOutlineIcon("EzCurlBar") {
            stroke {
                // Unmistakable W-cambered shaft
                moveTo(2.25f, 12f)
                lineTo(6.5f, 12f)
                lineTo(8.5f, 9.25f)
                lineTo(10.5f, 14.25f)
                lineTo(13.5f, 14.25f)
                lineTo(15.5f, 9.25f)
                lineTo(17.5f, 12f)
                lineTo(21.75f, 12f)
                // Single bold plate collars
                line(4.5f, 8.25f, 4.5f, 15.75f)
                line(19.5f, 8.25f, 19.5f, 15.75f)
            }
        }
    }

    val TrapBar: ImageVector by lazy {
        buildOutlineIcon("TrapBar") {
            stroke {
                // Clean, airy open hex frame + outer loading sleeves (no inner clutter)
                moveTo(8.75f, 6.25f)
                lineTo(15.25f, 6.25f)
                lineTo(18f, 12f)
                lineTo(15.25f, 17.75f)
                lineTo(8.75f, 17.75f)
                lineTo(6f, 12f)
                close()
                line(2.5f, 12f, 6f, 12f)
                line(18f, 12f, 21.5f, 12f)
            }
        }
    }

    val SafetySquatBar: ImageVector by lazy {
        buildOutlineIcon("SafetySquatBar") {
            stroke {
                // Overhead straight bar + end collars
                line(2.5f, 8f, 21.5f, 8f)
                line(4.5f, 5.5f, 4.5f, 10.5f)
                line(19.5f, 5.5f, 19.5f, 10.5f)
                // Twin front-hanging SSB yoke handles
                moveTo(9.25f, 8f)
                lineTo(9.25f, 16.5f)
                lineTo(7.5f, 18.25f)
                moveTo(14.75f, 8f)
                lineTo(14.75f, 16.5f)
                lineTo(16.5f, 18.25f)
            }
        }
    }

    val CamberedBar: ImageVector by lazy {
        buildOutlineIcon("CamberedBar") {
            stroke {
                // Classic deep U-drop cambered bar
                moveTo(2.5f, 7.5f)
                lineTo(7.5f, 7.5f)
                lineTo(7.5f, 16.25f)
                lineTo(16.5f, 16.25f)
                lineTo(16.5f, 7.5f)
                lineTo(21.5f, 7.5f)
                // End plates
                line(4.5f, 5f, 4.5f, 10f)
                line(19.5f, 5f, 19.5f, 10f)
            }
        }
    }

    val AxleBar: ImageVector by lazy {
        buildOutlineIcon("AxleBar") {
            stroke {
                // Thick-grip hollow cylinder fat bar
                roundRect(2.5f, 9.5f, 19f, 5f, 2.25f)
                // Collar bands
                line(7.25f, 9.5f, 7.25f, 14.5f)
                line(16.75f, 9.5f, 16.75f, 14.5f)
            }
        }
    }

    // =========================================================================
    // 3. BANDS & BODY WEIGHTS (5 unique icons)
    // =========================================================================

    val LongBand: ImageVector by lazy {
        buildOutlineIcon("LongBand") {
            stroke {
                // Tall vertical stretched elastic loop (classic figure-8 / long loop)
                moveTo(12f, 3.5f)
                curveTo(16.25f, 3.5f, 17.5f, 6.75f, 15.25f, 10.25f)
                lineTo(14.25f, 12f)
                lineTo(15.25f, 13.75f)
                curveTo(17.5f, 17.25f, 16.25f, 20.5f, 12f, 20.5f)
                curveTo(7.75f, 20.5f, 6.5f, 17.25f, 8.75f, 13.75f)
                lineTo(9.75f, 12f)
                lineTo(8.75f, 10.25f)
                curveTo(6.5f, 6.75f, 7.75f, 3.5f, 12f, 3.5f)
                close()
            }
        }
    }

    val MiniBand: ImageVector by lazy {
        buildOutlineIcon("MiniBand") {
            stroke {
                // Compact wide fabric mini-band loop (horizontal cylinder band)
                moveTo(4f, 10f)
                curveTo(4f, 7.75f, 7.5f, 6.5f, 12f, 6.5f)
                curveTo(16.5f, 6.5f, 20f, 7.75f, 20f, 10f)
                lineTo(20f, 14f)
                curveTo(20f, 16.25f, 16.5f, 17.5f, 12f, 17.5f)
                curveTo(7.5f, 17.5f, 4f, 16.25f, 4f, 14f)
                close()
                // Front upper lip contour
                moveTo(4f, 10f)
                curveTo(4f, 12f, 7.5f, 13f, 12f, 13f)
                curveTo(16.5f, 13f, 20f, 12f, 20f, 10f)
            }
        }
    }

    val AnkleWeight: ImageVector by lazy {
        buildOutlineIcon("AnkleWeight") {
            stroke {
                // Curved ankle-wrap cuff band with top/bottom strap ribs (distinct from a battery)
                moveTo(5.25f, 8.5f)
                curveTo(8.5f, 6.5f, 15.5f, 6.5f, 18.75f, 8.5f)
                lineTo(19.5f, 15.25f)
                curveTo(15.75f, 17.5f, 8.25f, 17.5f, 4.5f, 15.25f)
                close()
                // Vertical pouch seam lines
                line(9.5f, 7.25f, 9.25f, 16.5f)
                line(14.5f, 7.25f, 14.75f, 16.5f)
            }
        }
    }

    val WeightedVest: ImageVector by lazy {
        buildOutlineIcon("WeightedVest") {
            stroke {
                moveTo(7.75f, 4.5f)
                lineTo(9.75f, 4.5f)
                curveTo(10.5f, 6.75f, 13.5f, 6.75f, 14.25f, 4.5f)
                lineTo(16.25f, 4.5f)
                lineTo(18.75f, 8.5f)
                lineTo(17.5f, 19.25f)
                lineTo(6.5f, 19.25f)
                lineTo(5.25f, 8.5f)
                close()
                // Single bold chest plate pocket line
                line(8.5f, 13f, 15.5f, 13f)
            }
        }
    }

    val DipBelt: ImageVector by lazy {
        buildOutlineIcon("DipBelt") {
            stroke {
                // Curved waist belt arch across top
                moveTo(4.25f, 9f)
                curveTo(6.5f, 5.5f, 17.5f, 5.5f, 19.75f, 9f)
                // Hanging chain to weight plate
                line(12f, 6.5f, 12f, 12.25f)
                circle(12f, 16f, 3.75f)
            }
        }
    }

    // =========================================================================
    // 4. BENCHES & RACKS (11 unique icons)
    // =========================================================================

    val AdjustableBench: ImageVector by lazy {
        buildOutlineIcon("AdjustableBench") {
            stroke {
                // Inclined backrest + flat seat
                moveTo(4f, 8f)
                lineTo(11.5f, 13.75f)
                lineTo(20f, 13.75f)
                // Two clean support legs + base
                line(8f, 11.25f, 6.25f, 19f)
                line(17.25f, 13.75f, 18.5f, 19f)
                line(4.5f, 19f, 20f, 19f)
            }
        }
    }

    val SquatRack: ImageVector by lazy {
        buildOutlineIcon("SquatRack") {
            stroke {
                // Clean open rack uprights + top bar
                moveTo(6.25f, 20f)
                lineTo(6.25f, 4.5f)
                lineTo(17.75f, 4.5f)
                lineTo(17.75f, 20f)
                // Racked barbell across J-cups
                line(3f, 10.5f, 21f, 10.5f)
                line(3.75f, 8.5f, 3.75f, 12.5f)
                line(20.25f, 8.5f, 20.25f, 12.5f)
            }
        }
    }

    val PullUpBar: ImageVector by lazy {
        buildOutlineIcon("PullUpBar") {
            stroke {
                // Wide multi-grip overhead bar with angled tips
                moveTo(2.75f, 9.25f)
                lineTo(6f, 6.5f)
                lineTo(18f, 6.5f)
                lineTo(21.25f, 9.25f)
                // Twin support posts
                line(7.5f, 6.5f, 7.5f, 18.5f)
                line(16.5f, 6.5f, 16.5f, 18.5f)
            }
        }
    }

    val DipStation: ImageVector by lazy {
        buildOutlineIcon("DipStation") {
            stroke {
                // Left parallel stanchion + inward top grip
                moveTo(5.5f, 19.75f)
                lineTo(5.5f, 8.5f)
                curveTo(5.5f, 6.5f, 6.75f, 5.75f, 9.25f, 5.75f)
                // Right parallel stanchion + inward top grip
                moveTo(18.5f, 19.75f)
                lineTo(18.5f, 8.5f)
                curveTo(18.5f, 6.5f, 17.25f, 5.75f, 14.75f, 5.75f)
                // Single connecting base brace
                line(5.5f, 16.5f, 18.5f, 16.5f)
            }
        }
    }

    val PreacherBench: ImageVector by lazy {
        buildOutlineIcon("PreacherBench") {
            stroke {
                // Steep angled arm-rest pad
                line(10f, 5.75f, 16.75f, 12.5f)
                // Low seat pad on left
                line(4.25f, 14.25f, 9f, 14.25f)
                // Clean support spine & floor base
                line(6.75f, 14.25f, 6.75f, 19.5f)
                line(13.5f, 9.5f, 13.5f, 19.5f)
                line(4.5f, 19.5f, 18.5f, 19.5f)
            }
        }
    }

    val HipThrustBench: ImageVector by lazy {
        buildOutlineIcon("HipThrustBench") {
            stroke {
                // Low wide padded flat bench box
                roundRect(3.75f, 10.75f, 16.5f, 4.75f, 2f)
                // Sturdy angled wide base legs
                line(6.5f, 15.5f, 5f, 19.25f)
                line(17.5f, 15.5f, 19f, 19.25f)
            }
        }
    }

    val GhdBench: ImageVector by lazy {
        buildOutlineIcon("GhdBench") {
            stroke {
                // Iconic half-dome hip pad on right
                moveTo(12.25f, 12.5f)
                arcTo(3.75f, 3.75f, 0f, isMoreThanHalf = false, isPositiveArc = true, 19.75f, 12.5f)
                close()
                // Foot roller & horizontal frame beam
                circle(5.75f, 12f, 1.75f)
                line(7.5f, 12.5f, 12.25f, 12.5f)
                line(6f, 14f, 6f, 19f)
                line(16.25f, 12.5f, 16.25f, 19f)
            }
        }
    }

    val CalfBlock: ImageVector by lazy {
        buildOutlineIcon("CalfBlock") {
            stroke {
                // Elevated step block
                roundRect(4f, 13.5f, 16f, 5.75f, 1.5f)
                // Upward heel-raise elevation arrow above block
                line(12f, 10.5f, 12f, 4.75f)
                moveTo(9f, 7.5f)
                lineTo(12f, 4.5f)
                lineTo(15f, 7.5f)
            }
        }
    }

    val GymnasticsRings: ImageVector by lazy {
        buildOutlineIcon("GymnasticsRings") {
            stroke {
                // Twin hanging suspension straps
                line(7.5f, 3.75f, 7.5f, 12.25f)
                line(16.5f, 3.75f, 16.5f, 12.25f)
                // Twin wooden rings
                circle(7.5f, 15.75f, 3.5f)
                circle(16.5f, 15.75f, 3.5f)
            }
        }
    }

    val Landmine: ImageVector by lazy {
        buildOutlineIcon("Landmine") {
            stroke {
                // Floor pivot anchor
                circle(5.5f, 18.25f, 2f)
                // 45-degree barbell rising from pivot
                line(7f, 16.75f, 19f, 5f)
                // Loaded end plate perpendicular to shaft
                line(14.5f, 5.25f, 18.75f, 9.5f)
            }
        }
    }

    val CableAttachments: ImageVector by lazy {
        buildOutlineIcon("CableAttachments") {
            stroke {
                // Top carabiner eyelet
                circle(12f, 5.25f, 1.75f)
                // Inverted-V tricep rope legs
                line(12f, 7f, 6.75f, 16.25f)
                line(12f, 7f, 17.25f, 16.25f)
                // Twin rope end stopper knobs
                circle(6.25f, 17.75f, 1.5f)
                circle(17.75f, 17.75f, 1.5f)
            }
        }
    }

    // =========================================================================
    // 5. CABLE MACHINES (4 unique, airy icons)
    // =========================================================================

    val CableStack: ImageVector by lazy {
        buildOutlineIcon("CableStack") {
            stroke {
                // Clean single weight tower on right (only 2 inner stack dividers)
                roundRect(14.5f, 4.5f, 5.5f, 15.25f, 1.5f)
                line(14.5f, 9.75f, 20f, 9.75f)
                line(14.5f, 14.5f, 20f, 14.5f)
                // Cable pulling out to triangular D-handle on left
                moveTo(14.5f, 6.25f)
                lineTo(7.5f, 6.25f)
                lineTo(7.5f, 12.5f)
                moveTo(7.5f, 12.5f)
                lineTo(4.75f, 16.5f)
                lineTo(10.25f, 16.5f)
                close()
            }
        }
    }

    val FunctionalTrainer: ImageVector by lazy {
        buildOutlineIcon("FunctionalTrainer") {
            stroke {
                // Dual-stack wide portal arch
                moveTo(4.5f, 19.75f)
                lineTo(4.5f, 5f)
                lineTo(19.5f, 5f)
                lineTo(19.5f, 19.75f)
                // Converging twin cables toward center crossover handles
                line(4.5f, 9f, 9.75f, 13.5f)
                line(19.5f, 9f, 14.25f, 13.5f)
                circle(9.75f, 14f, 1.25f)
                circle(14.25f, 14f, 1.25f)
            }
        }
    }

    val LatPulldown: ImageVector by lazy {
        buildOutlineIcon("LatPulldown") {
            stroke {
                // Clean overhead frame + vertical center cable
                line(5f, 4.5f, 19f, 4.5f)
                line(12f, 4.5f, 12f, 9.25f)
                // Iconic wide curved lat pulldown bar
                moveTo(3.5f, 11.75f)
                lineTo(7.5f, 9.25f)
                lineTo(16.5f, 9.25f)
                lineTo(20.5f, 11.75f)
                // Clean downward pull indicator arrow
                line(12f, 13.5f, 12f, 19.25f)
                moveTo(9.25f, 16.75f)
                lineTo(12f, 19.5f)
                lineTo(14.75f, 16.75f)
            }
        }
    }

    val SeatedRow: ImageVector by lazy {
        buildOutlineIcon("SeatedRow") {
            stroke {
                // Pulley wheel on right + horizontal cable pulling leftward
                circle(18.75f, 9.5f, 1.75f)
                line(17f, 9.5f, 6f, 9.5f)
                moveTo(8.5f, 7f)
                lineTo(5.75f, 9.5f)
                lineTo(8.5f, 12f)
                // Low horizontal rowing bench + angled footplate below
                line(3.75f, 17.5f, 12.25f, 17.5f)
                line(15.25f, 19.25f, 17.25f, 14.25f)
            }
        }
    }

    // =========================================================================
    // 6. PLATE-LOADED MACHINES (9 unique icons)
    // =========================================================================

    val TBarRow: ImageVector by lazy {
        buildOutlineIcon("TBarRow") {
            stroke {
                // Angled chest-support pad
                line(5f, 13.25f, 11f, 7.25f)
                // Floor base & pivoted rowing arm with loaded plate
                line(4.5f, 19.25f, 19.5f, 19.25f)
                line(7.5f, 19.25f, 16.5f, 10.25f)
                circle(17.75f, 14.5f, 2.5f)
            }
        }
    }

    val HackSquat: ImageVector by lazy {
        buildOutlineIcon("HackSquat") {
            stroke {
                // Steep 60-degree sled spine + shoulder yoke
                line(6.5f, 19.25f, 14.25f, 4.75f)
                line(12.25f, 4.75f, 17f, 6.25f)
                // Wide angled foot platform
                line(13.25f, 19.25f, 20.25f, 16f)
                // Base bar
                line(4.25f, 19.25f, 19.5f, 19.25f)
            }
        }
    }

    val LegPress: ImageVector by lazy {
        buildOutlineIcon("LegPress") {
            stroke {
                // 45-degree sled rail + big top-right footplate
                line(5.5f, 19.25f, 18.25f, 6.5f)
                line(14.5f, 4.5f, 20f, 10f)
                // Low reclined backrest & seat
                moveTo(3.75f, 12f)
                lineTo(6.5f, 16.25f)
                lineTo(10.5f, 16.25f)
                // Floor rail
                line(4f, 19.25f, 19.5f, 19.25f)
            }
        }
    }

    val PendulumSquat: ImageVector by lazy {
        buildOutlineIcon("PendulumSquat") {
            stroke {
                // Overhead pivot hinge
                circle(16.25f, 5.75f, 2f)
                // Swinging curved pendulum arm down to back carriage
                moveTo(14.75f, 7.25f)
                curveTo(10.5f, 9f, 8.25f, 11.75f, 7.5f, 15.25f)
                // Carriage pad + angled floor platform
                line(5.25f, 13.5f, 9.75f, 16.5f)
                line(12f, 19.25f, 19.75f, 16.75f)
            }
        }
    }

    val InclinePressMachine: ImageVector by lazy {
        buildOutlineIcon("InclinePressMachine") {
            stroke {
                // Reclined 45-degree incline seat
                moveTo(4.25f, 9.75f)
                lineTo(9.25f, 16.25f)
                lineTo(14.5f, 16.25f)
                // Upward-angled pressing path arrow
                line(11.75f, 12.25f, 18.5f, 5.5f)
                moveTo(14.75f, 5.5f)
                lineTo(18.75f, 5.5f)
                lineTo(18.75f, 9.5f)
                // Base
                line(4.5f, 19.5f, 19.5f, 19.5f)
            }
        }
    }

    val HighLowRow: ImageVector by lazy {
        buildOutlineIcon("HighLowRow") {
            stroke {
                // Pivot hub on right with dual high & low rowing lever arms
                circle(18.25f, 12f, 2f)
                // Upper high-row lever arm + handle
                line(16.5f, 10.75f, 7.75f, 6.25f)
                line(5.25f, 6.25f, 7.75f, 6.25f)
                // Lower low-row lever arm + handle
                line(16.5f, 13.25f, 7.75f, 17.75f)
                line(5.25f, 17.75f, 7.75f, 17.75f)
            }
        }
    }

    val HipThrustMachine: ImageVector by lazy {
        buildOutlineIcon("HipThrustMachine") {
            stroke {
                // Angled back pad on left + flat floor base
                line(4.5f, 10.5f, 7.25f, 18.5f)
                line(4.25f, 18.5f, 19.75f, 18.5f)
                // Padded lap-thrust bar arched across middle + upward drive arrow
                moveTo(10f, 14f)
                curveTo(12.25f, 12f, 16.25f, 12f, 18.5f, 14f)
                line(14.25f, 9.75f, 14.25f, 4.75f)
                moveTo(11.75f, 7.25f)
                lineTo(14.25f, 4.5f)
                lineTo(16.75f, 7.25f)
            }
        }
    }

    val StandingCalfMachine: ImageVector by lazy {
        buildOutlineIcon("StandingCalfMachine") {
            stroke {
                // Tall vertical guide column on right
                line(17.5f, 4.75f, 17.5f, 19.5f)
                // Overhead shoulder pad yoke extending left
                moveTo(17.5f, 6.5f)
                lineTo(8.5f, 6.5f)
                lineTo(6.5f, 9f)
                // Elevated toe block on floor
                roundRect(6f, 16.25f, 6.5f, 3.25f, 0.75f)
                line(4.5f, 19.5f, 19.5f, 19.5f)
            }
        }
    }

    val SeatedCalfMachine: ImageVector by lazy {
        buildOutlineIcon("SeatedCalfMachine") {
            stroke {
                // Low seat + base
                line(4.25f, 14.25f, 10f, 14.25f)
                line(7f, 14.25f, 7f, 19.5f)
                line(4f, 19.5f, 20f, 19.5f)
                // Hinged knee-pad lever + front plate disc
                line(10f, 14.25f, 16.5f, 9.75f)
                circle(17.75f, 9f, 2f)
                // Toe block below knee lever
                line(14f, 16.75f, 19f, 16.75f)
            }
        }
    }

    // =========================================================================
    // 7. PIN-LOADED MACHINES (10 unique, crisp icons)
    // =========================================================================

    val ChestPressMachine: ImageVector by lazy {
        buildOutlineIcon("ChestPressMachine") {
            stroke {
                // Clean upright seat on left
                moveTo(5.5f, 7f)
                lineTo(5.5f, 16f)
                lineTo(11.25f, 16f)
                line(7.75f, 16f, 7.75f, 19.5f)
                // Horizontal forward press arrow + grip bar
                line(10f, 10.75f, 18.5f, 10.75f)
                moveTo(15.75f, 8f)
                lineTo(18.75f, 10.75f)
                lineTo(15.75f, 13.5f)
            }
        }
    }

    val PecDeck: ImageVector by lazy {
        buildOutlineIcon("PecDeck") {
            stroke {
                // Center upright back pad
                line(12f, 7.5f, 12f, 17.5f)
                line(9f, 17.5f, 15f, 17.5f)
                // Symmetric curved overhead fly arms
                moveTo(4.75f, 14.5f)
                lineTo(4.75f, 8f)
                curveTo(4.75f, 5.25f, 7.5f, 4.25f, 12f, 4.25f)
                curveTo(16.5f, 4.25f, 19.25f, 5.25f, 19.25f, 8f)
                lineTo(19.25f, 14.5f)
            }
        }
    }

    val ShoulderPressMachine: ImageVector by lazy {
        buildOutlineIcon("ShoulderPressMachine") {
            stroke {
                // Front-view overhead pressing U-yoke
                moveTo(5.25f, 11.5f)
                lineTo(5.25f, 14.25f)
                lineTo(18.75f, 14.25f)
                lineTo(18.75f, 11.5f)
                // Center seat post
                line(12f, 14.25f, 12f, 19.5f)
                line(8.5f, 19.5f, 15.5f, 19.5f)
                // Upward overhead press arrow
                line(12f, 10.5f, 12f, 4.75f)
                moveTo(9.25f, 7.25f)
                lineTo(12f, 4.5f)
                lineTo(14.75f, 7.25f)
            }
        }
    }

    val LateralRaiseMachine: ImageVector by lazy {
        buildOutlineIcon("LateralRaiseMachine") {
            stroke {
                // Center seated column
                line(12f, 8.25f, 12f, 19.25f)
                line(8.75f, 19.25f, 15.25f, 19.25f)
                // Twin outward-sweeping wing arm pads
                moveTo(9.25f, 12.25f)
                lineTo(3.75f, 9f)
                moveTo(14.75f, 12.25f)
                lineTo(20.25f, 9f)
                // Upward arc accents above wings
                moveTo(5.25f, 6.25f)
                lineTo(3.75f, 9f)
                moveTo(18.75f, 6.25f)
                lineTo(20.25f, 9f)
            }
        }
    }

    val LegExtension: ImageVector by lazy {
        buildOutlineIcon("LegExtension") {
            stroke {
                // Upright seat
                moveTo(5f, 6.75f)
                lineTo(6.25f, 14f)
                lineTo(13.5f, 14f)
                line(7.5f, 14f, 6.5f, 19.5f)
                // Hinged shin lever extending forward & upward + roller
                line(13.5f, 14f, 18.25f, 10.5f)
                circle(19.25f, 9.75f, 1.5f)
            }
        }
    }

    val SeatedLegCurl: ImageVector by lazy {
        buildOutlineIcon("SeatedLegCurl") {
            stroke {
                // Upright seat
                moveTo(5.25f, 6f)
                lineTo(6.5f, 12.5f)
                lineTo(14.75f, 12.5f)
                line(7.5f, 12.5f, 6.5f, 19.25f)
                // Hinged lever curling DOWN & BACK under seat + roller
                line(14.75f, 12.5f, 12.5f, 17.5f)
                circle(11.75f, 18.5f, 1.5f)
            }
        }
    }

    val LyingLegCurl: ImageVector by lazy {
        buildOutlineIcon("LyingLegCurl") {
            stroke {
                // Flat prone padded bench
                line(3.75f, 14.75f, 15.75f, 14.75f)
                line(6.25f, 14.75f, 6.25f, 19.25f)
                line(14f, 14.75f, 14f, 19.25f)
                // Upward curling ankle lever at right end + roller
                line(15.75f, 14.75f, 18.75f, 9f)
                circle(19.25f, 7.75f, 1.5f)
            }
        }
    }

    val HipAdductor: ImageVector by lazy {
        buildOutlineIcon("HipAdductor") {
            stroke {
                // Wide symmetrical V-hinged twin thigh pads
                line(12f, 19.5f, 4.25f, 7f)
                line(12f, 19.5f, 19.75f, 7f)
                // Airy centered horizontal squeeze/spread arrow
                line(8.75f, 8.25f, 15.25f, 8.25f)
                moveTo(10.25f, 6.5f)
                lineTo(8.5f, 8.25f)
                lineTo(10.25f, 10f)
                moveTo(13.75f, 6.5f)
                lineTo(15.5f, 8.25f)
                lineTo(13.75f, 10f)
            }
        }
    }

    val AssistedPullup: ImageVector by lazy {
        buildOutlineIcon("AssistedPullup") {
            stroke {
                // Wide clean frame + top pull-up grips
                moveTo(4.5f, 19.5f)
                lineTo(4.5f, 4.75f)
                lineTo(8.75f, 4.75f)
                moveTo(19.5f, 19.5f)
                lineTo(19.5f, 4.75f)
                lineTo(15.25f, 4.75f)
                // Hovering knee-assist pad + centered upward arrow
                line(8.25f, 16.5f, 15.75f, 16.5f)
                line(12f, 14f, 12f, 8.5f)
                moveTo(9.5f, 10.75f)
                lineTo(12f, 8.25f)
                lineTo(14.5f, 10.75f)
            }
        }
    }

    val BackExtension: ImageVector by lazy {
        buildOutlineIcon("BackExtension") {
            stroke {
                // Floor base + 45-degree spine
                line(4f, 19.5f, 20f, 19.5f)
                line(6.5f, 19.5f, 15.75f, 8.5f)
                // Angled hip cushion + ankle anchor
                line(13.25f, 7f, 18.25f, 11f)
                line(5.25f, 16.25f, 9.25f, 16.25f)
            }
        }
    }

    // =========================================================================
    // 8. CARDIO (5 unique icons)
    // =========================================================================

    val Treadmill: ImageVector by lazy {
        buildOutlineIcon("Treadmill") {
            stroke {
                moveTo(3.5f, 18.5f)
                lineTo(19.5f, 17f)
                line(17.25f, 17.25f, 19.75f, 6f)
                line(15.25f, 6.25f, 20.5f, 5f)
                line(13.25f, 11.25f, 18.5f, 10.5f)
            }
        }
    }

    val RowingMachine: ImageVector by lazy {
        buildOutlineIcon("RowingMachine") {
            stroke {
                // Fan flywheel housing
                circle(17.5f, 10.25f, 3.25f)
                // Monorail & legs
                line(3.5f, 16f, 16.25f, 15f)
                line(4.75f, 16f, 4f, 19.5f)
                line(16.25f, 15f, 18.25f, 19.5f)
                // Sliding seat + chain pull handle
                line(7f, 13.75f, 10.25f, 13.75f)
                line(14.25f, 10.25f, 9.5f, 10.25f)
            }
        }
    }

    val StationaryBike: ImageVector by lazy {
        buildOutlineIcon("StationaryBike") {
            stroke {
                circle(16.75f, 14.25f, 3.75f)
                line(4.5f, 19.5f, 19.5f, 19.5f)
                line(7.25f, 19.5f, 11.25f, 13.75f)
                line(11.25f, 13.75f, 16.75f, 14.25f)
                line(9.5f, 16f, 6.75f, 9f)
                line(5f, 9f, 9f, 9f)
                line(16.25f, 10.5f, 15f, 5.75f)
                line(13.25f, 5.75f, 16.5f, 5.25f)
            }
        }
    }

    val StairClimber: ImageVector by lazy {
        buildOutlineIcon("StairClimber") {
            stroke {
                moveTo(4.25f, 19.5f)
                lineTo(8.5f, 19.5f)
                lineTo(8.5f, 15.25f)
                lineTo(13f, 15.25f)
                lineTo(13f, 11f)
                lineTo(17.5f, 11f)
                lineTo(17.5f, 6.75f)
                lineTo(20.25f, 6.75f)
                line(4.25f, 19.5f, 20.25f, 19.5f)
                line(6f, 12.25f, 14.5f, 4.75f)
            }
        }
    }

    val JumpRope: ImageVector by lazy {
        buildOutlineIcon("JumpRope") {
            stroke {
                // Left & right cylindrical grip handles with collar flanges
                roundRect(4f, 4.25f, 3f, 5.75f, 1.25f)
                roundRect(17f, 4.25f, 3f, 5.75f, 1.25f)
                // Sweeping U-loop rope dropping from bottom of handles
                moveTo(5.5f, 10f)
                curveTo(5.5f, 17.25f, 8.5f, 20f, 12f, 20f)
                curveTo(15.5f, 20f, 18.5f, 17.25f, 18.5f, 10f)
            }
        }
    }

    // =========================================================================
    // 9. OTHER / HOME & CORE EXERCISE TYPES
    // =========================================================================

    val PlyoBox: ImageVector by lazy {
        buildOutlineIcon("PlyoBox") {
            stroke {
                roundRect(4.25f, 6.25f, 15.5f, 13f, 2f)
                line(9.25f, 10.75f, 14.75f, 10.75f)
            }
        }
    }

    val Sliders: ImageVector by lazy {
        buildOutlineIcon("Sliders") {
            stroke {
                // Twin offset gliding floor discs
                roundRect(3.5f, 6.75f, 10f, 6.5f, 3.25f)
                roundRect(10.5f, 11.75f, 10f, 6.5f, 3.25f)
            }
        }
    }

    val SmithMachine: ImageVector by lazy {
        buildOutlineIcon("SmithMachine") {
            stroke {
                // Vertical twin linear rails
                line(6.5f, 4f, 6.5f, 20f)
                line(17.5f, 4f, 17.5f, 20f)
                line(6.5f, 4.5f, 17.5f, 4.5f)
                // Fixed barbell riding across rails
                line(2.75f, 12f, 21.25f, 12f)
                line(3.75f, 9.5f, 3.75f, 14.5f)
                line(20.25f, 9.5f, 20.25f, 14.5f)
            }
        }
    }

    val Bodyweight: ImageVector by lazy {
        buildOutlineIcon("Bodyweight") {
            stroke {
                circle(12f, 5.25f, 2.25f)
                moveTo(5.5f, 10.25f)
                lineTo(9.25f, 9.75f)
                lineTo(14.75f, 9.75f)
                lineTo(18.5f, 10.25f)
                line(12f, 9.75f, 12f, 14.5f)
                line(12f, 14.5f, 8.25f, 20f)
                line(12f, 14.5f, 15.75f, 20f)
            }
        }
    }

    // =========================================================================
    // LOOKUP HELPERS (1-to-1 UNIQUE MAPPING FOR ALL 57 CATALOG ITEMS)
    // =========================================================================

    /**
     * Resolves a unique monochrome outline icon for every single item in EquipmentCatalog.
     */
    fun forItemId(id: String): ImageVector = when (id) {
        // Free Weights
        "bumper_plates" -> BumperPlate
        "weight_plates" -> WeightPlate
        "dumbbells" -> Dumbbell
        "kettlebells" -> Kettlebell
        "medicine_ball" -> MedicineBall

        // Loadable Bars
        "barbell" -> Barbell
        "ez_bar" -> EzCurlBar
        "trap_bar" -> TrapBar
        "ssb_bar" -> SafetySquatBar
        "cambered_bar" -> CamberedBar
        "axle_bar" -> AxleBar

        // Bands & Body Weights
        "long_bands" -> LongBand
        "short_bands" -> MiniBand
        "ankle_weights" -> AnkleWeight
        "weighted_vest" -> WeightedVest
        "dip_belt" -> DipBelt

        // Benches & Racks
        "adjustable_bench" -> AdjustableBench
        "power_rack" -> SquatRack
        "pull_up_bar" -> PullUpBar
        "dip_station" -> DipStation
        "preacher_bench" -> PreacherBench
        "hip_thrust_bench" -> HipThrustBench
        "ghd_bench" -> GhdBench
        "calf_block" -> CalfBlock
        "gymnastics_rings" -> GymnasticsRings
        "landmine" -> Landmine
        "cable_attachments" -> CableAttachments

        // Cable Machines
        "cable_tower" -> CableStack
        "functional_trainer" -> FunctionalTrainer
        "cable_lat_pulldown" -> LatPulldown
        "cable_seated_row" -> SeatedRow

        // Plate-Loaded Machines
        "plate_tbar_row" -> TBarRow
        "plate_hack_squat" -> HackSquat
        "plate_leg_press" -> LegPress
        "plate_pendulum_squat" -> PendulumSquat
        "plate_incline_press" -> InclinePressMachine
        "plate_high_low_row" -> HighLowRow
        "plate_hip_thrust" -> HipThrustMachine
        "plate_standing_calf" -> StandingCalfMachine
        "plate_seated_calf" -> SeatedCalfMachine

        // Pin-Loaded Machines
        "pin_chest_press" -> ChestPressMachine
        "pin_pec_deck" -> PecDeck
        "pin_shoulder_press" -> ShoulderPressMachine
        "pin_lateral_raise" -> LateralRaiseMachine
        "pin_leg_extension" -> LegExtension
        "pin_seated_leg_curl" -> SeatedLegCurl
        "pin_lying_leg_curl" -> LyingLegCurl
        "pin_hip_adductor" -> HipAdductor
        "pin_assisted_pullup" -> AssistedPullup
        "pin_back_extension" -> BackExtension

        // Cardio
        "treadmill" -> Treadmill
        "rowing_machine" -> RowingMachine
        "air_bike" -> StationaryBike
        "stair_climber" -> StairClimber
        "jump_rope" -> JumpRope

        // Other / Home
        "chair_box" -> PlyoBox
        "sliders" -> Sliders

        // Extra
        "smith_machine" -> SmithMachine
        else -> Barbell
    }

    /**
     * Resolves the canonical monochrome outline icon for a high-level EquipmentType.
     */
    fun forEquipmentType(type: EquipmentType): ImageVector = when (type) {
        EquipmentType.BARBELL -> Barbell
        EquipmentType.DUMBBELL -> Dumbbell
        EquipmentType.CABLE -> CableStack
        EquipmentType.MACHINE -> ChestPressMachine
        EquipmentType.BODYWEIGHT -> Bodyweight
        EquipmentType.KETTLEBELL -> Kettlebell
        EquipmentType.BAND -> LongBand
    }

    /**
     * Resolves a context-aware monochrome outline icon for an exercise (used in compact chips).
     */
    fun forExercise(exercise: ExerciseEntity): ImageVector {
        val name = exercise.name.lowercase()
        return when {
            "smith" in name -> SmithMachine
            "ez-bar" in name || "ez bar" in name || "ez curl" in name -> EzCurlBar
            "trap bar" in name || "hex bar" in name -> TrapBar
            "lat pulldown" in name || "pulldown" in name -> LatPulldown
            "t-bar" in name -> TBarRow
            "seated cable row" in name || "seated row" in name || "chest-supported" in name -> SeatedRow
            "leg press" in name -> LegPress
            "hack squat" in name -> HackSquat
            "pendulum" in name -> PendulumSquat
            "leg extension" in name -> LegExtension
            "lying leg curl" in name -> LyingLegCurl
            "leg curl" in name -> SeatedLegCurl
            "adductor" in name || "abductor" in name -> HipAdductor
            "pec deck" in name || "machine fly" in name || "reverse fly" in name -> PecDeck
            "lateral raise" in name && exercise.equipmentType == EquipmentType.MACHINE -> LateralRaiseMachine
            "shoulder press" in name && exercise.equipmentType == EquipmentType.MACHINE -> ShoulderPressMachine
            "seated calf" in name -> SeatedCalfMachine
            "calf" in name && exercise.equipmentType == EquipmentType.MACHINE -> StandingCalfMachine
            "hip thrust" in name && exercise.equipmentType == EquipmentType.MACHINE -> HipThrustMachine
            "pull-up" in name || "chin-up" in name -> PullUpBar
            "dip" in name && exercise.equipmentType == EquipmentType.BODYWEIGHT -> DipStation
            "treadmill" in name || "incline walk" in name || "run" in name -> Treadmill
            "row" in name && exercise.movementPattern.isCardio -> RowingMachine
            "bike" in name || "cycling" in name -> StationaryBike
            "stair" in name -> StairClimber
            else -> forEquipmentType(exercise.equipmentType)
        }
    }

    /**
     * Short display label for compact equipment chips.
     */
    fun shortLabel(type: EquipmentType): String = when (type) {
        EquipmentType.BARBELL -> "Barbell"
        EquipmentType.DUMBBELL -> "Dumbbell"
        EquipmentType.CABLE -> "Cable"
        EquipmentType.MACHINE -> "Machine"
        EquipmentType.BODYWEIGHT -> "Bodyweight"
        EquipmentType.KETTLEBELL -> "Kettlebell"
        EquipmentType.BAND -> "Band"
    }
}
