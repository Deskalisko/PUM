package pl.kuras.motolog.domain.logic

import java.time.LocalDate

/**
 * Zakres dat dla ekranu Analizy.
 * Dla zakresow miesiecznych konczy sie ostatnim dniem biezacego miesiaca,
 * zeby wpisy z data przyszla w ramach tego miesiaca nie wypadaly z podsumowan.
 */
object AnalyticsPeriod {

    fun resolve(
        today: LocalDate,
        rangeMode: Int,
        customFrom: Long?,
        customTo: Long?
    ): Pair<LocalDate, LocalDate> {
        if (rangeMode == 0) {
            val start = customFrom?.let { LocalDate.ofEpochDay(it) } ?: today.withDayOfMonth(1).minusMonths(1)
            val end = customTo?.let { LocalDate.ofEpochDay(it) } ?: today
            return start to end
        }
        val start = today.withDayOfMonth(1).minusMonths((rangeMode - 1).toLong())
        val end = today.withDayOfMonth(today.lengthOfMonth())
        return start to end
    }
}
