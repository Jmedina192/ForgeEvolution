package com.fourleaftime.forgeevolution.shared.domain.engine

import com.fourleaftime.forgeevolution.shared.model.ExperienceLevel
import com.fourleaftime.forgeevolution.shared.model.MuscleGroup
import com.fourleaftime.forgeevolution.shared.model.MusclePriority
import kotlin.math.roundToInt

enum class VolumeZone(val label: String) {
    UNDER("Low"),
    MAINTENANCE("Building"),
    OPTIMAL("Optimal"),
    HIGH("High")
}

data class MuscleVolumeStatus(
    val muscleGroup: MuscleGroup,
    val completedSets: Double,
    val optimalMinSets: Double,
    val optimalMaxSets: Double,
    val priority: MusclePriority,
    val zone: VolumeZone,
    val heatIntensity: Float // 0f..1f for anatomical body map coloring
)

object MuscleVolumeCalculator {

    fun evaluateWeeklyVolume(
        volumeByMuscleKey: Map<String, Double>,
        prioritiesByMuscleKey: Map<String, MusclePriority>,
        experienceLevel: ExperienceLevel
    ): List<MuscleVolumeStatus> {
        return MuscleGroup.entries.map { muscle ->
            val priority = prioritiesByMuscleKey[muscle.name] ?: MusclePriority.NORMAL
            val scale = experienceLevel.volumeMultiplier * priority.targetMultiplier
            val minSets = (muscle.baseOptimalMinSets * scale).roundToHalf().coerceAtLeast(3.0)
            val maxSets = (muscle.baseOptimalMaxSets * scale).roundToHalf().coerceAtLeast(minSets + 4.0)
            val completed = (volumeByMuscleKey[muscle.name] ?: 0.0).roundToHalf()

            val maintenanceFloor = (minSets * 0.5).roundToHalf()
            val zone = when {
                completed < maintenanceFloor -> VolumeZone.UNDER
                completed < minSets -> VolumeZone.MAINTENANCE
                completed <= maxSets -> VolumeZone.OPTIMAL
                else -> VolumeZone.HIGH
            }

            val intensity = (completed / maxSets).toFloat().coerceIn(0f, 1f)

            MuscleVolumeStatus(
                muscleGroup = muscle,
                completedSets = completed,
                optimalMinSets = minSets,
                optimalMaxSets = maxSets,
                priority = priority,
                zone = zone,
                heatIntensity = intensity
            )
        }
    }

    private fun Double.roundToHalf(): Double = (this * 2.0).roundToInt() / 2.0
}
