package pl.kuras.motolog.domain.logic

import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.ExpenseCategory
import java.time.LocalDate

enum class HistoryCategoryFilter(val expenseCategory: ExpenseCategory?) {
    ALL(null),
    REFUELING(null),
    SERVICE(ExpenseCategory.SERVICE),
    INSURANCE(ExpenseCategory.INSURANCE),
    INSPECTION(ExpenseCategory.INSPECTION),
    LEASING(ExpenseCategory.LEASING),
    OTHER(ExpenseCategory.OTHER);

    fun label(english: Boolean): String = when (this) {
        ALL -> if (english) "All" else "Wszystkie"
        REFUELING -> if (english) "Refuelings" else "Tankowania"
        SERVICE -> if (english) "Services" else "Serwisy"
        INSURANCE -> if (english) "Policies" else "Polisy"
        INSPECTION -> if (english) "Inspections" else "Przeglądy"
        LEASING -> if (english) "Leasing" else "Leasing"
        OTHER -> if (english) "Other" else "Inne"
    }
}

enum class HistorySortOrder {
    NEWEST,
    OLDEST,
    COST_DESC,
    COST_ASC;

    fun label(english: Boolean): String = when (this) {
        NEWEST -> if (english) "Newest" else "Od najnowszych"
        OLDEST -> if (english) "Oldest" else "Od najstarszych"
        COST_DESC -> if (english) "Highest cost" else "Najdroższe"
        COST_ASC -> if (english) "Lowest cost" else "Najtańsze"
    }
}

enum class HistoryDatePreset {
    ALL,
    THIS_MONTH,
    LAST_3_MONTHS,
    LAST_12_MONTHS,
    CUSTOM;

    fun label(english: Boolean): String = when (this) {
        ALL -> if (english) "All time" else "Wszystko"
        THIS_MONTH -> if (english) "This month" else "Ten miesiąc"
        LAST_3_MONTHS -> if (english) "3 mos." else "3 mies."
        LAST_12_MONTHS -> if (english) "12 mos." else "12 mies."
        CUSTOM -> if (english) "Custom" else "Własny"
    }
}

data class HistoryFilterState(
    val category: HistoryCategoryFilter = HistoryCategoryFilter.ALL,
    val scopeAll: Boolean = false,
    val sort: HistorySortOrder = HistorySortOrder.NEWEST,
    val datePreset: HistoryDatePreset = HistoryDatePreset.ALL,
    val customFrom: Long? = null,
    val customTo: Long? = null
) {
    val activeAdvancedCount: Int
        get() = (if (sort != HistorySortOrder.NEWEST) 1 else 0) +
            (if (datePreset != HistoryDatePreset.ALL) 1 else 0)

    val hasAnyActiveFilter: Boolean
        get() = category != HistoryCategoryFilter.ALL || activeAdvancedCount > 0
}

data class HistoryFilterPreset(
    val category: HistoryCategoryFilter,
    val scopeAll: Boolean,
    val vehicleId: Long?,
    val sort: HistorySortOrder,
    val fromEpochDay: Long,
    val toEpochDay: Long
)

object HistoryFilterEngine {

    fun resolveDateBounds(
        preset: HistoryDatePreset,
        customFrom: Long?,
        customTo: Long?,
        today: LocalDate
    ): Pair<Long?, Long?> = when (preset) {
        HistoryDatePreset.ALL -> null to null
        HistoryDatePreset.THIS_MONTH -> today.withDayOfMonth(1).toEpochDay() to today.toEpochDay()
        HistoryDatePreset.LAST_3_MONTHS -> today.minusMonths(3).toEpochDay() to today.toEpochDay()
        HistoryDatePreset.LAST_12_MONTHS -> today.minusMonths(12).toEpochDay() to today.toEpochDay()
        HistoryDatePreset.CUSTOM -> {
            if (customFrom != null && customTo != null && customTo < customFrom) {
                customTo to customFrom
            } else {
                customFrom to customTo
            }
        }
    }

    fun apply(
        allEntries: List<Entry>,
        activeVehicleId: Long?,
        state: HistoryFilterState,
        today: LocalDate
    ): List<Entry> {
        val (fromEpoch, toEpoch) = resolveDateBounds(
            preset = state.datePreset,
            customFrom = state.customFrom,
            customTo = state.customTo,
            today = today
        )

        val filtered = allEntries.filter { entry ->
            if (!state.scopeAll && activeVehicleId != null && entry.vehicleId != activeVehicleId) {
                return@filter false
            }
            if (!state.scopeAll && activeVehicleId == null) {
                return@filter false
            }
            val matchesCategory = when (state.category) {
                HistoryCategoryFilter.ALL -> true
                HistoryCategoryFilter.REFUELING -> entry.refueling != null
                else -> entry.expense?.category == state.category.expenseCategory
            }
            if (!matchesCategory) return@filter false
            if (fromEpoch != null && entry.date < fromEpoch) return@filter false
            if (toEpoch != null && entry.date > toEpoch) return@filter false
            true
        }

        val comparator = when (state.sort) {
            HistorySortOrder.NEWEST -> compareByDescending<Entry> { it.date }.thenByDescending { it.id }
            HistorySortOrder.OLDEST -> compareBy<Entry> { it.date }.thenBy { it.id }
            HistorySortOrder.COST_DESC -> compareByDescending<Entry> { it.cost }.thenByDescending { it.date }.thenByDescending { it.id }
            HistorySortOrder.COST_ASC -> compareBy<Entry> { it.cost }.thenByDescending { it.date }.thenByDescending { it.id }
        }
        return filtered.sortedWith(comparator)
    }
}
