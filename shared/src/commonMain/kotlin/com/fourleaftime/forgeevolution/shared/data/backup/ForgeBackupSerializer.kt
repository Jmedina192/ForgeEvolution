package com.fourleaftime.forgeevolution.shared.data.backup

import com.fourleaftime.forgeevolution.shared.data.local.BodyMeasurementEntity
import com.fourleaftime.forgeevolution.shared.data.local.ExerciseEntity
import com.fourleaftime.forgeevolution.shared.data.local.ExerciseMuscleMapEntity
import com.fourleaftime.forgeevolution.shared.data.local.GymEquipmentPlateEntity
import com.fourleaftime.forgeevolution.shared.data.local.GymProfileEntity
import com.fourleaftime.forgeevolution.shared.data.local.LoggedSetEntity
import com.fourleaftime.forgeevolution.shared.data.local.MusclePriorityEntity
import com.fourleaftime.forgeevolution.shared.data.local.ProgramEntity
import com.fourleaftime.forgeevolution.shared.data.local.UserProfileEntity
import com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayEntity
import com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayExerciseEntity
import com.fourleaftime.forgeevolution.shared.data.local.WorkoutSessionEntity
import com.fourleaftime.forgeevolution.shared.domain.engine.ProgressionEngine
import com.fourleaftime.forgeevolution.shared.model.BiologicalSex
import com.fourleaftime.forgeevolution.shared.model.CardioExperience
import com.fourleaftime.forgeevolution.shared.model.EquipmentType
import com.fourleaftime.forgeevolution.shared.model.ExperienceLevel
import com.fourleaftime.forgeevolution.shared.model.MovementPattern
import com.fourleaftime.forgeevolution.shared.model.MusclePriority
import com.fourleaftime.forgeevolution.shared.model.ProgressionScheme
import com.fourleaftime.forgeevolution.shared.model.RirCycling
import com.fourleaftime.forgeevolution.shared.model.SetRirPattern
import com.fourleaftime.forgeevolution.shared.model.SetType
import com.fourleaftime.forgeevolution.shared.model.Side
import com.fourleaftime.forgeevolution.shared.model.TrainingDensity
import com.fourleaftime.forgeevolution.shared.model.TrainingGoal
import com.fourleaftime.forgeevolution.shared.model.WeightUnit
import kotlin.math.roundToInt

data class ForgeBackupSnapshot(
    val schemaVersion: Int = 3,
    val exportedAtEpoch: Long,
    val userProfile: UserProfileEntity?,
    val musclePriorities: List<MusclePriorityEntity>,
    val exercises: List<ExerciseEntity>,
    val exerciseMuscleMaps: List<ExerciseMuscleMapEntity>,
    val gymProfiles: List<GymProfileEntity>,
    val gymPlates: List<GymEquipmentPlateEntity>,
    val programs: List<ProgramEntity>,
    val workoutDays: List<WorkoutDayEntity>,
    val workoutDayExercises: List<WorkoutDayExerciseEntity>,
    val workoutSessions: List<WorkoutSessionEntity>,
    val loggedSets: List<LoggedSetEntity>,
    val bodyMeasurements: List<BodyMeasurementEntity>
)

/**
 * Pure Kotlin Multiplatform JSON Backup / Restore & RFC-4180 CSV Exporter.
 * Zero reflection and zero external network dependencies.
 */
object ForgeBackupSerializer {

    fun toCsv(
        sessions: List<WorkoutSessionEntity>,
        sets: List<LoggedSetEntity>,
        exercisesById: Map<String, ExerciseEntity>
    ): String {
        val sessionsById = sessions.associateBy { it.id }
        val sb = StringBuilder()
        sb.appendLine("session_id,session_start_epoch,session_title,exercise_id,exercise_name,set_order,set_type,weight,reps,rir,side,est_1rm,completed")
        sets.forEach { set ->
            val session = sessionsById[set.sessionId]
            val exName = exercisesById[set.exerciseId]?.name ?: set.exerciseId
            val e1rm = if (set.setType.countsTowardVolume && set.weight > 0f && set.reps > 0) {
                (ProgressionEngine.estimateOneRepMax(set.weight, set.reps, set.rir) * 10f).roundToInt() / 10f
            } else 0f
            sb.append(set.sessionId).append(',')
            sb.append(session?.startTimeEpoch ?: 0L).append(',')
            sb.append(csvEscape(session?.title ?: "Session")).append(',')
            sb.append(csvEscape(set.exerciseId)).append(',')
            sb.append(csvEscape(exName)).append(',')
            sb.append(set.setOrder).append(',')
            sb.append(set.setType.name).append(',')
            sb.append(set.weight).append(',')
            sb.append(set.reps).append(',')
            sb.append(set.rir?.toString() ?: "").append(',')
            sb.append(set.side.name).append(',')
            sb.append(e1rm).append(',')
            sb.append(set.isCompleted)
            sb.appendLine()
        }
        return sb.toString()
    }

