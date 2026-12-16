package pl.kuras.motolog.domain.logic

import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.Vehicle

data class SourceRange(
    val sourceId: Long,
    val kind: FuelKind,
    val capacity: Double,
    val average: Double?,
    val rangeKm: Double?
)

data class RangeSummary(
    val perSource: List<SourceRange>,
    val totalKm: Double,
    val alternativeKind: FuelKind?,
    val alternativeShare: Double?
)

object RangeEstimator {

    fun summarize(
        vehicle: Vehicle,
        entries: List<Entry>,
        window: ConsumptionWindow,
        currentOdometer: Long? = null
    ): RangeSummary {
        val odo = currentOdometer ?: entries.mapNotNull { it.odometer }.maxOrNull() ?: vehicle.initialOdometer
        val snapshot = VehicleRangeEngine.evaluate(vehicle, entries, odo, window)
        val perSource = snapshot.perSource.map { state ->
            SourceRange(
                sourceId = state.sourceId,
                kind = state.kind,
                capacity = state.effectiveCapacity,
                average = state.average,
                rangeKm = state.fullTankRangeKm
            )
        }
        return RangeSummary(
            perSource = perSource,
            totalKm = snapshot.totalFullTankKm,
            alternativeKind = snapshot.alternativeKind,
            alternativeShare = snapshot.alternativeShare
        )
    }
}
