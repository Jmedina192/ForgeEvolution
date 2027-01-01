package com.fourleaftime.forgeevolution.data.coach

import android.content.Context
import android.util.Log
import com.fourleaftime.forgeevolution.shared.domain.engine.CoachActionType
import com.fourleaftime.forgeevolution.shared.domain.engine.CoachContextSnapshot
import com.fourleaftime.forgeevolution.shared.domain.engine.CoachPlanEditor
import com.fourleaftime.forgeevolution.shared.domain.engine.CoachReply
import com.fourleaftime.forgeevolution.shared.domain.engine.CoachSuggestedAction
import com.fourleaftime.forgeevolution.shared.domain.engine.ForgeCoachEngine
import com.fourleaftime.forgeevolution.shared.model.CloudAiProvider
import com.fourleaftime.forgeevolution.shared.model.CoachEngineMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException

data class CoachConversationTurn(
    val isUser: Boolean,
    val text: String,
    val imagesBase64: List<String> = emptyList()
)

data class CloudConnectionTestResult(
    val success: Boolean,
    val providerUsed: CloudAiProvider,
    val modelUsed: String? = null,
    val message: String
)

private sealed class CloudCallOutcome {
    data class Success(val text: String, val model: String, val provider: CloudAiProvider) : CloudCallOutcome()
    data class Failure(
        val reason: String,
        val httpCode: Int? = null,
        val isFatalNetworkOrAuth: Boolean = false
    ) : CloudCallOutcome()
}

private data class GeminiDiscoveryResult(
    val models: List<String>,
    val authOrNetworkError: CloudCallOutcome.Failure? = null
)

/**
 * 100% In-App Multi-Engine Coach Dispatcher:
 * 1. Offline Smart Coach (default, zero network calls)
 * 2. On-Device Gemini Nano (checks Android AICore and auto-falls back to Offline Smart Coach)
 * 3. In-App Cloud AI API (supports Google Gemini, OpenAI ChatGPT, and Anthropic Claude keys
 *    with fast ListModels discovery, bounded timeouts so UI never freezes, and clear diagnostics)
 */
object ForgeCoachService {

    private const val TAG = "ForgeCoach"
    private const val OVERALL_TIMEOUT_MS = 22_000L

    @Volatile
    private var cachedGeminiModel: String? = null

    @Volatile
    private var cachedGeminiUsesInteractions: Boolean = false

    fun isAiCoreInstalled(context: Context): Boolean {
        return runCatching {
            context.packageManager.getPackageInfo("com.google.android.aicore", 0)
            true
        }.getOrDefault(false)
    }

    fun sanitizeApiKey(raw: String): String {
        return raw.trim()
            .replace("\n", "")
            .replace("\r", "")
            .replace(" ", "")
            .trim('"', '\'')
    }

    suspend fun testCloudConnection(
        selectedProvider: CloudAiProvider,
        rawApiKey: String
    ): CloudConnectionTestResult {
        val cleanKey = sanitizeApiKey(rawApiKey)
        if (cleanKey.isEmpty()) {
            return CloudConnectionTestResult(
                success = false,
                providerUsed = selectedProvider,
                message = "Paste an API key first to test the connection."
            )
        }
        // Clear cached model when user explicitly tests a key
        cachedGeminiModel = null
        cachedGeminiUsesInteractions = false

        val effectiveProvider = CloudAiProvider.detectFromApiKey(cleanKey) ?: selectedProvider
        val outcome = callCloudProviderBounded(
            provider = effectiveProvider,
            apiKey = cleanKey,
            systemPrompt = "You are a connectivity test. Reply with exactly: OK",
            history = listOf(CoachConversationTurn(isUser = true, text = "Ping")),
            fastPing = true
        )
        return when (outcome) {
            is CloudCallOutcome.Success -> CloudConnectionTestResult(
                success = true,
                providerUsed = outcome.provider,
                modelUsed = outcome.model,
                message = "Connected to ${outcome.provider.displayName} (${outcome.model})"
            )
            is CloudCallOutcome.Failure -> CloudConnectionTestResult(
                success = false,
                providerUsed = effectiveProvider,
                message = outcome.reason
            )
        }
    }

