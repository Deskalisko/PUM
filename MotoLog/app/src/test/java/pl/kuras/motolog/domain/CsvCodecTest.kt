package pl.kuras.motolog.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.kuras.motolog.domain.logic.CsvCodec
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.EntryType
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.PowerSource
import pl.kuras.motolog.domain.model.RefuelingDetail
import pl.kuras.motolog.domain.model.Vehicle

class CsvCodecTest {

    @Test
    fun exportThenParseRoundTripsCoreFields() {
        val source = PowerSource(1L, 1L, FuelKind.PETROL_95, 50.0, 7.0)
        val vehicle = Vehicle(1L, "Toyota", "Corolla", "RZ 1KT", 2020, 1000L, null, listOf(source))
        val entry = Entry(
            id = 1L, vehicleId = 1L, type = EntryType.REFUELING, date = 19000L,
            odometer = 1200L, cost = 25000L, note = "test; z przecinkiem",
            refueling = RefuelingDetail(1L, 30.0, 833L, true, false)
        )

        val csv = CsvCodec.export(listOf(vehicle), listOf(entry))
        val rows = CsvCodec.parse(csv)

        assertEquals(1, rows.size)
        assertEquals("Toyota", rows[0]["make"])
        assertEquals("RZ 1KT", rows[0]["plate"])
        assertEquals("REFUELING", rows[0]["type"])
        assertEquals("25000", rows[0]["cost"])
        assertEquals("test; z przecinkiem", rows[0]["note"])
        assertEquals("PETROL_95", rows[0]["source_kind"])
        assertTrue(csv.contains("plate"))
    }

    @Test
    fun parseEmptyTextReturnsNoRows() {
        assertTrue(CsvCodec.parse("").isEmpty())
    }
}
