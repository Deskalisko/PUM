package pl.kuras.motolog.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.kuras.motolog.domain.logic.OdometerReminderEvaluator
import pl.kuras.motolog.domain.logic.OdometerStage
import pl.kuras.motolog.domain.logic.UpcomingHomeReminder
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.EntryType
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.domain.model.ExpenseDetail
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.PowerSource
import pl.kuras.motolog.domain.model.Reminder
import pl.kuras.motolog.domain.model.ServiceCategory
import pl.kuras.motolog.domain.model.ServiceInfo
import pl.kuras.motolog.domain.model.Vehicle

class OdometerReminderEvaluatorTest {

    private val vehicle = Vehicle(
        id = 1L,
        make = "Skoda",
        model = "Octavia",
        plate = "RZ 8LPG",
        year = 2019,
        initialOdometer = 100_000L,
        photoPath = null,
        sources = listOf(PowerSource(1L, 1L, FuelKind.PETROL_95, 50.0, 0.0))
    )

    private fun serviceEntry(
        id: Long,
        date: Long,
        odometer: Long,
        category: ServiceCategory = ServiceCategory.OIL_FILTERS,
        name: String = "Wymiana oleju",
        nextOdometer: Long? = null,
        nextDate: Long? = null,
        reminders: List<Reminder> = emptyList()
    ) = Entry(
        id = id,
        vehicleId = 1L,
        type = EntryType.EXPENSE,
        date = date,
        odometer = odometer,
        cost = 35000L,
        note = null,
        expense = ExpenseDetail(
            category = ExpenseCategory.SERVICE,
            name = name,
            service = ServiceInfo(
                serviceCategory = category,
                workshop = null,
                partsCost = null,
                laborCost = null,
                nextDate = nextDate,
                nextOdometer = nextOdometer
            )
        ),
        reminders = reminders
    )

    private fun odometerEntry(id: Long, date: Long, odometer: Long) = Entry(
        id = id,
        vehicleId = 1L,
        type = EntryType.REFUELING,
        date = date,
        odometer = odometer,
        cost = 25000L,
        note = null
    )

    @Test
    fun triggersApproachingWithin1000KmAndNotBefore() {
        val service = serviceEntry(id = 1L, date = 100L, odometer = 100_000L, nextOdometer = 112_000L)
        val farEntries = listOf(service, odometerEntry(2L, 110L, 110_999L))
        assertTrue(OdometerReminderEvaluator.findTriggeredAlerts(vehicle, farEntries).isEmpty())

        val nearEntries = listOf(service, odometerEntry(3L, 115L, 111_000L))
        val alerts = OdometerReminderEvaluator.findTriggeredAlerts(vehicle, nearEntries)
        assertEquals(1, alerts.size)
        assertEquals(OdometerStage.APPROACHING, alerts.first().stage)
        assertEquals(1_000L, alerts.first().remainingKm)
    }

    @Test
    fun triggersDueWhenOdometerReachedOrExceeded() {
        val service = serviceEntry(id = 1L, date = 100L, odometer = 100_000L, nextOdometer = 112_000L)
        val entries = listOf(service, odometerEntry(2L, 120L, 112_150L))
        val alerts = OdometerReminderEvaluator.findTriggeredAlerts(vehicle, entries)
        assertEquals(1, alerts.size)
        assertEquals(OdometerStage.DUE, alerts.first().stage)
        assertEquals(-150L, alerts.first().remainingKm)
    }

    @Test
    fun ignoresSupersededOlderServiceOfSameCategory() {
        val oldService = serviceEntry(id = 1L, date = 100L, odometer = 100_000L, nextOdometer = 112_000L)
        val newService = serviceEntry(id = 2L, date = 200L, odometer = 111_800L, nextOdometer = 123_800L)
        val entries = listOf(oldService, newService, odometerEntry(3L, 210L, 115_000L))
        assertTrue(OdometerReminderEvaluator.findTriggeredAlerts(vehicle, entries).isEmpty())
    }

    @Test
    fun homeReminderPicksWhicheverComesFirstBetweenDaysAndMileage() {
        val today = 1000L
        val timedReminder = Reminder(id = 10L, entryId = 1L, name = "Olej (data)", date = today + 20L, time = "09:00")
        val service = serviceEntry(
            id = 1L,
            date = 900L,
            odometer = 100_000L,
            name = "Wymiana oleju",
            nextOdometer = 112_000L,
            reminders = listOf(timedReminder)
        )
        // 300 km left (30% of 1000 km lead) vs 20 days left (66.7% of 30 day lead) -> mileage is closer
        val odoCloser = OdometerReminderEvaluator.findNextHomeReminder(
            vehicle,
            listOf(service, odometerEntry(2L, 999L, 111_700L)),
            today
        )
        assertTrue(odoCloser is UpcomingHomeReminder.ByOdometer)

        // 5 days left (16.7% of 30 day lead) vs 800 km left (80% of 1000 km lead) -> date is closer
        val urgentTimed = timedReminder.copy(date = today + 5L)
        val serviceUrgentDate = service.copy(reminders = listOf(urgentTimed))
        val dateCloser = OdometerReminderEvaluator.findNextHomeReminder(
            vehicle,
            listOf(serviceUrgentDate, odometerEntry(3L, 999L, 111_200L)),
            today
        )
        assertTrue(dateCloser is UpcomingHomeReminder.Timed)

        // Neither within 30 days nor 1000 km -> null
        val farTimed = timedReminder.copy(date = today + 45L)
        val none = OdometerReminderEvaluator.findNextHomeReminder(
            vehicle,
            listOf(service.copy(reminders = listOf(farTimed)), odometerEntry(4L, 999L, 108_000L)),
            today
        )
        assertNull(none)
    }
}
