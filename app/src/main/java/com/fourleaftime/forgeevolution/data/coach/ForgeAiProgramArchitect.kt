package com.fourleaftime.forgeevolution.data.coach

import android.content.Context
import android.util.Log
import com.fourleaftime.forgeevolution.shared.data.local.ExerciseWithMuscles
import com.fourleaftime.forgeevolution.shared.data.local.UserProfileEntity
import com.fourleaftime.forgeevolution.shared.domain.engine.AiExerciseSwap
import com.fourleaftime.forgeevolution.shared.domain.engine.CoachContextSnapshot
import com.fourleaftime.forgeevolution.shared.domain.engine.GeneratedProgramPlan
import com.fourleaftime.forgeevolution.shared.domain.engine.ProgramGenerationConfig
import com.fourleaftime.forgeevolution.shared.domain.engine.ProgramGenerator
import com.fourleaftime.forgeevolution.shared.model.CloudAiProvider
import com.fourleaftime.forgeevolution.shared.model.CoachEngineMode
import com.fourleaftime.forgeevolution.shared.model.MuscleGroup
import com.fourleaftime.forgeevolution.shared.model.MusclePriority
import com.fourleaftime.forgeevolution.shared.model.TrainingArchetype
import com.fourleaftime.forgeevolution.shared.model.WeightUnit
import kotlin.math.roundToInt

/**
 * Result of analyzing user-uploaded physique/progress photos for lagging muscle groups
 * and symmetry/strength priorities.
 */
data class PhysiqueAnalysisResult(
    val lackingMuscles: List<MuscleGroup>,
    val strongMuscles: List<MuscleGroup>,
    val summary: String,
    val coachingCue: String,
    val engineBadge: String,
    val usedRealVision: Boolean
)

/**
 * AI-Powered Program Architect that works with the user's active AI Coach Engine
 * (On-Device Gemini Nano, In-App Cloud AI, or Offline Smart Coach) to turn a
 * science-backed base split into a genuinely unique, equipment-verified program.
 */
object ForgeAiProgramArchitect {

    private const val TAG = "ForgeAiArchitect"

