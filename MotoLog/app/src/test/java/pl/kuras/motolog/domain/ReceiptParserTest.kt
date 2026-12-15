package pl.kuras.motolog.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import pl.kuras.motolog.ui.ocr.ReceiptParser

class ReceiptParserTest {

    @Test
    fun parse_polishFuelReceipt_extractsAmountPriceAndCost() {
        val text = """
            STACJA PALIW ORLEN
            PB 95   42,50 l x 6,49 zł/l
            DO ZAPŁATY: 275,83 PLN
        """.trimIndent()

        val parsed = ReceiptParser.parse(text)

        assertNotNull(parsed.amount)
        assertEquals(42.50, parsed.amount!!, 0.001)
        assertEquals(649L, parsed.unitPrice)
        assertEquals(27583L, parsed.cost)
    }

    @Test
    fun parse_computesUnitPriceWhenMissingExplicitPrice() {
        val text = """
            ON VERVA 30.00 litr
            SUMA 195.00
        """.trimIndent()

        val parsed = ReceiptParser.parse(text)

        assertEquals(30.0, parsed.amount!!, 0.001)
        assertEquals(19500L, parsed.cost)
        assertEquals(650L, parsed.unitPrice)
    }
}
