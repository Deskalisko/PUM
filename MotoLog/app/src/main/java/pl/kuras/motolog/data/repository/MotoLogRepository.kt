package pl.kuras.motolog.data.repository

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import pl.kuras.motolog.data.local.MotoLogDatabase
import pl.kuras.motolog.data.local.entity.EntryEntity
import pl.kuras.motolog.data.local.entity.ExpenseEntity
import pl.kuras.motolog.data.local.entity.InspectionEntity
import pl.kuras.motolog.data.local.entity.LeasingEntity
import pl.kuras.motolog.data.local.entity.OtherEntity
import pl.kuras.motolog.data.local.entity.PolicyEntity
import pl.kuras.motolog.data.local.entity.PowerSourceEntity
import pl.kuras.motolog.data.local.entity.RefuelingEntity
import pl.kuras.motolog.data.local.entity.ReminderEntity
import pl.kuras.motolog.data.local.entity.ServiceEntity
import pl.kuras.motolog.data.local.entity.VehicleEntity
import pl.kuras.motolog.domain.logic.RecurrenceSchedule
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.EntryType
import java.time.LocalDate
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.domain.model.InspectionInfo
import pl.kuras.motolog.domain.model.LeasingInfo
import pl.kuras.motolog.domain.model.OtherInfo
import pl.kuras.motolog.domain.model.PolicyInfo
import pl.kuras.motolog.domain.model.PowerSource
import pl.kuras.motolog.domain.model.Reminder
import pl.kuras.motolog.domain.model.ServiceInfo
import pl.kuras.motolog.domain.model.Vehicle

class MotoLogRepository(private val db: MotoLogDatabase) {

    private val vehicleDao = db.vehicleDao()
    private val powerSourceDao = db.powerSourceDao()
    private val entryDao = db.entryDao()
    private val refuelingDao = db.refuelingDao()
    private val expenseDao = db.expenseDao()
    private val policyDao = db.policyDao()
    private val inspectionDao = db.inspectionDao()
    private val serviceDao = db.serviceDao()
    private val leasingDao = db.leasingDao()
    private val otherDao = db.otherDao()
    private val reminderDao = db.reminderDao()

    val vehicles: Flow<List<Vehicle>> = vehicleDao.observeAll().map { list ->
        val sourcesByVehicle = powerSourceDao.getAll().groupBy { it.vehicleId }
        list.map { entity -> entity.toDomain(sourcesByVehicle[entity.id].orEmpty()) }
    }

    fun entries(vehicleId: Long): Flow<List<Entry>> =
        entryDao.observeByVehicle(vehicleId).map { list -> list.map { it.toDomain() } }

    fun allEntries(): Flow<List<Entry>> =
        entryDao.observeAll().map { list -> list.map { it.toDomain() } }

    fun reminders(): Flow<List<Reminder>> =
        reminderDao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun vehicle(id: Long): Vehicle? =
        vehicleDao.getById(id)?.let { it.toDomain(powerSourceDao.getByVehicle(id)) }

    suspend fun vehiclesOnce(): List<Vehicle> {
        val sourcesByVehicle = powerSourceDao.getAll().groupBy { it.vehicleId }
        return vehicleDao.getAll().map { entity -> entity.toDomain(sourcesByVehicle[entity.id].orEmpty()) }
    }

    suspend fun powerSources(vehicleId: Long): List<PowerSource> =
        powerSourceDao.getByVehicle(vehicleId).map { it.toDomain() }

    suspend fun entriesOnce(): List<Entry> =
        entryDao.getAll().map { it.toDomain() }

    suspend fun exportSnapshot(): Pair<List<Vehicle>, List<Entry>> = db.withTransaction {
        Pair(vehiclesOnce(), entriesOnce())
    }

    suspend fun entriesForVehicleOnce(vehicleId: Long): List<Entry> =
        entryDao.getByVehicle(vehicleId).map { it.toDomain() }

