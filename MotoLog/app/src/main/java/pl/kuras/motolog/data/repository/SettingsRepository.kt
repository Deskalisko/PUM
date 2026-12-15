package pl.kuras.motolog.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.UiScale

class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    private val activeVehicleKey = longPreferencesKey("active_vehicle_id")
    private val leadDaysKey = intPreferencesKey("reminder_lead_days")
    private val hourKey = intPreferencesKey("reminder_hour")
    private val minuteKey = intPreferencesKey("reminder_minute")
    private val notificationsKey = booleanPreferencesKey("notifications_enabled")
    private val notificationPermissionAskedKey = booleanPreferencesKey("notification_permission_asked")
    private val onboardingKey = booleanPreferencesKey("onboarding_completed")
    private val appLanguageKey = stringPreferencesKey("app_language")
    private val uiScaleKey = stringPreferencesKey("ui_scale")

    val activeVehicleId: Flow<Long?> = dataStore.data.map { it[activeVehicleKey] }
    val reminderLeadDays: Flow<Int> = dataStore.data.map { it[leadDaysKey] ?: 7 }
    val reminderHour: Flow<Int> = dataStore.data.map { it[hourKey] ?: 9 }
    val reminderMinute: Flow<Int> = dataStore.data.map { it[minuteKey] ?: 0 }
    val notificationsEnabled: Flow<Boolean> = dataStore.data.map { it[notificationsKey] ?: true }
    val notificationPermissionAsked: Flow<Boolean> = dataStore.data.map { it[notificationPermissionAskedKey] ?: false }
    val onboardingCompleted: Flow<Boolean> = dataStore.data.map { it[onboardingKey] ?: false }
    val appLanguage: Flow<AppLanguage> = dataStore.data.map { prefs ->
        runCatching { AppLanguage.valueOf(prefs[appLanguageKey] ?: "") }.getOrDefault(AppLanguage.PL)
    }
    val uiScale: Flow<UiScale> = dataStore.data.map { prefs ->
        runCatching { UiScale.valueOf(prefs[uiScaleKey] ?: "") }.getOrDefault(UiScale.NORMAL)
    }

    suspend fun setActiveVehicle(id: Long?) {
        dataStore.edit { prefs ->
            if (id == null) prefs.remove(activeVehicleKey) else prefs[activeVehicleKey] = id
        }
    }

    suspend fun setReminderLeadDays(days: Int) {
        dataStore.edit { it[leadDaysKey] = days }
    }

    suspend fun setReminderHour(hour: Int) {
        dataStore.edit { it[hourKey] = hour.coerceIn(0, 23) }
    }

    suspend fun setReminderMinute(minute: Int) {
        dataStore.edit { it[minuteKey] = minute.coerceIn(0, 59) }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { it[notificationsKey] = enabled }
    }

    suspend fun setNotificationPermissionAsked(asked: Boolean) {
        dataStore.edit { it[notificationPermissionAskedKey] = asked }
    }

    suspend fun setOnboardingCompleted(done: Boolean) {
        dataStore.edit { it[onboardingKey] = done }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        dataStore.edit { it[appLanguageKey] = language.name }
    }

    suspend fun setUiScale(scale: UiScale) {
        dataStore.edit { it[uiScaleKey] = scale.name }
    }
}
