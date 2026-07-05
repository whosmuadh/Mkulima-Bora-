package com.example.mkulimabora.data

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Production-ready service for Mkulima Community.
 */
object CommunityService {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private const val POSTS = "community_posts"
    private const val COMMENTS = "community_comments"
    private const val USERS = "users"
    private const val STORIES = "community_stories"

    fun getCurrentUserId() = auth.currentUser?.uid

    /**
     * Real-time listener for the community feed.
     */
    fun getPostsFlow(): Flow<List<CommunityPost>> = callbackFlow {
        val listener = db.collection(POSTS)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val posts = snapshot?.toObjects(CommunityPost::class.java) ?: emptyList()
                trySend(posts)
            }
        awaitClose { listener.remove() }
    }

    /**
     * Create a new post with optional image upload.
     */
    suspend fun createPost(caption: String, imageUri: Uri?): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid ?: throw Exception("User not authenticated")
            val userDoc = db.collection(USERS).document(uid).get().await()
            val username = userDoc.getString("name") ?: "Farmer"
            val profilePic = userDoc.getString("profileImageUri")

            var uploadedUrl: String? = null
            if (imageUri != null) {
                val ref = storage.reference.child("posts/${UUID.randomUUID()}.jpg")
                ref.putFile(imageUri).await()
                uploadedUrl = ref.downloadUrl.await().toString()
            }

            val post = CommunityPost(
                userId = uid,
                username = username,
                userProfilePic = profilePic,
                caption = caption,
                imageUrl = uploadedUrl
            )

            db.collection(POSTS).document(post.id).set(post).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleLike(postId: String) {
        val uid = getCurrentUserId() ?: return
        val postRef = db.collection(POSTS).document(postId)
        db.runTransaction { transaction ->
            val snapshot = transaction.get(postRef)
            val post = snapshot.toObject(CommunityPost::class.java) ?: return@runTransaction
            val likedBy = post.likedBy.toMutableList()
            
            if (likedBy.contains(uid)) {
                likedBy.remove(uid)
            } else {
                likedBy.add(uid)
            }
            
            transaction.update(postRef, "likedBy", likedBy)
            transaction.update(postRef, "likesCount", likedBy.size)
        }.await()
    }

    fun getCommentsFlow(postId: String): Flow<List<CommunityComment>> = callbackFlow {
        val listener = db.collection(POSTS).document(postId).collection(COMMENTS)
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, _ ->
                val comments = snapshot?.toObjects(CommunityComment::class.java) ?: emptyList()
                trySend(comments)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addComment(postId: String, text: String) {
        val uid = getCurrentUserId() ?: return
        val userDoc = db.collection(USERS).document(uid).get().await()
        
        val comment = CommunityComment(
            postId = postId,
            userId = uid,
            username = userDoc.getString("name") ?: "Farmer",
            userProfilePic = userDoc.getString("profileImageUri"),
            text = text
        )

        db.collection(POSTS).document(postId).collection(COMMENTS).add(comment).await()
        // Increment count
        db.collection(POSTS).document(postId).update("commentsCount", com.google.firebase.firestore.FieldValue.increment(1))
    }
}