    /**
     * Uses the user's active Vision AI (On-Device Gemini Nano or In-App Cloud AI)
     * to analyze 1–3 physique photos and detect lagging muscle groups so the program
     * automatically boosts their weekly volume and exercise selection.
     */
    suspend fun analyzePhysiquePhotos(
        context: Context,
        photos: List<AttachedPhysiquePhoto>,
        config: ProgramGenerationConfig,
        engineMode: CoachEngineMode,
        cloudProvider: CloudAiProvider,
        cloudApiKey: String
    ): PhysiqueAnalysisResult {
        if (photos.isEmpty()) {
            return PhysiqueAnalysisResult(
                lackingMuscles = emptyList(),
                strongMuscles = emptyList(),
                summary = "Upload 1 to 3 clear photos (e.g. Front, Back, or Side) so your AI Coach can spot weak points.",
                coachingCue = "",
                engineBadge = engineMode.shortBadge,
                usedRealVision = false
            )
        }

        if (engineMode == CoachEngineMode.OFFLINE_SMART) {
            return PhysiqueAnalysisResult(
                lackingMuscles = emptyList(),
                strongMuscles = emptyList(),
                summary = "Photo analysis needs a Vision AI engine (On-Device Gemini Nano or Cloud AI). Tap Switch Engine to enable Vision AI, or tap focus muscles manually below.",
                coachingCue = "",
                engineBadge = "Offline Smart Coach",
                usedRealVision = false
            )
        }

        val validMuscleKeys = listOf(
            MuscleGroup.CHEST,
            MuscleGroup.LATS,
            MuscleGroup.UPPER_BACK,
            MuscleGroup.UPPER_TRAPS,
            MuscleGroup.SIDE_DELTS,
            MuscleGroup.REAR_DELTS,
            MuscleGroup.FRONT_DELTS,
            MuscleGroup.BICEPS,
            MuscleGroup.TRICEPS,
            MuscleGroup.FOREARMS,
            MuscleGroup.ABS,
            MuscleGroup.OBLIQUES,
            MuscleGroup.SERRATUS,
            MuscleGroup.QUADS,
            MuscleGroup.HAMSTRINGS,
            MuscleGroup.GLUTES,
            MuscleGroup.CALVES,
            MuscleGroup.LOWER_BACK
        )

        val poseDesc = photos.mapIndexed { idx, p -> "Photo ${idx + 1}: ${p.poseLabel}" }.joinToString(", ")
        val prompt = buildString {
            appendLine("Role: Encouraging, objective strength and physique coach.")
            appendLine("Task: Review the athlete's photo(s) ($poseDesc) to identify 2 to 4 lagging or under-emphasized muscle groups that would benefit most from extra weekly training volume for their ${config.trainingArchetype.displayName} goal.")
            appendLine("Guidelines: Be strictly constructive, respectful, and training-focused. Never judge or shame.")
            appendLine("Valid Muscle Keys: ${validMuscleKeys.joinToString(", ") { it.name }}")
            appendLine()
            appendLine("Reply ONLY using these exact lines:")
            appendLine("LACKING: <2 to 4 comma-separated Valid Muscle Keys from the list above>")
            appendLine("STRONG: <1 to 2 comma-separated Valid Muscle Keys that already look solid>")
            appendLine("SUMMARY: <2 encouraging sentences describing what stands out and why prioritizing the lacking muscles will elevate their balance>")
            appendLine("CUE: <1 short actionable programming cue, under 18 words>")
        }

        val rawAndBadge: Pair<String, String>? = when (engineMode) {
            CoachEngineMode.ON_DEVICE_NANO -> {
                OnDeviceGeminiNanoCoach.generateMultimodalReply(
                    prompt = prompt,
                    images = photos.map { it.bitmap },
                    maxTokens = 280
                ).fold(
                    onSuccess = { text -> text to "Gemini Nano · On-Device Vision" },
                    onFailure = { err ->
                        return PhysiqueAnalysisResult(
                            lackingMuscles = emptyList(),
                            strongMuscles = emptyList(),
                            summary = "On-device Gemini Nano couldn't analyze images on this device (${err.message ?: "image input unavailable"}). Switch to In-App Cloud AI (Gemini, OpenAI, or Claude) for full photo vision, or tap focus muscles below.",
                            coachingCue = "",
                            engineBadge = "On-Device Nano",
                            usedRealVision = false
                        )
                    }
                )
            }

            CoachEngineMode.CLOUD_GEMINI -> {
                if (ForgeCoachService.sanitizeApiKey(cloudApiKey).isEmpty()) {
                    return PhysiqueAnalysisResult(
                        lackingMuscles = emptyList(),
                        strongMuscles = emptyList(),
                        summary = "Add a Gemini, OpenAI, or Claude API key in AI Coach Engine to analyze your physique photos automatically.",
                        coachingCue = "",
                        engineBadge = "Cloud AI (Key Needed)",
                        usedRealVision = false
                    )
                }
                val reply = ForgeCoachService.askCoach(
                    context = context,
                    prompt = prompt,
                    history = emptyList(),
                    snapshot = buildArchitectSnapshot(config),
                    mode = CoachEngineMode.CLOUD_GEMINI,
                    cloudProvider = cloudProvider,
                    rawCloudApiKey = cloudApiKey,
                    attachedPhotos = photos
                )
                if (reply.engineBadge.contains("Offline", ignoreCase = true)) {
                    return PhysiqueAnalysisResult(
                        lackingMuscles = emptyList(),
                        strongMuscles = emptyList(),
                        summary = reply.message.substringAfter("Cloud AI error", reply.message).trim().take(240),
                        coachingCue = "",
                        engineBadge = reply.engineBadge,
                        usedRealVision = false
                    )
                }
                reply.message to reply.engineBadge
            }

            CoachEngineMode.OFFLINE_SMART -> null
        }

        if (rawAndBadge == null) {
            return PhysiqueAnalysisResult(
                lackingMuscles = emptyList(),
                strongMuscles = emptyList(),
                summary = "Unable to run visual analysis right now.",
                coachingCue = "",
                engineBadge = engineMode.shortBadge,
                usedRealVision = false
            )
        }

        val (rawText, badge) = rawAndBadge
        Log.d(TAG, "Physique photo analysis response (${rawText.length} chars) via $badge")
        return parsePhysiqueAnalysis(rawText, badge)
    }

