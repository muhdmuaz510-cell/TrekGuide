package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import kotlin.math.max
import kotlin.math.roundToInt

private const val TAG = "TrekGuideAiClient"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class NatureIdResult(
    val commonName: String,
    val scientificName: String,
    val category: String,
    val confidence: Int,
    val regionNote: String,
    val description: String,
    val habitat: String,
    val interestingFact: String,
    val conservationNote: String
)

data class AiPlanDraft(
    val trailId: String,
    val matchScore: Int,
    val reason: String,
    val gearTips: List<String>,
    val safetyAdvice: String
)

object TrekGuideAiClient {

    private val natureSchema = Schema.obj(
        properties = mapOf(
            "commonName" to Schema.string(description = "Common name of the plant, animal, fungus, or landmark"),
            "scientificName" to Schema.string(description = "Scientific Latin name or geological classification"),
            "category" to Schema.enumeration(
                values = listOf("Plants", "Animals", "Landmarks"),
                description = "Primary nature category"
            ),
            "confidence" to Schema.integer(description = "Identification confidence percentage from 0 to 100"),
            "regionNote" to Schema.string(description = "Where it is typically found in Southeast Asia or Malaysia"),
            "description" to Schema.string(description = "Concise visual description of what is visible in the photo"),
            "habitat" to Schema.string(description = "Typical elevation and ecosystem habitat"),
            "interestingFact" to Schema.string(description = "One memorable educational fact for hikers"),
            "conservationNote" to Schema.string(description = "Safety, toxicity, or Leave-No-Trace conservation note")
        )
    )

    private val planSchema = Schema.obj(
        properties = mapOf(
            "recommendations" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "trailId" to Schema.string(description = "Exact trail id from the provided list"),
                        "matchScore" to Schema.integer(description = "Fit score from 50 to 99"),
                        "reason" to Schema.string(description = "Personalized 1-2 sentence explanation why this trail fits the hiker"),
                        "gearTips" to Schema.array(
                            items = Schema.string(),
                            description = "3-5 specific packing items tailored to this trail and hiker"
                        ),
                        "safetyAdvice" to Schema.string(description = "Concise trail-specific safety advice")
                    )
                ),
                description = "Top 3 to 4 recommended trails ordered by best match first"
            )
        )
    )

    private fun natureConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = natureSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun planConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = planSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryNatureModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = natureConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackNatureModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = natureConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val primaryPlanModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = planConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackPlanModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = planConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun scaleBitmapForAi(source: Bitmap, maxEdgePx: Int = 1024): Bitmap {
        val largest = max(source.width, source.height)
        if (largest <= maxEdgePx) return source
        val scale = maxEdgePx.toFloat() / largest.toFloat()
        val w = (source.width * scale).roundToInt().coerceAtLeast(1)
        val h = (source.height * scale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, w, h, true)
    }

    suspend fun identifyNatureSubject(bitmap: Bitmap): NatureIdResult {
        val scaled = scaleBitmapForAi(bitmap, maxEdgePx = 1024)
        val prompt = content {
            image(scaled)
            text(
                "You are a botanist, wildlife biologist, and geologist helping hikers in Malaysia and Southeast Asia. " +
                    "Identify the primary plant, flower, tree, animal, insect, or natural landmark in this photo. " +
                    "If the image is unclear or not a natural subject, state that honestly with low confidence and give a helpful photography tip in conservationNote. " +
                    "Respond strictly matching the JSON schema."
            )
        }

        val jsonText = runWithFallback(primaryNatureModel, fallbackNatureModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("Gemini returned an empty response.")
        }

        val obj = JSONObject(jsonText)
        return NatureIdResult(
            commonName = obj.optString("commonName", "Unidentified Subject"),
            scientificName = obj.optString("scientificName", "Unknown classification"),
            category = obj.optString("category", "Plants"),
            confidence = obj.optInt("confidence", 50).coerceIn(0, 100),
            regionNote = obj.optString("regionNote", "Southeast Asia"),
            description = obj.optString("description", ""),
            habitat = obj.optString("habitat", ""),
            interestingFact = obj.optString("interestingFact", ""),
            conservationNote = obj.optString("conservationNote", "")
        )
    }

    suspend fun planTreks(
        trails: List<TrailEntity>,
        fitnessLevel: String,
        experience: String,
        preferredDifficulty: String,
        availableHours: Int,
        preferredState: String,
        preferredDistanceKm: Int,
        objective: String
    ): List<AiPlanDraft> {
        val catalogSummary = trails.joinToString("\n") { t ->
            val country = StaticCatalogs.countryForState(t.state)
            "- id=${t.id} | name=${t.name} | country=$country | region=${t.state} | diff=${t.difficulty} | " +
                "dist=${t.distanceKm}km | timeMin=${t.durationMinutes} | elev=${t.elevationM}m | gear=${t.equipmentCsv}"
        }

        val prompt = """
            You are an expert Southeast Asian mountain guide and trek planner.
            Select the best 3 to 4 hiking trails from the catalog below that match the hiker's profile.
            Use ONLY exact trail `id` values from the catalog. Do not invent trails.

            Hiker profile:
            - Fitness level: $fitnessLevel
            - Hiking experience: $experience
            - Preferred difficulty: $preferredDifficulty
            - Available time: $availableHours hours
            - Preferred state/country: $preferredState
            - Target distance: ~$preferredDistanceKm km
            - Hiking objective: $objective

            Trail catalog:
            $catalogSummary
        """.trimIndent()

        val jsonText = runWithFallback(primaryPlanModel, fallbackPlanModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("Gemini returned an empty itinerary.")
        }

        val root = JSONObject(jsonText)
        val array = root.getJSONArray("recommendations")
        val validIds = trails.map { it.id }.toSet()
        val parsed = mutableListOf<AiPlanDraft>()

        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            val tid = item.optString("trailId", "")
            if (tid !in validIds) continue
            val gearArr = item.optJSONArray("gearTips")
            val gearList = if (gearArr != null) {
                (0 until gearArr.length()).mapNotNull { idx -> gearArr.optString(idx).takeIf { it.isNotBlank() } }
            } else {
                emptyList()
            }
            parsed.add(
                AiPlanDraft(
                    trailId = tid,
                    matchScore = item.optInt("matchScore", 80).coerceIn(50, 99),
                    reason = item.optString("reason", "Strong match for your preferences."),
                    gearTips = gearList,
                    safetyAdvice = item.optString("safetyAdvice", "Check weather and share your itinerary before starting.")
                )
            )
        }

        if (parsed.isEmpty()) {
            throw IllegalStateException("No matching trails were returned by Gemini. Please adjust filters and retry.")
        }
        return parsed
    }
}
