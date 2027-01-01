package com.fourleaftime.forgeevolution.data.coach

import android.graphics.Bitmap
import android.util.Log
import com.fourleaftime.forgeevolution.shared.domain.engine.CoachContextSnapshot
import com.fourleaftime.forgeevolution.shared.domain.engine.CoachPlanEditor
import com.fourleaftime.forgeevolution.shared.domain.engine.ForgeCoachEngine
import com.fourleaftime.forgeevolution.shared.model.TrainingArchetype
import com.fourleaftime.forgeevolution.shared.model.WeightUnit
import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.prompt.Content
import com.google.mlkit.genai.prompt.Generation
import com.google.mlkit.genai.prompt.GenerativeModel
import com.google.mlkit.genai.prompt.ImagePart
import com.google.mlkit.genai.prompt.TextPart
import com.google.mlkit.genai.prompt.generateContentRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

sealed class NanoAvailability {
    data object Available : NanoAvailability()
    data object Downloadable : NanoAvailability()
    data class Downloading(val bytesDownloaded: Long = 0L) : NanoAvailability()
    data class Unavailable(val detail: String) : NanoAvailability()
}

/**
 * Real on-device Gemini Nano client backed by the ML Kit GenAI Prompt API (AICore).
 * Runs 100% locally on supported Android devices with zero API keys and zero cloud calls.
 */
object OnDeviceGeminiNanoCoach {

    private const val TAG = "ForgeGeminiNano"

    @Volatile
    private var client: GenerativeModel? = null

    @Volatile
    private var warmedUp: Boolean = false

    private fun getOrCreateClient(): GenerativeModel {
        return client ?: synchronized(this) {
            client ?: Generation.getClient().also { client = it }
        }
    }

    suspend fun checkAvailability(): NanoAvailability = withContext(Dispatchers.IO) {
        runCatching {
            val status = getOrCreateClient().checkStatus()
            Log.d(TAG, "Gemini Nano checkStatus() -> $status")
            when (status) {
                FeatureStatus.AVAILABLE -> NanoAvailability.Available
                FeatureStatus.DOWNLOADABLE -> NanoAvailability.Downloadable
                FeatureStatus.DOWNLOADING -> NanoAvailability.Downloading()
                FeatureStatus.UNAVAILABLE -> NanoAvailability.Unavailable(
                    "Gemini Nano is not enabled or supported on this device yet."
                )
                else -> NanoAvailability.Unavailable("Unknown AICore status ($status).")
            }
        }.getOrElse { ex ->
            Log.w(TAG, "checkAvailability failed: ${ex.javaClass.simpleName}: ${ex.message}")
            NanoAvailability.Unavailable(ex.message ?: "AICore unavailable on this device.")
        }
    }

    suspend fun downloadModel(onStatus: (NanoAvailability) -> Unit): NanoAvailability = withContext(Dispatchers.IO) {
        runCatching {
            val model = getOrCreateClient()
            var finalState: NanoAvailability = NanoAvailability.Downloadable
            model.download().collect { status ->
                when (status) {
                    is DownloadStatus.DownloadStarted -> {
                        Log.d(TAG, "Gemini Nano download started")
                        finalState = NanoAvailability.Downloading(0L)
                        onStatus(finalState)
                    }
                    is DownloadStatus.DownloadProgress -> {
                        finalState = NanoAvailability.Downloading(status.totalBytesDownloaded)
                        onStatus(finalState)
                    }
                    DownloadStatus.DownloadCompleted -> {
                        Log.d(TAG, "Gemini Nano download completed")
                        finalState = NanoAvailability.Available
                        onStatus(finalState)
                    }
                    is DownloadStatus.DownloadFailed -> {
                        Log.w(TAG, "Gemini Nano download failed: ${status.e.message}")
                        finalState = NanoAvailability.Unavailable(
                            "Download failed: ${status.e.message ?: "Try again on Wi-Fi"}"
                        )
                        onStatus(finalState)
                    }
                }
            }
            finalState
        }.getOrElse { ex ->
            Log.w(TAG, "downloadModel exception: ${ex.message}")
            val err = NanoAvailability.Unavailable(ex.message ?: "Download could not start.")
            onStatus(err)
            err
        }
    }

