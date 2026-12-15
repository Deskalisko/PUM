package pl.kuras.motolog.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.kuras.motolog.domain.logic.ForecastCalculator
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.EntryType
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.domain.model.ExpenseDetail
import pl.kuras.motolog.domain.model.LeasingInfo
import pl.kuras.motolog.domain.model.PolicyInfo
import pl.kuras.motolog.domain.model.Recurrence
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
        assertTrue(forecast.hasRecentFuel)
    }

    @Test
    fun forecastMarksNoRecentFuelWhenOnlyOldRefuelingsExist() {
        val today = LocalDate.of(2026, 11, 22)
        val entries = listOf(
            fuel(LocalDate.of(2026, 6, 15).toEpochDay(), 25000L)
        )

        val forecast = ForecastCalculator.compute(entries, today)

        assertFalse(forecast.hasRecentFuel)
        assertEquals(0L, forecast.fuelGrosze)
    }

    @Test
    fun forecastUsesSingleRefuelingInLast3MonthsAsAverage() {
        val today = LocalDate.of(2026, 11, 22)
        val entries = listOf(
            fuel(LocalDate.of(2026, 10, 5).toEpochDay(), 18500L)
        )

        val forecast = ForecastCalculator.compute(entries, today)

        assertTrue(forecast.hasRecentFuel)
        assertEquals(18500L, forecast.fuelGrosze)
    }

    @Test
    fun forecastIncludesCustomRecurringLeasingAndStopsAtEndDate() {
        val today = LocalDate.of(2026, 11, 22) // nextMonth = 2026-12
        val leasingEvery2Months = Entry(
            id = 1L,
            vehicleId = 1L,
            type = EntryType.EXPENSE,
            date = LocalDate.of(2026, 10, 15).toEpochDay(),
            odometer = null,
            cost = 120000L,
            note = null,
            expense = ExpenseDetail(
                category = ExpenseCategory.LEASING,
                name = "Rata",
                leasing = LeasingInfo(
                    installmentNo = 1,
                    installmentsTotal = null,
                    nextDate = LocalDate.of(2026, 10, 15).toEpochDay(),
                    recurrence = Recurrence.CUSTOM,
                    intervalMonths = 2,
                    endDate = LocalDate.of(2026, 12, 20).toEpochDay()
                )
            )
        )
        val leasingEndedBeforeNextMonth = leasingEvery2Months.copy(
            id = 2L,
            expense = leasingEvery2Months.expense!!.copy(
                leasing = leasingEvery2Months.expense!!.leasing!!.copy(
                    endDate = LocalDate.of(2026, 11, 30).toEpochDay()
                )
            )
        )

        val activeForecast = ForecastCalculator.compute(listOf(leasingEvery2Months), today)
        val endedForecast = ForecastCalculator.compute(listOf(leasingEndedBeforeNextMonth), today)

        assertEquals(120000L, activeForecast.plannedGrosze)
        assertEquals(0L, endedForecast.plannedGrosze)
    }

    @Test
    fun forecastRespects6And12MonthAndCustomFuelWindow() {
        val today = LocalDate.of(2026, 11, 22)
        val oldFuel = fuel(LocalDate.of(2026, 6, 15).toEpochDay(), 30000L) // 5 months ago
        val recentFuel = fuel(LocalDate.of(2026, 10, 5).toEpochDay(), 10000L)

        // 3-month window excludes June
        val w3 = ForecastCalculator.compute(
            listOf(oldFuel, recentFuel),
            today,
            fuelWindowStart = LocalDate.of(2026, 9, 1),
            fuelWindowEnd = today
        )
        assertEquals(10000L, w3.fuelGrosze)

        // 6-month window includes both June and October -> (30000 + 10000) / 2 = 20000
        val w6 = ForecastCalculator.compute(
            listOf(oldFuel, recentFuel),
            today,
            fuelWindowStart = LocalDate.of(2026, 6, 1),
            fuelWindowEnd = today
        )
        assertEquals(20000L, w6.fuelGrosze)

        // Custom window with no entries -> hasRecentFuel = false
        val wCustomEmpty = ForecastCalculator.compute(
            listOf(oldFuel, recentFuel),
            today,
            fuelWindowStart = LocalDate.of(2026, 7, 1),
            fuelWindowEnd = LocalDate.of(2026, 9, 30)
        )
        assertFalse(wCustomEmpty.hasRecentFuel)
        assertEquals(0L, wCustomEmpty.fuelGrosze)
    }
}
