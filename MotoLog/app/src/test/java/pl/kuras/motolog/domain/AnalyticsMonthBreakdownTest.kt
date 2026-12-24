package pl.kuras.motolog.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import pl.kuras.motolog.domain.logic.AnalyticsMonthBreakdown
import pl.kuras.motolog.domain.logic.HistoryCategoryFilter
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.EntryType
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.domain.model.ExpenseDetail
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.PowerSource
import pl.kuras.motolog.domain.model.RefuelingDetail
import pl.kuras.motolog.domain.model.Vehicle
import java.time.LocalDate
import java.time.YearMonth

class AnalyticsMonthBreakdownTest {

    private val v1 = Vehicle(
        id = 1L, make = "Skoda", model = "Octavia", plate = "RZ 1", year = 2019, initialOdometer = 10_000L, photoPath = null,
        sources = listOf(PowerSource(id = 11L, vehicleId = 1L, kind = FuelKind.PETROL_95, capacity = 50.0, consumption = 7.0))
    )
    private val v2 = Vehicle(
        id = 2L, make = "Toyota", model = "RAV4", plate = "RZ 2", year = 2024, initialOdometer = 5_000L, photoPath = null,
        sources = listOf(PowerSource(id = 21L, vehicleId = 2L, kind = FuelKind.ELECTRIC, capacity = 18.0, consumption = 20.0))
    )

    @Test
    fun computesTotalsDiffFuelConsumptionVehiclesAndCategories() {
        val entries = listOf(
            // Previous month (September 2026) — also anchors consumption for October!
            Entry(
                id = 1L, vehicleId = 1L, type = EntryType.REFUELING,
                date = LocalDate.of(2026, 9, 25).toEpochDay(), odometer = 10_000L, cost = 20_000L, note = null,
                refueling = RefuelingDetail(sourceId = 11L, amount = 32.0, unitPrice = 625L, full = true, skippedPrevious = false)
            ),
            // October 2026
            Entry(
                id = 2L, vehicleId = 1L, type = EntryType.REFUELING,
                date = LocalDate.of(2026, 10, 10).toEpochDay(), odometer = 10_500L, cost = 21_000L, note = null,
                refueling = RefuelingDetail(sourceId = 11L, amount = 35.0, unitPrice = 600L, full = true, skippedPrevious = false)
            ),
            Entry(
                id = 3L, vehicleId = 1L, type = EntryType.EXPENSE,
                date = LocalDate.of(2026, 10, 12).toEpochDay(), odometer = null, cost = 9_000L, note = null,
                expense = ExpenseDetail(category = ExpenseCategory.SERVICE, name = "Olej")
            ),
            Entry(
                id = 4L, vehicleId = 2L, type = EntryType.REFUELING,
                date = LocalDate.of(2026, 10, 15).toEpochDay(), odometer = 5_100L, cost = 10_000L, note = null,
                refueling = RefuelingDetail(sourceId = 21L, amount = 15.0, unitPrice = 100L, full = true, skippedPrevious = false)
            )
        )

        val oct = YearMonth.of(2026, 10)
        val result = AnalyticsMonthBreakdown.compute(
            scopedEntries = entries,
            vehicles = listOf(v1, v2),
            startEpoch = oct.atDay(1).toEpochDay(),
            endEpoch = oct.atEndOfMonth().toEpochDay(),
            isSingleMonth = true
        )

        assertEquals(40_000L, result.totalCost)
        assertEquals(3, result.entryCount)
        assertEquals(20_000L, result.previousPeriodCost)
        assertEquals(100, result.diffPercent)
        assertEquals(2, result.refuelCount)
        assertEquals(31_000L, result.fuelTotalCost)

        // Petrol avg consumption anchored from Sep 25 (35 l / 500 km = 7.0 l/100 km)
        val petrolStats = result.fuelStats.first { it.kind == FuelKind.PETROL_95 }
        assertNotNull(petrolStats.averageConsumption)
        assertEquals(7.0, petrolStats.averageConsumption!!, 0.01)

        // Vehicles sorted descending by cost (v1: 30_000, v2: 10_000)
        assertEquals(listOf(1L, 2L), result.vehicleShares.map { it.vehicle.id })
        assertEquals(listOf(75, 25), result.vehicleShares.map { it.percent })

        // Categories sorted descending by cost (REFUELING: 31_000, SERVICE: 9_000)
        assertEquals(
            listOf(HistoryCategoryFilter.REFUELING, HistoryCategoryFilter.SERVICE),
            result.categoryShares.map { it.filter }
        )
    }

    @Test
    fun diffPercentIsNullWhenPreviousMonthEmpty() {
        val entries = listOf(
            Entry(
                id = 1L, vehicleId = 1L, type = EntryType.EXPENSE,
                date = LocalDate.of(2026, 10, 5).toEpochDay(), odometer = null, cost = 5_000L, note = null,
                expense = ExpenseDetail(category = ExpenseCategory.OTHER, name = "Myjnia")
            )
        )
        val oct = YearMonth.of(2026, 10)
        val result = AnalyticsMonthBreakdown.compute(
            scopedEntries = entries,
            vehicles = listOf(v1),
            startEpoch = oct.atDay(1).toEpochDay(),
            endEpoch = oct.atEndOfMonth().toEpochDay(),
            isSingleMonth = true
        )
        assertEquals(0L, result.previousPeriodCost)
        assertNull(result.diffPercent)
    }
}