    fun toJson(snapshot: ForgeBackupSnapshot): String {
        val sb = StringBuilder()
        sb.append("{\n")
        sb.append("  \"app\": \"ForgeEvolution\",\n")
        sb.append("  \"schemaVersion\": ${snapshot.schemaVersion},\n")
        sb.append("  \"exportedAtEpoch\": ${snapshot.exportedAtEpoch},\n")
        sb.append("  \"userProfile\": ${snapshot.userProfile?.let { profileToJson(it) } ?: "null"},\n")
        sb.append("  \"musclePriorities\": [\n")
        snapshot.musclePriorities.forEachIndexed { i, mp ->
            sb.append("    {\"muscleGroup\":${js(mp.muscleGroup)},\"priority\":${js(mp.priority.name)}}")
            if (i < snapshot.musclePriorities.lastIndex) sb.append(',')
            sb.append('\n')
        }
        sb.append("  ],\n")

        sb.append("  \"customExercises\": [\n")
        val customEx = snapshot.exercises.filter { it.isCustom }
        customEx.forEachIndexed { i, e ->
            sb.append("    {\"id\":${js(e.id)},\"name\":${js(e.name)},\"movementPattern\":${js(e.movementPattern.name)},\"equipmentType\":${js(e.equipmentType.name)},\"isUnilateral\":${e.isUnilateral},\"formCues\":${js(e.formCues)},\"isCustom\":true}")
            if (i < customEx.lastIndex) sb.append(',')
            sb.append('\n')
        }
        sb.append("  ],\n")

        sb.append("  \"gymProfiles\": [\n")
        snapshot.gymProfiles.forEachIndexed { i, g ->
            sb.append("    {\"id\":${g.id},\"name\":${js(g.name)},\"presetType\":${js(g.presetType)},\"iconKey\":${js(g.iconKey)},\"availableBarbellWeight\":${g.availableBarbellWeight},\"minWeightIncrement\":${g.minWeightIncrement},\"unit\":${js(g.unit.name)},\"availableEquipmentCsv\":${js(g.availableEquipmentCsv)},\"equipmentItemsCsv\":${js(g.equipmentItemsCsv)},\"isDefault\":${g.isDefault}}")
            if (i < snapshot.gymProfiles.lastIndex) sb.append(',')
            sb.append('\n')
        }
        sb.append("  ],\n")

        sb.append("  \"gymPlates\": [\n")
        snapshot.gymPlates.forEachIndexed { i, p ->
            sb.append("    {\"id\":${p.id},\"gymProfileId\":${p.gymProfileId},\"plateWeight\":${p.plateWeight},\"count\":${p.count}}")
            if (i < snapshot.gymPlates.lastIndex) sb.append(',')
            sb.append('\n')
        }
        sb.append("  ],\n")

        sb.append("  \"programs\": [\n")
        snapshot.programs.forEachIndexed { i, p ->
            sb.append("    {\"id\":${p.id},\"name\":${js(p.name)},\"goal\":${js(p.goal.name)},\"cycleLengthDays\":${p.cycleLengthDays},\"sessionDurationCapMinutes\":${p.sessionDurationCapMinutes},\"trainingDensity\":${js(p.trainingDensity.name)},\"progressionScheme\":${js(p.progressionScheme.name)},\"rirCycling\":${js(p.rirCycling.name)},\"setRirPattern\":${js(p.setRirPattern.name)},\"includeDeload\":${p.includeDeload},\"smartProgressionEnabled\":${p.smartProgressionEnabled},\"optimizedWarmupsEnabled\":${p.optimizedWarmupsEnabled},\"accentColorHex\":${js(p.accentColorHex)},\"iconKey\":${js(p.iconKey)},\"isActive\":${p.isActive}}")
            if (i < snapshot.programs.lastIndex) sb.append(',')
            sb.append('\n')
        }
        sb.append("  ],\n")

        sb.append("  \"workoutDays\": [\n")
        snapshot.workoutDays.forEachIndexed { i, d ->
            sb.append("    {\"id\":${d.id},\"programId\":${d.programId},\"dayOrder\":${d.dayOrder},\"name\":${js(d.name)},\"isRestDay\":${d.isRestDay},\"defaultGymProfileId\":${d.defaultGymProfileId ?: "null"}}")
            if (i < snapshot.workoutDays.lastIndex) sb.append(',')
            sb.append('\n')
        }
        sb.append("  ],\n")

        sb.append("  \"workoutDayExercises\": [\n")
        snapshot.workoutDayExercises.forEachIndexed { i, e ->
            sb.append("    {\"id\":${e.id},\"workoutDayId\":${e.workoutDayId},\"exerciseId\":${js(e.exerciseId)},\"sortOrder\":${e.sortOrder},\"targetSets\":${e.targetSets},\"repRangeMin\":${e.repRangeMin},\"repRangeMax\":${e.repRangeMax},\"targetRir\":${e.targetRir},\"setRirSequenceCsv\":${js(e.setRirSequenceCsv)},\"restSeconds\":${e.restSeconds}}")
            if (i < snapshot.workoutDayExercises.lastIndex) sb.append(',')
            sb.append('\n')
        }
        sb.append("  ],\n")

        sb.append("  \"workoutSessions\": [\n")
        snapshot.workoutSessions.forEachIndexed { i, s ->
            sb.append("    {\"id\":${s.id},\"workoutDayId\":${s.workoutDayId ?: "null"},\"gymProfileId\":${s.gymProfileId ?: "null"},\"title\":${js(s.title)},\"startTimeEpoch\":${s.startTimeEpoch},\"endTimeEpoch\":${s.endTimeEpoch ?: "null"},\"notes\":${js(s.notes)}}")
            if (i < snapshot.workoutSessions.lastIndex) sb.append(',')
            sb.append('\n')
        }
        sb.append("  ],\n")

        sb.append("  \"loggedSets\": [\n")
        snapshot.loggedSets.forEachIndexed { i, ls ->
            sb.append("    {\"id\":${ls.id},\"sessionId\":${ls.sessionId},\"exerciseId\":${js(ls.exerciseId)},\"setOrder\":${ls.setOrder},\"setType\":${js(ls.setType.name)},\"weight\":${ls.weight},\"reps\":${ls.reps},\"rir\":${ls.rir ?: "null"},\"side\":${js(ls.side.name)},\"isCompleted\":${ls.isCompleted}}")
            if (i < snapshot.loggedSets.lastIndex) sb.append(',')
            sb.append('\n')
        }
        sb.append("  ],\n")

        sb.append("  \"bodyMeasurements\": [\n")
        snapshot.bodyMeasurements.forEachIndexed { i, bm ->
            sb.append("    {\"id\":${bm.id},\"timestampEpoch\":${bm.timestampEpoch},\"metricType\":${js(bm.metricType)},\"value\":${bm.value},\"unit\":${js(bm.unit)}}")
            if (i < snapshot.bodyMeasurements.lastIndex) sb.append(',')
            sb.append('\n')
        }
        sb.append("  ]\n")
        sb.append("}")
        return sb.toString()
    }

