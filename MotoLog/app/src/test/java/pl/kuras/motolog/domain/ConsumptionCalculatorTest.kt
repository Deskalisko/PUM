package pl.kuras.motolog.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import pl.kuras.motolog.data.local.RefuelingPoint
import pl.kuras.motolog.domain.logic.ConsumptionCalculator

class ConsumptionCalculatorTest {

    @Test
    fun computesConsumptionBetweenFullTankingsAndHonorsSkipFlag() {
        val points = listOf(
            RefuelingPoint(1L, 1L, 1000L, 40.0, isFull = true, wasSkipped = false),
            RefuelingPoint(2L, 2L, 1500L, 35.0, isFull = true, wasSkipped = false),
            RefuelingPoint(3L, 3L, 1900L, 30.0, isFull = true, wasSkipped = true),
            RefuelingPoint(4L, 4L, 2400L, 34.0, isFull = true, wasSkipped = false)
        )

        val result = ConsumptionCalculator.compute(points)

        assertEquals(2, result.points.size)
        assertEquals(7.0, result.points[0].consumption, 0.001)
        assertEquals(6.8, result.points[1].consumption, 0.001)
        assertNotNull(result.average)
        assertEquals(6.9, result.average!!, 0.001)
    }

    @Test
    fun includesPartialTankingsInNextFullInterval() {
        val points = listOf(
            RefuelingPoint(1L, 1L, 1000L, 40.0, isFull = true, wasSkipped = false),
            RefuelingPoint(2L, 2L, 1200L, 10.0, isFull = false, wasSkipped = false),
            RefuelingPoint(3L, 3L, 1500L, 35.0, isFull = true, wasSkipped = false)
        )

        val result = ConsumptionCalculator.compute(points)

        assertEquals(1, result.points.size)
        assertEquals((10.0 + 35.0) / 500.0 * 100.0, result.points[0].consumption, 0.001)
    }

    @Test
    fun returnsNullAverageWhenNoData() {
        val result = ConsumptionCalculator.compute(emptyList())
        assertEquals(0, result.points.size)
        assertEquals(null, result.average)
    }
}
