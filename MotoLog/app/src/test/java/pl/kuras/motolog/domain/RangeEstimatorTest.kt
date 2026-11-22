package pl.kuras.motolog.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.kuras.motolog.domain.logic.ConsumptionWindow
import pl.kuras.motolog.domain.logic.RangeEstimator
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.EntryType
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.PowerSource
import pl.kuras.motolog.domain.model.RefuelingDetail
import pl.kuras.motolog.domain.model.Vehicle

class RangeEstimatorTest {

    private val vehicle = Vehicle(
        id = 1L,
        make = "Toyota",
        model = "RAV4 PHEV",
        plate = "RZ 2PH",
        year = 2021,
        initialOdometer = 1000L,
        photoPath = null,
        sources = listOf(
            PowerSource(1L, 1L, FuelKind.PETROL_95, 55.0, 6.5),
            PowerSource(2L, 1L, FuelKind.ELECTRIC, 14.0, 18.0)
        )
    )

    private fun entry(id: Long, date: Long, odo: Long, sourceId: Long, amount: Double) = Entry(
        id = id,
        vehicleId = 1L,
        type = EntryType.REFUELING,
        date = date,
        odometer = odo,
        cost = 100L,
        note = null,
        refueling = RefuelingDetail(sourceId, amount, 0L, true, false)
    )

    @Test
    fun rangesPerSourceAndCombined() {
        val entries = listOf(
            entry(1, 100, 1000, 1, 40.0),
            entry(2, 110, 1500, 1, 35.0),
            entry(3, 120, 2000, 1, 30.0),
            entry(4, 100, 1000, 2, 10.0),
            entry(5, 110, 1200, 2, 9.0),
            entry(6, 120, 1400, 2, 8.0)
        )
        val summary = RangeEstimator.summarize(vehicle, entries, ConsumptionWindow.ALL)
        val petrol = summary.perSource.first { it.kind == FuelKind.PETROL_95 }
        val electric = summary.perSource.first { it.kind == FuelKind.ELECTRIC }

        assertEquals(6.5, petrol.average!!, 0.001)
        assertEquals(55.0 / 6.5 * 100.0, petrol.rangeKm!!, 0.01)
        // pojazd dwuzrodlowy -> referencyjne 18 kWh/100 z profilu zamiast historii mieszanej
        assertEquals(18.0, electric.average!!, 0.001)
        assertEquals(petrol.rangeKm!! + electric.rangeKm!!, summary.totalKm, 0.01)
        assertEquals(300.0 / 600.0, summary.alternativeShare!!, 0.001)
        assertEquals(FuelKind.ELECTRIC, summary.alternativeKind)
    }

    @Test
    fun reservePetrolFallsBackToDefaultConsumption() {
        val phev = vehicle.copy(
            id = 3L,
            sources = listOf(
                PowerSource(5L, 3L, FuelKind.PETROL_95, 55.0, 0.0),
                PowerSource(6L, 3L, FuelKind.ELECTRIC, 14.0, 0.0)
            )
        )
        val entries = listOf(
            Entry(20L, 3L, EntryType.REFUELING, 100, 1000L, 100L, null, RefuelingDetail(5L, 2.0, 0L, true, false)),
            Entry(21L, 3L, EntryType.REFUELING, 110, 2000L, 100L, null, RefuelingDetail(5L, 2.0, 0L, true, false))
        )
        val summary = RangeEstimator.summarize(phev, entries, ConsumptionWindow.ALL)
        val petrol = summary.perSource.first { it.kind == FuelKind.PETROL_95 }
        // historyczne 2 l/100 jest niemiarodajne; bez zadeklarowanego zuzycia uzywamy 7.0
        assertEquals(7.0, petrol.average!!, 0.001)
        assertEquals(55.0 / 7.0 * 100.0, petrol.rangeKm!!, 0.01)
    }

    @Test
    fun newMultiSourceVehicleWithoutHistoryHasNoRange() {
        val empty = RangeEstimator.summarize(vehicle, emptyList(), ConsumptionWindow.LAST_THREE)
        assertTrue(empty.perSource.all { it.rangeKm == null })
        assertEquals(0.0, empty.totalKm, 0.001)
        assertNull(empty.alternativeShare)
    }

