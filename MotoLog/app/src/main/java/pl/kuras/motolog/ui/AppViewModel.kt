package pl.kuras.motolog.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalTime
import pl.kuras.motolog.MotoLogApp
import pl.kuras.motolog.common.DateUtils
import pl.kuras.motolog.data.repository.AutoBackupStorage
import pl.kuras.motolog.data.repository.CsvImporter
import pl.kuras.motolog.data.repository.SettingsRepository
import pl.kuras.motolog.domain.logic.BackupPolicy
import pl.kuras.motolog.domain.logic.BackupSettingsState
import pl.kuras.motolog.domain.logic.CsvCodec
import pl.kuras.motolog.domain.logic.OdometerReminderEvaluator
import pl.kuras.motolog.domain.logic.OdometerStage
import pl.kuras.motolog.domain.logic.PermissionCheckPolicy
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.domain.model.InspectionInfo
import pl.kuras.motolog.domain.model.LeasingInfo
import pl.kuras.motolog.domain.model.OtherInfo
import pl.kuras.motolog.domain.model.PolicyInfo
import pl.kuras.motolog.domain.model.Reminder
import pl.kuras.motolog.domain.model.ServiceInfo
import pl.kuras.motolog.domain.model.Vehicle
import pl.kuras.motolog.notifications.Notifications
import pl.kuras.motolog.notifications.ReminderScheduler
import pl.kuras.motolog.ui.i18n.AccessibilitySettings
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.ThemeMode
import pl.kuras.motolog.ui.i18n.UiScale
import pl.kuras.motolog.ui.i18n.tr
import pl.kuras.motolog.widget.MotoLogAppWidget

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as MotoLogApp).container
    private val repository = container.repository
    private val settings = container.settings
    private val importer = CsvImporter(repository)

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _importingCsv = MutableStateFlow(false)
    val importingCsv: StateFlow<Boolean> = _importingCsv.asStateFlow()

    private val _showPermissionCheck = MutableStateFlow(false)
    val showPermissionCheck: StateFlow<Boolean> = _showPermissionCheck.asStateFlow()

    private val _showBackupReminder = MutableStateFlow(false)
    val showBackupReminder: StateFlow<Boolean> = _showBackupReminder.asStateFlow()

    private val _autoBackupInProgress = MutableStateFlow(false)
    val autoBackupInProgress: StateFlow<Boolean> = _autoBackupInProgress.asStateFlow()

    private val backupMutex = Mutex()
    private var launchEvaluated = false

    val permissionPromptEnabled: StateFlow<Boolean> = settings.permissionCheckState
        .map { !it.dismissedForever }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val backupSettings: StateFlow<BackupSettingsState> = settings.backupSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BackupSettingsState())

    val vehicles: StateFlow<List<Vehicle>> = combine(
        repository.vehicles,
        settings.recentVehicleIds
    ) { list, recentIds ->
        SettingsRepository.orderByRecent(list, recentIds)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val activeId: StateFlow<Long?> = settings.activeVehicleId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeVehicle: StateFlow<Vehicle?> = combine(vehicles, activeId) { list, id ->
        id?.let { chosen -> list.firstOrNull { it.id == chosen } } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val entries: StateFlow<List<Entry>> = activeVehicle.flatMapLatest { vehicle ->
        if (vehicle == null) flowOf(emptyList()) else repository.entries(vehicle.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allEntries: StateFlow<List<Entry>> = repository.allEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reminders: StateFlow<List<Reminder>> = repository.reminders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reminderLeadDays: StateFlow<Int> = settings.reminderLeadDays
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 7)

    val reminderHour: StateFlow<Int> = settings.reminderHour
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 9)

    val reminderMinute: StateFlow<Int> = settings.reminderMinute
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val notificationsEnabled: StateFlow<Boolean> = settings.notificationsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val notificationPermissionAsked: StateFlow<Boolean> = settings.notificationPermissionAsked
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val onboardingCompleted: StateFlow<Boolean> = settings.onboardingCompleted
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val appLanguage: StateFlow<AppLanguage> = settings.appLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppLanguage.PL)

    val themeMode: StateFlow<ThemeMode> = settings.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.SYSTEM)

    val uiScale: StateFlow<UiScale> = settings.uiScale
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiScale.NORMAL)

    val accessibility: StateFlow<AccessibilitySettings> = settings.accessibility
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AccessibilitySettings())

    fun selectVehicle(id: Long) {
        viewModelScope.launch {
            settings.setActiveVehicle(id)
            MotoLogAppWidget.refreshAll(getApplication())
        }
    }

    fun saveVehicle(vehicle: Vehicle, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.saveVehicle(vehicle)
            if (vehicle.id == 0L) settings.setActiveVehicle(id)
            checkOdometerReminders(id)
            MotoLogAppWidget.refreshAll(getApplication())
            _message.value = tr(appLanguage.value, "Pojazd został zapisany", "Vehicle saved")
            onDone()
        }
    }

    fun deleteVehicle(id: Long, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val app = getApplication<Application>()
            val existingPhoto = vehicles.value.firstOrNull { it.id == id }?.photoPath
            repository.entriesForVehicleOnce(id)
                .flatMap { it.reminders }
                .forEach { ReminderScheduler.cancel(app, it.id) }
            repository.deleteVehicle(id)
            if (existingPhoto != null) {
                runCatching { java.io.File(existingPhoto).delete() }
            }
            settings.setActiveVehicle(null)
            MotoLogAppWidget.refreshAll(app)
            _message.value = tr(appLanguage.value, "Pojazd został usunięty", "Vehicle deleted")
            onDone()
        }
    }

    fun wipeAllData(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val app = getApplication<Application>()
            repository.remindersOnce().forEach { ReminderScheduler.cancel(app, it.id) }
            repository.deleteAllData()
            settings.setActiveVehicle(null)
            settings.clearOdometerAlertsNotified()
            java.io.File(app.filesDir, "vehicles").deleteRecursively()
            java.io.File(app.cacheDir, "ocr").deleteRecursively()
            MotoLogAppWidget.refreshAll(app)
            _message.value = tr(appLanguage.value, "Wszystkie dane zostały usunięte", "All data deleted")
            onDone()
        }
    }

    fun saveRefueling(
        entryId: Long?,
        vehicleId: Long,
        date: Long,
        odometer: Long,
        cost: Long,
        note: String?,
        sourceId: Long,
        amount: Double,
        unitPrice: Long,
        full: Boolean,
        skippedPrevious: Boolean,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.saveRefueling(
                entryId = entryId,
                vehicleId = vehicleId,
                date = date,
                odometer = odometer,
                cost = cost,
                note = note,
                sourceId = sourceId,
                amount = amount,
                unitPrice = unitPrice,
                full = full,
                skippedPrevious = skippedPrevious
            )
            checkOdometerReminders(vehicleId)
            MotoLogAppWidget.refreshAll(getApplication())
            _message.value = tr(appLanguage.value, "Wpis został zapisany", "Entry saved")
            onDone()
        }
    }

    fun saveExpense(
        entryId: Long?,
        vehicleId: Long,
        date: Long,
        odometer: Long?,
        cost: Long,
        note: String?,
        category: ExpenseCategory,
        name: String,
        policy: PolicyInfo?,
        inspection: InspectionInfo?,
        service: ServiceInfo?,
        leasing: LeasingInfo?,
        other: OtherInfo?,
        reminders: List<Reminder>,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val app = getApplication<Application>()
            if (entryId != null && entryId > 0L) {
                repository.remindersForEntry(entryId).forEach { ReminderScheduler.cancel(app, it.id) }
            }
            val savedId = repository.saveExpense(
                entryId = entryId,
                vehicleId = vehicleId,
                date = date,
                odometer = odometer,
                cost = cost,
                note = note,
                category = category,
                name = name,
                policy = policy,
                inspection = inspection,
                service = service,
                leasing = leasing,
                other = other,
                reminders = reminders
            )
            if (settings.notificationsEnabled.first()) {
                repository.remindersForEntry(savedId).forEach { ReminderScheduler.schedule(app, it) }
            }
            checkOdometerReminders(vehicleId)
            MotoLogAppWidget.refreshAll(app)
            _message.value = tr(appLanguage.value, "Wpis został zapisany", "Entry saved")
            onDone()
        }
    }

    private suspend fun checkOdometerReminders(vehicleId: Long) {
        if (!settings.notificationsEnabled.first()) return
        val vehicle = repository.vehicles.first().firstOrNull { it.id == vehicleId } ?: return
        val vehicleEntries = repository.entries(vehicleId).first()
        val alerts = OdometerReminderEvaluator.findTriggeredAlerts(vehicle, vehicleEntries)
        if (alerts.isEmpty()) return
        val alreadyNotified = settings.notifiedOdometerKeys.first()
        val freshAlerts = alerts.filter { it.dedupKey !in alreadyNotified }
        if (freshAlerts.isEmpty()) return

        val app = getApplication<Application>()
        val lang = appLanguage.value
        val vehicleLabel = "${vehicle.make} ${vehicle.model}".trim()
        freshAlerts.forEach { alert ->
            val targetStr = DateUtils.formatKm(alert.targetOdometer)
            val title = when (alert.stage) {
                OdometerStage.DUE -> tr(lang, "Osiągnięto przebieg serwisowy", "Service mileage reached")
                OdometerStage.APPROACHING -> tr(lang, "Zbliża się serwis (przebieg)", "Upcoming service (mileage)")
            }
            val text = when (alert.stage) {
                OdometerStage.DUE -> tr(
                    lang,
                    "$vehicleLabel: ${alert.serviceName} — termin przy $targetStr",
                    "$vehicleLabel: ${alert.serviceName} — due at $targetStr"
                )
                OdometerStage.APPROACHING -> {
                    val remStr = DateUtils.formatKm(alert.remainingKm)
                    tr(
                        lang,
                        "$vehicleLabel: ${alert.serviceName} za $remStr ($targetStr)",
                        "$vehicleLabel: ${alert.serviceName} in $remStr ($targetStr)"
                    )
                }
            }
            Notifications.show(app, title, text, notificationId = alert.dedupKey.hashCode())
        }
        settings.markOdometerAlertsNotified(freshAlerts.map { it.dedupKey }.toSet())
    }

    fun deleteEntry(id: Long, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val app = getApplication<Application>()
            repository.remindersForEntry(id).forEach { ReminderScheduler.cancel(app, it.id) }
            repository.deleteEntry(id)
            MotoLogAppWidget.refreshAll(app)
            _message.value = tr(appLanguage.value, "Wpis został usunięty", "Entry deleted")
            onDone()
        }
    }

    fun markOnboardingCompleted() {
        viewModelScope.launch { settings.setOnboardingCompleted(true) }
    }

    fun setReminderLeadDays(days: Int) {
        viewModelScope.launch { settings.setReminderLeadDays(days) }
    }

    fun setReminderHour(hour: Int) {
        viewModelScope.launch { settings.setReminderHour(hour) }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            settings.setReminderHour(hour)
            settings.setReminderMinute(minute)
        }
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch {
            settings.setAppLanguage(language)
            MotoLogAppWidget.refreshAll(getApplication())
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settings.setThemeMode(mode) }
    }

    fun setUiScale(scale: UiScale) {
        viewModelScope.launch { settings.setUiScale(scale) }
    }

    fun updateAccessibility(transform: (AccessibilitySettings) -> AccessibilitySettings) {
        viewModelScope.launch { settings.updateAccessibility(transform) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settings.setNotificationsEnabled(enabled)
            val app = getApplication<Application>()
            if (enabled) {
                val all = repository.syncRecurringReminders(java.time.LocalDate.now())
                all.forEach { ReminderScheduler.schedule(app, it) }
            } else {
                val all = repository.remindersOnce()
                all.forEach { ReminderScheduler.cancel(app, it.id) }
            }
        }
    }

    fun markNotificationPermissionAsked() {
        viewModelScope.launch { settings.setNotificationPermissionAsked(true) }
    }

    fun showMessage(text: String) {
        _message.value = text
    }

    fun rescheduleReminders() {
        viewModelScope.launch {
            val app = getApplication<Application>()
            if (!settings.notificationsEnabled.first()) return@launch
            repository.syncRecurringReminders(java.time.LocalDate.now()).forEach { reminder ->
                ReminderScheduler.schedule(app, reminder)
            }
        }
    }

    suspend fun buildCsv(vehicleIds: Set<Long>?): String {
        if (vehicleIds == null) {
            val (vehicles, entries) = repository.exportSnapshot()
            return CsvCodec.export(vehicles, entries)
        }
        val vehicles = repository.vehiclesOnce().filter { it.id in vehicleIds }
        val ids = vehicles.map { it.id }.toSet()
        val entries = repository.entriesForVehiclesOnce(ids)
        return CsvCodec.export(vehicles, entries)
    }

    fun previewCsv(text: String): CsvImporter.Preview = importer.preview(text)

    fun importCsv(text: String) {
        viewModelScope.launch {
            _importingCsv.value = true
            try {
                val summary = importer.import(text)
                val lang = appLanguage.value
                val parts = mutableListOf<String>()
                if (summary.vehicles > 0) parts.add(tr(lang, "+${summary.vehicles} pojazdów", "+${summary.vehicles} vehicles"))
                if (summary.entriesAdded > 0) parts.add(tr(lang, "+${summary.entriesAdded} nowych", "+${summary.entriesAdded} added"))
                if (summary.entriesUpdated > 0) parts.add(tr(lang, "${summary.entriesUpdated} zaktualizowanych", "${summary.entriesUpdated} updated"))
                if (summary.entriesSkipped > 0) parts.add(tr(lang, "${summary.entriesSkipped} pominiętych", "${summary.entriesSkipped} skipped"))
                _message.value = if (parts.isEmpty()) {
                    tr(lang, "Brak poprawnych wpisów w pliku.", "No valid entries found in file.")
                } else {
                    "Import: " + parts.joinToString(", ")
                }
                rescheduleReminders()
                MotoLogAppWidget.refreshAll(getApplication())
            } catch (error: Exception) {
                val lang = appLanguage.value
                _message.value = tr(lang, "Błąd importu: ", "Import error: ") + (error.message ?: tr(lang, "nieznany", "unknown"))
            } finally {
                _importingCsv.value = false
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    fun evaluatePermissionCheckOnLaunch(hasMissingPermission: Boolean) {
        if (launchEvaluated) return
        launchEvaluated = true
        viewModelScope.launch {
            val today = DateUtils.todayEpochDay()
            val updated = settings.recordAppLaunch(today)
            if (PermissionCheckPolicy.shouldShowPrompt(updated, hasMissingPermission, today)) {
                _showPermissionCheck.value = true
            }
            val backupState = settings.recordBackupLaunch(today)
            val hasData = repository.vehiclesOnce().isNotEmpty()
            if (BackupPolicy.shouldRunAutoBackup(backupState, hasData, today)) {
                performAutoBackup(backupState, today, showSuccessMessage = true)
            } else if (BackupPolicy.shouldShowReminderPrompt(backupState, hasData, today)) {
                _showBackupReminder.value = true
            }
        }
    }

    fun dismissPermissionCheck(neverShowAgain: Boolean) {
        _showPermissionCheck.value = false
        viewModelScope.launch {
            settings.dismissPermissionPrompt(DateUtils.todayEpochDay(), neverShowAgain)
        }
    }

    fun setPermissionPromptEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settings.setPermissionPromptEnabled(enabled)
        }
    }

    fun dismissBackupReminder(neverShowAgain: Boolean) {
        _showBackupReminder.value = false
        viewModelScope.launch {
            settings.dismissBackupPrompt(DateUtils.todayEpochDay(), neverShowAgain)
        }
    }

    fun setBackupReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settings.setBackupReminderEnabled(enabled)
        }
    }

    fun setAutoBackupEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settings.setAutoBackupEnabled(enabled)
        }
    }

    fun setAutoBackupIntervalDays(days: Int) {
        viewModelScope.launch {
            settings.setAutoBackupIntervalDays(days)
        }
    }

    fun setAutoBackupMaxCopies(maxCopies: Int) {
        viewModelScope.launch {
            settings.setAutoBackupMaxCopies(maxCopies)
        }
    }

    fun setAutoBackupTreeUri(uri: String?) {
        viewModelScope.launch {
            settings.setAutoBackupTreeUri(uri)
        }
    }

    fun runAutoBackupNow() {
        viewModelScope.launch {
            val state = settings.backupSettings.first()
            val lang = appLanguage.value
            if (state.autoBackupTreeUri.isNullOrBlank()) {
                _message.value = tr(lang, "Najpierw wybierz folder zapisu.", "Choose a backup folder first.")
                return@launch
            }
            if (repository.vehiclesOnce().isEmpty()) {
                _message.value = tr(lang, "Brak danych do zapisania.", "No data to back up.")
                return@launch
            }
            performAutoBackup(state, DateUtils.todayEpochDay(), showSuccessMessage = true)
        }
    }

    private suspend fun performAutoBackup(
        state: BackupSettingsState,
        todayEpochDay: Long,
        showSuccessMessage: Boolean
    ) {
        val treeUri = state.autoBackupTreeUri ?: return
        if (!backupMutex.tryLock()) return
        _autoBackupInProgress.value = true
        val lang = appLanguage.value
        try {
            val (vehicles, entries) = repository.exportSnapshot()
            val csv = CsvCodec.export(vehicles, entries)
            val fileName = BackupPolicy.buildAutoBackupFileName(LocalDate.now(), LocalTime.now())
            val result = withContext(Dispatchers.IO) {
                AutoBackupStorage.writeAutoBackup(
                    context = getApplication(),
                    treeUriString = treeUri,
                    fileName = fileName,
                    csvContent = csv,
                    maxCopies = state.autoBackupMaxCopies
                )
            }
            if (result.isSuccess) {
                settings.recordAutoBackupResult(todayEpochDay = todayEpochDay, error = null)
                if (showSuccessMessage) {
                    _message.value = tr(lang, "Zapisano automatyczną kopię CSV.", "Automatic CSV backup saved.")
                }
            } else {
                val errText = result.exceptionOrNull()?.message ?: "unknown"
                settings.recordAutoBackupResult(todayEpochDay = null, error = errText)
                _message.value = tr(
                    lang,
                    "Nie udało się zapisać kopii CSV. Sprawdź folder w Ustawieniach.",
                    "Could not save CSV backup. Check the folder in Settings."
                )
            }
        } finally {
            _autoBackupInProgress.value = false
            backupMutex.unlock()
        }
    }
}
