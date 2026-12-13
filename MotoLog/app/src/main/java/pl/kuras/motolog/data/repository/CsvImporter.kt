package pl.kuras.motolog.data.repository

import pl.kuras.motolog.domain.logic.CsvCodec
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.EntryType
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.InspectionInfo
import pl.kuras.motolog.domain.model.LeasingInfo
import pl.kuras.motolog.domain.model.OtherInfo
import pl.kuras.motolog.domain.model.PolicyInfo
import pl.kuras.motolog.domain.model.PowerSource
import pl.kuras.motolog.domain.model.Recurrence
import pl.kuras.motolog.domain.model.Reminder
import pl.kuras.motolog.domain.model.ServiceCategory
import pl.kuras.motolog.domain.model.ServiceInfo
import pl.kuras.motolog.domain.model.Vehicle

class CsvImporter(private val repository: MotoLogRepository) {

    data class Summary(val vehicles: Int, val entries: Int)

    suspend fun import(text: String, replace: Boolean): Summary {
        val rows = CsvCodec.parse(text)
        if (rows.isEmpty()) return Summary(0, 0)

        return repository.runInTransaction {
            importParsedRows(rows, replace)
        }
    }

    private suspend fun importParsedRows(rows: List<Map<String, String>>, replace: Boolean): Summary {

        if (replace) {
            repository.vehiclesOnce().forEach { repository.deleteVehicle(it.id) }
        }

        val existing = repository.vehiclesOnce().associateBy { it.plate.uppercase() }
        var vehiclesAdded = 0
        var entriesAdded = 0

        val groups = rows.groupBy { it["plate"]?.uppercase() ?: "" }
        for ((plate, group) in groups) {
            if (plate.isBlank()) continue
            val first = group.first()

            val kinds = group.mapNotNull { it["source_kind"] }.filter { it.isNotBlank() }.distinct()
            val sourceSpecs = kinds.map { kind ->
                val row = group.firstOrNull { it["source_kind"] == kind }
                PowerSource(
                    id = 0L,
                    vehicleId = 0L,
                    kind = runCatching { FuelKind.valueOf(kind) }.getOrDefault(FuelKind.PETROL_95),
                    capacity = row?.get("source_capacity")?.toDoubleOrNull() ?: 50.0,
                    consumption = row?.get("source_consumption")?.toDoubleOrNull() ?: 7.0
                )
            }.ifEmpty {
                listOf(PowerSource(0L, 0L, FuelKind.PETROL_95, 50.0, 7.0))
            }

            var vehicle = existing[plate]
            if (vehicle == null) {
                val id = repository.saveVehicle(
                    Vehicle(
                        id = 0L,
                        make = first["make"] ?: "",
                        model = first["model"] ?: "",
                        plate = plate,
                        year = first["year"]?.toIntOrNull() ?: 2000,
                        initialOdometer = first["initial_odometer"]?.toLongOrNull() ?: 0L,
                        photoPath = null,
                        sources = sourceSpecs
                    )
                )
                vehicle = repository.vehicle(id)
                vehiclesAdded++
            } else {
                val current = vehicle!!
                val missing = sourceSpecs.filter { spec -> current.sources.none { it.kind == spec.kind } }
                if (missing.isNotEmpty()) {
                    repository.saveVehicle(
                        current.copy(
                            sources = current.sources + missing.map { spec ->
                                PowerSource(0L, current.id, spec.kind, spec.capacity, spec.consumption)
                            }
                        )
                    )
                }
                vehicle = repository.vehicle(current.id)
            }

            val resolved = vehicle!!
            val vehicleId = resolved.id
            val sourceByKind = resolved.sources.associateBy { it.kind.name }

            for (row in group) {
                val type = runCatching { EntryType.valueOf(row["type"] ?: "") }.getOrNull() ?: continue
                val date = row["date"]?.toLongOrNull() ?: continue
                val odometer = row["odometer"]?.toLongOrNull()
                val cost = row["cost"]?.toLongOrNull() ?: 0L
                val note = row["note"]?.ifBlank { null }

                if (type == EntryType.REFUELING) {
                    val sourceId = sourceByKind[row["source_kind"]]?.id ?: continue
                    val amount = row["amount"]?.toDoubleOrNull() ?: 0.0
                    val unitPrice = row["unit_price"]?.toLongOrNull() ?: 0L
                    val full = row["full"]?.toBoolean() ?: false
                    val skipped = row["skipped_previous"]?.toBoolean() ?: false
                    repository.saveRefueling(
                        entryId = null,
                        vehicleId = vehicleId,
                        date = date,
                        odometer = odometer ?: 0L,
                        cost = cost,
                        note = note,
                        sourceId = sourceId,
                        amount = amount,
                        unitPrice = unitPrice,
                        full = full,
                        skippedPrevious = skipped
                    )
                    entriesAdded++
                } else {
                    val category = runCatching { ExpenseCategory.valueOf(row["category"] ?: "") }.getOrNull()
                        ?: ExpenseCategory.OTHER
                    val policy = if (category == ExpenseCategory.INSURANCE) PolicyInfo(
                        row["insurer"]?.ifBlank { null },
                        row["policy_number"]?.ifBlank { null },
                        row["valid_until"]?.toLongOrNull(),
                        row["annual"]?.toBoolean() ?: false
                    ) else null
                    val inspection = if (category == ExpenseCategory.INSPECTION) InspectionInfo(
                        row["inspection_station"]?.ifBlank { null },
                        row["inspection_next"]?.toLongOrNull()
                    ) else null
                    val service = if (category == ExpenseCategory.SERVICE) ServiceInfo(
                        runCatching { ServiceCategory.valueOf(row["service_category"] ?: "") }.getOrDefault(ServiceCategory.OIL_FILTERS),
                        row["workshop"]?.ifBlank { null },
                        row["parts_cost"]?.toLongOrNull(),
                        row["labor_cost"]?.toLongOrNull(),
                        row["service_next"]?.toLongOrNull(),
                        row["service_next_odometer"]?.toLongOrNull()
                    ) else null
                    val leasing = if (category == ExpenseCategory.LEASING) LeasingInfo(
                        row["installment_no"]?.toIntOrNull(),
                        row["installments_total"]?.toIntOrNull(),
                        row["leasing_next"]?.toLongOrNull(),
                        runCatching { Recurrence.valueOf(row["recurrence"] ?: "") }.getOrDefault(Recurrence.MONTHLY)
                    ) else null
                    val other = if (category == ExpenseCategory.OTHER) OtherInfo(
                        row["other_next"]?.toLongOrNull(),
                        runCatching { Recurrence.valueOf(row["recurrence"] ?: "") }.getOrDefault(Recurrence.NONE)
                    ) else null

                    val reminders = parseReminders(row["reminders"])
                    repository.saveExpense(
                        entryId = null,
                        vehicleId = vehicleId,
                        date = date,
                        odometer = odometer,
                        cost = cost,
                        note = note,
                        category = category,
                        name = row["name"] ?: "",
                        policy = policy,
                        inspection = inspection,
                        service = service,
                        leasing = leasing,
                        other = other,
                        reminders = reminders
                    )
                    entriesAdded++
                }
            }
        }

        return Summary(vehiclesAdded, entriesAdded)
    }

    private fun parseReminders(raw: String?): List<Reminder> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split("|").mapNotNull { part ->
            val pieces = part.split("~")
            if (pieces.size == 3) {
                val name = pieces[0]
                val date = pieces[1].toLongOrNull()
                val time = pieces[2]
                if (date != null) Reminder(0L, 0L, name, date, time) else null
            } else null
        }
    }
}
