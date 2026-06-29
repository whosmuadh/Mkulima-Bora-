package com.example.mkulimabora.network

import android.util.Base64
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.functions.functions
import kotlinx.coroutines.tasks.await
import java.io.File

/**
 * Service that handles all AI interactions via secure Firebase Cloud Functions.
 * Provides predictive insights for crop diseases and weather-based planting advice.
 */
object MkulimaAIService {

    private val functions = Firebase.functions

    private val farmingSystemPrompt = """
        You are Mkulima AI, an expert agricultural assistant for Kenyan farmers. 
        Provide practical, budget-friendly advice. Use product names available in Kenya.
    """.trimIndent()

    /**
     * Fetches weather forecast and predictive farming advice for a location.
     */
    suspend fun getWeatherData(location: String): Result<String> {
        return try {
            val result = functions
                .getHttpsCallable("getWeatherAdvice")
                .call(mapOf("location" to location))
                .await()

            @Suppress("UNCHECKED_CAST")
            val data = result.data as? Map<String, Any>
            val text = data?.get("text") as? String
            
            Result.success(text ?: "Weather data unavailable.")
        } catch (e: Exception) {
            Log.e("MkulimaAI", "Weather error", e)
            Result.failure(e)
        }
    }

    /**
     * Sends a text prompt to the cloud for farming advice.
     */
    suspend fun getAdvice(
        userPrompt: String,
        location: String? = null,
        weather: String? = null
    ): Result<String> {
        return try {
            val context = buildString {
                if (location != null) append("Location: $location\n")
                if (weather != null) append("Current Weather: $weather\n")
            }
            val fullPrompt = "$farmingSystemPrompt\n\n$context\nUser Question: $userPrompt"
            val result = functions
                .getHttpsCallable("getMkulimaAdvice")
                .call(mapOf("prompt" to fullPrompt))
                .await()

            @Suppress("UNCHECKED_CAST")
            val data = result.data as? Map<String, Any>
            val text = data?.get("text") as? String
            
            Result.success(text ?: "I'm sorry, I couldn't generate a response.")
        } catch (e: Exception) {
            Log.e("MkulimaAI", "Function error", e)
            Result.failure(e)
        }
    }

    /**
     * Sends a plant image to the cloud for expert disease identification.
     */
    suspend fun analysePlantImage(imageFile: File): Result<String> {
        return try {
            val imageBytes = imageFile.readBytes()
            val base64Image = Base64.encodeToString(imageBytes, Base64.NO_WRAP)

            val result = functions
                .getHttpsCallable("analysePlantImage")
                .call(mapOf("imageBase64" to base64Image))
                .await()

            @Suppress("UNCHECKED_CAST")
            val data = result.data as? Map<String, Any>
            val text = data?.get("text") as? String
            
            Result.success(text ?: "Analysis failed. Please try a clearer photo.")
        } catch (e: Exception) {
            Log.e("MkulimaAI", "Image Analysis error", e)
            Result.failure(e)
        }
    }
}
