package com.fourleaftime.forgeevolution.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fourleaftime.forgeevolution.data.coach.AttachedPhysiquePhoto
import com.fourleaftime.forgeevolution.data.coach.ForgeAiProgramArchitect
import com.fourleaftime.forgeevolution.data.coach.PhysiqueAnalysisResult
import com.fourleaftime.forgeevolution.data.coach.PhysiquePhotoHelper
import com.fourleaftime.forgeevolution.shared.model.MusclePriority
import kotlinx.coroutines.launch
import com.fourleaftime.forgeevolution.shared.data.local.ExerciseMuscleMapEntity
import com.fourleaftime.forgeevolution.shared.data.local.ExerciseWithMuscles
import com.fourleaftime.forgeevolution.shared.data.seed.ForgeSeedData
import com.fourleaftime.forgeevolution.shared.domain.engine.GeneratedProgramPlan
import com.fourleaftime.forgeevolution.shared.domain.engine.GymPreset
import com.fourleaftime.forgeevolution.shared.domain.engine.ProgramGenerationConfig
import com.fourleaftime.forgeevolution.shared.domain.engine.ProgramGenerator
import com.fourleaftime.forgeevolution.shared.model.CloudAiProvider
import com.fourleaftime.forgeevolution.shared.model.CoachEngineMode
import com.fourleaftime.forgeevolution.shared.model.WeightUnit
import com.fourleaftime.forgeevolution.ui.components.CoachAvatarBadge
import com.fourleaftime.forgeevolution.ui.components.ForgeActionButton
import com.fourleaftime.forgeevolution.ui.components.ForgeIconActionButton
import com.fourleaftime.forgeevolution.ui.theme.ForgeAmber
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorder
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonBorderAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeButtonSurface
import com.fourleaftime.forgeevolution.ui.theme.ForgeCardBackground
import com.fourleaftime.forgeevolution.ui.theme.ForgePrimaryAccent
import com.fourleaftime.forgeevolution.ui.theme.ForgeTextSecondary
import com.fourleaftime.forgeevolution.ui.screens.onboarding.AiCoachBriefStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.BodyFatStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.Capabilities7Step
import com.fourleaftime.forgeevolution.ui.screens.onboarding.CardioExperienceStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.DeloadStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.DobStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.EquipmentCustomizeStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.FrequencyStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.GeneratingScienceStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.GoalStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.GymNicknameStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.GymPresetStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.HeightStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.LiftingExperienceStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.MuscleFocusStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.PillarRoadmapStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.ProgramAppearanceStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.RepProgressionStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.SetRirStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.SexStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.SmartAutomationAndRirScaleStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.SplitStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.TimeBudgetStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.TrainingDensityStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.TrainingStyleStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.UpcomingCyclePreviewStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.WeekRirStep
import com.fourleaftime.forgeevolution.ui.screens.onboarding.WeightStep
import com.fourleaftime.forgeevolution.ui.theme.ForgeEmerald
import com.fourleaftime.forgeevolution.ui.theme.ForgeEvolutionTheme
import com.fourleaftime.forgeevolution.ui.theme.ForgeSurfaceHigh
import java.time.LocalDate
import kotlin.math.roundToInt

private enum class OnboardingRoute(val pillarLabel: String, val ctaLabel: String = "Next") {
    // Training Aspiration / Workout Style (always asked first when creating a program)
    TRAINING_STYLE("Training Style"),

    // Pillar 1: Basics
    ROADMAP_BASICS("Forge Setup", "Go to Basics"),
    SEX("Basics"),
    DOB("Basics"),
    HEIGHT("Basics"),
    WEIGHT("Basics"),
    BODY_FAT("Basics"),
    LIFTING_EXP("Basics"),
    CARDIO_EXP("Basics"),

    // Pillar 2: Gym & Equipment
    ROADMAP_GYM("Forge Setup", "Go to Gym & Equipment"),
    GYM_PRESET("Gym & Equipment"),
    GYM_NICKNAME("Gym & Equipment"),
    EQUIPMENT_CUSTOMIZE("Gym & Equipment"),

