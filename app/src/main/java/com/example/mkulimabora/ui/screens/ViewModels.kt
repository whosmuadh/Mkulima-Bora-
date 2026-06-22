package com.example.mkulimabora.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mkulimabora.data.FirestoreService
import com.example.mkulimabora.network.MkulimaAIService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

data class UiChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val role: String,
    val content: String,
    val isLoading: Boolean = false,
    val imageFile: File? = null
)

class AIViewModel : ViewModel() {

    private val _messages = MutableStateFlow<List<UiChatMessage>>(
        listOf(
            UiChatMessage(
                role = "assistant",
                content = "👋 Habari! I'm **Mkulima AI**, your personal farming assistant.\n\nI provide predictive insights for planting and disease management.\n\nWhat can I help you with today?"
            )
        )
    )
    val messages: StateFlow<List<UiChatMessage>> = _messages

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadHistory()
    }

    private fun loadHistory() {
        viewModelScope.launch {
            val history = FirestoreService.getChatHistory()
            if (history.isNotEmpty()) {
                _messages.value = history.map { 
                    UiChatMessage(
                        role = it["role"] as? String ?: "user",
                        content = it["content"] as? String ?: ""
                    )
                }
            }
        }
    }

    /**
     * Sends message with optional predictive context (location/weather).
     */
    fun sendMessage(text: String, location: String? = null, weather: String? = null) {
        if (text.isBlank()) return

        val userMsg = UiChatMessage(role = "user", content = text)
        _messages.value = _messages.value + userMsg
        
        // Save user message to Firestore
        viewModelScope.launch { FirestoreService.saveChatMessage("user", text) }

        val loadingMsg = UiChatMessage(role = "assistant", content = "", isLoading = true)
        _messages.value = _messages.value + loadingMsg
        _isLoading.value = true

        viewModelScope.launch {
            // Passing location and weather for predictive planting advice
            val result = MkulimaAIService.getAdvice(text, location, weather)
            _messages.value = _messages.value.dropLast(1)

            result.onSuccess { reply ->
                val assistantMsg = UiChatMessage(role = "assistant", content = reply)
                _messages.value = _messages.value + assistantMsg
                // Save AI response to Firestore
                FirestoreService.saveChatMessage("assistant", reply)
            }.onFailure { error ->
                val errorMsg = UiChatMessage(
                    role = "assistant",
                    content = "⚠️ Predictive engine unavailable. Error: ${error.message}"
                )
                _messages.value = _messages.value + errorMsg
            }
            _isLoading.value = false
        }
    }

    fun clearChat() {
        _messages.value = listOf(
            UiChatMessage(
                role = "assistant",
                content = "👋 Habari! I'm **Mkulima AI**, your personal farming assistant.\n\nWhat can I help you with today?"
            )
        )
    }
}

class PlantScanViewModel : ViewModel() {

    private val _scanResult = MutableStateFlow<String?>(null)
    val scanResult: StateFlow<String?> = _scanResult

    private val _isAnalysing = MutableStateFlow(false)
    val isAnalysing: StateFlow<Boolean> = _isAnalysing

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun analysePlant(imageFile: File) {
        _isAnalysing.value = true
        _scanResult.value = null
        _error.value = null

        viewModelScope.launch {
            // Predictive insight: Identifying disease from photo via Cloud Function
            val result = MkulimaAIService.analysePlantImage(imageFile)
            result.onSuccess { diagnosis ->
                _scanResult.value = diagnosis
                // Save to Firestore history
                FirestoreService.saveScanResult(diagnosis)
            }.onFailure { error ->
                _error.value = "Analysis failed: ${error.message}"
            }
            _isAnalysing.value = false
        }
    }

    fun reset() {
        _scanResult.value = null
        _error.value = null
        _isAnalysing.value = false
    }
}