    @Suppress("UNCHECKED_CAST")
    fun fromJson(rawJson: String): ForgeBackupSnapshot {
        val root = SimpleJsonParser(rawJson).parseValue() as? Map<String, Any?>
            ?: error("Invalid Forge Evolution backup file")
        require(root["app"] == "ForgeEvolution") { "File is not a Forge Evolution backup" }

        val profileMap = root["userProfile"] as? Map<String, Any?>
        val profile = profileMap?.let { m ->
            UserProfileEntity(
                id = 1,
                displayName = m.str("displayName", "Forge Athlete"),
                sex = enumOrDefault(m.str("sex"), BiologicalSex.UNSPECIFIED),
                birthYear = m.int("birthYear", 1995),
                birthMonth = m.int("birthMonth", 6),
                birthDay = m.int("birthDay", 15),
                heightCm = m.flt("heightCm", 178f),
                bodyWeightKg = m.flt("bodyWeightKg", 80f),
                bodyFatBracket = m.str("bodyFatBracket", "18-23%"),
                experienceLevel = enumOrDefault(m.str("experienceLevel"), ExperienceLevel.INTERMEDIATE),
                cardioExperience = enumOrDefault(m.str("cardioExperience"), CardioExperience.BEGINNER),
                preferredUnit = enumOrDefault(m.str("preferredUnit"), WeightUnit.LB),
                canDo5PullUps = m.bool("canDo5PullUps", true),
                canDo10PullUps = m.bool("canDo10PullUps", false),
                canDo10Dips = m.bool("canDo10Dips", true),
                canDo15PushUps = m.bool("canDo15PushUps", true),
                canBarbellBench = m.bool("canBarbellBench", true),
                canBarbellSquat = m.bool("canBarbellSquat", true),
                canBarbellOhp = m.bool("canBarbellOhp", true),
                hasCompletedOnboarding = m.bool("hasCompletedOnboarding", true),
                updatedAtEpoch = m.lng("updatedAtEpoch", 0L)
            )
        }

        val priorities = root.listOfMaps("musclePriorities").map { m ->
            MusclePriorityEntity(
                muscleGroup = m.str("muscleGroup"),
                priority = enumOrDefault(m.str("priority"), MusclePriority.NORMAL)
            )
        }

        val customExercises = root.listOfMaps("customExercises").map { m ->
            ExerciseEntity(
                id = m.str("id"),
                name = m.str("name"),
                movementPattern = enumOrDefault(m.str("movementPattern"), MovementPattern.ISOLATION_UPPER),
                equipmentType = enumOrDefault(m.str("equipmentType"), EquipmentType.DUMBBELL),
                isUnilateral = m.bool("isUnilateral", false),
                formCues = m.str("formCues"),
                isCustom = true
            )
        }

        val gyms = root.listOfMaps("gymProfiles").map { m ->
            GymProfileEntity(
                id = m.lng("id", 0L),
                name = m.str("name", "Gym"),
                presetType = m.str("presetType", "COMMERCIAL"),
                iconKey = m.str("iconKey", "fitness_center"),
                availableBarbellWeight = m.flt("availableBarbellWeight", 45f),
                minWeightIncrement = m.flt("minWeightIncrement", 5f),
                unit = enumOrDefault(m.str("unit"), WeightUnit.LB),
                availableEquipmentCsv = m.str("availableEquipmentCsv"),
                equipmentItemsCsv = m.str("equipmentItemsCsv"),
                isDefault = m.bool("isDefault", false)
            )
        }

        val plates = root.listOfMaps("gymPlates").map { m ->
            GymEquipmentPlateEntity(
                id = m.lng("id", 0L),
                gymProfileId = m.lng("gymProfileId", 0L),
                plateWeight = m.flt("plateWeight", 45f),
                count = m.int("count", 2)
            )
        }

        val programs = root.listOfMaps("programs").map { m ->
            ProgramEntity(
                id = m.lng("id", 0L),
                name = m.str("name", "Restored Program"),
                goal = enumOrDefault(m.str("goal"), TrainingGoal.HYPERTROPHY),
                cycleLengthDays = m.int("cycleLengthDays", 7),
                sessionDurationCapMinutes = m.int("sessionDurationCapMinutes", 60),
                trainingDensity = enumOrDefault(m.str("trainingDensity"), TrainingDensity.MODERATE),
                progressionScheme = enumOrDefault(m.str("progressionScheme"), ProgressionScheme.STATIC),
                rirCycling = enumOrDefault(m.str("rirCycling"), RirCycling.VARIED),
                setRirPattern = enumOrDefault(m.str("setRirPattern"), SetRirPattern.DECREASING),
                includeDeload = m.bool("includeDeload", true),
                smartProgressionEnabled = m.bool("smartProgressionEnabled", true),
                optimizedWarmupsEnabled = m.bool("optimizedWarmupsEnabled", true),
                accentColorHex = m.str("accentColorHex", "#F97316"),
                iconKey = m.str("iconKey", "fitness_center"),
                isActive = m.bool("isActive", false)
            )
        }

        val days = root.listOfMaps("workoutDays").map { m ->
            WorkoutDayEntity(
                id = m.lng("id", 0L),
                programId = m.lng("programId", 0L),
                dayOrder = m.int("dayOrder", 1),
                name = m.str("name", "Day"),
                isRestDay = m.bool("isRestDay", false),
                defaultGymProfileId = m.lngOrNull("defaultGymProfileId")
            )
        }

        val dayExercises = root.listOfMaps("workoutDayExercises").map { m ->
            WorkoutDayExerciseEntity(
                id = m.lng("id", 0L),
                workoutDayId = m.lng("workoutDayId", 0L),
                exerciseId = m.str("exerciseId"),
                sortOrder = m.int("sortOrder", 1),
                targetSets = m.int("targetSets", 3),
                repRangeMin = m.int("repRangeMin", 8),
                repRangeMax = m.int("repRangeMax", 12),
                targetRir = m.int("targetRir", 2),
                setRirSequenceCsv = m.str("setRirSequenceCsv"),
                restSeconds = m.int("restSeconds", 120)
            )
        }

        val sessions = root.listOfMaps("workoutSessions").map { m ->
            WorkoutSessionEntity(
                id = m.lng("id", 0L),
                workoutDayId = m.lngOrNull("workoutDayId"),
                gymProfileId = m.lngOrNull("gymProfileId"),
                title = m.str("title", "Workout"),
                startTimeEpoch = m.lng("startTimeEpoch", 0L),
                endTimeEpoch = m.lngOrNull("endTimeEpoch"),
                notes = m.str("notes")
            )
        }

        val loggedSets = root.listOfMaps("loggedSets").map { m ->
            LoggedSetEntity(
                id = m.lng("id", 0L),
                sessionId = m.lng("sessionId", 0L),
                exerciseId = m.str("exerciseId"),
                setOrder = m.int("setOrder", 1),
                setType = enumOrDefault(m.str("setType"), SetType.NORMAL),
                weight = m.flt("weight", 0f),
                reps = m.int("reps", 0),
                rir = m.intOrNull("rir"),
                side = enumOrDefault(m.str("side"), Side.BOTH),
                isCompleted = m.bool("isCompleted", false)
            )
        }

        val measurements = root.listOfMaps("bodyMeasurements").map { m ->
            BodyMeasurementEntity(
                id = m.lng("id", 0L),
                timestampEpoch = m.lng("timestampEpoch", 0L),
                metricType = m.str("metricType", "WEIGHT"),
                value = m.flt("value", 0f),
                unit = m.str("unit", "LB")
            )
        }

        return ForgeBackupSnapshot(
            schemaVersion = root.int("schemaVersion", 3),
            exportedAtEpoch = root.lng("exportedAtEpoch", 0L),
            userProfile = profile,
            musclePriorities = priorities,
            exercises = customExercises,
            exerciseMuscleMaps = emptyList(),
            gymProfiles = gyms,
            gymPlates = plates,
            programs = programs,
            workoutDays = days,
            workoutDayExercises = dayExercises,
            workoutSessions = sessions,
            loggedSets = loggedSets,
            bodyMeasurements = measurements
        )
    }

