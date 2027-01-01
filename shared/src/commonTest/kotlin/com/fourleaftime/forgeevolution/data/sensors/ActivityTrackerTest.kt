package com.fourleaftime.forgeevolution.data.sensors

import com.fourleaftime.forgeevolution.shared.data.local.DailyActivityEntity
import com.fourleaftime.forgeevolution.shared.model.BiologicalSex
import kotlinx.coroutines.test.runTest
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ActivityTrackerTest {

    private val now = 1_798_511_400_000L
    private val date = "2026-12-28"

    @Test
    fun strideFormulaMatchesSexAndSupportsCustomOverride() {
        val maleStride = StrideCalculator.strideLengthMeters(180f, BiologicalSex.MALE)
        val femaleStride = StrideCalculator.strideLengthMeters(180f, BiologicalSex.FEMALE)
        val customStride = StrideCalculator.strideLengthMeters(180f, BiologicalSex.MALE, customStrideMeters = 0.80)

        assertTrue(abs(maleStride - 0.747) < 0.001)
        assertTrue(abs(femaleStride - 0.7434) < 0.001)
        assertEquals(0.80, customStride)
        assertEquals(800.0, StrideCalculator.estimateDistanceMeters(1000L, 180f, BiologicalSex.MALE, 0.80))
    }

    @Test
    fun freshHealthHubTakesPriorityAndAvoidsDoubleCounting() {
        val result = ActivityTracker.resolve(
            dateIso = date,
            nowEpochMs = now,
            existing = null,
            syncWithHubEnabled = true,
            hubReading = HubActivityReading(
                steps = 6_400L,
                distanceMeters = 4_900.0,
                lastUpdatedEpochMs = now - 10 * 60 * 1000L // 10 min ago (fresh)
            ),
            hubLabel = "Health Connect",
            directReading = DirectSensorRawReading(
                directDailySteps = 5_100L,
                updatedEpochMs = now
            ),
            directFallbackLabel = "Phone Sensor (Fallback)",
            heightCm = 178f,
            sex = BiologicalSex.MALE
        )

        assertEquals(ActivitySourceType.HEALTH_HUB, result.summary.source)
        assertEquals("Health Connect", result.summary.sourceLabel)
        // Must be maxOf(6400, 5100), NEVER 6400 + 5100
        assertEquals(6_400L, result.summary.steps)
        assertEquals(4_900.0, result.summary.distanceMeters)
    }

    @Test
    fun staleHealthHubFallsBackAutomaticallyToPhoneSensor() {
        val staleTime = now - (ActivityTracker.STALE_THRESHOLD_MS + 60_000L) // 46 min ago
        val result = ActivityTracker.resolve(
            dateIso = date,
            nowEpochMs = now,
            existing = null,
            syncWithHubEnabled = true,
            hubReading = HubActivityReading(
                steps = 3_200L,
                distanceMeters = 2_400.0,
                lastUpdatedEpochMs = staleTime
            ),
            hubLabel = "Health Connect",
            directReading = DirectSensorRawReading(
                directDailySteps = 4_500L,
                updatedEpochMs = now
            ),
            directFallbackLabel = "Phone Sensor (Fallback)",
            heightCm = 178f,
            sex = BiologicalSex.MALE
        )

        assertEquals(ActivitySourceType.DIRECT_SENSOR, result.summary.source)
        assertEquals("Phone Sensor (Fallback)", result.summary.sourceLabel)
        assertEquals(4_500L, result.summary.steps)
        assertTrue(result.summary.distanceMeters > 3_000.0)
    }

    @Test
    fun wearableReconnectFlushesBufferedStepsWithoutDoubleCounting() {
        // Step 1: Wearable disconnected (hub stale at 3,000), phone walks to 5,200
        val staleResult = ActivityTracker.resolve(
            dateIso = date,
            nowEpochMs = now,
            existing = null,
            syncWithHubEnabled = true,
            hubReading = HubActivityReading(3_000L, 2_200.0, now - 60 * 60 * 1000L),
            hubLabel = "Health Connect",
            directReading = DirectSensorRawReading(directDailySteps = 5_200L, updatedEpochMs = now),
            directFallbackLabel = "Phone Sensor (Fallback)",
            heightCm = 178f,
            sex = BiologicalSex.MALE
        )
        assertEquals(ActivitySourceType.DIRECT_SENSOR, staleResult.summary.source)
        assertEquals(5_200L, staleResult.summary.steps)

        // Step 2: Wearable reconnects 5 minutes later & syncs full 6,800 steps to Health Connect
        val later = now + 5 * 60 * 1000L
        val reconnected = ActivityTracker.resolve(
            dateIso = date,
            nowEpochMs = later,
            existing = staleResult.updatedEntity,
            syncWithHubEnabled = true,
            hubReading = HubActivityReading(6_800L, 5_100.0, later - 60_000L),
            hubLabel = "Health Connect",
            directReading = DirectSensorRawReading(directDailySteps = 5_200L, updatedEpochMs = later),
            directFallbackLabel = "Phone Sensor (Fallback)",
            heightCm = 178f,
            sex = BiologicalSex.MALE
        )
        assertEquals(ActivitySourceType.HEALTH_HUB, reconnected.summary.source)
        assertEquals("Health Connect", reconnected.summary.sourceLabel)
        // Seamlessly takes 6,800 (NOT 6,800 + 5,200)
        assertEquals(6_800L, reconnected.summary.steps)
    }

    @Test
    fun hubSecurityExceptionTriggersSilentFallbackToDirectSensor() = runTest {
        val revokedHub = object : HealthHubSource {
            override val hubLabel: String = "Health Connect"
            override suspend fun isAvailable(): Boolean = true
            override suspend fun hasPermissions(): Boolean = true
            override suspend fun readTodayActivity(dateIso: String, nowEpochMs: Long): HubActivityReading {
                throw SecurityException("Revoked at runtime")
            }
        }
        val directSensor = object : DirectPedometerSource {
            override val fallbackLabel: String = "Phone Sensor (Fallback)"
            override fun isAvailable(): Boolean = true
            override fun hasPermission(): Boolean = true
            override suspend fun readCurrentSensor(dateIso: String, nowEpochMs: Long): DirectSensorRawReading =
                DirectSensorRawReading(directDailySteps = 2_100L, updatedEpochMs = nowEpochMs)
        }

        val result = ActivityTracker.syncFromSources(
            dateIso = date,
            nowEpochMs = now,
            existing = null,
            syncWithHubEnabled = true,
            hubSource = revokedHub,
            directSource = directSensor,
            heightCm = 175f,
            sex = BiologicalSex.FEMALE
        )

        assertEquals(ActivitySourceType.DIRECT_SENSOR, result.summary.source)
        assertEquals("Phone Sensor (Fallback)", result.summary.sourceLabel)
        assertEquals(2_100L, result.summary.steps)
    }

    @Test
    fun bothDeniedReturnsCleanZeroOffState() {
        val result = ActivityTracker.resolve(
            dateIso = date,
            nowEpochMs = now,
            existing = null,
            syncWithHubEnabled = true,
            hubReading = null,
            hubLabel = "Health Connect",
            directReading = null,
            directFallbackLabel = "Phone Sensor (Fallback)",
            heightCm = 178f,
            sex = BiologicalSex.UNSPECIFIED
        )
        assertEquals(ActivitySourceType.OFF, result.summary.source)
        assertEquals("Off", result.summary.sourceLabel)
        assertEquals(0L, result.summary.steps)
        assertEquals(0.0, result.summary.distanceMeters)
    }

    @Test
    fun typeStepCounterRebootPreservesEarlierStepsToday() {
        // First reading today: hardware counter at 10,000 -> anchors baseline, 0 steps today
        val (s1, b1) = DirectStepCounterMath.applyRebootSafeCounter(10_000L, 0L, null)
        assertEquals(0L, s1)
        assertEquals(10_000L, b1)

        // Walk 1,250 steps -> counter at 11,250
        val (s2, b2) = DirectStepCounterMath.applyRebootSafeCounter(11_250L, s1, b1)
        assertEquals(1_250L, s2)
        assertEquals(11_250L, b2)

        // Phone reboots mid-day! Counter resets to 0 and user walks 400 steps
        val (s3, b3) = DirectStepCounterMath.applyRebootSafeCounter(400L, s2, b2)
        assertEquals(1_650L, s3)
        assertEquals(400L, b3)

        // Walk another 600 steps -> counter at 1,000
        val (s4, b4) = DirectStepCounterMath.applyRebootSafeCounter(1_000L, s3, b3)
        assertEquals(2_250L, s4)
        assertEquals(1_000L, b4)
    }
}
