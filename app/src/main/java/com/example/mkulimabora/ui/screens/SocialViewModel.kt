package com.example.mkulimabora.ui.screens

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mkulimabora.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class CommunityViewModel : ViewModel() {
    private val _posts = MutableStateFlow<List<CommunityPost>>(emptyList())
    val posts: StateFlow<List<CommunityPost>> = _posts

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing

    private val _currentUserId = MutableStateFlow<String?>(null)
    val currentUserId: StateFlow<String?> = _currentUserId

    init {
        _currentUserId.value = CommunityService.getCurrentUserId()
        observePosts()
    }

    private fun observePosts() {
        viewModelScope.launch {
            CommunityService.getPostsFlow().collectLatest {
                _posts.value = it
                _isRefreshing.value = false
            }
        }
    }

    fun onRefresh() {
        _isRefreshing.value = true
        observePosts()
    }

    fun onLikePost(postId: String) {
        viewModelScope.launch {
            CommunityService.toggleLike(postId)
        }
    }

    fun onCreatePost(caption: String, imageUri: Uri?, onComplete: () -> Unit) {
        viewModelScope.launch {
            CommunityService.createPost(caption, imageUri)
            onComplete()
        }
    }
}
