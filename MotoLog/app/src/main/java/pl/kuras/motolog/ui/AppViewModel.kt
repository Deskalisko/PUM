package pl.kuras.motolog.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import pl.kuras.motolog.MotoLogApp
import pl.kuras.motolog.data.repository.CsvImporter
import pl.kuras.motolog.domain.logic.CsvCodec
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.domain.model.InspectionInfo
import pl.kuras.motolog.domain.model.LeasingInfo
import pl.kuras.motolog.domain.model.OtherInfo
import pl.kuras.motolog.domain.model.PolicyInfo
import pl.kuras.motolog.domain.model.PowerSource
import pl.kuras.motolog.domain.model.Reminder
import pl.kuras.motolog.domain.model.ServiceInfo
import pl.kuras.motolog.domain.model.Vehicle
import pl.kuras.motolog.notifications.ReminderScheduler

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as MotoLogApp).container
    private val repository = container.repository
    private val settings = container.settings
    private val importer = CsvImporter(repository)

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _importingCsv = MutableStateFlow(false)
    val importingCsv: StateFlow<Boolean> = _importingCsv.asStateFlow()

    val vehicles: StateFlow<List<Vehicle>> = repository.vehicles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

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

    val notificationsEnabled: StateFlow<Boolean> = settings.notificationsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val notificationPermissionAsked: StateFlow<Boolean> = settings.notificationPermissionAsked
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val onboardingCompleted: StateFlow<Boolean> = settings.onboardingCompleted
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {
        viewModelScope.launch {
            combine(vehicles, activeId) { list, id -> list to id }.collect { pair ->
                val list = pair.first
                val id = pair.second
                if (id == null && list.isNotEmpty()) {
                    settings.setActiveVehicle(list.first().id)
                }
            }
        }
    }

    fun selectVehicle(id: Long) {
        viewModelScope.launch { settings.setActiveVehicle(id) }
    }

    fun saveVehicle(vehicle: Vehicle, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.saveVehicle(vehicle)
            if (vehicle.id == 0L) settings.setActiveVehicle(id)
            _message.value = "Pojazd został zapisany"
            onDone()
        }
    }

    fun deleteVehicle(id: Long, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteVehicle(id)
            settings.setActiveVehicle(null)
            _message.value = "Pojazd został usunięty"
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
            _message.value = "Wpis został zapisany"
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
            repository.saveExpense(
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
            _message.value = "Wpis został zapisany"
            onDone()
        }
    }

    fun deleteEntry(id: Long, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteEntry(id)
            _message.value = "Wpis został usunięty"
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

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { settings.setNotificationsEnabled(enabled) }
    }

    fun markNotificationPermissionAsked() {
        viewModelScope.launch { settings.setNotificationPermissionAsked(true) }
    }

    fun showMessage(text: String) {
        _message.value = text
    }

    fun rescheduleReminders() {
        viewModelScope.launch {
            val application = getApplication<Application>()
            repository.remindersOnce().forEach { reminder ->
                ReminderScheduler.schedule(application, reminder)
            }
        }
    }

    suspend fun buildCsv(vehicleIds: Set<Long>?): String {
        val vehicles = repository.vehiclesOnce().filter { vehicleIds == null || it.id in vehicleIds }
        val ids = vehicles.map { it.id }.toSet()
        val entries = repository.entriesOnce().filter { it.vehicleId in ids }
        return CsvCodec.export(vehicles, entries)
    }

    fun importCsv(text: String, replace: Boolean) {
        viewModelScope.launch {
            _importingCsv.value = true
            try {
                val summary = importer.import(text, replace)
                _message.value = "Zaimportowano: " + summary.vehicles + " pojazdów, " + summary.entries + " wpisów"
                rescheduleReminders()
            } catch (error: Exception) {
                _message.value = "Błąd importu: " + (error.message ?: "nieznany")
            } finally {
                _importingCsv.value = false
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
