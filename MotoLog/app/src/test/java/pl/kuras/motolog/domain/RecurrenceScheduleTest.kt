package pl.kuras.motolog.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import pl.kuras.motolog.domain.logic.RecurrenceSchedule
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.EntryType
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.domain.model.ExpenseDetail
import pl.kuras.motolog.domain.model.LeasingInfo
import pl.kuras.motolog.domain.model.OtherInfo
import pl.kuras.motolog.domain.model.Recurrence
import pl.kuras.motolog.domain.model.RecurrenceUnit
import java.time.LocalDate

class RecurrenceScheduleTest {

    private fun leasingEntry(
        start: LocalDate,
        recurrence: Recurrence,
        intervalMonths: Int = 1,
        endDate: LocalDate? = null,
        installmentNo: Int? = null,
        installmentsTotal: Int? = null
    ) = Entry(
        id = 1L,
        vehicleId = 1L,
        type = EntryType.EXPENSE,
        date = start.toEpochDay(),
        odometer = null,
        cost = 100000L,
        note = null,
        expense = ExpenseDetail(
            category = ExpenseCategory.LEASING,
            name = "Leasing",
            leasing = LeasingInfo(
                installmentNo = installmentNo,
                installmentsTotal = installmentsTotal,
                nextDate = start.toEpochDay(),
                recurrence = recurrence,
                intervalMonths = intervalMonths,
                endDate = endDate?.toEpochDay()
            )
        )
    )

