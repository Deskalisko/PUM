package pl.kuras.motolog.domain.logic

import pl.kuras.motolog.domain.model.Entry
import java.time.LocalDate

object ForecastCalculator {

    data class Forecast(
        val fuelGrosze: Long,
        val plannedGrosze: Long,
        val totalGrosze: Long,
        val hasRecentFuel: Boolean = true
    ) {
        val plannedPercent: Int
            get() = if (totalGrosze <= 0L) 0 else ((plannedGrosze * 100) / totalGrosze).toInt()
    }

    fun compute(
        entries: List<Entry>,
        today: LocalDate,
        fuelWindowStart: LocalDate = today.withDayOfMonth(1).minusMonths(2),
        fuelWindowEnd: LocalDate = today
    ): Forecast {
        val nextMonth = today.plusMonths(1)
        val nextMonthStart = nextMonth.withDayOfMonth(1)
        val nextMonthEnd = nextMonthStart.plusMonths(1)
        val effectiveEnd = if (fuelWindowEnd.isAfter(today)) today else fuelWindowEnd

        val fuelByMonth = linkedMapOf<String, Long>()
        entries.forEach { entry ->
            if (entry.refueling != null) {
                val date = LocalDate.ofEpochDay(entry.date)
                if (!date.isBefore(fuelWindowStart) && !date.isAfter(effectiveEnd)) {
                    val key = String.format(java.util.Locale.ROOT, "%04d-%02d", date.year, date.monthValue)
                    fuelByMonth[key] = (fuelByMonth[key] ?: 0L) + entry.cost
                }
            }
        }
        val currentMonthKey = String.format(java.util.Locale.ROOT, "%04d-%02d", today.year, today.monthValue)
        val isCurrentMonthPartial = today.dayOfMonth < today.lengthOfMonth()
        val completeMonths = if (isCurrentMonthPartial && fuelByMonth.size > 1) {
            fuelByMonth.filterKeys { it != currentMonthKey }
        } else {
            fuelByMonth
        }
        val hasRecentFuel = completeMonths.isNotEmpty()
        val fuelAverage = if (!hasRecentFuel) 0L else completeMonths.values.sum() / completeMonths.size

        val planned = RecurrenceSchedule.activeForForecast(entries).sumOf { entry ->
            RecurrenceSchedule.occurrencesInRange(entry, nextMonthStart, nextMonthEnd).size.toLong() * entry.cost
        }

        return Forecast(fuelAverage, planned, fuelAverage + planned, hasRecentFuel = hasRecentFuel)
    }
}
