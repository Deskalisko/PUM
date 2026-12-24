package pl.kuras.motolog.widget

import pl.kuras.motolog.domain.logic.FuelLevelEstimator
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.Vehicle
import kotlin.math.roundToLong

enum class LaunchTarget {
    ADD_REFUELING,
    SCAN_RECEIPT,
    ADD_EXPENSE
}

data class LaunchRequest(
    val target: LaunchTarget,
    val vehicleId: Long? = null
)

data class WidgetVehicleSnapshot(
    val vehicleId: Long,
    val title: String,
    val index: Int,
    val totalCount: Int,
    val rangeKm: Long?,
    val isEnglish: Boolean
)

object MotoLogWidgetLogic {
    const val ACTION_ADD_REFUELING = "pl.kuras.motolog.action.ADD_REFUELING"
    const val ACTION_SCAN_RECEIPT = "pl.kuras.motolog.action.SCAN_RECEIPT"
    const val ACTION_ADD_EXPENSE = "pl.kuras.motolog.action.ADD_EXPENSE"
    const val EXTRA_VEHICLE_ID = "pl.kuras.motolog.extra.VEHICLE_ID"

    fun parseLaunchRequest(action: String?, vehicleIdExtra: Long): LaunchRequest? {
        val target = when (action) {
            ACTION_ADD_REFUELING -> LaunchTarget.ADD_REFUELING
            ACTION_SCAN_RECEIPT -> LaunchTarget.SCAN_RECEIPT
            ACTION_ADD_EXPENSE -> LaunchTarget.ADD_EXPENSE
            else -> return null
        }
        return LaunchRequest(
            target = target,
            vehicleId = vehicleIdExtra.takeIf { it > 0L }
        )
    }

    fun resolveVehicle(
        vehicles: List<Vehicle>,
        selectedWidgetVehicleId: Long?,
        activeAppVehicleId: Long?
    ): Vehicle? {
        if (vehicles.isEmpty()) return null
        selectedWidgetVehicleId?.let { id ->
            vehicles.firstOrNull { it.id == id }?.let { return it }
        }
        activeAppVehicleId?.let { id ->
            vehicles.firstOrNull { it.id == id }?.let { return it }
        }
        return vehicles.first()
    }

    fun nextVehicleId(vehicles: List<Vehicle>, currentVehicleId: Long?): Long? {
        if (vehicles.isEmpty()) return null
        if (vehicles.size == 1) return vehicles.first().id
        val currentIdx = vehicles.indexOfFirst { it.id == currentVehicleId }
        val nextIdx = if (currentIdx < 0) 0 else (currentIdx + 1) % vehicles.size
        return vehicles[nextIdx].id
    }

    fun buildSnapshot(
        vehicles: List<Vehicle>,
        vehicle: Vehicle,
        vehicleEntries: List<Entry>,
        todayEpochDay: Long,
        isEnglish: Boolean
    ): WidgetVehicleSnapshot {
        val idx = vehicles.indexOfFirst { it.id == vehicle.id }.coerceAtLeast(0)
        val estimate = FuelLevelEstimator.estimate(
            vehicle = vehicle,
            entries = vehicleEntries,
            todayEpochDay = todayEpochDay
        )
        val rangeKm = estimate.totalRangeKm
            .takeIf { it.isFinite() && it >= 0.0 && estimate.perSource.isNotEmpty() }
            ?.roundToLong()
        val fullTitle = "${vehicle.make} ${vehicle.model}".trim().ifBlank { vehicle.plate }
        return WidgetVehicleSnapshot(
            vehicleId = vehicle.id,
            title = fullTitle,
            index = idx,
            totalCount = vehicles.size,
            rangeKm = rangeKm,
            isEnglish = isEnglish
        )
    }
}
