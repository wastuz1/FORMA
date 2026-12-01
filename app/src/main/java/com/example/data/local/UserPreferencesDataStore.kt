package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.kalaPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(name = "kala_prefs")

class UserPreferencesDataStore(context: Context) {
    private val dataStore = context.applicationContext.kalaPreferencesDataStore

    private object Keys {
        val THEME_PREFERENCE = stringPreferencesKey("theme_preference")
        val LAST_SYNC_MILLIS = longPreferencesKey("last_sync_millis")
        val LAST_DISMISSED_CARRY_OVER_DATE = stringPreferencesKey("last_dismissed_carry_over_date")
    }

    val themePreference: Flow<ThemePreference> = dataStore.data.map { prefs ->
        ThemePreference.fromKey(prefs[Keys.THEME_PREFERENCE])
    }

    val lastSyncMillis: Flow<Long?> = dataStore.data.map { prefs ->
        prefs[Keys.LAST_SYNC_MILLIS]
    }

    val lastDismissedCarryOverDate: Flow<String?> = dataStore.data.map { prefs ->
        prefs[Keys.LAST_DISMISSED_CARRY_OVER_DATE]
    }

    suspend fun setThemePreference(preference: ThemePreference) {
        dataStore.edit { prefs ->
            prefs[Keys.THEME_PREFERENCE] = preference.key
        }
    }

    suspend fun setLastSyncMillis(millis: Long) {
        dataStore.edit { prefs ->
            prefs[Keys.LAST_SYNC_MILLIS] = millis
        }
    }

    suspend fun dismissCarryOverBannerForDate(dateKey: String) {
        dataStore.edit { prefs ->
            prefs[Keys.LAST_DISMISSED_CARRY_OVER_DATE] = dateKey
        }
    }
}
