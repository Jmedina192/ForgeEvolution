package com.fourleaftime.forgeevolution.data.sensors

import com.fourleaftime.forgeevolution.shared.data.local.DailyActivityEntity
import com.fourleaftime.forgeevolution.shared.model.BiologicalSex
import kotlin.math.max

enum class ActivitySourceType {
    HEALTH_HUB,          // Health Connect (Android) or HealthKit (iOS)
    DIRECT_SENSOR,       // TYPE_STEP_COUNTER (Android) or CMPedometer (iOS)
    OFF                  // Both denied or unavailable
}

data class DailyActivitySummary(
    val dateIso: String,
    val steps: Long,
    val distanceMeters: Double,
    val source: ActivitySourceType,
    val sourceLabel: String, // e.g., "Health Connect", "Phone Sensor (Fallback)", "Off"
    val lastUpdatedEpochMs: Long
)

data class HubActivityReading(
    val steps: Long,
    val distanceMeters: Double,
    val lastUpdatedEpochMs: Long
)

data class DirectSensorRawReading(
    val cumulativeStepsSinceReboot: Long? = null,
    val directDailySteps: Long? = null,
    val directDailyDistanceMeters: Double? = null,
    val updatedEpochMs: Long
)

interface HealthHubSource {
    val hubLabel: String
    suspend fun isAvailable(): Boolean
    suspend fun hasPermissions(): Boolean
    suspend fun readTodayActivity(dateIso: String, nowEpochMs: Long): HubActivityReading?
}

interface DirectPedometerSource {
    val fallbackLabel: String
    fun isAvailable(): Boolean
    fun hasPermission(): Boolean
    suspend fun readCurrentSensor(dateIso: String, nowEpochMs: Long): DirectSensorRawReading?
}

object StrideCalculator {
    fun strideLengthMeters(
        heightCm: Float,
        sex: BiologicalSex,
        customStrideMeters: Double? = null
    ): Double {
        if (customStrideMeters != null && customStrideMeters in 0.30..1.50) {
            return customStrideMeters
        }
        val safeHeightCm = heightCm.coerceIn(120f, 230f).toDouble()
        val factor = when (sex) {
            BiologicalSex.MALE -> 0.415
            BiologicalSex.FEMALE, BiologicalSex.UNSPECIFIED -> 0.413
        }
        return (safeHeightCm / 100.0) * factor
    }

    fun estimateDistanceMeters(
        steps: Long,
        heightCm: Float,
        sex: BiologicalSex,
        customStrideMeters: Double? = null
    ): Double {
        if (steps <= 0L) return 0.0
        return steps.toDouble() * strideLengthMeters(heightCm, sex, customStrideMeters)
    }
}

object DirectStepCounterMath {
    /**
     * Reboot-safe accumulator for Android Sensor.TYPE_STEP_COUNTER (cumulative steps since boot).
     * Returns Pair(updatedDirectStepsForDay, updatedBaselineCounter).
     */
    fun applyRebootSafeCounter(
        currentCounterSinceReboot: Long,
        existingDirectSteps: Long,
        storedBaseline: Long?
    ): Pair<Long, Long> {
        val safeCurrent = currentCounterSinceReboot.coerceAtLeast(0L)
        val safeExisting = existingDirectSteps.coerceAtLeast(0L)
        if (storedBaseline == null) {
            // First reading of this calendar day: anchor baseline without double-counting pre-midnight steps
            return safeExisting to safeCurrent
        }
        return if (safeCurrent < storedBaseline) {
            // Device rebooted mid-day: keep pre-reboot total and add all post-reboot steps
            (safeExisting + safeCurrent) to safeCurrent
        } else {
            val delta = safeCurrent - storedBaseline
            (safeExisting + delta) to safeCurrent
        }
    }
}

data class ActivityResolutionResult(
    val summary: DailyActivitySummary,
    val updatedEntity: DailyActivityEntity
)

/**
 * Local-first fallback & anti-double-counting state machine for steps and distance.
 */
object ActivityTracker {

    const val STALE_THRESHOLD_MS: Long = 45L * 60L * 1000L

