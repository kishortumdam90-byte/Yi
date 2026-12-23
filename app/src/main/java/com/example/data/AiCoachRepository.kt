package com.example.data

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

private const val TAG = "AiCoachRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

class AiCoachRepository {

    private val coachSchema = Schema.obj(
        properties = mapOf(
            "overallScore" to Schema.integer(description = "Overall singing score 0 to 100"),
            "pitchAccuracy" to Schema.integer(description = "Pitch / Sur accuracy 0 to 100"),
            "rhythmAccuracy" to Schema.integer(description = "Rhythm / Taal accuracy 0 to 100"),
            "timingScore" to Schema.integer(description = "Lyric phrasing & timing 0 to 100"),
            "vocalClarity" to Schema.integer(description = "Vocal clarity & mic dynamics 0 to 100"),
            "consistencyScore" to Schema.integer(description = "Consistency across session 0 to 100"),
            "badgeTitle" to Schema.string(description = "Short poetic badge like Sur Maestro or Rising Nightingle"),
            "summary" to Schema.string(description = "Concise 2-sentence singing analysis"),
            "strengths" to Schema.array(items = Schema.string(), description = "2 to 3 strengths"),
            "improvements" to Schema.array(items = Schema.string(), description = "2 to 3 actionable tips"),
            "practiceDrill" to Schema.string(description = "1 specific Indian vocal riyaaz exercise"),
            "encouragementLine" to Schema.string(description = "Warm motivating 1-line feedback matching requested language")
        )
    )

    private val systemPrompt = content {
        text(
            "You are an expert Indian Classical & Bollywood AI Singing Coach inside the Indian Karaoke app. " +
                "Analyze the singer's real microphone telemetry objectively and constructively. " +
                "Be honest: if active singing ratio or pitch samples are very low, reflect that fairly in scores " +
                "and suggest a warm-up riyaaz rather than inflating scores. Keep tips concise, practical, and encouraging."
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = coachSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; failing over to gemini-3.5-flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun analyzePerformance(
        song: KaraokeSong,
        metrics: RecordingSessionMetrics,
        effects: VocalEffectsConfig,
        feedbackLanguage: String
    ): Result<AiCoachResult> {
        val topSwaras = metrics.swaraHits.entries
            .sortedByDescending { it.value }
            .take(5)
            .joinToString(", ") { "${it.key}(${it.value}x)" }
            .ifBlank { "None detected" }

        val prompt = """
            Analyze this karaoke vocal performance telemetry and return JSON matching the schema.
            Feedback language preference: $feedbackLanguage (write encouragementLine and coaching tips clearly in $feedbackLanguage or natural Hinglish if Hindi).
            Song: "${song.title}" (${song.language}, ${song.category}, Raga: ${song.ragaName}, ${song.bpm} BPM)
            Recorded duration: ${metrics.durationSec}s
            Detected pitch samples: ${metrics.pitchSamplesCount}
            Average vocal pitch: ${"%.1f".format(metrics.averagePitchHz)} Hz
            In-tune swara stability: ${metrics.pitchStabilityPercent}%
            Top Indian Swaras sung: $topSwaras
            Average mic level: ${"%.1f".format(metrics.averageVolumeDb)} dB
            Clipping ratio: ${"%.2f".format(metrics.clippedRatio * 100f)}%
            Active singing ratio: ${"%.0f".format(metrics.activeSingingRatio * 100f)}%
            Studio FX used: ${effects.summary()}
        """.trimIndent()

        return try {
            val jsonString = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("AI Coach returned an empty response."))
            }

            val json = JSONObject(jsonString)
            val strengthsArr = json.optJSONArray("strengths")
            val strengths = buildList {
                if (strengthsArr != null) {
                    for (i in 0 until strengthsArr.length()) add(strengthsArr.optString(i))
                }
            }.filter { it.isNotBlank() }

            val improvementsArr = json.optJSONArray("improvements")
            val improvements = buildList {
                if (improvementsArr != null) {
                    for (i in 0 until improvementsArr.length()) add(improvementsArr.optString(i))
                }
            }.filter { it.isNotBlank() }

            Result.success(
                AiCoachResult(
                    overallScore = json.optInt("overallScore", 70).coerceIn(0, 100),
                    pitchAccuracy = json.optInt("pitchAccuracy", 70).coerceIn(0, 100),
                    rhythmAccuracy = json.optInt("rhythmAccuracy", 70).coerceIn(0, 100),
                    timingScore = json.optInt("timingScore", 70).coerceIn(0, 100),
                    vocalClarity = json.optInt("vocalClarity", 70).coerceIn(0, 100),
                    consistencyScore = json.optInt("consistencyScore", 70).coerceIn(0, 100),
                    badgeTitle = json.optString("badgeTitle", "Swar Rising"),
                    summary = json.optString("summary", "Steady effort on your vocal take."),
                    strengths = strengths,
                    improvements = improvements,
                    practiceDrill = json.optString("practiceDrill", "Practice slow Sa-Pa-Sa sustained holds for 5 minutes."),
                    encouragementLine = json.optString("encouragementLine", "Keep singing every day — your sur keeps growing!")
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI Coach timed out after fallback", e)
            Result.failure(Exception("AI Coach timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI Coach analysis failed", e)
            Result.failure(e)
        }
    }
}
