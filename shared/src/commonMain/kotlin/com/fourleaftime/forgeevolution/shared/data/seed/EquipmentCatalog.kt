package com.fourleaftime.forgeevolution.shared.data.seed

import com.fourleaftime.forgeevolution.shared.model.EquipmentCategory
import com.fourleaftime.forgeevolution.shared.model.EquipmentType

enum class EquipmentEditableKind(val actionLabel: String) {
    WEIGHTS("Edit Weights"),
    BASE_WEIGHT("Edit Base Weight"),
    MACHINE("Edit Machine"),
    INVENTORY("Edit Inventory"),
    NONE("")
}

data class EquipmentItemSpec(
    val id: String,
    val name: String,
    val category: EquipmentCategory,
    val equipmentType: EquipmentType,
    val defaultSummary: String,
    val editableKind: EquipmentEditableKind = EquipmentEditableKind.NONE,
    val defaultBaseWeightLb: Float = 0f,
    val defaultIncrementLb: Float = 5f,
    val defaultMaxWeightLb: Float = 0f
)

data class EquipmentOverride(
    val baseWeightLb: Float? = null,
    val incrementLb: Float? = null,
    val maxWeightLb: Float? = null,
    val customNote: String? = null
)

object EquipmentCatalog {

    val allItems: List<EquipmentItemSpec> = listOf(
        // FREE WEIGHTS
        EquipmentItemSpec("bumper_plates", "Bumper Plates", EquipmentCategory.FREE_WEIGHTS, EquipmentType.BARBELL, "10 lb, 15 lb, 25 lb, 35 lb, 45 lb", EquipmentEditableKind.WEIGHTS, defaultIncrementLb = 5f),
        EquipmentItemSpec("weight_plates", "Weight Plates", EquipmentCategory.FREE_WEIGHTS, EquipmentType.BARBELL, "2.5 lb, 5 lb, 10 lb, 25 lb, 35 lb, 45 lb", EquipmentEditableKind.WEIGHTS, defaultIncrementLb = 2.5f),
        EquipmentItemSpec("dumbbells", "Dumbbells", EquipmentCategory.FREE_WEIGHTS, EquipmentType.DUMBBELL, "5–100 lb, 5 lb increments", EquipmentEditableKind.WEIGHTS, defaultIncrementLb = 5f, defaultMaxWeightLb = 100f),
        EquipmentItemSpec("kettlebells", "Kettlebells", EquipmentCategory.FREE_WEIGHTS, EquipmentType.KETTLEBELL, "10–70 lb, 5–10 lb increments", EquipmentEditableKind.WEIGHTS, defaultIncrementLb = 5f, defaultMaxWeightLb = 70f),
        EquipmentItemSpec("medicine_ball", "Medicine Ball", EquipmentCategory.FREE_WEIGHTS, EquipmentType.BODYWEIGHT, "6–20 lb", EquipmentEditableKind.WEIGHTS),

        // LOADABLE BARS
        EquipmentItemSpec("barbell", "Barbell", EquipmentCategory.LOADABLE_BARS, EquipmentType.BARBELL, "45 lb Olympic bar", EquipmentEditableKind.BASE_WEIGHT, defaultBaseWeightLb = 45f),
        EquipmentItemSpec("ez_bar", "EZ Curl Bar", EquipmentCategory.LOADABLE_BARS, EquipmentType.BARBELL, "20 lb", EquipmentEditableKind.BASE_WEIGHT, defaultBaseWeightLb = 20f),
        EquipmentItemSpec("trap_bar", "Open / Hex Trap Bar", EquipmentCategory.LOADABLE_BARS, EquipmentType.BARBELL, "55 lb", EquipmentEditableKind.BASE_WEIGHT, defaultBaseWeightLb = 55f),
        EquipmentItemSpec("ssb_bar", "Safety Squat Bar (SSB)", EquipmentCategory.LOADABLE_BARS, EquipmentType.BARBELL, "65 lb", EquipmentEditableKind.BASE_WEIGHT, defaultBaseWeightLb = 65f),
        EquipmentItemSpec("cambered_bar", "Cambered Squat / Bench Bar", EquipmentCategory.LOADABLE_BARS, EquipmentType.BARBELL, "45 lb", EquipmentEditableKind.BASE_WEIGHT, defaultBaseWeightLb = 45f),
        EquipmentItemSpec("axle_bar", "Axle Bar", EquipmentCategory.LOADABLE_BARS, EquipmentType.BARBELL, "35 lb", EquipmentEditableKind.BASE_WEIGHT, defaultBaseWeightLb = 35f),

        // BANDS & BODY WEIGHTS
        EquipmentItemSpec("long_bands", "Long Resistance Bands", EquipmentCategory.BANDS_BODYWEIGHT, EquipmentType.BAND, "Light, Medium, Heavy, Extra Heavy", EquipmentEditableKind.INVENTORY),
        EquipmentItemSpec("short_bands", "Short Mini Bands", EquipmentCategory.BANDS_BODYWEIGHT, EquipmentType.BAND, "Light, Medium, Heavy", EquipmentEditableKind.INVENTORY),
        EquipmentItemSpec("ankle_weights", "Ankle Weights", EquipmentCategory.BANDS_BODYWEIGHT, EquipmentType.BODYWEIGHT, "2.5–20 lb", EquipmentEditableKind.WEIGHTS),
        EquipmentItemSpec("weighted_vest", "Weighted Vest", EquipmentCategory.BANDS_BODYWEIGHT, EquipmentType.BODYWEIGHT, "10–60 lb", EquipmentEditableKind.WEIGHTS),
        EquipmentItemSpec("dip_belt", "Dip / Pull-Up Weight Belt", EquipmentCategory.BANDS_BODYWEIGHT, EquipmentType.BODYWEIGHT, "Loadable chain belt", EquipmentEditableKind.NONE),

        // BENCHES & RACKS
        EquipmentItemSpec("adjustable_bench", "Adjustable Bench", EquipmentCategory.BENCHES_RACKS, EquipmentType.DUMBBELL, "Flat, Incline & Decline"),
        EquipmentItemSpec("power_rack", "Power Rack / Squat Stand", EquipmentCategory.BENCHES_RACKS, EquipmentType.BARBELL, "Safeties & J-cups"),
        EquipmentItemSpec("pull_up_bar", "Multi-Grip Pull-Up Bar", EquipmentCategory.BENCHES_RACKS, EquipmentType.BODYWEIGHT, "Standard / Neutral / Wide"),
        EquipmentItemSpec("dip_station", "Dip Station / Captain's Chair", EquipmentCategory.BENCHES_RACKS, EquipmentType.BODYWEIGHT, "Parallel bars"),
        EquipmentItemSpec("preacher_bench", "Preacher Curl Bench", EquipmentCategory.BENCHES_RACKS, EquipmentType.BARBELL, "Fixed pad"),
        EquipmentItemSpec("hip_thrust_bench", "Hip Thrust Bench", EquipmentCategory.BENCHES_RACKS, EquipmentType.BARBELL, "16 in height"),
        EquipmentItemSpec("ghd_bench", "Glute Ham Developer (GHD)", EquipmentCategory.BENCHES_RACKS, EquipmentType.BODYWEIGHT, "Posterior chain bench"),
        EquipmentItemSpec("calf_block", "Calf Raise Block / Step", EquipmentCategory.BENCHES_RACKS, EquipmentType.BODYWEIGHT, "Elevated deficit"),
        EquipmentItemSpec("gymnastics_rings", "Gymnastics Rings / TRX", EquipmentCategory.BENCHES_RACKS, EquipmentType.BODYWEIGHT, "Suspension straps"),
        EquipmentItemSpec("landmine", "Landmine Attachment", EquipmentCategory.BENCHES_RACKS, EquipmentType.BARBELL, "Pivot sleeve"),
        EquipmentItemSpec("cable_attachments", "Cable Rope / Cuff Attachments", EquipmentCategory.BENCHES_RACKS, EquipmentType.CABLE, "Rope, V-bar, D-handles, cuffs"),

        // CABLE MACHINES
        EquipmentItemSpec("cable_tower", "Pin-Loaded Cable Machine", EquipmentCategory.CABLE_MACHINES, EquipmentType.CABLE, "5–200 lb, 10 lb increments", EquipmentEditableKind.MACHINE, defaultIncrementLb = 10f, defaultMaxWeightLb = 200f),
        EquipmentItemSpec("functional_trainer", "Dual-Stack Functional Trainer", EquipmentCategory.CABLE_MACHINES, EquipmentType.CABLE, "5–200 lb, 10 lb increments", EquipmentEditableKind.MACHINE, defaultIncrementLb = 10f, defaultMaxWeightLb = 200f),
        EquipmentItemSpec("cable_lat_pulldown", "Pin-Loaded Cable Lat Pulldown", EquipmentCategory.CABLE_MACHINES, EquipmentType.CABLE, "10–300 lb, 10 lb increments", EquipmentEditableKind.MACHINE, defaultIncrementLb = 10f, defaultMaxWeightLb = 300f),
        EquipmentItemSpec("cable_seated_row", "Pin-Loaded Seated Cable Row", EquipmentCategory.CABLE_MACHINES, EquipmentType.CABLE, "10–300 lb, 10 lb increments", EquipmentEditableKind.MACHINE, defaultIncrementLb = 10f, defaultMaxWeightLb = 300f),

        // PLATE-LOADED MACHINES
        EquipmentItemSpec("plate_tbar_row", "Chest-Supported T-Bar Row", EquipmentCategory.PLATE_LOADED, EquipmentType.MACHINE, "25 lb base", EquipmentEditableKind.BASE_WEIGHT, defaultBaseWeightLb = 25f),
        EquipmentItemSpec("plate_hack_squat", "Plate-Loaded Hack Squat", EquipmentCategory.PLATE_LOADED, EquipmentType.MACHINE, "90 lb sled", EquipmentEditableKind.BASE_WEIGHT, defaultBaseWeightLb = 90f),
        EquipmentItemSpec("plate_leg_press", "45° Plate-Loaded Leg Press", EquipmentCategory.PLATE_LOADED, EquipmentType.MACHINE, "115 lb sled", EquipmentEditableKind.BASE_WEIGHT, defaultBaseWeightLb = 115f),
        EquipmentItemSpec("plate_pendulum_squat", "Pendulum Squat", EquipmentCategory.PLATE_LOADED, EquipmentType.MACHINE, "50 lb base", EquipmentEditableKind.BASE_WEIGHT, defaultBaseWeightLb = 50f),
        EquipmentItemSpec("plate_incline_press", "Plate-Loaded Incline Press", EquipmentCategory.PLATE_LOADED, EquipmentType.MACHINE, "20 lb base", EquipmentEditableKind.BASE_WEIGHT, defaultBaseWeightLb = 20f),
        EquipmentItemSpec("plate_high_low_row", "Plate-Loaded High / Low Row", EquipmentCategory.PLATE_LOADED, EquipmentType.MACHINE, "15 lb base", EquipmentEditableKind.BASE_WEIGHT, defaultBaseWeightLb = 15f),
        EquipmentItemSpec("plate_hip_thrust", "Plate-Loaded Hip Thrust Machine", EquipmentCategory.PLATE_LOADED, EquipmentType.MACHINE, "45 lb base", EquipmentEditableKind.BASE_WEIGHT, defaultBaseWeightLb = 45f),
        EquipmentItemSpec("plate_standing_calf", "Standing Calf Raise Machine", EquipmentCategory.PLATE_LOADED, EquipmentType.MACHINE, "30 lb base", EquipmentEditableKind.BASE_WEIGHT, defaultBaseWeightLb = 30f),
        EquipmentItemSpec("plate_seated_calf", "Seated Calf Raise Machine", EquipmentCategory.PLATE_LOADED, EquipmentType.MACHINE, "25 lb base", EquipmentEditableKind.BASE_WEIGHT, defaultBaseWeightLb = 25f),

        // PIN-LOADED MACHINES
        EquipmentItemSpec("pin_chest_press", "Pin-Loaded Chest Press", EquipmentCategory.PIN_LOADED, EquipmentType.MACHINE, "10–300 lb, 10 lb increments", EquipmentEditableKind.MACHINE, defaultIncrementLb = 10f, defaultMaxWeightLb = 300f),
        EquipmentItemSpec("pin_pec_deck", "Pin-Loaded Pec Deck / Reverse Fly", EquipmentCategory.PIN_LOADED, EquipmentType.MACHINE, "10–250 lb, 10 lb increments", EquipmentEditableKind.MACHINE, defaultIncrementLb = 10f, defaultMaxWeightLb = 250f),
        EquipmentItemSpec("pin_shoulder_press", "Pin-Loaded Shoulder Press", EquipmentCategory.PIN_LOADED, EquipmentType.MACHINE, "10–250 lb, 10 lb increments", EquipmentEditableKind.MACHINE, defaultIncrementLb = 10f, defaultMaxWeightLb = 250f),
        EquipmentItemSpec("pin_lateral_raise", "Seated Pin-Loaded Lateral Raise", EquipmentCategory.PIN_LOADED, EquipmentType.MACHINE, "5–180 lb, 10 lb increments", EquipmentEditableKind.MACHINE, defaultIncrementLb = 10f, defaultMaxWeightLb = 180f),
        EquipmentItemSpec("pin_leg_extension", "Pin-Loaded Leg Extension", EquipmentCategory.PIN_LOADED, EquipmentType.MACHINE, "10–300 lb, 10 lb increments", EquipmentEditableKind.MACHINE, defaultIncrementLb = 10f, defaultMaxWeightLb = 300f),
        EquipmentItemSpec("pin_seated_leg_curl", "Seated Pin-Loaded Leg Curl", EquipmentCategory.PIN_LOADED, EquipmentType.MACHINE, "10–300 lb, 10 lb increments", EquipmentEditableKind.MACHINE, defaultIncrementLb = 10f, defaultMaxWeightLb = 300f),
        EquipmentItemSpec("pin_lying_leg_curl", "Lying Pin-Loaded Leg Curl", EquipmentCategory.PIN_LOADED, EquipmentType.MACHINE, "10–250 lb, 10 lb increments", EquipmentEditableKind.MACHINE, defaultIncrementLb = 10f, defaultMaxWeightLb = 250f),
        EquipmentItemSpec("pin_hip_adductor", "Pin-Loaded Hip Adductor / Abductor", EquipmentCategory.PIN_LOADED, EquipmentType.MACHINE, "10–250 lb, 10 lb increments", EquipmentEditableKind.MACHINE, defaultIncrementLb = 10f, defaultMaxWeightLb = 250f),
        EquipmentItemSpec("pin_assisted_pullup", "Pin-Loaded Assisted Pull-Up / Dip", EquipmentCategory.PIN_LOADED, EquipmentType.MACHINE, "10–200 lb counterweight", EquipmentEditableKind.MACHINE, defaultIncrementLb = 10f, defaultMaxWeightLb = 200f),
        EquipmentItemSpec("pin_back_extension", "45° / Pin-Loaded Back Extension", EquipmentCategory.PIN_LOADED, EquipmentType.MACHINE, "10–250 lb, 10 lb increments", EquipmentEditableKind.MACHINE, defaultIncrementLb = 10f, defaultMaxWeightLb = 250f),

        // CARDIO
        EquipmentItemSpec("treadmill", "Treadmill", EquipmentCategory.CARDIO, EquipmentType.BODYWEIGHT, "Default"),
        EquipmentItemSpec("rowing_machine", "Rowing Machine", EquipmentCategory.CARDIO, EquipmentType.BODYWEIGHT, "Default"),
        EquipmentItemSpec("air_bike", "Air Bike / Stationary Bike", EquipmentCategory.CARDIO, EquipmentType.BODYWEIGHT, "Default"),
        EquipmentItemSpec("stair_climber", "Stair Climber", EquipmentCategory.CARDIO, EquipmentType.BODYWEIGHT, "Default"),
        EquipmentItemSpec("jump_rope", "Jump Rope", EquipmentCategory.CARDIO, EquipmentType.BODYWEIGHT, "Default"),

        // OTHER / HOME
        EquipmentItemSpec("chair_box", "Chair / Plyo Box", EquipmentCategory.OTHER, EquipmentType.BODYWEIGHT, "Household step or bench"),
        EquipmentItemSpec("sliders", "Furniture Sliders / Stability Ball", EquipmentCategory.OTHER, EquipmentType.BODYWEIGHT, "Floor hamstring & core work")
    )