    fun resolve(
        dateIso: String,
        nowEpochMs: Long,
        existing: DailyActivityEntity?,
        syncWithHubEnabled: Boolean,
        hubReading: HubActivityReading?,
        hubLabel: String,
        directReading: DirectSensorRawReading?,
        directFallbackLabel: String,
        heightCm: Float,
        sex: BiologicalSex,
        customStrideMeters: Double? = null
    ): ActivityResolutionResult {
        val prior = existing ?: DailyActivityEntity(dateIso = dateIso)

        // 1. Update persisted hub values when a hub reading succeeded
        val nextHubSteps = if (syncWithHubEnabled && hubReading != null) {
            max(hubReading.steps.coerceAtLeast(0L), prior.hubSteps)
        } else {
            prior.hubSteps
        }
        val nextHubDistance = if (syncWithHubEnabled && hubReading != null) {
            val rawDist = hubReading.distanceMeters.coerceAtLeast(0.0)
            val effectiveDist = if (rawDist > 0.0) rawDist else StrideCalculator.estimateDistanceMeters(
                steps = nextHubSteps,
                heightCm = heightCm,
                sex = sex,
                customStrideMeters = customStrideMeters
            )
            max(effectiveDist, prior.hubDistanceMeters)
        } else {
            prior.hubDistanceMeters
        }
        val nextHubUpdated = if (syncWithHubEnabled && hubReading != null && hubReading.lastUpdatedEpochMs > 0L) {
            max(hubReading.lastUpdatedEpochMs, prior.hubLastUpdatedEpochMs)
        } else {
            prior.hubLastUpdatedEpochMs
        }

        // 2. Update persisted direct sensor values (handling TYPE_STEP_COUNTER reboots or CMPedometer direct totals)
        var nextDirectSteps = prior.directSteps
        var nextDirectBaseline = prior.directBaselineSinceReboot
        var nextDirectDistance = prior.directDistanceMeters

        if (directReading != null) {
            when {
                directReading.directDailySteps != null -> {
                    nextDirectSteps = max(directReading.directDailySteps.coerceAtLeast(0L), prior.directSteps)
                }
                directReading.cumulativeStepsSinceReboot != null -> {
                    val (accumulated, newBaseline) = DirectStepCounterMath.applyRebootSafeCounter(
                        currentCounterSinceReboot = directReading.cumulativeStepsSinceReboot,
                        existingDirectSteps = prior.directSteps,
                        storedBaseline = prior.directBaselineSinceReboot
                    )
                    nextDirectSteps = accumulated
                    nextDirectBaseline = newBaseline
                }
            }
            val directDist = directReading.directDailyDistanceMeters?.takeIf { it > 0.0 }
                ?: StrideCalculator.estimateDistanceMeters(
                    steps = nextDirectSteps,
                    heightCm = heightCm,
                    sex = sex,
                    customStrideMeters = customStrideMeters
                )
            nextDirectDistance = max(directDist, prior.directDistanceMeters)
        }

        // 3. Evaluate hub freshness (strictly < 45 minutes and > 0 steps while hub sync is enabled)
        val hubIsFresh = syncWithHubEnabled &&
            hubReading != null &&
            hubReading.steps > 0L &&
            hubReading.lastUpdatedEpochMs > 0L &&
            (nowEpochMs - hubReading.lastUpdatedEpochMs) < STALE_THRESHOLD_MS

        // 4. Resolution & anti-double-counting merge (always maxOf, never sum!)
        val resolvedSource: ActivitySourceType
        val resolvedLabel: String
        val resolvedSteps: Long
        val resolvedDistance: Double
        val resolvedTimestamp: Long

        when {
            hubIsFresh -> {
                resolvedSource = ActivitySourceType.HEALTH_HUB
                resolvedLabel = hubLabel
                resolvedSteps = maxOf(nextHubSteps, nextDirectSteps)
                resolvedDistance = maxOf(nextHubDistance, nextDirectDistance).let { dist ->
                    if (dist > 0.0 || resolvedSteps == 0L) dist
                    else StrideCalculator.estimateDistanceMeters(resolvedSteps, heightCm, sex, customStrideMeters)
                }
                resolvedTimestamp = nextHubUpdated
            }

            directReading != null -> {
                resolvedSource = ActivitySourceType.DIRECT_SENSOR
                resolvedLabel = directFallbackLabel
                resolvedSteps = maxOf(nextDirectSteps, nextHubSteps)
                resolvedDistance = maxOf(nextDirectDistance, nextHubDistance).let { dist ->
                    if (dist > 0.0 || resolvedSteps == 0L) dist
                    else StrideCalculator.estimateDistanceMeters(resolvedSteps, heightCm, sex, customStrideMeters)
                }
                resolvedTimestamp = directReading.updatedEpochMs
            }

            syncWithHubEnabled && (hubReading != null || nextHubSteps > 0L) -> {
                resolvedSource = ActivitySourceType.HEALTH_HUB
                resolvedLabel = hubLabel
                resolvedSteps = maxOf(nextHubSteps, nextDirectSteps)
                resolvedDistance = maxOf(nextHubDistance, nextDirectDistance).let { dist ->
                    if (dist > 0.0 || resolvedSteps == 0L) dist
                    else StrideCalculator.estimateDistanceMeters(resolvedSteps, heightCm, sex, customStrideMeters)
                }
                resolvedTimestamp = if (nextHubUpdated > 0L) nextHubUpdated else nowEpochMs
            }

            else -> {
                resolvedSource = ActivitySourceType.OFF
                resolvedLabel = "Off"
                resolvedSteps = 0L
                resolvedDistance = 0.0
                resolvedTimestamp = nowEpochMs
            }
        }

        val updatedEntity = DailyActivityEntity(
            dateIso = dateIso,
            hubSteps = nextHubSteps,
            hubDistanceMeters = nextHubDistance,
            hubLastUpdatedEpochMs = nextHubUpdated,
            directSteps = nextDirectSteps,
            directDistanceMeters = nextDirectDistance,
            directBaselineSinceReboot = nextDirectBaseline,
            activeSourceLabel = resolvedLabel
        )

        val summary = DailyActivitySummary(
            dateIso = dateIso,
            steps = resolvedSteps,
            distanceMeters = resolvedDistance,
            source = resolvedSource,
            sourceLabel = resolvedLabel,
            lastUpdatedEpochMs = resolvedTimestamp
        )

        return ActivityResolutionResult(summary = summary, updatedEntity = updatedEntity)
    }