    private fun parsePhysiqueAnalysis(raw: String, badge: String): PhysiqueAnalysisResult {
        val lacking = mutableListOf<MuscleGroup>()
        val strong = mutableListOf<MuscleGroup>()
        val summaryLines = mutableListOf<String>()
        var cue = ""

        raw.lines().forEach { rawLine ->
            val line = rawLine.trim().removePrefix("-").removePrefix("*").trim().replace("**", "")
            when {
                line.startsWith("LACKING:", ignoreCase = true) -> {
                    lacking += extractMusclesFromLine(line.substringAfter(":"))
                }
                line.startsWith("STRONG:", ignoreCase = true) -> {
                    strong += extractMusclesFromLine(line.substringAfter(":"))
                }
                line.startsWith("SUMMARY:", ignoreCase = true) -> {
                    val s = line.substringAfter(":").trim()
                    if (s.isNotEmpty()) summaryLines += s
                }
                line.startsWith("CUE:", ignoreCase = true) -> {
                    cue = line.substringAfter(":").trim()
                }
            }
        }

        // If the model replied in free prose without labels, still scan for muscle mentions
        val dedupLacking = lacking.distinct().take(4).ifEmpty {
            extractMusclesFromLine(raw).distinct().take(3)
        }
        val dedupStrong = strong.filter { it !in dedupLacking }.distinct().take(2)
        val summary = summaryLines.joinToString(" ").ifBlank {
            raw.trim().replace(Regex("\\s+"), " ").take(260)
        }
        val finalCue = cue.ifBlank {
            if (dedupLacking.isNotEmpty()) {
                "Prioritize ${dedupLacking.joinToString(", ") { it.displayName }} with extra weekly sets and fresh-first placement."
            } else {
                ""
            }
        }

        return PhysiqueAnalysisResult(
            lackingMuscles = dedupLacking,
            strongMuscles = dedupStrong,
            summary = summary,
            coachingCue = finalCue,
            engineBadge = badge,
            usedRealVision = true
        )
    }

    private fun extractMusclesFromLine(text: String): List<MuscleGroup> {
        val found = mutableListOf<MuscleGroup>()
        val upper = text.uppercase()
        val lower = text.lowercase()

        // 1. Direct enum name or displayName matches
        MuscleGroup.entries.forEach { mg ->
            if (upper.contains(mg.name) || lower.contains(mg.displayName.lowercase())) {
                found += mg
            }
        }

        // 2. Common natural-language synonyms
        val synonyms = listOf(
            "lateral delt" to MuscleGroup.SIDE_DELTS,
            "side shoulder" to MuscleGroup.SIDE_DELTS,
            "shoulder width" to MuscleGroup.SIDE_DELTS,
            "posterior delt" to MuscleGroup.REAR_DELTS,
            "rear shoulder" to MuscleGroup.REAR_DELTS,
            "anterior delt" to MuscleGroup.FRONT_DELTS,
            "upper pec" to MuscleGroup.CHEST,
            "chest" to MuscleGroup.CHEST,
            "mid back" to MuscleGroup.UPPER_BACK,
            "back thickness" to MuscleGroup.UPPER_BACK,
            "back width" to MuscleGroup.LATS,
            "core" to MuscleGroup.ABS,
            "quadricep" to MuscleGroup.QUADS,
            "hamstring" to MuscleGroup.HAMSTRINGS,
            "glute" to MuscleGroup.GLUTES,
            "calf" to MuscleGroup.CALVES,
            "bicep" to MuscleGroup.BICEPS,
            "tricep" to MuscleGroup.TRICEPS,
            "forearm" to MuscleGroup.FOREARMS,
            "trap" to MuscleGroup.UPPER_TRAPS
        )
        synonyms.forEach { (kw, mg) ->
            if (lower.contains(kw) && mg !in found) {
                found += mg
            }
        }
        return found.distinct()
    }

    val quickConstraintTags: List<String> = listOf(
        "Protect Shoulders",
        "Knee-Friendly Legs",
        "Lower-Back Friendly",
        "Combat & Sparring Recovery",
        "Explosive Athletic Power",
        "Upper Chest & Delts",
        "Glute & Core Focus",
        "Fast & Time-Efficient"
    )