    /**
     * Generates a real, open-ended coaching answer on-device using Gemini Nano.
     */
    suspend fun generateReply(
        userPrompt: String,
        history: List<CoachConversationTurn>,
        snapshot: CoachContextSnapshot
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val model = getOrCreateClient()
            val status = model.checkStatus()
            if (status != FeatureStatus.AVAILABLE) {
                val msg = when (status) {
                    FeatureStatus.DOWNLOADABLE -> "Gemini Nano model needs to be downloaded first (open AI Coach Engine settings to download)."
                    FeatureStatus.DOWNLOADING -> "Gemini Nano is still downloading in the background — try again shortly."
                    else -> "Gemini Nano is unavailable on this device (status=$status)."
                }
                throw IllegalStateException(msg)
            }

            if (!warmedUp) {
                runCatching { model.warmup() }
                warmedUp = true
            }

            val optimizedPrompt = buildOptimizedNanoPrompt(userPrompt, history, snapshot)
            val request = generateContentRequest(TextPart(optimizedPrompt)) {
                temperature = 0.45f
                topK = 32
                maxOutputTokens = 256
            }

            val response = withTimeoutOrNull(22_000L) {
                model.generateContent(request)
            } ?: throw IllegalStateException("Gemini Nano timed out generating a response.")

            val text = response.candidates.firstOrNull()?.text?.trim().orEmpty()
            Log.d(TAG, "Gemini Nano generated ${text.length} chars")
            if (text.isEmpty()) {
                throw IllegalStateException("Gemini Nano returned an empty response.")
            }
            text
        }
    }

    /**
     * Multimodal (image + text) inference on-device via ML Kit GenAI Prompt API.
     * Supports 1 to 3 physique/progress photos alongside a concise coaching prompt.
     */
    suspend fun generateMultimodalReply(
        prompt: String,
        images: List<Bitmap>,
        maxTokens: Int = 320
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val model = getOrCreateClient()
            val status = model.checkStatus()
            if (status != FeatureStatus.AVAILABLE) {
                val msg = when (status) {
                    FeatureStatus.DOWNLOADABLE -> "Gemini Nano model needs to be downloaded first in AI Coach Engine settings."
                    FeatureStatus.DOWNLOADING -> "Gemini Nano is still downloading — try again shortly."
                    else -> "Gemini Nano is unavailable on this device (status=$status)."
                }
                throw IllegalStateException(msg)
            }

            if (!warmedUp) {
                runCatching { model.warmup() }
                warmedUp = true
            }

            val firstBitmap = images.firstOrNull()
                ?: throw IllegalArgumentException("At least one image is required for visual analysis.")

            // ML Kit GenAI Prompt API supports bundling ImagePart(s) + TextPart via Content
            val request = if (images.size == 1) {
                generateContentRequest(ImagePart(firstBitmap), TextPart(prompt)) {
                    temperature = 0.35f
                    topK = 28
                    maxOutputTokens = maxTokens
                }
            } else {
                val contentBuilder = Content.Builder()
                images.take(3).forEach { bmp -> contentBuilder.addPart(ImagePart(bmp)) }
                contentBuilder.addPart(TextPart(prompt))
                generateContentRequest(contentBuilder.build()) {
                    temperature = 0.35f
                    topK = 28
                    maxOutputTokens = maxTokens
                }
            }

            val response = withTimeoutOrNull(28_000L) {
                model.generateContent(request)
            } ?: throw IllegalStateException("Gemini Nano timed out analyzing the photo.")

            val text = response.candidates.firstOrNull()?.text?.trim().orEmpty()
            Log.d(TAG, "Gemini Nano multimodal generated ${text.length} chars for ${images.size} image(s)")
            if (text.isEmpty()) {
                throw IllegalStateException("Gemini Nano returned an empty visual response.")
            }
            text
        }
    }

    suspend fun testOnDevicePing(): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val model = getOrCreateClient()
            val status = model.checkStatus()
            if (status != FeatureStatus.AVAILABLE) {
                throw IllegalStateException("Status is not AVAILABLE (code=$status)")
            }
            if (!warmedUp) {
                runCatching { model.warmup() }
                warmedUp = true
            }
            val request = generateContentRequest(
                TextPart("Reply with one short sentence introducing yourself as Forge Coach running on-device.")
            ) {
                temperature = 0.3f
                topK = 20
                maxOutputTokens = 64
            }
            val response = withTimeoutOrNull(18_000L) {
                model.generateContent(request)
            } ?: throw IllegalStateException("Timed out waiting for Gemini Nano.")
            response.candidates.firstOrNull()?.text?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?: "Gemini Nano is ready on-device."
        }
    }

    /**
     * Concise, XML-delimited prompt optimized for Gemini Nano's on-device context window.
     */
    private fun buildOptimizedNanoPrompt(
        userPrompt: String,
        history: List<CoachConversationTurn>,
        snapshot: CoachContextSnapshot
    ): String {
        val profile = snapshot.userProfile
        val archetype = profile?.trainingArchetype ?: TrainingArchetype.BODYBUILDER
        val unit = profile?.preferredUnit ?: WeightUnit.LB
        val weightLine = ForgeCoachEngine.formatGoalWeightProgress(profile, snapshot.latestWeightDisplay) ?: "Not set"
        val nextDay = snapshot.nextWorkoutDay?.day?.name ?: "None"
        val recentChat = history.takeLast(4).joinToString("\n") { turn ->
            "${if (turn.isUser) "Athlete" else "Coach"}: ${turn.text.take(180)}"
        }

        return buildString {
            appendLine("Role: Concise strength, conditioning, and nutrition coach inside Forge Evolution.")
            appendLine("Rules:")
            appendLine("- Answer the athlete's exact question directly and practically.")
            appendLine("- Tailor advice to their profile below.")
            appendLine("- Use 3 to 4 short bullet points, under 110 words total.")
            appendLine()
            appendLine("<athlete_profile>")
            appendLine("Style: ${archetype.displayName}")
            appendLine("Unit: ${unit.symbol}")
            appendLine("Weight & Goal: $weightLine")
            appendLine("Next Workout: $nextDay")
            val compactSchedule = CoachPlanEditor.buildProgramEditingPromptSection(
                programDays = snapshot.programDays,
                catalog = snapshot.exerciseCatalog,
                compact = true
            )
            if (compactSchedule.isNotBlank()) {
                appendLine(compactSchedule)
            }
            appendLine("</athlete_profile>")
            if (recentChat.isNotBlank()) {
                appendLine()
                appendLine("<recent_chat>")
                appendLine(recentChat)
                appendLine("</recent_chat>")
            }
            appendLine()
            appendLine("<question>")
            appendLine(userPrompt.trim())
            appendLine("</question>")
        }
    }

    fun close() {
        synchronized(this) {
            runCatching { client?.close() }
            client = null
            warmedUp = false
        }
    }
}
