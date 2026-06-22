package com.example.mkulimabora.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mkulimabora.data.FarmComment
import com.example.mkulimabora.data.FarmPost
import com.example.mkulimabora.data.FarmerStory
import com.example.mkulimabora.data.SampleData
import com.example.mkulimabora.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceScreen(onNavigateToCheckout: (String, String) -> Unit) {
    val viewModel: SocialViewModel = viewModel()
    val posts by viewModel.posts.collectAsState()
    val commentsMap by viewModel.comments.collectAsState()
    var showNewPost by remember { mutableStateOf(false) }
    var selectedPostId by remember { mutableStateOf<String?>(null) }

    if (selectedPostId != null) {
        val post = posts.find { it.id == selectedPostId }
        if (post != null) {
            CommentsSheet(
                post = post,
                comments = commentsMap[post.id] ?: emptyList(),
                onClose = { selectedPostId = null },
                onAddComment = { text -> viewModel.addComment(post.id, text) },
                onLike = { viewModel.toggleLike(post.id) },
                onBuy = { onNavigateToCheckout(post.productName ?: post.farmerName, post.productPrice ?: "") }
            )
            return
        }
    }

    if (showNewPost) {
        NewPostSheet(
            onDismiss = { showNewPost = false },
            onPost = { caption, emoji, tags, productName, productPrice ->
                viewModel.addPost(caption, emoji, tags, productName, productPrice)
                showNewPost = false
            }
        )
        return
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showNewPost = true },
                containerColor = PrimaryGreen,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Post", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item { StoriesRow(stories = SampleData.stories) }
            item { HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)) }
            items(posts, key = { it.id }) { post ->
                PostCard(
                    post = post,
                    onLike = { viewModel.toggleLike(post.id) },
                    onSave = { viewModel.toggleSave(post.id) },
                    onComment = { selectedPostId = post.id },
                    onBuy = {
                        if (post.productName != null) onNavigateToCheckout(post.productName, post.productPrice ?: "")
                    }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
            }
        }
    }
}

@Composable
fun StoriesRow(stories: List<FarmerStory>) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.background(MaterialTheme.colorScheme.surface)
    ) {
        items(stories) { story -> StoryItem(story) }
    }
}

