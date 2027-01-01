package com.fourleaftime.forgeevolution.shared.domain.engine

import com.fourleaftime.forgeevolution.shared.data.local.LoggedSetEntity
import com.fourleaftime.forgeevolution.shared.model.ProgressionScheme
import kotlin.math.abs

data class NextSetRecommendation(
    val recommendedWeight: Float,
    val recommendedReps: Int,
    val targetRir: Int,
    val deltaWeight: Float,
    val rationale: String
)

object ProgressionEngine {

    /**
     * Estimates 1RM factoring in Repetitions in Reserve (RIR) using Epley's formula
     * over effective reps (completed reps + RIR).
     */
    fun estimateOneRepMax(weight: Float, reps: Int, rir: Int? = 0): Float {
        if (weight <= 0f || reps <= 0) return 0f
        val effectiveReps = (reps + (rir ?: 0).coerceIn(0, 6)).coerceAtLeast(1)
        if (effectiveReps == 1) return weight
        return weight * (1f + effectiveReps / 30f)
    }

    /**
     * Intra-workout autoregulation: adjusts weight/reps for the next set based on
     * how the previous working set actually felt (RIR) and performed relative to target.
     */
    fun suggestNextSetIntraWorkout(
        previousWeight: Float,
        previousReps: Int,
        previousRir: Int?,
        repRangeMin: Int,
        repRangeMax: Int,
        targetRir: Int,
        minWeightIncrement: Float
    ): NextSetRecommendation {
        val increment = minWeightIncrement.coerceAtLeast(0.5f)
        val observedRir = (previousRir ?: targetRir).coerceIn(0, 6)
        val rirDiff = observedRir - targetRir // Positive = felt easier than planned
        val midReps = ((repRangeMin + repRangeMax) / 2).coerceAtLeast(repRangeMin)

        // Case 1: Way easier than planned -> bump load so next set hits target RIR
        if (rirDiff >= 2 || (previousReps >= repRangeMax && rirDiff >= 1)) {
            val pctBump = if (rirDiff >= 3) 0.05f else 0.025f
            val rawTarget = previousWeight * (1f + pctBump)
            var nextWeight = PlateCalculator.roundToIncrement(rawTarget, increment)
            if (nextWeight <= previousWeight) {
                nextWeight = previousWeight + increment
            }
            val delta = nextWeight - previousWeight
            return NextSetRecommendation(
                recommendedWeight = nextWeight,
                recommendedReps = midReps,
                targetRir = targetRir,
                deltaWeight = delta,
                rationale = "Overshot target ($observedRir RIR vs $targetRir target) — add +${formatTrim(delta)} to lock in stimulus"
            )
        }

        // Case 2: Noticeably harder than planned or failed to reach minimum reps -> reduce load
        if (rirDiff <= -2 || previousReps < repRangeMin) {
            val pctDrop = if (rirDiff <= -3 || previousReps < repRangeMin - 1) 0.075f else 0.05f
            val rawTarget = previousWeight * (1f - pctDrop)
            var nextWeight = PlateCalculator.roundToIncrement(rawTarget, increment)
            if (nextWeight >= previousWeight && previousWeight > increment) {
                nextWeight = (previousWeight - increment).coerceAtLeast(0f)
            }
            val delta = nextWeight - previousWeight
            return NextSetRecommendation(
                recommendedWeight = nextWeight,
                recommendedReps = midReps,
                targetRir = targetRir,
                deltaWeight = delta,
                rationale = "Higher fatigue ($observedRir RIR, $previousReps reps) — trim ${formatTrim(abs(delta))} to stay in $repRangeMin–$repRangeMax reps"
            )
        }

        // Case 3: Slightly harder (-1 RIR) but still in rep range -> hold load, slight rep buffer
        if (rirDiff == -1) {
            val nextReps = (previousReps - 1).coerceAtLeast(repRangeMin)
            return NextSetRecommendation(
                recommendedWeight = previousWeight,
                recommendedReps = nextReps,
                targetRir = targetRir,
                deltaWeight = 0f,
                rationale = "Slightly tougher than target — hold load and aim for $nextReps crisp reps"
            )
        }

        // Case 4: Right on target (0 or +1 RIR within rep range)
        val nextReps = if (rirDiff == 1 && previousReps < repRangeMax) previousReps + 1 else previousReps.coerceIn(repRangeMin, repRangeMax)
        return NextSetRecommendation(
            recommendedWeight = previousWeight,
            recommendedReps = nextReps,
            targetRir = targetRir,
            deltaWeight = 0f,
            rationale = "On target ($observedRir RIR) — maintain load and push for $nextReps reps"
        )
    }

