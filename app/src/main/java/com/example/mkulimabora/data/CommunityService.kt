package com.example.mkulimabora.data

import android.net.Uri
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Modern Social Service for Mkulima Bora.
 * Handles CRUD for Posts, Comments, Messaging, and Notifications.
 */
object CommunityService {
    private const val TAG = "CommunityService"
    private val serviceScope = CoroutineScope(Dispatchers.IO)

    private fun getDb() = FirebaseFirestore.getInstance()
    private fun getAuth() = FirebaseAuth.getInstance()
    private fun getStorage() = FirebaseStorage.getInstance()

    // Collection names
    private const val POSTS = "community_posts"
    private const val USERS = "users"
    private const val CHATS = "chat_rooms"
    private const val NOTIFS = "notifications"

    fun getCurrentUserId() = getAuth().currentUser?.uid

    // --- POST OPERATIONS ---

    fun getPostsFlow(): Flow<List<CommunityPost>> = callbackFlow {
        val listener = getDb().collection(POSTS)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Posts listener error", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val posts = snapshot?.toObjects(CommunityPost::class.java) ?: emptyList()
                trySend(posts)
            }
        awaitClose { listener.remove() }
    }

    suspend fun createPost(caption: String, imageUri: Uri?): Result<Unit> {
        return try {
            val uid = getCurrentUserId() ?: throw Exception("Login required")
            val userDoc = getDb().collection(USERS).document(uid).get().await()
            
            var uploadedUrl: String? = null
            if (imageUri != null) {
                val ref = getStorage().reference.child("posts/${UUID.randomUUID()}.jpg")
                ref.putFile(imageUri).await()
                uploadedUrl = ref.downloadUrl.await().toString()
            }

            val post = CommunityPost(
                userId = uid,
                username = userDoc.getString("name") ?: "Farmer",
                userProfilePic = userDoc.getString("profileImageUri"),
                caption = caption,
                imageUrl = uploadedUrl
            )

            getDb().collection(POSTS).document(post.id).set(post).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deletePost(postId: String) {
        getDb().collection(POSTS).document(postId).delete().await()
    }

    suspend fun toggleLike(postId: String) {
        val uid = getCurrentUserId() ?: return
        val postRef = getDb().collection(POSTS).document(postId)
        getDb().runTransaction { transaction ->
            val snapshot = transaction.get(postRef)
            val post = snapshot.toObject(CommunityPost::class.java) ?: return@runTransaction
            val likedBy = post.likedBy.toMutableList()
            
            if (likedBy.contains(uid)) {
                likedBy.remove(uid)
            } else {
                likedBy.add(uid)
                // Trigger notification in background
                if (post.userId != uid) {
                    serviceScope.launch { createNotification(post.userId, "like", post.id) }
                }
            }
            transaction.update(postRef, "likedBy", likedBy)
        }.await()
    }

    // --- MESSAGING ---

    fun getChatRoomsFlow(): Flow<List<ChatRoom>> = callbackFlow {
        val uid = getCurrentUserId() ?: return@callbackFlow
        val listener = getDb().collection(CHATS)
            .whereArrayContains("userIds", uid)
            .orderBy("lastTimestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                val rooms = snapshot?.toObjects(ChatRoom::class.java) ?: emptyList()
                trySend(rooms)
            }
        awaitClose { listener.remove() }
    }

    suspend fun sendMessage(roomId: String, text: String): Result<Unit> {
        return try {
            val uid = getCurrentUserId() ?: throw Exception("Login required")
            val message = ChatMessage(senderId = uid, text = text)
            
            val roomRef = getDb().collection(CHATS).document(roomId)
            roomRef.collection("messages").add(message).await()
            roomRef.update(mapOf(
                "lastMessage" to text,
                "lastTimestamp" to com.google.firebase.Timestamp.now()
            )).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- NOTIFICATIONS ---

    fun getNotificationsFlow(): Flow<List<CommunityNotification>> = callbackFlow {
        val uid = getCurrentUserId() ?: return@callbackFlow
        val listener = getDb().collection(USERS).document(uid).collection(NOTIFS)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                val notifs = snapshot?.toObjects(CommunityNotification::class.java) ?: emptyList()
                trySend(notifs)
            }
        awaitClose { listener.remove() }
    }

    private suspend fun createNotification(targetUid: String, type: String, postId: String? = null) {
        val myUid = getCurrentUserId() ?: return
        val userDoc = getDb().collection(USERS).document(myUid).get().await()
        
        val notification = CommunityNotification(
            type = type,
            fromUserId = myUid,
            fromUsername = userDoc.getString("name") ?: "Farmer",
            targetPostId = postId
        )
        
        getDb().collection(USERS).document(targetUid).collection(NOTIFS).add(notification).await()
    }
}
