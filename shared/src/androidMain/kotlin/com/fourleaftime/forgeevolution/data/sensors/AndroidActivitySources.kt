package com.fourleaftime.forgeevolution.data.sensors

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.DistanceRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.coroutines.resume

object HealthConnectPermissions {
    val READ_STEPS: String = HealthPermission.getReadPermission(StepsRecord::class)
    val READ_DISTANCE: String = HealthPermission.getReadPermission(DistanceRecord::class)
    val REQUIRED_PERMISSIONS: Set<String> = setOf(READ_STEPS, READ_DISTANCE)

    fun createSettingsIntent(context: Context): Intent {
        val action = HealthConnectClient.ACTION_HEALTH_CONNECT_SETTINGS
        val intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return if (intent.resolveActivity(context.packageManager) != null) {
            intent
        } else {
            Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = android.net.Uri.fromParts("package", context.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
    }
}

fun localTodayDateIso(): String = LocalDate.now().toString()

/**
 * Primary wearable/health-hub source backed by Android Health Connect.
 * Intentionally does NOT filter by package origin so merged wearable + phone steps resolve cleanly.
 */
class AndroidHealthConnectSource(
    private val context: Context
) : HealthHubSource {

    override val hubLabel: String = "Health Connect"

    private fun clientOrNull(): HealthConnectClient? {
        return runCatching {
            if (HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE) {
                HealthConnectClient.getOrCreate(context)
            } else {
                null
            }
        }.getOrNull()
    }

    override suspend fun isAvailable(): Boolean = clientOrNull() != null

    override suspend fun hasPermissions(): Boolean {
        val client = clientOrNull() ?: return false
        return runCatching {
            val granted = client.permissionController.getGrantedPermissions()
            HealthConnectPermissions.READ_STEPS in granted
        }.getOrDefault(false)
    }

    override suspend fun readTodayActivity(dateIso: String, nowEpochMs: Long): HubActivityReading? {
        val client = clientOrNull() ?: return null
        val zone = ZoneId.systemDefault()
        val startOfDay = runCatching { LocalDate.parse(dateIso) }
            .getOrElse { LocalDate.now(zone) }
            .atStartOfDay(zone)
            .toInstant()
        val endInstant = Instant.ofEpochMilli(nowEpochMs).let {
            if (it.isAfter(startOfDay)) it else startOfDay.plusSeconds(1)
        }
        val range = TimeRangeFilter.between(startOfDay, endInstant)

        // Aggregate merged steps & distance with NO hardcoded package-origin filters
        val aggregate = client.aggregate(
            AggregateRequest(
                metrics = setOf(
                    StepsRecord.COUNT_TOTAL,
                    DistanceRecord.DISTANCE_TOTAL
                ),
                timeRangeFilter = range
            )
        )
        val totalSteps = aggregate[StepsRecord.COUNT_TOTAL] ?: 0L
        val totalDistanceMeters = aggregate[DistanceRecord.DISTANCE_TOTAL]?.inMeters ?: 0.0

        // Fetch latest record endTime to evaluate 45-minute staleness threshold
        val stepsRecords = runCatching {
            client.readRecords(
                ReadRecordsRequest(
                    recordType = StepsRecord::class,
                    timeRangeFilter = range
                )
            ).records
        }.getOrDefault(emptyList())

        val latestEndEpoch = stepsRecords.maxOfOrNull { it.endTime.toEpochMilli() } ?: 0L

        return HubActivityReading(
            steps = totalSteps,
            distanceMeters = totalDistanceMeters,
            lastUpdatedEpochMs = latestEndEpoch
        )
    }
}

/**
 * Automatic direct on-device fallback backed by Android's hardware Sensor.TYPE_STEP_COUNTER.
 * Returns the cumulative step counter since device reboot; reboot resets are handled safely
 * by DirectStepCounterMath + DailyActivityEntity.directBaselineSinceReboot in Room.
 */
class AndroidDirectStepCounterSource(
    private val context: Context
) : DirectPedometerSource {

    override val fallbackLabel: String = "Phone Sensor (Fallback)"

    @Volatile
    private var lastObservedCounter: Long? = null

    private val sensorManager: SensorManager?
        get() = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager

    override fun isAvailable(): Boolean {
        return sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) != null
    }

    override fun hasPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACTIVITY_RECOGNITION
        ) == PackageManager.PERMISSION_GRANTED
    }

    override suspend fun readCurrentSensor(dateIso: String, nowEpochMs: Long): DirectSensorRawReading? {
        if (!hasPermission()) return null
        val manager = sensorManager ?: return null
        val stepSensor = manager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) ?: return null

        val freshValue = withTimeoutOrNull(1_500L) {
            suspendCancellableCoroutine<Long?> { cont ->
                val listener = object : SensorEventListener {
                    override fun onSensorChanged(event: SensorEvent?) {
                        val value = event?.values?.firstOrNull()?.toLong()
                        manager.unregisterListener(this)
                        if (cont.isActive) cont.resume(value)
                    }

                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
                }
                val registered = manager.registerListener(
                    listener,
                    stepSensor,
                    SensorManager.SENSOR_DELAY_FASTEST
                )
                if (!registered) {
                    manager.unregisterListener(listener)
                    if (cont.isActive) cont.resume(null)
                }
                cont.invokeOnCancellation {
                    manager.unregisterListener(listener)
                }
            }
        }

        val resolvedCounter = freshValue?.also { lastObservedCounter = it } ?: lastObservedCounter
        return DirectSensorRawReading(
            cumulativeStepsSinceReboot = resolvedCounter,
            updatedEpochMs = nowEpochMs
        )
    }
}
