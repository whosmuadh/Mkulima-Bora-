package com.example.mkulimabora.ui.screens

import androidx.lifecycle.ViewModel
import com.example.mkulimabora.data.FarmComment
import com.example.mkulimabora.data.FarmPost
import com.example.mkulimabora.data.SampleData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SocialViewModel : ViewModel() {

    private val _posts = MutableStateFlow(SampleData.posts)
    val posts: StateFlow<List<FarmPost>> = _posts

    private val _comments = MutableStateFlow<Map<String, List<FarmComment>>>(SampleData.comments)
    val comments: StateFlow<Map<String, List<FarmComment>>> = _comments

    fun toggleLike(postId: String) {
        _posts.value = _posts.value.map { post ->
            if (post.id == postId) post.copy(
                isLiked = !post.isLiked,
                likes = if (post.isLiked) post.likes - 1 else post.likes + 1
            ) else post
        }
    }

    fun toggleSave(postId: String) {
        _posts.value = _posts.value.map { post ->
            if (post.id == postId) post.copy(isSaved = !post.isSaved) else post
        }
    }

    fun addComment(postId: String, text: String) {
        val newComment = FarmComment(
            id = java.util.UUID.randomUUID().toString(),
            userName = "You",
            initials = "YO",
            avatarColor = 0xFF166534,
            text = text,
            timeAgo = "Just now"
        )
        val updated = _comments.value.toMutableMap()
        val existing = updated[postId]?.toMutableList() ?: mutableListOf()
        existing.add(0, newComment)
        updated[postId] = existing
        _comments.value = updated

        _posts.value = _posts.value.map { post ->
            if (post.id == postId) post.copy(comments = post.comments + 1) else post
        }
    }

    fun addPost(caption: String, emoji: String, tags: List<String>, productName: String?, productPrice: String?) {
        val newPost = FarmPost(
            id = java.util.UUID.randomUUID().toString(),
            farmerName = "You",
            initials = "YO",
            avatarColor = 0xFF166534,
            location = "My Farm",
            timeAgo = "Just now",
            postEmoji = emoji,
            caption = caption,
            tags = tags,
            likes = 0,
            comments = 0,
            productName = productName?.ifBlank { null },
            productPrice = productPrice?.ifBlank { null }
        )
        _posts.value = listOf(newPost) + _posts.value
    }
}