    private fun profileToJson(p: UserProfileEntity): String =
        "{\"displayName\":${js(p.displayName)},\"sex\":${js(p.sex.name)},\"birthYear\":${p.birthYear},\"birthMonth\":${p.birthMonth},\"birthDay\":${p.birthDay},\"heightCm\":${p.heightCm},\"bodyWeightKg\":${p.bodyWeightKg},\"bodyFatBracket\":${js(p.bodyFatBracket)},\"experienceLevel\":${js(p.experienceLevel.name)},\"cardioExperience\":${js(p.cardioExperience.name)},\"preferredUnit\":${js(p.preferredUnit.name)},\"canDo5PullUps\":${p.canDo5PullUps},\"canDo10PullUps\":${p.canDo10PullUps},\"canDo10Dips\":${p.canDo10Dips},\"canDo15PushUps\":${p.canDo15PushUps},\"canBarbellBench\":${p.canBarbellBench},\"canBarbellSquat\":${p.canBarbellSquat},\"canBarbellOhp\":${p.canBarbellOhp},\"hasCompletedOnboarding\":${p.hasCompletedOnboarding},\"updatedAtEpoch\":${p.updatedAtEpoch}}"

    private fun js(value: String): String {
        val escaped = buildString {
            for (c in value) {
                when (c) {
                    '\\' -> append("\\\\")
                    '"' -> append("\\\"")
                    '\n' -> append("\\n")
                    '\r' -> append("\\r")
                    '\t' -> append("\\t")
                    else -> append(c)
                }
            }
        }
        return "\"$escaped\""
    }

