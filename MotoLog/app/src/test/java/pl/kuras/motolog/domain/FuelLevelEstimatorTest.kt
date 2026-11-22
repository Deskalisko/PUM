package pl.kuras.motolog.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.kuras.motolog.domain.logic.FuelLevelEstimator
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.EntryType
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.PowerSource
import pl.kuras.motolog.domain.model.RefuelingDetail
import pl.kuras.motolog.domain.model.Vehicle

class FuelLevelEstimatorTest {

    private val vehicle = Vehicle(
        id = 1L,
        make = "Toyota",
        model = "Corolla",
        plate = "RZ 1TEST",
        year = 2020,
        initialOdometer = 0L,
        photoPath = null,
        sources = listOf(PowerSource(1L, 1L, FuelKind.PETROL_95, 50.0, 0.0))
    )

    private fun fill(id: Long, date: Long, odometer: Long, amount: Double) = Entry(
        id = id,
        vehicleId = 1L,
        type = EntryType.REFUELING,
        date = date,
        odometer = odometer,
        cost = 0L,
        note = null,
        refueling = RefuelingDetail(1L, amount, 0L, true, false)
    )

    @Test
    fun estimatesLowerFuelAndRangeAfterDaysWithoutEntry() {
        val entries = listOf(
            fill(1, 0, 0, 40.0),
            fill(2, 5, 500, 40.0)
        )
        val justAfterFill = FuelLevelEstimator.estimate(vehicle, entries, todayEpochDay = 5)
        val twoDaysLater = FuelLevelEstimator.estimate(vehicle, entries, todayEpochDay = 7)

        assertEquals(50.0, justAfterFill.perSource.first().remaining, 0.001)
        assertEquals(625.0, justAfterFill.totalRangeKm, 0.01)
        assertEquals(100.0, twoDaysLater.dailyKm, 0.001)
        assertEquals(200.0, twoDaysLater.projectedKm, 0.001)
        assertEquals(34.0, twoDaysLater.perSource.first().remaining, 0.001)
        assertEquals(425.0, twoDaysLater.totalRangeKm, 0.01)
        assertTrue(twoDaysLater.gauge < justAfterFill.gauge)
    }

    @Test
    fun partialRefuelAddsFuelToEstimate() {
        val entries = listOf(
            fill(1, 0, 0, 40.0),
            fill(2, 5, 500, 40.0),
            // dolewka od polowy do pelna, zapisana jako niepelne tankowanie
            Entry(
                id = 3L,
                vehicleId = 1L,
                type = EntryType.REFUELING,
                date = 6,
                odometer = 600L,
                cost = 0L,
                note = null,
                refueling = RefuelingDetail(1L, 10.0, 0L, false, false)
            )
        )
        val estimate = FuelLevelEstimator.estimate(vehicle, entries, todayEpochDay = 7)
        // 50 l - (200 km * 8/100) + 10 l dolewki = 44 l
        assertEquals(44.0, estimate.perSource.first().remaining, 0.001)
    }

    @Test
    fun emptyHistoryHasNoFuelLevel() {
        val estimate = FuelLevelEstimator.estimate(vehicle, emptyList(), todayEpochDay = 100)
        assertTrue(estimate.perSource.isEmpty())
        assertEquals(0.0, estimate.totalRangeKm, 0.001)
        assertEquals(0f, estimate.gauge, 0.001f)
    }
}
