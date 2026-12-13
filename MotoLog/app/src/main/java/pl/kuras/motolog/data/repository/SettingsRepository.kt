package pl.kuras.motolog.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    private val activeVehicleKey = longPreferencesKey("active_vehicle_id")
    private val leadDaysKey = intPreferencesKey("reminder_lead_days")
    private val hourKey = intPreferencesKey("reminder_hour")
    private val notificationsKey = booleanPreferencesKey("notifications_enabled")
    private val notificationPermissionAskedKey = booleanPreferencesKey("notification_permission_asked")
    private val onboardingKey = booleanPreferencesKey("onboarding_completed")

    val activeVehicleId: Flow<Long?> = dataStore.data.map { it[activeVehicleKey] }
    val reminderLeadDays: Flow<Int> = dataStore.data.map { it[leadDaysKey] ?: 7 }
    val reminderHour: Flow<Int> = dataStore.data.map { it[hourKey] ?: 9 }
    val notificationsEnabled: Flow<Boolean> = dataStore.data.map { it[notificationsKey] ?: true }
    val notificationPermissionAsked: Flow<Boolean> = dataStore.data.map { it[notificationPermissionAskedKey] ?: false }
    val onboardingCompleted: Flow<Boolean> = dataStore.data.map { it[onboardingKey] ?: false }

    suspend fun setActiveVehicle(id: Long?) {
        dataStore.edit { prefs ->
            if (id == null) prefs.remove(activeVehicleKey) else prefs[activeVehicleKey] = id
        }
    }

    suspend fun setReminderLeadDays(days: Int) {
        dataStore.edit { it[leadDaysKey] = days }
    }

    suspend fun setReminderHour(hour: Int) {
        dataStore.edit { it[hourKey] = hour }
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
}
