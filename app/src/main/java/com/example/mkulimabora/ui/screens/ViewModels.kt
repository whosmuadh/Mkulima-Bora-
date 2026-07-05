package com.example.mkulimabora.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mkulimabora.network.MkulimaAIService
import com.google.firebase.ai.Chat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

private const val TAG = "MkulimaViewModels"

/**
 * Chat Message Model for UI
 */
data class UiChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val content: String,
    val isUser: Boolean,
    val isError: Boolean = false
)

/**
 * Professional Conversational Chat ViewModel
 */
class ChatViewModel : ViewModel() {
    // Shared multi-turn session initialized once
    private var chatSession: Chat = MkulimaAIService.startChatSession()

    private val _messages = MutableStateFlow<List<UiChatMessage>>(
        listOf(UiChatMessage(content = "Habari! I am Mkulima AI, your smart farming assistant. How can I help you with your farm today?", isUser = false))
    )
    val messages: StateFlow<List<UiChatMessage>> = _messages

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    /**
     * Sends a text prompt and handles multi-turn conversation context.
     * Uses the optimized background service with retry and timeout logic.
     */
    fun sendMessage(text: String) {
        val trimmedText = text.trim()
        if (trimmedText.isEmpty() || _isLoading.value) return

        // 1. Add user message to UI immediately
        val userMsg = UiChatMessage(content = trimmedText, isUser = true)
        _messages.value = _messages.value + userMsg
        
        // Save to Firestore
        viewModelScope.launch {
            com.example.mkulimabora.data.FirestoreService.saveChatMessage("user", trimmedText, "default_session")
        }
        
        _isLoading.value = true

        // 2. Perform AI request in the background (IO thread)
        viewModelScope.launch(Dispatchers.IO) {
            val result = MkulimaAIService.sendMessage(chatSession, trimmedText)
            
            // 3. Update UI on the Main thread
            withContext(Dispatchers.Main) {
                result.onSuccess { reply ->
                    // Append AI reply to the history
                    _messages.value = _messages.value + UiChatMessage(content = reply, isUser = false)
                    // Save AI response to Firestore
                    com.example.mkulimabora.data.FirestoreService.saveChatMessage("assistant", reply, "default_session")
                }.onFailure { error ->
                    Log.e(TAG, "Chat request failed", error)
                    _messages.value = _messages.value + UiChatMessage(
                        content = error.localizedMessage ?: "I encountered a connection issue. Please try again.",
                        isUser = false,
                        isError = true
                    )
                }
                _isLoading.value = false
            }
        }
    }

    /**
     * Resets the chat history and starts a fresh multi-turn session.
     */
    fun clearChat() {
        chatSession = MkulimaAIService.startChatSession()
        _messages.value = listOf(UiChatMessage(content = "New conversation started. How can I help you now?", isUser = false))
        _isLoading.value = false
    }
}

/**
 * Plant Doctor logic removed as requested.
 */
