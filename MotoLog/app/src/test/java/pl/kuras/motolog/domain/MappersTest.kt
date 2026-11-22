package pl.kuras.motolog.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import pl.kuras.motolog.data.local.EntryWithDetails
import pl.kuras.motolog.data.local.entity.EntryEntity
import pl.kuras.motolog.data.local.entity.ExpenseEntity
import pl.kuras.motolog.data.local.entity.ReminderEntity
import pl.kuras.motolog.data.local.entity.ServiceEntity
import pl.kuras.motolog.data.repository.toDomain
import pl.kuras.motolog.domain.model.EntryType
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.domain.model.ServiceCategory

class MappersTest {

    @Test
    fun mapsServiceExpenseWithReminderToDomain() {
        val entry = EntryEntity(
            id = 10L, vehicleId = 1L, type = EntryType.EXPENSE, date = 100L,
            odometer = 1234L, cost = 18900L, note = "notatka", createdAt = 0L, updatedAt = 0L
        )
        val details = EntryWithDetails(
            entry = entry,
            refueling = emptyList(),
            expense = listOf(ExpenseEntity(10L, ExpenseCategory.SERVICE, "Olej")),
            policy = emptyList(),
            inspection = emptyList(),
            service = listOf(ServiceEntity(10L, ServiceCategory.OIL_FILTERS, "Warsztat", 10000L, 8900L, 200L, 1300L)),
            leasing = emptyList(),
            other = emptyList(),
            reminders = listOf(ReminderEntity(5L, 10L, "Przypomnienie", 300L, "09:00"))
        )

        val domain = details.toDomain()

        assertEquals(10L, domain.id)
        assertEquals(18900L, domain.cost)
        assertEquals(ExpenseCategory.SERVICE, domain.expense?.category)
        assertEquals(ServiceCategory.OIL_FILTERS, domain.expense?.service?.serviceCategory)
        assertEquals(1300L, domain.expense?.service?.nextOdometer)
        assertEquals(1, domain.reminders.size)
        assertEquals("Przypomnienie", domain.reminders.first().name)
        assertNotNull(domain.expense)
    }
}
