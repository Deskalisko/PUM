package pl.kuras.motolog.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.kuras.motolog.domain.logic.CsvCodec
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.EntryType
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.domain.model.ExpenseDetail
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.PolicyInfo
import pl.kuras.motolog.domain.model.PowerSource
import pl.kuras.motolog.domain.model.RefuelingDetail
import pl.kuras.motolog.domain.model.Reminder
import pl.kuras.motolog.domain.model.Vehicle

class CsvRoundTripTest {

    @Test
    fun exportThenParseKeepsAllValues() {
        val source = PowerSource(7L, 1L, FuelKind.PETROL_95, 50.0, 7.2)
        val vehicle = Vehicle(1L, "Toyota", "Corolla 1.6", "RZ 1KT", 2020, 150000L, null, listOf(source))
        val fuel = Entry(
            id = 10L, vehicleId = 1L, type = EntryType.REFUELING, date = 20500L, odometer = 150560L,
            cost = 26000L, note = "Miasto; test\nlinia",
            refueling = RefuelingDetail(7L, 40.3, 645L, full = true, skippedPrevious = false)
        )
        val insurance = Entry(
            id = 11L, vehicleId = 1L, type = EntryType.EXPENSE, date = 20510L, odometer = 150600L,
            cost = 168000L, note = "Polisa",
            expense = ExpenseDetail(
                category = ExpenseCategory.INSURANCE,
                name = "Polisa OC/AC",
                policy = PolicyInfo("PZU", "PZU/2026/00123", 20900L, false)
            ),
            reminders = listOf(Reminder(1L, 11L, "Polisa – 7 dni przed końcem", 20893L, "09:00"))
        )

        val text = CsvCodec.export(listOf(vehicle), listOf(fuel, insurance))
        val rows = CsvCodec.parse(text)

        assertEquals(2, rows.size)
        val fuelRow = rows.first { it.getValue("type") == "REFUELING" }
        assertEquals("Toyota", fuelRow.getValue("make"))
        assertEquals("RZ 1KT", fuelRow.getValue("plate"))
        assertEquals("150000", fuelRow.getValue("initial_odometer"))
        assertEquals("20500", fuelRow.getValue("date"))
        assertEquals("150560", fuelRow.getValue("odometer"))
        assertEquals("26000", fuelRow.getValue("cost"))
        assertEquals("Miasto; test\nlinia", fuelRow.getValue("note"))
        assertEquals("PETROL_95", fuelRow.getValue("source_kind"))
        assertEquals("40.3", fuelRow.getValue("amount"))
        assertEquals("645", fuelRow.getValue("unit_price"))
        assertEquals("50.0", fuelRow.getValue("source_capacity"))
        assertEquals("7.2", fuelRow.getValue("source_consumption"))
        assertEquals("true", fuelRow.getValue("full"))
        assertEquals("false", fuelRow.getValue("skipped_previous"))
        assertEquals("10", fuelRow.getValue("entry_id"))

        val insuranceRow = rows.first { it.getValue("category") == "INSURANCE" }
        assertEquals("11", insuranceRow.getValue("entry_id"))
        assertEquals("20900", insuranceRow.getValue("valid_until"))
        assertEquals("false", insuranceRow.getValue("annual"))
        assertEquals("PZU", insuranceRow.getValue("insurer"))
        assertEquals("PZU/2026/00123", insuranceRow.getValue("policy_number"))
        assertEquals("Polisa OC/AC", insuranceRow.getValue("name"))
        assertEquals("Polisa – 7 dni przed końcem~20893~09:00", insuranceRow.getValue("reminders"))
    }

    @Test
    fun exportHeaderMatchesImporterExpectations() {
        val vehicle = Vehicle(1L, "Toyota", "Corolla", "RZ 1KT", 2020, 1L, null, listOf(PowerSource(1L, 1L, FuelKind.PETROL_95, 50.0, 7.0)))
        val text = CsvCodec.export(listOf(vehicle), emptyList())
        assertTrue(text.startsWith(CsvCodec.HEADER.joinToString(";") + "\n"))
        assertEquals(CsvCodec.HEADER.size, text.trim().split(";").size)
    }
}
