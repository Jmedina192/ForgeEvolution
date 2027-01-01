package com.fourleaftime.forgeevolution.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.text.KeyboardOptions
import androidx.health.connect.client.PermissionController
import com.fourleaftime.forgeevolution.data.sensors.HealthConnectPermissions
import com.fourleaftime.forgeevolution.data.sensors.StrideCalculator
import com.fourleaftime.forgeevolution.shared.model.BiologicalSex
import androidx.compose.ui.text.input.KeyboardType
import kotlin.math.roundToInt
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fourleaftime.forgeevolution.shared.data.local.ExerciseWithMuscles
import com.fourleaftime.forgeevolution.shared.data.local.GymProfileWithPlates
import com.fourleaftime.forgeevolution.shared.data.local.UserProfileEntity
import com.fourleaftime.forgeevolution.shared.data.seed.EquipmentCatalog
import com.fourleaftime.forgeevolution.shared.model.MuscleGroup
import com.fourleaftime.forgeevolution.shared.model.WeightUnit
import com.fourleaftime.forgeevolution.ui.components.EquipmentSelectionGrid
import com.fourleaftime.forgeevolution.ui.components.ExerciseHowToCard
import com.fourleaftime.forgeevolution.ui.components.ExerciseThumbnail
import com.fourleaftime.forgeevolution.ui.components.ForgeActionButton
import com.fourleaftime.forgeevolution.ui.components.ForgeIconActionButton
import com.fourleaftime.forgeevolution.ui.components.formatWeight
import com.fourleaftime.forgeevolution.ui.theme.AppThemeMode
import com.fourleaftime.forgeevolution.ui.theme.ForgeAmber
import com.fourleaftime.forgeevolution.ui.theme.ForgeAmberContainer
import com.fourleaftime.forgeevolution.ui.theme.ForgeBorderSubtle
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorder
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorderAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorderDanger
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonSurface
import com.fourleaftime.forgeevolution.ui.theme.ForgeCardBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeEmerald
import com.fourleaftime.forgeevolution.ui.theme.ForgeObsidian
import com.fourleaftime.forgeevolution.ui.theme.ForgePrimaryAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeSelectedCardBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeSurfaceHigh

private enum class ProfileSection(val label: String) {
    SETTINGS("Settings"),
    GYMS("Gyms"),
    LIBRARY("Library")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    userProfile: UserProfileEntity?,
    gymProfiles: List<GymProfileWithPlates>,
    exercises: List<ExerciseWithMuscles>,
    keepScreenAwake: Boolean = true,
    syncWithHealthConnect: Boolean = true,
    customStrideMeters: Double? = null,
    activeActivitySourceLabel: String = "Off",
    onToggleKeepScreenAwake: (Boolean) -> Unit = {},
    appThemeMode: AppThemeMode = AppThemeMode.SYSTEM,
    onSelectAppThemeMode: (AppThemeMode) -> Unit = {},
    onToggleSyncWithHealthConnect: (Boolean) -> Unit = {},
    onUpdateCustomStrideMeters: (Double?) -> Unit = {},
    onRefreshActivity: () -> Unit = {},
    onUpdatePreferredUnit: (WeightUnit) -> Unit = {},
    onSelectDefaultGym: (Long) -> Unit,
    onDeleteGymProfile: (Long) -> Unit,
    onUpdateGymEquipment: (Long, Set<String>) -> Unit = { _, _ -> },
    onLaunchProgramWizard: () -> Unit,
    onExportBackupJson: ((Result<String>) -> Unit) -> Unit = {},
    onExportCsv: ((Result<String>) -> Unit) -> Unit = {},
    onRestoreBackupJson: (String, (Result<Int>) -> Unit) -> Unit = { _, _ -> },
    onLoadDemoData: () -> Unit = {},
    onStartFresh: () -> Unit = {},
    onOpenCoachIntro: () -> Unit = {},
    onOpenCoachEnginePicker: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var activeSection by rememberSaveable { mutableStateOf(ProfileSection.SETTINGS) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedMuscleFilter by remember { mutableStateOf<MuscleGroup?>(null) }
    var pendingDeleteGym by remember { mutableStateOf<GymProfileWithPlates?>(null) }
    var editingGymEquipment by remember { mutableStateOf<GymProfileWithPlates?>(null) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var showDemoDataDialog by remember { mutableStateOf(false) }
    var showStartFreshDialog by remember { mutableStateOf(false) }
    var showPrivacyPolicyDialog by remember { mutableStateOf(false) }
    var showStrideDialog by remember { mutableStateOf(false) }

    val currentUnit = userProfile?.preferredUnit ?: WeightUnit.LB

    // Health Connect permissions launcher
    val healthConnectPermissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        onRefreshActivity()
        if (granted.isNotEmpty()) {
            onShowMessage("Health Connect connected")
        } else {
            onShowMessage("Health Connect skipped — phone sensor fallback available")
        }
    }

    // Direct phone step sensor permission launcher (API 29+)
    val activityRecognitionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onRefreshActivity()
        if (granted) {
            onShowMessage("Phone step sensor enabled")
        } else {
            onShowMessage("Step sensor permission declined")
        }
    }