    suspend fun entriesForVehiclesOnce(vehicleIds: Set<Long>): List<Entry> {
        if (vehicleIds.isEmpty()) return emptyList()
        return entryDao.getByVehicles(vehicleIds.toList()).map { it.toDomain() }
    }

    suspend fun remindersOnce(): List<Reminder> =
        reminderDao.getAll().map { it.toDomain() }

    suspend fun remindersForEntry(entryId: Long): List<Reminder> =
        reminderDao.getByEntry(entryId).map { it.toDomain() }

    suspend fun advanceRecurringReminderAfterFire(reminderId: Long, today: LocalDate): Reminder? = db.withTransaction {
        val current = reminderDao.getById(reminderId) ?: return@withTransaction null
        val entry = entryDao.getById(current.entryId)?.toDomain() ?: return@withTransaction null
        val nextDate = RecurrenceSchedule.nextReminderDate(
            entry = entry,
            currentReminderEpochDay = current.date,
            today = today,
            strictAfterCurrent = true
        ) ?: return@withTransaction null
        val updated = current.copy(date = nextDate)
        reminderDao.update(updated)
        updated.toDomain()
    }

    suspend fun syncRecurringReminders(today: LocalDate): List<Reminder> = db.withTransaction {
        val todayEpoch = today.toEpochDay()
        val entriesById = entryDao.getAll().associate { it.entry.id to it.toDomain() }
        val all = reminderDao.getAll()
        all.map { entity ->
            val entry = entriesById[entity.entryId]
            if (entity.date < todayEpoch && entry != null && RecurrenceSchedule.isRecurring(entry)) {
                val nextDate = RecurrenceSchedule.nextReminderDate(
                    entry = entry,
                    currentReminderEpochDay = entity.date,
                    today = today,
                    strictAfterCurrent = false
                )
                if (nextDate != null && nextDate != entity.date) {
                    val updated = entity.copy(date = nextDate)
                    reminderDao.update(updated)
                    updated.toDomain()
                } else {
                    entity.toDomain()
                }
            } else {
                entity.toDomain()
            }
        }
    }

    suspend fun saveVehicle(vehicle: Vehicle): Long = db.withTransaction {
        val now = System.currentTimeMillis()
        val createdAt = if (vehicle.id == 0L) now else (vehicleDao.getById(vehicle.id)?.createdAt ?: now)
        val entity = VehicleEntity(
            id = vehicle.id,
            make = vehicle.make.trim(),
            model = vehicle.model.trim(),
            plate = vehicle.plate.trim().uppercase(),
            year = vehicle.year,
            initialOdometer = vehicle.initialOdometer,
            photoPath = vehicle.photoPath,
            createdAt = createdAt,
            updatedAt = now
        )
        val id = if (vehicle.id == 0L) {
            vehicleDao.insert(entity)
        } else {
            vehicleDao.update(entity)
            vehicle.id
        }

        val existing = powerSourceDao.getByVehicle(id)
        val keepIds = mutableSetOf<Long>()
        vehicle.sources.forEach { src ->
            if (src.id == 0L) {
                val newId = powerSourceDao.insert(
                    PowerSourceEntity(vehicleId = id, kind = src.kind, capacity = src.capacity, consumption = src.consumption)
                )
                keepIds.add(newId)
            } else {
                powerSourceDao.update(
                    PowerSourceEntity(id = src.id, vehicleId = id, kind = src.kind, capacity = src.capacity, consumption = src.consumption)
                )
                keepIds.add(src.id)
            }
        }
        existing.forEach { old ->
            if (old.id !in keepIds && refuelingDao.countForSource(old.id) == 0) {
                powerSourceDao.delete(old)
            }
        }
        id
    }

    suspend fun deleteVehicle(id: Long) {
        vehicleDao.getById(id)?.let { vehicleDao.delete(it) }
    }