    /**
     * Safely queries the primary hub (catching SecurityException on runtime revocation) and
     * the direct on-device sensor, then resolves via the anti-double-count state machine.
     */
    suspend fun syncFromSources(
        dateIso: String,
        nowEpochMs: Long,
        existing: DailyActivityEntity?,
        syncWithHubEnabled: Boolean,
        hubSource: HealthHubSource?,
        directSource: DirectPedometerSource?,
        heightCm: Float,
        sex: BiologicalSex,
        customStrideMeters: Double? = null
    ): ActivityResolutionResult {
        val hubReading: HubActivityReading? = if (syncWithHubEnabled && hubSource != null) {
            runCatching {
                if (hubSource.isAvailable() && hubSource.hasPermissions()) {
                    hubSource.readTodayActivity(dateIso, nowEpochMs)
                } else {
                    null
                }
            }.getOrNull()
        } else {
            null
        }

        val directReading: DirectSensorRawReading? = if (directSource != null) {
            runCatching {
                if (directSource.isAvailable() && directSource.hasPermission()) {
                    directSource.readCurrentSensor(dateIso, nowEpochMs)
                } else {
                    null
                }
            }.getOrNull()
        } else {
            null
        }

        return resolve(
            dateIso = dateIso,
            nowEpochMs = nowEpochMs,
            existing = existing,
            syncWithHubEnabled = syncWithHubEnabled,
            hubReading = hubReading,
            hubLabel = hubSource?.hubLabel ?: "Health Connect",
            directReading = directReading,
            directFallbackLabel = directSource?.fallbackLabel ?: "Phone Sensor (Fallback)",
            heightCm = heightCm,
            sex = sex,
            customStrideMeters = customStrideMeters
        )
    }
}
