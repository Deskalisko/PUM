package pl.kuras.motolog.domain.logic

import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.Vehicle
import kotlin.math.roundToLong

data class SourceFuelLevel(
    val sourceId: Long,
    val kind: FuelKind,
    val capacity: Double,
    val average: Double,
    val remaining: Double,
    val rangeKm: Double
)

data class FuelLevelEstimate(
    val perSource: List<SourceFuelLevel>,
    val totalRangeKm: Double,
    val gauge: Float,
    val dailyKm: Double,
    val projectedKm: Double,
    val daysSinceLastEntry: Long
)

object FuelLevelEstimator {

    fun estimate(
        vehicle: Vehicle,
        entries: List<Entry>,
        todayEpochDay: Long,
        window: ConsumptionWindow = ConsumptionWindow.LAST_THREE
    ): FuelLevelEstimate {
        val withOdometer = entries.filter { it.odometer != null }
        val recentWindow = withOdometer.filter { it.date >= todayEpochDay - 180L }
        val paceSource = if (recentWindow.size >= 2) recentWindow else withOdometer

        val maxEntry = withOdometer.maxWithOrNull(compareBy({ it.date }, { it.odometer ?: -1L }, { it.id }))
        val maxOdometer = maxEntry?.odometer ?: vehicle.initialOdometer

        val dailyKm = if (paceSource.size >= 2) {
            val paceMax = paceSource.maxWithOrNull(compareBy({ it.date }, { it.odometer ?: -1L }, { it.id }))!!
            val paceMin = paceSource.minWithOrNull(compareBy({ it.date }, { it.odometer ?: -1L }, { it.id }))!!
            val dateSpan = (paceMax.date - paceMin.date).coerceAtLeast(1L)
            val kmSpan = ((paceMax.odometer ?: maxOdometer) - minOf(vehicle.initialOdometer, paceMin.odometer ?: maxOdometer)).coerceAtLeast(0L)
            (kmSpan.toDouble() / dateSpan.toDouble()).coerceIn(0.0, 300.0)
        } else 0.0

        val lastEntryDate = entries.maxOfOrNull { it.date } ?: todayEpochDay
        val daysSinceLastEntry = (todayEpochDay - lastEntryDate).coerceAtLeast(0L)
        val projectedKm = dailyKm * daysSinceLastEntry.toDouble()
        val estimatedTodayOdometer = maxOdometer + projectedKm.roundToLong()

        val snapshot = VehicleRangeEngine.evaluate(
            vehicle = vehicle,
            entries = entries,
            currentOdometer = estimatedTodayOdometer,
            window = window
        )

        val levels = snapshot.perSource.mapNotNull { state ->
            val avg = state.average ?: return@mapNotNull null
            val rng = state.rangeKm ?: return@mapNotNull null
            SourceFuelLevel(
                sourceId = state.sourceId,
                kind = state.kind,
                capacity = state.effectiveCapacity,
                average = avg,
                remaining = state.remaining,
                rangeKm = rng
            )
        }

        return FuelLevelEstimate(
            perSource = levels,
            totalRangeKm = snapshot.totalRemainingKm,
            gauge = snapshot.gauge,
            dailyKm = dailyKm,
            projectedKm = projectedKm,
            daysSinceLastEntry = daysSinceLastEntry
        )
    }
}
