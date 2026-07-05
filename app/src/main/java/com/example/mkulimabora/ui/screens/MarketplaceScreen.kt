package com.example.mkulimabora.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.mkulimabora.data.CommunityPost
import com.example.mkulimabora.data.CommunityUser
import com.example.mkulimabora.ui.theme.PrimaryGreen
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen() {
    val viewModel: CommunityViewModel = viewModel()
    val posts by viewModel.posts.collectAsState()
    val currentUserId by viewModel.currentUserId.collectAsState()

    var showCreatePost by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mkulima Community", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { /* Search */ }) { Icon(Icons.Default.Search, null) }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreatePost = true }, containerColor = PrimaryGreen, contentColor = Color.White) {
                Icon(Icons.Default.Add, "Post")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            item { StoriesBar() }
            item { HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.3f)) }

            items(posts) { post ->
                PostItem(
                    post = post,
                    currentUserId = currentUserId ?: "",
                    onLike = { viewModel.onLikePost(post.id) }
                )
            }
        }
    }

    if (showCreatePost) {
        CreatePostDialog(
            onDismiss = { showCreatePost = false },
            onPost = { caption, uri ->
                viewModel.onCreatePost(caption, uri) { showCreatePost = false }
            }
        )
    }
}

@Composable
fun StoriesBar() {
    LazyRow(
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.size(65.dp).clip(CircleShape).background(Color.LightGray.copy(alpha = 0.4f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Add, null, tint = PrimaryGreen)
                }
                Text("Your Story", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
            }
        }
        // Placeholders
        items(5) { i ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.size(65.dp).clip(CircleShape).border(2.dp, PrimaryGreen, CircleShape).padding(3.dp)) {
                    Box(modifier = Modifier.fillMaxSize().clip(CircleShape).background(Color.Gray))
                }
                Text("Farmer $i", fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
fun PostItem(post: CommunityPost, currentUserId: String, onLike: () -> Unit) {
    val isLiked = post.likedBy.contains(currentUserId)

    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = post.userProfilePic,
                contentDescription = null,
                modifier = Modifier.size(38.dp).clip(CircleShape).background(Color.LightGray),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(post.username, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(
                    text = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(post.timestamp.toDate()),
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = {}) { Icon(Icons.Default.MoreVert, null) }
        }

        if (post.caption.isNotBlank()) {
            Text(
                text = post.caption,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }

        post.imageUrl?.let {
            AsyncImage(
                model = it,
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp),
                contentScale = ContentScale.Crop
            )
        }

        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
            IconButton(onClick = onLike) {
                Icon(
                    if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Like",
                    tint = if (isLiked) Color.Red else LocalContentColor.current
                )
            }
            IconButton(onClick = {}) { Icon(Icons.Outlined.ChatBubbleOutline, null) }
            IconButton(onClick = {}) { Icon(Icons.Default.Share, null) }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = {}) { Icon(Icons.Outlined.BookmarkBorder, null) }
        }

        if (post.likesCount > 0 || post.commentsCount > 0) {
            Text(
                text = "${post.likesCount} likes • ${post.commentsCount} comments",
                modifier = Modifier.padding(horizontal = 12.dp),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostDialog(onDismiss: () -> Unit, onPost: (String, Uri?) -> Unit) {
    var caption by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
        selectedImageUri = it
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp).navigationBarsPadding()) {
            Text("New Farm Post", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.height(16.dp))
            
            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("What's happening on your farm?") },
                minLines = 3
            )
            
            Spacer(Modifier.height(12.dp))
            
            if (selectedImageUri != null) {
                AsyncImage(
                    model = selectedImageUri,
                    contentDescription = null,
                    modifier = Modifier.size(100.dp).clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            
            TextButton(onClick = { launcher.launch("image/*") }) {
                Icon(Icons.Default.PhotoLibrary, null)
                Spacer(Modifier.width(8.dp))
                Text("Add Photo")
            }
            
            Button(
                onClick = { onPost(caption, selectedImageUri) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text("Post")
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}