    suspend fun designUniqueProgram(
        context: Context,
        config: ProgramGenerationConfig,
        catalog: List<ExerciseWithMuscles>,
        engineMode: CoachEngineMode,
        cloudProvider: CloudAiProvider,
        cloudApiKey: String
    ): GeneratedProgramPlan {
        // 1. Pre-tune muscle priorities from tags & natural-language brief keywords
        val tunedConfig = applyBriefMuscleBoosts(config)
        val basePlan = ProgramGenerator.generate(tunedConfig, catalog)
        val eligible = ProgramGenerator.eligibleStrengthCatalog(tunedConfig, catalog)

        // 2. Compute safe biomechanical rule swaps (shoulders, knees, lower back, combat recovery)
        val ruleAdaptations = computeBiomechanicalAdaptations(tunedConfig, basePlan, eligible)

        val currentExerciseIds = basePlan.days.flatMap { it.exercises }.map { it.exercise.exercise.id }.toSet()

        // 3. Ask the user's active AI engine (Gemini Nano or Cloud AI) for unique title, swaps & rationale
        val aiTextAndBadge: Pair<String, String>? = when (engineMode) {
            CoachEngineMode.OFFLINE_SMART -> null

            CoachEngineMode.ON_DEVICE_NANO -> {
                val prompt = buildAiArchitectPrompt(tunedConfig, basePlan, eligible, compact = true)
                val dummySnapshot = buildArchitectSnapshot(tunedConfig)
                OnDeviceGeminiNanoCoach.generateReply(
                    userPrompt = prompt,
                    history = emptyList(),
                    snapshot = dummySnapshot
                ).getOrNull()?.let { text -> text to "Designed by Gemini Nano · On-Device" }
            }

            CoachEngineMode.CLOUD_GEMINI -> {
                if (ForgeCoachService.sanitizeApiKey(cloudApiKey).isEmpty()) {
                    null
                } else {
                    val prompt = buildAiArchitectPrompt(tunedConfig, basePlan, eligible, compact = false)
                    val dummySnapshot = buildArchitectSnapshot(tunedConfig)
                    val reply = ForgeCoachService.askCoach(
                        context = context,
                        prompt = prompt,
                        history = emptyList(),
                        snapshot = dummySnapshot,
                        mode = CoachEngineMode.CLOUD_GEMINI,
                        cloudProvider = cloudProvider,
                        rawCloudApiKey = cloudApiKey
                    )
                    if (reply.engineBadge.contains("Offline", ignoreCase = true)) {
                        null
                    } else {
                        reply.message to "Designed by ${reply.engineBadge}"
                    }
                }
            }
        }

        val parsed = aiTextAndBadge?.first?.let { raw ->
            Log.d(TAG, "AI architect raw response (${raw.length} chars)")
            parseArchitectOutput(raw, currentExerciseIds, eligible)
        }

        val mergedSwaps = (ruleAdaptations.swaps + parsed?.swaps.orEmpty())
            .distinctBy { it.oldExerciseId }

        val finalTitle = parsed?.title
            ?.takeIf { it.length in 4..44 }
            ?: ruleAdaptations.suggestedTitle
            ?: tunedConfig.programName

        val finalRirDelta = ((parsed?.rirDelta ?: 0) + ruleAdaptations.rirDelta).coerceIn(0, 2)

        val finalRationale = parsed?.rationale
            ?.takeIf { it.length >= 24 }
            ?: ruleAdaptations.rationale

        val finalBadge = aiTextAndBadge?.second ?: "Designed by Offline Smart Coach"

        return ProgramGenerator.applyAiPersonalization(
            basePlan = basePlan,
            config = tunedConfig,
            catalog = catalog,
            customProgramName = finalTitle,
            swaps = mergedSwaps,
            rirDelta = finalRirDelta,
            rationale = finalRationale,
            designedByBadge = finalBadge
        )
    }