    val byId: Map<String, EquipmentItemSpec> = allItems.associateBy { it.id }

    fun equipmentTypesForIds(ids: Set<String>): Set<EquipmentType> {
        val mapped = ids.mapNotNull { byId[it]?.equipmentType }.toMutableSet()
        mapped += EquipmentType.BODYWEIGHT
        return mapped
    }

    fun defaultIdsForPreset(presetName: String): Set<String> = when (presetName) {
        "EVERYTHING" -> allItems.map { it.id }.toSet()

        "COMMERCIAL" -> setOf(
            "weight_plates", "bumper_plates", "dumbbells", "kettlebells",
            "barbell", "ez_bar", "long_bands", "dip_belt",
            "adjustable_bench", "power_rack", "pull_up_bar", "dip_station",
            "preacher_bench", "calf_block", "cable_attachments",
            "cable_tower", "functional_trainer", "cable_lat_pulldown", "cable_seated_row",
            "plate_tbar_row", "plate_hack_squat", "plate_leg_press", "plate_incline_press",
            "plate_standing_calf", "plate_seated_calf",
            "pin_chest_press", "pin_pec_deck", "pin_shoulder_press", "pin_lateral_raise",
            "pin_leg_extension", "pin_seated_leg_curl", "pin_lying_leg_curl",
            "pin_hip_adductor", "pin_assisted_pullup", "pin_back_extension",
            "treadmill", "stair_climber", "air_bike"
        )

        "WAREHOUSE" -> setOf(
            "weight_plates", "bumper_plates", "dumbbells", "kettlebells",
            "barbell", "ez_bar", "trap_bar", "ssb_bar", "cambered_bar", "axle_bar",
            "long_bands", "dip_belt", "adjustable_bench", "power_rack", "pull_up_bar",
            "dip_station", "preacher_bench", "hip_thrust_bench", "ghd_bench", "calf_block",
            "landmine", "cable_attachments", "cable_tower", "cable_lat_pulldown", "cable_seated_row",
            "plate_tbar_row", "plate_hack_squat", "plate_leg_press", "plate_pendulum_squat",
            "plate_incline_press", "plate_high_low_row", "plate_hip_thrust",
            "plate_standing_calf", "plate_seated_calf",
            "pin_leg_extension", "pin_seated_leg_curl", "pin_lying_leg_curl", "pin_pec_deck",
            "rowing_machine", "air_bike"
        )

        "LOCAL" -> setOf(
            "weight_plates", "dumbbells", "barbell", "ez_bar",
            "adjustable_bench", "power_rack", "pull_up_bar", "dip_station", "cable_attachments",
            "cable_tower", "cable_lat_pulldown", "cable_seated_row",
            "plate_leg_press", "plate_standing_calf",
            "pin_chest_press", "pin_leg_extension", "pin_seated_leg_curl", "pin_pec_deck",
            "treadmill", "air_bike"
        )

        "GARAGE" -> setOf(
            "weight_plates", "bumper_plates", "dumbbells", "barbell", "ez_bar",
            "long_bands", "short_bands", "dip_belt",
            "adjustable_bench", "power_rack", "pull_up_bar", "dip_station",
            "calf_block", "landmine", "jump_rope"
        )

        "HOME" -> setOf(
            "dumbbells", "kettlebells", "long_bands", "short_bands",
            "adjustable_bench", "pull_up_bar", "calf_block", "chair_box", "sliders"
        )

        else -> setOf("chair_box") // BUILD YOUR OWN starts minimal
    }
}
