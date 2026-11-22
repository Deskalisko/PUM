package pl.kuras.motolog.domain.logic

import pl.kuras.motolog.domain.model.Entry
import java.time.LocalDate

object ForecastCalculator {

    data class Forecast(
        val fuelGrosze: Long,
        val plannedGrosze: Long,
        val totalGrosze: Long
    ) {
        val plannedPercent: Int
            get() = if (totalGrosze <= 0L) 0 else ((plannedGrosze * 100) / totalGrosze).toInt()
    }

    fun compute(entries: List<Entry>, today: LocalDate): Forecast {
        val nextMonth = today.plusMonths(1)
        val nextMonthStart = nextMonth.withDayOfMonth(1)
        val nextMonthEnd = nextMonthStart.plusMonths(1)

        val fuelByMonth = linkedMapOf<String, Long>()
        entries.forEach { entry ->
            if (entry.refueling != null) {
                val date = LocalDate.ofEpochDay(entry.date)
                if (!date.isAfter(today)) {
                    val key = String.format(java.util.Locale.ROOT, "%04d-%02d", date.year, date.monthValue)
                    fuelByMonth[key] = (fuelByMonth[key] ?: 0L) + entry.cost
                }
            }
        }
        val recent = fuelByMonth.entries.sortedByDescending { it.key }.take(3).map { it.value }
        val fuelAverage = if (recent.isEmpty()) 0L else recent.sum() / recent.size

        val planned = entries.sumOf { entry ->
            val next = nextDateOf(entry)
            if (next == null) {
                0L
            } else {
                val date = LocalDate.ofEpochDay(next)
                if (!date.isBefore(nextMonthStart) && date.isBefore(nextMonthEnd)) entry.cost else 0L
            }
        }

        return Forecast(fuelAverage, planned, fuelAverage + planned)
    }

    private fun nextDateOf(entry: Entry): Long? {
        val expense = entry.expense ?: return null
        return expense.policy?.validUntil
            ?: expense.inspection?.nextDate
            ?: expense.service?.nextDate
            ?: expense.leasing?.nextDate
            ?: expense.other?.nextDate
    }
}
