package pl.kuras.motolog.domain.logic

import pl.kuras.motolog.data.local.RefuelingPoint
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.PowerSource
import pl.kuras.motolog.domain.model.Vehicle

data class OtherSourceSegmentDetail(
    val source: PowerSource,
    val entries: List<Entry>,
    val totalAmount: Double,
    val totalCost: Long,
    val averageConsumption: Double?,
    val costPerKm: Double?
)

data class ConsumptionSegmentDetail(
    val source: PowerSource,
    val point: ConsumptionPoint,
    val entries: List<Entry>,
    val totalCost: Long,
    val costPerKm: Double?,
    val otherSources: List<OtherSourceSegmentDetail>
)

object ConsumptionSegmentCalculator {

    /**
     * Builds detail data for a single full-to-full consumption segment strictly by odometer
     * range `(fromOdometer, odometer]`. Other fuel sources on the same vehicle are included
     * only if they have at least one refueling with an odometer strictly inside that range.
     * Sources are always kept separate (no merged cost/km).
     */
    fun build(
        vehicle: Vehicle,
        vehicleEntries: List<Entry>,
        point: ConsumptionPoint
    ): ConsumptionSegmentDetail? {
        val closingEntry = vehicleEntries.firstOrNull { it.id == point.entryId } ?: return null
        val closingRef = closingEntry.refueling ?: return null
        val primarySource = vehicle.sources.firstOrNull { it.id == closingRef.sourceId } ?: return null

        val fromOdo = point.fromOdometer
        val toOdo = point.odometer

        val primaryEntries = vehicleEntries
            .filter { entry ->
                val ref = entry.refueling ?: return@filter false
                val odo = entry.odometer ?: return@filter false
                ref.sourceId == primarySource.id && odo > fromOdo && odo <= toOdo
            }
            .sortedWith(compareBy({ it.odometer ?: 0L }, { it.date }, { it.id }))

        val effectivePrimary = primaryEntries.ifEmpty { listOf(closingEntry) }
        val totalCost = effectivePrimary.sumOf { it.cost }
        val costPerKm = if (point.distanceKm > 0L) {
            (totalCost / 100.0) / point.distanceKm.toDouble()
        } else {
            null
        }

        val otherSources = vehicle.sources
            .filter { it.id != primarySource.id }
            .mapNotNull { source ->
                val inRange = vehicleEntries
                    .filter { entry ->
                        val ref = entry.refueling ?: return@filter false
                        val odo = entry.odometer ?: return@filter false
                        ref.sourceId == source.id && odo > fromOdo && odo <= toOdo
                    }
                    .sortedWith(compareBy({ it.odometer ?: 0L }, { it.date }, { it.id }))

                if (inRange.isEmpty()) return@mapNotNull null

                val sourcePoints = vehicleEntries
                    .filter { it.refueling?.sourceId == source.id && it.odometer != null }
                    .sortedBy { it.odometer }
                    .mapNotNull { e ->
                        val r = e.refueling ?: return@mapNotNull null
                        val o = e.odometer ?: return@mapNotNull null
                        RefuelingPoint(e.id, e.date, o, r.amount, r.full, r.skippedPrevious)
                    }
                val fullSegmentsInRange = ConsumptionCalculator.compute(sourcePoints)
                    .points
                    .filter { it.odometer in (fromOdo + 1)..toOdo }

                val avgConsumption = if (fullSegmentsInRange.isEmpty()) {
                    null
                } else {
                    fullSegmentsInRange.map { it.consumption }.average()
                }
                val segmentCostPerKm = if (fullSegmentsInRange.isNotEmpty()) {
                    val segDist = fullSegmentsInRange.sumOf { it.distanceKm }
                    val segCost = inRange.sumOf { it.cost }
                    if (segDist > 0L) (segCost / 100.0) / segDist.toDouble() else null
                } else {
                    null
                }

                OtherSourceSegmentDetail(
                    source = source,
                    entries = inRange,
                    totalAmount = inRange.sumOf { it.refueling?.amount ?: 0.0 },
                    totalCost = inRange.sumOf { it.cost },
                    averageConsumption = avgConsumption,
                    costPerKm = segmentCostPerKm
                )
            }

        return ConsumptionSegmentDetail(
            source = primarySource,
            point = point,
            entries = effectivePrimary,
            totalCost = totalCost,
            costPerKm = costPerKm,
            otherSources = otherSources
        )
    }
}
