package pl.kuras.motolog.domain.logic

import pl.kuras.motolog.data.local.RefuelingPoint
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.PowerSource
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

    fun summarize(vehicle: Vehicle, entries: List<Entry>, window: ConsumptionWindow): RangeSummary {
        val perSource = vehicle.sources.map { source ->
            val points = pointsFor(entries, source.id)
            val stats = ConsumptionWindows.compute(points, window)
            val allStats = ConsumptionWindows.compute(points, ConsumptionWindow.ALL)
            val average = effectiveAverage(vehicle, source, stats, allStats)
            SourceRange(
                sourceId = source.id,
                kind = source.kind,
                capacity = source.capacity,
                average = average,
                rangeKm = if (average != null && source.capacity > 0.0) {
                    source.capacity / average * 100.0
                } else null
            )
        }

        
        val alternative = vehicle.sources.firstOrNull { it.kind == FuelKind.ELECTRIC }
            ?: vehicle.sources.firstOrNull { it.kind == FuelKind.LPG }
        val totalRefuelCost = entries.filter { it.refueling != null }.sumOf { it.cost }
        val alternativeCost = if (alternative != null) {
            entries.filter { it.refueling?.sourceId == alternative.id }.sumOf { it.cost }
        } else 0L
        val alternativeShare = if (alternative != null && totalRefuelCost > 0L && alternativeCost > 0L) {
            (alternativeCost.toDouble() / totalRefuelCost.toDouble()).coerceIn(0.0, 1.0)
        } else null

        return RangeSummary(
            perSource = perSource,
            totalKm = perSource.mapNotNull { it.rangeKm }.sum(),
            alternativeKind = alternative?.kind,
            alternativeShare = alternativeShare
        )
    }

    




    fun adjustedReference(
        vehicle: Vehicle,
        source: PowerSource,
        windowStats: WindowStats,
        allStats: WindowStats
    ): Double? {
        val reference = source.consumption.takeIf { it > 0.0 } ?: defaultConsumption(source.kind)
        val windowAvg = windowStats.average?.takeIf { it > 0.0 } ?: return reference
        val allAvg = allStats.average?.takeIf { it > 0.0 } ?: return reference
        
        
        val factor = (windowAvg / allAvg).coerceIn(0.7, 1.4)
        return reference * factor
    }

    private fun effectiveAverage(
        vehicle: Vehicle,
        source: PowerSource,
        windowStats: WindowStats,
        allStats: WindowStats
    ): Double? {
        val multiSource = vehicle.sources.size > 1
        if (multiSource) {
            
            
            if (allStats.intervalCount == 0) return null
            
            
            return adjustedReference(vehicle, source, windowStats, allStats)
        }
        
        return windowStats.average?.takeIf { it > 0.0 }
    }

    private fun defaultConsumption(kind: FuelKind): Double = when (kind) {
        FuelKind.ELECTRIC -> 20.0
        FuelKind.LPG -> 11.0
        FuelKind.DIESEL -> 6.0
        FuelKind.PETROL_95, FuelKind.PETROL_98 -> 7.0
    }

    private fun pointsFor(entries: List<Entry>, sourceId: Long): List<RefuelingPoint> {
        val points = mutableListOf<RefuelingPoint>()
        for (entry in entries.sortedBy { it.date }) {
            val refueling = entry.refueling ?: continue
            if (refueling.sourceId != sourceId) continue
            val odometer = entry.odometer ?: continue
            points.add(
                RefuelingPoint(
                    entryId = entry.id,
                    date = entry.date,
                    odometer = odometer,
                    amount = refueling.amount,
                    isFull = refueling.full,
                    wasSkipped = refueling.skippedPrevious
                )
            )
        }
        return points
    }
}
