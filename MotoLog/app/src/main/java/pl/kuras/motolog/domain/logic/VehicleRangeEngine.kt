package pl.kuras.motolog.domain.logic

import pl.kuras.motolog.data.local.RefuelingPoint
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.PowerSource
import pl.kuras.motolog.domain.model.Vehicle
import kotlin.math.max
import kotlin.math.min

enum class RangeMode {
    SINGLE,
    PHEV,
    LPG_HYBRID,
    GENERIC_MULTI
}

enum class RangeStatus {
    NO_DATA,
    NORMAL,
    BATTERY_EMPTY_ON_FUEL,
    LPG_EMPTY_ON_PETROL,
    LOW_FUEL_WARNING,
    REFUEL_REQUIRED
}

data class SourceRangeState(
    val sourceId: Long,
    val kind: FuelKind,
    val nominalCapacity: Double,
    val effectiveCapacity: Double,
    val average: Double?,
    val warmupAverage: Double?,
    val remaining: Double,
    val rangeKm: Double?,
    val fullTankRangeKm: Double?,
    val usedSinceLastFull: Double,
    val lastFullOdometer: Long?,
    val lastFullDate: Long?,
    val intervalCount: Int,
    val totalCycleKm: Long,
    val fromDate: Long?,
    val toDate: Long?,
    val windowUsed: ConsumptionWindow
)

data class VehicleRangeSnapshot(
    val perSource: List<SourceRangeState>,
    val totalRemainingKm: Double,
    val totalFullTankKm: Double,
    val gauge: Float,
    val mode: RangeMode,
    val status: RangeStatus,
    val alternativeKind: FuelKind?,
    val alternativeShare: Double?
)

object VehicleRangeEngine {

    private data class Cycle(
        val distanceKm: Long,
        val amount: Double,
        val fromEntry: Entry,
        val toEntry: Entry
    )

    fun evaluate(
        vehicle: Vehicle,
        entries: List<Entry>,
        currentOdometer: Long,
        window: ConsumptionWindow = ConsumptionWindow.LAST_THREE,
        overrideConsumption: Map<Long, Double> = emptyMap()
    ): VehicleRangeSnapshot {
        val sortedEntries = sortEntries(entries)
        val hasElectric = vehicle.sources.any { it.kind == FuelKind.ELECTRIC }
        val hasLpg = vehicle.sources.any { it.kind == FuelKind.LPG }
        val hasLiquidFuel = vehicle.sources.any {
            it.kind == FuelKind.PETROL_95 || it.kind == FuelKind.PETROL_98 || it.kind == FuelKind.DIESEL
        }

        val mode = when {
            vehicle.sources.size <= 1 -> RangeMode.SINGLE
            hasElectric && hasLiquidFuel -> RangeMode.PHEV
            hasLpg && hasLiquidFuel -> RangeMode.LPG_HYBRID
            else -> RangeMode.GENERIC_MULTI
        }

        val states = when (mode) {
            RangeMode.SINGLE -> evaluateSingle(vehicle, sortedEntries, currentOdometer, window, overrideConsumption)
            RangeMode.PHEV -> evaluatePhev(vehicle, sortedEntries, currentOdometer, window, overrideConsumption)
            RangeMode.LPG_HYBRID -> evaluateLpgHybrid(vehicle, sortedEntries, currentOdometer, window, overrideConsumption)
            RangeMode.GENERIC_MULTI -> evaluateSingle(vehicle, sortedEntries, currentOdometer, window, overrideConsumption)
        }

        val totalRemaining = states.sumOf { it.rangeKm ?: 0.0 }
        val totalFullTank = states.sumOf { it.fullTankRangeKm ?: 0.0 }
        val gauge = if (totalFullTank > 0.0) (totalRemaining / totalFullTank).toFloat().coerceIn(0f, 1f) else 0f

        val status = resolveStatus(mode, states, totalRemaining)
        val altSource = vehicle.sources.firstOrNull { it.kind == FuelKind.ELECTRIC }
            ?: vehicle.sources.firstOrNull { it.kind == FuelKind.LPG }
        val totalCost = sortedEntries.filter { it.refueling != null }.sumOf { it.cost }
        val altCost = if (altSource != null) {
            sortedEntries.filter { it.refueling?.sourceId == altSource.id }.sumOf { it.cost }
        } else 0L
        val altShare = if (altSource != null && totalCost > 0L && altCost > 0L) {
            (altCost.toDouble() / totalCost.toDouble()).coerceIn(0.0, 1.0)
        } else null

        return VehicleRangeSnapshot(
            perSource = states,
            totalRemainingKm = totalRemaining,
            totalFullTankKm = totalFullTank,
            gauge = gauge,
            mode = mode,
            status = status,
            alternativeKind = altSource?.kind,
            alternativeShare = altShare
        )
    }

