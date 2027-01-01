package com.fourleaftime.forgeevolution.ui

enum class DashboardLayoutMode(
    val displayName: String,
    val description: String
) {
    GRID("Split Deck", "Dual beveled telemetry panels side-by-side"),
    LIST("Compact Strip", "Ultra-slim horizontal readout rows"),
    FOCUS("Telemetry Feed", "Spacious full-width beveled Forge panels")
}

enum class DashboardHeroStyle(val displayName: String) {
    RINGS("Segmented Deck"),
    BARS("Instrument Strip")
}

enum class DashboardModuleId(
    val displayName: String,
    val description: String
) {
    WEEKLY_PROGRESS("Weekly Telemetry", "3 customizable segmented progress gauges"),
    ACTIVE_PROGRAM("Session Launchpad", "Quick-launch today's workout & cycle days"),
    INSIGHTS("Training Analytics", "Recent workout sets & weight trend"),
    HABITS("30-Day Cadence", "Weigh-in & workout consistency grids"),
    BODY_METRICS("Body Telemetry", "Scale weight & visual body fat estimate"),
    MUSCLE_GROUPS("Muscle Atlas", "7-day fractional volume per muscle"),
    EXERCISES("Key Lifts", "Targets on your top program lifts"),
    WEEKLY_TONNAGE("Activity & Load", "7-day tonnage & steps telemetry")
}

/**
 * Any metric a lifter can pin to one of the 3 Weekly Tracker slots (Left, Center Hero, Right).
 * Workout metrics auto-update from logged sessions; lifestyle/cardio metrics support 1-tap quick logging
 * stored 100% locally in Room (BodyMeasurementEntity).
 */
enum class WeeklyTrackerMetric(
    val displayName: String,
    val shortLabel: String,
    val metricStorageKey: String?,
    val unitLabel: String,
    val defaultTarget: Float,
    val quickPresets: List<Float> = emptyList(),
    val isInteger: Boolean = true
) {
    SETS("Working Sets", "Sets", null, "sets", 42f),
    MUSCLES("Muscles Hit", "Muscles", null, "muscles", 14f),
    EXERCISES("Exercises", "Exercises", null, "lifts", 12f),
    WORKOUTS("Workouts", "Workouts", null, "sessions", 4f),
    TONNAGE("Weekly Tonnage", "Volume", null, "k", 50f, isInteger = false),
    STEPS("Steps", "Steps", "STEPS", "steps", 70_000f, quickPresets = listOf(2_500f, 5_000f, 10_000f)),
    DISTANCE("Miles / Distance", "Miles", "DISTANCE_MI", "mi", 15f, quickPresets = listOf(1f, 3f, 5f), isInteger = false),
    CARDIO_MIN("Cardio Minutes", "Cardio", "CARDIO_MIN", "min", 150f, quickPresets = listOf(15f, 30f, 45f)),
    SLEEP_HRS("Sleep Hours", "Sleep", "SLEEP_HRS", "hrs", 56f, quickPresets = listOf(7f, 8f, 9f), isInteger = false),
    WATER_OZ("Hydration", "Water", "WATER_OZ", "oz", 700f, quickPresets = listOf(16f, 32f, 64f)),
    PROTEIN_DAYS("Protein Goal Days", "Protein", "PROTEIN_DAY", "days", 7f, quickPresets = listOf(1f)),
    MOBILITY_MIN("Mobility / Stretch", "Mobility", "MOBILITY_MIN", "min", 60f, quickPresets = listOf(10f, 15f, 20f)),
    WEIGH_INS("Weigh-Ins", "Weigh-Ins", "WEIGHT", "days", 7f);

    val isQuickLoggable: Boolean get() = metricStorageKey != null && this != WEIGH_INS
}

data class WeeklyTrackerSlot(
    val metric: WeeklyTrackerMetric,
    val customTarget: Float? = null
)