    // SAF launcher: Export full JSON snapshot
    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        onExportBackupJson { result ->
            result.onSuccess { json ->
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(json.toByteArray(Charsets.UTF_8))
                    }
                }.onSuccess {
                    onShowMessage("Full JSON backup saved")
                }.onFailure { err ->
                    onShowMessage("Export failed: ${err.message ?: "Unable to write file"}")
                }
            }.onFailure { err ->
                onShowMessage("Backup error: ${err.message ?: "Unknown error"}")
            }
        }
    }

    // SAF launcher: Export CSV of logged sets
    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        onExportCsv { result ->
            result.onSuccess { csv ->
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(csv.toByteArray(Charsets.UTF_8))
                    }
                }.onSuccess {
                    onShowMessage("Logged sets CSV exported")
                }.onFailure { err ->
                    onShowMessage("CSV export failed: ${err.message ?: "Unable to write file"}")
                }
            }.onFailure { err ->
                onShowMessage("CSV error: ${err.message ?: "Unknown error"}")
            }
        }
    }

    // SAF launcher: Restore from JSON snapshot
    val restoreJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val raw = runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
        }.getOrNull()
        if (raw.isNullOrBlank()) {
            onShowMessage("Could not read selected backup file")
            return@rememberLauncherForActivityResult
        }
        onRestoreBackupJson(raw) { result ->
            result.onSuccess { setCount ->
                onShowMessage("Backup restored ($setCount logged sets)")
            }.onFailure { err ->
                onShowMessage("Restore failed: ${err.message ?: "Invalid JSON backup"}")
            }
        }
    }

    val filteredExercises = remember(exercises, searchQuery, selectedMuscleFilter) {
        exercises.filter { item ->
            val matchesQuery = searchQuery.isBlank() ||
                item.exercise.name.contains(searchQuery, ignoreCase = true) ||
                item.exercise.equipmentType.displayName.contains(searchQuery, ignoreCase = true)
            val matchesMuscle = selectedMuscleFilter == null ||
                item.muscleMaps.any { it.muscleGroup == selectedMuscleFilter?.name }
            matchesQuery && matchesMuscle
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile & Settings Header with Back Arrow
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (onBack != null) {
                        ForgeIconActionButton(
                            onClick = onBack,
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            size = 38.dp,
                            iconSize = 20.dp,
                            shape = CircleShape
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Profile & Settings",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "GYMS · EXERCISE LIBRARY · AI & BACKUP",
                            style = MaterialTheme.typography.labelSmall,
                            color = ForgeAmber
                        )
                    }
                }
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ProfileSection.entries.forEachIndexed { idx, section ->
                        SegmentedButton(
                            selected = activeSection == section,
                            onClick = { activeSection = section },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = idx,
                                count = ProfileSection.entries.size
                            ),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = ForgeAmberContainer,
                                activeContentColor = ForgeAmber
                            ),
                            label = { Text(section.label, maxLines = 1, softWrap = false) }
                        )
                    }
                }
            }
        }

        when (activeSection) {
            ProfileSection.SETTINGS -> {
                // Clean Athlete Card
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column {
                                Text(
                                    text = userProfile?.displayName ?: "Forge Athlete",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${userProfile?.experienceLevel?.displayName ?: "Intermediate"} · Est. BF ${userProfile?.bodyFatBracket ?: "13-17%"} · 100% Local",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = onLaunchProgramWizard,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ForgeAmber)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Program & Setup Builder", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Preferences Group
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Keep Screen Awake", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "Stay lit during active workouts",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = keepScreenAwake,
                                    onCheckedChange = onToggleKeepScreenAwake,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = ForgeAmber,
                                        checkedTrackColor = ForgeAmber.copy(alpha = 0.35f)
                                    )
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Weight Units", style = MaterialTheme.typography.titleSmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    WeightUnit.entries.forEach { unit ->
                                        FilterChip(
                                            selected = currentUnit == unit,
                                            onClick = { onUpdatePreferredUnit(unit) },
                                            label = { Text(unit.symbol, maxLines = 1, softWrap = false) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Appearance (Phone Auto / Day-Night / Daylight / Midnight)
                item(key = "settings_appearance") {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        border = BorderStroke(1.dp, ForgeBorderSubtle),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Appearance",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = appThemeMode.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AppThemeMode.entries.forEach { mode ->
                                    val selected = appThemeMode == mode
                                    ForgeActionButton(
                                        text = mode.displayName,
                                        onClick = { onSelectAppThemeMode(mode) },
                                        contentColor = if (selected) ForgePrimaryAccent else MaterialTheme.colorScheme.onSurface,
                                        borderColor = if (selected) ForgeButtonBorderAccent else ForgeButtonBorder,
                                        containerColor = if (selected) ForgeAmberContainer else ForgeButtonSurface,
                                        shape = CircleShape,
                                        horizontalPadding = 12.dp,
                                        verticalPadding = 7.dp
                                    )
                                }
                            }
                        }
                    }
                }

                // Activity & Wearables (Health Connect + Direct Phone Sensor Fallback + Stride)
                item {
                    val autoStrideCm = (StrideCalculator.strideLengthMeters(
                        heightCm = userProfile?.heightCm ?: 178f,
                        sex = userProfile?.sex ?: BiologicalSex.UNSPECIFIED
                    ) * 100.0).roundToInt()
                    val strideLabel = if (customStrideMeters != null) {
                        "${(customStrideMeters * 100.0).roundToInt()} cm (Custom)"
                    } else {
                        "Auto ($autoStrideCm cm)"
                    }
                    val sourceColor = when {
                        activeActivitySourceLabel.contains("Health", ignoreCase = true) -> ForgeEmerald
                        activeActivitySourceLabel.contains("Sensor", ignoreCase = true) -> ForgeAmber
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Activity & Wearables",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    color = sourceColor.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = activeActivitySourceLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = sourceColor,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Sync with Health Connect", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "Pull wearable steps & auto-fallback to phone sensor",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = syncWithHealthConnect,
                                    onCheckedChange = onToggleSyncWithHealthConnect,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = ForgeAmber,
                                        checkedTrackColor = ForgeAmber.copy(alpha = 0.35f)
                                    )
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val launched = runCatching {
                                            healthConnectPermissionLauncher.launch(HealthConnectPermissions.REQUIRED_PERMISSIONS)
                                        }.isSuccess
                                        if (!launched) {
                                            runCatching {
                                                context.startActivity(HealthConnectPermissions.createSettingsIntent(context))
                                            }.onFailure {
                                                onShowMessage("Health Connect not installed on this device")
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = ForgeButtonSurface),
                                    border = BorderStroke(1.dp, ForgeButtonBorder),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.Rounded.Watch, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Health Access", maxLines = 1, softWrap = false)
                                }
                                OutlinedButton(
                                    onClick = {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                            activityRecognitionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                                        } else {
                                            onRefreshActivity()
                                            onShowMessage("Phone step sensor refreshed")
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = ForgeButtonSurface),
                                    border = BorderStroke(1.dp, ForgeButtonBorder),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.Rounded.Sensors, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Phone Sensor", maxLines = 1, softWrap = false)
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showStrideDialog = true }
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Straighten,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text("Custom Stride Length", style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = strideLabel,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Clean Menu List: AI Coach, Data & About
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            SettingsMenuRow(
                                icon = Icons.Rounded.Psychology,
                                iconTint = ForgePrimaryAccent,
                                title = "AI Coach Engine",
                                subtitle = userProfile?.coachEngineMode?.displayName ?: "100% Offline Smart Coach",
                                onClick = onOpenCoachEnginePicker
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            SettingsMenuRow(
                                icon = Icons.Rounded.AutoAwesome,
                                iconTint = ForgeAmber,
                                title = "Coach Profile & Goal Weight",
                                subtitle = "${userProfile?.trainingArchetype?.displayName ?: "Bodybuilder"} · Age, height & goal weight",
                                onClick = onOpenCoachIntro
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            SettingsMenuRow(
                                icon = Icons.Rounded.Backup,
                                iconTint = ForgeAmber,
                                title = "Backup & Export",
                                subtitle = "Full JSON backup, restore & CSV export",
                                onClick = { showBackupDialog = true }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            SettingsMenuRow(
                                icon = Icons.Rounded.Science,
                                iconTint = ForgePrimaryAccent,
                                title = "Load Demo Data",
                                subtitle = "Populate sample program, workouts & body map",
                                onClick = { showDemoDataDialog = true }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            SettingsMenuRow(
                                icon = Icons.Rounded.DeleteForever,
                                iconTint = MaterialTheme.colorScheme.error,
                                title = "Start Fresh",
                                subtitle = "Delete all workouts, programs, gyms & logs",
                                onClick = { showStartFreshDialog = true }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            SettingsMenuRow(
                                icon = Icons.Rounded.Policy,
                                title = "Privacy Policy",
                                subtitle = "Zero tracking · Data stays on your phone",
                                onClick = { showPrivacyPolicyDialog = true }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            SettingsMenuRow(
                                icon = Icons.Rounded.Email,
                                title = "Send Feedback",
                                subtitle = "Fourleaftime@gmail.com",
                                onClick = {
                                    val subject = Uri.encode("Forge Evolution Feedback (v1.0.0)")
                                    val body = Uri.encode(
                                        "Hi Fourleaftime,\n\n" +
                                            "Feedback / Bug Report:\n\n" +
                                            "---\n" +
                                            "App: Forge Evolution v1.0.0\n" +
                                            "Device: ${Build.MANUFACTURER} ${Build.MODEL}\n" +
                                            "Android API: ${Build.VERSION.SDK_INT}\n"
                                    )
                                    val intent = Intent(
                                        Intent.ACTION_SENDTO,
                                        Uri.parse("mailto:Fourleaftime@gmail.com?subject=$subject&body=$body")
                                    )
                                    runCatching { context.startActivity(intent) }
                                        .onFailure { onShowMessage("Email Fourleaftime@gmail.com") }
                                }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            SettingsMenuRow(
                                icon = Icons.Rounded.Star,
                                iconTint = ForgeAmber,
                                title = "Rate Forge Evolution",
                                subtitle = "v1.0.0 · Built by Fourleaftime",
                                onClick = {
                                    val pkg = context.packageName
                                    val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg"))
                                    val webIntent = Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("https://play.google.com/store/apps/details?id=$pkg")
                                    )
                                    val opened = runCatching { context.startActivity(marketIntent) }.isSuccess ||
                                        runCatching { context.startActivity(webIntent) }.isSuccess
                                    if (!opened) {
                                        onShowMessage("Play Store listing opens after launch")
                                    }
                                }
                            )
                        }
                    }
                }
            }

            ProfileSection.GYMS -> {
                items(items = gymProfiles, key = { it.profile.id }) { gymWithPlates ->
                    GymProfileCard(
                        gymWithPlates = gymWithPlates,
                        canDelete = gymProfiles.size > 1,
                        onSelectDefault = { onSelectDefaultGym(gymWithPlates.profile.id) },
                        onEditEquipment = { editingGymEquipment = gymWithPlates },
                        onRequestDelete = { pendingDeleteGym = gymWithPlates }
                    )
                }
            }

            ProfileSection.LIBRARY -> {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search ${exercises.size} exercises...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = selectedMuscleFilter == null,
                                onClick = { selectedMuscleFilter = null },
                                label = { Text("All") }
                            )
                        }
                        items(MuscleGroup.entries) { muscle ->
                            FilterChip(
                                selected = selectedMuscleFilter == muscle,
                                onClick = {
                                    selectedMuscleFilter = if (selectedMuscleFilter == muscle) null else muscle
                                },
                                label = { Text(muscle.displayName) }
                            )
                        }
                    }
                }

                items(items = filteredExercises, key = { it.exercise.id }) { item ->
                    LibraryExerciseRow(item = item)
                }
            }
        }
    }

    // Backup & Export Modal Dialog
    if (showBackupDialog) {
        AlertDialog(
            onDismissRequest = { showBackupDialog = false },
            title = { Text("Backup & Export") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Your training data lives 100% locally. Export a full JSON snapshot to transfer phones or CSV for spreadsheets.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            showBackupDialog = false
                            exportJsonLauncher.launch("forge_evolution_backup.json")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ForgeAmber)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Export Full JSON Backup", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            showBackupDialog = false
                            restoreJsonLauncher.launch(arrayOf("application/json", "*/*"))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = ForgeButtonSurface),
                        border = BorderStroke(1.dp, ForgeButtonBorder)
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Restore from JSON Backup")
                    }
                    OutlinedButton(
                        onClick = {
                            showBackupDialog = false
                            exportCsvLauncher.launch("forge_evolution_sets.csv")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = ForgeButtonSurface),
                        border = BorderStroke(1.dp, ForgeButtonBorder)
                    ) {
                        Icon(Icons.Rounded.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Export Logged Sets (CSV)")
                    }
                }
            },
            confirmButton = {
                ForgeActionButton(text = "Done", onClick = { showBackupDialog = false })
            }
        )
    }

    if (showDemoDataDialog) {
        AlertDialog(
            onDismissRequest = { showDemoDataDialog = false },
            title = { Text("Load Demo Data?") },
            text = {
                Text(
                    "Replace your current workouts, programs, gym profiles, and body measurements with a full realistic demo week so you can explore every screen."
                )
            },
            dismissButton = {
                ForgeActionButton(text = "Cancel", onClick = { showDemoDataDialog = false })
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDemoDataDialog = false
                        onLoadDemoData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForgePrimaryAccent)
                ) {
                    Text("Load Demo Data", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showStartFreshDialog) {
        AlertDialog(
            onDismissRequest = { showStartFreshDialog = false },
            title = { Text("Start Fresh?") },
            text = {
                Text(
                    "This permanently deletes all workouts, logged sets, programs, gym profiles, daily activity, and body measurements. Your built-in exercise library stays intact."
                )
            },
            dismissButton = {
                ForgeActionButton(text = "Cancel", onClick = { showStartFreshDialog = false })
            },
            confirmButton = {
                Button(
                    onClick = {
                        showStartFreshDialog = false
                        onStartFresh()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = Color.White
                    )
                ) {
                    Text("Delete Everything", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    editingGymEquipment?.let { target ->
        val initialIds = remember(target.profile.id, target.profile.equipmentItemsCsv) {
            val saved = target.profile.equipmentItemsCsv
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toSet()
            saved.ifEmpty { EquipmentCatalog.defaultIdsForPreset(target.profile.presetType) }
        }
        var selectedIds by remember(target.profile.id) { mutableStateOf(initialIds) }

        AlertDialog(
            onDismissRequest = { editingGymEquipment = null },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(target.profile.name, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${selectedIds.size} of ${EquipmentCatalog.allItems.size} equipment items selected",
                            style = MaterialTheme.typography.bodySmall,
                            color = ForgePrimaryAccent
                        )
                    }
                    ForgeIconActionButton(
                        onClick = { editingGymEquipment = null },
                        icon = Icons.Rounded.Close,
                        contentDescription = "Close",
                        size = 34.dp,
                        iconSize = 18.dp,
                        shape = CircleShape
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    EquipmentSelectionGrid(
                        selectedIds = selectedIds,
                        onToggleItem = { itemId ->
                            selectedIds = if (itemId in selectedIds) {
                                selectedIds - itemId
                            } else {
                                selectedIds + itemId
                            }
                        },
                        onToggleCategory = { categoryIds, selectAll ->
                            selectedIds = if (selectAll) {
                                selectedIds + categoryIds
                            } else {
                                selectedIds - categoryIds
                            }
                        }
                    )
                }
            },
            dismissButton = {
                ForgeActionButton(text = "Cancel", onClick = { editingGymEquipment = null })
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateGymEquipment(target.profile.id, selectedIds)
                        editingGymEquipment = null
                        onShowMessage("Saved ${selectedIds.size} equipment items for ${target.profile.name}")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForgePrimaryAccent)
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    pendingDeleteGym?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteGym = null },
            title = { Text("Delete Gym Profile?") },
            text = {
                Text("Remove \"${target.profile.name}\" and its saved plate inventory? Your workout history stays intact.")
            },
            dismissButton = {
                ForgeActionButton(text = "Cancel", onClick = { pendingDeleteGym = null })
            },
            confirmButton = {
                ForgeActionButton(
                    text = "Delete",
                    onClick = {
                        onDeleteGymProfile(target.profile.id)
                        pendingDeleteGym = null
                    },
                    contentColor = MaterialTheme.colorScheme.error,
                    borderColor = ForgeButtonBorderDanger
                )
            }
        )
    }

    if (showStrideDialog) {
        val autoCm = (StrideCalculator.strideLengthMeters(
            heightCm = userProfile?.heightCm ?: 178f,
            sex = userProfile?.sex ?: BiologicalSex.UNSPECIFIED
        ) * 100.0).roundToInt()
        var strideCmInput by remember {
            mutableStateOf(customStrideMeters?.let { (it * 100.0).roundToInt().toString() } ?: "")
        }
        val parsedCm = strideCmInput.trim().toDoubleOrNull()?.takeIf { it in 35.0..145.0 }

        AlertDialog(
            onDismissRequest = { showStrideDialog = false },
            title = { Text("Custom Stride Length") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Used to convert phone sensor steps into distance when Health Connect distance isn't provided. Auto default from your height is $autoCm cm.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = strideCmInput,
                        onValueChange = { strideCmInput = it },
                        label = { Text("Stride length (cm)") },
                        placeholder = { Text("Auto ($autoCm cm)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            dismissButton = {
                ForgeActionButton(
                    text = "Use Auto",
                    onClick = {
                        onUpdateCustomStrideMeters(null)
                        showStrideDialog = false
                        onShowMessage("Stride length reset to Auto ($autoCm cm)")
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        parsedCm?.let {
                            onUpdateCustomStrideMeters(it / 100.0)
                            onShowMessage("Custom stride saved (${it.roundToInt()} cm)")
                        }
                        showStrideDialog = false
                    },
                    enabled = parsedCm != null,
                    colors = ButtonDefaults.buttonColors(containerColor = ForgeAmber)
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showPrivacyPolicyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyPolicyDialog = false },
            title = { Text("Privacy Policy · Fourleaftime") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Forge Evolution is 100% local and offline-first.",
                        style = MaterialTheme.typography.titleSmall,
                        color = ForgeEmerald,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "• Zero personal data collection, zero trackers, zero ads, and zero cloud servers.\n" +
                            "• All workout logs, gym profiles, programs, and body weight entries stay exclusively on your device.\n" +
                            "• Exported JSON backups and CSV files are written only to locations you choose.\n" +
                            "• Contact: Fourleaftime@gmail.com",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                ForgeActionButton(text = "Close", onClick = { showPrivacyPolicyDialog = false })
            }
        )
    }
}

@Composable
private fun SettingsMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Surface(
            color = ForgeButtonSurface,
            border = BorderStroke(1.dp, ForgeButtonBorder),
            shape = CircleShape,
            modifier = Modifier.size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GymProfileCard(
    gymWithPlates: GymProfileWithPlates,
    canDelete: Boolean,
    onSelectDefault: () -> Unit,
    onEditEquipment: () -> Unit,
    onRequestDelete: () -> Unit
) {
    val profile = gymWithPlates.profile
    var showPlates by remember { mutableStateOf(profile.isDefault) }
    val equipmentCount = remember(profile.equipmentItemsCsv, profile.presetType) {
        val saved = profile.equipmentItemsCsv
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()
        if (saved.isNotEmpty()) saved.size else EquipmentCatalog.defaultIdsForPreset(profile.presetType).size
    }

    Card(
        onClick = {
            if (!profile.isDefault) onSelectDefault()
            else showPlates = !showPlates
        },
        colors = CardDefaults.cardColors(
            containerColor = if (profile.isDefault) ForgeSelectedCardBackground else ForgeCardBackground
        ),
        border = BorderStroke(
            width = if (profile.isDefault) 1.5.dp else 1.dp,
            color = if (profile.isDefault) ForgePrimaryAccent else ForgeBorderSubtle
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = profile.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${formatWeight(profile.availableBarbellWeight)} ${profile.unit.symbol} bar · ${formatWeight(profile.minWeightIncrement)} ${profile.unit.symbol} step · $equipmentCount items",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (profile.isDefault) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(ForgePrimaryAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Active",
                                tint = ForgeObsidian,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                    if (canDelete) {
                        ForgeIconActionButton(
                            onClick = onRequestDelete,
                            icon = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete ${profile.name}",
                            size = 34.dp,
                            iconSize = 17.dp,
                            tint = MaterialTheme.colorScheme.error,
                            borderColor = ForgeButtonBorderDanger
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onEditEquipment,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = ForgeButtonSurface),
                border = BorderStroke(1.dp, ForgeButtonBorder),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.FitnessCenter,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Edit Equipment ($equipmentCount)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            }

            AnimatedVisibility(visible = showPlates && gymWithPlates.plates.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    gymWithPlates.plates
                        .sortedByDescending { it.plateWeight }
                        .forEach { plate ->
                            Surface(
                                color = ForgeSurfaceHigh,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${formatWeight(plate.plateWeight)}×${plate.count}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LibraryExerciseRow(item: ExerciseWithMuscles) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        onClick = { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExerciseThumbnail(
                    exercise = item.exercise,
                    size = 46.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.exercise.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.exercise.equipmentType.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ExerciseHowToCard(exercise = item.exercise)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        item.muscleMaps.sortedByDescending { it.volumeCredit }.forEach { map ->
                            val muscleName = MuscleGroup.fromKey(map.muscleGroup)?.displayName ?: map.muscleGroup
                            val isPrimary = map.volumeCredit >= 1.0
                            Surface(
                                color = if (isPrimary) ForgeAmber.copy(alpha = 0.16f) else ForgeSurfaceHigh,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "$muscleName ${map.volumeCredit}x",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isPrimary) ForgeAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