    suspend fun askCoach(
        context: Context,
        prompt: String,
        history: List<CoachConversationTurn>,
        snapshot: CoachContextSnapshot,
        mode: CoachEngineMode,
        cloudProvider: CloudAiProvider,
        rawCloudApiKey: String,
        attachedPhotos: List<AttachedPhysiquePhoto> = emptyList()
    ): CoachReply {
        return when (mode) {
            CoachEngineMode.OFFLINE_SMART -> {
                if (attachedPhotos.isNotEmpty()) {
                    CoachReply(
                        message = "Visual physique photo analysis requires a Vision AI engine (On-Device Gemini Nano or In-App Cloud AI like Gemini, OpenAI, or Claude).\n\nYour photos stay private and are never saved to disk. Switch your AI Coach Engine below to analyze them automatically, or tell me which muscles you want to bring up!",
                        engineBadge = "Offline Smart Coach",
                        suggestedActions = listOf(
                            CoachSuggestedAction("Enable Vision AI", CoachActionType.OPEN_ENGINE_PICKER),
                            CoachSuggestedAction("Build Custom Program", CoachActionType.OPEN_PROGRAM_BUILDER)
                        )
                    )
                } else {
                    ForgeCoachEngine.respondOffline(prompt, snapshot)
                }
            }

            CoachEngineMode.ON_DEVICE_NANO -> {
                val nanoResult = if (attachedPhotos.isNotEmpty()) {
                    val visionPrompt = buildString {
                        appendLine("You are an encouraging, objective strength & hypertrophy coach inside Forge Evolution.")
                        appendLine("Look at the athlete's progress photo(s) constructively and answer their request.")
                        appendLine("Focus on visible muscular balance, lagging regions to prioritize with extra weekly sets, and 2-3 specific exercise tips. Stay supportive and practical (under 130 words).")
                        appendLine("Athlete request: $prompt")
                    }
                    OnDeviceGeminiNanoCoach.generateMultimodalReply(
                        prompt = visionPrompt,
                        images = attachedPhotos.map { it.bitmap }
                    )
                } else {
                    OnDeviceGeminiNanoCoach.generateReply(
                        userPrompt = prompt,
                        history = history,
                        snapshot = snapshot
                    )
                }
                nanoResult.fold(
                    onSuccess = { nanoText ->
                        val parsed = CoachPlanEditor.parseAiActionResponse(
                            rawResponse = nanoText,
                            programDays = snapshot.programDays,
                            catalog = snapshot.exerciseCatalog
                        )
                        val finalChanges = parsed.proposedChanges.ifEmpty {
                            CoachPlanEditor.inferChangesFromPrompt(prompt, snapshot.programDays, snapshot.exerciseCatalog)
                        }
                        val quickActions = buildList {
                            if (attachedPhotos.isNotEmpty()) {
                                add(CoachSuggestedAction("Build Program with Focus", CoachActionType.OPEN_PROGRAM_BUILDER))
                            }
                            addAll(
                                ForgeCoachEngine.respondOffline(prompt, snapshot)
                                    .suggestedActions
                                    .filter { it.type != CoachActionType.OPEN_ENGINE_PICKER }
                            )
                        }.distinctBy { it.type }.take(3)
                        CoachReply(
                            message = parsed.cleanMessage,
                            engineBadge = if (attachedPhotos.isNotEmpty()) "Gemini Nano · On-Device Vision" else "Gemini Nano · On-Device",
                            suggestedActions = quickActions,
                            proposedPlanChanges = finalChanges
                        )
                    },
                    onFailure = { err ->
                        val fallback = ForgeCoachEngine.respondOffline(
                            userPrompt = prompt,
                            snapshot = snapshot,
                            engineBadgeOverride = "Offline Fallback"
                        )
                        val visionHint = if (attachedPhotos.isNotEmpty()) {
                            "On-device Gemini Nano couldn't analyze images on this device (${err.message ?: "image input unsupported"}). You can switch to In-App Cloud AI (Gemini / OpenAI / Claude) for full vision analysis."
                        } else {
                            "Gemini Nano status: ${err.message ?: "Unavailable on this device"}"
                        }
                        fallback.copy(
                            message = if (attachedPhotos.isNotEmpty()) visionHint else "${fallback.message}\n\n$visionHint",
                            suggestedActions = listOf(
                                CoachSuggestedAction(
                                    if (attachedPhotos.isNotEmpty()) "Switch to Cloud Vision AI" else "Setup Gemini Nano",
                                    CoachActionType.OPEN_ENGINE_PICKER
                                )
                            ) + fallback.suggestedActions
                        )
                    }
                )
            }

            CoachEngineMode.CLOUD_GEMINI -> {
                val cleanKey = sanitizeApiKey(rawCloudApiKey)
                if (cleanKey.isEmpty()) {
                    val fallback = ForgeCoachEngine.respondOffline(
                        userPrompt = prompt,
                        snapshot = snapshot,
                        engineBadgeOverride = "Offline Fallback"
                    )
                    fallback.copy(
                        message = "${fallback.message}\n\nNote: No Cloud API key is saved yet. Tap below to add a Gemini, OpenAI, or Claude API key and test it in-app.",
                        suggestedActions = listOf(
                            CoachSuggestedAction("Configure AI Key", CoachActionType.OPEN_ENGINE_PICKER)
                        ) + fallback.suggestedActions
                    )
                } else {
                    val effectiveProvider = CloudAiProvider.detectFromApiKey(cleanKey) ?: cloudProvider
                    val latestTurn = CoachConversationTurn(
                        isUser = true,
                        text = prompt,
                        imagesBase64 = attachedPhotos.map { it.jpegBase64 }
                    )
                    val turns = (history.takeLast(8) + latestTurn)
                    val sysPrompt = if (attachedPhotos.isNotEmpty()) {
                        ForgeCoachEngine.buildCloudSystemPrompt(snapshot) +
                            "\nWhen the athlete shares progress/physique photos, give constructive, encouraging, objective coaching on muscular balance and lagging muscle groups to prioritize in their program. Never body-shame."
                    } else {
                        ForgeCoachEngine.buildCloudSystemPrompt(snapshot)
                    }
                    when (
                        val outcome = callCloudProviderBounded(
                            provider = effectiveProvider,
                            apiKey = cleanKey,
                            systemPrompt = sysPrompt,
                            history = turns,
                            fastPing = false
                        )
                    ) {
                        is CloudCallOutcome.Success -> {
                            val parsed = CoachPlanEditor.parseAiActionResponse(
                                rawResponse = outcome.text,
                                programDays = snapshot.programDays,
                                catalog = snapshot.exerciseCatalog
                            )
                            val finalChanges = parsed.proposedChanges.ifEmpty {
                                CoachPlanEditor.inferChangesFromPrompt(prompt, snapshot.programDays, snapshot.exerciseCatalog)
                            }
                            val offlineActions = buildList {
                                if (attachedPhotos.isNotEmpty()) {
                                    add(CoachSuggestedAction("Build Program with Focus", CoachActionType.OPEN_PROGRAM_BUILDER))
                                }
                                addAll(
                                    ForgeCoachEngine.respondOffline(prompt, snapshot)
                                        .suggestedActions
                                        .filter { it.type != CoachActionType.OPEN_ENGINE_PICKER }
                                )
                            }.distinctBy { it.type }.take(3)
                            CoachReply(
                                message = parsed.cleanMessage,
                                engineBadge = "${outcome.provider.shortName} · ${outcome.model}",
                                suggestedActions = offlineActions,
                                proposedPlanChanges = finalChanges
                            )
                        }

                        is CloudCallOutcome.Failure -> {
                            val fallback = ForgeCoachEngine.respondOffline(
                                userPrompt = prompt,
                                snapshot = snapshot,
                                engineBadgeOverride = "Offline Fallback"
                            )
                            fallback.copy(
                                message = "${fallback.message}\n\nCloud AI error (${effectiveProvider.shortName}): ${outcome.reason}",
                                suggestedActions = listOf(
                                    CoachSuggestedAction("Fix / Test API Key", CoachActionType.OPEN_ENGINE_PICKER)
                                ) + fallback.suggestedActions
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * Hard wall-clock timeout wrapper so neither Test Connection nor Coach Chat can ever hang indefinitely.
     */
    private suspend fun callCloudProviderBounded(
        provider: CloudAiProvider,
        apiKey: String,
        systemPrompt: String,
        history: List<CoachConversationTurn>,
        fastPing: Boolean
    ): CloudCallOutcome {
        return withTimeoutOrNull(OVERALL_TIMEOUT_MS) {
            withContext(Dispatchers.IO) {
                when (provider) {
                    CloudAiProvider.GEMINI -> callGeminiSmart(apiKey, systemPrompt, history, fastPing)
                    CloudAiProvider.OPENAI -> callOpenAiWithFallback(apiKey, systemPrompt, history)
                    CloudAiProvider.ANTHROPIC -> callAnthropicWithFallback(apiKey, systemPrompt, history)
                }
            }
        } ?: CloudCallOutcome.Failure(
            reason = "Request timed out after ${OVERALL_TIMEOUT_MS / 1000}s — check your connection or try again."
        )
    }

    private fun callGeminiSmart(
        apiKey: String,
        systemPrompt: String,
        history: List<CoachConversationTurn>,
        fastPing: Boolean
    ): CloudCallOutcome {
        val hasImages = history.any { it.imagesBase64.isNotEmpty() }

        // 1. Fast path: reuse verified working model immediately (skip Interactions if sending images)
        val cached = cachedGeminiModel
        if (cached != null && (!hasImages || !cachedGeminiUsesInteractions)) {
            val cachedOutcome = if (cachedGeminiUsesInteractions) {
                invokeGeminiInteractions(cached, apiKey, systemPrompt, history, fastPing)
            } else {
                invokeGeminiGenerateContent(cached, apiKey, systemPrompt, history, fastPing)
            }
            if (cachedOutcome is CloudCallOutcome.Success) return cachedOutcome
            if (cachedOutcome is CloudCallOutcome.Failure && cachedOutcome.isFatalNetworkOrAuth) {
                return cachedOutcome
            }
            // Cached model failed — clear and rediscover
            cachedGeminiModel = null
        }

        // 2. Discover active models for this exact API key via ListModels (~300ms!)
        val discovery = discoverGeminiModels(apiKey)
        if (discovery.authOrNetworkError != null) {
            return discovery.authOrNetworkError
        }

        var lastFailure: CloudCallOutcome.Failure? = null
        var meaningfulFailure: CloudCallOutcome.Failure? = null

        val generateCandidates = buildList {
            addAll(discovery.models.take(3))
            if (isEmpty()) {
                add("gemini-2.5-flash")
                add("gemini-2.5-flash-lite")
                add("gemini-flash-latest")
            }
        }.distinct()

        // 3. Try fast generateContent on discovered active Flash models first (responds in <2s!)
        for (model in generateCandidates.take(3)) {
            when (val outcome = invokeGeminiGenerateContent(model, apiKey, systemPrompt, history, fastPing)) {
                is CloudCallOutcome.Success -> {
                    cachedGeminiModel = model
                    cachedGeminiUsesInteractions = false
                    return outcome
                }
                is CloudCallOutcome.Failure -> {
                    lastFailure = outcome
                    if (outcome.httpCode != 404) meaningfulFailure = outcome
                    if (outcome.isFatalNetworkOrAuth) return outcome
                }
            }
        }

        // 4. Fallback: try Interactions API (/v1beta/interactions) for newer Gemini 4 / AQ.* models (max 2 fast attempts)
        val interactionCandidates = buildList {
            add("gemini-4-hydrogen")
            discovery.models.firstOrNull()?.let { add(it) }
            add("gemini-2.5-flash")
        }.distinct().take(2)

        for (model in interactionCandidates) {
            when (val outcome = invokeGeminiInteractions(model, apiKey, systemPrompt, history, fastPing)) {
                is CloudCallOutcome.Success -> {
                    cachedGeminiModel = model
                    cachedGeminiUsesInteractions = true
                    return outcome
                }
                is CloudCallOutcome.Failure -> {
                    lastFailure = outcome
                    if (outcome.httpCode != 404) meaningfulFailure = outcome
                    if (outcome.isFatalNetworkOrAuth) return outcome
                }
            }
        }

        return meaningfulFailure
            ?: lastFailure
            ?: CloudCallOutcome.Failure("No compatible Gemini models responded for this API key.")
    }

    /**
     * Queries Google's live ListModels endpoint (~300ms) so we immediately know both:
     * - Whether the key & network are valid (instant 401/403/DNS feedback!)
     * - Which exact Gemini Flash/text models are active on this key right now
     */
    private fun discoverGeminiModels(apiKey: String): GeminiDiscoveryResult {
        var conn: HttpURLConnection? = null
        val startMs = System.currentTimeMillis()
        return try {
            val url = URL("https://generativelanguage.googleapis.com/v1beta/models?pageSize=100")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 7_000
                readTimeout = 7_000
                setRequestProperty("x-goog-api-key", apiKey)
            }
            val code = conn.responseCode
            val elapsed = System.currentTimeMillis() - startMs
            if (code !in 200..299) {
                val errRaw = readStream(conn.errorStream)
                val parsedMsg = extractApiErrorMessage(errRaw)
                Log.w(TAG, "ListModels HTTP $code in ${elapsed}ms: $parsedMsg")
                val isFatalAuth = code == 401 || code == 403 ||
                    (code == 400 && parsedMsg?.contains("API key", ignoreCase = true) == true)
                return if (isFatalAuth) {
                    GeminiDiscoveryResult(
                        models = emptyList(),
                        authOrNetworkError = CloudCallOutcome.Failure(
                            reason = formatHttpFailure(code, parsedMsg, apiKey),
                            httpCode = code,
                            isFatalNetworkOrAuth = true
                        )
                    )
                } else {
                    // Non-auth error on ListModels: allow direct model probes below
                    GeminiDiscoveryResult(models = emptyList())
                }
            }

            val raw = readStream(conn.inputStream)
            val modelsArray = JSONObject(raw).optJSONArray("models") ?: return GeminiDiscoveryResult(emptyList())
            val excludedTokens = listOf(
                "embedding", "imagen", "veo", "tts", "audio", "robotics",
                "computer-use", "image", "deep-research", "thinking"
            )
            val candidates = mutableListOf<String>()
            for (i in 0 until modelsArray.length()) {
                val item = modelsArray.optJSONObject(i) ?: continue
                val name = item.optString("name", "").removePrefix("models/")
                if (!name.startsWith("gemini", ignoreCase = true)) continue
                if (excludedTokens.any { name.contains(it, ignoreCase = true) }) continue
                val methods = item.optJSONArray("supportedGenerationMethods") ?: continue
                var supportsGenerate = false
                for (m in 0 until methods.length()) {
                    if (methods.optString(m) == "generateContent") {
                        supportsGenerate = true
                        break
                    }
                }
                if (supportsGenerate) candidates.add(name)
            }
            val sorted = candidates.sortedWith(
                compareBy<String>(
                    { !it.contains("flash", ignoreCase = true) },
                    { it.contains("exp", ignoreCase = true) || it.contains("preview", ignoreCase = true) },
                    { !it.contains("latest", ignoreCase = true) }
                ).thenByDescending { it }
            )
            Log.d(TAG, "ListModels OK in ${elapsed}ms (${sorted.size} models): ${sorted.take(5)}")
            GeminiDiscoveryResult(models = sorted)
        } catch (ex: Exception) {
            Log.w(TAG, "ListModels exception: ${ex.javaClass.simpleName}: ${ex.message}")
            if (ex is UnknownHostException || ex is SecurityException) {
                GeminiDiscoveryResult(
                    models = emptyList(),
                    authOrNetworkError = CloudCallOutcome.Failure(
                        reason = friendlyExceptionMessage(ex),
                        isFatalNetworkOrAuth = true
                    )
                )
            } else {
                GeminiDiscoveryResult(models = emptyList())
            }
        } finally {
            conn?.disconnect()
        }
    }

    private fun invokeGeminiGenerateContent(
        model: String,
        apiKey: String,
        systemPrompt: String,
        history: List<CoachConversationTurn>,
        fastPing: Boolean
    ): CloudCallOutcome {
        var conn: HttpURLConnection? = null
        val startMs = System.currentTimeMillis()
        return try {
            val cleanModel = model.removePrefix("models/")
            val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$cleanModel:generateContent")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 8_000
                readTimeout = if (fastPing) 10_000 else 15_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("x-goog-api-key", apiKey)
            }

            val contents = JSONArray()
            history.forEach { turn ->
                val partsArr = JSONArray()
                turn.imagesBase64.forEach { b64 ->
                    partsArr.put(
                        JSONObject().put(
                            "inline_data",
                            JSONObject()
                                .put("mime_type", "image/jpeg")
                                .put("data", b64)
                        )
                    )
                }
                partsArr.put(JSONObject().put("text", turn.text))
                contents.put(
                    JSONObject().apply {
                        put("role", if (turn.isUser) "user" else "model")
                        put("parts", partsArr)
                    }
                )
            }

            val payload = JSONObject().apply {
                put(
                    "systemInstruction",
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", systemPrompt))
                    )
                )
                put("contents", contents)
                put(
                    "generationConfig",
                    JSONObject().put("maxOutputTokens", if (fastPing) 32 else 600)
                )
            }

            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(payload.toString()) }
            val code = conn.responseCode
            val elapsed = System.currentTimeMillis() - startMs
            if (code in 200..299) {
                val raw = readStream(conn.inputStream)
                val root = JSONObject(raw)
                val candidates = root.optJSONArray("candidates")
                val parts = candidates?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                val text = buildString {
                    if (parts != null) {
                        for (i in 0 until parts.length()) {
                            val p = parts.optJSONObject(i) ?: continue
                            if (p.optBoolean("thought", false)) continue
                            append(p.optString("text", ""))
                        }
                    }
                }.trim()
                Log.d(TAG, "generateContent($cleanModel) HTTP $code in ${elapsed}ms len=${text.length}")
                if (text.isNotEmpty()) {
                    CloudCallOutcome.Success(text, cleanModel, CloudAiProvider.GEMINI)
                } else {
                    CloudCallOutcome.Failure("Gemini returned an empty response.", code)
                }
            } else {
                val errRaw = readStream(conn.errorStream)
                val parsedMsg = extractApiErrorMessage(errRaw)
                Log.w(TAG, "generateContent($cleanModel) HTTP $code in ${elapsed}ms: $parsedMsg")
                val isAuth = code == 401 || code == 403 ||
                    (code == 400 && parsedMsg?.contains("API key", ignoreCase = true) == true)
                CloudCallOutcome.Failure(
                    reason = formatHttpFailure(code, parsedMsg, apiKey),
                    httpCode = code,
                    isFatalNetworkOrAuth = isAuth
                )
            }
        } catch (ex: Exception) {
            Log.w(TAG, "generateContent($model) exception: ${ex.javaClass.simpleName}: ${ex.message}")
            CloudCallOutcome.Failure(
                reason = friendlyExceptionMessage(ex),
                isFatalNetworkOrAuth = ex is UnknownHostException || ex is SecurityException
            )
        } finally {
            conn?.disconnect()
        }
    }

    private fun invokeGeminiInteractions(
        model: String,
        apiKey: String,
        systemPrompt: String,
        history: List<CoachConversationTurn>,
        fastPing: Boolean,
        includeGenerationConfig: Boolean = true
    ): CloudCallOutcome {
        var conn: HttpURLConnection? = null
        val startMs = System.currentTimeMillis()
        val result = try {
            val cleanModel = model.removePrefix("models/")
            val url = URL("https://generativelanguage.googleapis.com/v1beta/interactions")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 8_000
                readTimeout = if (fastPing) 10_000 else 15_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("x-goog-api-key", apiKey)
            }

            val inputString = if (history.size <= 1) {
                history.lastOrNull()?.text.orEmpty()
            } else {
                buildString {
                    appendLine("Recent conversation:")
                    history.dropLast(1).forEach { turn ->
                        appendLine("${if (turn.isUser) "Athlete" else "Coach"}: ${turn.text}")
                    }
                    append("Athlete: ${history.last().text}")
                }
            }

            val payload = JSONObject().apply {
                put("model", cleanModel)
                if (systemPrompt.isNotBlank()) {
                    put("system_instruction", systemPrompt)
                }
                put("input", inputString)
                if (includeGenerationConfig) {
                    put(
                        "generation_config",
                        JSONObject().apply {
                            put("thinking_level", "minimal")
                            put("max_output_tokens", if (fastPing) 64 else 600)
                        }
                    )
                }
            }

            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(payload.toString()) }
            val code = conn.responseCode
            val elapsed = System.currentTimeMillis() - startMs
            if (code in 200..299) {
                val raw = readStream(conn.inputStream)
                val text = extractInteractionsText(raw)
                Log.d(TAG, "interactions($cleanModel) HTTP $code in ${elapsed}ms len=${text.length}")
                if (text.isNotEmpty()) {
                    CloudCallOutcome.Success(text, cleanModel, CloudAiProvider.GEMINI)
                } else {
                    CloudCallOutcome.Failure("Gemini Interactions returned an empty response.", code)
                }
            } else {
                val errRaw = readStream(conn.errorStream)
                val parsedMsg = extractApiErrorMessage(errRaw)
                Log.w(TAG, "interactions($cleanModel) HTTP $code in ${elapsed}ms: $parsedMsg")
                val isAuth = code == 401 || code == 403 ||
                    (code == 400 && parsedMsg?.contains("API key", ignoreCase = true) == true)
                CloudCallOutcome.Failure(
                    reason = formatHttpFailure(code, parsedMsg, apiKey),
                    httpCode = code,
                    isFatalNetworkOrAuth = isAuth
                )
            }
        } catch (ex: Exception) {
            Log.w(TAG, "interactions($model) exception: ${ex.javaClass.simpleName}: ${ex.message}")
            CloudCallOutcome.Failure(
                reason = friendlyExceptionMessage(ex),
                isFatalNetworkOrAuth = ex is UnknownHostException || ex is SecurityException
            )
        } finally {
            conn?.disconnect()
        }

        if (includeGenerationConfig &&
            result is CloudCallOutcome.Failure &&
            result.httpCode == 400 &&
            !result.isFatalNetworkOrAuth
        ) {
            return invokeGeminiInteractions(
                model = model,
                apiKey = apiKey,
                systemPrompt = systemPrompt,
                history = history,
                fastPing = fastPing,
                includeGenerationConfig = false
            )
        }
        return result
    }

    private fun extractInteractionsText(rawJson: String): String {
        val root = JSONObject(rawJson)
        root.optString("output_text", "").trim().takeIf { it.isNotEmpty() }?.let { return it }

        val sb = StringBuilder()

        fun appendFromContentArray(contentArr: JSONArray?) {
            if (contentArr == null) return
            for (j in 0 until contentArr.length()) {
                val part = contentArr.optJSONObject(j) ?: continue
                val type = part.optString("type", "")
                if (type.isEmpty() || type == "text" || type == "output_text") {
                    val t = part.optString("text", "")
                    if (t.isNotEmpty()) {
                        if (sb.isNotEmpty()) sb.append("\n")
                        sb.append(t)
                    }
                }
            }
        }

        val steps = root.optJSONArray("steps")
        if (steps != null) {
            for (i in 0 until steps.length()) {
                val step = steps.optJSONObject(i) ?: continue
                if (step.optString("type", "") == "thought") continue
                appendFromContentArray(step.optJSONArray("content"))
                val direct = step.optString("text", "")
                if (direct.isNotEmpty()) {
                    if (sb.isNotEmpty()) sb.append("\n")
                    sb.append(direct)
                }
            }
        }

        if (sb.isEmpty()) {
            val outputs = root.optJSONArray("outputs")
            if (outputs != null) {
                for (i in 0 until outputs.length()) {
                    val out = outputs.optJSONObject(i) ?: continue
                    if (out.optString("type", "") == "thought") continue
                    val t = out.optString("text", "")
                    if (t.isNotEmpty()) {
                        if (sb.isNotEmpty()) sb.append("\n")
                        sb.append(t)
                    }
                    appendFromContentArray(out.optJSONArray("content"))
                }
            }
        }

        return sb.toString().trim()
    }

    private fun callOpenAiWithFallback(
        apiKey: String,
        systemPrompt: String,
        history: List<CoachConversationTurn>
    ): CloudCallOutcome {
        val models = listOf("gpt-4o-mini", "gpt-4.1-mini")
        var lastFailure = CloudCallOutcome.Failure("Could not reach OpenAI.")

        for (model in models) {
            var conn: HttpURLConnection? = null
            val outcome = try {
                val url = URL("https://api.openai.com/v1/chat/completions")
                conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 8_000
                    readTimeout = 15_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    setRequestProperty("Authorization", "Bearer $apiKey")
                }

                val messages = JSONArray().apply {
                    put(JSONObject().put("role", "system").put("content", systemPrompt))
                    history.forEach { turn ->
                        if (turn.imagesBase64.isEmpty()) {
                            put(
                                JSONObject()
                                    .put("role", if (turn.isUser) "user" else "assistant")
                                    .put("content", turn.text)
                            )
                        } else {
                            val contentArr = JSONArray().apply {
                                put(JSONObject().put("type", "text").put("text", turn.text))
                                turn.imagesBase64.forEach { b64 ->
                                    put(
                                        JSONObject()
                                            .put("type", "image_url")
                                            .put(
                                                "image_url",
                                                JSONObject().put("url", "data:image/jpeg;base64,$b64")
                                            )
                                    )
                                }
                            }
                            put(
                                JSONObject()
                                    .put("role", if (turn.isUser) "user" else "assistant")
                                    .put("content", contentArr)
                            )
                        }
                    }
                }
                val payload = JSONObject()
                    .put("model", model)
                    .put("messages", messages)

                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(payload.toString()) }
                val code = conn.responseCode
                if (code in 200..299) {
                    val raw = readStream(conn.inputStream)
                    val text = JSONObject(raw)
                        .optJSONArray("choices")
                        ?.optJSONObject(0)
                        ?.optJSONObject("message")
                        ?.optString("content", "")
                        ?.trim()
                        .orEmpty()
                    if (text.isNotEmpty()) {
                        CloudCallOutcome.Success(text, model, CloudAiProvider.OPENAI)
                    } else {
                        CloudCallOutcome.Failure("OpenAI returned an empty response.", code)
                    }
                } else {
                    val errRaw = readStream(conn.errorStream)
                    val parsedMsg = extractApiErrorMessage(errRaw)
                    CloudCallOutcome.Failure(formatHttpFailure(code, parsedMsg, apiKey), code)
                }
            } catch (ex: Exception) {
                CloudCallOutcome.Failure(friendlyExceptionMessage(ex))
            } finally {
                conn?.disconnect()
            }

            when (outcome) {
                is CloudCallOutcome.Success -> return outcome
                is CloudCallOutcome.Failure -> {
                    lastFailure = outcome
                    if (outcome.httpCode != 404 && outcome.httpCode != 503) return outcome
                }
            }
        }
        return lastFailure
    }

    private fun callAnthropicWithFallback(
        apiKey: String,
        systemPrompt: String,
        history: List<CoachConversationTurn>
    ): CloudCallOutcome {
        val models = listOf("claude-3-5-haiku-latest", "claude-3-5-sonnet-latest")
        var lastFailure = CloudCallOutcome.Failure("Could not reach Anthropic Claude.")

        for (model in models) {
            var conn: HttpURLConnection? = null
            val outcome = try {
                val url = URL("https://api.anthropic.com/v1/messages")
                conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 8_000
                    readTimeout = 15_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    setRequestProperty("x-api-key", apiKey)
                    setRequestProperty("anthropic-version", "2023-06-01")
                }

                val messages = JSONArray().apply {
                    history.forEach { turn ->
                        if (turn.imagesBase64.isEmpty()) {
                            put(
                                JSONObject()
                                    .put("role", if (turn.isUser) "user" else "assistant")
                                    .put("content", turn.text)
                            )
                        } else {
                            val contentArr = JSONArray().apply {
                                turn.imagesBase64.forEach { b64 ->
                                    put(
                                        JSONObject()
                                            .put("type", "image")
                                            .put(
                                                "source",
                                                JSONObject()
                                                    .put("type", "base64")
                                                    .put("media_type", "image/jpeg")
                                                    .put("data", b64)
                                            )
                                    )
                                }
                                put(JSONObject().put("type", "text").put("text", turn.text))
                            }
                            put(
                                JSONObject()
                                    .put("role", if (turn.isUser) "user" else "assistant")
                                    .put("content", contentArr)
                            )
                        }
                    }
                }
                val payload = JSONObject()
                    .put("model", model)
                    .put("max_tokens", 512)
                    .put("system", systemPrompt)
                    .put("messages", messages)

                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(payload.toString()) }
                val code = conn.responseCode
                if (code in 200..299) {
                    val raw = readStream(conn.inputStream)
                    val content = JSONObject(raw).optJSONArray("content")
                    val text = buildString {
                        if (content != null) {
                            for (i in 0 until content.length()) {
                                append(content.optJSONObject(i)?.optString("text", "").orEmpty())
                            }
                        }
                    }.trim()
                    if (text.isNotEmpty()) {
                        CloudCallOutcome.Success(text, model, CloudAiProvider.ANTHROPIC)
                    } else {
                        CloudCallOutcome.Failure("Claude returned an empty response.", code)
                    }
                } else {
                    val errRaw = readStream(conn.errorStream)
                    val parsedMsg = extractApiErrorMessage(errRaw)
                    CloudCallOutcome.Failure(formatHttpFailure(code, parsedMsg, apiKey), code)
                }
            } catch (ex: Exception) {
                CloudCallOutcome.Failure(friendlyExceptionMessage(ex))
            } finally {
                conn?.disconnect()
            }

            when (outcome) {
                is CloudCallOutcome.Success -> return outcome
                is CloudCallOutcome.Failure -> {
                    lastFailure = outcome
                    if (outcome.httpCode != 404 && outcome.httpCode != 503) return outcome
                }
            }
        }
        return lastFailure
    }

    private fun readStream(stream: InputStream?): String {
        if (stream == null) return ""
        return runCatching {
            BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
        }.getOrDefault("")
    }

    private fun extractApiErrorMessage(rawJson: String): String? {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) return null
        val jsonMsg = runCatching {
            val root = JSONObject(trimmed)
            root.optJSONObject("error")?.optString("message")?.takeIf { it.isNotBlank() }
                ?: root.optString("message").takeIf { it.isNotBlank() }
                ?: root.optString("error_description").takeIf { it.isNotBlank() }
        }.getOrNull()
        if (jsonMsg != null) return jsonMsg
        return trimmed.replace(Regex("\\s+"), " ").take(160)
    }

    private fun formatHttpFailure(code: Int, parsedMsg: String?, apiKey: String): String {
        if (code == 401 && apiKey.startsWith("AQ.")) {
            val detail = parsedMsg?.let { " ($it)" }.orEmpty()
            return "HTTP 401 Unauthorized$detail — Brand-new Google AQ. keys take ~60s to activate. Wait a moment and tap Test Connection again, or verify the full key was pasted."
        }
        return if (parsedMsg.isNullOrBlank()) {
            "HTTP $code"
        } else {
            "HTTP $code: $parsedMsg"
        }
    }

    private fun friendlyExceptionMessage(ex: Throwable): String {
        return when (ex) {
            is UnknownHostException -> "No internet connection (DNS lookup failed)."
            is SocketTimeoutException -> "Timed out waiting for AI server — try again."
            is SecurityException -> "App needs INTERNET permission — please reinstall the updated build."
            else -> ex.message?.take(120) ?: ex.javaClass.simpleName
        }
    }
}
