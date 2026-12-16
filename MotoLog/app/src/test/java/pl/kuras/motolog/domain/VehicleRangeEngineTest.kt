package pl.kuras.motolog.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.kuras.motolog.domain.logic.ConsumptionWindow
import pl.kuras.motolog.domain.logic.RangeMode
import pl.kuras.motolog.domain.logic.RangeStatus
import pl.kuras.motolog.domain.logic.VehicleRangeEngine
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.EntryType
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.PowerSource
import pl.kuras.motolog.domain.model.RefuelingDetail
import pl.kuras.motolog.domain.model.Vehicle

class VehicleRangeEngineTest {

    private fun refuel(
        id: Long,
        date: Long,
        odo: Long,
        sourceId: Long,
        amount: Double,
        full: Boolean = true,
        skipped: Boolean = false
    ) = Entry(
        id = id,
        vehicleId = 1L,
        type = EntryType.REFUELING,
        date = date,
        odometer = odo,
        cost = 1000L,
        note = null,
        refueling = RefuelingDetail(sourceId, amount, 0L, full, skipped)
    )

    @Test
    fun phev_twoPhaseBalance_separatesEvAndPetrolAcrossAllScenarios() {
        val rav4 = Vehicle(
            id = 1L,
            make = "Toyota",
            model = "RAV4 PHEV",
            plate = "RZ 2PH",
            year = 2024,
            initialOdometer = 10000L,
            photoPath = null,
            sources = listOf(
                PowerSource(1L, 1L, FuelKind.ELECTRIC, 14.5, 0.0),
                PowerSource(2L, 1L, FuelKind.PETROL_95, 55.0, 0.0)
            )
        )
        val entries = listOf(
            refuel(1, 1, 10000, 2, 55.0),
            refuel(2, 1, 10000, 1, 14.5),
            refuel(3, 3, 10068, 1, 12.24),
            refuel(4, 5, 10140, 1, 13.32),
            refuel(5, 7, 10205, 1, 11.38),
            refuel(6, 9, 10625, 2, 24.48),
            refuel(7, 9, 10625, 1, 14.50),
            refuel(8, 11, 10695, 1, 12.60),
            refuel(9, 13, 10769, 1, 13.69),
            refuel(10, 15, 10835, 1, 11.88),
            refuel(11, 17, 11355, 2, 31.24),
            refuel(12, 17, 11355, 1, 14.50),
            refuel(13, 19, 11427, 1, 12.96),
            refuel(14, 21, 11495, 1, 12.58),
            refuel(15, 22, 11495, 2, 1.0)
        )

        val atHalfBattery = VehicleRangeEngine.evaluate(rav4, entries, 11535L, ConsumptionWindow.LAST_THREE)
        assertEquals(RangeMode.PHEV, atHalfBattery.mode)
        assertEquals(RangeStatus.NORMAL, atHalfBattery.status)
        val evHalf = atHalfBattery.perSource.first { it.kind == FuelKind.ELECTRIC }
        val pbHalf = atHalfBattery.perSource.first { it.kind == FuelKind.PETROL_95 }
        assertEquals(55.0, pbHalf.remaining, 0.01)
        assertTrue(evHalf.remaining in 6.5..8.0)

        val after700km = VehicleRangeEngine.evaluate(rav4, entries, 12195L, ConsumptionWindow.LAST_THREE)
        assertEquals(RangeStatus.BATTERY_EMPTY_ON_FUEL, after700km.status)
        val ev700 = after700km.perSource.first { it.kind == FuelKind.ELECTRIC }
        val pb700 = after700km.perSource.first { it.kind == FuelKind.PETROL_95 }
        assertEquals(0.0, ev700.remaining, 0.001)
        assertTrue(pb700.remaining in 8.0..13.0)
        assertTrue(after700km.totalRemainingKm in 120.0..180.0)
    }

    @Test
    fun phev_evOnlyHistory_doesNotGuessPetrolConsumption() {
        val rav4 = Vehicle(
            id = 1L,
            make = "Toyota",
            model = "RAV4 PHEV",
            plate = "RZ 2PH",
            year = 2024,
            initialOdometer = 1000L,
            photoPath = null,
            sources = listOf(
                PowerSource(1L, 1L, FuelKind.ELECTRIC, 14.5, 0.0),
                PowerSource(2L, 1L, FuelKind.PETROL_95, 55.0, 0.0)
            )
        )
        val entries = listOf(
            refuel(1, 1, 1000, 1, 14.5),
            refuel(2, 3, 1070, 1, 12.6),
            refuel(3, 5, 1140, 1, 12.6)
        )
        val snap = VehicleRangeEngine.evaluate(rav4, entries, 1175L, ConsumptionWindow.LAST_THREE)
        val ev = snap.perSource.first { it.kind == FuelKind.ELECTRIC }
        val pb = snap.perSource.first { it.kind == FuelKind.PETROL_95 }
        assertEquals(18.0, ev.average!!, 0.01)
        assertNull(pb.average)
        assertNull(pb.rangeKm)
    }

