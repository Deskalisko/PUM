package pl.kuras.motolog.domain.logic

object RangeCalculator {

    data class RangeResult(
        val rangeKm: Double,
        val usedFuel: Double,
        val remainingFuel: Double
    )

    fun compute(
        capacity: Double,
        consumption: Double,
        lastFullOdometer: Long,
        currentOdometer: Long
    ): RangeResult? {
        if (capacity <= 0.0 || consumption <= 0.0 || currentOdometer < lastFullOdometer) return null
        val distance = (currentOdometer - lastFullOdometer).toDouble()
        val used = distance * consumption / 100.0
        val remaining = (capacity - used).coerceAtLeast(0.0)
        val range = remaining / consumption * 100.0
        return RangeResult(range, used, remaining)
    }

    fun rangeFromBudget(
        budgetGrosze: Long,
        unitPriceGroszePerUnit: Long,
        consumption: Double
    ): Double? {
        if (unitPriceGroszePerUnit <= 0L || consumption <= 0.0 || budgetGrosze <= 0L) return null
        val units = budgetGrosze.toDouble() / unitPriceGroszePerUnit.toDouble()
        return units / consumption * 100.0
    }

    fun neededForRoute(distanceKm: Double, consumption: Double): Double =
        distanceKm * consumption / 100.0
}