    private fun applyBriefMuscleBoosts(config: ProgramGenerationConfig): ProgramGenerationConfig {
        val text = (config.aiConstraintTags.joinToString(" ") + " " + config.aiPersonalBrief).lowercase()
        if (text.isBlank()) return config

        val updated = config.musclePriorities.toMutableMap()
        if ("upper chest" in text || "delt" in text || "shoulder" in text && "protect" !in text) {
            updated[MuscleGroup.CHEST] = MusclePriority.EMPHASIZE
            updated[MuscleGroup.SIDE_DELTS] = MusclePriority.EMPHASIZE
        }
        if ("glute" in text || "core" in text || "abs" in text) {
            updated[MuscleGroup.GLUTES] = MusclePriority.EMPHASIZE
            updated[MuscleGroup.ABS] = MusclePriority.EMPHASIZE
        }
        if ("combat" in text || "bjj" in text || "mma" in text || "boxing" in text || "muay thai" in text || "wrestling" in text || "sparring" in text) {
            updated[MuscleGroup.NECK] = MusclePriority.EMPHASIZE
            updated[MuscleGroup.OBLIQUES] = MusclePriority.EMPHASIZE
            updated[MuscleGroup.SERRATUS] = MusclePriority.EMPHASIZE
            updated[MuscleGroup.FOREARMS] = MusclePriority.EMPHASIZE
        }
        if ("arm" in text || "bicep" in text || "tricep" in text) {
            updated[MuscleGroup.BICEPS] = MusclePriority.EMPHASIZE
            updated[MuscleGroup.TRICEPS] = MusclePriority.EMPHASIZE
        }
        if ("back" in text && "lower-back" !in text && "lower back" !in text) {
            updated[MuscleGroup.LATS] = MusclePriority.EMPHASIZE
            updated[MuscleGroup.UPPER_BACK] = MusclePriority.EMPHASIZE
        }
        if ("explosive" in text || "athletic" in text || "jump" in text || "sprint" in text) {
            updated[MuscleGroup.GLUTES] = MusclePriority.EMPHASIZE
            updated[MuscleGroup.HAMSTRINGS] = MusclePriority.EMPHASIZE
            updated[MuscleGroup.QUADS] = MusclePriority.EMPHASIZE
        }
        val tunedDensity = if ("time-efficient" in text || "fast" in text || "quick" in text || "short" in text) {
            com.fourleaftime.forgeevolution.shared.model.TrainingDensity.MODERATELY_HIGH
        } else {
            config.trainingDensity
        }

        return config.copy(
            musclePriorities = updated,
            trainingDensity = tunedDensity
        )
    }

    private data class RuleAdaptation(
        val swaps: List<AiExerciseSwap>,
        val rirDelta: Int,
        val suggestedTitle: String?,
        val rationale: String
    )

