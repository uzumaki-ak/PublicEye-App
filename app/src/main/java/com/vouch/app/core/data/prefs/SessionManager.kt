// core/data/prefs/SessionManager.kt
// Stores and retrieves the user's JWT token and basic profile info using DataStore.
// DataStore is the modern replacement for SharedPreferences — type-safe and coroutine-based.

package com.vouch.app.core.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

// Extension property to create DataStore at the application level
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "vouch_session")

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val KEY_TOKEN = stringPreferencesKey("auth_token")
        private val KEY_USER_ID = stringPreferencesKey("user_id")
        private val KEY_DISPLAY_NAME = stringPreferencesKey("display_name")
        private val KEY_EMAIL = stringPreferencesKey("email")
        private val KEY_AVATAR_URL = stringPreferencesKey("avatar_url")
        private val KEY_PENDING_DISPLAY_NAME = stringPreferencesKey("pending_display_name")
    }

    // Reactive flow of the current JWT token — null if logged out
    val tokenFlow: Flow<String?> = context.dataStore.data.map { it[KEY_TOKEN] }

    // Reactive flow of the current user ID
    val userIdFlow: Flow<String?> = context.dataStore.data.map { it[KEY_USER_ID] }

    // Save session after successful login
    suspend fun saveSession(
        token: String,
        userId: String,
        displayName: String,
        email: String,
        avatarUrl: String? = null
    ) {
        context.dataStore.edit { prefs ->
            prefs[KEY_TOKEN] = token
            prefs[KEY_USER_ID] = userId
            prefs[KEY_DISPLAY_NAME] = displayName
            prefs[KEY_EMAIL] = email
            avatarUrl?.let { prefs[KEY_AVATAR_URL] = it }
        }
    }

    // Get current token synchronously (for Retrofit interceptor)
    suspend fun getToken(): String? = context.dataStore.data.first()[KEY_TOKEN]

    // Get current user ID synchronously
    suspend fun getUserId(): String? = context.dataStore.data.first()[KEY_USER_ID]

    // Get current user's display name
    suspend fun getDisplayName(): String? = context.dataStore.data.first()[KEY_DISPLAY_NAME]

    suspend fun savePendingDisplayName(displayName: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_PENDING_DISPLAY_NAME] = displayName
        }
    }

    suspend fun getPendingDisplayName(): String? = context.dataStore.data.first()[KEY_PENDING_DISPLAY_NAME]

    suspend fun clearPendingDisplayName() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_PENDING_DISPLAY_NAME)
        }
    }

    // Clear all session data on logout
    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }

    // Check if user has an active session
    suspend fun isLoggedIn(): Boolean = getToken() != null
}
