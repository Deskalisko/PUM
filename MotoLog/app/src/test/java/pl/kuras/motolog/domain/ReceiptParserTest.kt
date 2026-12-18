package pl.kuras.motolog.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import pl.kuras.motolog.domain.model.FuelKind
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

    @Test
    fun parse_orlenFiscalReceiptWithoutLiterSuffix_ignoresSumaPtu() {
        val text = """
            ORLEN
            Polski Koncern Naftowy ORLEN S.A.
            08-07-2017 18:39 W305442
            PARAGON FISKALNY
            EUROSUPER 95D(6) 47.71*4.29 204.68A
            SP.OP.A: 204.68 PTU 23% 38.27
            Suma PTU: 38.27
            Suma: PLN 204.68
            Gotówka: 204.70
            Reszta: 0.02
        """.trimIndent()

        val parsed = ReceiptParser.parse(text)

        assertEquals(47.71, parsed.amount!!, 0.001)
        assertEquals(429L, parsed.unitPrice)
        assertEquals(20468L, parsed.cost)
    }

    @Test
    fun parse_receiptWithSnackAndThreeDecimalLiters_picksFuelLine() {
        val text = """
            Circle K Polska
            PARAGON FISKALNY
            HOT DOG 1*9.99 9.99A
            MILES 95 41.200 * 6.45 265.74A
            SUMA PTU 51.56
            SUMA PLN 275.73
        """.trimIndent()

        val parsed = ReceiptParser.parse(text)

        assertEquals(41.20, parsed.amount!!, 0.001)
        assertEquals(645L, parsed.unitPrice)
        assertEquals(26574L, parsed.cost)
    }

    @Test
    fun parse_evChargingKwh_extractsEnergyAndPrice() {
        val text = """
            GREENWAY POLSKA
            PARAGON FISKALNY
            Energia DC 32,45 kWh x 2,95 95,73A
            RAZEM PLN 95,73
        """.trimIndent()

        val parsed = ReceiptParser.parse(text)

        assertEquals(32.45, parsed.amount!!, 0.001)
        assertEquals(295L, parsed.unitPrice)
        assertEquals(9573L, parsed.cost)
    }

    @Test
    fun parse_splitHintLineAndMultiplicationLine_stillMatchesFuel() {
        val text = """
            AMIC ENERGY
            PB 95 E10
            35,00*6,39 223,65A
            SUMA PLN 223,65
        """.trimIndent()

        val parsed = ReceiptParser.parse(text)

        assertEquals(35.0, parsed.amount!!, 0.001)
        assertEquals(639L, parsed.unitPrice)
        assertEquals(22365L, parsed.cost)
    }

    @Test
    fun parse_ocrArtifacts_droppedMultiply_lAs1_gluedOctane_andShopItems() {
        val droppedMul = """
            Shell V-Power 95
            51,716 6,40 330,98A
            BATON PROTEINOWY 2*6,49 12,98B
            RAZEM PLN 330,98
        """.trimIndent()
        val p1 = ReceiptParser.parse(droppedMul)
        assertEquals(51.716, p1.amount!!, 0.001)
        assertEquals(640L, p1.unitPrice)
        assertEquals(33098L, p1.cost)

        val lAsOneAndGlued = """
            FuelSave 9540,95 1*5,93 242,83A
            PŁYN ZIMOWY 1*29,99 29,99B
            RAZEM PLN 272,82
        """.trimIndent()
        val p2 = ReceiptParser.parse(lAsOneAndGlued)
        assertEquals(40.95, p2.amount!!, 0.001)
        assertEquals(593L, p2.unitPrice)
        assertEquals(24283L, p2.cost)

        val spaceInPrice = """
            MILESPLUS 98 23.585*6 64 156 60A
            KAWA LATTE 2*11.99 23 .98B
            SUMA PLN 180.58
        """.trimIndent()
        val p3 = ReceiptParser.parse(spaceInPrice)
        assertEquals(23.585, p3.amount!!, 0.001)
        assertEquals(664L, p3.unitPrice)
        assertEquals(15660L, p3.cost)
    }

    @Test
    fun parseAll_twoFuelsAndShopItemsInBetween_returnsBothForUserChoice() {
        val text = """
            ANWIM S.A. - STACJA MOYA
            PARAGON FISKALNY
            KAWA LATTE 2*11,99 23,98B
            EUROSUPER 95D(6) 28,11 × 6,90 193,96A
            OLEJ SILNIKOWY 5W30 1L 1*49,99 49,99B
            LPG AUTOGAZ 35,218 × 2,73 96,15A
            DO ZAPŁATY: PLN 364,08
        """.trimIndent()

        val items = ReceiptParser.parseAll(text)

        assertEquals(2, items.size)
        assertEquals(28.11, items[0].amount!!, 0.001)
        assertEquals(690L, items[0].unitPrice)
        assertEquals(19396L, items[0].cost)
        assertEquals("eurosuper 95d(6)", items[0].label?.lowercase())

        assertEquals(35.218, items[1].amount!!, 0.001)
        assertEquals(273L, items[1].unitPrice)
        assertEquals(9615L, items[1].cost)
        assertEquals("lpg autogaz", items[1].label?.lowercase())
        assertEquals(FuelKind.PETROL_95, items[0].fuelKind)
        assertEquals(FuelKind.LPG, items[1].fuelKind)
    }
}
