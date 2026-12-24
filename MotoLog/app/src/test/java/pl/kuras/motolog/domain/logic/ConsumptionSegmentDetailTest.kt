package pl.kuras.motolog.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.EntryType
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.PowerSource
import pl.kuras.motolog.domain.model.RefuelingInfo
import pl.kuras.motolog.domain.model.Vehicle

class ConsumptionSegmentDetailTest {

    private val petrol = PowerSource(id = 1L, vehicleId = 10L, kind = FuelKind.PETROL_95, tankCapacity = 50.0)
    private val lpg = PowerSource(id = 2L, vehicleId = 10L, kind = FuelKind.LPG, tankCapacity = 40.0)
    private val vehicle = Vehicle(
        id = 10L,
        make = "Skoda",
        model = "Octavia",
        plate = "RZ 1234",
        year = 2020,
        sources = listOf(petrol, lpg)
    )

    private fun refuel(
        id: Long,
        sourceId: Long,
        odo: Long,
        date: Long,
        amount: Double,
        cost: Long,
        full: Boolean = true
    ) = Entry(
        id = id,
        vehicleId = 10L,
        type = EntryType.REFUELING,
        date = date,
        odometer = odo,
        cost = cost,
        note = null,
        refueling = RefuelingInfo(sourceId, amount, unitPrice = (cost / amount).toLong(), full = full, skippedPrevious = false)
    )

    @Test
    fun showsOtherSourceOnlyWhenStrictlyInsideOdometerRange() {
        val entries = listOf(
            refuel(1, petrol.id, 300, 10, 40.0, 24000, full = true),
            refuel(2, lpg.id, 200, 5, 30.0, 9000, full = true),
            refuel(3, lpg.id, 400, 15, 25.0, 7500, full = true),
            refuel(4, petrol.id, 500, 20, 14.0, 8400, full = true),
            refuel(5, lpg.id, 600, 25, 28.0, 8400, full = true)
        )
        val point = ConsumptionPoint(
            entryId = 4,
            date = 20,
            odometer = 500,
            consumption = 7.0,
            fromDate = 10,
            distanceKm = 200,
            amount = 14.0,
            fromOdometer = 300
        )

        val detail = ConsumptionSegmentCalculator.build(vehicle, entries, point)!!
        assertEquals(listOf(4L), detail.entries.map { it.id })
        assertEquals(8400L, detail.totalCost)
        assertEquals(0.42, detail.costPerKm!!, 0.001)
        assertEquals(1, detail.otherSources.size)
        assertEquals(listOf(3L), detail.otherSources.first().entries.map { it.id })
        assertEquals(25.0, detail.otherSources.first().totalAmount, 0.001)
        assertEquals(7500L, detail.otherSources.first().totalCost)
        // LPG full-to-full 200->400 completed at 400 inside (300, 500]
        assertEquals(12.5, detail.otherSources.first().averageConsumption!!, 0.001)
    }

    @Test
    fun hidesOtherSourceWhenOutsideOdometerRange() {
        val entries = listOf(
            refuel(1, petrol.id, 300, 10, 40.0, 24000, full = true),
            refuel(2, lpg.id, 200, 5, 30.0, 9000, full = true),
            refuel(3, petrol.id, 500, 20, 14.0, 8400, full = true),
            refuel(4, lpg.id, 600, 25, 28.0, 8400, full = true)
        )
        val point = ConsumptionPoint(
            entryId = 3,
            date = 20,
            odometer = 500,
            consumption = 7.0,
            fromDate = 10,
            distanceKm = 200,
            amount = 14.0,
            fromOdometer = 300
        )

        val detail = ConsumptionSegmentCalculator.build(vehicle, entries, point)!!
        assertTrue(detail.otherSources.isEmpty())
    }

    @Test
    fun singleOtherSourceFillInsideRangeShowsAmountAndCostWithoutFakeConsumption() {
        val entries = listOf(
            refuel(1, petrol.id, 300, 10, 40.0, 24000, full = true),
            refuel(2, lpg.id, 400, 15, 20.0, 6000, full = true),
            refuel(3, petrol.id, 500, 20, 14.0, 8400, full = true)
        )
        val point = ConsumptionPoint(
            entryId = 3,
            date = 20,
            odometer = 500,
            consumption = 7.0,
            fromDate = 10,
            distanceKm = 200,
            amount = 14.0,
            fromOdometer = 300
        )

        val detail = ConsumptionSegmentCalculator.build(vehicle, entries, point)!!
        assertEquals(1, detail.otherSources.size)
        val other = detail.otherSources.first()
        assertEquals(20.0, other.totalAmount, 0.001)
        assertEquals(6000L, other.totalCost)
        assertNull(other.averageConsumption)
        assertNull(other.costPerKm)
    }

    @Test
    fun includesPartialPrimaryRefillsInsideSegment() {
        val entries = listOf(
            refuel(1, petrol.id, 1000, 1, 50.0, 30000, full = true),
            refuel(2, petrol.id, 1200, 5, 10.0, 6000, full = false),
            refuel(3, petrol.id, 1500, 10, 25.0, 15000, full = true)
        )
        val point = ConsumptionPoint(
            entryId = 3,
            date = 10,
            odometer = 1500,
            consumption = 7.0,
            fromDate = 1,
            distanceKm = 500,
            amount = 35.0,
            fromOdometer = 1000
        )

        val detail = ConsumptionSegmentCalculator.build(vehicle, entries, point)!!
        assertEquals(listOf(2L, 3L), detail.entries.map { it.id })
        assertEquals(21000L, detail.totalCost)
        assertEquals(0.42, detail.costPerKm!!, 0.001)
    }
}