data class DashboardConfig(
    val layoutMode: DashboardLayoutMode = DashboardLayoutMode.FOCUS,
    val heroStyle: DashboardHeroStyle = DashboardHeroStyle.RINGS,
    val moduleOrder: List<DashboardModuleId> = defaultModuleOrder(),
    val hiddenModules: Set<DashboardModuleId> = defaultHiddenModules(),
    val weeklySlots: List<WeeklyTrackerSlot> = defaultWeeklySlots()
) {
    val visibleModules: List<DashboardModuleId>
        get() = moduleOrder.filter { it !in hiddenModules }

    val isSimpleView: Boolean
        get() = hiddenModules.containsAll(defaultHiddenModules())

    fun toSimpleView(): DashboardConfig = copy(
        layoutMode = DashboardLayoutMode.FOCUS,
        moduleOrder = defaultModuleOrder(),
        hiddenModules = defaultHiddenModules()
    )

    fun toFullView(): DashboardConfig = copy(
        hiddenModules = emptySet()
    )

    fun toggleModule(id: DashboardModuleId): DashboardConfig {
        val nextHidden = if (id in hiddenModules) hiddenModules - id else hiddenModules + id
        return copy(hiddenModules = nextHidden)
    }

    fun moveModule(id: DashboardModuleId, delta: Int): DashboardConfig {
        val list = moduleOrder.toMutableList()
        val index = list.indexOf(id)
        if (index == -1) return this
        val target = (index + delta).coerceIn(0, list.lastIndex)
        if (target == index) return this
        val item = list.removeAt(index)
        list.add(target, item)
        return copy(moduleOrder = list)
    }

    fun updateWeeklySlot(slotIndex: Int, metric: WeeklyTrackerMetric, customTarget: Float? = null): DashboardConfig {
        if (slotIndex !in 0..2) return this
        val normalized = if (weeklySlots.size == 3) weeklySlots.toMutableList() else defaultWeeklySlots().toMutableList()
        normalized[slotIndex] = WeeklyTrackerSlot(metric = metric, customTarget = customTarget)
        return copy(weeklySlots = normalized)
    }

    fun serialize(): String {
        val orderCsv = moduleOrder.joinToString(",") { it.name }
        val hiddenCsv = hiddenModules.joinToString(",") { it.name }
        val slotsCsv = weeklySlots.take(3).joinToString(",") { slot ->
            val t = slot.customTarget?.toString() ?: ""
            "${slot.metric.name}:$t"
        }
        return "${layoutMode.name}|${heroStyle.name}|$orderCsv|$hiddenCsv|$slotsCsv"
    }

    companion object {
        fun defaultModuleOrder(): List<DashboardModuleId> = listOf(
            DashboardModuleId.ACTIVE_PROGRAM,
            DashboardModuleId.WEEKLY_PROGRESS,
            DashboardModuleId.MUSCLE_GROUPS,
            DashboardModuleId.BODY_METRICS,
            DashboardModuleId.INSIGHTS,
            DashboardModuleId.HABITS,
            DashboardModuleId.EXERCISES,
            DashboardModuleId.WEEKLY_TONNAGE
        )

        fun defaultHiddenModules(): Set<DashboardModuleId> = setOf(
            DashboardModuleId.INSIGHTS,
            DashboardModuleId.HABITS,
            DashboardModuleId.EXERCISES,
            DashboardModuleId.WEEKLY_TONNAGE
        )

        fun defaultWeeklySlots(): List<WeeklyTrackerSlot> = listOf(
            WeeklyTrackerSlot(WeeklyTrackerMetric.MUSCLES),
            WeeklyTrackerSlot(WeeklyTrackerMetric.SETS),
            WeeklyTrackerSlot(WeeklyTrackerMetric.EXERCISES)
        )

        fun deserialize(raw: String?): DashboardConfig {
            if (raw.isNullOrBlank()) return DashboardConfig()
            val parts = raw.split("|")
            if (parts.size < 4) return DashboardConfig()
            val layout = runCatching { DashboardLayoutMode.valueOf(parts[0]) }
                .getOrDefault(DashboardLayoutMode.GRID)
            val hero = runCatching { DashboardHeroStyle.valueOf(parts[1]) }
                .getOrDefault(DashboardHeroStyle.RINGS)
            val parsedOrder = parts[2].split(",")
                .mapNotNull { name -> runCatching { DashboardModuleId.valueOf(name) }.getOrNull() }
                .distinct()
            val completeOrder = parsedOrder + DashboardModuleId.entries.filter { it !in parsedOrder }
            val hidden = parts[3].split(",")
                .mapNotNull { name -> runCatching { DashboardModuleId.valueOf(name) }.getOrNull() }
                .toSet()

            val parsedSlots = parts.getOrNull(4)
                ?.split(",")
                ?.mapNotNull { token ->
                    val segs = token.split(":")
                    val metric = runCatching { WeeklyTrackerMetric.valueOf(segs[0]) }.getOrNull()
                        ?: return@mapNotNull null
                    val target = segs.getOrNull(1)?.toFloatOrNull()?.takeIf { it > 0f }
                    WeeklyTrackerSlot(metric, target)
                }
                ?.take(3)
                .orEmpty()

            val finalSlots = if (parsedSlots.size == 3) parsedSlots else defaultWeeklySlots()

            return DashboardConfig(
                layoutMode = layout,
                heroStyle = hero,
                moduleOrder = completeOrder,
                hiddenModules = hidden,
                weeklySlots = finalSlots
            )
        }
    }
}