    private fun evaluateSingle(
        vehicle: Vehicle,
        entries: List<Entry>,
        currentOdometer: Long,
        window: ConsumptionWindow,
        overrides: Map<Long, Double>
    ): List<SourceRangeState> = vehicle.sources.map { source ->
        val points = pointsFor(entries, source.id)
        val stats = ConsumptionWindows.compute(points, window)
        val avg = overrides[source.id]?.takeIf { it > 0.0 }
            ?: stats.average?.takeIf { it > 0.0 }
            ?: source.consumption.takeIf { it > 0.0 }

        val lastFull = findLastFull(entries, source.id)
        val partial = if (lastFull != null) partialAfter(entries, source.id, lastFull) else 0.0
        val effCap = source.capacity
        val fullTankRange = if (avg != null && effCap > 0.0) effCap / avg * 100.0 else null

        var remaining = 0.0
        var used = 0.0
        var rangeKm: Double? = null
        if (avg != null && lastFull?.odometer != null && currentOdometer >= lastFull.odometer) {
            val distance = (currentOdometer - lastFull.odometer).toDouble()
            used = distance * avg / 100.0
            remaining = (effCap + partial - used).coerceIn(0.0, effCap)
            rangeKm = remaining / avg * 100.0
        }

        SourceRangeState(
            sourceId = source.id,
            kind = source.kind,
            nominalCapacity = source.capacity,
            effectiveCapacity = effCap,
            average = avg,
            warmupAverage = null,
            remaining = remaining,
            rangeKm = rangeKm,
            fullTankRangeKm = fullTankRange,
            usedSinceLastFull = used,
            lastFullOdometer = lastFull?.odometer,
            lastFullDate = lastFull?.date,
            intervalCount = stats.intervalCount,
            totalCycleKm = stats.km,
            fromDate = stats.from,
            toDate = stats.to,
            windowUsed = stats.windowUsed
        )
    }