    @Test
    fun windowChangesRangeForMultiSourceVehicle() {
        val phev = vehicle.copy(
            id = 5L,
            sources = listOf(
                PowerSource(11L, 5L, FuelKind.PETROL_95, 55.0, 6.5),
                PowerSource(12L, 5L, FuelKind.ELECTRIC, 14.0, 18.0)
            )
        )
        val entries = listOf(
            Entry(30L, 5L, EntryType.REFUELING, 100, 1000L, 100L, null, RefuelingDetail(11L, 40.0, 0L, true, false)),
            Entry(31L, 5L, EntryType.REFUELING, 110, 1500L, 100L, null, RefuelingDetail(11L, 50.0, 0L, true, false)),
            Entry(32L, 5L, EntryType.REFUELING, 120, 2000L, 100L, null, RefuelingDetail(11L, 30.0, 0L, true, false)),
            Entry(33L, 5L, EntryType.REFUELING, 130, 2500L, 100L, null, RefuelingDetail(11L, 30.0, 0L, true, false)),
            Entry(34L, 5L, EntryType.REFUELING, 140, 3000L, 100L, null, RefuelingDetail(11L, 45.0, 0L, true, false))
        )
        val last = RangeEstimator.summarize(phev, entries, ConsumptionWindow.LAST)
        val all = RangeEstimator.summarize(phev, entries, ConsumptionWindow.ALL)
        // ostatni cykl byl "gorszy" (9 l/100) niz srednia, wiec zasieg musi sie roznic
        assertTrue(last.totalKm < all.totalKm)
        assertTrue(last.totalKm > 0.0 && all.totalKm > 0.0)
        assertTrue(last.totalKm < 2000.0 && all.totalKm < 2000.0)
    }

    @Test
    fun singleSourceWithoutHistoryHasNoRange() {
        val petrolOnly = vehicle.copy(
            id = 4L,
            sources = listOf(PowerSource(9L, 4L, FuelKind.PETROL_95, 55.0, 0.0))
        )
        val summary = RangeEstimator.summarize(petrolOnly, emptyList(), ConsumptionWindow.ALL)
        val petrol = summary.perSource.first { it.kind == FuelKind.PETROL_95 }
        assertNull(petrol.average)
        assertNull(petrol.rangeKm)
        assertNull(summary.alternativeShare)
    }

    @Test
    fun lpgVehicleCountsSeparateRangeAndShare() {
        val lpgVehicle = Vehicle(
            id = 2L,
            make = "Skoda",
            model = "Octavia 1.6 LPG",
            plate = "RZ 8LPG",
            year = 2019,
            initialOdometer = 1000L,
            photoPath = null,
            sources = listOf(
                PowerSource(3L, 2L, FuelKind.PETROL_95, 50.0, 8.0),
                PowerSource(4L, 2L, FuelKind.LPG, 42.0, 0.0)
            )
        )
        val entries = listOf(
            // benzyna: rzadkie tankowania, srednio 8 l/100
            Entry(1L, 2L, EntryType.REFUELING, 100, 1000L, 100L, null, RefuelingDetail(3L, 40.0, 0L, true, false)),
            Entry(2L, 2L, EntryType.REFUELING, 200, 1700L, 100L, null, RefuelingDetail(3L, 56.0, 0L, true, false)),
            // LPG: czeste tankowania, srednio 11 l/100
            Entry(3L, 2L, EntryType.REFUELING, 100, 1000L, 100L, null, RefuelingDetail(4L, 55.0, 0L, true, false)),
            Entry(6L, 2L, EntryType.REFUELING, 110, 1500L, 100L, null, RefuelingDetail(4L, 55.0, 0L, true, false)),
            Entry(7L, 2L, EntryType.REFUELING, 150, 2000L, 100L, null, RefuelingDetail(4L, 55.0, 0L, true, false)),
            Entry(8L, 2L, EntryType.REFUELING, 250, 3000L, 100L, null, RefuelingDetail(3L, 104.0, 0L, true, false))
        )
        val summary = RangeEstimator.summarize(lpgVehicle, entries, ConsumptionWindow.ALL)
        val petrol = summary.perSource.first { it.kind == FuelKind.PETROL_95 }
        val lpg = summary.perSource.first { it.kind == FuelKind.LPG }

        assertEquals(8.0, petrol.average!!, 0.001)
        assertEquals(50.0 / 8.0 * 100.0, petrol.rangeKm!!, 0.01)
        assertEquals(11.0, lpg.average!!, 0.001)
        assertEquals(42.0 / 11.0 * 100.0, lpg.rangeKm!!, 0.01)
        assertEquals(petrol.rangeKm!! + lpg.rangeKm!!, summary.totalKm, 0.01)
        assertEquals(FuelKind.LPG, summary.alternativeKind)
        // LPG przejechane 1000 km z calkowitych 2000 km
        assertEquals(0.5, summary.alternativeShare!!, 0.001)
    }
}
