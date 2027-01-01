package com.fourleaftime.forgeevolution.shared.model

enum class BiologicalSex(val displayName: String) {
    FEMALE("Female"),
    MALE("Male"),
    UNSPECIFIED("Prefer not to say")
}

enum class ExperienceLevel(
    val displayName: String,
    val subtitle: String,
    val volumeMultiplier: Double
) {
    NONE("None", "Currently not lifting", 0.70),
    BEGINNER("Beginner", "Lifting for the past year or less", 0.85),
    INTERMEDIATE("Intermediate", "Lifting for more than 1 year, less than 4 years", 1.00),
    ADVANCED("Advanced", "Lifting for 4 years or more", 1.15)
}

enum class CardioExperience(val displayName: String, val subtitle: String) {
    NONE("None", "Currently not doing cardio"),
    BEGINNER("Beginner", "Doing cardio for the past year or less"),
    INTERMEDIATE("Intermediate", "Doing cardio for 1 to 4 years"),
    ADVANCED("Advanced", "Doing cardio for 4 years or more")
}

enum class BodySide {
    FRONT,
    BACK,
    BOTH
}

enum class BodyRegion(val displayName: String) {
    UPPER("Upper"),
    LOWER("Lower")
}

enum class MuscleGroup(
    val displayName: String,
    val bodySide: BodySide,
    val region: BodyRegion,
    val baseOptimalMinSets: Double,
    val baseOptimalMaxSets: Double
) {
    CHEST("Chest", BodySide.FRONT, BodyRegion.UPPER, 10.0, 18.0),
    FRONT_DELTS("Front Delts", BodySide.FRONT, BodyRegion.UPPER, 6.0, 12.0),
    SIDE_DELTS("Side Delts", BodySide.BOTH, BodyRegion.UPPER, 10.0, 18.0),
    REAR_DELTS("Rear Delts", BodySide.BACK, BodyRegion.UPPER, 8.0, 16.0),
    LATS("Lats", BodySide.BACK, BodyRegion.UPPER, 10.0, 18.0),
    UPPER_BACK("Upper Back", BodySide.BACK, BodyRegion.UPPER, 10.0, 18.0),
    UPPER_TRAPS("Upper Traps", BodySide.BACK, BodyRegion.UPPER, 4.0, 12.0),
    LOWER_BACK("Lower Back", BodySide.BACK, BodyRegion.UPPER, 4.0, 10.0),
    BICEPS("Biceps", BodySide.FRONT, BodyRegion.UPPER, 8.0, 16.0),
    TRICEPS("Triceps", BodySide.BACK, BodyRegion.UPPER, 8.0, 16.0),
    FOREARMS("Forearms", BodySide.BOTH, BodyRegion.UPPER, 4.0, 10.0),
    ABS("Abs", BodySide.FRONT, BodyRegion.UPPER, 6.0, 14.0),
    OBLIQUES("Obliques", BodySide.FRONT, BodyRegion.UPPER, 4.0, 10.0),
    NECK("Neck", BodySide.BOTH, BodyRegion.UPPER, 4.0, 10.0),
    SERRATUS("Serratus", BodySide.FRONT, BodyRegion.UPPER, 4.0, 10.0),
    QUADS("Quads", BodySide.FRONT, BodyRegion.LOWER, 10.0, 18.0),
    GLUTES("Glutes", BodySide.BACK, BodyRegion.LOWER, 8.0, 16.0),
    HAMSTRINGS("Hamstrings", BodySide.BACK, BodyRegion.LOWER, 8.0, 14.0),
    ADDUCTORS("Adductors", BodySide.FRONT, BodyRegion.LOWER, 4.0, 10.0),
    ABDUCTORS("Abductors", BodySide.BACK, BodyRegion.LOWER, 4.0, 10.0),
    CALVES("Calves", BodySide.BACK, BodyRegion.LOWER, 8.0, 16.0),
    TIBIALIS("Tibialis", BodySide.FRONT, BodyRegion.LOWER, 4.0, 10.0);

    companion object {
        fun fromKey(key: String): MuscleGroup? = entries.firstOrNull { it.name == key }
    }
}

enum class MusclePriority(val displayName: String, val targetMultiplier: Double) {
    DEPRIORITIZE("Less Focus", 0.65),
    NORMAL("Normal", 1.00),
    EMPHASIZE("More Focus", 1.25)
}

enum class TrainingGoal(val displayName: String, val summary: String) {
    HYPERTROPHY("Muscle Hypertrophy", "Workouts will focus on building muscle mass using moderate weights and reps."),
    STRENGTH("Muscle Strength", "Workouts will focus on increasing maximal strength using heavier weights for fewer reps."),
    BALANCED("Both Strength & Hypertrophy", "Workouts will balance strength and size with a variety of weight and rep schemes.")
}

