package com.fourleaftime.forgeevolution.ui.components

import android.content.Intent
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.core.net.toUri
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.fourleaftime.forgeevolution.data.coach.AttachedPhysiquePhoto
import com.fourleaftime.forgeevolution.data.coach.CloudConnectionTestResult
import com.fourleaftime.forgeevolution.data.coach.CoachConversationTurn
import com.fourleaftime.forgeevolution.data.coach.ForgeCoachService
import com.fourleaftime.forgeevolution.data.coach.NanoAvailability
import com.fourleaftime.forgeevolution.data.coach.OnDeviceGeminiNanoCoach
import com.fourleaftime.forgeevolution.data.coach.PhysiquePhotoHelper
import com.fourleaftime.forgeevolution.shared.data.local.CoachMessageEntity
import com.fourleaftime.forgeevolution.shared.data.local.UserProfileEntity
import com.fourleaftime.forgeevolution.shared.domain.engine.CoachActionType
import com.fourleaftime.forgeevolution.shared.domain.engine.CoachContextSnapshot
import com.fourleaftime.forgeevolution.shared.domain.engine.CoachGreeting
import com.fourleaftime.forgeevolution.shared.domain.engine.CoachPlanChange
import com.fourleaftime.forgeevolution.shared.domain.engine.CoachSuggestedAction
import com.fourleaftime.forgeevolution.shared.domain.engine.ForgeCoachEngine
import com.fourleaftime.forgeevolution.shared.model.CloudAiProvider
import com.fourleaftime.forgeevolution.shared.model.CoachEngineMode
import com.fourleaftime.forgeevolution.shared.model.CoachHistoryClearRange
import com.fourleaftime.forgeevolution.shared.model.TrainingArchetype
import com.fourleaftime.forgeevolution.shared.model.WeightUnit
import com.fourleaftime.forgeevolution.ui.theme.ForgeAmber
import com.fourleaftime.forgeevolution.ui.theme.ForgeAmberContainer
import com.fourleaftime.forgeevolution.ui.theme.ForgeBorderSubtle
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorder
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorderAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorderDanger
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonSurface
import com.fourleaftime.forgeevolution.ui.theme.ForgeCardBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeEmerald
import com.fourleaftime.forgeevolution.ui.theme.ForgeEvolutionTheme
import com.fourleaftime.forgeevolution.ui.theme.ForgeIconTileBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeIconTintActive
import com.fourleaftime.forgeevolution.ui.theme.ForgeObsidian
import com.fourleaftime.forgeevolution.ui.theme.ForgePrimaryAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeSelectedCardBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgeTextPrimary
import com.fourleaftime.forgeevolution.ui.theme.ForgeTextSecondary
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

data class CoachIntroResult(
    val displayName: String,
    val birthYear: Int,
    val heightCm: Float,
    val bodyWeightKg: Float,
    val goalWeightKg: Float?,
    val preferredUnit: WeightUnit,
    val archetype: TrainingArchetype,
    val coachEngineMode: CoachEngineMode,
    val cloudProvider: CloudAiProvider,
    val cloudApiKey: String
)

private data class CoachChatBubble(
    val id: Long,
    val isUser: Boolean,
    val text: String,
    val badge: String? = null,
    val timestampLabel: String? = null,
    val actions: List<CoachSuggestedAction> = emptyList(),
    val photoBitmaps: List<Bitmap> = emptyList(),
    val proposedPlanChanges: List<CoachPlanChange> = emptyList()
)

