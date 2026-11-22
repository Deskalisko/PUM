package pl.kuras.motolog.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import pl.kuras.motolog.common.DateUtils

class MoneyParsingTest {

    @Test
    fun parsesFormattedMoneyWithGroupingSpaces() {
        assertEquals(168000L, DateUtils.parseMoneyToGrosze(DateUtils.formatMoneyInput(168000L)))
    }

    @Test
    fun parsesNonBreakingAndNarrowSpaces() {
        assertEquals(168000L, DateUtils.parseMoneyToGrosze("1\u00A0680,00"))
        assertEquals(168000L, DateUtils.parseMoneyToGrosze("1\u202F680,00"))
        assertEquals(168000L, DateUtils.parseMoneyToGrosze(" 1 680,00 "))
    }

    @Test
    fun blankAndInvalidReturnNull() {
        assertEquals(null, DateUtils.parseMoneyToGrosze(""))
        assertEquals(null, DateUtils.parseMoneyToGrosze("abc"))
    }
}
