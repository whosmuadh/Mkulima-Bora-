package com.example.mkulimabora.ui.screens

import android.Manifest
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
import com.example.mkulimabora.ui.theme.PrimaryGreen
import com.example.mkulimabora.ui.theme.GreenBg
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen() {
    val viewModel: CommunityViewModel = viewModel()
    val state by viewModel.uiState.collectAsState()

    var showCreatePost by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mkulima Community", fontWeight = FontWeight.Bold) },
                actions = {
                    BadgedBox(badge = {
                        if (state.notificationsCount > 0) {
                            Badge { Text(state.notificationsCount.toString()) }
                        }
                    }) {
                        IconButton(onClick = { /* Navigate to Notifications */ }) {
                            Icon(Icons.Default.Notifications, "Notifications")
                        }
                    }
                    IconButton(onClick = { /* Navigate to Chats */ }) {
                        Icon(Icons.Default.Mail, "Messages")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreatePost = true },
                containerColor = PrimaryGreen,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, "Create Post")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (state.isLoading && state.posts.isEmpty()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = PrimaryGreen)
            } else if (state.posts.isEmpty()) {
                EmptyFeed(modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item { StoriesBar() }
                    item { HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.3f)) }
                    
                    items(state.posts, key = { it.id }) { post ->
                        PostItem(
                            post = post,
                            currentUserId = state.currentUserId ?: "",
                            onLike = { viewModel.onLikePost(post.id) },
                            onDelete = { viewModel.onDeletePost(post.id) }
                        )
                    }
                }
            }
            
            state.error?.let {
                Snackbar(modifier = Modifier.padding(16.dp).align(Alignment.BottomCenter)) {
                    Text(it)
                }
            }
        }
    }

    if (showCreatePost) {
        CreatePostDialog(
            isPosting = state.isPosting,
            onDismiss = { showCreatePost = false },
            onPost = { caption, uri ->
                viewModel.onCreatePost(caption, uri) { showCreatePost = false }
            }
        )
    }
}

@Composable
fun EmptyFeed(modifier: Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("🤠", fontSize = 48.sp)
        Text("No posts yet", fontWeight = FontWeight.Bold, color = Color.Gray)
        Text("Be the first farmer to share an update!", fontSize = 13.sp, color = Color.Gray)
    }
}

@Composable
fun StoriesBar() {
    LazyRow(contentPadding = PaddingValues(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.size(60.dp).clip(CircleShape).background(Color.LightGray.copy(alpha = 0.3f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Add, null, tint = PrimaryGreen)
                }
                Text("Your Story", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
fun PostItem(post: CommunityPost, currentUserId: String, onLike: () -> Unit, onDelete: () -> Unit) {
    val isLiked = post.likedBy.contains(currentUserId)
    val isMine = post.userId == currentUserId

    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = post.userProfilePic,
                contentDescription = null,
                modifier = Modifier.size(36.dp).clip(CircleShape).background(Color.LightGray),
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
            if (isMine) {
                var expanded by remember { mutableStateOf(false) }
                Box {
                    IconButton(onClick = { expanded = true }) { Icon(Icons.Default.MoreVert, null) }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Delete Post", color = Color.Red) },
                            onClick = { onDelete(); expanded = false },
                            leadingIcon = { Icon(Icons.Default.Delete, null, tint = Color.Red) }
                        )
                    }
                }
            }
        }

        if (post.caption.isNotBlank()) {
            Text(post.caption, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), fontSize = 14.sp)
        }

        post.imageUrl?.let {
            AsyncImage(
                model = it,
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().heightIn(max = 450.dp),
                contentScale = ContentScale.Crop
            )
        }

        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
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

        if (post.likedBy.isNotEmpty()) {
            Text("${post.likedBy.size} likes", modifier = Modifier.padding(horizontal = 14.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostDialog(isPosting: Boolean, onDismiss: () -> Unit, onPost: (String, Uri?) -> Unit) {
    var caption by remember { mutableStateOf("") }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { selectedUri = it }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp).navigationBarsPadding()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("New Farm Update", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
                if (isPosting) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            }
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("What's happening on your farm?") },
                maxLines = 5,
                enabled = !isPosting
            )
            Spacer(Modifier.height(12.dp))
            if (selectedUri != null) {
                AsyncImage(model = selectedUri, contentDescription = null, modifier = Modifier.size(100.dp).clip(RoundedCornerShape(8.dp)), contentScale = ContentScale.Crop)
            }
            TextButton(onClick = { launcher.launch("image/*") }, enabled = !isPosting) {
                Icon(Icons.Default.PhotoLibrary, null)
                Spacer(Modifier.width(8.dp))
                Text("Add Photo")
            }
            Button(
                onClick = { onPost(caption, selectedUri) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isPosting && caption.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text("Post to Feed")
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}