enum class TrainingDensity(
    val displayName: String,
    val subtitle: String,
    val setsPerHour: Double
) {
    HIGH("High", "About 24 sets per hour (shorter rests, supersets)", 24.0),
    MODERATELY_HIGH("Moderately High", "About 20 sets per hour", 20.0),
    MODERATE("Moderate", "About 16 sets per hour (recommended)", 16.0),
    MODERATELY_LOW("Moderately Low", "About 13 sets per hour", 13.0),
    LOW("Low", "About 10 sets per hour (longer rest periods)", 10.0)
}

enum class ProgressionScheme(val displayName: String, val description: String) {
    STATIC("Static", "Keep the same rep targets each week and add load as you get stronger."),
    LINEAR("Linear", "Gradually decrease rep targets and increase weights over the program."),
    REVERSE_LINEAR("Reverse Linear", "Gradually increase rep targets and build volume before bumping weight."),
    UNDULATING("Undulating", "Rotate heavy, moderate, and higher-rep days across your micro-cycle.")
}

enum class RirCycling(val displayName: String, val description: String) {
    STATIC("Static", "Keep the same target RIR from week to week."),
    VARIED("Varied", "Progressively lower RIR week to week as the block builds intensity.")
}

enum class SetRirPattern(val displayName: String, val description: String) {
    AUTO("No preference", "Let Forge choose a recommended set-to-set RIR ramp for each exercise."),
    STATIC("Static", "Maintain a consistent level of effort across all working sets."),
    INCREASING("Increasing", "Push the first set hardest and back off slightly on subsequent sets."),
    DECREASING("Decreasing", "Work progressively closer to failure from set to set as fatigue builds.")
}

enum class MovementPattern(val displayName: String) {
    HORIZONTAL_PUSH("Horizontal Push"),
    VERTICAL_PUSH("Vertical Push"),
    HORIZONTAL_PULL("Horizontal Pull"),
    VERTICAL_PULL("Vertical Pull"),
    SQUAT("Knee Dominant / Squat"),
    HINGE("Hip Hinge"),
    LUNGE("Unilateral Leg"),
    ISOLATION_UPPER("Upper Isolation"),
    ISOLATION_LOWER("Lower Isolation"),
    CORE("Core / Trunk"),
    CARDIO_LISS("Cardio · Zone 2"),
    CARDIO_HIIT("Cardio · Intervals");

    val isCardio: Boolean
        get() = this == CARDIO_LISS || this == CARDIO_HIIT
}

enum class EquipmentType(val displayName: String) {
    BARBELL("Barbell"),
    DUMBBELL("Dumbbell"),
    CABLE("Cable"),
    MACHINE("Machine"),
    BODYWEIGHT("Bodyweight"),
    KETTLEBELL("Kettlebell"),
    BAND("Resistance Band")
}

enum class EquipmentCategory(val displayName: String) {
    FREE_WEIGHTS("Free Weights"),
    LOADABLE_BARS("Loadable Bars"),
    BANDS_BODYWEIGHT("Bands & Body Weights"),
    BENCHES_RACKS("Benches & Racks"),
    CABLE_MACHINES("Cable Machines"),
    PLATE_LOADED("Plate-Loaded Machines"),
    PIN_LOADED("Pin-Loaded Machines"),
    CARDIO("Cardio"),
    OTHER("Other")
}

enum class SetType(val shortLabel: String, val displayName: String, val countsTowardVolume: Boolean) {
    NORMAL("1", "Working", true),
    WARMUP("W", "Warm-up", false),
    DROP("D", "Drop Set", true),
    MYOREP("M", "Myo-Rep", true),
    REST_PAUSE("R", "Rest-Pause", true),
    FAILURE("F", "To Failure", true)
}

enum class Side(val shortLabel: String) {
    BOTH("Both"),
    LEFT("L"),
    RIGHT("R")
}

enum class WeightUnit(val symbol: String) {
    LB("lb"),
    KG("kg")
}

/**
 * Athlete training aspiration chosen during Coach Intro or Program Builder.
 * Automatically configures science-backed defaults (goal, rep ranges, density, and muscle priorities).
 */
