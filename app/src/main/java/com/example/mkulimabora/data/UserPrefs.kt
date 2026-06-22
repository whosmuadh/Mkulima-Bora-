package com.example.mkulimabora.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "mkulima_prefs")

class UserPrefs(private val context: Context) {

    companion object {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val PROFILE_IMAGE_URI = stringPreferencesKey("profile_image_uri")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_LOCATION = stringPreferencesKey("user_location")
        val USER_FARM_TYPE = stringPreferencesKey("user_farm_type")
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { it[IS_LOGGED_IN] ?: false }
    val isDarkMode: Flow<Boolean> = context.dataStore.data.map { it[IS_DARK_MODE] ?: false }
    val profileImageUri: Flow<String?> = context.dataStore.data.map { it[PROFILE_IMAGE_URI] }
    val userName: Flow<String> = context.dataStore.data.map { it[USER_NAME] ?: "Farmer" }
    val userLocation: Flow<String> = context.dataStore.data.map { it[USER_LOCATION] ?: "Kenya" }
    val userFarmType: Flow<String> = context.dataStore.data.map { it[USER_FARM_TYPE] ?: "" }

    suspend fun saveLoginStatus(status: Boolean) {
        context.dataStore.edit { it[IS_LOGGED_IN] = status }
    }

    suspend fun saveDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[IS_DARK_MODE] = enabled }
    }

    suspend fun saveProfileImage(uri: String) {
        context.dataStore.edit { it[PROFILE_IMAGE_URI] = uri }
    }

    suspend fun saveUserName(name: String) {
        context.dataStore.edit { it[USER_NAME] = name }
    }

    suspend fun saveUserLocation(location: String) {
        context.dataStore.edit { it[USER_LOCATION] = location }
    }

    suspend fun saveUserFarmType(type: String) {
        context.dataStore.edit { it[USER_FARM_TYPE] = type }
    }
}