    private fun csvEscape(value: String): String {
        return if (value.contains(',') || value.contains('"') || value.contains('\n')) {
            "\"${value.replace("\"", "\"\"")}\""
        } else value
    }

    private inline fun <reified E : Enum<E>> enumOrDefault(name: String, default: E): E =
        enumValues<E>().firstOrNull { it.name == name } ?: default

    private fun Map<String, Any?>.str(key: String, default: String = ""): String =
        (this[key] as? String) ?: default

    private fun Map<String, Any?>.bool(key: String, default: Boolean): Boolean =
        (this[key] as? Boolean) ?: default

    private fun Map<String, Any?>.int(key: String, default: Int): Int =
        (this[key] as? Number)?.toInt() ?: default

    private fun Map<String, Any?>.intOrNull(key: String): Int? =
        (this[key] as? Number)?.toInt()

    private fun Map<String, Any?>.lng(key: String, default: Long): Long =
        (this[key] as? Number)?.toLong() ?: default

    private fun Map<String, Any?>.lngOrNull(key: String): Long? =
        (this[key] as? Number)?.toLong()

    private fun Map<String, Any?>.flt(key: String, default: Float): Float =
        (this[key] as? Number)?.toFloat() ?: default

    @Suppress("UNCHECKED_CAST")
    private fun Map<String, Any?>.listOfMaps(key: String): List<Map<String, Any?>> =
        (this[key] as? List<*>)?.mapNotNull { it as? Map<String, Any?> }.orEmpty()
}

