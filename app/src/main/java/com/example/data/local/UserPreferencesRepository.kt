package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.DEFAULT_BACKEND_BASE_URL
import com.example.data.model.InterfaceLanguage
import com.example.data.model.ThemePreference
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "gsaathi_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val FULL_NAME = stringPreferencesKey("full_name")
        val PHONE_NUMBER = stringPreferencesKey("phone_number")
        val LOCATION = stringPreferencesKey("location")
        val OCCUPATION = stringPreferencesKey("occupation")
        val ANNUAL_INCOME = stringPreferencesKey("annual_income")
        val CATEGORY = stringPreferencesKey("category")
        val INTERFACE_LANGUAGE = stringPreferencesKey("interface_language")
        val REPLY_LANGUAGE = stringPreferencesKey("reply_language")
        val THEME = stringPreferencesKey("theme")
        val NOTIFY_UPDATES = booleanPreferencesKey("notify_updates")
        val NOTIFY_DEADLINES = booleanPreferencesKey("notify_deadlines")
        val HAS_SEEDED_DATA = booleanPreferencesKey("has_seeded_data")
        val BACKEND_BASE_URL = stringPreferencesKey("backend_base_url")
    }

    val userProfile: Flow<UserProfile> = context.dataStore.data.map { prefs ->
        val uiLangName = prefs[Keys.INTERFACE_LANGUAGE] ?: InterfaceLanguage.ENGLISH.name
        val replyLangName = prefs[Keys.REPLY_LANGUAGE] ?: AppLanguage.AUTO.name
        val themeName = prefs[Keys.THEME] ?: ThemePreference.LIGHT.name
        UserProfile(
            fullName = prefs[Keys.FULL_NAME] ?: "Sandesh",
            phoneNumber = prefs[Keys.PHONE_NUMBER] ?: "+91 98234 56410",
            location = prefs[Keys.LOCATION] ?: "Pune, Maharashtra",
            occupation = prefs[Keys.OCCUPATION] ?: "Student / Citizen",
            annualIncome = prefs[Keys.ANNUAL_INCOME] ?: "₹2,50,000",
            category = prefs[Keys.CATEGORY] ?: "General / EWS",
            interfaceLanguage = runCatching { InterfaceLanguage.valueOf(uiLangName) }
                .getOrDefault(InterfaceLanguage.ENGLISH),
            preferredReplyLanguage = runCatching { AppLanguage.valueOf(replyLangName) }
                .getOrDefault(AppLanguage.AUTO),
            themePreference = runCatching { ThemePreference.valueOf(themeName) }
                .getOrDefault(ThemePreference.LIGHT),
            notifyApplicationUpdates = prefs[Keys.NOTIFY_UPDATES] ?: true,
            notifyDeadlineAlerts = prefs[Keys.NOTIFY_DEADLINES] ?: false,
            backendBaseUrl = prefs[Keys.BACKEND_BASE_URL]?.takeIf { it.isNotBlank() } ?: DEFAULT_BACKEND_BASE_URL,
        )
    }

    suspend fun hasSeededInitialData(): Boolean {
        return context.dataStore.data.first()[Keys.HAS_SEEDED_DATA] ?: false
    }

    suspend fun markInitialDataSeeded() {
        context.dataStore.edit { prefs ->
            prefs[Keys.HAS_SEEDED_DATA] = true
        }
    }

    suspend fun updateProfile(
        fullName: String,
        phoneNumber: String,
        location: String,
        occupation: String,
        annualIncome: String,
        category: String,
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.FULL_NAME] = fullName.trim().ifEmpty { "Sandesh" }
            prefs[Keys.PHONE_NUMBER] = phoneNumber.trim().ifEmpty { "+91 98234 56410" }
            prefs[Keys.LOCATION] = location.trim().ifEmpty { "Pune, Maharashtra" }
            prefs[Keys.OCCUPATION] = occupation.trim().ifEmpty { "Citizen" }
            prefs[Keys.ANNUAL_INCOME] = annualIncome.trim().ifEmpty { "₹2,50,000" }
            prefs[Keys.CATEGORY] = category.trim().ifEmpty { "General" }
        }
    }

    suspend fun updateBackendBaseUrl(baseUrl: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BACKEND_BASE_URL] = baseUrl.trim().ifEmpty { DEFAULT_BACKEND_BASE_URL }
        }
    }

    suspend fun setInterfaceLanguage(language: InterfaceLanguage) {
        context.dataStore.edit { prefs ->
            prefs[Keys.INTERFACE_LANGUAGE] = language.name
        }
    }

    suspend fun setTheme(theme: ThemePreference) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME] = theme.name
        }
    }

    suspend fun setNotifyApplicationUpdates(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NOTIFY_UPDATES] = enabled
        }
    }

    suspend fun setNotifyDeadlineAlerts(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NOTIFY_DEADLINES] = enabled
        }
    }

    suspend fun resetUserSession() {
        context.dataStore.edit { prefs ->
            prefs[Keys.INTERFACE_LANGUAGE] = InterfaceLanguage.ENGLISH.name
            prefs[Keys.THEME] = ThemePreference.LIGHT.name
            prefs[Keys.NOTIFY_UPDATES] = true
            prefs[Keys.NOTIFY_DEADLINES] = false
        }
    }
}
