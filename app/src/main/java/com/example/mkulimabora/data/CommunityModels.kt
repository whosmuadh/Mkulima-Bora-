package com.example.mkulimabora.data

import com.google.firebase.Timestamp
import java.util.UUID

/**
 * Modern Data Models for Mkulima Bora Community.
 */
data class CommunityPost(
    val id: String = UUID.randomUUID().toString(),
    val userId: String = "",
    val username: String = "",
    val userProfilePic: String? = null,
    val caption: String = "",
    val imageUrl: String? = null,
    val timestamp: Timestamp = Timestamp.now(),
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val likedBy: List<String> = emptyList(),
    val savedBy: List<String> = emptyList()
)

data class CommunityComment(
    val id: String = UUID.randomUUID().toString(),
    val postId: String = "",
    val userId: String = "",
    val username: String = "",
    val userProfilePic: String? = null,
    val text: String = "",
    val timestamp: Timestamp = Timestamp.now()
)

data class CommunityStory(
    val id: String = UUID.randomUUID().toString(),
    val userId: String = "",
    val username: String = "",
    val userProfilePic: String? = null,
    val mediaUrl: String = "",
    val timestamp: Timestamp = Timestamp.now()
)

data class CommunityUser(
    val uid: String = "",
    val username: String = "",
    val profilePic: String? = null,
    val bio: String = "",
    val followers: List<String> = emptyList(),
    val following: List<String> = emptyList()
)
