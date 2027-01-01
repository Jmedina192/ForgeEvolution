package com.fourleaftime.forgeevolution.platform

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.fourleaftime.forgeevolution.MainActivity
import com.fourleaftime.forgeevolution.R

/**
 * Handles gym-proof device feedback on Android:
 * - Lock-screen ongoing Rest Timer notification
 * - Gentle completion chime that ducks Spotify/YouTube Music rather than pausing it
 * - Tactile vibration pulse
 * - Crash-safe preference persistence (keepScreenAwake & restTimerEndEpoch)
 */
class GymFeedbackController(private val context: Context) {

    private val prefs = context.getSharedPreferences("forge_prefs", Context.MODE_PRIVATE)
    private val mainHandler = Handler(Looper.getMainLooper())

    companion object {
        private const val CHANNEL_TIMER = "forge_rest_timer"
        private const val NOTIFICATION_ID_TIMER = 4102
        private const val KEY_KEEP_AWAKE = "keep_screen_awake"
        private const val KEY_REST_END_EPOCH = "rest_timer_end_epoch"
        private const val KEY_REST_TOTAL_SEC = "rest_timer_total_sec"
        private const val KEY_DASHBOARD_CONFIG = "dashboard_config_v1"
        private const val KEY_SYNC_HEALTH_CONNECT = "sync_health_connect"
        private const val KEY_CUSTOM_STRIDE_METERS = "custom_stride_meters"
        private const val KEY_COACH_CLOUD_API_KEY = "coach_cloud_gemini_api_key"
        private const val KEY_COACH_CLOUD_PROVIDER = "coach_cloud_provider"
        private const val KEY_APP_THEME_MODE = "app_theme_mode"
    }

    init {
        ensureNotificationChannel()
    }

    var keepScreenAwake: Boolean
        get() = prefs.getBoolean(KEY_KEEP_AWAKE, true)
        set(value) {
            prefs.edit().putBoolean(KEY_KEEP_AWAKE, value).apply()
        }

    var dashboardConfigRaw: String?
        get() = prefs.getString(KEY_DASHBOARD_CONFIG, null)
        set(value) {
            prefs.edit().putString(KEY_DASHBOARD_CONFIG, value).apply()
        }

    var syncWithHealthConnect: Boolean
        get() = prefs.getBoolean(KEY_SYNC_HEALTH_CONNECT, true)
        set(value) {
            prefs.edit().putBoolean(KEY_SYNC_HEALTH_CONNECT, value).apply()
        }

    var customStrideMeters: Double?
        get() {
            val raw = prefs.getFloat(KEY_CUSTOM_STRIDE_METERS, -1f)
            return if (raw > 0f) raw.toDouble() else null
        }
        set(value) {
            if (value == null || value <= 0.0) {
                prefs.edit().remove(KEY_CUSTOM_STRIDE_METERS).apply()
            } else {
                prefs.edit().putFloat(KEY_CUSTOM_STRIDE_METERS, value.toFloat()).apply()
            }
        }

    var coachCloudApiKey: String
        get() = prefs.getString(KEY_COACH_CLOUD_API_KEY, "") ?: ""
        set(value) {
            prefs.edit().putString(KEY_COACH_CLOUD_API_KEY, value.trim()).apply()
        }

    var coachCloudProviderKey: String
        get() = prefs.getString(KEY_COACH_CLOUD_PROVIDER, "GEMINI") ?: "GEMINI"
        set(value) {
            prefs.edit().putString(KEY_COACH_CLOUD_PROVIDER, value).apply()
        }

    var appThemeModeKey: String
        get() = prefs.getString(KEY_APP_THEME_MODE, "SYSTEM") ?: "SYSTEM"
        set(value) {
            prefs.edit().putString(KEY_APP_THEME_MODE, value).apply()
        }

    fun saveRestTimerDeadline(endEpochMs: Long, totalSeconds: Int) {
        prefs.edit()
            .putLong(KEY_REST_END_EPOCH, endEpochMs)
            .putInt(KEY_REST_TOTAL_SEC, totalSeconds)
            .apply()
    }

    fun clearRestTimerDeadline() {
        prefs.edit()
            .remove(KEY_REST_END_EPOCH)
            .remove(KEY_REST_TOTAL_SEC)
            .apply()
    }

    fun loadSavedRestTimerRemaining(): Pair<Int, Int>? {
        val end = prefs.getLong(KEY_REST_END_EPOCH, 0L)
        val total = prefs.getInt(KEY_REST_TOTAL_SEC, 0)
        if (end <= 0L || total <= 0) return null
        val remaining = ((end - System.currentTimeMillis()) / 1000L).toInt()
        return if (remaining > 0) remaining to total else {
            clearRestTimerDeadline()
            null
        }
    }

    fun updateLockScreenRestNotification(remainingSeconds: Int, totalSeconds: Int, workoutTitle: String) {
        if (!canPostNotifications()) return
        val mins = remainingSeconds / 60
        val secs = remainingSeconds % 60
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_TIMER)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle("Rest Timer · %d:%02d".format(mins, secs))
            .setContentText("$workoutTitle — Next set up soon")
            .setProgress(totalSeconds.coerceAtLeast(1), (totalSeconds - remainingSeconds).coerceAtLeast(0), false)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_TIMER, notification)
        }
    }

    fun clearRestNotification() {
        runCatching {
            NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID_TIMER)
        }
    }

    /**
     * Gentle double-chime + vibration that ducks background music (Spotify / YouTube Music)
     * rather than pausing it.
     */
    fun playRestCompleteChimeAndVibrate() {
        clearRestNotification()
        clearRestTimerDeadline()

        // 1. Tactile double-pulse vibration
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            val effect = VibrationEffect.createWaveform(longArrayOf(0, 80, 90, 120), -1)
            vibrator?.vibrate(effect)
        }

        // 2. Short non-pausing audio chime with transient ducking
        runCatching {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val focusReq = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(attrs)
                .setAcceptsDelayedFocusGain(false)
                .build()

            audioManager?.requestAudioFocus(focusReq)
            val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 65)
            tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 260)

            mainHandler.postDelayed({
                runCatching {
                    tone.release()
                    audioManager?.abandonAudioFocusRequest(focusReq)
                }
            }, 420L)
        }
    }

    private fun canPostNotifications(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun ensureNotificationChannel() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val channel = NotificationChannel(
            CHANNEL_TIMER,
            "Rest Timer",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Live lock-screen rest timer countdown during active workouts"
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            setSound(null, null)
            enableVibration(false)
        }
        manager.createNotificationChannel(channel)
    }
}
