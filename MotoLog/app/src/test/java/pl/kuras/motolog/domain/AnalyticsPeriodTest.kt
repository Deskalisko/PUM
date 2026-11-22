package pl.kuras.motolog.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.kuras.motolog.domain.logic.AnalyticsPeriod
import java.time.LocalDate

class AnalyticsPeriodTest {

    @Test
    fun monthlyRangeIncludesEntriesDatedLaterInCurrentMonth() {
        val today = LocalDate.of(2026, 11, 22)
        val (start, end) = AnalyticsPeriod.resolve(today, 12, null, null)

        assertEquals(LocalDate.of(2025, 12, 1), start)
        assertEquals(LocalDate.of(2026, 11, 30), end)
        val futureEntryThisMonth = LocalDate.of(2026, 11, 23)
        assertFalse(futureEntryThisMonth.isAfter(end))
        assertTrue(!futureEntryThisMonth.isBefore(start))
    }

    @Test
    fun threeMonthRangeStartsAtFirstDayOfMonth() {
        val (start, end) = AnalyticsPeriod.resolve(LocalDate.of(2026, 11, 22), 3, null, null)
        assertEquals(LocalDate.of(2026, 9, 1), start)
        assertEquals(LocalDate.of(2026, 11, 30), end)
    }

    @Test
    fun customRangeUsesExactSelectedDates() {
        val from = LocalDate.of(2026, 1, 1).toEpochDay()
        val to = LocalDate.of(2026, 11, 30).toEpochDay()
        val (start, end) = AnalyticsPeriod.resolve(LocalDate.of(2026, 11, 22), 0, from, to)
        assertEquals(LocalDate.of(2026, 1, 1), start)
        assertEquals(LocalDate.of(2026, 11, 30), end)
    }
}
