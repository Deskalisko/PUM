package pl.kuras.motolog.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import pl.kuras.motolog.domain.logic.BackupPolicy
import pl.kuras.motolog.domain.logic.BackupSettingsState
import pl.kuras.motolog.domain.logic.PermissionCheckState
import pl.kuras.motolog.ui.i18n.AccessibilitySettings
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.ThemeMode
import pl.kuras.motolog.ui.i18n.UiScale

class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    private val activeVehicleKey = longPreferencesKey("active_vehicle_id")
    private val recentVehicleIdsKey = stringPreferencesKey("recent_vehicle_ids")
    private val leadDaysKey = intPreferencesKey("reminder_lead_days")
    private val hourKey = intPreferencesKey("reminder_hour")
    private val minuteKey = intPreferencesKey("reminder_minute")
    private val notificationsKey = booleanPreferencesKey("notifications_enabled")
    private val notificationPermissionAskedKey = booleanPreferencesKey("notification_permission_asked")
    private val onboardingKey = booleanPreferencesKey("onboarding_completed")
    private val appLanguageKey = stringPreferencesKey("app_language")
    private val themeModeKey = stringPreferencesKey("theme_mode")
    private val uiScaleKey = stringPreferencesKey("ui_scale")
    private val accHighContrastKey = booleanPreferencesKey("acc_high_contrast")
    private val accBoldTextKey = booleanPreferencesKey("acc_bold_text")
    private val accWideSpacingKey = booleanPreferencesKey("acc_wide_spacing")
    private val accReduceMotionKey = booleanPreferencesKey("acc_reduce_motion")
    private val accLargeTouchKey = booleanPreferencesKey("acc_large_touch")
    private val accSimpleGesturesKey = booleanPreferencesKey("acc_simple_gestures")
    private val notifiedOdometerKeysKey = stringSetPreferencesKey("notified_odometer_keys")
    private val permissionCheckDismissedKey = booleanPreferencesKey("permission_check_dismissed_forever")
    private val permissionCheckLastDayKey = longPreferencesKey("permission_check_last_day")
    private val permissionCheckLaunchesKey = intPreferencesKey("permission_check_launches")
    private val backupReminderDismissedKey = booleanPreferencesKey("backup_reminder_dismissed_forever")
    private val backupReminderLastDayKey = longPreferencesKey("backup_reminder_last_day")
    private val autoBackupEnabledKey = booleanPreferencesKey("auto_backup_enabled")
    private val autoBackupIntervalDaysKey = intPreferencesKey("auto_backup_interval_days")
    private val autoBackupMaxCopiesKey = intPreferencesKey("auto_backup_max_copies")
    private val autoBackupTreeUriKey = stringPreferencesKey("auto_backup_tree_uri")
    private val autoBackupLastDayKey = longPreferencesKey("auto_backup_last_day")
    private val autoBackupErrorKey = stringPreferencesKey("auto_backup_error")

    val activeVehicleId: Flow<Long?> = dataStore.data.map { it[activeVehicleKey] }
    val recentVehicleIds: Flow<List<Long>> = dataStore.data.map { prefs ->
        parseRecentIds(prefs[recentVehicleIdsKey])
    }
    val reminderLeadDays: Flow<Int> = dataStore.data.map { it[leadDaysKey] ?: 7 }
    val reminderHour: Flow<Int> = dataStore.data.map { it[hourKey] ?: 9 }
    val reminderMinute: Flow<Int> = dataStore.data.map { it[minuteKey] ?: 0 }
    val notificationsEnabled: Flow<Boolean> = dataStore.data.map { it[notificationsKey] ?: true }
    val notificationPermissionAsked: Flow<Boolean> = dataStore.data.map { it[notificationPermissionAskedKey] ?: false }
    val onboardingCompleted: Flow<Boolean> = dataStore.data.map { it[onboardingKey] ?: false }
    val notifiedOdometerKeys: Flow<Set<String>> = dataStore.data.map { it[notifiedOdometerKeysKey] ?: emptySet() }
    val permissionCheckState: Flow<PermissionCheckState> = dataStore.data.map { prefs ->
        PermissionCheckState(
            dismissedForever = prefs[permissionCheckDismissedKey] ?: false,
            lastPromptEpochDay = prefs[permissionCheckLastDayKey],
            launchesSincePrompt = prefs[permissionCheckLaunchesKey] ?: 0
        )
    }
    val backupSettings: Flow<BackupSettingsState> = dataStore.data.map { prefs ->
        BackupSettingsState(
            reminderDismissedForever = prefs[backupReminderDismissedKey] ?: false,
            reminderLastPromptEpochDay = prefs[backupReminderLastDayKey],
            autoBackupEnabled = prefs[autoBackupEnabledKey] ?: false,
            autoBackupIntervalDays = (prefs[autoBackupIntervalDaysKey] ?: BackupPolicy.DEFAULT_INTERVAL_DAYS)
                .coerceAtLeast(1),
            autoBackupMaxCopies = (prefs[autoBackupMaxCopiesKey] ?: BackupPolicy.DEFAULT_MAX_COPIES)
                .coerceIn(BackupPolicy.MIN_MAX_COPIES, BackupPolicy.MAX_MAX_COPIES),
            autoBackupTreeUri = prefs[autoBackupTreeUriKey],
            autoBackupLastEpochDay = prefs[autoBackupLastDayKey],
            autoBackupError = prefs[autoBackupErrorKey]
        )
    }
    val appLanguage: Flow<AppLanguage> = dataStore.data.map { prefs ->
        runCatching { AppLanguage.valueOf(prefs[appLanguageKey] ?: "") }.getOrDefault(AppLanguage.PL)
    }
    val themeMode: Flow<ThemeMode> = dataStore.data.map { prefs ->
        runCatching { ThemeMode.valueOf(prefs[themeModeKey] ?: "") }.getOrDefault(ThemeMode.SYSTEM)
    }
    val uiScale: Flow<UiScale> = dataStore.data.map { prefs ->
        runCatching { UiScale.valueOf(prefs[uiScaleKey] ?: "") }.getOrDefault(UiScale.NORMAL)
    }
    val accessibility: Flow<AccessibilitySettings> = dataStore.data.map { prefs ->
        AccessibilitySettings(
            highContrast = prefs[accHighContrastKey] ?: false,
            boldText = prefs[accBoldTextKey] ?: false,
            wideSpacing = prefs[accWideSpacingKey] ?: false,
            reduceMotion = prefs[accReduceMotionKey] ?: false,
            largeTouchTargets = prefs[accLargeTouchKey] ?: false,
            simpleGestures = prefs[accSimpleGesturesKey] ?: false
        )
    }

    suspend fun setActiveVehicle(id: Long?) {
        dataStore.edit { prefs ->
            if (id == null) {
                prefs.remove(activeVehicleKey)
            } else {
                prefs[activeVehicleKey] = id
                val current = parseRecentIds(prefs[recentVehicleIdsKey])
                val updated = (listOf(id) + current.filterNot { it == id }).take(MAX_RECENT_VEHICLES)
                prefs[recentVehicleIdsKey] = updated.joinToString(",")
            }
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

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[themeModeKey] = mode.name }
    }

    suspend fun setUiScale(scale: UiScale) {
        dataStore.edit { it[uiScaleKey] = scale.name }
    }

    suspend fun updateAccessibility(transform: (AccessibilitySettings) -> AccessibilitySettings) {
        dataStore.edit { prefs ->
            val current = AccessibilitySettings(
                highContrast = prefs[accHighContrastKey] ?: false,
                boldText = prefs[accBoldTextKey] ?: false,
                wideSpacing = prefs[accWideSpacingKey] ?: false,
                reduceMotion = prefs[accReduceMotionKey] ?: false,
                largeTouchTargets = prefs[accLargeTouchKey] ?: false,
                simpleGestures = prefs[accSimpleGesturesKey] ?: false
            )
            val next = transform(current)
            prefs[accHighContrastKey] = next.highContrast
            prefs[accBoldTextKey] = next.boldText
            prefs[accWideSpacingKey] = next.wideSpacing
            prefs[accReduceMotionKey] = next.reduceMotion
            prefs[accLargeTouchKey] = next.largeTouchTargets
            prefs[accSimpleGesturesKey] = next.simpleGestures
        }
    }

    suspend fun markOdometerAlertsNotified(keys: Set<String>) {
        if (keys.isEmpty()) return
        dataStore.edit { prefs ->
            val current = prefs[notifiedOdometerKeysKey] ?: emptySet()
            prefs[notifiedOdometerKeysKey] = current + keys
        }
    }

    suspend fun clearOdometerAlertsNotified() {
        dataStore.edit { prefs -> prefs.remove(notifiedOdometerKeysKey) }
    }

    suspend fun recordAppLaunch(todayEpochDay: Long): PermissionCheckState {
        var result = PermissionCheckState()
        dataStore.edit { prefs ->
            val dismissed = prefs[permissionCheckDismissedKey] ?: false
            val existingDay = prefs[permissionCheckLastDayKey]
            val launches = (prefs[permissionCheckLaunchesKey] ?: 0) + 1
            val effectiveDay = existingDay ?: todayEpochDay
            if (existingDay == null) {
                prefs[permissionCheckLastDayKey] = effectiveDay
            }
            prefs[permissionCheckLaunchesKey] = launches
            result = PermissionCheckState(
                dismissedForever = dismissed,
                lastPromptEpochDay = effectiveDay,
                launchesSincePrompt = launches
            )
        }
        return result
    }

    suspend fun dismissPermissionPrompt(todayEpochDay: Long, neverShowAgain: Boolean) {
        dataStore.edit { prefs ->
            prefs[permissionCheckLastDayKey] = todayEpochDay
            prefs[permissionCheckLaunchesKey] = 0
            if (neverShowAgain) {
                prefs[permissionCheckDismissedKey] = true
            }
        }
    }

    suspend fun setPermissionPromptEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[permissionCheckDismissedKey] = !enabled
            if (enabled) {
                prefs[permissionCheckLaunchesKey] = 0
            }
        }
    }

    suspend fun recordBackupLaunch(todayEpochDay: Long): BackupSettingsState {
        var result = BackupSettingsState()
        dataStore.edit { prefs ->
            val existingDay = prefs[backupReminderLastDayKey]
            val effectiveDay = existingDay ?: todayEpochDay
            if (existingDay == null) {
                prefs[backupReminderLastDayKey] = effectiveDay
            }
            result = BackupSettingsState(
                reminderDismissedForever = prefs[backupReminderDismissedKey] ?: false,
                reminderLastPromptEpochDay = effectiveDay,
                autoBackupEnabled = prefs[autoBackupEnabledKey] ?: false,
                autoBackupIntervalDays = (prefs[autoBackupIntervalDaysKey] ?: BackupPolicy.DEFAULT_INTERVAL_DAYS)
                    .coerceAtLeast(1),
                autoBackupMaxCopies = (prefs[autoBackupMaxCopiesKey] ?: BackupPolicy.DEFAULT_MAX_COPIES)
                    .coerceIn(BackupPolicy.MIN_MAX_COPIES, BackupPolicy.MAX_MAX_COPIES),
                autoBackupTreeUri = prefs[autoBackupTreeUriKey],
                autoBackupLastEpochDay = prefs[autoBackupLastDayKey],
                autoBackupError = prefs[autoBackupErrorKey]
            )
        }
        return result
    }

    suspend fun dismissBackupPrompt(todayEpochDay: Long, neverShowAgain: Boolean) {
        dataStore.edit { prefs ->
            prefs[backupReminderLastDayKey] = todayEpochDay
            if (neverShowAgain) {
                prefs[backupReminderDismissedKey] = true
            }
        }
    }

    suspend fun setBackupReminderEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[backupReminderDismissedKey] = !enabled
        }
    }

    suspend fun setAutoBackupEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[autoBackupEnabledKey] = enabled
            if (!enabled) {
                prefs.remove(autoBackupErrorKey)
            }
        }
    }

    suspend fun setAutoBackupIntervalDays(days: Int) {
        dataStore.edit { prefs ->
            prefs[autoBackupIntervalDaysKey] = days.coerceAtLeast(1)
        }
    }

    suspend fun setAutoBackupMaxCopies(maxCopies: Int) {
        dataStore.edit { prefs ->
            prefs[autoBackupMaxCopiesKey] = maxCopies.coerceIn(
                BackupPolicy.MIN_MAX_COPIES,
                BackupPolicy.MAX_MAX_COPIES
            )
        }
    }

    suspend fun setAutoBackupTreeUri(uri: String?) {
        dataStore.edit { prefs ->
            if (uri.isNullOrBlank()) {
                prefs.remove(autoBackupTreeUriKey)
            } else {
                prefs[autoBackupTreeUriKey] = uri
                prefs.remove(autoBackupErrorKey)
            }
        }
    }

    suspend fun recordAutoBackupResult(todayEpochDay: Long?, error: String?) {
        dataStore.edit { prefs ->
            if (todayEpochDay != null && error == null) {
                prefs[autoBackupLastDayKey] = todayEpochDay
                prefs[backupReminderLastDayKey] = todayEpochDay
                prefs.remove(autoBackupErrorKey)
            } else if (error != null) {
                prefs[autoBackupErrorKey] = error
            }
        }
    }

    companion object {
        private const val MAX_RECENT_VEHICLES = 50

        private fun parseRecentIds(raw: String?): List<Long> =
            raw?.split(",")?.mapNotNull { it.trim().toLongOrNull() }?.distinct().orEmpty()

        fun orderByRecent(
            vehicles: List<pl.kuras.motolog.domain.model.Vehicle>,
            recentIds: List<Long>
        ): List<pl.kuras.motolog.domain.model.Vehicle> {
            if (recentIds.isEmpty() || vehicles.size <= 1) return vehicles
            val order = recentIds.withIndex().associate { (index, id) -> id to index }
            return vehicles.sortedBy { order[it.id] ?: Int.MAX_VALUE }
        }
    }
}