    suspend fun saveRefueling(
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
        skippedPrevious: Boolean
    ): Long = db.withTransaction {
        val now = System.currentTimeMillis()
        val id = if (entryId == null || entryId == 0L) {
            entryDao.insert(
                EntryEntity(
                    vehicleId = vehicleId,
                    type = EntryType.REFUELING,
                    date = date,
                    odometer = odometer,
                    cost = cost,
                    note = note,
                    createdAt = now,
                    updatedAt = now
                )
            )
        } else {
            val old = entryDao.getById(entryId)?.entry
            entryDao.update(
                EntryEntity(
                    id = entryId,
                    vehicleId = vehicleId,
                    type = EntryType.REFUELING,
                    date = date,
                    odometer = odometer,
                    cost = cost,
                    note = note,
                    createdAt = old?.createdAt ?: now,
                    updatedAt = now
                )
            )
            entryId
        }
        refuelingDao.insert(
            RefuelingEntity(
                entryId = id,
                sourceId = sourceId,
                amount = amount,
                unitPrice = unitPrice,
                full = full,
                skippedPrevious = skippedPrevious
            )
        )
        id
    }

    suspend fun saveExpense(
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
        reminders: List<Reminder>
    ): Long = db.withTransaction {
        val now = System.currentTimeMillis()
        val id = if (entryId == null || entryId == 0L) {
            entryDao.insert(
                EntryEntity(
                    vehicleId = vehicleId,
                    type = EntryType.EXPENSE,
                    date = date,
                    odometer = odometer,
                    cost = cost,
                    note = note,
                    createdAt = now,
                    updatedAt = now
                )
            )
        } else {
            val old = entryDao.getById(entryId)?.entry
            entryDao.update(
                EntryEntity(
                    id = entryId,
                    vehicleId = vehicleId,
                    type = EntryType.EXPENSE,
                    date = date,
                    odometer = odometer,
                    cost = cost,
                    note = note,
                    createdAt = old?.createdAt ?: now,
                    updatedAt = now
                )
            )
            entryId
        }

        expenseDao.insert(ExpenseEntity(entryId = id, category = category, name = name))

        policyDao.deleteByEntry(id)
        inspectionDao.deleteByEntry(id)
        serviceDao.deleteByEntry(id)
        leasingDao.deleteByEntry(id)
        otherDao.deleteByEntry(id)

        policy?.let {
            policyDao.insert(
                PolicyEntity(entryId = id, insurer = it.insurer, policyNumber = it.policyNumber, validUntil = it.validUntil, annual = it.annual)
            )
        }
        inspection?.let {
            inspectionDao.insert(InspectionEntity(entryId = id, station = it.station, nextDate = it.nextDate))
        }
        service?.let {
            serviceDao.insert(
                ServiceEntity(
                    entryId = id,
                    serviceCategory = it.serviceCategory,
                    workshop = it.workshop,
                    partsCost = it.partsCost,
                    laborCost = it.laborCost,
                    nextDate = it.nextDate,
                    nextOdometer = it.nextOdometer
                )
            )
        }
        leasing?.let {
            leasingDao.insert(
                LeasingEntity(
                    entryId = id,
                    installmentNo = it.installmentNo,
                    installmentsTotal = it.installmentsTotal,
                    nextDate = it.nextDate,
                    recurrence = it.recurrence,
                    intervalMonths = it.intervalMonths.coerceAtLeast(1),
                    endDate = it.endDate,
                    intervalUnit = it.intervalUnit
                )
            )
        }
        other?.let {
            otherDao.insert(
                OtherEntity(
                    entryId = id,
                    nextDate = it.nextDate,
                    recurrence = it.recurrence,
                    intervalMonths = it.intervalMonths.coerceAtLeast(1),
                    endDate = it.endDate,
                    intervalUnit = it.intervalUnit
                )
            )
        }

        reminderDao.deleteByEntry(id)
        reminders.forEach { r ->
            reminderDao.insert(ReminderEntity(entryId = id, name = r.name, date = r.date, time = r.time))
        }
        id
    }

    suspend fun deleteEntry(id: Long) {
        entryDao.deleteById(id)
    }

    suspend fun deleteAllData() = db.withTransaction {
        vehicleDao.deleteAll()
    }

    suspend fun <T> runInTransaction(block: suspend () -> T): T = db.withTransaction { block() }
}
