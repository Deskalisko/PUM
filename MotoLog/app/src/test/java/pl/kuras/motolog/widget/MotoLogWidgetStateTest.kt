package pl.kuras.motolog.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.PowerSource
import pl.kuras.motolog.domain.model.Vehicle

class MotoLogWidgetStateTest {

    private fun vehicle(id: Long, make: String, model: String) = Vehicle(
        id = id,
        make = make,
        model = model,
        plate = "RZ $id",
        year = 2022,
        initialOdometer = 10_000L,
        photoPath = null,
        sources = listOf(PowerSource(id = id * 10, vehicleId = id, kind = FuelKind.PETROL_95, capacity = 50.0, consumption = 7.0))
    )

    @Test
    fun resolveVehiclePrefersPinnedThenActiveThenFirst() {
        val list = listOf(vehicle(1, "Skoda", "Octavia"), vehicle(2, "Toyota", "RAV4"))
        assertEquals(2L, MotoLogWidgetLogic.resolveVehicle(list, selectedWidgetVehicleId = 2L, activeAppVehicleId = 1L)?.id)
        assertEquals(1L, MotoLogWidgetLogic.resolveVehicle(list, selectedWidgetVehicleId = 99L, activeAppVehicleId = 1L)?.id)
        assertEquals(1L, MotoLogWidgetLogic.resolveVehicle(list, selectedWidgetVehicleId = null, activeAppVehicleId = null)?.id)
        assertNull(MotoLogWidgetLogic.resolveVehicle(emptyList(), selectedWidgetVehicleId = 1L, activeAppVehicleId = 1L))
    }

    @Test
    fun nextVehicleIdCyclesAcrossGarage() {
        val list = listOf(vehicle(1, "Skoda", "Octavia"), vehicle(2, "Toyota", "RAV4"), vehicle(3, "Yamaha", "MT-07"))
        assertEquals(2L, MotoLogWidgetLogic.nextVehicleId(list, 1L))
        assertEquals(3L, MotoLogWidgetLogic.nextVehicleId(list, 2L))
        assertEquals(1L, MotoLogWidgetLogic.nextVehicleId(list, 3L))
        assertEquals(1L, MotoLogWidgetLogic.nextVehicleId(list, null))
        assertNull(MotoLogWidgetLogic.nextVehicleId(emptyList(), 1L))
    }

    @Test
    fun parseLaunchRequestHandlesShortcutsAndVehicleExtras() {
        val refuel = MotoLogWidgetLogic.parseLaunchRequest(MotoLogWidgetLogic.ACTION_ADD_REFUELING, 2L)
        assertEquals(LaunchTarget.ADD_REFUELING, refuel?.target)
        assertEquals(2L, refuel?.vehicleId)

        val scan = MotoLogWidgetLogic.parseLaunchRequest(MotoLogWidgetLogic.ACTION_SCAN_RECEIPT, -1L)
        assertEquals(LaunchTarget.SCAN_RECEIPT, scan?.target)
        assertNull(scan?.vehicleId)

        val expense = MotoLogWidgetLogic.parseLaunchRequest(MotoLogWidgetLogic.ACTION_ADD_EXPENSE, 5L)
        assertEquals(LaunchTarget.ADD_EXPENSE, expense?.target)
        assertEquals(5L, expense?.vehicleId)

        assertNull(MotoLogWidgetLogic.parseLaunchRequest("android.intent.action.MAIN", 1L))
    }
}