enum class TrainingArchetype(
    val displayName: String,
    val shortLabel: String,
    val subtitle: String,
    val coachingStyleNote: String,
    val defaultGoal: TrainingGoal,
    val defaultDensity: TrainingDensity,
    val defaultProgression: ProgressionScheme,
    val emphasizedMuscles: Set<MuscleGroup>
) {
    BODYBUILDER(
        displayName = "Bodybuilder",
        shortLabel = "Bodybuilder",
        subtitle = "Maximize muscle size, symmetry & detail across all 22 muscle groups.",
        coachingStyleNote = "Focus on controlled eccentrics, 8–15 rep hypertrophy sets, and balanced weekly volume.",
        defaultGoal = TrainingGoal.HYPERTROPHY,
        defaultDensity = TrainingDensity.MODERATE,
        defaultProgression = ProgressionScheme.STATIC,
        emphasizedMuscles = setOf(
            MuscleGroup.CHEST,
            MuscleGroup.SIDE_DELTS,
            MuscleGroup.LATS,
            MuscleGroup.QUADS,
            MuscleGroup.BICEPS,
            MuscleGroup.TRICEPS
        )
    ),
    ATHLETE(
        displayName = "Athlete",
        shortLabel = "Athlete",
        subtitle = "Build explosive power, unilateral stability, speed & athletic conditioning.",
        coachingStyleNote = "Prioritize crisp bar speed, single-leg stability, posterior chain power, and clean recovery.",
        defaultGoal = TrainingGoal.BALANCED,
        defaultDensity = TrainingDensity.MODERATE,
        defaultProgression = ProgressionScheme.UNDULATING,
        emphasizedMuscles = setOf(
            MuscleGroup.GLUTES,
            MuscleGroup.HAMSTRINGS,
            MuscleGroup.QUADS,
            MuscleGroup.ABS,
            MuscleGroup.UPPER_BACK
        )
    ),
    COMBAT_ATHLETE(
        displayName = "Combat Athlete",
        shortLabel = "Combat",
        subtitle = "Train for MMA, boxing, BJJ or wrestling: neck, grip, rotational core & stamina.",
        coachingStyleNote = "Leave 2–3 RIR on heavy compounds so you stay sharp for sparring while fortifying neck, obliques, serratus & grip.",
        defaultGoal = TrainingGoal.BALANCED,
        defaultDensity = TrainingDensity.MODERATELY_HIGH,
        defaultProgression = ProgressionScheme.UNDULATING,
        emphasizedMuscles = setOf(
            MuscleGroup.NECK,
            MuscleGroup.OBLIQUES,
            MuscleGroup.SERRATUS,
            MuscleGroup.FOREARMS,
            MuscleGroup.ABS,
            MuscleGroup.LATS
        )
    ),
    STRENGTH_POWERLIFTER(
        displayName = "Strength / Powerlifter",
        shortLabel = "Strength",
        subtitle = "Drive maximal barbell strength on big compounds with structured progression.",
        coachingStyleNote = "Take full rests (2–4 min) on primary barbell sets, track bar speed, and add load methodically.",
        defaultGoal = TrainingGoal.STRENGTH,
        defaultDensity = TrainingDensity.MODERATELY_LOW,
        defaultProgression = ProgressionScheme.LINEAR,
        emphasizedMuscles = setOf(
            MuscleGroup.QUADS,
            MuscleGroup.GLUTES,
            MuscleGroup.LOWER_BACK,
            MuscleGroup.CHEST,
            MuscleGroup.UPPER_BACK
        )
    ),
    HYBRID_FITNESS(
        displayName = "Hybrid & Longevity",
        shortLabel = "Hybrid",
        subtitle = "Time-efficient strength, heart-health cardio & durable joints for daily life.",
        coachingStyleNote = "Pair 3–4 focused lifting days with Zone 2 cardio and consistent daily steps for sustainable results.",
        defaultGoal = TrainingGoal.BALANCED,
        defaultDensity = TrainingDensity.MODERATE,
        defaultProgression = ProgressionScheme.STATIC,
        emphasizedMuscles = setOf(
            MuscleGroup.UPPER_BACK,
            MuscleGroup.GLUTES,
            MuscleGroup.ABS,
            MuscleGroup.CHEST
        )
    )
}

/**
 * User-selectable AI Coach backend mode with transparent pros & cons.
 */
