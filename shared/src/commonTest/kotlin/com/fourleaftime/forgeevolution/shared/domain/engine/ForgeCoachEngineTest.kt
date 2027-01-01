package com.fourleaftime.forgeevolution.shared.domain.engine

import com.fourleaftime.forgeevolution.shared.data.local.UserProfileEntity
import com.fourleaftime.forgeevolution.shared.model.CoachEngineMode
import com.fourleaftime.forgeevolution.shared.model.MuscleGroup
import com.fourleaftime.forgeevolution.shared.model.MusclePriority
import com.fourleaftime.forgeevolution.shared.model.TrainingArchetype
import com.fourleaftime.forgeevolution.shared.model.WeightUnit
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ForgeCoachEngineTest {

    @Test
    fun buildGreetingIncludesArchetypeAndGoalWeightDelta() {
        val profile = UserProfileEntity(
            displayName = "Julio",
            bodyWeightKg = 86.18f, // ~190 lb
            goalWeightKg = 79.38f, // ~175 lb
            preferredUnit = WeightUnit.LB,
            trainingArchetype = TrainingArchetype.COMBAT_ATHLETE,
            coachEngineMode = CoachEngineMode.OFFLINE_SMART
        )
        val snapshot = CoachContextSnapshot(
            userProfile = profile,
            activeProgram = null,
            nextWorkoutDay = null,
            hasActiveSession = false,
            activeSessionTitle = null,
            weeklyVolumes = emptyList(),
            recentCompletedSessions = 0,
            hourOfDay = 9
        )

        val greeting = ForgeCoachEngine.buildGreeting(snapshot)
        assertEquals("Good morning, Julio", greeting.headline)
        assertEquals(TrainingArchetype.COMBAT_ATHLETE, greeting.archetype)
        val goalSummary = greeting.goalWeightSummary
        assertNotNull(goalSummary)
        assertContains(goalSummary, "to cut")
    }

    @Test
    fun combatArchetypeDefaultsEmphasizeFightMuscles() {
        val tuned = ProgramGenerationConfig().withArchetypeDefaults(TrainingArchetype.COMBAT_ATHLETE)
        assertEquals(MusclePriority.EMPHASIZE, tuned.musclePriorities[MuscleGroup.NECK])
        assertEquals(MusclePriority.EMPHASIZE, tuned.musclePriorities[MuscleGroup.OBLIQUES])
        assertEquals(MusclePriority.EMPHASIZE, tuned.musclePriorities[MuscleGroup.SERRATUS])
        assertEquals(MusclePriority.EMPHASIZE, tuned.musclePriorities[MuscleGroup.FOREARMS])
    }

    @Test
    fun offlineCoachIdentifiesLaggingPriorityMuscles() {
        val volumes = listOf(
            MuscleVolumeStatus(
                muscleGroup = MuscleGroup.NECK,
                completedSets = 0.0,
                optimalMinSets = 6.0,
                optimalMaxSets = 12.0,
                zone = VolumeZone.UNDER,
                priority = MusclePriority.EMPHASIZE,
                heatIntensity = 0f
            )
        )
        val snapshot = CoachContextSnapshot(
            userProfile = UserProfileEntity(trainingArchetype = TrainingArchetype.COMBAT_ATHLETE),
            activeProgram = null,
            nextWorkoutDay = null,
            hasActiveSession = false,
            activeSessionTitle = null,
            weeklyVolumes = volumes,
            recentCompletedSessions = 2
        )

        val reply = ForgeCoachEngine.respondOffline("Which muscles are lagging?", snapshot)
        assertContains(reply.message, "Neck")
        assertTrue(reply.suggestedActions.any { it.type == CoachActionType.OPEN_BODY_MAP })
    }

    @Test
    fun externalAiHandoffPromptIncludesStatsArchetypeAndQuestion() {
        val profile = UserProfileEntity(
            heightCm = 180f,
            bodyWeightKg = 86.18f,
            goalWeightKg = 79.38f,
            preferredUnit = WeightUnit.LB,
            trainingArchetype = TrainingArchetype.COMBAT_ATHLETE
        )
        val snapshot = CoachContextSnapshot(
            userProfile = profile,
            activeProgram = null,
            nextWorkoutDay = null,
            hasActiveSession = false,
            activeSessionTitle = null,
            weeklyVolumes = emptyList(),
            recentCompletedSessions = 3
        )

        val prompt = ForgeCoachEngine.buildExternalAiHandoffPrompt(
            userQuestion = "How should I fuel before sparring?",
            snapshot = snapshot
        )
        assertContains(prompt, "Combat Athlete")
        assertContains(prompt, "to cut")
        assertContains(prompt, "How should I fuel before sparring?")
    }

    @Test
    fun cloudAiProviderDetectsKeyPrefixes() {
        assertEquals(
            com.fourleaftime.forgeevolution.shared.model.CloudAiProvider.GEMINI,
            com.fourleaftime.forgeevolution.shared.model.CloudAiProvider.detectFromApiKey("AQ.Ab8FakeKey123")
        )
        assertEquals(
            com.fourleaftime.forgeevolution.shared.model.CloudAiProvider.GEMINI,
            com.fourleaftime.forgeevolution.shared.model.CloudAiProvider.detectFromApiKey("AIzaSyFakeKey123")
        )
        assertEquals(
            com.fourleaftime.forgeevolution.shared.model.CloudAiProvider.ANTHROPIC,
            com.fourleaftime.forgeevolution.shared.model.CloudAiProvider.detectFromApiKey("sk-ant-api03-123")
        )
        assertEquals(
            com.fourleaftime.forgeevolution.shared.model.CloudAiProvider.OPENAI,
            com.fourleaftime.forgeevolution.shared.model.CloudAiProvider.detectFromApiKey("sk-proj-123")
        )
    }

    private fun buildTestCatalog(): List<com.fourleaftime.forgeevolution.shared.data.local.ExerciseWithMuscles> {
        val mapsByEx = com.fourleaftime.forgeevolution.shared.data.seed.ForgeSeedData
            .muscleMaps()
            .groupBy { it.exerciseId }
        return com.fourleaftime.forgeevolution.shared.data.seed.ForgeSeedData.exercises.map { seed ->
            com.fourleaftime.forgeevolution.shared.data.local.ExerciseWithMuscles(
                exercise = seed.entity,
                muscleMaps = mapsByEx[seed.entity.id].orEmpty()
            )
        }
    }

    @Test
    fun coachPlanEditorParsesAiActionLinesAndStripsSyntaxFromProse() {
        val catalog = buildTestCatalog()
        val bench = catalog.first { it.exercise.name.contains("Bench Press", ignoreCase = true) }
        val day1 = com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayWithExercises(
            day = com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayEntity(
                id = 10L, programId = 1L, dayOrder = 1, name = "Upper Power", isRestDay = false
            ),
            exercises = listOf(
                com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayExerciseDetail(
                    prescription = com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayExerciseEntity(
                        id = 100L, workoutDayId = 10L, exerciseId = bench.exercise.id, sortOrder = 1,
                        targetSets = 3, repRangeMin = 6, repRangeMax = 8, targetRir = 2
                    ),
                    exerciseWithMuscles = bench
                )
            )
        )
        val day2Rest = com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayWithExercises(
            day = com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayEntity(
                id = 11L, programId = 1L, dayOrder = 2, name = "Rest & Recovery", isRestDay = true
            ),
            exercises = emptyList()
        )
        val days = listOf(day1, day2Rest)

        val aiReply = """
            No problem! I swapped your Upper Power day with your Rest day and switched Flat Bench to Incline Dumbbell Press.
            ACTION: SWAP_DAYS | 1 | 2
            ACTION: SWAP_EXERCISE | 1 | Barbell Bench Press | Incline Dumbbell Press
            ACTION: MUSCLE_PRIORITY | SIDE_DELTS | EMPHASIZE
        """.trimIndent()

        val parsed = CoachPlanEditor.parseAiActionResponse(aiReply, days, catalog)
        assertTrue(!parsed.cleanMessage.contains("ACTION:"))
        assertEquals(3, parsed.proposedChanges.size)
        assertTrue(parsed.proposedChanges[0] is CoachPlanChange.SwapDays)
        assertTrue(parsed.proposedChanges[1] is CoachPlanChange.SwapExercise)
        assertTrue(parsed.proposedChanges[2] is CoachPlanChange.SetMusclePriority)
    }

    @Test
    fun coachPlanEditorInfersRestDaySwapAndExerciseSwapOffline() {
        val catalog = buildTestCatalog()
        val bench = catalog.first { it.exercise.name.contains("Bench Press", ignoreCase = true) }
        val day1 = com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayWithExercises(
            day = com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayEntity(
                id = 10L, programId = 1L, dayOrder = 1, name = "Upper Power", isRestDay = false
            ),
            exercises = listOf(
                com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayExerciseDetail(
                    prescription = com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayExerciseEntity(
                        id = 100L, workoutDayId = 10L, exerciseId = bench.exercise.id, sortOrder = 1,
                        targetSets = 3, repRangeMin = 6, repRangeMax = 8, targetRir = 2
                    ),
                    exerciseWithMuscles = bench
                )
            )
        )
        val day2Rest = com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayWithExercises(
            day = com.fourleaftime.forgeevolution.shared.data.local.WorkoutDayEntity(
                id = 11L, programId = 1L, dayOrder = 2, name = "Rest & Recovery", isRestDay = true
            ),
            exercises = emptyList()
        )
        val days = listOf(day1, day2Rest)

        val swapRestChanges = CoachPlanEditor.inferChangesFromPrompt("Swap my workout with my rest day", days, catalog)
        assertEquals(1, swapRestChanges.size)
        assertTrue(swapRestChanges.first() is CoachPlanChange.SwapDays)

        val swapLiftChanges = CoachPlanEditor.inferChangesFromPrompt("Replace ${bench.exercise.name} with Incline Dumbbell Press", days, catalog)
        assertEquals(1, swapLiftChanges.size)
        val swapEx = swapLiftChanges.first() as CoachPlanChange.SwapExercise
        assertEquals(bench.exercise.id, swapEx.oldExerciseId)
        assertTrue(swapEx.newExerciseName.contains("Incline", ignoreCase = true))
    }
}
