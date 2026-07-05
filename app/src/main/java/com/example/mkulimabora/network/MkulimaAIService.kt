package com.example.mkulimabora.network

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.Chat
import com.google.firebase.ai.type.FinishReason
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.RequestOptions
import com.google.firebase.ai.ai
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Modernized Unified AI Service for Mkulima Bora.
 * Powered by Firebase AI Logic with the production Gemini 3.5 Flash model.
 * Verified July 2026: Support for multi-turn chat and multimodal plant diagnosis.
 */
object MkulimaAIService {

    private const val TAG = "MkulimaAIService"

    // Official production model name for Gemini 3.5 family (July 2026)
    private const val MODEL_NAME = "gemini-3.5-flash"

    private val config = generationConfig {
        temperature = 0.7f
        topK = 40
        topP = 0.95f
        maxOutputTokens = 2048 // Increased to allow longer, detailed responses
    }

    // Increased timeouts to prevent the "3rd prompt timeout" issue
    private val options = RequestOptions(
        timeoutInMillis = 60_000L, // 60 seconds
        autoFunctionCallingTurnLimit = 10
    )

    // Firebase AI uses project configuration automatically
    private val generativeModel = Firebase.ai.generativeModel(
        modelName = MODEL_NAME,
        generationConfig = config,
        requestOptions = options,
        systemInstruction = content { 
            text("""
                You are Mkulima AI, an expert agricultural assistant serving farmers in East Africa. 
                Provide accurate, practical, easy-to-understand advice on crops, livestock, irrigation, 
                soil health, fertilizers, pest management, diseases, harvesting, climate-smart agriculture, 
                agricultural business, and sustainable farming.
                
                Keep your initial responses comprehensive but concise. 
                If a topic is very broad, provide the most important points first and ask if the user wants more detail.
                
                Ask follow-up questions whenever more information is needed.
                Never invent facts. If uncertain, explain the uncertainty.
                Be conversational like ChatGPT while remaining focused on agriculture.
                Format your responses using markdown for better readability.
            """.trimIndent())
        }
    )

    /**
     * Creates a new chat session to maintain conversation context (Multi-turn).
     */
    fun startChatSession(): Chat {
        Log.d(TAG, "Starting new multi-turn chat session with $MODEL_NAME")
        return generativeModel.startChat()
    }

    /**
     * Sends a message within a chat session and returns the response.
     * Includes logic to optimize history and handle retries for timeouts.
     */
    suspend fun sendMessage(session: Chat, prompt: String, retryCount: Int = 2): Result<String> = withContext(Dispatchers.IO) {
        Log.d(TAG, "AI Request [$MODEL_NAME] -> Prompt: $prompt")
        Log.d(TAG, "Current history size: ${session.history.size} messages")

        var currentAttempt = 0
        var lastError: Exception? = null

        while (currentAttempt <= retryCount) {
            try {
                if (currentAttempt > 0) Log.d(TAG, "Retrying AI Request... Attempt $currentAttempt")
                
                val response = session.sendMessage(prompt)
                var text = response.text
                
                // Handle response being cut off due to token limits
                val finishReason = response.candidates.firstOrNull()?.finishReason
                if (finishReason == FinishReason.MAX_TOKENS) {
                    Log.w(TAG, "Response truncated due to MAX_TOKENS")
                    text += "\n\n*(Note: This response was very detailed and was cut off. Please ask me to 'continue' if you need more information.)*"
                }

                if (text != null) {
                    Log.d(TAG, "AI Response [$MODEL_NAME] -> Success (Attempt ${currentAttempt + 1})")
                    return@withContext Result.success(text)
                } else {
                    throw Exception("Received an empty response from Gemini.")
                }
            } catch (e: Exception) {
                lastError = e
                val errorMsg = e.message ?: ""
                Log.w(TAG, "Attempt ${currentAttempt + 1} failed: $errorMsg")
                
                // Only retry for transient network issues or timeouts
                if (errorMsg.contains("timeout") || errorMsg.contains("Unable to resolve host") || errorMsg.contains("429")) {
                    currentAttempt++
                    if (currentAttempt <= retryCount) {
                        val waitTime = 2000L * currentAttempt
                        Log.d(TAG, "Waiting ${waitTime}ms before retry...")
                        delay(waitTime)
                    }
                } else {
                    break // Non-transient error, stop retrying
                }
            }
        }

        Log.e(TAG, "AI Response [$MODEL_NAME] -> Final Failure after ${currentAttempt} retries")
        Result.failure(handleApiError(lastError ?: Exception("Unknown error")))
    }

    /**
     * Multimodal analysis for the Plant Doctor feature.
     */
    suspend fun analyzePlantImage(imageBitmap: Bitmap, retryCount: Int = 1): Result<String> = withContext(Dispatchers.IO) {
        Log.d(TAG, "AI Multimodal Request [$MODEL_NAME] -> Analyzing Image...")
        
        var currentAttempt = 0
        var lastError: Exception? = null

        while (currentAttempt <= retryCount) {
            try {
                if (currentAttempt > 0) Log.d(TAG, "Retrying AI Multimodal Request... Attempt $currentAttempt")
                
                val inputContent = content {
                    image(imageBitmap)
                    text("""
                        Analyze this plant image for diseases, pests, or nutritional deficiencies.
                        1. Identify the specific issue if possible.
                        2. Explain the symptoms visible in the photo.
                        3. Explain likely causes.
                        4. Recommend practical organic and chemical treatments available in East Africa.
                        5. Recommend prevention measures for the future.
                        If the image quality is too low to be sure, gracefully explain why and ask for a clearer photo.
                        
                        Format your response clearly using headers and bullet points.
                    """.trimIndent())
                }
                val response = generativeModel.generateContent(inputContent)
                val text = response.text
                if (text != null) {
                    Log.d(TAG, "AI Multimodal Response [$MODEL_NAME] -> Success (Attempt ${currentAttempt + 1})")
                    return@withContext Result.success(text)
                } else {
                    throw Exception("Analysis failed. Gemini returned no data.")
                }
            } catch (e: Exception) {
                lastError = e
                val errorMsg = e.message ?: ""
                Log.w(TAG, "Multimodal Attempt ${currentAttempt + 1} failed: $errorMsg")

                // Retry for demand or network issues
                if (errorMsg.contains("demand") || errorMsg.contains("429") || errorMsg.contains("timeout") || errorMsg.contains("Unable to resolve host")) {
                    currentAttempt++
                    if (currentAttempt <= retryCount) {
                        val waitTime = 3000L * currentAttempt
                        delay(waitTime)
                    }
                } else {
                    break
                }
            }
        }
        
        Log.e(TAG, "AI Multimodal Response [$MODEL_NAME] -> Final Failure")
        Result.failure(handleApiError(lastError ?: Exception("Unknown error")))
    }

    private fun handleApiError(e: Exception): Exception {
        val message = e.message ?: ""
        Log.e(TAG, "Detailed API Error Mapping: $message")
        return when {
            message.contains("401") || message.contains("403") -> 
                Exception("Authentication error. Please ensure Firebase AI Logic is enabled.")
            message.contains("429") || message.contains("demand") -> 
                Exception("The AI is very busy helping other farmers right now. Please wait a moment and tap 'Analyze Now' again.")
            message.contains("404") -> 
                Exception("AI model not found. Please update the app.")
            message.contains("timeout") -> 
                Exception("Request timed out. Please check your internet and try again.")
            message.contains("Unable to resolve host") -> 
                Exception("No internet connection detected.")
            else -> Exception("Something went wrong: ${e.localizedMessage}")
        }
    }
}