    private fun evaluatePhev(
        vehicle: Vehicle,
        entries: List<Entry>,
        currentOdometer: Long,
        window: ConsumptionWindow,
        overrides: Map<Long, Double>
    ): List<SourceRangeState> {
        val evSource = vehicle.sources.first { it.kind == FuelKind.ELECTRIC }
        val fuelSource = vehicle.sources.first {
            it.kind == FuelKind.PETROL_95 || it.kind == FuelKind.PETROL_98 || it.kind == FuelKind.DIESEL
        }

        val fuelOdos = entries
            .filter { it.refueling?.sourceId == fuelSource.id && it.odometer != null }
            .mapNotNull { it.odometer }

        val allEvCycles = rawCycles(entries, evSource.id)
        val pureEvCycles = allEvCycles.filter { c ->
            val fromOdo = c.fromEntry.odometer ?: return@filter false
            val toOdo = c.toEntry.odometer ?: return@filter false
            val rate = c.amount / c.distanceKm.toDouble() * 100.0
            val hasFuelInside = fuelOdos.any { it in (fromOdo + 1) until toOdo }
            !hasFuelInside && rate in 7.0..45.0
        }
        val evWindowCycles = selectCyclesWindow(pureEvCycles, window)
        val evWeighted = weightedCycleAverage(evWindowCycles)
        val evAvg = overrides[evSource.id]?.takeIf { it > 0.0 }
            ?: evWeighted
            ?: evSource.consumption.takeIf { it > 0.0 }

        val allFuelCycles = rawCycles(entries, fuelSource.id)
        val pureFuelCycles = allFuelCycles.mapNotNull { c ->
            val fromOdo = c.fromEntry.odometer ?: return@mapNotNull null
            val toOdo = c.toEntry.odometer ?: return@mapNotNull null
            val evKwhInSpan = entries
                .filter {
                    it.refueling?.sourceId == evSource.id &&
                        it.odometer != null &&
                        it.odometer > fromOdo &&
                        it.odometer <= toOdo
                }
                .sumOf { it.refueling?.amount ?: 0.0 }
            val evKmCovered = if (evAvg != null && evAvg > 0.0) evKwhInSpan / evAvg * 100.0 else 0.0
            val pureFuelDist = (c.distanceKm.toDouble() - min(c.distanceKm.toDouble(), evKmCovered)).toLong()
            if (pureFuelDist >= 30L) {
                val rate = c.amount / pureFuelDist.toDouble() * 100.0
                if (rate in 3.0..25.0) {
                    c.copy(distanceKm = pureFuelDist)
                } else null
            } else null
        }
        val fuelWindowCycles = selectCyclesWindow(pureFuelCycles, window)
        val fuelWeighted = weightedCycleAverage(fuelWindowCycles)
        val fuelAvg = overrides[fuelSource.id]?.takeIf { it > 0.0 }
            ?: fuelWeighted
            ?: fuelSource.consumption.takeIf { it > 0.0 }

        val lastEv = findLastFull(entries, evSource.id)
        val lastFuel = findLastFull(entries, fuelSource.id)

        var evRemaining = 0.0
        var evUsed = 0.0
        var evRangeKm: Double? = null
        var evCoveredThisCycle = 0.0
        if (evAvg != null && lastEv?.odometer != null && currentOdometer >= lastEv.odometer) {
            val dSinceEv = (currentOdometer - lastEv.odometer).toDouble()
            val partEv = partialAfter(entries, evSource.id, lastEv)
            evUsed = dSinceEv * evAvg / 100.0
            evRemaining = (evSource.capacity + partEv - evUsed).coerceIn(0.0, evSource.capacity)
            evRangeKm = evRemaining / evAvg * 100.0
            val maxEvKmThisCycle = (evSource.capacity + partEv) / evAvg * 100.0
            evCoveredThisCycle = min(dSinceEv, maxEvKmThisCycle)
        }

        var fuelRemaining = 0.0
        var fuelUsed = 0.0
        var fuelRangeKm: Double? = null
        if (fuelAvg != null && lastFuel?.odometer != null && currentOdometer >= lastFuel.odometer) {
            val dSinceFuel = (currentOdometer - lastFuel.odometer).toDouble()
            val evKwhAfterFuel = entries
                .filter {
                    it.refueling?.sourceId == evSource.id &&
                        it.odometer != null &&
                        isAfter(it, lastFuel) &&
                        it.odometer <= currentOdometer
                }
                .sumOf { it.refueling?.amount ?: 0.0 }
            val evKmFromCharges = if (evAvg != null && evAvg > 0.0) evKwhAfterFuel / evAvg * 100.0 else 0.0
            val evKmCurrentCycle = if (lastEv != null && (lastEv.odometer ?: -1L) >= (lastFuel.odometer ?: -1L)) evCoveredThisCycle else 0.0
            val totalEvKmSinceFuel = min(dSinceFuel, evKmFromCharges + evKmCurrentCycle)
            val realFuelDist = max(0.0, dSinceFuel - totalEvKmSinceFuel)
            val partFuel = partialAfter(entries, fuelSource.id, lastFuel)
            fuelUsed = realFuelDist * fuelAvg / 100.0
            fuelRemaining = (fuelSource.capacity + partFuel - fuelUsed).coerceIn(0.0, fuelSource.capacity)
            fuelRangeKm = fuelRemaining / fuelAvg * 100.0
        }

        val evState = SourceRangeState(
            sourceId = evSource.id,
            kind = evSource.kind,
            nominalCapacity = evSource.capacity,
            effectiveCapacity = evSource.capacity,
            average = evAvg,
            warmupAverage = null,
            remaining = evRemaining,
            rangeKm = evRangeKm,
            fullTankRangeKm = if (evAvg != null && evSource.capacity > 0.0) evSource.capacity / evAvg * 100.0 else null,
            usedSinceLastFull = evUsed,
            lastFullOdometer = lastEv?.odometer,
            lastFullDate = lastEv?.date,
            intervalCount = evWindowCycles.size,
            totalCycleKm = evWindowCycles.sumOf { it.distanceKm },
            fromDate = evWindowCycles.firstOrNull()?.fromEntry?.date,
            toDate = evWindowCycles.lastOrNull()?.toEntry?.date,
            windowUsed = window
        )

        val fuelState = SourceRangeState(
            sourceId = fuelSource.id,
            kind = fuelSource.kind,
            nominalCapacity = fuelSource.capacity,
            effectiveCapacity = fuelSource.capacity,
            average = fuelAvg,
            warmupAverage = null,
            remaining = fuelRemaining,
            rangeKm = fuelRangeKm,
            fullTankRangeKm = if (fuelAvg != null && fuelSource.capacity > 0.0) fuelSource.capacity / fuelAvg * 100.0 else null,
            usedSinceLastFull = fuelUsed,
            lastFullOdometer = lastFuel?.odometer,
            lastFullDate = lastFuel?.date,
            intervalCount = fuelWindowCycles.size,
            totalCycleKm = fuelWindowCycles.sumOf { it.distanceKm },
            fromDate = fuelWindowCycles.firstOrNull()?.fromEntry?.date,
            toDate = fuelWindowCycles.lastOrNull()?.toEntry?.date,
            windowUsed = window
        )

        return vehicle.sources.map { if (it.id == evSource.id) evState else fuelState }
    }