enum class CoachEngineMode(
    val displayName: String,
    val shortBadge: String,
    val tagline: String,
    val isRecommended: Boolean,
    val pros: List<String>,
    val cons: List<String>
) {
    OFFLINE_SMART(
        displayName = "100% Offline Smart Coach",
        shortBadge = "Offline Smart",
        tagline = "Instant coaching powered directly by your workouts, 22-muscle map & goals.",
        isRecommended = true,
        pros = listOf(
            "Works anywhere with zero internet (basement gyms, flights)",
            "100% private — zero data ever leaves your phone",
            "Instant replies with direct buttons to start workouts & adjust plans",
            "Zero API keys or subscription fees"
        ),
        cons = listOf(
            "Uses guided coaching intelligence rather than open-ended essay chat",
            "Best for training, volume, warm-ups & goal-weight guidance"
        )
    ),
    ON_DEVICE_NANO(
        displayName = "On-Device Gemini Nano",
        shortBadge = "Gemini Nano",
        tagline = "Private local AI powered by Android AICore right on supported phones.",
        isRecommended = false,
        pros = listOf(
            "Runs privately on your device with no cloud fees",
            "Works offline once the on-device model is downloaded",
            "Automatically falls back to Offline Smart Coach if unavailable"
        ),
        cons = listOf(
            "Only supported on select newer flagship Android devices with AICore",
            "Smaller context window than full cloud models"
        )
    ),
    CLOUD_GEMINI(
        displayName = "In-App Cloud AI (Gemini / OpenAI / Claude)",
        shortBadge = "Cloud AI",
        tagline = "Full conversational AI right inside Forge Evolution using your own API key.",
        isRecommended = false,
        pros = listOf(
            "Runs 100% inside Forge Evolution — never leaves the app",
            "Works with Google Gemini (free tier available), OpenAI (ChatGPT), or Claude API keys",
            "Remembers your conversation and uses your live stats, goal weight & workout plan",
            "Automatically falls back to Offline Smart Coach if you lose signal"
        ),
        cons = listOf(
            "Requires an internet connection to reach the AI provider",
            "Sends your chat + training summary to your chosen AI provider",
            "Requires pasting your own API key (free Gemini keys available via Google AI Studio)"
        )
    )
}

/**
 * Supported Cloud AI API providers that run directly inside Forge Evolution.
 */
enum class CloudAiProvider(
    val displayName: String,
    val shortName: String,
    val keyHint: String,
    val keyPortalUrl: String,
    val keyPortalLabel: String
) {
    GEMINI(
        displayName = "Google Gemini",
        shortName = "Gemini",
        keyHint = "AQ... or AIza...",
        keyPortalUrl = "https://aistudio.google.com/apikey",
        keyPortalLabel = "Get free Gemini key"
    ),
    OPENAI(
        displayName = "OpenAI (ChatGPT)",
        shortName = "OpenAI",
        keyHint = "sk-...",
        keyPortalUrl = "https://platform.openai.com/api-keys",
        keyPortalLabel = "OpenAI API keys"
    ),
    ANTHROPIC(
        displayName = "Anthropic (Claude)",
        shortName = "Claude",
        keyHint = "sk-ant-...",
        keyPortalUrl = "https://console.anthropic.com/settings/keys",
        keyPortalLabel = "Anthropic API keys"
    );

    companion object {
        fun fromKey(key: String?): CloudAiProvider =
            entries.firstOrNull { it.name == key } ?: GEMINI

        /**
         * Auto-detects the most likely provider from a pasted API key prefix so users
         * don't get stuck if they paste an OpenAI or Claude key while Gemini is selected.
         */
        fun detectFromApiKey(apiKey: String): CloudAiProvider? {
            val trimmed = apiKey.trim()
            return when {
                trimmed.startsWith("AQ.") || trimmed.startsWith("AIza") -> GEMINI
                trimmed.startsWith("sk-ant-") -> ANTHROPIC
                trimmed.startsWith("sk-") -> OPENAI
                else -> null
            }
        }
    }
}

/**
 * Browser-style time ranges for deleting saved Forge Coach conversation history.
 */
enum class CoachHistoryClearRange(
    val displayName: String,
    val subtitle: String,
    val windowMillis: Long? // null = All time
) {
    LAST_HOUR(
        displayName = "Last hour",
        subtitle = "Delete messages from the past 60 minutes",
        windowMillis = 60L * 60L * 1000L
    ),
    LAST_24_HOURS(
        displayName = "Last 24 hours",
        subtitle = "Delete conversations from today",
        windowMillis = 24L * 60L * 60L * 1000L
    ),
    LAST_7_DAYS(
        displayName = "Last 7 days",
        subtitle = "Delete conversations from the past week",
        windowMillis = 7L * 24L * 60L * 60L * 1000L
    ),
    LAST_30_DAYS(
        displayName = "Last 30 days",
        subtitle = "Delete conversations from the past month",
        windowMillis = 30L * 24L * 60L * 60L * 1000L
    ),
    ALL_TIME(
        displayName = "All time",
        subtitle = "Clear your entire Forge Coach history",
        windowMillis = null
    )
}
