package pl.kuras.motolog.data.repository

import pl.kuras.motolog.data.local.EntryWithDetails
import pl.kuras.motolog.data.local.entity.PowerSourceEntity
import pl.kuras.motolog.data.local.entity.ReminderEntity
import pl.kuras.motolog.data.local.entity.VehicleEntity
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.ExpenseDetail
import pl.kuras.motolog.domain.model.InspectionInfo
import pl.kuras.motolog.domain.model.LeasingInfo
import pl.kuras.motolog.domain.model.OtherInfo
import pl.kuras.motolog.domain.model.PolicyInfo
import pl.kuras.motolog.domain.model.PowerSource
import pl.kuras.motolog.domain.model.RefuelingDetail
import pl.kuras.motolog.domain.model.Reminder
import pl.kuras.motolog.domain.model.ServiceInfo
import pl.kuras.motolog.domain.model.Vehicle

fun VehicleEntity.toDomain(sources: List<PowerSourceEntity>): Vehicle = Vehicle(
    id = id,
    make = make,
    model = model,
    plate = plate,
    year = year,
    initialOdometer = initialOdometer,
    photoPath = photoPath,
    sources = sources.map { it.toDomain() }
)

fun PowerSourceEntity.toDomain(): PowerSource = PowerSource(
    id = id,
    vehicleId = vehicleId,
    kind = kind,
    capacity = capacity,
    consumption = consumption
)

fun ReminderEntity.toDomain(): Reminder = Reminder(
    id = id,
    entryId = entryId,
    name = name,
    date = date,
    time = time
)

fun EntryWithDetails.toDomain(): Entry {
    val ref = refueling.firstOrNull()
    val exp = expense.firstOrNull()

    val refDetail = ref?.let {
        RefuelingDetail(
            sourceId = it.sourceId,
            amount = it.amount,
            unitPrice = it.unitPrice,
            full = it.full,
            skippedPrevious = it.skippedPrevious
        )
    }

    val expDetail = exp?.let { e ->
        ExpenseDetail(
            category = e.category,
            name = e.name,
            policy = policy.firstOrNull()?.let { p ->
                PolicyInfo(p.insurer, p.policyNumber, p.validUntil, p.annual)
            },
            inspection = inspection.firstOrNull()?.let { i ->
                InspectionInfo(i.station, i.nextDate)
            },
            service = service.firstOrNull()?.let { s ->
                ServiceInfo(s.serviceCategory, s.workshop, s.partsCost, s.laborCost, s.nextDate, s.nextOdometer)
            },
            leasing = leasing.firstOrNull()?.let { l ->
                LeasingInfo(l.installmentNo, l.installmentsTotal, l.nextDate, l.recurrence, l.intervalMonths, l.endDate, l.intervalUnit)
            },
            other = other.firstOrNull()?.let { o ->
                OtherInfo(o.nextDate, o.recurrence, o.intervalMonths, o.endDate, o.intervalUnit)
            }
        )
    }

    return Entry(
        id = entry.id,
        vehicleId = entry.vehicleId,
        type = entry.type,
        date = entry.date,
        odometer = entry.odometer,
        cost = entry.cost,
        note = entry.note,
        refueling = refDetail,
        expense = expDetail,
        reminders = reminders.map { it.toDomain() }
    )
}
