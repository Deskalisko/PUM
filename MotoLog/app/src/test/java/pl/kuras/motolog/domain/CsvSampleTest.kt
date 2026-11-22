package pl.kuras.motolog.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.kuras.motolog.domain.logic.CsvCodec
import pl.kuras.motolog.domain.model.EntryType
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.Recurrence
import pl.kuras.motolog.domain.model.ServiceCategory
import java.time.LocalDate

class CsvSampleTest {

    private fun rows(): List<Map<String, String>> {
        val stream = javaClass.classLoader!!.getResourceAsStream("motolog_sample.csv")
            ?: error("missing motolog_sample.csv")
        return CsvCodec.parse(stream.bufferedReader().use { it.readText() })
    }

    @Test
    fun parsesAllRowsAndEnums() {
        val rows = rows()
        assertEquals(44, rows.size)
        rows.forEach { row ->
            EntryType.valueOf(row.getValue("type"))
            row.getValue("date").toLong()
            row.getValue("cost").toLong()
            if (row.getValue("type") == "REFUELING") {
                FuelKind.valueOf(row.getValue("source_kind"))
                row.getValue("amount").toDouble()
                row.getValue("unit_price").toLong()
                assertTrue(row.getValue("full").toBoolean())
            } else {
                ExpenseCategory.valueOf(row.getValue("category"))
                row.getValue("category").let {
                    if (it == "SERVICE") ServiceCategory.valueOf(row.getValue("service_category"))
                    if (it == "LEASING") Recurrence.valueOf(row.getValue("recurrence"))
                }
            }
        }
    }

    @Test
    fun vehicleDataIsConsistent() {
        val rows = rows()
        assertTrue(rows.all { it.getValue("plate") == "RZ 1KT" })
        assertTrue(rows.all { it.getValue("make") == "Toyota" })
        assertTrue(rows.all { it.getValue("initial_odometer") == "150000" })
        assertTrue(rows.all { it.getValue("source_kind").let { k -> k.isEmpty() || k == "PETROL_95" } })
    }

    @Test
    fun countsMatchExpectedHistory() {
        val rows = rows()
        assertEquals(24, rows.count { it.getValue("type") == "REFUELING" })
        assertEquals(20, rows.count { it.getValue("type") == "EXPENSE" })
        assertEquals(12, rows.count { it.getValue("category") == "LEASING" })
        assertEquals(1, rows.count { it.getValue("category") == "INSURANCE" })
        assertEquals(1, rows.count { it.getValue("category") == "INSPECTION" })
        assertEquals(3, rows.count { it.getValue("category") == "SERVICE" })
        assertEquals(3, rows.count { it.getValue("category") == "OTHER" })
    }

    @Test
    fun odometersIncreaseAndCoverTwelveMonths() {
        val rows = rows()
        val fuel = rows.filter { it.getValue("type") == "REFUELING" }
        fuel.zipWithNext().forEach { (a, b) ->
            assertTrue(b.getValue("odometer").toLong() > a.getValue("odometer").toLong())
        }
        val first = LocalDate.ofEpochDay(rows.minOf { it.getValue("date").toLong() })
        val last = LocalDate.ofEpochDay(rows.maxOf { it.getValue("date").toLong() })
        assertEquals(LocalDate.of(2025, 12, 1), first)
        assertEquals(LocalDate.of(2026, 11, 19), last)
    }

    @Test
    fun remindersUseImportFormat() {
        val insurance = rows().first { it.getValue("category") == "INSURANCE" }
        val parts = insurance.getValue("reminders").split("|")
        assertEquals(2, parts.size)
        parts.forEach { part ->
            val pieces = part.split("~")
            assertEquals(3, pieces.size)
            pieces[1].toLong()
        }
    }
}