    /**
     * Inter-workout overload recommendation based on recent completed working sets and
     * the active program's progression scheme.
     */
    fun suggestNextSessionTarget(
        recentWorkingSets: List<LoggedSetEntity>,
        repRangeMin: Int,
        repRangeMax: Int,
        targetRir: Int,
        scheme: ProgressionScheme,
        minWeightIncrement: Float,
        defaultWeight: Float = 45f
    ): NextSetRecommendation {
        if (recentWorkingSets.isEmpty()) {
            return NextSetRecommendation(
                recommendedWeight = defaultWeight,
                recommendedReps = repRangeMin,
                targetRir = targetRir,
                deltaWeight = 0f,
                rationale = "First logged session — start conservative and calibrate RIR"
            )
        }

        val increment = minWeightIncrement.coerceAtLeast(0.5f)
        val latestSessionId = recentWorkingSets.first().sessionId
        val lastSessionSets = recentWorkingSets.filter { it.sessionId == latestSessionId }
        val topWeight = lastSessionSets.maxOf { it.weight }
        val avgReps = lastSessionSets.map { it.reps }.average()
        val avgRir = lastSessionSets.map { it.rir ?: targetRir }.average()

        val hitRepCeiling = avgReps >= repRangeMax - 0.3 && avgRir >= targetRir - 0.5
        val clearlyTooLight = avgRir >= targetRir + 1.5
        val struggled = avgReps < repRangeMin - 0.3 || avgRir <= targetRir - 1.5

        return when {
            struggled -> {
                val dropped = (topWeight - increment).coerceAtLeast(increment)
                NextSetRecommendation(
                    recommendedWeight = dropped,
                    recommendedReps = repRangeMin,
                    targetRir = targetRir,
                    deltaWeight = dropped - topWeight,
                    rationale = "Last session ran hard — reset -${formatTrim(topWeight - dropped)} to rebuild clean reps"
                )
            }

            hitRepCeiling || clearlyTooLight -> {
                val nextWeight = PlateCalculator.roundToIncrement(topWeight + increment, increment)
                val targetReps = when (scheme) {
                    ProgressionScheme.STATIC -> repRangeMin
                    ProgressionScheme.LINEAR -> repRangeMin
                    ProgressionScheme.REVERSE_LINEAR -> repRangeMax
                    ProgressionScheme.UNDULATING -> ((repRangeMin + repRangeMax) / 2)
                }
                NextSetRecommendation(
                    recommendedWeight = nextWeight,
                    recommendedReps = targetReps,
                    targetRir = targetRir,
                    deltaWeight = nextWeight - topWeight,
                    rationale = "Ready to progress (${scheme.displayName}) — +${formatTrim(nextWeight - topWeight)} for $targetReps reps @ $targetRir RIR"
                )
            }

            else -> {
                val nextReps = when (scheme) {
                    ProgressionScheme.REVERSE_LINEAR -> (avgReps.toInt() + 1).coerceAtMost(repRangeMax)
                    ProgressionScheme.LINEAR -> avgReps.toInt().coerceIn(repRangeMin, repRangeMax)
                    ProgressionScheme.STATIC -> (avgReps.toInt() + 1).coerceAtMost(repRangeMax)
                    ProgressionScheme.UNDULATING -> ((repRangeMin + repRangeMax) / 2)
                }
                NextSetRecommendation(
                    recommendedWeight = topWeight,
                    recommendedReps = nextReps,
                    targetRir = targetRir,
                    deltaWeight = 0f,
                    rationale = "Build rep strength at ${formatTrim(topWeight)} — aim for $nextReps reps @ $targetRir RIR"
                )
            }
        }
    }

    private fun formatTrim(value: Float): String {
        val rounded = (value * 10f).toInt() / 10f
        return if (rounded % 1f == 0f) rounded.toInt().toString() else rounded.toString()
    }
}
