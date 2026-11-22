package pl.kuras.motolog.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import pl.kuras.motolog.domain.logic.ForecastCalculator
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.EntryType
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.domain.model.ExpenseDetail
import pl.kuras.motolog.domain.model.PolicyInfo
import pl.kuras.motolog.domain.model.RefuelingDetail
import java.time.LocalDate

class ForecastCalculatorTest {

    private fun fuel(date: Long, cost: Long) = Entry(
        id = date, vehicleId = 1L, type = EntryType.REFUELING, date = date,
        odometer = 1000L, cost = cost, note = null,
        refueling = RefuelingDetail(1L, 30.0, 600L, true, false)
    )

    private fun policy(date: Long, cost: Long, validUntil: Long) = Entry(
        id = date, vehicleId = 1L, type = EntryType.EXPENSE, date = date,
        odometer = null, cost = cost, note = null,
        expense = ExpenseDetail(ExpenseCategory.INSURANCE, "Polisa", policy = PolicyInfo("X", "1", validUntil, true))
    )

    @Test
    fun forecastSumsFuelAverageAndPlannedObligationsForNextMonth() {
        val today = LocalDate.of(2026, 11, 22)
        val entries = listOf(
            fuel(LocalDate.of(2026, 11, 10).toEpochDay(), 20000L),
            fuel(LocalDate.of(2026, 10, 10).toEpochDay(), 30000L),
            fuel(LocalDate.of(2026, 9, 10).toEpochDay(), 10000L),
            policy(LocalDate.of(2026, 10, 28).toEpochDay(), 100000L, LocalDate.of(2026, 12, 10).toEpochDay())
        )

        val forecast = ForecastCalculator.compute(entries, today)

        assertEquals(20000L, forecast.fuelGrosze)
        assertEquals(100000L, forecast.plannedGrosze)
        assertEquals(120000L, forecast.totalGrosze)
    }

    @Test
    fun forecastExcludesObligationsOutsideNextMonth() {
        val today = LocalDate.of(2026, 11, 22)
        val entries = listOf(
            fuel(LocalDate.of(2026, 11, 10).toEpochDay(), 20000L),
            policy(LocalDate.of(2026, 10, 28).toEpochDay(), 100000L, LocalDate.of(2026, 11, 30).toEpochDay())
        )

        val forecast = ForecastCalculator.compute(entries, today)

        assertEquals(20000L, forecast.fuelGrosze)
        assertEquals(0L, forecast.plannedGrosze)
    }
}