    private fun computeBiomechanicalAdaptations(
        config: ProgramGenerationConfig,
        basePlan: GeneratedProgramPlan,
        eligible: List<ExerciseWithMuscles>
    ): RuleAdaptation {
        val text = (config.aiConstraintTags.joinToString(" ") + " " + config.aiPersonalBrief).lowercase()
        val eligibleIds = eligible.map { it.exercise.id }.toSet()
        val currentIds = basePlan.days.flatMap { it.exercises }.map { it.exercise.exercise.id }.toSet()
        val swaps = mutableListOf<AiExerciseSwap>()
        val reasons = mutableListOf<String>()
        var rirDelta = 0

        fun addSwapIfAvailable(oldId: String, preferredNewIds: List<String>) {
            if (oldId !in currentIds) return
            val pick = preferredNewIds.firstOrNull { it in eligibleIds && it !in currentIds }
                ?: preferredNewIds.firstOrNull { it in eligibleIds }
                ?: return
            if (pick != oldId) {
                swaps += AiExerciseSwap(oldId, pick)
            }
        }

        if ("protect shoulders" in text || "shoulder pain" in text || "rotator" in text || "shoulder clicks" in text || "bad shoulder" in text) {
            addSwapIfAvailable("barbell_bench_press", listOf("incline_db_press", "machine_chest_press", "cable_fly"))
            addSwapIfAvailable("barbell_ohp", listOf("seated_db_ohp", "cable_lateral_raise", "db_lateral_raise"))
            addSwapIfAvailable("weighted_dip", listOf("cable_fly", "tricep_rope_pushdown", "incline_db_press"))
            reasons += "swapped shoulder-stressing barbell presses/dips for joint-friendly dumbbell & cable angles"
        }

        if ("knee-friendly" in text || "knee pain" in text || "bad knee" in text || "tight knee" in text || "knees" in text) {
            addSwapIfAvailable("barbell_back_squat", listOf("barbell_hip_thrust", "leg_press", "romanian_deadlift"))
            addSwapIfAvailable("bulgarian_split_squat", listOf("barbell_hip_thrust", "seated_leg_curl", "lying_leg_curl"))
            addSwapIfAvailable("hack_squat", listOf("leg_press", "barbell_hip_thrust"))
            reasons += "replaced high-shear knee movements with hip-dominant & controlled leg alternatives"
        }

        if ("lower-back friendly" in text || "lower back" in text || "back pain" in text || "lumbar" in text) {
            addSwapIfAvailable("barbell_back_squat", listOf("leg_press", "bulgarian_split_squat", "hack_squat"))
            addSwapIfAvailable("romanian_deadlift", listOf("lying_leg_curl", "seated_leg_curl", "barbell_hip_thrust"))
            addSwapIfAvailable("barbell_row", listOf("chest_supported_row", "seated_cable_row", "single_arm_db_row"))
            reasons += "reduced spinal loading using chest-supported pulls and braced lower-body variations"
        }

        if ("sparring" in text || "combat" in text || "bjj" in text || "mma" in text || "boxing" in text || "muay thai" in text) {
            rirDelta = 1
            reasons += "kept 1 extra RIR in reserve so you recover cleanly for skill & sparring sessions while emphasizing neck, grip & rotational core"
        }

        if ("upper chest" in text) {
            addSwapIfAvailable("barbell_bench_press", listOf("incline_db_press", "incline_barbell_press"))
            reasons += "prioritized incline pressing and delt width for upper-torso balance"
        }

        val archetype = config.trainingArchetype
        val goalTrack = config.goalWeightKg?.let { g ->
            val diff = g - config.bodyWeightKg
            when {
                diff < -1.0f -> "fat-loss & muscle retention"
                diff > 1.0f -> "lean muscle gain"
                else -> "body recomposition"
            }
        } ?: config.goal.displayName.lowercase()

        val suggestedTitle = when {
            "protect shoulders" in text -> "Forge Shoulder-Safe ${archetype.shortLabel}"
            "knee-friendly" in text -> "Forge Knee-Friendly ${archetype.shortLabel}"
            "lower-back friendly" in text -> "Forge Spine-Safe ${archetype.shortLabel}"
            "sparring" in text || archetype == TrainingArchetype.COMBAT_ATHLETE -> "Forge Combat Durability Split"
            "explosive" in text || archetype == TrainingArchetype.ATHLETE -> "Forge Athletic Power Plan"
            else -> null
        }

        val rationale = buildString {
            append("Built specifically for your ${archetype.displayName} focus and $goalTrack across ${config.trainingDaysPerCycle} lifting days (${config.sessionDurationCapMinutes} min cap). ")
            if (reasons.isNotEmpty()) {
                append("Key adaptations: ${reasons.joinToString("; ")}.")
            } else {
                append(archetype.coachingStyleNote)
            }
        }

        return RuleAdaptation(
            swaps = swaps,
            rirDelta = rirDelta,
            suggestedTitle = suggestedTitle,
            rationale = rationale
        )
    }

