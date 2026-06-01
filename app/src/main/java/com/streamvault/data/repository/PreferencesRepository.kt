package com.streamvault.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.streamvault.util.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = Constants.PREFS_NAME)

@Singleton
class PreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object PrefsKeys {
        val ONBOARDING_COMPLETED = intPreferencesKey(Constants.KEY_ONBOARDING_COMPLETED)
        val DARK_MODE = intPreferencesKey(Constants.KEY_DARK_MODE)
        val SUBTITLE_LANG = stringPreferencesKey(Constants.KEY_SUBTITLE_LANG)
    }

    val onboardingCompleted: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[PrefsKeys.ONBOARDING_COMPLETED] ?: 0
    }.map { it == 1 }

    val darkMode: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[PrefsKeys.DARK_MODE] ?: Constants.DARK_MODE_SYSTEM
    }

    val subtitleLanguage: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[PrefsKeys.SUBTITLE_LANG] ?: Constants.DEFAULT_SUBTITLE_LANG
    }

    suspend fun setOnboardingCompleted() {
        context.dataStore.edit { prefs ->
            prefs[PrefsKeys.ONBOARDING_COMPLETED] = 1
        }
    }

    suspend fun setDarkMode(mode: Int) {
        context.dataStore.edit { prefs ->
            prefs[PrefsKeys.DARK_MODE] = mode
        }
    }

    suspend fun setSubtitleLanguage(lang: String) {
        context.dataStore.edit { prefs ->
            prefs[PrefsKeys.SUBTITLE_LANG] = lang
        }
    }
}