@Composable
fun StoryItem(story: FarmerStory) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(68.dp)) {
        Box(
            modifier = Modifier
                .size(66.dp)
                .background(
                    if (story.hasUnread)
                        Brush.linearGradient(listOf(PrimaryGreenMid, PrimaryGreen, AmberPrimary))
                    else
                        Brush.linearGradient(listOf(MaterialTheme.colorScheme.outline, MaterialTheme.colorScheme.outline)),
                    CircleShape
                )
                .padding(3.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                    .padding(3.dp)
                    .background(Color(story.avatarColor), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(story.storyEmoji, fontSize = if (story.id == "1") 20.sp else 24.sp)
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            story.farmerName.split(" ").first(),
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = if (story.hasUnread) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (story.hasUnread) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
fun PostCard(
    post: FarmPost,
    onLike: () -> Unit,
    onSave: () -> Unit,
    onComment: () -> Unit,
    onBuy: () -> Unit
) {
    var showFullCaption by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
        // Header
        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(40.dp).background(Color(post.avatarColor), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(post.initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(post.farmerName, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.LocationOn, null, modifier = Modifier.size(11.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(post.location, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("·", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    Text(post.timeAgo, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            IconButton(onClick = {}) {
                Icon(Icons.Default.MoreVert, contentDescription = "More", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Image area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(
                    Brush.verticalGradient(listOf(
                        Color(post.avatarColor).copy(alpha = 0.15f),
                        GreenBg,
                        Color(post.avatarColor).copy(alpha = 0.08f)
                    ))
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(post.postEmoji, fontSize = 100.sp)
            if (post.productName != null) {
                Card(
                    modifier = Modifier.align(Alignment.BottomStart).padding(12.dp).clickable(onClick = onBuy),
                    colors = CardDefaults.cardColors(containerColor = PrimaryGreenDark),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.ShoppingBag, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Column {
                            Text(post.productName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            if (post.productPrice != null) Text(post.productPrice, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Actions
        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onLike) {
                Icon(
                    if (post.isLiked) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Like",
                    tint = if (post.isLiked) Color(0xFFE53935) else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(26.dp)
                )
            }
            IconButton(onClick = onComment) {
                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comment", modifier = Modifier.size(24.dp))
            }
            IconButton(onClick = {}) {
                Icon(Icons.Outlined.Send, contentDescription = "Share", modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onSave) {
                Icon(
                    if (post.isSaved) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "Save",
                    tint = if (post.isSaved) PrimaryGreen else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        if (post.likes > 0) {
            Text("${post.likes} likes", modifier = Modifier.padding(horizontal = 14.dp), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }

        // Caption
        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp)) {
            val shortName = post.farmerName.split(" ").first()
            Text(shortName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("  ", fontSize = 13.sp)
            val displayCaption = if (showFullCaption || post.caption.length < 120) post.caption else post.caption.take(120) + "…"
            Text(displayCaption, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.clickable { showFullCaption = true })
        }
        if (!showFullCaption && post.caption.length >= 120) {
            Text("more", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 14.dp).clickable { showFullCaption = true })
        }

        if (post.tags.isNotEmpty()) {
            Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                post.tags.take(5).forEach { tag ->
                    Text("#$tag", color = BluePrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        if (post.comments > 0) {
            Text("View all ${post.comments} comments", modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp).clickable(onClick = onComment),
                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        }
        Spacer(Modifier.height(8.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsSheet(
    post: FarmPost,
    comments: List<FarmComment>,
    onClose: () -> Unit,
    onAddComment: (String) -> Unit,
    onLike: () -> Unit,
    onBuy: () -> Unit
) {
    var commentText by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Comments", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onClose) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp).navigationBarsPadding().imePadding(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(modifier = Modifier.size(36.dp).background(PrimaryGreen, CircleShape), contentAlignment = Alignment.Center) {
                        Text("YO", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Add a comment…", style = MaterialTheme.typography.bodySmall) },
                        shape = RoundedCornerShape(24.dp),
                        maxLines = 3,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = {
                            if (commentText.isNotBlank()) { onAddComment(commentText.trim()); commentText = ""; keyboardController?.hide() }
                        }),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen)
                    )
                    if (commentText.isNotBlank()) {
                        TextButton(onClick = { onAddComment(commentText.trim()); commentText = ""; keyboardController?.hide() }) {
                            Text("Post", color = PrimaryGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(bottom = 16.dp)) {
            item {
                Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(40.dp).background(Color(post.avatarColor), CircleShape), contentAlignment = Alignment.Center) {
                            Text(post.initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(post.farmerName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(post.timeAgo, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(post.postEmoji, fontSize = 28.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(post.caption, fontSize = 13.sp, lineHeight = 18.sp)
                    if (post.tags.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            post.tags.forEach { Text("#$it", color = BluePrimary, fontSize = 12.sp) }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onLike,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (post.isLiked) Color(0xFFFFEBEE) else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (post.isLiked) Color(0xFFE53935) else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Icon(if (post.isLiked) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${post.likes}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        if (post.productName != null) {
                            Button(
                                onClick = onBuy,
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Icon(Icons.Default.ShoppingCart, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Buy · ${post.productPrice}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                Spacer(Modifier.height(4.dp))
            }

            if (comments.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("💬", fontSize = 40.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("No comments yet", fontWeight = FontWeight.SemiBold)
                            Text("Be the first to comment!", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                        }
                    }
                }
            } else {
                items(comments, key = { it.id }) { comment -> CommentItem(comment) }
            }
        }
    }
}

@Composable
fun CommentItem(comment: FarmComment) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.Top) {
        Box(modifier = Modifier.size(36.dp).background(Color(comment.avatarColor), CircleShape), contentAlignment = Alignment.Center) {
            Text(comment.initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(comment.userName, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text(comment.timeAgo, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(2.dp))
            Text(comment.text, fontSize = 13.sp, lineHeight = 18.sp)
            Spacer(Modifier.height(4.dp))
            Text("Reply", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
        }
        if (comment.likes > 0) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Outlined.FavoriteBorder, null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${comment.likes}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewPostSheet(
    onDismiss: () -> Unit,
    onPost: (caption: String, emoji: String, tags: List<String>, productName: String?, productPrice: String?) -> Unit
) {
    var caption by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf("🌿") }
    var tagsText by remember { mutableStateOf("") }
    var productName by remember { mutableStateOf("") }
    var productPrice by remember { mutableStateOf("") }
    var isSelling by remember { mutableStateOf(false) }

    val emojis = listOf("🌿","🥬","🍅","🌽","🥔","🥭","🐄","🐔","🥚","🫘","🌶️","🧅","🍉","🌰","🌾","🥑","🍌","🫚","🥛","🍯")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Post", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, null) } },
                actions = {
                    TextButton(
                        onClick = {
                            val tags = tagsText.split(" ", ",").map { it.trim().removePrefix("#") }.filter { it.isNotBlank() }
                            onPost(caption, selectedEmoji, tags, if (isSelling) productName else null, if (isSelling) productPrice else null)
                        },
                        enabled = caption.isNotBlank()
                    ) {
                        Text("Share", color = if (caption.isNotBlank()) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Emoji row
            Text("Select produce or topic 👇", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(emojis) { emoji ->
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (emoji == selectedEmoji) GreenBg else MaterialTheme.colorScheme.surfaceVariant)
                            .border(if (emoji == selectedEmoji) BorderStroke(2.dp, PrimaryGreen) else BorderStroke(0.dp, Color.Transparent), RoundedCornerShape(12.dp))
                            .clickable { selectedEmoji = emoji },
                        contentAlignment = Alignment.Center
                    ) { Text(emoji, fontSize = 26.sp) }
                }
            }

            // Preview
            Box(
                modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(listOf(GreenBg, MaterialTheme.colorScheme.surfaceVariant))),
                contentAlignment = Alignment.Center
            ) { Text(selectedEmoji, fontSize = 80.sp) }

            // Caption
            OutlinedTextField(
                value = caption,
                onValueChange = { if (it.length <= 500) caption = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("What's on your shamba today?") },
                placeholder = { Text("Share a tip, sell your produce, or ask the community…") },
                minLines = 3, maxLines = 6,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen),
                supportingText = { Text("${caption.length}/500", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End) }
            )

            // Tags
            OutlinedTextField(
                value = tagsText, onValueChange = { tagsText = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Tags (optional)") },
                placeholder = { Text("organic harvest nairobi vegetables") },
                singleLine = true, shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen)
            )

            // Selling toggle
            Card(
                colors = CardDefaults.cardColors(containerColor = if (isSelling) GreenBg else MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ShoppingBag, null, tint = if (isSelling) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(10.dp))
                    Text("I'm selling something", modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                    Switch(checked = isSelling, onCheckedChange = { isSelling = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = PrimaryGreen))
                }
            }

            if (isSelling) {
                OutlinedTextField(
                    value = productName, onValueChange = { productName = it },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Product name") },
                    singleLine = true, shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen)
                )
                OutlinedTextField(
                    value = productPrice, onValueChange = { productPrice = it },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Price (e.g. Ksh 200/kg)") },
                    singleLine = true, shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen)
                )
            }

            Button(
                onClick = {
                    val tags = tagsText.split(" ", ",").map { it.trim().removePrefix("#") }.filter { it.isNotBlank() }
                    onPost(caption, selectedEmoji, tags, if (isSelling) productName else null, if (isSelling) productPrice else null)
                },
                enabled = caption.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Send, null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Share with Community", fontWeight = FontWeight.Bold)
            }
        }
    }
}
