package pl.kuras.motolog.domain.logic

import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.Vehicle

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

/**
 * Szacuje, ile paliwa zostalo w zbiornikach "na dzisiaj" - bez czekania na nowy wpis.
 * Bierze ostatnie pelne tankowanie/ladowanie, km juz zapisane od tego momentu
 * oraz dorzuca sredni dzienny przebieg za dni od ostatniego wpisu.
 * To jest zasieg PRZEWIDYWANY; kalkulator po "Sprawdz teraz" liczy realny
 * na podstawie wpisanego aktualnego przebiegu.
 */
object FuelLevelEstimator {

    fun estimate(
        vehicle: Vehicle,
        entries: List<Entry>,
        todayEpochDay: Long,
        window: ConsumptionWindow = ConsumptionWindow.LAST_THREE
    ): FuelLevelEstimate {
        val summary = RangeEstimator.summarize(vehicle, entries, window)
        val withOdometer = entries.filter { it.odometer != null }
        val odometers = withOdometer.mapNotNull { it.odometer }
        val maxOdometer = odometers.maxOrNull() ?: vehicle.initialOdometer
        val minOdometer = minOf(vehicle.initialOdometer, odometers.minOrNull() ?: vehicle.initialOdometer)

        val dailyKm = if (withOdometer.size >= 2) {
            val dateSpan = (withOdometer.maxOf { it.date } - withOdometer.minOf { it.date }).coerceAtLeast(1L)
            ((maxOdometer - minOdometer).toDouble() / dateSpan.toDouble()).coerceIn(0.0, 300.0)
        } else 0.0

        val lastEntryDate = entries.maxOfOrNull { it.date } ?: todayEpochDay
        val daysSinceLastEntry = (todayEpochDay - lastEntryDate).coerceAtLeast(0L)
        val projectedKm = dailyKm * daysSinceLastEntry.toDouble()

        val levels = summary.perSource.mapNotNull { sourceRange ->
            val average = sourceRange.average ?: return@mapNotNull null
            val lastFull = entries
                .filter {
                    it.refueling?.sourceId == sourceRange.sourceId &&
                        it.refueling?.full == true &&
                        it.odometer != null
                }
                .maxByOrNull { it.date }
                ?: return@mapNotNull null

            val knownKm = (maxOdometer - (lastFull.odometer ?: maxOdometer)).coerceAtLeast(0L)
            val estimatedKm = knownKm + projectedKm
            val used = estimatedKm / 100.0 * average
            // Dolewki "od polowy do pelna" (full = false) dodaja paliwo ponad ostatnie pelne tankowanie.
            val partialAdded = entries
                .filter {
                    it.date > lastFull.date &&
                        it.refueling?.sourceId == sourceRange.sourceId &&
                        it.refueling?.full == false
                }
                .sumOf { it.refueling?.amount ?: 0.0 }
            val remaining = (sourceRange.capacity - used + partialAdded).coerceIn(0.0, sourceRange.capacity)

            SourceFuelLevel(
                sourceId = sourceRange.sourceId,
                kind = sourceRange.kind,
                capacity = sourceRange.capacity,
                average = average,
                remaining = remaining,
                rangeKm = if (average > 0.0) remaining / average * 100.0 else 0.0
            )
        }

        val capacitySum = levels.sumOf { it.capacity }
        val remainingSum = levels.sumOf { it.remaining }
        return FuelLevelEstimate(
            perSource = levels,
            totalRangeKm = levels.sumOf { it.rangeKm },
            gauge = if (capacitySum > 0.0) (remainingSum / capacitySum).toFloat().coerceIn(0f, 1f) else 0f,
            dailyKm = dailyKm,
            projectedKm = projectedKm,
            daysSinceLastEntry = daysSinceLastEntry
        )
    }
}
