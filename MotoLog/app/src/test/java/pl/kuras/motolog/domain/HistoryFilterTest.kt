package pl.kuras.motolog.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.kuras.motolog.domain.logic.HistoryCategoryFilter
import pl.kuras.motolog.domain.logic.HistoryDatePreset
import pl.kuras.motolog.domain.logic.HistoryFilterEngine
import pl.kuras.motolog.domain.logic.HistoryFilterState
import pl.kuras.motolog.domain.logic.HistorySortOrder
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.EntryType
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.domain.model.ExpenseDetail
import pl.kuras.motolog.domain.model.RefuelingDetail
import java.time.LocalDate

class HistoryFilterTest {

    private val today = LocalDate.of(2026, 12, 23)

    private fun refuel(id: Long, vehicleId: Long, date: LocalDate, cost: Long) = Entry(
        id = id,
        vehicleId = vehicleId,
        type = EntryType.REFUELING,
        date = date.toEpochDay(),
        odometer = 10_000L + id * 100L,
        cost = cost,
        note = null,
        refueling = RefuelingDetail(sourceId = 1L, amount = 40.0, unitPrice = 600L, full = true, skippedPrevious = false)
    )

    private fun expense(id: Long, vehicleId: Long, date: LocalDate, cost: Long, cat: ExpenseCategory) = Entry(
        id = id,
        vehicleId = vehicleId,
        type = EntryType.EXPENSE,
        date = date.toEpochDay(),
        odometer = null,
        cost = cost,
        note = null,
        expense = ExpenseDetail(category = cat, name = cat.name)
    )

    private val sampleEntries = listOf(
        refuel(1L, 1L, LocalDate.of(2026, 12, 20), 25_000L),
        expense(2L, 1L, LocalDate.of(2026, 12, 10), 90_000L, ExpenseCategory.SERVICE),
        expense(3L, 1L, LocalDate.of(2026, 10, 5), 180_000L, ExpenseCategory.INSURANCE),
        expense(4L, 1L, LocalDate.of(2026, 8, 1), 9_900L, ExpenseCategory.INSPECTION),
        expense(5L, 2L, LocalDate.of(2026, 12, 15), 150_000L, ExpenseCategory.LEASING),
        expense(6L, 2L, LocalDate.of(2025, 11, 1), 5_000L, ExpenseCategory.OTHER)
    )

    @Test
    fun filtersAllCategoriesWithScopeAll() {
        fun ids(cat: HistoryCategoryFilter) = HistoryFilterEngine.apply(
            allEntries = sampleEntries,
            activeVehicleId = 1L,
            state = HistoryFilterState(category = cat, scopeAll = true),
            today = today
        ).map { it.id }

        assertEquals(listOf(1L, 5L, 2L, 3L, 4L, 6L), ids(HistoryCategoryFilter.ALL))
        assertEquals(listOf(1L), ids(HistoryCategoryFilter.REFUELING))
        assertEquals(listOf(2L), ids(HistoryCategoryFilter.SERVICE))
        assertEquals(listOf(3L), ids(HistoryCategoryFilter.INSURANCE))
        assertEquals(listOf(4L), ids(HistoryCategoryFilter.INSPECTION))
        assertEquals(listOf(5L), ids(HistoryCategoryFilter.LEASING))
        assertEquals(listOf(6L), ids(HistoryCategoryFilter.OTHER))
    }

    @Test
    fun scopeSingleVehicleExcludesOtherVehicles() {
        val result = HistoryFilterEngine.apply(
            allEntries = sampleEntries,
            activeVehicleId = 1L,
            state = HistoryFilterState(scopeAll = false),
            today = today
        )
        assertEquals(listOf(1L, 2L, 3L, 4L), result.map { it.id })
    }

    @Test
    fun sortingCoversAllFourModes() {
        fun ids(sort: HistorySortOrder) = HistoryFilterEngine.apply(
            allEntries = sampleEntries,
            activeVehicleId = 1L,
            state = HistoryFilterState(scopeAll = true, sort = sort),
            today = today
        ).map { it.id }

        assertEquals(listOf(1L, 5L, 2L, 3L, 4L, 6L), ids(HistorySortOrder.NEWEST))
        assertEquals(listOf(6L, 4L, 3L, 2L, 5L, 1L), ids(HistorySortOrder.OLDEST))
        assertEquals(listOf(3L, 5L, 2L, 1L, 4L, 6L), ids(HistorySortOrder.COST_DESC))
        assertEquals(listOf(6L, 4L, 1L, 2L, 5L, 3L), ids(HistorySortOrder.COST_ASC))
    }

    @Test
    fun datePresetsAndCustomRangeRespectInclusiveBounds() {
        val thisMonth = HistoryFilterEngine.apply(
            sampleEntries, 1L,
            HistoryFilterState(scopeAll = true, datePreset = HistoryDatePreset.THIS_MONTH),
            today
        )
        assertEquals(listOf(1L, 5L, 2L), thisMonth.map { it.id })

        val last3 = HistoryFilterEngine.apply(
            sampleEntries, 1L,
            HistoryFilterState(scopeAll = true, datePreset = HistoryDatePreset.LAST_3_MONTHS),
            today
        )
        assertEquals(listOf(1L, 5L, 2L, 3L), last3.map { it.id })

        val last12 = HistoryFilterEngine.apply(
            sampleEntries, 1L,
            HistoryFilterState(scopeAll = true, datePreset = HistoryDatePreset.LAST_12_MONTHS),
            today
        )
        assertEquals(listOf(1L, 5L, 2L, 3L, 4L), last12.map { it.id })

        val custom = HistoryFilterEngine.apply(
            sampleEntries, 1L,
            HistoryFilterState(
                scopeAll = true,
                datePreset = HistoryDatePreset.CUSTOM,
                customFrom = LocalDate.of(2026, 12, 10).toEpochDay(),
                customTo = LocalDate.of(2026, 12, 15).toEpochDay()
            ),
            today
        )
        assertEquals(listOf(5L, 2L), custom.map { it.id })
    }

    @Test
    fun activeCountsReflectDefaultsAccurately() {
        val def = HistoryFilterState()
        assertEquals(0, def.activeAdvancedCount)
        assertFalse(def.hasAnyActiveFilter)

        val catOnly = HistoryFilterState(category = HistoryCategoryFilter.SERVICE)
        assertEquals(0, catOnly.activeAdvancedCount)
        assertTrue(catOnly.hasAnyActiveFilter)

        val adv = HistoryFilterState(
            scopeAll = true,
            sort = HistorySortOrder.COST_DESC,
            datePreset = HistoryDatePreset.THIS_MONTH
        )
        assertEquals(2, adv.activeAdvancedCount)
        assertTrue(adv.hasAnyActiveFilter)
    }
}