    @Test
    fun phev_supportsLowEcoEvConsumption8to9Kwh() {
        val phev = Vehicle(
            id = 1L,
            make = "Kia",
            model = "Niro PHEV",
            plate = "RZ 10",
            year = 2023,
            initialOdometer = 0L,
            photoPath = null,
            sources = listOf(
                PowerSource(1L, 1L, FuelKind.ELECTRIC, 11.1, 0.0),
                PowerSource(2L, 1L, FuelKind.PETROL_95, 42.0, 0.0)
            )
        )
        val entries = listOf(
            refuel(1, 1, 0, 1, 11.1),
            refuel(2, 3, 100, 1, 8.5)
        )
        val snap = VehicleRangeEngine.evaluate(phev, entries, 100L, ConsumptionWindow.LAST)
        val ev = snap.perSource.first { it.kind == FuelKind.ELECTRIC }
        assertEquals(8.5, ev.average!!, 0.01)
    }

    @Test
    fun phev_twoChargesSameDay_picksHigherOdometer() {
        val phev = Vehicle(
            id = 1L,
            make = "Toyota",
            model = "RAV4 PHEV",
            plate = "RZ 2PH",
            year = 2024,
            initialOdometer = 1000L,
            photoPath = null,
            sources = listOf(
                PowerSource(1L, 1L, FuelKind.ELECTRIC, 14.5, 0.0),
                PowerSource(2L, 1L, FuelKind.PETROL_95, 55.0, 0.0)
            )
        )
        val entries = listOf(
            refuel(1, 10, 1000, 1, 14.5),
            refuel(2, 12, 1070, 1, 12.6),
            refuel(3, 12, 1140, 1, 12.6)
        )
        val snap = VehicleRangeEngine.evaluate(phev, entries, 1150L, ConsumptionWindow.LAST_THREE)
        val ev = snap.perSource.first { it.kind == FuelKind.ELECTRIC }
        assertEquals(1140L, ev.lastFullOdometer)
        assertTrue(ev.rangeKm!! > 60.0)
    }

    @Test
    fun lpgHybrid_twoPhase_usesUsableTankAndWarmupPetrol() {
        val octavia = Vehicle(
            id = 2L,
            make = "Skoda",
            model = "Octavia LPG",
            plate = "RZ 8LPG",
            year = 2019,
            initialOdometer = 50000L,
            photoPath = null,
            sources = listOf(
                PowerSource(1L, 2L, FuelKind.LPG, 48.0, 0.0),
                PowerSource(2L, 2L, FuelKind.PETROL_95, 50.0, 0.0)
            )
        )
        val entries = listOf(
            refuel(1, 1, 50000, 2, 50.0),
            refuel(2, 1, 50000, 1, 39.0),
            refuel(3, 5, 50380, 1, 38.0),
            refuel(4, 9, 50750, 1, 38.8),
            refuel(5, 13, 51130, 1, 37.6),
            refuel(6, 13, 51130, 2, 12.4),
            refuel(7, 17, 51510, 1, 38.4)
        )
        val atZero = VehicleRangeEngine.evaluate(octavia, entries, 51510L, ConsumptionWindow.LAST_THREE)
        assertEquals(RangeMode.LPG_HYBRID, atZero.mode)
        assertEquals(RangeStatus.NORMAL, atZero.status)
        val lpg0 = atZero.perSource.first { it.kind == FuelKind.LPG }
        val pb0 = atZero.perSource.first { it.kind == FuelKind.PETROL_95 }
        assertEquals(39.0, lpg0.effectiveCapacity, 0.01)
        assertEquals(1.10, pb0.warmupAverage!!, 0.05)

        val afterLpgEmpty = VehicleRangeEngine.evaluate(octavia, entries, 52010L, ConsumptionWindow.LAST_THREE)
        assertEquals(RangeStatus.LPG_EMPTY_ON_PETROL, afterLpgEmpty.status)
        val lpg500 = afterLpgEmpty.perSource.first { it.kind == FuelKind.LPG }
        assertEquals(0.0, lpg500.remaining, 0.001)
        assertTrue(afterLpgEmpty.totalRemainingKm in 340.0..420.0)
    }
}