    private fun evaluateLpgHybrid(
        vehicle: Vehicle,
        entries: List<Entry>,
        currentOdometer: Long,
        window: ConsumptionWindow,
        overrides: Map<Long, Double>
    ): List<SourceRangeState> {
        val lpgSource = vehicle.sources.first { it.kind == FuelKind.LPG }
        val petrolSource = vehicle.sources.first {
            it.kind == FuelKind.PETROL_95 || it.kind == FuelKind.PETROL_98 || it.kind == FuelKind.DIESEL
        }

        val lpgCycles = rawCycles(entries, lpgSource.id)
        val lpgWindowCycles = selectCyclesWindow(lpgCycles, window)
        val lpgAvg = overrides[lpgSource.id]?.takeIf { it > 0.0 }
            ?: weightedCycleAverage(lpgWindowCycles)
            ?: lpgSource.consumption.takeIf { it > 0.0 }

        val petrolCycles = rawCycles(entries, petrolSource.id)
        val petrolWindowCycles = selectCyclesWindow(petrolCycles, window)
        val petrolObs = weightedCycleAverage(petrolWindowCycles)

        val warmupAvg = if (petrolObs != null && petrolObs < 4.0) petrolObs else 0.0
        val petrolPureAvg = overrides[petrolSource.id]?.takeIf { it > 0.0 }
            ?: when {
                petrolObs != null && petrolObs >= 4.0 -> petrolObs
                lpgAvg != null -> lpgAvg / 1.22
                else -> petrolSource.consumption.takeIf { it > 0.0 }
            }

        val maxLpgFull = entries
            .filter { it.refueling?.sourceId == lpgSource.id && it.refueling?.full == true }
            .maxOfOrNull { it.refueling?.amount ?: 0.0 } ?: 0.0
        val effLpgCap = if (lpgSource.capacity > 0.0) {
            min(lpgSource.capacity, max(lpgSource.capacity * 0.80, maxLpgFull))
        } else 0.0

        val lastLpg = findLastFull(entries, lpgSource.id)
        val lastPetrol = findLastFull(entries, petrolSource.id)

        var lpgRemaining = 0.0
        var lpgUsed = 0.0
        var lpgRangeKm: Double? = null
        var lpgCoveredThisCycle = 0.0
        if (lpgAvg != null && lastLpg?.odometer != null && currentOdometer >= lastLpg.odometer) {
            val dSinceLpg = (currentOdometer - lastLpg.odometer).toDouble()
            val partLpg = partialAfter(entries, lpgSource.id, lastLpg)
            lpgUsed = dSinceLpg * lpgAvg / 100.0
            lpgRemaining = (effLpgCap + partLpg - lpgUsed).coerceIn(0.0, effLpgCap)
            lpgRangeKm = lpgRemaining / lpgAvg * 100.0
            val maxLpgKm = (effLpgCap + partLpg) / lpgAvg * 100.0
            lpgCoveredThisCycle = min(dSinceLpg, maxLpgKm)
        }

        var petrolRemaining = 0.0
        var petrolUsed = 0.0
        var petrolRangePhase2Km: Double? = null
        if (petrolPureAvg != null && lastPetrol?.odometer != null && currentOdometer >= lastPetrol.odometer) {
            val dSincePetrol = (currentOdometer - lastPetrol.odometer).toDouble()
            val lpgAddedAfterPetrol = entries
                .filter {
                    it.refueling?.sourceId == lpgSource.id &&
                        it.odometer != null &&
                        isAfter(it, lastPetrol) &&
                        it.odometer <= currentOdometer
                }
                .sumOf { it.refueling?.amount ?: 0.0 }
            val lpgKmFromRefuels = if (lpgAvg != null && lpgAvg > 0.0) lpgAddedAfterPetrol / lpgAvg * 100.0 else 0.0
            val lpgKmCurrent = if (lastLpg != null && isSameOrAfter(lastLpg, lastPetrol)) lpgCoveredThisCycle else 0.0
            val dOnLpg = min(dSincePetrol, lpgKmFromRefuels + lpgKmCurrent)
            val dPetrolOnly = max(0.0, dSincePetrol - dOnLpg)
            val partPetrol = partialAfter(entries, petrolSource.id, lastPetrol)
            petrolUsed = (dOnLpg * warmupAvg + dPetrolOnly * petrolPureAvg) / 100.0
            petrolRemaining = (petrolSource.capacity + partPetrol - petrolUsed).coerceIn(0.0, petrolSource.capacity)

            val petrolNeededDuringLpg = (lpgRangeKm ?: 0.0) * warmupAvg / 100.0
            val petrolForPhase2 = max(0.0, petrolRemaining - petrolNeededDuringLpg)
            petrolRangePhase2Km = petrolForPhase2 / petrolPureAvg * 100.0
        }

        val fullLpgRange = if (lpgAvg != null && effLpgCap > 0.0) effLpgCap / lpgAvg * 100.0 else null
        val fullPetrolPhase2 = if (petrolPureAvg != null && petrolSource.capacity > 0.0) {
            val fullWarmupNeed = (fullLpgRange ?: 0.0) * warmupAvg / 100.0
            max(0.0, petrolSource.capacity - fullWarmupNeed) / petrolPureAvg * 100.0
        } else null

        val lpgState = SourceRangeState(
            sourceId = lpgSource.id,
            kind = lpgSource.kind,
            nominalCapacity = lpgSource.capacity,
            effectiveCapacity = effLpgCap,
            average = lpgAvg,
            warmupAverage = null,
            remaining = lpgRemaining,
            rangeKm = lpgRangeKm,
            fullTankRangeKm = fullLpgRange,
            usedSinceLastFull = lpgUsed,
            lastFullOdometer = lastLpg?.odometer,
            lastFullDate = lastLpg?.date,
            intervalCount = lpgWindowCycles.size,
            totalCycleKm = lpgWindowCycles.sumOf { it.distanceKm },
            fromDate = lpgWindowCycles.firstOrNull()?.fromEntry?.date,
            toDate = lpgWindowCycles.lastOrNull()?.toEntry?.date,
            windowUsed = window
        )

        val petrolState = SourceRangeState(
            sourceId = petrolSource.id,
            kind = petrolSource.kind,
            nominalCapacity = petrolSource.capacity,
            effectiveCapacity = petrolSource.capacity,
            average = petrolPureAvg,
            warmupAverage = warmupAvg.takeIf { it > 0.0 },
            remaining = petrolRemaining,
            rangeKm = petrolRangePhase2Km,
            fullTankRangeKm = fullPetrolPhase2,
            usedSinceLastFull = petrolUsed,
            lastFullOdometer = lastPetrol?.odometer,
            lastFullDate = lastPetrol?.date,
            intervalCount = petrolWindowCycles.size,
            totalCycleKm = petrolWindowCycles.sumOf { it.distanceKm },
            fromDate = petrolWindowCycles.firstOrNull()?.fromEntry?.date,
            toDate = petrolWindowCycles.lastOrNull()?.toEntry?.date,
            windowUsed = window
        )

        return vehicle.sources.map { if (it.id == lpgSource.id) lpgState else petrolState }
    }

