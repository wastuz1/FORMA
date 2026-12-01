package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

enum class WidgetGlassStyle(
    val key: String,
    val label: String,
    val subtitle: String,
) {
    CLEAR("clear", "Bening", "Transparan lembut agar wallpaper terlihat"),
    FROST_LIGHT("frost_light", "Frost Terang", "Kaca susu cerah dengan tinta gelap"),
    SMOKED_DARK("smoked_dark", "Kaca Gelap", "Kaca asap untuk wallpaper cerah"),
    WARM_TINT("warm_tint", "Kaca Hangat", "Sentuhan krem & terakota khas FORMA");

    companion object {
        fun fromKey(key: String?): WidgetGlassStyle =
            entries.firstOrNull { it.key == key } ?: CLEAR
    }
}

private val Context.kalaPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(name = "kala_prefs")

data class ReminderSettings(
    val masterEnabled: Boolean = true,
    val morningEnabled: Boolean = true,
    val morningMinutes: Int = 8 * 60,
    val afternoonEnabled: Boolean = true,
    val afternoonMinutes: Int = 13 * 60,
    val eveningEnabled: Boolean = true,
    val eveningMinutes: Int = 19 * 60 + 30,
    val nightRecapEnabled: Boolean = true,
    val nightRecapMinutes: Int = 21 * 60,
    val permissionBannerDismissed: Boolean = false,
)

class UserPreferencesDataStore(context: Context) {
    private val dataStore = context.applicationContext.kalaPreferencesDataStore

    private object Keys {
        val THEME_PREFERENCE = stringPreferencesKey("theme_preference")
        val LAST_SYNC_MILLIS = longPreferencesKey("last_sync_millis")
        val LAST_DISMISSED_CARRY_OVER_DATE = stringPreferencesKey("last_dismissed_carry_over_date")

        val REMINDERS_MASTER_ENABLED = booleanPreferencesKey("reminders_master_enabled")
        val REMINDER_MORNING_ENABLED = booleanPreferencesKey("reminder_morning_enabled")
        val REMINDER_MORNING_MINUTES = intPreferencesKey("reminder_morning_minutes")
        val REMINDER_AFTERNOON_ENABLED = booleanPreferencesKey("reminder_afternoon_enabled")
        val REMINDER_AFTERNOON_MINUTES = intPreferencesKey("reminder_afternoon_minutes")
        val REMINDER_EVENING_ENABLED = booleanPreferencesKey("reminder_evening_enabled")
        val REMINDER_EVENING_MINUTES = intPreferencesKey("reminder_evening_minutes")
        val REMINDER_NIGHT_RECAP_ENABLED = booleanPreferencesKey("reminder_night_recap_enabled")
        val REMINDER_NIGHT_RECAP_MINUTES = intPreferencesKey("reminder_night_recap_minutes")
        val NOTIF_BANNER_DISMISSED = booleanPreferencesKey("notif_banner_dismissed")
        val WIDGET_GLASS_STYLE = stringPreferencesKey("widget_glass_style")
        val WIDGET_DEFAULT_FOCUS_HABIT_ID = stringPreferencesKey("widget_default_focus_habit_id")

        fun focusHabitKey(appWidgetId: Int) = stringPreferencesKey("widget_focus_habit_$appWidgetId")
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

    val reminderSettings: Flow<ReminderSettings> = dataStore.data.map { prefs ->
        ReminderSettings(
            masterEnabled = prefs[Keys.REMINDERS_MASTER_ENABLED] ?: true,
            morningEnabled = prefs[Keys.REMINDER_MORNING_ENABLED] ?: true,
            morningMinutes = prefs[Keys.REMINDER_MORNING_MINUTES] ?: (8 * 60),
            afternoonEnabled = prefs[Keys.REMINDER_AFTERNOON_ENABLED] ?: true,
            afternoonMinutes = prefs[Keys.REMINDER_AFTERNOON_MINUTES] ?: (13 * 60),
            eveningEnabled = prefs[Keys.REMINDER_EVENING_ENABLED] ?: true,
            eveningMinutes = prefs[Keys.REMINDER_EVENING_MINUTES] ?: (19 * 60 + 30),
            nightRecapEnabled = prefs[Keys.REMINDER_NIGHT_RECAP_ENABLED] ?: true,
            nightRecapMinutes = prefs[Keys.REMINDER_NIGHT_RECAP_MINUTES] ?: (21 * 60),
            permissionBannerDismissed = prefs[Keys.NOTIF_BANNER_DISMISSED] ?: false,
        )
    }

