package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.trekDataStore: DataStore<Preferences> by preferencesDataStore(name = "trekguide_prefs")

data class AppPreferences(
    val activeUserId: Int? = null,
    val rememberMe: Boolean = true,
    val darkMode: Boolean = false,
    val language: String = "English",
    val notifyWeather: Boolean = true,
    val notifyReminders: Boolean = true,
    val notifyBookings: Boolean = true,
    val notifyAchievements: Boolean = true,
    val shareLocationEnabled: Boolean = true,
    val publicProfileEnabled: Boolean = true
)

class SessionPreferences(private val context: Context) {
    private object Keys {
        val ACTIVE_USER_ID = intPreferencesKey("active_user_id")
        val REMEMBER_ME = booleanPreferencesKey("remember_me")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val NOTIFY_WEATHER = booleanPreferencesKey("notify_weather")
        val NOTIFY_REMINDERS = booleanPreferencesKey("notify_reminders")
        val NOTIFY_BOOKINGS = booleanPreferencesKey("notify_bookings")
        val NOTIFY_ACHIEVEMENTS = booleanPreferencesKey("notify_achievements")
        val SHARE_LOCATION = booleanPreferencesKey("share_location")
        val PUBLIC_PROFILE = booleanPreferencesKey("public_profile")
    }

    val preferencesFlow: Flow<AppPreferences> = context.trekDataStore.data.map { prefs ->
        AppPreferences(
            activeUserId = prefs[Keys.ACTIVE_USER_ID],
            rememberMe = prefs[Keys.REMEMBER_ME] ?: true,
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            language = prefs[Keys.LANGUAGE] ?: "English",
            notifyWeather = prefs[Keys.NOTIFY_WEATHER] ?: true,
            notifyReminders = prefs[Keys.NOTIFY_REMINDERS] ?: true,
            notifyBookings = prefs[Keys.NOTIFY_BOOKINGS] ?: true,
            notifyAchievements = prefs[Keys.NOTIFY_ACHIEVEMENTS] ?: true,
            shareLocationEnabled = prefs[Keys.SHARE_LOCATION] ?: true,
            publicProfileEnabled = prefs[Keys.PUBLIC_PROFILE] ?: true
        )
    }

    suspend fun setActiveSession(userId: Int?, rememberMe: Boolean = true) {
        context.trekDataStore.edit { prefs ->
            prefs[Keys.REMEMBER_ME] = rememberMe
            if (userId != null && rememberMe) {
                prefs[Keys.ACTIVE_USER_ID] = userId
            } else {
                prefs.remove(Keys.ACTIVE_USER_ID)
            }
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.trekDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setLanguage(language: String) {
        context.trekDataStore.edit { it[Keys.LANGUAGE] = language }
    }

    suspend fun setNotificationPref(key: String, enabled: Boolean) {
        context.trekDataStore.edit { prefs ->
            when (key) {
                "weather" -> prefs[Keys.NOTIFY_WEATHER] = enabled
                "reminders" -> prefs[Keys.NOTIFY_REMINDERS] = enabled
                "bookings" -> prefs[Keys.NOTIFY_BOOKINGS] = enabled
                "achievements" -> prefs[Keys.NOTIFY_ACHIEVEMENTS] = enabled
            }
        }
    }

    suspend fun setShareLocation(enabled: Boolean) {
        context.trekDataStore.edit { it[Keys.SHARE_LOCATION] = enabled }
    }

    suspend fun setPublicProfile(enabled: Boolean) {
        context.trekDataStore.edit { it[Keys.PUBLIC_PROFILE] = enabled }
    }
}
