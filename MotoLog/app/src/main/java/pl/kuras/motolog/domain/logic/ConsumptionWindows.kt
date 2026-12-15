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






object ConsumptionWindows {

    data class Interval(
        val consumption: Double,
        val km: Long,
        val fromDate: Long,
        val toDate: Long
    )

    fun intervals(points: List<RefuelingPoint>): List<Interval> =
        ConsumptionCalculator.compute(points).points.map { point ->
            Interval(
                consumption = point.consumption,
                km = point.distanceKm,
                fromDate = point.fromDate,
                toDate = point.date
            )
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
