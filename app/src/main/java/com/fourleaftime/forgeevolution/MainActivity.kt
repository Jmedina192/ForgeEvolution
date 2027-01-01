package com.fourleaftime.forgeevolution

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fourleaftime.forgeevolution.ui.ForgeEvolutionApp
import com.fourleaftime.forgeevolution.ui.ForgeViewModel
import com.fourleaftime.forgeevolution.ui.theme.AppThemeMode
import com.fourleaftime.forgeevolution.ui.theme.ForgeEvolutionTheme
import java.time.LocalTime

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as ForgeApplication
        setContent {
            val forgeViewModel: ForgeViewModel = viewModel(
                factory = ForgeViewModel.Factory(
                    repository = app.repository,
                    feedbackController = app.feedbackController,
                    healthHubSource = app.healthConnectSource,
                    directPedometerSource = app.directStepCounterSource
                )
            )
            val uiState by forgeViewModel.uiState.collectAsStateWithLifecycle()
            val themeMode by forgeViewModel.appThemeMode.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            var currentHour by remember { mutableIntStateOf(LocalTime.now().hour) }

            val useDarkTheme = when (themeMode) {
                AppThemeMode.SYSTEM -> systemDark
                AppThemeMode.DAY_NIGHT -> currentHour < 6 || currentHour >= 18
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }

            // Keep system status bar & navigation bar icon contrast synced with Daylight vs Midnight mode
            DisposableEffect(useDarkTheme) {
                val barStyle = if (useDarkTheme) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
                onDispose {}
            }

            // Refresh activity & day/night clock whenever the app resumes
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner, forgeViewModel) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        currentHour = LocalTime.now().hour
                        forgeViewModel.refreshDailyActivity()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            // Keep screen awake while a workout session is active and setting is enabled
            val shouldKeepAwake = uiState.keepScreenAwake && uiState.activeSession != null
            DisposableEffect(shouldKeepAwake) {
                if (shouldKeepAwake) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
                onDispose {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            // Request notification permission once on Android 13+ when a workout begins so the
            // lock-screen Rest Timer notification can appear without unlocking the phone.
            var askedNotifPermission by rememberSaveable { mutableStateOf(false) }
            val notifPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { /* User choice respected silently; in-app timer always works */ }

            LaunchedEffect(uiState.activeSession != null) {
                if (uiState.activeSession != null &&
                    !askedNotifPermission &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                ) {
                    val granted = ContextCompat.checkSelfPermission(
                        this@MainActivity,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!granted) {
                        askedNotifPermission = true
                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }

            ForgeEvolutionTheme(darkTheme = useDarkTheme) {
                ForgeEvolutionApp(viewModel = forgeViewModel)
            }
        }
    }
}