    @Test
    fun monthlyKeepsAnchorDayWithoutDrift() {
        val entry = leasingEntry(LocalDate.of(2026, 1, 31), Recurrence.MONTHLY)
        val occ = RecurrenceSchedule.occurrencesInRange(
            entry,
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2026, 5, 1)
        )
        assertEquals(
            listOf(
                LocalDate.of(2026, 1, 31),
                LocalDate.of(2026, 2, 28),
                LocalDate.of(2026, 3, 31),
                LocalDate.of(2026, 4, 30)
            ),
            occ
        )
    }

    @Test
    fun customInterval2And5MonthsRespectEndDate() {
        val every5 = Entry(
            id = 2L,
            vehicleId = 1L,
            type = EntryType.EXPENSE,
            date = LocalDate.of(2026, 1, 10).toEpochDay(),
            odometer = null,
            cost = 50000L,
            note = null,
            expense = ExpenseDetail(
                category = ExpenseCategory.OTHER,
                name = "Abonament",
                other = OtherInfo(
                    nextDate = LocalDate.of(2026, 1, 10).toEpochDay(),
                    recurrence = Recurrence.CUSTOM,
                    intervalMonths = 5,
                    endDate = LocalDate.of(2026, 12, 1).toEpochDay()
                )
            )
        )
        val occ5 = RecurrenceSchedule.occurrencesInRange(
            every5,
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2027, 6, 1)
        )
        assertEquals(
            listOf(
                LocalDate.of(2026, 1, 10),
                LocalDate.of(2026, 6, 10),
                LocalDate.of(2026, 11, 10)
            ),
            occ5
        )
    }

    @Test
    fun installmentsTotalStopsAtLastInstallment() {
        val entry = leasingEntry(
            start = LocalDate.of(2026, 1, 15),
            recurrence = Recurrence.CUSTOM,
            intervalMonths = 2,
            installmentNo = 9,
            installmentsTotal = 10
        )
        val occ = RecurrenceSchedule.occurrencesInRange(
            entry,
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2027, 1, 1)
        )
        assertEquals(
            listOf(LocalDate.of(2026, 1, 15), LocalDate.of(2026, 3, 15)),
            occ
        )
    }

    @Test
    fun nextReminderDatePreservesLeadDaysAndStopsAfterEndDate() {
        val entry = leasingEntry(
            start = LocalDate.of(2026, 1, 15),
            recurrence = Recurrence.CUSTOM,
            intervalMonths = 2,
            endDate = LocalDate.of(2026, 3, 15)
        )
        val firstReminder = LocalDate.of(2026, 1, 8).toEpochDay() // 7 days before 2026-01-15
        val next = RecurrenceSchedule.nextReminderDate(
            entry = entry,
            currentReminderEpochDay = firstReminder,
            today = LocalDate.of(2026, 1, 8),
            strictAfterCurrent = true
        )
        assertEquals(LocalDate.of(2026, 3, 8).toEpochDay(), next)

        val afterLast = RecurrenceSchedule.nextReminderDate(
            entry = entry,
            currentReminderEpochDay = LocalDate.of(2026, 3, 8).toEpochDay(),
            today = LocalDate.of(2026, 3, 8),
            strictAfterCurrent = true
        )
        assertNull(afterLast)
    }

    @Test
    fun weeklyAndMultiYearCyclesWork() {
        val biweekly = Entry(
            id = 3L,
            vehicleId = 1L,
            type = EntryType.EXPENSE,
            date = LocalDate.of(2026, 3, 1).toEpochDay(),
            odometer = null,
            cost = 20000L,
            note = null,
            expense = ExpenseDetail(
                category = ExpenseCategory.OTHER,
                name = "Myjnia",
                other = OtherInfo(
                    nextDate = LocalDate.of(2026, 3, 1).toEpochDay(),
                    recurrence = Recurrence.CUSTOM,
                    intervalMonths = 2,
                    endDate = LocalDate.of(2026, 4, 1).toEpochDay(),
                    intervalUnit = RecurrenceUnit.WEEKS
                )
            )
        )
        assertEquals(
            listOf(
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 3, 15),
                LocalDate.of(2026, 3, 29)
            ),
            RecurrenceSchedule.occurrencesInRange(
                biweekly,
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 5, 1)
            )
        )
        assertEquals("co 2 tyg. · do 01.04.2026", RecurrenceSchedule.describe(biweekly))

        val every2Years = Entry(
            id = 4L,
            vehicleId = 1L,
            type = EntryType.EXPENSE,
            date = LocalDate.of(2026, 1, 10).toEpochDay(),
            odometer = null,
            cost = 50000L,
            note = null,
            expense = ExpenseDetail(
                category = ExpenseCategory.OTHER,
                name = "Przegląd duży",
                other = OtherInfo(
                    nextDate = LocalDate.of(2026, 1, 10).toEpochDay(),
                    recurrence = Recurrence.CUSTOM,
                    intervalMonths = 2,
                    endDate = null,
                    intervalUnit = RecurrenceUnit.YEARS
                )
            )
        )
        assertEquals(
            listOf(LocalDate.of(2026, 1, 10), LocalDate.of(2028, 1, 10)),
            RecurrenceSchedule.occurrencesInRange(
                every2Years,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2029, 1, 1)
            )
        )
        assertEquals("co 2 lata", RecurrenceSchedule.describe(every2Years))
    }

    @Test
    fun activeForForecastKeepsSeparateSeriesWithSameTotal() {
        val lease1 = leasingEntry(
            start = LocalDate.of(2026, 1, 10),
            recurrence = Recurrence.MONTHLY,
            installmentNo = 1,
            installmentsTotal = 24
        ).copy(id = 10L)
        val lease2 = leasingEntry(
            start = LocalDate.of(2026, 2, 10),
            recurrence = Recurrence.MONTHLY,
            installmentNo = 2,
            installmentsTotal = 24
        ).copy(id = 11L)
        val insurancePlan = leasingEntry(
            start = LocalDate.of(2026, 1, 15),
            recurrence = Recurrence.MONTHLY,
            installmentNo = 1,
            installmentsTotal = 24
        ).copy(
            id = 20L,
            expense = ExpenseDetail(
                category = ExpenseCategory.LEASING,
                name = "Raty OC/AC",
                leasing = LeasingInfo(
                    installmentNo = 1,
                    installmentsTotal = 24,
                    nextDate = LocalDate.of(2026, 2, 15).toEpochDay(),
                    recurrence = Recurrence.MONTHLY,
                    intervalMonths = 1
                )
            )
        )

        val active = RecurrenceSchedule.activeForForecast(listOf(lease1, lease2, insurancePlan))
        assertEquals(setOf(11L, 20L), active.map { it.id }.toSet())
    }
}
