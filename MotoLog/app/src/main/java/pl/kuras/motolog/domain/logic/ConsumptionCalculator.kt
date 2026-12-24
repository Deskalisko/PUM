package pl.kuras.motolog.domain.logic

import pl.kuras.motolog.data.local.RefuelingPoint
import pl.kuras.motolog.domain.model.Entry

data class ConsumptionPoint(
    val entryId: Long,
    val date: Long,
    val odometer: Long,
    val consumption: Double,
    val fromDate: Long = date,
    val distanceKm: Long = 0L,
    val amount: Double = 0.0,
    val fromOdometer: Long = odometer - distanceKm
)

data class ConsumptionResult(
    val points: List<ConsumptionPoint>,
    val average: Double?
)

object ConsumptionCalculator {

    fun compute(points: List<RefuelingPoint>): ConsumptionResult {
        val sorted = points.filter { it.odometer != null }.sortedWith(compareBy({ it.date }, { it.odometer }, { it.entryId }))
        val result = mutableListOf<ConsumptionPoint>()
        var lastFull: RefuelingPoint? = null
        var pendingAmount = 0.0

        for (point in sorted) {
            if (point.wasSkipped) {
                pendingAmount = 0.0
                lastFull = if (point.isFull) point else null
                continue
            }
            if (!point.isFull) {
                if (lastFull != null) {
                    pendingAmount += point.amount
                }
                continue
            }
            val previous = lastFull
            val currentOdometer = point.odometer
            val previousOdometer = previous?.odometer
            if (previous != null && currentOdometer != null && previousOdometer != null) {
                val distance = currentOdometer - previousOdometer
                if (distance > 0) {
                    val totalAmount = pendingAmount + point.amount
                    val consumption = totalAmount / distance.toDouble() * 100.0
                    result.add(
                        ConsumptionPoint(
                            entryId = point.entryId,
                            date = point.date,
                            odometer = currentOdometer,
                            consumption = consumption,
                            fromDate = previous.date,
                            distanceKm = distance,
                            amount = totalAmount
                        )
                    )
                }
            }
            pendingAmount = 0.0
            lastFull = point
        }

        val average = if (result.isEmpty()) null else result.map { it.consumption }.average()
        return ConsumptionResult(result, average)
    }

    fun consumptionByEntry(entries: List<Entry>): Map<Long, ConsumptionPoint> {
        val bySource = entries.mapNotNull { entry ->
            val ref = entry.refueling ?: return@mapNotNull null
            ref.sourceId to RefuelingPoint(
                entryId = entry.id,
                date = entry.date,
                odometer = entry.odometer,
                amount = ref.amount,
                isFull = ref.full,
                wasSkipped = ref.skippedPrevious
            )
        }.groupBy({ it.first }, { it.second })

        return buildMap {
            for ((_, points) in bySource) {
                for (cp in compute(points).points) {
                    put(cp.entryId, cp)
                }
            }
        }
    }
}
