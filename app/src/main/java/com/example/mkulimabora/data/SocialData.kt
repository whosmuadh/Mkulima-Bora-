package com.example.mkulimabora.data

data class FarmerStory(
    val id: String,
    val farmerName: String,
    val initials: String,
    val avatarColor: Long,
    val location: String,
    val hasUnread: Boolean = true,
    val storyEmoji: String = "🌿"
)

data class FarmPost(
    val id: String,
    val farmerName: String,
    val initials: String,
    val avatarColor: Long,
    val location: String,
    val timeAgo: String,
    val postEmoji: String,
    val caption: String,
    val tags: List<String> = emptyList(),
    val likes: Int,
    val comments: Int,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val productName: String? = null,
    val productPrice: String? = null
)

data class FarmComment(
    val id: String,
    val userName: String,
    val initials: String,
    val avatarColor: Long,
    val text: String,
    val timeAgo: String,
    val likes: Int = 0
)

object SampleData {
    val stories = listOf(
        FarmerStory("1", "Your Story", "YO", 0xFF166534, "Add story", hasUnread = false, storyEmoji = "➕"),
        FarmerStory("2", "Mama Grace", "MG", 0xFF185FA5, "Kiambu", storyEmoji = "🥬"),
        FarmerStory("3", "John K.", "JK", 0xFF854F0B, "Meru", storyEmoji = "🥔"),
        FarmerStory("4", "Wanjiku F.", "WF", 0xFF0F6E56, "Nakuru", storyEmoji = "🌽"),
        FarmerStory("5", "Peter O.", "PO", 0xFF993C1D, "Kisumu", storyEmoji = "🍅"),
        FarmerStory("6", "Amina S.", "AS", 0xFF5B21B6, "Mombasa", storyEmoji = "🥭"),
        FarmerStory("7", "David M.", "DM", 0xFF0369A1, "Eldoret", storyEmoji = "🫘")
    )

    val posts = listOf(
        FarmPost(
            id = "1",
            farmerName = "Mama Grace Wambui",
            initials = "MG",
            avatarColor = 0xFF185FA5,
            location = "Kiambu County",
            timeAgo = "2 min ago",
            postEmoji = "🥬",
            caption = "Fresh sukuma wiki from my shamba this morning! Organic, no chemicals 🙏 Ready for pickup or delivery within Kiambu. Who wants some?",
            tags = listOf("organic", "sukumawiki", "kiambu", "freshproduce"),
            likes = 142,
            comments = 28,
            productName = "Sukuma Wiki",
            productPrice = "Ksh 25/kg"
        ),
        FarmPost(
            id = "2",
            farmerName = "John Kinyua",
            initials = "JK",
            avatarColor = 0xFF854F0B,
            location = "Meru County",
            timeAgo = "15 min ago",
            postEmoji = "🥔",
            caption = "My Irish potato harvest is looking amazing this season! Applying the tips from Mkulima AI about spacing and fertiliser really worked 💪 Selling at farm gate price — come and pick yours!",
            tags = listOf("potatoes", "harvest", "meru", "mkulimaai"),
            likes = 89,
            comments = 17,
            productName = "Irish Potatoes",
            productPrice = "Ksh 4,000/bag"
        ),
        FarmPost(
            id = "3",
            farmerName = "Wanjiku Farms",
            initials = "WF",
            avatarColor = 0xFF0F6E56,
            location = "Nakuru County",
            timeAgo = "1 hr ago",
            postEmoji = "🌽",
            caption = "Question for fellow farmers 🤔 Anyone else dealing with army worms this season? My maize in the lower field is badly affected. I tried Dipterex but it's not working well. Any advice? 🙏",
            tags = listOf("armyworms", "maize", "farmerhelp", "nakuru"),
            likes = 204,
            comments = 67
        ),
        FarmPost(
            id = "4",
            farmerName = "Amina Said",
            initials = "AS",
            avatarColor = 0xFF5B21B6,
            location = "Mombasa County",
            timeAgo = "2 hrs ago",
            postEmoji = "🥭",
            caption = "Our dried mango business is growing! Started with 50kg, now processing 500kg per week 🎉 Thank you to everyone who has ordered. Mkulima Bora really changed our lives 🙌",
            tags = listOf("driedmango", "agribusiness", "mombasa", "success"),
            likes = 521,
            comments = 93,
            productName = "Dried Mangoes",
            productPrice = "Ksh 500/250g pack"
        ),
        FarmPost(
            id = "5",
            farmerName = "Peter Ochieng",
            initials = "PO",
            avatarColor = 0xFF993C1D,
            location = "Kisumu County",
            timeAgo = "3 hrs ago",
            postEmoji = "🐄",
            caption = "Our Friesian cows are producing 30 litres per day after we switched to a better feed programme. Selling fresh milk daily — Ksh 60/litre. Bulk orders welcome! 🥛",
            tags = listOf("dairy", "milk", "kisumu", "friesian"),
            likes = 178,
            comments = 34,
            productName = "Fresh Milk",
            productPrice = "Ksh 60/litre"
        ),
        FarmPost(
            id = "6",
            farmerName = "David Mutua",
            initials = "DM",
            avatarColor = 0xFF0369A1,
            location = "Machakos County",
            timeAgo = "5 hrs ago",
            postEmoji = "🌶️",
            caption = "Bumper harvest of capsicum! These beauties took 90 days from transplanting 😍 Using drip irrigation made such a huge difference in water savings. Happy to share more about the setup.",
            tags = listOf("capsicum", "dripirrigation", "machakos", "horticulture"),
            likes = 312,
            comments = 45,
            productName = "Capsicum",
            productPrice = "Ksh 120/kg"
        )
    )

    val comments = mapOf(
        "1" to listOf(
            FarmComment("c1", "Peter O.", "PO", 0xFF993C1D, "Niko tayari! Nitunzie kilo 10 tafadhali 🙏", "1 min ago", 5),
            FarmComment("c2", "Agro Expert", "AE", 0xFF166534, "Great work Mama Grace! Organic produce is in high demand right now.", "3 min ago", 12),
            FarmComment("c3", "Njeri K.", "NK", 0xFF0F6E56, "Can you deliver to Ruiru? How much for 5kg?", "5 min ago", 2),
            FarmComment("c4", "John K.", "JK", 0xFF854F0B, "Always the freshest! 👏👏", "8 min ago", 8)
        ),
        "3" to listOf(
            FarmComment("c5", "Agro Expert", "AE", 0xFF166534, "Try Coragen (Rynaxypyr) — most effective against FAW. Apply early morning or evening.", "30 min ago", 45),
            FarmComment("c6", "John K.", "JK", 0xFF854F0B, "I had the same problem. Bulldock 2.5EC worked well for me, mix at 30ml per 20L.", "45 min ago", 31),
            FarmComment("c7", "Mama Grace", "MG", 0xFF185FA5, "Also try neem oil spray mixed with soap — organic and affordable 🌿", "1 hr ago", 18),
            FarmComment("c8", "David M.", "DM", 0xFF0369A1, "Ask Mkulima AI — it gave me a full treatment plan that saved my crop last month!", "1 hr ago", 22)
        ),
        "4" to listOf(
            FarmComment("c9", "Wanjiku F.", "WF", 0xFF0F6E56, "So inspiring Amina! How do you package them? 😍", "1 hr ago", 14),
            FarmComment("c10", "John K.", "JK", 0xFF854F0B, "We need to collaborate! I have mangoes in Meru 🥭", "2 hrs ago", 9)
        )
    )
}