    private fun resolveStatus(
        mode: RangeMode,
        states: List<SourceRangeState>,
        totalRemaining: Double
    ): RangeStatus {
        if (states.all { it.rangeKm == null }) return RangeStatus.NO_DATA
        if (totalRemaining < 10.0) return RangeStatus.REFUEL_REQUIRED
        if (mode == RangeMode.PHEV) {
            val ev = states.firstOrNull { it.kind == FuelKind.ELECTRIC }
            val fuel = states.firstOrNull { it.kind != FuelKind.ELECTRIC }
            val evRng = ev?.rangeKm ?: 0.0
            val fuelRng = fuel?.rangeKm ?: 0.0
            if (evRng < 5.0 && fuelRng in 10.0..100.0) return RangeStatus.LOW_FUEL_WARNING
            if (evRng < 5.0) return RangeStatus.BATTERY_EMPTY_ON_FUEL
            return RangeStatus.NORMAL
        }
        if (mode == RangeMode.LPG_HYBRID) {
            val lpg = states.firstOrNull { it.kind == FuelKind.LPG }
            val pb = states.firstOrNull { it.kind != FuelKind.LPG }
            val lpgRng = lpg?.rangeKm ?: 0.0
            val pbRng = pb?.rangeKm ?: 0.0
            if (lpgRng < 5.0 && pbRng in 10.0..100.0) return RangeStatus.LOW_FUEL_WARNING
            if (lpgRng < 5.0) return RangeStatus.LPG_EMPTY_ON_PETROL
            return RangeStatus.NORMAL
        }
        if (totalRemaining < 100.0) return RangeStatus.LOW_FUEL_WARNING
        return RangeStatus.NORMAL
    }

