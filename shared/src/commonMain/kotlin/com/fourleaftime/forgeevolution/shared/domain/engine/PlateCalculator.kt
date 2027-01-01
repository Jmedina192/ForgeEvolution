package com.fourleaftime.forgeevolution.shared.domain.engine

import com.fourleaftime.forgeevolution.shared.data.local.GymEquipmentPlateEntity
import kotlin.math.abs
import kotlin.math.roundToInt

data class PlateCount(
    val plateWeight: Float,
    val countPerSide: Int
)

data class PlateLoadout(
    val targetWeight: Float,
    val achievedWeight: Float,
    val barbellWeight: Float,
    val platesPerSide: List<PlateCount>,
    val remainingPerSide: Float
) {
    val isExact: Boolean
        get() = abs(targetWeight - achievedWeight) < 0.01f
}

object PlateCalculator {

    fun calculateBarbellLoadout(
        targetWeight: Float,
        barbellWeight: Float,
        availablePlates: List<GymEquipmentPlateEntity>
    ): PlateLoadout {
        if (targetWeight <= barbellWeight) {
            return PlateLoadout(
                targetWeight = targetWeight,
                achievedWeight = barbellWeight,
                barbellWeight = barbellWeight,
                platesPerSide = emptyList(),
                remainingPerSide = 0f
            )
        }

        val sortedPairs = availablePlates
            .filter { it.plateWeight > 0f && it.count >= 2 }
            .sortedByDescending { it.plateWeight }

        var remainingPerSide = (targetWeight - barbellWeight) / 2f
        val chosen = mutableListOf<PlateCount>()

        for (plate in sortedPairs) {
            val maxPairs = plate.count / 2
            if (maxPairs <= 0 || remainingPerSide + 0.001f < plate.plateWeight) continue

            val needed = ((remainingPerSide + 0.001f) / plate.plateWeight).toInt()
            val take = minOf(needed, maxPairs)
            if (take > 0) {
                chosen += PlateCount(plateWeight = plate.plateWeight, countPerSide = take)
                remainingPerSide -= take * plate.plateWeight
                if (remainingPerSide < 0f) remainingPerSide = 0f
            }
        }

        val loadedPerSide = chosen.sumOf { (it.plateWeight * it.countPerSide).toDouble() }.toFloat()
        val achieved = barbellWeight + loadedPerSide * 2f

        return PlateLoadout(
            targetWeight = targetWeight,
            achievedWeight = achieved,
            barbellWeight = barbellWeight,
            platesPerSide = chosen,
            remainingPerSide = remainingPerSide
        )
    }

    fun roundToIncrement(weight: Float, minIncrement: Float): Float {
        if (minIncrement <= 0f) return weight
        val steps = (weight / minIncrement).roundToInt()
        return (steps * minIncrement).coerceAtLeast(0f)
    }
}