    // Pillar 3: Program
    ROADMAP_PROGRAM("Forge Setup", "Go to Program"),
    GOAL("Program"),
    FREQUENCY("Program"),
    SPLIT("Program"),
    TIME_BUDGET("Program"),
    DENSITY("Program"),
    REP_PROGRESSION("Program"),
    WEEK_RIR("Program"),
    SET_RIR("Program"),
    MUSCLE_FOCUS("Program"),
    DELOAD("Program"),
    CAPABILITIES("Program"),
    APPEARANCE("Program"),
    AI_COACH_BRIEF("AI Coach", "Build Unique Program with AI"),
    GENERATING("AI Coach", "View My Cycle"),
    CYCLE_PREVIEW("Program"),
    AUTOMATION_AND_RIR("Program", "Save & Activate Program")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingWizardScreen(
    initialConfig: ProgramGenerationConfig,
    exerciseCatalog: List<ExerciseWithMuscles>,
    onClose: () -> Unit,
    onSaveAndActivate: (ProgramGenerationConfig, GeneratedProgramPlan) -> Unit,
    modifier: Modifier = Modifier,
    startStepIndex: Int = 0,
    skipAlreadyAnsweredBasics: Boolean = false,
    coachEngineMode: CoachEngineMode = CoachEngineMode.OFFLINE_SMART,
    cloudProvider: CloudAiProvider = CloudAiProvider.GEMINI,
    cloudApiKey: String = "",
    onEditCoachStats: (() -> Unit)? = null,
    onOpenCoachEnginePicker: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Default to streamlined Quick AI Setup (~8 focused steps) so program building feels effortless;
    // lifters can flip to Full Custom anytime for granular RIR/density/deload settings.
    var useFullAdvancedFlow by remember { mutableStateOf(false) }

    val routes = remember(skipAlreadyAnsweredBasics, useFullAdvancedFlow) {
        if (!useFullAdvancedFlow) {
            buildList {
                add(OnboardingRoute.TRAINING_STYLE)
                if (!skipAlreadyAnsweredBasics) {
                    add(OnboardingRoute.DOB)
                    add(OnboardingRoute.HEIGHT)
                    add(OnboardingRoute.WEIGHT)
                    add(OnboardingRoute.GOAL)
                }
                add(OnboardingRoute.LIFTING_EXP)
                add(OnboardingRoute.GYM_PRESET)
                add(OnboardingRoute.EQUIPMENT_CUSTOMIZE)
                add(OnboardingRoute.FREQUENCY)
                add(OnboardingRoute.SPLIT)
                add(OnboardingRoute.TIME_BUDGET)
                add(OnboardingRoute.MUSCLE_FOCUS)
                add(OnboardingRoute.AI_COACH_BRIEF)
                add(OnboardingRoute.GENERATING)
                add(OnboardingRoute.CYCLE_PREVIEW)
            }
        } else if (skipAlreadyAnsweredBasics) {
            OnboardingRoute.entries.filter {
                it !in setOf(
                    OnboardingRoute.ROADMAP_BASICS,
                    OnboardingRoute.DOB,
                    OnboardingRoute.HEIGHT,
                    OnboardingRoute.WEIGHT,
                    OnboardingRoute.GOAL
                )
            }
        } else {
            OnboardingRoute.entries
        }
    }
    var routeIndex by remember(routes) { mutableIntStateOf(startStepIndex.coerceIn(0, routes.lastIndex)) }
    var config by remember { mutableStateOf(initialConfig) }
    var aiGeneratedPlan by remember { mutableStateOf<GeneratedProgramPlan?>(null) }
    var generationNonce by remember { mutableIntStateOf(0) }
    var attachedPhotos by remember { mutableStateOf<List<AttachedPhysiquePhoto>>(emptyList()) }
    var isAnalyzingPhotos by remember { mutableStateOf(false) }
    var physiqueAnalysis by remember { mutableStateOf<PhysiqueAnalysisResult?>(null) }
    val currentRoute = routes[routeIndex]

    // Trigger real AI Program Architect asynchronously when entering GENERATING
    LaunchedEffect(currentRoute, generationNonce) {
        if (currentRoute == OnboardingRoute.GENERATING) {
            aiGeneratedPlan = null
            aiGeneratedPlan = ForgeAiProgramArchitect.designUniqueProgram(
                context = context,
                config = config,
                catalog = exerciseCatalog,
                engineMode = coachEngineMode,
                cloudProvider = cloudProvider,
                cloudApiKey = cloudApiKey
            )
        }
    }

    val generatedPlan = aiGeneratedPlan ?: remember(config, exerciseCatalog, routeIndex) {
        if (currentRoute == OnboardingRoute.CYCLE_PREVIEW || currentRoute == OnboardingRoute.AUTOMATION_AND_RIR) {
            ProgramGenerator.generate(config, exerciseCatalog)
        } else null
    }

    val pillarRoutes = remember(currentRoute.pillarLabel) {
        routes.filter { it.pillarLabel == currentRoute.pillarLabel }
    }
    val pillarProgress = if (currentRoute.pillarLabel == "Forge Setup") {
        (routeIndex + 1).toFloat() / routes.size.toFloat()
    } else {
        val pos = pillarRoutes.indexOf(currentRoute).coerceAtLeast(0)
        (pos + 1).toFloat() / pillarRoutes.size.toFloat()
    }

    val navigateBack: () -> Unit = {
        if (routeIndex > 0) {
            // Skip back over the auto-generating animation step
            val prev = routeIndex - 1
            routeIndex = if (routes[prev] == OnboardingRoute.GENERATING && prev > 0) prev - 1 else prev
        } else {
            onClose()
        }
    }

    BackHandler(onBack = navigateBack)

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = currentRoute.pillarLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Step ${routeIndex + 1} of ${routes.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ForgeTextSecondary
                            )
                        }
                    },
                    navigationIcon = {
                        ForgeIconActionButton(
                            onClick = navigateBack,
                            icon = if (routeIndex == 0) Icons.Rounded.Close else Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = if (routeIndex == 0) "Close" else "Back",
                            size = 38.dp,
                            iconSize = 20.dp,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    },
                    actions = {
                        if (routeIndex > 0) {
                            ForgeIconActionButton(
                                onClick = onClose,
                                icon = Icons.Rounded.Close,
                                contentDescription = "Exit setup",
                                size = 38.dp,
                                iconSize = 20.dp,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
                LinearProgressIndicator(
                    progress = { pillarProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = Color.White,
                    trackColor = ForgeSurfaceHigh
                )
            }
        },
        bottomBar = {
            if (currentRoute != OnboardingRoute.GENERATING) {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val isFinal = routeIndex == routes.lastIndex
                        OutlinedButton(
                            onClick = navigateBack,
                            modifier = Modifier.height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = ForgeButtonSurface),
                            border = BorderStroke(1.dp, ForgeButtonBorder),
                            contentPadding = PaddingValues(horizontal = 18.dp)
                        ) {
                            Text(
                                text = if (routeIndex == 0) "Cancel" else "Back",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Button(
                            onClick = {
                                if (!isFinal) {
                                    val nextIdx = (routeIndex + 1).coerceAtMost(routes.lastIndex)
                                    if (routes[nextIdx] == OnboardingRoute.GENERATING) {
                                        generationNonce += 1
                                    }
                                    routeIndex = nextIdx
                                } else {
                                    val plan = generatedPlan ?: ProgramGenerator.generate(config, exerciseCatalog)
                                    onSaveAndActivate(config.copy(programName = plan.programName), plan)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFinal) ForgeEmerald else Color.White,
                                contentColor = Color.Black
                            )
                        ) {
                            if (isFinal) {
                                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(
                                text = if (isFinal) "Save & Activate Program" else currentRoute.ctaLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Quick AI Setup vs Full Custom switcher on Step 1
            if (routeIndex == 0) {
                item(key = "wizard_depth_toggle") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ForgeActionButton(
                            text = "Quick AI Setup",
                            onClick = { useFullAdvancedFlow = false },
                            contentColor = if (!useFullAdvancedFlow) ForgeAmber else ForgeTextSecondary,
                            borderColor = if (!useFullAdvancedFlow) ForgeButtonBorderAccent else ForgeButtonBorder,
                            containerColor = if (!useFullAdvancedFlow) ForgeCardBackground else ForgeButtonSurface,
                            modifier = Modifier.weight(1f)
                        )
                        ForgeActionButton(
                            text = "Full Custom",
                            onClick = { useFullAdvancedFlow = true },
                            contentColor = if (useFullAdvancedFlow) ForgeAmber else ForgeTextSecondary,
                            borderColor = if (useFullAdvancedFlow) ForgeButtonBorderAccent else ForgeButtonBorder,
                            containerColor = if (useFullAdvancedFlow) ForgeCardBackground else ForgeButtonSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Show compact summary of already-captured Coach Intro stats on Step 1 so zero questions repeat
            if (skipAlreadyAnsweredBasics && routeIndex == 0) {
                item(key = "coach_intro_carryover_banner") {
                    val age = (LocalDate.now().year - config.birthYear).coerceIn(14, 85)
                    val unit = config.preferredUnit
                    val weightNum = if (unit == WeightUnit.LB) (config.bodyWeightKg * 2.20462f).roundToInt() else config.bodyWeightKg.roundToInt()
                    val goalPart = config.goalWeightKg?.let { g ->
                        val gNum = if (unit == WeightUnit.LB) (g * 2.20462f).roundToInt() else g.roundToInt()
                        " → Goal $gNum${unit.symbol}"
                    }.orEmpty()
                    Surface(
                        color = ForgeCardBackground,
                        border = BorderStroke(1.dp, ForgeButtonBorderAccent),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                CoachAvatarBadge(size = 32.dp)
                                Column {
                                    Text(
                                        text = "${config.trainingArchetype.displayName} · Coach Stats Saved",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ForgePrimaryAccent
                                    )
                                    Text(
                                        text = "$age yrs · $weightNum${unit.symbol}$goalPart",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ForgeTextSecondary
                                    )
                                }
                            }
                            if (onEditCoachStats != null) {
                                ForgeActionButton(
                                    text = "Edit",
                                    onClick = onEditCoachStats,
                                    contentColor = ForgeAmber,
                                    borderColor = ForgeButtonBorderAccent,
                                    horizontalPadding = 9.dp,
                                    verticalPadding = 5.dp
                                )
                            }
                        }
                    }
                }
            }

            item {
                when (currentRoute) {
                    OnboardingRoute.TRAINING_STYLE -> TrainingStyleStep(
                        selected = config.trainingArchetype,
                        onSelect = { archetype ->
                            config = config.withArchetypeDefaults(archetype)
                        }
                    )

                    OnboardingRoute.ROADMAP_BASICS -> PillarRoadmapStep(
                        activePillar = 0,
                        displayName = config.displayName,
                        onNameChange = { config = config.copy(displayName = it) }
                    )

                    OnboardingRoute.SEX -> SexStep(
                        selected = config.sex,
                        onSelect = { config = config.copy(sex = it) }
                    )

                    OnboardingRoute.DOB -> DobStep(
                        birthMonth = config.birthMonth,
                        birthDay = config.birthDay,
                        birthYear = config.birthYear,
                        onChange = { m, d, y ->
                            config = config.copy(birthMonth = m, birthDay = d, birthYear = y)
                        }
                    )

                    OnboardingRoute.HEIGHT -> HeightStep(
                        heightCm = config.heightCm,
                        unit = config.preferredUnit,
                        onUnitChange = { unit -> config = updatePreferredUnit(config, unit) },
                        onHeightCmChange = { config = config.copy(heightCm = it) }
                    )

                    OnboardingRoute.WEIGHT -> WeightStep(
                        bodyWeightKg = config.bodyWeightKg,
                        unit = config.preferredUnit,
                        onUnitChange = { unit -> config = updatePreferredUnit(config, unit) },
                        onBodyWeightKgChange = { config = config.copy(bodyWeightKg = it) }
                    )

                    OnboardingRoute.BODY_FAT -> BodyFatStep(
                        selectedBracket = config.bodyFatBracket,
                        onSelect = { config = config.copy(bodyFatBracket = it) }
                    )

                    OnboardingRoute.LIFTING_EXP -> LiftingExperienceStep(
                        selected = config.experienceLevel,
                        onSelect = { config = config.copy(experienceLevel = it) }
                    )

                    OnboardingRoute.CARDIO_EXP -> CardioExperienceStep(
                        selected = config.cardioExperience,
                        onSelect = { config = config.copy(cardioExperience = it) }
                    )

                    OnboardingRoute.ROADMAP_GYM -> PillarRoadmapStep(
                        activePillar = 1,
                        displayName = config.displayName,
                        onNameChange = {}
                    )

                    OnboardingRoute.GYM_PRESET -> GymPresetStep(
                        selectedPreset = config.gymPreset,
                        onSelectPreset = { preset ->
                            val bar = when {
                                preset == GymPreset.HOME -> 0f
                                config.preferredUnit == WeightUnit.KG -> 20f
                                else -> preset.defaultBarbellLb
                            }
                            config = config.copy(
                                gymPreset = preset,
                                gymName = preset.displayName,
                                gymIconKey = preset.defaultIconKey,
                                barbellWeight = bar,
                                minWeightIncrement = if (config.preferredUnit == WeightUnit.KG) 2.5f else preset.defaultIncrementLb,
                                selectedEquipmentIds = preset.defaultEquipmentIds(),
                                platePairs = preset.defaultPlatePairsLb
                            )
                        }
                    )

                    OnboardingRoute.GYM_NICKNAME -> GymNicknameStep(
                        gymName = config.gymName,
                        gymIconKey = config.gymIconKey,
                        onNameChange = { config = config.copy(gymName = it) },
                        onIconChange = { config = config.copy(gymIconKey = it) }
                    )

                    OnboardingRoute.EQUIPMENT_CUSTOMIZE -> EquipmentCustomizeStep(
                        config = config,
                        onConfigChange = { config = it }
                    )

                    OnboardingRoute.ROADMAP_PROGRAM -> PillarRoadmapStep(
                        activePillar = 2,
                        displayName = config.displayName,
                        onNameChange = {}
                    )

                    OnboardingRoute.GOAL -> GoalStep(
                        selected = config.goal,
                        onSelect = { config = config.copy(goal = it) }
                    )

                    OnboardingRoute.FREQUENCY -> FrequencyStep(
                        trainingDays = config.trainingDaysPerCycle,
                        cycleLengthDays = config.cycleLengthDays,
                        onTrainingDaysChange = { config = config.copy(trainingDaysPerCycle = it) },
                        onCycleLengthChange = { nextLen ->
                            config = config.copy(
                                cycleLengthDays = nextLen,
                                trainingDaysPerCycle = config.trainingDaysPerCycle.coerceAtMost(nextLen)
                            )
                        }
                    )

                    OnboardingRoute.SPLIT -> SplitStep(
                        selected = config.splitPreference,
                        onSelect = { config = config.copy(splitPreference = it) }
                    )

                    OnboardingRoute.TIME_BUDGET -> TimeBudgetStep(
                        config = config,
                        onConfigChange = { config = it }
                    )

                    OnboardingRoute.DENSITY -> TrainingDensityStep(
                        selected = config.trainingDensity,
                        onSelect = { config = config.copy(trainingDensity = it) }
                    )

                    OnboardingRoute.REP_PROGRESSION -> RepProgressionStep(
                        selected = config.progressionScheme,
                        onSelect = { config = config.copy(progressionScheme = it) }
                    )

                    OnboardingRoute.WEEK_RIR -> WeekRirStep(
                        selected = config.rirCycling,
                        onSelect = { config = config.copy(rirCycling = it) }
                    )

                    OnboardingRoute.SET_RIR -> SetRirStep(
                        selected = config.setRirPattern,
                        onSelect = { config = config.copy(setRirPattern = it) }
                    )

                    OnboardingRoute.MUSCLE_FOCUS -> MuscleFocusStep(
                        priorities = config.musclePriorities,
                        onChangePriority = { muscle, priority ->
                            config = config.copy(musclePriorities = config.musclePriorities + (muscle to priority))
                        }
                    )

                    OnboardingRoute.DELOAD -> DeloadStep(
                        includeDeload = config.includeDeload,
                        onToggle = { config = config.copy(includeDeload = it) }
                    )

                    OnboardingRoute.CAPABILITIES -> Capabilities7Step(
                        config = config,
                        onConfigChange = { config = it }
                    )

                    OnboardingRoute.APPEARANCE -> ProgramAppearanceStep(
                        programName = config.programName,
                        accentHex = config.accentColorHex,
                        iconKey = config.programIconKey,
                        onNameChange = { config = config.copy(programName = it) },
                        onColorChange = { config = config.copy(accentColorHex = it) },
                        onIconChange = { config = config.copy(programIconKey = it) }
                    )

                    OnboardingRoute.AI_COACH_BRIEF -> AiCoachBriefStep(
                        config = config,
                        coachEngineMode = coachEngineMode,
                        onToggleTag = { tag ->
                            val updated = if (tag in config.aiConstraintTags) {
                                config.aiConstraintTags - tag
                            } else {
                                config.aiConstraintTags + tag
                            }
                            config = config.copy(aiConstraintTags = updated)
                        },
                        onBriefChange = { config = config.copy(aiPersonalBrief = it) },
                        onOpenEnginePicker = onOpenCoachEnginePicker,
                        attachedPhotos = attachedPhotos,
                        isAnalyzingPhotos = isAnalyzingPhotos,
                        physiqueAnalysis = physiqueAnalysis,
                        onAddPhotos = { uris ->
                            scope.launch {
                                val loaded = uris.take(3).mapIndexedNotNull { idx, uri ->
                                    val label = PhysiquePhotoHelper.defaultPoseLabels.getOrElse(idx) { "Photo ${idx + 1}" }
                                    PhysiquePhotoHelper.loadFromUri(context, uri, label)
                                }
                                if (loaded.isNotEmpty()) {
                                    attachedPhotos = (attachedPhotos + loaded).takeLast(3)
                                    physiqueAnalysis = null
                                }
                            }
                        },
                        onRemovePhoto = { id ->
                            attachedPhotos = attachedPhotos.filterNot { it.id == id }
                            if (attachedPhotos.isEmpty()) physiqueAnalysis = null
                        },
                        onAnalyzePhotos = {
                            if (attachedPhotos.isNotEmpty() && !isAnalyzingPhotos) {
                                isAnalyzingPhotos = true
                                scope.launch {
                                    val result = ForgeAiProgramArchitect.analyzePhysiquePhotos(
                                        context = context,
                                        photos = attachedPhotos,
                                        config = config,
                                        engineMode = coachEngineMode,
                                        cloudProvider = cloudProvider,
                                        cloudApiKey = cloudApiKey
                                    )
                                    physiqueAnalysis = result
                                    if (result.lackingMuscles.isNotEmpty()) {
                                        val boosted = config.musclePriorities.toMutableMap()
                                        result.lackingMuscles.forEach { mg ->
                                            boosted[mg] = MusclePriority.EMPHASIZE
                                        }
                                        val cueNote = result.coachingCue.takeIf { it.isNotBlank() }
                                        val mergedBrief = if (cueNote != null && !config.aiPersonalBrief.contains(cueNote)) {
                                            listOf(config.aiPersonalBrief.trim(), "Visual focus: $cueNote")
                                                .filter { it.isNotBlank() }
                                                .joinToString("\n")
                                        } else {
                                            config.aiPersonalBrief
                                        }
                                        config = config.copy(
                                            musclePriorities = boosted,
                                            aiPersonalBrief = mergedBrief
                                        )
                                    }
                                    isAnalyzingPhotos = false
                                }
                            }
                        },
                        onToggleEmphasizeMuscle = { mg ->
                            val current = config.musclePriorities[mg] ?: MusclePriority.NORMAL
                            val next = if (current == MusclePriority.EMPHASIZE) MusclePriority.NORMAL else MusclePriority.EMPHASIZE
                            config = config.copy(musclePriorities = config.musclePriorities + (mg to next))
                        }
                    )

                    OnboardingRoute.GENERATING -> GeneratingScienceStep(
                        engineBadgeLabel = if (coachEngineMode == CoachEngineMode.CLOUD_GEMINI) {
                            "Cloud AI · ${cloudProvider.shortName}"
                        } else {
                            coachEngineMode.shortBadge
                        },
                        isAiDone = aiGeneratedPlan != null,
                        onFinishedAnimation = {
                            val previewIdx = routes.indexOf(OnboardingRoute.CYCLE_PREVIEW)
                            if (previewIdx >= 0) {
                                routeIndex = previewIdx
                            }
                        }
                    )

                    OnboardingRoute.CYCLE_PREVIEW -> {
                        if (generatedPlan != null) {
                            UpcomingCyclePreviewStep(
                                config = config,
                                plan = generatedPlan,
                                onTweakWithAi = {
                                    val briefIdx = routes.indexOf(OnboardingRoute.AI_COACH_BRIEF)
                                    if (briefIdx >= 0) routeIndex = briefIdx
                                }
                            )
                        }
                    }

                    OnboardingRoute.AUTOMATION_AND_RIR -> SmartAutomationAndRirScaleStep(
                        smartProgression = config.smartProgressionEnabled,
                        optimizedWarmups = config.optimizedWarmupsEnabled,
                        onToggleSmartProgression = { config = config.copy(smartProgressionEnabled = it) },
                        onToggleOptimizedWarmups = { config = config.copy(optimizedWarmupsEnabled = it) }
                    )
                }
            }
        }
    }
}

private fun updatePreferredUnit(
    config: ProgramGenerationConfig,
    unit: WeightUnit
): ProgramGenerationConfig {
    val bar = when {
        config.gymPreset == GymPreset.HOME -> 0f
        unit == WeightUnit.KG -> 20f
        else -> 45f
    }
    val inc = if (unit == WeightUnit.KG) 2.5f else 5f
    return config.copy(
        preferredUnit = unit,
        barbellWeight = bar,
        minWeightIncrement = inc
    )
}

private fun sampleCatalog(): List<ExerciseWithMuscles> = ForgeSeedData.exercises.map { spec ->
    ExerciseWithMuscles(
        exercise = spec.entity,
        muscleMaps = spec.credits.map { (m, c) ->
            ExerciseMuscleMapEntity(spec.entity.id, m.name, c)
        }
    )
}

@Preview(showSystemUi = true, name = "Body Fat Visual Grid")
@Composable
private fun BodyFatStepPreview() {
    ForgeEvolutionTheme {
        OnboardingWizardScreen(
            initialConfig = ProgramGenerationConfig(),
            exerciseCatalog = sampleCatalog(),
            onClose = {},
            onSaveAndActivate = { _, _ -> },
            startStepIndex = OnboardingRoute.BODY_FAT.ordinal
        )
    }
}

@Preview(showSystemUi = true, name = "Equipment Selection Preview")
@Composable
private fun EquipmentStepPreview() {
    ForgeEvolutionTheme {
        OnboardingWizardScreen(
            initialConfig = ProgramGenerationConfig(),
            exerciseCatalog = sampleCatalog(),
            onClose = {},
            onSaveAndActivate = { _, _ -> },
            startStepIndex = OnboardingRoute.EQUIPMENT_CUSTOMIZE.ordinal
        )
    }
}

@Preview(showSystemUi = true, name = "Split Structure Preview")
@Composable
private fun SplitStepPreview() {
    ForgeEvolutionTheme {
        OnboardingWizardScreen(
            initialConfig = ProgramGenerationConfig(),
            exerciseCatalog = sampleCatalog(),
            onClose = {},
            onSaveAndActivate = { _, _ -> },
            startStepIndex = OnboardingRoute.SPLIT.ordinal
        )
    }
}

@Preview(showSystemUi = true, name = "Upcoming Cycle Preview")
@Composable
private fun CyclePreviewStepPreview() {
    ForgeEvolutionTheme {
        OnboardingWizardScreen(
            initialConfig = ProgramGenerationConfig(),
            exerciseCatalog = sampleCatalog(),
            onClose = {},
            onSaveAndActivate = { _, _ -> },
            startStepIndex = OnboardingRoute.CYCLE_PREVIEW.ordinal
        )
    }
}
