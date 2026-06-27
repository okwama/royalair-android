package com.cit.airlogix.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.cit.airlogix.data.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Extension to create a DataStore on the Context
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "airlogix_session")

class SessionManager(private val context: Context) {

    companion object {
        private val KEY_TOKEN = stringPreferencesKey("auth_token")
        private val KEY_USER_ID = intPreferencesKey("user_id")
        private val KEY_FIRST_NAME = stringPreferencesKey("user_first_name")
        private val KEY_LAST_NAME = stringPreferencesKey("user_last_name")
        private val KEY_EMAIL = stringPreferencesKey("user_email")
        private val KEY_PHONE = stringPreferencesKey("user_phone")
        private val KEY_MEMBER_CLUB = stringPreferencesKey("user_member_club")
        private val KEY_LOYALTY_POINTS = intPreferencesKey("user_loyalty_points")
        private val KEY_PHOTO_URL = stringPreferencesKey("user_photo_url")
        private val KEY_BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        private val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val KEY_LANGUAGE = stringPreferencesKey("pref_language")
        val KEY_CURRENCY = stringPreferencesKey("pref_currency")
    }

    // Save session after login/register
    suspend fun saveSession(token: String, user: User) {
        context.dataStore.edit { prefs ->
            prefs[KEY_TOKEN] = token
            prefs[KEY_USER_ID] = user.id
            prefs[KEY_FIRST_NAME] = user.firstName
            prefs[KEY_LAST_NAME] = user.lastName
            prefs[KEY_EMAIL] = user.email
            prefs[KEY_PHONE] = user.phoneNumber
            user.memberClub?.let { prefs[KEY_MEMBER_CLUB] = it }
            user.loyaltyPoints?.let { prefs[KEY_LOYALTY_POINTS] = it }
            user.profilePhotoUrl?.let { prefs[KEY_PHOTO_URL] = it }
        }
    }

    // Clear session on logout
    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }

    // Observe the stored token
    val token: Flow<String?> = context.dataStore.data.map { it[KEY_TOKEN] }

    // Observe the stored user — reconstructed from individual fields
    val user: Flow<User?> =
            context.dataStore.data.map { prefs ->
                val id = prefs[KEY_USER_ID] ?: return@map null
                val firstName = prefs[KEY_FIRST_NAME] ?: return@map null
                val lastName = prefs[KEY_LAST_NAME] ?: return@map null
                val email = prefs[KEY_EMAIL] ?: return@map null
                val phone = prefs[KEY_PHONE] ?: return@map null
                User(
                        id = id,
                        firstName = firstName,
                        lastName = lastName,
                        email = email,
                        phoneNumber = phone,
                        memberClub = prefs[KEY_MEMBER_CLUB],
                        loyaltyPoints = prefs[KEY_LOYALTY_POINTS],
                        profilePhotoUrl = prefs[KEY_PHOTO_URL]
                )
            }

    // Biometric setting
    val isBiometricEnabled: Flow<Boolean> =
            context.dataStore.data.map { it[KEY_BIOMETRIC_ENABLED] ?: false }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.dataStore.edit { it[KEY_BIOMETRIC_ENABLED] = enabled }
    }

    // Language preference (BCP-47 tag, e.g. "en", "fr", "ar")
    val language: Flow<String> = context.dataStore.data.map { it[KEY_LANGUAGE] ?: "en" }

    suspend fun setLanguage(code: String) {
        context.dataStore.edit { it[KEY_LANGUAGE] = code }
        // Also write to SharedPreferences so attachBaseContext can read it synchronously
        context.getSharedPreferences("airlogix_fallback", android.content.Context.MODE_PRIVATE)
                .edit()
                .putString("pref_language", code)
                .apply()
    }

    // Currency preference (ISO 4217, e.g. "USD", "KES")
    val currency: Flow<String> = context.dataStore.data.map { it[KEY_CURRENCY] ?: "USD" }

    suspend fun setCurrency(code: String) {
        context.dataStore.edit { it[KEY_CURRENCY] = code }
    }

    // Onboarding completion (first-run experience)
    val onboardingCompleted: Flow<Boolean> =
            context.dataStore.data.map { it[KEY_ONBOARDING_COMPLETED] ?: false }

    suspend fun setOnboardingCompleted(completed: Boolean = true) {
        context.dataStore.edit { it[KEY_ONBOARDING_COMPLETED] = completed }
    }
}