    private fun sortEntries(entries: List<Entry>): List<Entry> =
        entries.sortedWith(compareBy({ it.date }, { it.odometer ?: -1L }, { it.id }))

    private fun findLastFull(entries: List<Entry>, sourceId: Long): Entry? =
        entries
            .filter { it.refueling?.sourceId == sourceId && it.refueling?.full == true && it.odometer != null }
            .maxWithOrNull(compareBy({ it.date }, { it.odometer ?: -1L }, { it.id }))

    private fun partialAfter(entries: List<Entry>, sourceId: Long, lastFull: Entry): Double =
        entries
            .filter {
                it.refueling?.sourceId == sourceId &&
                    it.refueling?.full == false &&
                    isAfter(it, lastFull)
            }
            .sumOf { it.refueling?.amount ?: 0.0 }

    private fun isAfter(candidate: Entry, reference: Entry): Boolean =
        compareValuesBy(candidate, reference, { it.date }, { it.odometer ?: -1L }, { it.id }) > 0

    private fun isSameOrAfter(candidate: Entry, reference: Entry): Boolean =
        compareValuesBy(candidate, reference, { it.date }, { it.odometer ?: -1L }, { it.id }) >= 0

    private fun pointsFor(entries: List<Entry>, sourceId: Long): List<RefuelingPoint> =
        entries.mapNotNull { entry ->
            val ref = entry.refueling ?: return@mapNotNull null
            if (ref.sourceId != sourceId) return@mapNotNull null
            val odo = entry.odometer ?: return@mapNotNull null
            RefuelingPoint(entry.id, entry.date, odo, ref.amount, ref.full, ref.skippedPrevious)
        }

    private fun rawCycles(entries: List<Entry>, sourceId: Long): List<Cycle> {
        val pts = entries.filter { it.refueling?.sourceId == sourceId && it.odometer != null }
        val result = mutableListOf<Cycle>()
        var lastFull: Entry? = null
        var pending = 0.0
        for (entry in pts) {
            val ref = entry.refueling ?: continue
            if (ref.skippedPrevious) {
                pending = 0.0
                lastFull = if (ref.full) entry else null
                continue
            }
            if (!ref.full) {
                if (lastFull != null) pending += ref.amount
                continue
            }
            val prev = lastFull
            val curOdo = entry.odometer
            val prevOdo = prev?.odometer
            if (prev != null && curOdo != null && prevOdo != null && curOdo > prevOdo) {
                result.add(Cycle(curOdo - prevOdo, pending + ref.amount, prev, entry))
            }
            pending = 0.0
            lastFull = entry
        }
        return result
    }

    private fun selectCyclesWindow(cycles: List<Cycle>, window: ConsumptionWindow): List<Cycle> {
        if (cycles.isEmpty()) return emptyList()
        return when (window) {
            ConsumptionWindow.LAST -> cycles.takeLast(1)
            ConsumptionWindow.LAST_THREE -> cycles.takeLast(3)
            ConsumptionWindow.ALL -> cycles
        }
    }

    private fun weightedCycleAverage(cycles: List<Cycle>): Double? {
        val totalKm = cycles.sumOf { it.distanceKm }
        val totalAmount = cycles.sumOf { it.amount }
        if (totalKm <= 0L || totalAmount <= 0.0) return null
        return totalAmount / totalKm.toDouble() * 100.0
    }
}
