package com.fourleaftime.forgeevolution.data.sensors

/**
 * iOS HealthKit primary hub & CMPedometer fallback bridge stubs.
 * Ready to bind directly to HKHealthStore and CoreMotion CMPedometer when building on macOS/Xcode.
 */
class IosHealthKitSource : HealthHubSource {
    override val hubLabel: String = "HealthKit"
    override suspend fun isAvailable(): Boolean = false
    override suspend fun hasPermissions(): Boolean = false
    override suspend fun readTodayActivity(dateIso: String, nowEpochMs: Long): HubActivityReading? = null
}

class IosCoreMotionPedometerSource : DirectPedometerSource {
    override val fallbackLabel: String = "CMPedometer (Fallback)"
    override fun isAvailable(): Boolean = false
    override fun hasPermission(): Boolean = false
    override suspend fun readCurrentSensor(dateIso: String, nowEpochMs: Long): DirectSensorRawReading? = null
}