private class SimpleJsonParser(private val src: String) {
    private var pos = 0

    fun parseValue(): Any? {
        skipWs()
        if (pos >= src.length) error("Unexpected end of JSON")
        return when (src[pos]) {
            '{' -> parseObject()
            '[' -> parseArray()
            '"' -> parseString()
            't' -> { expect("true"); true }
            'f' -> { expect("false"); false }
            'n' -> { expect("null"); null }
            else -> parseNumber()
        }
    }

    private fun parseObject(): Map<String, Any?> {
        pos++ // '{'
        val map = linkedMapOf<String, Any?>()
        skipWs()
        if (pos < src.length && src[pos] == '}') { pos++; return map }
        while (pos < src.length) {
            skipWs()
            val key = parseString()
            skipWs()
            if (pos >= src.length || src[pos] != ':') error("Expected ':' at $pos")
            pos++
            map[key] = parseValue()
            skipWs()
            if (pos < src.length && src[pos] == ',') { pos++; continue }
            if (pos < src.length && src[pos] == '}') { pos++; break }
            error("Expected ',' or '}' at $pos")
        }
        return map
    }

    private fun parseArray(): List<Any?> {
        pos++ // '['
        val list = mutableListOf<Any?>()
        skipWs()
        if (pos < src.length && src[pos] == ']') { pos++; return list }
        while (pos < src.length) {
            list += parseValue()
            skipWs()
            if (pos < src.length && src[pos] == ',') { pos++; continue }
            if (pos < src.length && src[pos] == ']') { pos++; break }
            error("Expected ',' or ']' at $pos")
        }
        return list
    }

    private fun parseString(): String {
        if (src[pos] != '"') error("Expected '\"' at $pos")
        pos++
        val sb = StringBuilder()
        while (pos < src.length) {
            val c = src[pos++]
            when (c) {
                '"' -> return sb.toString()
                '\\' -> {
                    val esc = src[pos++]
                    when (esc) {
                        '"', '\\', '/' -> sb.append(esc)
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        else -> sb.append(esc)
                    }
                }
                else -> sb.append(c)
            }
        }
        error("Unterminated string")
    }

    private fun parseNumber(): Number {
        val start = pos
        while (pos < src.length && src[pos] in "-+0123456789.eE") pos++
        val token = src.substring(start, pos)
        return if (token.contains('.') || token.contains('e') || token.contains('E')) {
            token.toDouble()
        } else {
            token.toLong()
        }
    }

    private fun expect(lit: String) {
        if (!src.startsWith(lit, pos)) error("Expected $lit at $pos")
        pos += lit.length
    }

    private fun skipWs() {
        while (pos < src.length && src[pos].isWhitespace()) pos++
    }
}
