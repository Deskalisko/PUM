package pl.kuras.motolog.domain.model

data class Vehicle(
    val id: Long,
    val make: String,
    val model: String,
    val plate: String,
    val year: Int,
    val initialOdometer: Long,
    val photoPath: String?,
    val sources: List<PowerSource> = emptyList()
) {
    val displayName: String get() = make + " " + model
    val sourceLabels: String get() = sources.joinToString(" + ") { it.kind.label }
}

data class PowerSource(
    val id: Long,
    val vehicleId: Long,
    val kind: FuelKind,
    val capacity: Double,
    val consumption: Double
)

data class Entry(
    val id: Long,
    val vehicleId: Long,
    val type: EntryType,
    val date: Long,
    val odometer: Long?,
    val cost: Long,
    val note: String?,
    val refueling: RefuelingDetail? = null,
    val expense: ExpenseDetail? = null,
    val reminders: List<Reminder> = emptyList()
)

data class RefuelingDetail(
    val sourceId: Long,
    val amount: Double,
    val unitPrice: Long,
    val full: Boolean,
    val skippedPrevious: Boolean
)

data class ExpenseDetail(
    val category: ExpenseCategory,
    val name: String,
    val policy: PolicyInfo? = null,
    val inspection: InspectionInfo? = null,
    val service: ServiceInfo? = null,
    val leasing: LeasingInfo? = null,
    val other: OtherInfo? = null
)

data class PolicyInfo(val insurer: String?, val policyNumber: String?, val validUntil: Long?, val annual: Boolean)
data class InspectionInfo(val station: String?, val nextDate: Long?)
data class ServiceInfo(
    val serviceCategory: ServiceCategory,
    val workshop: String?,
    val partsCost: Long?,
    val laborCost: Long?,
    val nextDate: Long?,
    val nextOdometer: Long?
)
data class LeasingInfo(
    val installmentNo: Int?,
    val installmentsTotal: Int?,
    val nextDate: Long?,
    val recurrence: Recurrence,
    val intervalMonths: Int = 1,
    val endDate: Long? = null,
    val intervalUnit: RecurrenceUnit = RecurrenceUnit.MONTHS
)
data class OtherInfo(
    val nextDate: Long?,
    val recurrence: Recurrence,
    val intervalMonths: Int = 1,
    val endDate: Long? = null,
    val intervalUnit: RecurrenceUnit = RecurrenceUnit.MONTHS
)

data class Reminder(val id: Long, val entryId: Long, val name: String, val date: Long, val time: String)
