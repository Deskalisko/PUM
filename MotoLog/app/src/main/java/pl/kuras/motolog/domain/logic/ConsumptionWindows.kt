package pl.kuras.motolog.domain.logic

import pl.kuras.motolog.data.local.RefuelingPoint

enum class ConsumptionWindow(val label: String) {
    LAST("Ostatnie"),
    LAST_THREE("Ostatnie 3"),
    ALL("Wszystko")
}

data class WindowStats(
    val average: Double?,
    val intervalCount: Int,
    val km: Long,
    val from: Long?,
    val to: Long?,
    val windowUsed: ConsumptionWindow
)

/**
 * Liczy zuzycie w oknach: ostatni cykl, ostatnie 3 cykle albo cala historia.
 * Cykl = pelne tankowanie -> nastepne pelne tankowanie; czesciowe sa pomijane,
 * a flaga "pominieto ostatnie tankowanie" resetuje poczatek cyklu.
 */
object ConsumptionWindows {

    data class Interval(
        val consumption: Double,
        val km: Long,
        val fromDate: Long,
        val toDate: Long
    )

    fun intervals(points: List<RefuelingPoint>): List<Interval> {
        val sorted = points.filter { it.odometer != null }.sortedWith(compareBy({ it.date }, { it.entryId }))
        val result = mutableListOf<Interval>()
        var lastFull: RefuelingPoint? = null

        for (point in sorted) {
            if (point.wasSkipped) {
                lastFull = if (point.isFull) point else null
                continue
            }
            if (point.isFull) {
                val previous = lastFull
                val currentOdometer = point.odometer
                val previousOdometer = previous?.odometer
                if (previous != null && currentOdometer != null && previousOdometer != null) {
                    val distance = currentOdometer - previousOdometer
                    if (distance > 0) {
                        result.add(
                            Interval(
                                consumption = point.amount / distance.toDouble() * 100.0,
                                km = distance,
                                fromDate = previous.date,
                                toDate = point.date
                            )
                        )
                    }
                }
                lastFull = point
            }
        }
        return result
    }

    fun compute(points: List<RefuelingPoint>, requested: ConsumptionWindow): WindowStats {
        val all = intervals(points)
        val selected = when (requested) {
            ConsumptionWindow.LAST -> all.takeLast(1)
            ConsumptionWindow.LAST_THREE -> all.takeLast(3)
            ConsumptionWindow.ALL -> all
        }
        val chosen = if (selected.isEmpty() && requested != ConsumptionWindow.ALL) all else selected
        val windowUsed = when {
            selected.isNotEmpty() -> requested
            all.isNotEmpty() -> ConsumptionWindow.ALL
            else -> requested
        }
        return WindowStats(
            average = if (chosen.isEmpty()) null else chosen.map { it.consumption }.average(),
            intervalCount = chosen.size,
            km = chosen.sumOf { it.km },
            from = chosen.firstOrNull()?.fromDate,
            to = chosen.lastOrNull()?.toDate,
            windowUsed = windowUsed
        )
    }
}
