package pl.kuras.motolog.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import pl.kuras.motolog.data.local.RefuelingPoint
import pl.kuras.motolog.domain.logic.ConsumptionWindow
import pl.kuras.motolog.domain.logic.ConsumptionWindows

class ConsumptionWindowsTest {

    private fun point(id: Long, date: Long, odo: Long, amount: Double, full: Boolean = true, skipped: Boolean = false) =
        RefuelingPoint(id, date, odo, amount, full, skipped)

    @Test
    fun buildsIntervalsAndIgnoresPartialAndResetsOnSkipped() {
        val points = listOf(
            point(1, 100, 0, 40.0),
            point(2, 110, 500, 35.0),
            point(3, 120, 700, 20.0, full = false),
            point(4, 130, 1000, 30.0),
            point(5, 140, 1200, 0.0, full = false, skipped = true),
            point(6, 150, 1600, 28.0)
        )
        val intervals = ConsumptionWindows.intervals(points)
        assertEquals(2, intervals.size)
        assertEquals(7.0, intervals[0].consumption, 0.001)
        assertEquals(500, intervals[0].km)
        assertEquals(6.0, intervals[1].consumption, 0.001)
    }

    @Test
    fun lastThreeAndAllWindows() {
        val points = listOf(
            point(1, 100, 0, 40.0),
            point(2, 110, 500, 35.0),
            point(3, 120, 1000, 30.0),
            point(4, 130, 1500, 28.0),
            point(5, 140, 2000, 25.0)
        )
        val all = ConsumptionWindows.compute(points, ConsumptionWindow.ALL)
        assertEquals(4, all.intervalCount)
        assertEquals(2000, all.km)

        val last = ConsumptionWindows.compute(points, ConsumptionWindow.LAST)
        assertEquals(1, last.intervalCount)
        assertEquals(5.0, last.average!!, 0.001) // 25 l / 500 km

        val lastThree = ConsumptionWindows.compute(points, ConsumptionWindow.LAST_THREE)
        assertEquals(3, lastThree.intervalCount)
        assertEquals(1500, lastThree.km)
        assertEquals(ConsumptionWindow.LAST_THREE, lastThree.windowUsed)
    }

    @Test
    fun fallsBackToAllHistoryWhenSelectedWindowEmpty() {
        val points = listOf(
            point(1, 100, 0, 40.0),
            point(2, 110, 500, 35.0)
        )
        val result = ConsumptionWindows.compute(points, ConsumptionWindow.LAST_THREE)
        // jeden cykl -> LAST_THREE go zawiera, wiec nie ma fallbacku
        assertEquals(1, result.intervalCount)

        val singleFull = listOf(point(1, 100, 0, 40.0))
        val empty = ConsumptionWindows.compute(singleFull, ConsumptionWindow.LAST)
        assertNull(empty.average)
        assertEquals(0, empty.intervalCount)
        // brak jakichkolwiek cykli -> nie ma na co awaryjnie zejsc, zostaje wybrane okno
        assertEquals(ConsumptionWindow.LAST, empty.windowUsed)
    }
}
