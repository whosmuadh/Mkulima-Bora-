package com.example.mkulimabora.data

import com.google.firebase.Timestamp
import java.util.UUID

/**
 * Production-ready Data Models for Mkulima Bora Social Platform.
 */

data class CommunityPost(
    val id: String = UUID.randomUUID().toString(),
    val userId: String = "",
    val username: String = "",
    val userProfilePic: String? = null,
    val caption: String = "",
    val imageUrl: String? = null,
    val timestamp: Timestamp = Timestamp.now(),
    val likedBy: List<String> = emptyList(),
    val savedBy: List<String> = emptyList(),
    val commentsCount: Int = 0
)

data class CommunityComment(
    val id: String = UUID.randomUUID().toString(),
    val userId: String = "",
    val username: String = "",
    val userProfilePic: String? = null,
    val text: String = "",
    val timestamp: Timestamp = Timestamp.now()
)

data class CommunityUser(
    val uid: String = "",
    val username: String = "",
    val profilePic: String? = null,
    val bio: String = "",
    val followers: List<String> = emptyList(),
    val following: List<String> = emptyList(),
    val postCount: Int = 0
)

data class ChatRoom(
    val id: String = "",
    val userIds: List<String> = emptyList(),
    val lastMessage: String = "",
    val lastTimestamp: Timestamp = Timestamp.now(),
    val typingUsers: List<String> = emptyList()
)

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val senderId: String = "",
    val text: String = "",
    val imageUrl: String? = null,
    val timestamp: Timestamp = Timestamp.now(),
    val isRead: Boolean = false
)

data class CommunityNotification(
    val id: String = UUID.randomUUID().toString(),
    val type: String = "", // "like", "comment", "follow", "message"
    val fromUserId: String = "",
    val fromUsername: String = "",
    val targetPostId: String? = null,
    val timestamp: Timestamp = Timestamp.now(),
    val isRead: Boolean = false
)