// =========================================================================
// 1. FIRST-LAUNCH / RE-OPENABLE CONVERSATIONAL COACH INTRO
// =========================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CoachIntroScreen(
    initialProfile: UserProfileEntity?,
    initialCloudProvider: CloudAiProvider,
    initialCloudApiKey: String,
    onSkip: () -> Unit,
    onFinishToDashboard: (CoachIntroResult) -> Unit,
    onFinishToProgramBuilder: (CoachIntroResult) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentYear = remember { LocalDate.now().year }
    var step by remember { mutableIntStateOf(0) } // 0 = Aspiration, 1 = Stats & Goal Weight, 2 = AI Engine Choice

    var displayName by remember {
        mutableStateOf(
            initialProfile?.displayName
                ?.takeUnless { it.equals("Forge Athlete", ignoreCase = true) }
                ?: ""
        )
    }
    var selectedArchetype by remember {
        mutableStateOf(initialProfile?.trainingArchetype ?: TrainingArchetype.BODYBUILDER)
    }
    var preferredUnit by remember {
        mutableStateOf(initialProfile?.preferredUnit ?: WeightUnit.LB)
    }
    var ageYears by remember {
        mutableIntStateOf((currentYear - (initialProfile?.birthYear ?: (currentYear - 28))).coerceIn(14, 85))
    }
    var heightCm by remember {
        mutableFloatStateOf((initialProfile?.heightCm ?: 178f).coerceIn(135f, 220f))
    }
    var currentWeightKg by remember {
        mutableFloatStateOf((initialProfile?.bodyWeightKg ?: 81.6f).coerceIn(38f, 220f))
    }
    var hasGoalWeight by remember {
        mutableStateOf(true)
    }
    var goalWeightKg by remember {
        mutableFloatStateOf((initialProfile?.goalWeightKg ?: (currentWeightKg - 4.5f)).coerceIn(38f, 220f))
    }
    var selectedEngine by remember {
        mutableStateOf(initialProfile?.coachEngineMode ?: CoachEngineMode.OFFLINE_SMART)
    }
    var selectedProvider by remember { mutableStateOf(initialCloudProvider) }
    var cloudApiKey by remember { mutableStateOf(initialCloudApiKey) }

    fun buildResult() = CoachIntroResult(
        displayName = displayName.trim().ifBlank { "Forge Athlete" },
        birthYear = (currentYear - ageYears).coerceIn(1930, currentYear - 12),
        heightCm = heightCm,
        bodyWeightKg = currentWeightKg,
        goalWeightKg = if (hasGoalWeight) goalWeightKg else null,
        preferredUnit = preferredUnit,
        archetype = selectedArchetype,
        coachEngineMode = selectedEngine,
        cloudProvider = selectedProvider,
        cloudApiKey = cloudApiKey.trim()
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = ForgeObsidian,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CoachAvatarBadge(size = 36.dp)
                        Column {
                            Text(
                                text = "FORGE COACH",
                                style = MaterialTheme.typography.labelSmall,
                                color = ForgePrimaryAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (step) {
                                    0 -> "Step 1 of 3 · Your Aspiration"
                                    1 -> "Step 2 of 3 · Stats & Goal Weight"
                                    else -> "Step 3 of 3 · AI Coach Engine"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = ForgeTextPrimary
                            )
                        }
                    }
                    ForgeActionButton(
                        text = "Skip",
                        onClick = onSkip,
                        contentColor = ForgeTextSecondary,
                        horizontalPadding = 12.dp,
                        verticalPadding = 6.dp
                    )
                }

                // 3-step progress bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    repeat(3) { idx ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(
                                    if (idx <= step) ForgePrimaryAccent else ForgeBorderSubtle
                                )
                        )
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = ForgeCardBackground,
                border = BorderStroke(1.dp, ForgeBorderSubtle)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (step < 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (step > 0) {
                                OutlinedButton(
                                    onClick = { step -= 1 },
                                    modifier = Modifier.height(50.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = ForgeButtonSurface),
                                    border = BorderStroke(1.dp, ForgeButtonBorder)
                                ) {
                                    Text("Back", fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Button(
                                onClick = { step += 1 },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ForgePrimaryAccent)
                            ) {
                                Text(
                                    text = if (step == 0) "Next: Stats & Goal Weight" else "Next: Choose Coach Engine",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        Button(
                            onClick = { onFinishToProgramBuilder(buildResult()) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ForgePrimaryAccent)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Save & Build My ${selectedArchetype.shortLabel} Program", fontWeight = FontWeight.Bold)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { step = 1 },
                                modifier = Modifier.height(46.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = ForgeButtonSurface),
                                border = BorderStroke(1.dp, ForgeButtonBorder)
                            ) {
                                Text("Back", fontWeight = FontWeight.SemiBold)
                            }
                            OutlinedButton(
                                onClick = { onFinishToDashboard(buildResult()) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = ForgeButtonSurface),
                                border = BorderStroke(1.dp, ForgeButtonBorder)
                            ) {
                                Text("Save & Go to Dashboard", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (step) {
                0 -> {
                    CoachSpeechCard(
                        message = "Hey! I'm your Forge Coach. Before we build your workouts, how do you want to train? Your aspiration automatically tunes your rep ranges, rest times, and muscle priorities."
                    )

                    TrainingArchetype.entries.forEach { archetype ->
                        val selected = selectedArchetype == archetype
                        Surface(
                            onClick = { selectedArchetype = archetype },
                            color = if (selected) ForgeSelectedCardBackground else ForgeCardBackground,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) ForgePrimaryAccent else ForgeButtonBorder
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = archetype.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) ForgeIconTintActive else ForgeTextPrimary
                                    )
                                    if (selected) {
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(ForgePrimaryAccent),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Selected",
                                                tint = ForgeObsidian,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = archetype.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForgeTextSecondary
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    archetype.emphasizedMuscles.take(5).forEach { muscle ->
                                        Surface(
                                            color = ForgeIconTileBackground,
                                            border = BorderStroke(
                                                1.dp,
                                                if (selected) ForgeButtonBorderAccent else ForgeBorderSubtle
                                            ),
                                            shape = CircleShape
                                        ) {
                                            Text(
                                                text = muscle.displayName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (selected) ForgeIconTintActive else ForgeTextSecondary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    CoachSpeechCard(
                        message = "Awesome — we'll train like a ${selectedArchetype.displayName}! Share your quick stats and goal weight so I can personalize your pace and weekly volume."
                    )

                    Card(
                        colors = CardDefaults.cardColors(containerColor = ForgeCardBackground),
                        border = BorderStroke(1.dp, ForgeBorderSubtle),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            OutlinedTextField(
                                value = displayName,
                                onValueChange = { displayName = it },
                                label = { Text("First name (optional)") },
                                placeholder = { Text("So Coach can greet you") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Unit selector
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Preferred Units",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ForgeActionButton(
                                        text = "lb / ft",
                                        onClick = { preferredUnit = WeightUnit.LB },
                                        contentColor = if (preferredUnit == WeightUnit.LB) ForgeAmber else ForgeTextSecondary,
                                        borderColor = if (preferredUnit == WeightUnit.LB) ForgeButtonBorderAccent else ForgeButtonBorder,
                                        containerColor = if (preferredUnit == WeightUnit.LB) ForgeAmberContainer else ForgeButtonSurface
                                    )
                                    ForgeActionButton(
                                        text = "kg / cm",
                                        onClick = { preferredUnit = WeightUnit.KG },
                                        contentColor = if (preferredUnit == WeightUnit.KG) ForgeAmber else ForgeTextSecondary,
                                        borderColor = if (preferredUnit == WeightUnit.KG) ForgeButtonBorderAccent else ForgeButtonBorder,
                                        containerColor = if (preferredUnit == WeightUnit.KG) ForgeAmberContainer else ForgeButtonSurface
                                    )
                                }
                            }

                            HorizontalDivider(color = ForgeBorderSubtle)

                            // Age stepper
                            CoachStatStepperRow(
                                label = "Age",
                                valueLabel = "$ageYears yrs",
                                onDecrease = { ageYears = (ageYears - 1).coerceAtLeast(14) },
                                onIncrease = { ageYears = (ageYears + 1).coerceAtMost(85) }
                            )

                            // Height stepper
                            val heightDisplay = if (preferredUnit == WeightUnit.LB) {
                                val totalInches = (heightCm / 2.54f).roundToInt()
                                "${totalInches / 12}' ${totalInches % 12}\""
                            } else {
                                "${heightCm.roundToInt()} cm"
                            }
                            CoachStatStepperRow(
                                label = "Height",
                                valueLabel = heightDisplay,
                                onDecrease = {
                                    val delta = if (preferredUnit == WeightUnit.LB) 2.54f else 1f
                                    heightCm = (heightCm - delta).coerceAtLeast(135f)
                                },
                                onIncrease = {
                                    val delta = if (preferredUnit == WeightUnit.LB) 2.54f else 1f
                                    heightCm = (heightCm + delta).coerceAtMost(220f)
                                }
                            )

                            HorizontalDivider(color = ForgeBorderSubtle)

                            // Current Weight stepper
                            val weightStepKg = if (preferredUnit == WeightUnit.LB) 2.26796f else 1f // 5 lb or 1 kg
                            val currentWeightDisplay = if (preferredUnit == WeightUnit.LB) {
                                "${(currentWeightKg * 2.20462f).roundToInt()} lb"
                            } else {
                                "${currentWeightKg.roundToInt()} kg"
                            }
                            CoachStatStepperRow(
                                label = "Current Weight",
                                valueLabel = currentWeightDisplay,
                                onDecrease = { currentWeightKg = (currentWeightKg - weightStepKg).coerceAtLeast(38f) },
                                onIncrease = { currentWeightKg = (currentWeightKg + weightStepKg).coerceAtMost(220f) }
                            )

                            // Goal Weight stepper + toggle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Goal Weight",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (hasGoalWeight) "Tracks cut / recomp / bulk pace" else "Optional — tap to set a target",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ForgeTextSecondary
                                    )
                                }
                                ForgeActionButton(
                                    text = if (hasGoalWeight) "Target On" else "Set Goal",
                                    onClick = { hasGoalWeight = !hasGoalWeight },
                                    contentColor = if (hasGoalWeight) ForgeAmber else ForgeTextSecondary,
                                    borderColor = if (hasGoalWeight) ForgeButtonBorderAccent else ForgeButtonBorder,
                                    containerColor = if (hasGoalWeight) ForgeAmberContainer else ForgeButtonSurface,
                                    horizontalPadding = 10.dp,
                                    verticalPadding = 5.dp
                                )
                            }

                            if (hasGoalWeight) {
                                val goalDisplayNum = if (preferredUnit == WeightUnit.LB) {
                                    (goalWeightKg * 2.20462f).roundToInt()
                                } else {
                                    goalWeightKg.roundToInt()
                                }
                                val currentDisplayNum = if (preferredUnit == WeightUnit.LB) {
                                    (currentWeightKg * 2.20462f).roundToInt()
                                } else {
                                    currentWeightKg.roundToInt()
                                }
                                val delta = goalDisplayNum - currentDisplayNum
                                val paceLabel = when {
                                    abs(delta) <= 2 -> "Maintain / Body Recomposition"
                                    delta < 0 -> "Cut ${abs(delta)} ${preferredUnit.symbol} · preserve muscle"
                                    else -> "Lean Bulk +$delta ${preferredUnit.symbol}"
                                }

                                CoachStatStepperRow(
                                    label = "Target Weight",
                                    valueLabel = "$goalDisplayNum ${preferredUnit.symbol}",
                                    onDecrease = { goalWeightKg = (goalWeightKg - weightStepKg).coerceAtLeast(38f) },
                                    onIncrease = { goalWeightKg = (goalWeightKg + weightStepKg).coerceAtMost(220f) }
                                )

                                Surface(
                                    color = ForgeAmberContainer,
                                    border = BorderStroke(1.dp, ForgeButtonBorderAccent),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Coach Direction: $paceLabel",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ForgeIconTintActive,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    CoachSpeechCard(
                        message = "Choose how you want your AI Coach powered. Compare the pros & cons below — you can switch engines anytime in Settings."
                    )

                    CoachEngineMode.entries.forEach { mode ->
                        CoachEngineOptionCard(
                            mode = mode,
                            selected = selectedEngine == mode,
                            cloudProvider = selectedProvider,
                            onCloudProviderChange = { selectedProvider = it },
                            cloudApiKey = cloudApiKey,
                            onCloudApiKeyChange = { raw ->
                                cloudApiKey = raw
                                CloudAiProvider.detectFromApiKey(raw)?.let { detected ->
                                    selectedProvider = detected
                                }
                            },
                            onSelect = { selectedEngine = mode }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun CoachStatStepperRow(
    label: String,
    valueLabel: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ForgeIconActionButton(
                onClick = onDecrease,
                icon = Icons.Rounded.Remove,
                contentDescription = "Decrease $label",
                size = 34.dp,
                iconSize = 18.dp
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ForgeAmber
            )
            ForgeIconActionButton(
                onClick = onIncrease,
                icon = Icons.Rounded.Add,
                contentDescription = "Increase $label",
                size = 34.dp,
                iconSize = 18.dp
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CoachEngineOptionCard(
    mode: CoachEngineMode,
    selected: Boolean,
    cloudProvider: CloudAiProvider,
    onCloudProviderChange: (CloudAiProvider) -> Unit,
    cloudApiKey: String,
    onCloudApiKeyChange: (String) -> Unit,
    onSelect: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showKeyPlaintext by remember { mutableStateOf(false) }
    var isTestingConnection by remember { mutableStateOf(false) }
    var testResult by remember(cloudApiKey, cloudProvider) {
        mutableStateOf<CloudConnectionTestResult?>(null)
    }
    var nanoStatus by remember { mutableStateOf<NanoAvailability?>(null) }
    var isCheckingNano by remember { mutableStateOf(false) }
    var nanoTestMessage by remember { mutableStateOf<String?>(null) }
    var isTestingNano by remember { mutableStateOf(false) }

    LaunchedEffect(selected, mode) {
        if (selected && mode == CoachEngineMode.ON_DEVICE_NANO && nanoStatus == null) {
            isCheckingNano = true
            nanoStatus = OnDeviceGeminiNanoCoach.checkAvailability()
            isCheckingNano = false
        }
    }
    Surface(
        onClick = onSelect,
        color = if (selected) ForgeSelectedCardBackground else ForgeCardBackground,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) ForgePrimaryAccent else ForgeButtonBorder
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = mode.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) ForgeIconTintActive else ForgeTextPrimary
                    )
                    if (mode.isRecommended) {
                        Surface(
                            color = ForgeAmberContainer,
                            border = BorderStroke(1.dp, ForgeButtonBorderAccent),
                            shape = CircleShape
                        ) {
                            Text(
                                text = "Recommended",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = ForgeAmber,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(ForgePrimaryAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = ForgeObsidian,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            Text(
                text = mode.tagline,
                style = MaterialTheme.typography.bodySmall,
                color = ForgeTextSecondary
            )

            // Pros
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "PROS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = ForgeEmerald
                )
                mode.pros.forEach { pro ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = ForgeEmerald,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(14.dp)
                        )
                        Text(
                            text = pro,
                            style = MaterialTheme.typography.bodySmall,
                            color = ForgeTextPrimary
                        )
                    }
                }
            }

            // Cons
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "CONS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = ForgeTextSecondary
                )
                mode.cons.forEach { con ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = ForgeTextSecondary,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(14.dp)
                        )
                        Text(
                            text = con,
                            style = MaterialTheme.typography.bodySmall,
                            color = ForgeTextSecondary
                        )
                    }
                }
            }

            // Live On-Device Gemini Nano Status + Download + Test controls
            if (selected && mode == CoachEngineMode.ON_DEVICE_NANO) {
                HorizontalDivider(color = ForgeBorderSubtle)
                Text(
                    text = "ON-DEVICE MODEL STATUS (ML KIT AICORE)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = ForgePrimaryAccent
                )
                val currentNano = nanoStatus
                val (statusLabel, statusColor) = when {
                    isCheckingNano -> "Checking Gemini Nano availability on this device…" to ForgeTextSecondary
                    currentNano is NanoAvailability.Available -> "✓ Gemini Nano is downloaded & ready on this device" to ForgeEmerald
                    currentNano is NanoAvailability.Downloadable -> "↓ Supported on this device — ready to download Gemini Nano" to ForgeAmber
                    currentNano is NanoAvailability.Downloading -> {
                        val mb = currentNano.bytesDownloaded / (1024.0 * 1024.0)
                        val prog = if (currentNano.bytesDownloaded > 0L) " (${"%.1f".format(mb)} MB)" else ""
                        "Downloading Gemini Nano on-device$prog…" to ForgeAmber
                    }
                    currentNano is NanoAvailability.Unavailable -> "✗ ${currentNano.detail}" to MaterialTheme.colorScheme.error
                    else -> "Tap Check Status to verify Gemini Nano on this phone." to ForgeTextSecondary
                }
                Surface(
                    color = statusColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.50f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (currentNano) {
                        is NanoAvailability.Available -> {
                            ForgeActionButton(
                                text = if (isTestingNano) "Testing Nano…" else "Test On-Device AI",
                                onClick = {
                                    if (!isTestingNano) {
                                        isTestingNano = true
                                        nanoTestMessage = null
                                        scope.launch {
                                            val res = OnDeviceGeminiNanoCoach.testOnDevicePing()
                                            nanoTestMessage = res.fold(
                                                onSuccess = { "✓ $it" },
                                                onFailure = { "✗ ${it.message ?: "Test failed"}" }
                                            )
                                            isTestingNano = false
                                        }
                                    }
                                },
                                enabled = !isTestingNano,
                                contentColor = ForgeAmber,
                                borderColor = ForgeButtonBorderAccent,
                                containerColor = ForgeAmberContainer,
                                horizontalPadding = 12.dp,
                                verticalPadding = 8.dp
                            )
                        }

                        is NanoAvailability.Downloadable -> {
                            ForgeActionButton(
                                text = "Download Gemini Nano",
                                onClick = {
                                    scope.launch {
                                        nanoStatus = NanoAvailability.Downloading(0L)
                                        nanoStatus = OnDeviceGeminiNanoCoach.downloadModel { updated ->
                                            nanoStatus = updated
                                        }
                                    }
                                },
                                contentColor = ForgeAmber,
                                borderColor = ForgeButtonBorderAccent,
                                containerColor = ForgeAmberContainer,
                                horizontalPadding = 12.dp,
                                verticalPadding = 8.dp
                            )
                        }

                        is NanoAvailability.Downloading -> {
                            // Download in progress
                        }

                        else -> {
                            ForgeActionButton(
                                text = if (isCheckingNano) "Checking…" else "Recheck Device Status",
                                onClick = {
                                    if (!isCheckingNano) {
                                        isCheckingNano = true
                                        scope.launch {
                                            nanoStatus = OnDeviceGeminiNanoCoach.checkAvailability()
                                            isCheckingNano = false
                                        }
                                    }
                                },
                                enabled = !isCheckingNano,
                                horizontalPadding = 12.dp,
                                verticalPadding = 8.dp
                            )
                        }
                    }
                }

                nanoTestMessage?.let { msg ->
                    val ok = msg.startsWith("✓")
                    val c = if (ok) ForgeEmerald else MaterialTheme.colorScheme.error
                    Surface(
                        color = c.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, c.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = c,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // In-App Cloud AI Provider + API Key + Live Test Connection
            if (selected && mode == CoachEngineMode.CLOUD_GEMINI) {
                HorizontalDivider(color = ForgeBorderSubtle)
                Text(
                    text = "AI PROVIDER (RUNS INSIDE FORGE)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = ForgePrimaryAccent
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CloudAiProvider.entries.forEach { provider ->
                        val active = cloudProvider == provider
                        ForgeActionButton(
                            text = provider.shortName,
                            onClick = { onCloudProviderChange(provider) },
                            contentColor = if (active) ForgeAmber else ForgeTextSecondary,
                            borderColor = if (active) ForgeButtonBorderAccent else ForgeButtonBorder,
                            containerColor = if (active) ForgeAmberContainer else ForgeButtonSurface,
                            shape = CircleShape,
                            horizontalPadding = 11.dp,
                            verticalPadding = 5.dp
                        )
                    }
                }

                OutlinedTextField(
                    value = cloudApiKey,
                    onValueChange = onCloudApiKeyChange,
                    label = { Text("${cloudProvider.displayName} API Key") },
                    placeholder = { Text(cloudProvider.keyHint) },
                    singleLine = true,
                    visualTransformation = if (showKeyPlaintext) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        ForgeActionButton(
                            text = if (showKeyPlaintext) "Hide" else "Show",
                            onClick = { showKeyPlaintext = !showKeyPlaintext },
                            contentColor = ForgeTextSecondary,
                            horizontalPadding = 8.dp,
                            verticalPadding = 4.dp,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ForgeActionButton(
                        text = if (isTestingConnection) "Testing…" else "Test Connection",
                        onClick = {
                            if (!isTestingConnection) {
                                isTestingConnection = true
                                testResult = null
                                scope.launch {
                                    val result = ForgeCoachService.testCloudConnection(
                                        selectedProvider = cloudProvider,
                                        rawApiKey = cloudApiKey
                                    )
                                    onCloudProviderChange(result.providerUsed)
                                    testResult = result
                                    isTestingConnection = false
                                }
                            }
                        },
                        enabled = cloudApiKey.isNotBlank() && !isTestingConnection,
                        contentColor = ForgeAmber,
                        borderColor = ForgeButtonBorderAccent,
                        containerColor = ForgeAmberContainer,
                        horizontalPadding = 12.dp,
                        verticalPadding = 8.dp
                    )
                    ForgeActionButton(
                        text = cloudProvider.keyPortalLabel,
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, cloudProvider.keyPortalUrl.toUri())
                                )
                            }
                        },
                        trailingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentColor = ForgeTextPrimary,
                        horizontalPadding = 11.dp,
                        verticalPadding = 8.dp
                    )
                }

                testResult?.let { res ->
                    val statusColor = if (res.success) ForgeEmerald else MaterialTheme.colorScheme.error
                    Surface(
                        color = statusColor.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (res.success) "✓ ${res.message}" else "✗ ${res.message}",
                            style = MaterialTheme.typography.labelMedium,
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }

                Text(
                    text = "Tip: Paste a Gemini (AQ… or AIza…), OpenAI (sk-…), or Claude (sk-ant-…) key and tap Test Connection to verify right away.",
                    style = MaterialTheme.typography.labelSmall,
                    color = ForgeTextSecondary
                )
            }
        }
    }
}

@Composable
private fun CoachSpeechCard(message: String) {
    Surface(
        color = ForgeCardBackground,
        border = BorderStroke(1.dp, ForgeButtonBorderAccent),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            CoachAvatarBadge(size = 34.dp)
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = ForgeTextPrimary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun CoachAvatarBadge(size: androidx.compose.ui.unit.Dp = 36.dp) {
    Surface(
        color = ForgeAmberContainer,
        border = BorderStroke(1.25.dp, ForgePrimaryAccent),
        shape = CircleShape,
        modifier = Modifier.size(size)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.Psychology,
                contentDescription = "Forge Coach",
                tint = ForgePrimaryAccent,
                modifier = Modifier.size(size * 0.56f)
            )
        }
    }
}

// =========================================================================
// 2. DISMISSIBLE DASHBOARD COACH GREETING CARD
// =========================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardCoachGreetingCard(
    greeting: CoachGreeting,
    onAction: (CoachSuggestedAction) -> Unit,
    onOpenEnginePicker: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = ForgeCardBackground,
        border = BorderStroke(1.dp, ForgeButtonBorderAccent.copy(alpha = 0.65f)),
        shape = ForgePanelShape
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Clean single-line Coach header (no competing nested pills)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CoachAvatarBadge(size = 36.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = greeting.headline,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ForgeTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val metaLine = listOfNotNull(
                            greeting.archetype.displayName,
                            greeting.goalWeightSummary
                        ).joinToString(" · ")
                        Text(
                            text = metaLine,
                            style = MaterialTheme.typography.labelSmall,
                            color = ForgeTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                ForgeIconActionButton(
                    onClick = onDismiss,
                    icon = Icons.Rounded.Close,
                    contentDescription = "Dismiss greeting",
                    size = 30.dp,
                    iconSize = 15.dp,
                    tint = ForgeTextSecondary,
                    shape = CircleShape
                )
            }

            Text(
                text = greeting.subheadline,
                style = MaterialTheme.typography.bodySmall,
                color = ForgeTextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Keep to at most 2 calm, clear buttons so the card stays uncluttered
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                greeting.quickActions.take(2).forEachIndexed { idx, action ->
                    val isPrimary = idx == 0
                    ForgeActionButton(
                        text = action.label,
                        onClick = { onAction(action) },
                        leadingIcon = if (action.type == CoachActionType.OPEN_COACH_CHAT) Icons.Rounded.AutoAwesome else null,
                        contentColor = if (isPrimary) ForgeAmber else ForgeTextPrimary,
                        iconTint = if (isPrimary) ForgeAmber else ForgeTextPrimary,
                        borderColor = if (isPrimary) ForgeButtonBorderAccent else ForgeButtonBorder,
                        containerColor = if (isPrimary) ForgeAmberContainer else ForgeButtonSurface,
                        shape = RoundedCornerShape(10.dp),
                        horizontalPadding = 12.dp,
                        verticalPadding = 7.dp
                    )
                }
            }
        }
    }
}

// =========================================================================
// 3. INTERACTIVE FORGE COACH CHAT DIALOG
// =========================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ForgeCoachChatDialog(
    snapshot: CoachContextSnapshot,
    engineMode: CoachEngineMode,
    cloudProvider: CloudAiProvider,
    cloudApiKey: String,
    persistedMessages: List<CoachMessageEntity> = emptyList(),
    onSaveMessage: (isUser: Boolean, text: String, engineBadge: String?) -> Unit = { _, _, _ -> },
    onClearHistory: (CoachHistoryClearRange, (Int) -> Unit) -> Unit = { _, cb -> cb(0) },
    onApplyPlanChanges: (List<CoachPlanChange>, (List<String>) -> Unit) -> Unit = { _, cb -> cb(emptyList()) },
    onAction: (CoachSuggestedAction) -> Unit,
    onOpenEnginePicker: () -> Unit,
    onOpenIntro: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val greeting = remember(snapshot) { ForgeCoachEngine.buildGreeting(snapshot) }
    val activeBadge = if (engineMode == CoachEngineMode.CLOUD_GEMINI) {
        "Cloud AI · ${cloudProvider.shortName}"
    } else {
        engineMode.shortBadge
    }

    // In-session ephemeral caches (action chips, plan-change proposals & temporary photo previews)
    val sessionActionsByMessageKey = remember { mutableMapOf<String, List<CoachSuggestedAction>>() }
    val sessionPhotosByMessageKey = remember { mutableMapOf<String, List<Bitmap>>() }
    val sessionPlanChangesByMessageKey = remember { mutableMapOf<String, List<CoachPlanChange>>() }
    var appliedBubbleIds by remember { mutableStateOf<Set<Long>>(emptySet()) }

    val displayBubbles = remember(persistedMessages, greeting, activeBadge) {
        if (persistedMessages.isEmpty()) {
            listOf(
                CoachChatBubble(
                    id = -1L,
                    isUser = false,
                    text = "${greeting.headline}! ${greeting.subheadline}",
                    badge = activeBadge,
                    actions = greeting.quickActions.filter { it.type != CoachActionType.OPEN_COACH_CHAT }
                )
            )
        } else {
            persistedMessages.map { entity ->
                val lookupKey = "${entity.isUser}:${entity.text}"
                CoachChatBubble(
                    id = entity.id,
                    isUser = entity.isUser,
                    text = entity.text,
                    badge = entity.engineBadge,
                    timestampLabel = formatCoachTimestamp(entity.timestampEpoch),
                    actions = if (!entity.isUser) sessionActionsByMessageKey[lookupKey].orEmpty() else emptyList(),
                    photoBitmaps = if (entity.isUser) sessionPhotosByMessageKey[lookupKey].orEmpty() else emptyList(),
                    proposedPlanChanges = if (!entity.isUser) sessionPlanChangesByMessageKey[lookupKey].orEmpty() else emptyList()
                )
            }
        }
    }

    var inputText by remember { mutableStateOf("") }
    var attachedPhotos by remember { mutableStateOf<List<AttachedPhysiquePhoto>>(emptyList()) }
    var isThinking by remember { mutableStateOf(false) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 3)
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                val loaded = uris.take(3).mapIndexedNotNull { idx, uri ->
                    val label = PhysiquePhotoHelper.defaultPoseLabels.getOrElse(idx) { "Photo ${idx + 1}" }
                    PhysiquePhotoHelper.loadFromUri(context, uri, label)
                }
                if (loaded.isNotEmpty()) {
                    attachedPhotos = (attachedPhotos + loaded).takeLast(3)
                }
            }
        }
    }

    LaunchedEffect(displayBubbles.size, isThinking) {
        if (displayBubbles.isNotEmpty()) {
            listState.animateScrollToItem(displayBubbles.lastIndex)
        }
    }

    fun sendPrompt(prompt: String) {
        val photosToSend = attachedPhotos
        val clean = prompt.trim().ifEmpty {
            if (photosToSend.isNotEmpty()) {
                "Analyze my physique photos for any lagging muscles and suggest how to personalize my training."
            } else {
                ""
            }
        }
        if (clean.isEmpty() || isThinking) return
        inputText = ""
        attachedPhotos = emptyList()

        // Feed persisted prior conversation turns so the AI truly remembers across reopens
        val priorHistory = persistedMessages.takeLast(12).map {
            CoachConversationTurn(isUser = it.isUser, text = it.text)
        }
        if (photosToSend.isNotEmpty()) {
            sessionPhotosByMessageKey["true:$clean"] = photosToSend.map { it.bitmap }
        }
        onSaveMessage(true, clean, null)

        isThinking = true
        scope.launch {
            val reply = ForgeCoachService.askCoach(
                context = context,
                prompt = clean,
                history = priorHistory,
                snapshot = snapshot,
                mode = engineMode,
                cloudProvider = cloudProvider,
                rawCloudApiKey = cloudApiKey,
                attachedPhotos = photosToSend
            )
            if (reply.suggestedActions.isNotEmpty()) {
                sessionActionsByMessageKey["false:${reply.message}"] = reply.suggestedActions
            }
            if (reply.proposedPlanChanges.isNotEmpty()) {
                sessionPlanChangesByMessageKey["false:${reply.message}"] = reply.proposedPlanChanges
            }
            onSaveMessage(false, reply.message, reply.engineBadge)
            isThinking = false
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 12.dp, vertical = 12.dp)
                .heightIn(min = 380.dp, max = 640.dp),
            color = ForgeObsidian,
            border = BorderStroke(1.dp, ForgeButtonBorder),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ForgeCardBackground)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CoachAvatarBadge(size = 36.dp)
                        Column {
                            Text(
                                text = "Forge Coach",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${greeting.archetype.shortLabel} · ${engineMode.shortBadge}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ForgePrimaryAccent
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ForgeIconActionButton(
                            onClick = { showClearHistoryDialog = true },
                            icon = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete conversation history",
                            enabled = persistedMessages.isNotEmpty() && !isThinking,
                            tint = if (persistedMessages.isNotEmpty()) MaterialTheme.colorScheme.error else ForgeTextSecondary,
                            borderColor = if (persistedMessages.isNotEmpty()) ForgeButtonBorderDanger else ForgeButtonBorder,
                            size = 34.dp,
                            iconSize = 17.dp,
                            shape = CircleShape
                        )
                        ForgeIconActionButton(
                            onClick = onOpenEnginePicker,
                            icon = Icons.Rounded.Tune,
                            contentDescription = "Choose AI Engine",
                            size = 34.dp,
                            iconSize = 17.dp,
                            shape = CircleShape
                        )
                        ForgeActionButton(
                            text = "Stats",
                            onClick = {
                                onDismiss()
                                onOpenIntro()
                            },
                            horizontalPadding = 9.dp,
                            verticalPadding = 6.dp,
                            shape = CircleShape
                        )
                        ForgeIconActionButton(
                            onClick = onDismiss,
                            icon = Icons.Rounded.Close,
                            contentDescription = "Close Coach",
                            size = 34.dp,
                            iconSize = 17.dp,
                            shape = CircleShape
                        )
                    }
                }

                HorizontalDivider(color = ForgeBorderSubtle)

                // Chat Messages
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(displayBubbles, key = { it.id }) { bubble ->
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = if (bubble.isUser) Alignment.End else Alignment.Start
                        ) {
                            Surface(
                                color = if (bubble.isUser) ForgeAmberContainer else ForgeCardBackground,
                                border = BorderStroke(
                                    1.dp,
                                    if (bubble.isUser) ForgeButtonBorderAccent else ForgeBorderSubtle
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(if (bubble.isUser) 0.85f else 0.94f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if ((!bubble.isUser && bubble.badge != null) || bubble.timestampLabel != null) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (!bubble.isUser && bubble.badge != null) {
                                                Text(
                                                    text = bubble.badge.uppercase(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ForgePrimaryAccent,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            } else {
                                                Spacer(modifier = Modifier.width(1.dp))
                                            }
                                            bubble.timestampLabel?.let { ts ->
                                                Text(
                                                    text = ts,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = ForgeTextSecondary.copy(alpha = 0.8f)
                                                )
                                            }
                                        }
                                    }
                                    if (bubble.photoBitmaps.isNotEmpty()) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            bubble.photoBitmaps.forEach { bmp ->
                                                Image(
                                                    bitmap = bmp.asImageBitmap(),
                                                    contentDescription = "Attached physique photo",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .size(64.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .border(1.dp, ForgeButtonBorder, RoundedCornerShape(10.dp))
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = bubble.text.replace("**", ""),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ForgeTextPrimary
                                    )
                                    if (bubble.proposedPlanChanges.isNotEmpty()) {
                                        val isApplied = bubble.id in appliedBubbleIds
                                        Surface(
                                            color = if (isApplied) ForgeEmerald.copy(alpha = 0.12f) else ForgeIconTileBackground,
                                            border = BorderStroke(
                                                1.dp,
                                                if (isApplied) ForgeEmerald.copy(alpha = 0.65f) else ForgeButtonBorderAccent
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(10.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = if (isApplied) "✓ PLAN UPDATED" else "PROPOSED PLAN UPDATE",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isApplied) ForgeEmerald else ForgePrimaryAccent
                                                )
                                                bubble.proposedPlanChanges.forEach { change ->
                                                    Row(
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        verticalAlignment = Alignment.Top
                                                    ) {
                                                        Icon(
                                                            imageVector = if (isApplied) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                                                            contentDescription = null,
                                                            tint = if (isApplied) ForgeEmerald else ForgePrimaryAccent,
                                                            modifier = Modifier
                                                                .padding(top = 2.dp)
                                                                .size(14.dp)
                                                        )
                                                        Text(
                                                            text = change.summary,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = ForgeTextPrimary
                                                        )
                                                    }
                                                }
                                                if (!isApplied) {
                                                    Button(
                                                        onClick = {
                                                            onApplyPlanChanges(bubble.proposedPlanChanges) { applied ->
                                                                if (applied.isNotEmpty()) {
                                                                    appliedBubbleIds = appliedBubbleIds + bubble.id
                                                                }
                                                            }
                                                        },
                                                        modifier = Modifier.fillMaxWidth(),
                                                        shape = RoundedCornerShape(10.dp),
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = ForgePrimaryAccent,
                                                            contentColor = ForgeObsidian
                                                        )
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Check,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = if (bubble.proposedPlanChanges.size == 1) {
                                                                "Apply to Program"
                                                            } else {
                                                                "Apply All (${bubble.proposedPlanChanges.size}) to Program"
                                                            },
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    if (bubble.actions.isNotEmpty()) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            bubble.actions.forEach { act ->
                                                ForgeActionButton(
                                                    text = act.label,
                                                    onClick = {
                                                        if (act.type == CoachActionType.OPEN_ENGINE_PICKER) {
                                                            onOpenEnginePicker()
                                                        } else {
                                                            onDismiss()
                                                            onAction(act)
                                                        }
                                                    },
                                                    contentColor = ForgeAmber,
                                                    borderColor = ForgeButtonBorderAccent,
                                                    horizontalPadding = 10.dp,
                                                    verticalPadding = 5.dp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (isThinking) {
                        item(key = "coach_thinking") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(4.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = ForgePrimaryAccent
                                )
                                Text(
                                    text = "Forge Coach is thinking…",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ForgeTextSecondary
                                )
                            }
                        }
                    }
                }

                // Quick Prompt Suggestions
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(ForgeCoachEngine.defaultPromptChips) { chip ->
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { sendPrompt(chip) },
                            color = ForgeButtonSurface,
                            border = BorderStroke(1.dp, ForgeButtonBorder),
                            shape = CircleShape
                        ) {
                            Text(
                                text = chip,
                                style = MaterialTheme.typography.labelSmall,
                                color = ForgeTextPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = ForgeBorderSubtle)

                // Attached physique photo preview strip (ephemeral)
                if (attachedPhotos.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ForgeCardBackground)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            attachedPhotos.forEach { photo ->
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(1.dp, ForgeButtonBorderAccent, RoundedCornerShape(10.dp))
                                ) {
                                    Image(
                                        bitmap = photo.bitmap.asImageBitmap(),
                                        contentDescription = photo.poseLabel,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Surface(
                                        onClick = { attachedPhotos = attachedPhotos.filterNot { it.id == photo.id } },
                                        color = Color.Black.copy(alpha = 0.72f),
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(2.dp)
                                            .size(18.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Remove",
                                                tint = Color.White,
                                                modifier = Modifier.size(11.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Text(
                            text = "${attachedPhotos.size} photo(s) attached · Private & never saved",
                            style = MaterialTheme.typography.labelSmall,
                            color = ForgeTextSecondary
                        )
                    }
                }

                // In-app Composer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ForgeCardBackground)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ForgeIconActionButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        icon = Icons.Rounded.AddPhotoAlternate,
                        contentDescription = "Upload physique photo",
                        enabled = !isThinking,
                        size = 44.dp,
                        iconSize = 20.dp,
                        tint = if (attachedPhotos.isNotEmpty()) ForgeAmber else ForgeTextPrimary,
                        borderColor = if (attachedPhotos.isNotEmpty()) ForgeButtonBorderAccent else ForgeButtonBorder
                    )
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                if (attachedPhotos.isNotEmpty()) "Add a note or tap Send…" else "Ask Coach or upload a photo…"
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    ForgeIconActionButton(
                        onClick = { sendPrompt(inputText) },
                        icon = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send",
                        enabled = (inputText.isNotBlank() || attachedPhotos.isNotEmpty()) && !isThinking,
                        size = 44.dp,
                        iconSize = 20.dp,
                        tint = ForgeAmber,
                        borderColor = ForgeButtonBorderAccent,
                        containerColor = ForgeAmberContainer
                    )
                }
            }
        }
    }

    if (showClearHistoryDialog) {
        ClearCoachHistoryDialog(
            messages = persistedMessages,
            onConfirmClear = { range ->
                showClearHistoryDialog = false
                if (range == CoachHistoryClearRange.ALL_TIME) {
                    sessionActionsByMessageKey.clear()
                    sessionPhotosByMessageKey.clear()
                    sessionPlanChangesByMessageKey.clear()
                    appliedBubbleIds = emptySet()
                }
                onClearHistory(range) { }
            },
            onDismiss = { showClearHistoryDialog = false }
        )
    }
}

/**
 * Browser-style time-range picker for clearing saved Forge Coach conversations
 * (Last hour, Last 24 hours, Last 7 days, Last 30 days, or All time).
 */
@Composable
fun ClearCoachHistoryDialog(
    messages: List<CoachMessageEntity>,
    onConfirmClear: (CoachHistoryClearRange) -> Unit,
    onDismiss: () -> Unit
) {
    val nowMs = remember(messages) { System.currentTimeMillis() }

    fun countInRange(range: CoachHistoryClearRange): Int {
        val window = range.windowMillis ?: return messages.size
        val cutoff = (nowMs - window).coerceAtLeast(0L)
        return messages.count { it.timestampEpoch >= cutoff }
    }

    val defaultRange = remember(messages) {
        if (countInRange(CoachHistoryClearRange.LAST_24_HOURS) > 0) {
            CoachHistoryClearRange.LAST_24_HOURS
        } else {
            CoachHistoryClearRange.ALL_TIME
        }
    }
    var selectedRange by remember(defaultRange) { mutableStateOf(defaultRange) }
    val selectedCount = countInRange(selectedRange)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Delete Coach History", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "Select a time range to clear from your device",
                    style = MaterialTheme.typography.bodySmall,
                    color = ForgeTextSecondary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CoachHistoryClearRange.entries.forEach { range ->
                    val selected = selectedRange == range
                    val count = countInRange(range)
                    Surface(
                        onClick = { selectedRange = range },
                        color = if (selected) ForgeSelectedCardBackground else ForgeCardBackground,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) ForgePrimaryAccent else ForgeButtonBorder
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = range.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) ForgeIconTintActive else ForgeTextPrimary
                                )
                                Text(
                                    text = range.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ForgeTextSecondary
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = if (selected) ForgeAmberContainer else ForgeIconTileBackground,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) ForgeButtonBorderAccent else ForgeBorderSubtle
                                ),
                                shape = CircleShape
                            ) {
                                Text(
                                    text = "$count msg${if (count == 1) "" else "s"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) ForgeAmber else ForgeTextSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        dismissButton = {
            ForgeActionButton(
                text = "Cancel",
                onClick = onDismiss
            )
        },
        confirmButton = {
            ForgeActionButton(
                text = if (selectedCount > 0) "Delete ($selectedCount)" else "Nothing to Delete",
                onClick = { onConfirmClear(selectedRange) },
                enabled = selectedCount > 0,
                contentColor = MaterialTheme.colorScheme.error,
                borderColor = ForgeButtonBorderDanger,
                containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
            )
        }
    )
}

private fun formatCoachTimestamp(epochMs: Long): String {
    return runCatching {
        val zone = ZoneId.systemDefault()
        val zdt = Instant.ofEpochMilli(epochMs).atZone(zone)
        val today = LocalDate.now(zone)
        val msgDate = zdt.toLocalDate()
        val timeStr = zdt.format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))
        when {
            msgDate == today -> timeStr
            msgDate == today.minusDays(1) -> "Yesterday · $timeStr"
            else -> "${zdt.format(DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()))} · $timeStr"
        }
    }.getOrDefault("")
}

// =========================================================================
// 4. REUSABLE AI COACH ENGINE PICKER DIALOG (PROS & CONS + TEST CONNECTION)
// =========================================================================

@Composable
fun CoachEnginePickerDialog(
    currentMode: CoachEngineMode,
    currentCloudProvider: CloudAiProvider,
    currentCloudApiKey: String,
    onSave: (CoachEngineMode, CloudAiProvider, String) -> Unit,
    onDismiss: () -> Unit
) {
    var selected by remember(currentMode) { mutableStateOf(currentMode) }
    var selectedProvider by remember(currentCloudProvider) { mutableStateOf(currentCloudProvider) }
    var apiKey by remember(currentCloudApiKey) { mutableStateOf(currentCloudApiKey) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("AI Coach Engine", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "All options run 100% inside Forge Evolution",
                    style = MaterialTheme.typography.bodySmall,
                    color = ForgeTextSecondary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CoachEngineMode.entries.forEach { mode ->
                    CoachEngineOptionCard(
                        mode = mode,
                        selected = selected == mode,
                        cloudProvider = selectedProvider,
                        onCloudProviderChange = { selectedProvider = it },
                        cloudApiKey = apiKey,
                        onCloudApiKeyChange = { raw ->
                            apiKey = raw
                            CloudAiProvider.detectFromApiKey(raw)?.let { detected ->
                                selectedProvider = detected
                            }
                        },
                        onSelect = { selected = mode }
                    )
                }
            }
        },
        dismissButton = {
            ForgeActionButton(text = "Cancel", onClick = onDismiss)
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(selected, selectedProvider, apiKey.trim())
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = ForgePrimaryAccent)
            ) {
                Text("Save Engine", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Preview(name = "Dashboard Coach Greeting Card", widthDp = 390)
@Composable
private fun DashboardCoachGreetingPreview() {
    val profile = UserProfileEntity(
        displayName = "Julio",
        bodyWeightKg = 86.18f,
        goalWeightKg = 79.38f,
        preferredUnit = WeightUnit.LB,
        trainingArchetype = TrainingArchetype.COMBAT_ATHLETE,
        coachEngineMode = CoachEngineMode.OFFLINE_SMART
    )
    val greeting = ForgeCoachEngine.buildGreeting(
        CoachContextSnapshot(
            userProfile = profile,
            activeProgram = null,
            nextWorkoutDay = null,
            hasActiveSession = false,
            activeSessionTitle = null,
            weeklyVolumes = emptyList(),
            recentCompletedSessions = 4,
            hourOfDay = 18
        )
    )
    ForgeEvolutionTheme(darkTheme = true) {
        Surface(color = ForgeObsidian) {
            Box(modifier = Modifier.padding(14.dp)) {
                DashboardCoachGreetingCard(
                    greeting = greeting,
                    onAction = {},
                    onOpenEnginePicker = {},
                    onDismiss = {}
                )
            }
        }
    }
}

@Preview(name = "In-App Cloud AI Setup Card", widthDp = 390)
@Composable
private fun CoachEngineOptionsPreview() {
    ForgeEvolutionTheme(darkTheme = true) {
        Surface(color = ForgeObsidian) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CoachEngineOptionCard(
                    mode = CoachEngineMode.CLOUD_GEMINI,
                    selected = true,
                    cloudProvider = CloudAiProvider.GEMINI,
                    onCloudProviderChange = {},
                    cloudApiKey = "AIzaSyExampleKey",
                    onCloudApiKeyChange = {},
                    onSelect = {}
                )
            }
        }
    }
}
