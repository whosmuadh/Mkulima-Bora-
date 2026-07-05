package com.example.mkulimabora.data

import java.util.UUID

/**
 * Modernized Data Models for Mkulima Bora Community.
 */
data class FarmPost(
    val id: String = UUID.randomUUID().toString(),
    val farmerName: String = "",
    val initials: String = "",
    val avatarColor: Long = 0xFF166534,
    val location: String = "",
    val timeAgo: String = "",
    val postEmoji: String = "",
    val caption: String = "",
    val tags: List<String> = emptyList(),
    val likes: Int = 0,
    val comments: Int = 0,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val productName: String? = null,
    val productPrice: String? = null
)

data class FarmComment(
    val id: String = UUID.randomUUID().toString(),
    val userName: String = "",
    val initials: String = "",
    val avatarColor: Long = 0xFF166534,
    val text: String = "",
    val timeAgo: String = ""
)

data class FarmerStory(
    val id: String = UUID.randomUUID().toString(),
    val farmerName: String = "",
    val initials: String = "",
    val avatarColor: Long = 0xFF166534,
    val hasUnread: Boolean = true
)

object SampleData {
    val stories = listOf(
        FarmerStory(farmerName = "You", initials = "YO", hasUnread = false),
        FarmerStory(farmerName = "Kamau", initials = "KA"),
        FarmerStory(farmerName = "Sarah", initials = "SA"),
        FarmerStory(farmerName = "Peter", initials = "PE"),
        FarmerStory(farmerName = "Achieng", initials = "AC")
    )

    val posts = listOf(
        FarmPost(
            farmerName = "Kamau wa Farm",
            initials = "KF",
            location = "Nakuru",
            timeAgo = "2h ago",
            postEmoji = "🌽",
            caption = "The maize crop is looking excellent after the recent rains. Proper mulching really made a difference this season!",
            tags = listOf("Maize", "Harvest", "Organic"),
            likes = 124,
            comments = 8,
            productName = "Hybrid Maize Seedlings",
            productPrice = "Ksh 1,200"
        ),
        FarmPost(
            farmerName = "Sarah Wambui",
            initials = "SW",
            location = "Kiambu",
            timeAgo = "5h ago",
            postEmoji = "🍓",
            caption = "Starting my strawberry journey! Any tips for managing birds without harmful chemicals?",
            tags = listOf("Strawberries", "NewFarmer", "Nature"),
            likes = 89,
            comments = 15
        )
    )

    val comments = mapOf(
        posts[0].id to listOf(
            FarmComment(userName = "Sarah W", initials = "SW", text = "Great yield! Which fertilizer did you use?", timeAgo = "1h ago"),
            FarmComment(userName = "Peter O", initials = "PO", text = "I need some of those seedlings.", timeAgo = "30m ago")
        )
    )
}
