package com.example.data.remote

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "ClinicalAiRepo"
private const val PRIMARY_TIMEOUT_MS = 45_000L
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
    "deadline exceeded",
)

sealed interface AiAnalysisState {
    data object Idle : AiAnalysisState
    data object Loading : AiAnalysisState
    data class Streaming(val text: String) : AiAnalysisState
    data class Success(val text: String) : AiAnalysisState
    data class Error(val message: String) : AiAnalysisState
}

class ClinicalAiRepository {
    private val systemPrompt = content {
        text(
            "You are KitPham Clinical Reasoning AI, a specialized Pakistani clinical pharmacy & pharmacology assistant. " +
                "Provide evidence-based, concise, structured medical guidance tailored to Pakistani drug brands, generic equivalents, " +
                "and clinical safety. Always highlight high-risk drug-drug interactions, organ cautions (renal/hepatic), pregnancy flags, " +
                "and advise consulting a licensed Pakistani physician or pharmacist before changing prescribed therapy. " +
                "Respond in the language requested by the user (English or Urdu)."
        )
    }

    // High thinking mode per project specification: gemini-4-carbon with ThinkingLevel.HIGH and NO maxOutputTokens.
    private val primaryHighThinkingModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-carbon",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.HIGH
                }
            },
            systemInstruction = systemPrompt
        )
    }

    private val fallbackFastModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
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

    fun streamDeepClinicalAnalysis(prompt: String): Flow<AiAnalysisState> = flow {
        emit(AiAnalysisState.Loading)
        try {
            val result = try {
                withTimeout(PRIMARY_TIMEOUT_MS) {
                    val buffer = StringBuilder()
                    primaryHighThinkingModel.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            emit(AiAnalysisState.Streaming(buffer.toString()))
                        }
                    }
                    buffer.toString()
                }
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                Log.w(TAG, "Primary gemini-4-carbon timed out; failing over to flash-lite", e)
                runFallback(prompt) { partial -> emit(AiAnalysisState.Streaming(partial)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!isTransientAiFailure(e)) throw e
                Log.w(TAG, "Primary gemini-4-carbon hit transient error; failing over", e)
                runFallback(prompt) { partial -> emit(AiAnalysisState.Streaming(partial)) }
            }

            if (result.isNotBlank()) {
                emit(AiAnalysisState.Success(result))
            } else {
                emit(AiAnalysisState.Error("Clinical AI returned an empty response. Please refine your query."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Clinical AI timed out after fallback", e)
            emit(AiAnalysisState.Error("Clinical AI request timed out. Check internet connection and try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Clinical AI analysis failed", e)
            emit(AiAnalysisState.Error(e.localizedMessage ?: "Clinical AI analysis failed."))
        }
    }

    private suspend fun runFallback(
        prompt: String,
        onChunk: suspend (String) -> Unit
    ): String = withTimeout(FALLBACK_TIMEOUT_MS) {
        val buffer = StringBuilder()
        fallbackFastModel.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
                onChunk(buffer.toString())
            }
        }
        buffer.toString()
    }
}
