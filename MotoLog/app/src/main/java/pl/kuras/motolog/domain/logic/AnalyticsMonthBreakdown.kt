package pl.kuras.motolog.domain.logic

import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.Vehicle
import java.time.LocalDate
import java.time.YearMonth

data class FuelKindPeriodStats(
    val kind: FuelKind,
    val count: Int,
    val totalCost: Long,
    val totalAmount: Double,
    val averageConsumption: Double?
)

data class VehiclePeriodShare(
    val vehicle: Vehicle,
    val totalCost: Long,
    val entryCount: Int,
    val percent: Int
)

data class CategoryPeriodShare(
    val filter: HistoryCategoryFilter,
    val totalCost: Long,
    val entryCount: Int,
    val percent: Int
)

data class PeriodBreakdown(
    val startEpoch: Long,
    val endEpoch: Long,
    val isSingleMonth: Boolean,
    val totalCost: Long,
    val entryCount: Int,
    val previousPeriodCost: Long?,
    val diffPercent: Int?,
    val refuelCount: Int,
    val fuelTotalCost: Long,
    val fuelStats: List<FuelKindPeriodStats>,
    val vehicleShares: List<VehiclePeriodShare>,
    val categoryShares: List<CategoryPeriodShare>
)

object AnalyticsMonthBreakdown {

    fun compute(
        scopedEntries: List<Entry>,
        vehicles: List<Vehicle>,
        startEpoch: Long,
        endEpoch: Long,
        isSingleMonth: Boolean
    ): PeriodBreakdown {
        val consumptionByEntry = scopedEntries
            .groupBy { it.vehicleId }
            .values
            .flatMap { list -> ConsumptionCalculator.consumptionByEntry(list).entries }
            .associate { it.key to it.value }

        val periodEntries = scopedEntries.filter { it.date in startEpoch..endEpoch }
        val totalCost = periodEntries.sumOf { it.cost }
        val denom = totalCost.coerceAtLeast(1L)

        val previousPeriodCost: Long?
        val diffPercent: Int?
        if (isSingleMonth) {
            val prevMonth = YearMonth.from(LocalDate.ofEpochDay(startEpoch)).minusMonths(1)
            val prevStart = prevMonth.atDay(1).toEpochDay()
            val prevEnd = prevMonth.atEndOfMonth().toEpochDay()
            val prevSum = scopedEntries.filter { it.date in prevStart..prevEnd }.sumOf { it.cost }
            previousPeriodCost = prevSum
            diffPercent = if (prevSum > 0L) ((totalCost - prevSum) * 100 / prevSum).toInt() else null
        } else {
            previousPeriodCost = null
            diffPercent = null
        }

        val vehicleById = vehicles.associateBy { it.id }
        val refuelEntries = periodEntries.filter { it.refueling != null }
        val fuelTotalCost = refuelEntries.sumOf { it.cost }

        val fuelStats = refuelEntries
            .groupBy { entry ->
                val ref = entry.refueling!!
                vehicleById[entry.vehicleId]?.sources?.firstOrNull { it.id == ref.sourceId }?.kind
                    ?: FuelKind.PETROL_95
            }
            .map { (kind, entries) ->
                val weightedItems = entries.mapNotNull { consumptionByEntry[it.id] }
                val totalDistance = weightedItems.sumOf { it.distanceKm }
                val avgConsumption = when {
                    totalDistance > 0L -> {
                        val weightedSum = weightedItems.sumOf { it.consumption * it.distanceKm }
                        weightedSum / totalDistance
                    }
                    weightedItems.isNotEmpty() -> weightedItems.map { it.consumption }.average()
                    else -> null
                }
                FuelKindPeriodStats(
                    kind = kind,
                    count = entries.size,
                    totalCost = entries.sumOf { it.cost },
                    totalAmount = entries.sumOf { it.refueling?.amount ?: 0.0 },
                    averageConsumption = avgConsumption
                )
            }
            .sortedByDescending { it.totalCost }

        val vehicleShares = periodEntries
            .groupBy { it.vehicleId }
            .mapNotNull { (vehicleId, entries) ->
                val vehicle = vehicleById[vehicleId] ?: return@mapNotNull null
                val sum = entries.sumOf { it.cost }
                VehiclePeriodShare(
                    vehicle = vehicle,
                    totalCost = sum,
                    entryCount = entries.size,
                    percent = if (totalCost > 0L) (sum * 100 / denom).toInt() else 0
                )
            }
            .sortedByDescending { it.totalCost }

        val categoryEntries = listOf(
            HistoryCategoryFilter.REFUELING to refuelEntries,
            HistoryCategoryFilter.SERVICE to periodEntries.filter { it.expense?.category == ExpenseCategory.SERVICE },
            HistoryCategoryFilter.INSURANCE to periodEntries.filter { it.expense?.category == ExpenseCategory.INSURANCE },
            HistoryCategoryFilter.INSPECTION to periodEntries.filter { it.expense?.category == ExpenseCategory.INSPECTION },
            HistoryCategoryFilter.LEASING to periodEntries.filter { it.expense?.category == ExpenseCategory.LEASING },
            HistoryCategoryFilter.OTHER to periodEntries.filter { it.expense?.category == ExpenseCategory.OTHER }
        )

        val categoryShares = categoryEntries
            .filter { (_, list) -> list.isNotEmpty() }
            .map { (filter, list) ->
                val sum = list.sumOf { it.cost }
                CategoryPeriodShare(
                    filter = filter,
                    totalCost = sum,
                    entryCount = list.size,
                    percent = if (totalCost > 0L) (sum * 100 / denom).toInt() else 0
                )
            }
            .sortedByDescending { it.totalCost }

        return PeriodBreakdown(
            startEpoch = startEpoch,
            endEpoch = endEpoch,
            isSingleMonth = isSingleMonth,
            totalCost = totalCost,
            entryCount = periodEntries.size,
            previousPeriodCost = previousPeriodCost,
            diffPercent = diffPercent,
            refuelCount = refuelEntries.size,
            fuelTotalCost = fuelTotalCost,
            fuelStats = fuelStats,
            vehicleShares = vehicleShares,
            categoryShares = categoryShares
        )
    }
}
