package com.example.mkulimabora.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

/**
 * Service to handle data storage in Firebase Firestore.
 */
object FirestoreService {

    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    /**
     * Saves or updates a user's farm profile.
     */
    suspend fun saveUserProfile(name: String, farmType: String, location: String) {
        val uid = auth.currentUser?.uid ?: return
        val profile = mapOf(
            "name" to name,
            "farmType" to farmType,
            "location" to location,
            "updatedAt" to System.currentTimeMillis(),
        )
        db.collection("users").document(uid).set(profile).await()
    }

    /**
     * Saves a plant scan result for history.
     */
    suspend fun saveScanResult(diagnosis: String) {
        val uid = auth.currentUser?.uid ?: return
        val scan = mapOf(
            "userId" to uid,
            "diagnosis" to diagnosis,
            "timestamp" to System.currentTimeMillis(),
        )
        db.collection("scans").add(scan).await()
    }

    /**
     * Saves a chat message to history.
     */
    suspend fun saveChatMessage(role: String, content: String) {
        val uid = auth.currentUser?.uid ?: return
        val message = mapOf(
            "userId" to uid,
            "role" to role,
            "content" to content,
            "timestamp" to System.currentTimeMillis(),
        )
        db.collection("chats").add(message).await()
    }

    /**
     * Fetches the user's previous scans.
     */
    suspend fun getScanHistory(): List<Map<String, Any>> {
        val uid = auth.currentUser?.uid ?: return emptyList()
        return try {
            val result = db.collection("scans")
                .whereEqualTo("userId", uid)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .await()
            result.documents.mapNotNull { it.data }
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Fetches the user's chat history.
     */
    suspend fun getChatHistory(): List<Map<String, Any>> {
        val uid = auth.currentUser?.uid ?: return emptyList()
        return try {
            val result = db.collection("chats")
                .whereEqualTo("userId", uid)
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .get()
                .await()
            result.documents.mapNotNull { it.data }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