    val widgetGlassStyle: Flow<WidgetGlassStyle> = dataStore.data.map { prefs ->
        WidgetGlassStyle.fromKey(prefs[Keys.WIDGET_GLASS_STYLE])
    }

    val defaultFocusHabitId: Flow<String?> = dataStore.data.map { prefs ->
        prefs[Keys.WIDGET_DEFAULT_FOCUS_HABIT_ID]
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

    suspend fun updateReminderSettings(transform: (ReminderSettings) -> ReminderSettings) {
        dataStore.edit { prefs ->
            val current = ReminderSettings(
                masterEnabled = prefs[Keys.REMINDERS_MASTER_ENABLED] ?: true,
                morningEnabled = prefs[Keys.REMINDER_MORNING_ENABLED] ?: true,
                morningMinutes = prefs[Keys.REMINDER_MORNING_MINUTES] ?: (8 * 60),
                afternoonEnabled = prefs[Keys.REMINDER_AFTERNOON_ENABLED] ?: true,
                afternoonMinutes = prefs[Keys.REMINDER_AFTERNOON_MINUTES] ?: (13 * 60),
                eveningEnabled = prefs[Keys.REMINDER_EVENING_ENABLED] ?: true,
                eveningMinutes = prefs[Keys.REMINDER_EVENING_MINUTES] ?: (19 * 60 + 30),
                nightRecapEnabled = prefs[Keys.REMINDER_NIGHT_RECAP_ENABLED] ?: true,
                nightRecapMinutes = prefs[Keys.REMINDER_NIGHT_RECAP_MINUTES] ?: (21 * 60),
                permissionBannerDismissed = prefs[Keys.NOTIF_BANNER_DISMISSED] ?: false,
            )
            val updated = transform(current)
            prefs[Keys.REMINDERS_MASTER_ENABLED] = updated.masterEnabled
            prefs[Keys.REMINDER_MORNING_ENABLED] = updated.morningEnabled
            prefs[Keys.REMINDER_MORNING_MINUTES] = updated.morningMinutes.coerceIn(0, 1439)
            prefs[Keys.REMINDER_AFTERNOON_ENABLED] = updated.afternoonEnabled
            prefs[Keys.REMINDER_AFTERNOON_MINUTES] = updated.afternoonMinutes.coerceIn(0, 1439)
            prefs[Keys.REMINDER_EVENING_ENABLED] = updated.eveningEnabled
            prefs[Keys.REMINDER_EVENING_MINUTES] = updated.eveningMinutes.coerceIn(0, 1439)
            prefs[Keys.REMINDER_NIGHT_RECAP_ENABLED] = updated.nightRecapEnabled
            prefs[Keys.REMINDER_NIGHT_RECAP_MINUTES] = updated.nightRecapMinutes.coerceIn(0, 1439)
            prefs[Keys.NOTIF_BANNER_DISMISSED] = updated.permissionBannerDismissed
        }
    }

    suspend fun setWidgetGlassStyle(style: WidgetGlassStyle) {
        dataStore.edit { prefs ->
            prefs[Keys.WIDGET_GLASS_STYLE] = style.key
        }
    }

    suspend fun setDefaultFocusHabitId(habitId: String?) {
        dataStore.edit { prefs ->
            if (habitId.isNullOrBlank()) {
                prefs.remove(Keys.WIDGET_DEFAULT_FOCUS_HABIT_ID)
            } else {
                prefs[Keys.WIDGET_DEFAULT_FOCUS_HABIT_ID] = habitId
            }
        }
    }

    suspend fun setFocusHabitForWidget(appWidgetId: Int, habitId: String) {
        dataStore.edit { prefs ->
            prefs[Keys.focusHabitKey(appWidgetId)] = habitId
            prefs[Keys.WIDGET_DEFAULT_FOCUS_HABIT_ID] = habitId
        }
    }

    suspend fun getFocusHabitForWidget(appWidgetId: Int): String? {
        val prefs = dataStore.data.first()
        return prefs[Keys.focusHabitKey(appWidgetId)] ?: prefs[Keys.WIDGET_DEFAULT_FOCUS_HABIT_ID]
    }

    suspend fun removeFocusHabitForWidget(appWidgetId: Int) {
        dataStore.edit { prefs ->
            prefs.remove(Keys.focusHabitKey(appWidgetId))
        }
    }
}
