package com.example.mkulimabora.ui.screens

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mkulimabora.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CommunityViewModel : ViewModel() {
    
    private val _uiState = MutableStateFlow(CommunityUiState())
    val uiState: StateFlow<CommunityUiState> = _uiState

    init {
        _uiState.update { it.copy(currentUserId = CommunityService.getCurrentUserId()) }
        observePosts()
        observeNotifications()
    }

    private fun observePosts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            CommunityService.getPostsFlow().collectLatest { posts ->
                _uiState.update { it.copy(posts = posts, isLoading = false, error = null) }
            }
        }
    }

    private fun observeNotifications() {
        viewModelScope.launch {
            CommunityService.getNotificationsFlow().collectLatest { notifs ->
                _uiState.update { it.copy(notificationsCount = notifs.count { !it.isRead }) }
            }
        }
    }

    fun onLikePost(postId: String) {
        viewModelScope.launch {
            CommunityService.toggleLike(postId)
        }
    }

    fun onDeletePost(postId: String) {
        viewModelScope.launch {
            CommunityService.deletePost(postId)
        }
    }

    fun onCreatePost(caption: String, imageUri: Uri?, onComplete: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isPosting = true) }
            val result = CommunityService.createPost(caption, imageUri)
            _uiState.update { it.copy(isPosting = false) }
            if (result.isSuccess) onComplete()
            else _uiState.update { it.copy(error = result.exceptionOrNull()?.message) }
        }
    }
}

data class CommunityUiState(
    val posts: List<CommunityPost> = emptyList(),
    val isLoading: Boolean = false,
    val isPosting: Boolean = false,
    val currentUserId: String? = null,
    val error: String? = null,
    val notificationsCount: Int = 0
)
