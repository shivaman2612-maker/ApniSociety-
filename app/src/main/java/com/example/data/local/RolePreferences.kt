package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.AppPrefsState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.societyPrefsDataStore by preferencesDataStore(name = "apni_society_prefs")

class RolePreferences(private val context: Context) {
    private val keyOnboardingDone = booleanPreferencesKey("onboarding_done")
    private val keyDarkMode = booleanPreferencesKey("dark_mode_enabled")
    private val keyLanguage = stringPreferencesKey("app_language")
    private val keyNotifVisitors = booleanPreferencesKey("notif_visitors")
    private val keyNotifBills = booleanPreferencesKey("notif_bills")
    private val keyNotifNotices = booleanPreferencesKey("notif_notices")

    val prefsFlow: Flow<AppPrefsState> = context.societyPrefsDataStore.data.map { prefs ->
        val lang = AppLanguage.entries.firstOrNull {
            it.name == prefs[keyLanguage]
        } ?: AppLanguage.EN

        AppPrefsState(
            onboardingCompleted = prefs[keyOnboardingDone] ?: false,
            darkModeEnabled = prefs[keyDarkMode] ?: false,
            language = lang,
            notifVisitors = prefs[keyNotifVisitors] ?: true,
            notifBills = prefs[keyNotifBills] ?: true,
            notifNotices = prefs[keyNotifNotices] ?: true,
        )
    }

    suspend fun completeOnboarding() {
        context.societyPrefsDataStore.edit { it[keyOnboardingDone] = true }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.societyPrefsDataStore.edit { it[keyDarkMode] = enabled }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.societyPrefsDataStore.edit { it[keyLanguage] = language.name }
    }

    suspend fun setNotificationPref(key: String, enabled: Boolean) {
        context.societyPrefsDataStore.edit { prefs ->
            when (key) {
                "visitors" -> prefs[keyNotifVisitors] = enabled
                "bills" -> prefs[keyNotifBills] = enabled
                "notices" -> prefs[keyNotifNotices] = enabled
            }
        }
    }
}