    private fun buildAiArchitectPrompt(
        config: ProgramGenerationConfig,
        basePlan: GeneratedProgramPlan,
        eligible: List<ExerciseWithMuscles>,
        compact: Boolean
    ): String {
        val unit = config.preferredUnit
        val curW = if (unit == WeightUnit.LB) (config.bodyWeightKg * 2.20462f).roundToInt() else config.bodyWeightKg.roundToInt()
        val goalW = config.goalWeightKg?.let {
            if (unit == WeightUnit.LB) (it * 2.20462f).roundToInt() else it.roundToInt()
        }
        val currentPlanLines = basePlan.days
            .filter { !it.isRestDay && !it.isCardioDay }
            .joinToString("\n") { day ->
                val exList = day.exercises.joinToString(", ") { it.exercise.exercise.id }
                "${day.name}: $exList"
            }

        val usedIds = basePlan.days.flatMap { it.exercises }.map { it.exercise.exercise.id }.toSet()
        val altPool = eligible
            .filter { it.exercise.id !in usedIds }
            .take(if (compact) 18 else 32)
            .joinToString(", ") { it.exercise.id }

        val tagsLine = config.aiConstraintTags.joinToString(", ").ifBlank { "None" }
        val briefLine = config.aiPersonalBrief.trim().ifBlank { "None" }

        return buildString {
            appendLine("Task: Customize this workout program so it is unique to the athlete.")
            appendLine("Athlete: ${config.trainingArchetype.displayName}, ${config.experienceLevel.displayName}, $curW${unit.symbol}" + (goalW?.let { " -> Goal $it${unit.symbol}" } ?: ""))
            appendLine("Focus/Constraints: $tagsLine")
            appendLine("Athlete Notes: $briefLine")
            appendLine("Current Base Exercises (IDs):")
            appendLine(currentPlanLines)
            appendLine("Available Alternative Exercise IDs in their gym: $altPool")
            appendLine()
            appendLine("Reply ONLY using these exact lines:")
            appendLine("TITLE: <unique 3-5 word program title>")
            appendLine("SWAP: <existing_id> -> <alternative_id> (optional, 0 to 3 lines using ONLY IDs above)")
            appendLine("RIR_DELTA: <0 or 1>")
            appendLine("RATIONALE: <2 concise sentences explaining how this plan is uniquely tailored to their notes, aspiration, and goal>")
        }
    }

    private data class ParsedAiPlan(
        val title: String?,
        val swaps: List<AiExerciseSwap>,
        val rirDelta: Int,
        val rationale: String?
    )

    private fun parseArchitectOutput(
        raw: String,
        currentIds: Set<String>,
        eligible: List<ExerciseWithMuscles>
    ): ParsedAiPlan {
        val eligibleIds = eligible.map { it.exercise.id }.toSet()
        var title: String? = null
        val swaps = mutableListOf<AiExerciseSwap>()
        var rirDelta = 0
        val rationaleLines = mutableListOf<String>()

        raw.lines().forEach { rawLine ->
            val line = rawLine.trim().removePrefix("-").removePrefix("*").trim().replace("**", "")
            when {
                line.startsWith("TITLE:", ignoreCase = true) -> {
                    title = line.substringAfter(":").trim().trim('"', '\'')
                }
                line.startsWith("SWAP:", ignoreCase = true) -> {
                    val body = line.substringAfter(":").trim()
                    val parts = body.split("->", "→").map { it.trim().trim('`', '"', '\'') }
                    if (parts.size == 2) {
                        val oldId = parts[0]
                        val newId = parts[1]
                        if (oldId in currentIds && newId in eligibleIds && oldId != newId) {
                            swaps += AiExerciseSwap(oldId, newId)
                        }
                    }
                }
                line.startsWith("RIR_DELTA:", ignoreCase = true) -> {
                    rirDelta = line.substringAfter(":").trim().toIntOrNull()?.coerceIn(0, 2) ?: 0
                }
                line.startsWith("RATIONALE:", ignoreCase = true) -> {
                    val r = line.substringAfter(":").trim()
                    if (r.isNotEmpty()) rationaleLines += r
                }
                rationaleLines.isNotEmpty() && line.isNotEmpty() -> {
                    rationaleLines += line
                }
            }
        }

        // If the AI replied in natural prose without prefixes, still preserve its helpful rationale
        val finalRationale = rationaleLines.joinToString(" ").ifBlank {
            raw.trim().take(260).takeIf { !it.contains("SWAP:") }
        }

        return ParsedAiPlan(
            title = title,
            swaps = swaps,
            rirDelta = rirDelta,
            rationale = finalRationale
        )
    }

    private fun buildArchitectSnapshot(config: ProgramGenerationConfig): CoachContextSnapshot {
        val profile = UserProfileEntity(
            displayName = config.displayName,
            birthYear = config.birthYear,
            heightCm = config.heightCm,
            bodyWeightKg = config.bodyWeightKg,
            goalWeightKg = config.goalWeightKg,
            preferredUnit = config.preferredUnit,
            trainingArchetype = config.trainingArchetype
        )
        return CoachContextSnapshot(
            userProfile = profile,
            activeProgram = null,
            nextWorkoutDay = null,
            hasActiveSession = false,
            activeSessionTitle = null,
            weeklyVolumes = emptyList(),
            recentCompletedSessions = 0
        )
    }
}
