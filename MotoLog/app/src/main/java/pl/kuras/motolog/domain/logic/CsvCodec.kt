package pl.kuras.motolog.domain.logic

import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.Vehicle

object CsvCodec {

    val HEADER = listOf(
        "make", "model", "plate", "year", "initial_odometer",
        "type", "date", "odometer", "cost", "note",
        "source_kind", "amount", "unit_price", "source_capacity", "source_consumption",
        "full", "skipped_previous",
        "category", "name",
        "insurer", "policy_number", "valid_until", "annual",
        "inspection_station", "inspection_next",
        "service_category", "workshop", "parts_cost", "labor_cost", "service_next", "service_next_odometer",
        "installment_no", "installments_total", "leasing_next", "recurrence",
        "other_next", "reminders", "entry_id", "interval_months", "end_date", "interval_unit"
    )

    fun export(vehicles: List<Vehicle>, entries: List<Entry>): String {
        val builder = StringBuilder()
        builder.append(HEADER.joinToString(";")).append('\n')
        val byId = vehicles.associateBy { it.id }
        val sorted = entries.sortedWith(compareBy({ it.vehicleId }, { it.date }, { it.id }))
        for (entry in sorted) {
            val vehicle = byId[entry.vehicleId] ?: continue
            val source = entry.refueling?.let { ref -> vehicle.sources.firstOrNull { it.id == ref.sourceId } }
            val expense = entry.expense
            val values = listOf(
                vehicle.make, vehicle.model, vehicle.plate, vehicle.year.toString(), vehicle.initialOdometer.toString(),
                entry.type.name, entry.date.toString(), entry.odometer?.toString() ?: "", entry.cost.toString(), entry.note ?: "",
                source?.kind?.name ?: "", entry.refueling?.amount?.toString() ?: "", entry.refueling?.unitPrice?.toString() ?: "",
                source?.capacity?.toString() ?: "", source?.consumption?.toString() ?: "",
                entry.refueling?.full?.toString() ?: "", entry.refueling?.skippedPrevious?.toString() ?: "",
                expense?.category?.name ?: "", expense?.name ?: "",
                expense?.policy?.insurer ?: "", expense?.policy?.policyNumber ?: "",
                expense?.policy?.validUntil?.toString() ?: "", expense?.policy?.annual?.toString() ?: "",
                expense?.inspection?.station ?: "", expense?.inspection?.nextDate?.toString() ?: "",
                expense?.service?.serviceCategory?.name ?: "", expense?.service?.workshop ?: "",
                expense?.service?.partsCost?.toString() ?: "", expense?.service?.laborCost?.toString() ?: "",
                expense?.service?.nextDate?.toString() ?: "", expense?.service?.nextOdometer?.toString() ?: "",
                expense?.leasing?.installmentNo?.toString() ?: "", expense?.leasing?.installmentsTotal?.toString() ?: "",
                expense?.leasing?.nextDate?.toString() ?: "", expense?.leasing?.recurrence?.name ?: "",
                expense?.other?.nextDate?.toString() ?: "",
                entry.reminders.joinToString("|") { it.name + "~" + it.date + "~" + it.time },
                entry.id.toString(),
                (expense?.leasing?.intervalMonths ?: expense?.other?.intervalMonths)?.toString() ?: "",
                (expense?.leasing?.endDate ?: expense?.other?.endDate)?.toString() ?: "",
                (expense?.leasing?.intervalUnit ?: expense?.other?.intervalUnit)?.name ?: ""
            )
            builder.append(values.joinToString(";") { escape(it) }).append('\n')
        }
        return builder.toString()
    }

    fun parse(text: String): List<Map<String, String>> {
        val rows = parseRows(text)
        if (rows.isEmpty()) return emptyList()
        val header = rows.first()
        return rows.drop(1)
            .filter { it.size == header.size && it.any { cell -> cell.isNotBlank() } }
            .map { row -> header.indices.associate { index -> header[index] to row[index] } }
    }

    private fun escape(value: String): String {
        val needsQuotes = value.contains(';') || value.contains('"') || value.contains('\n')
        return if (needsQuotes) "\"" + value.replace("\"", "\"\"") + "\"" else value
    }

    private fun parseRows(text: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        var current = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < text.length) {
            val c = text[i]
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < text.length && text[i + 1] == '"') {
                        field.append('"')
                        i++
                    } else {
                        inQuotes = false
                    }
                } else {
                    field.append(c)
                }
            } else {
                when (c) {
                    '"' -> inQuotes = true
                    ';' -> {
                        current.add(field.toString())
                        field.clear()
                    }
                    '\n' -> {
                        current.add(field.toString())
                        field.clear()
                        rows.add(current)
                        current = mutableListOf()
                    }
                    '\r' -> Unit
                    else -> field.append(c)
                }
            }
            i++
        }
        if (field.isNotEmpty() || current.isNotEmpty()) {
            current.add(field.toString())
            rows.add(current)
        }
        return rows
    }
}
