package pl.kuras.motolog.domain

import org.junit.Assert.assertTrue
import org.junit.Test
import pl.kuras.motolog.domain.logic.Validation

class ValidationTest {

    @Test
    fun validVehiclePasses() {
        val errors = Validation.vehicle("Toyota", "Corolla", "RZ 1KT", 2020, 50.0)
        assertTrue(errors.isEmpty())
    }

    @Test
    fun invalidVehicleReturnsErrors() {
        val errors = Validation.vehicle("T", "", "RZ", 1800, 0.5)
        assertTrue(errors.isNotEmpty())
    }

    @Test
    fun odometerMustIncreaseAndStayBelowNext() {
        assertTrue(Validation.odometer(900L, 1000L, null).isNotEmpty())
        assertTrue(Validation.odometer(1200L, 1000L, 1100L).isNotEmpty())
        assertTrue(Validation.odometer(1050L, 1000L, 1100L).isEmpty())
    }

    @Test
    fun refuelingCostMustMatchAmountAndPrice() {
        assertTrue(Validation.refuelingCost(30.0, 600L, 18000L).isEmpty())
        assertTrue(Validation.refuelingCost(30.0, 600L, 17000L).isNotEmpty())
    }
}
