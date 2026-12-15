package pl.kuras.motolog.ui.ocr

data class ParsedReceipt(val amount: Double?, val unitPrice: Long?, val cost: Long?)

object ReceiptParser {

    private val decimal = Regex("""(\d{1,3}(?:[ ]\d{3})*[.,]\d{1,2})""")

    fun parse(text: String): ParsedReceipt {
        val lower = text.lowercase()

        var amount: Double? = null
        val literMatch = Regex("""(\d+[.,]\d{1,2})\s*(?:l|litr)""").find(lower)
        if (literMatch != null) {
            amount = literMatch.groupValues[1].replace(",", ".").toDoubleOrNull()
        }

        var costZloty: Double? = null
        for (keyword in listOf("do zapłaty", "do zaplaty", "razem", "suma", "total", "kwota")) {
            val index = lower.indexOf(keyword)
            if (index >= 0) {
                val sub = lower.substring(index)
                val match = Regex("""(\d+[.,]\d{2})""").find(sub)
                if (match != null) {
                    costZloty = match.groupValues[1].replace(",", ".").toDoubleOrNull()
                    break
                }
            }
        }
        if (costZloty == null) {
            costZloty = decimal.findAll(lower)
                .mapNotNull { it.groupValues[1].replace(" ", "").replace(",", ".").toDoubleOrNull() }
                .maxOrNull()
        }

        var priceZloty: Double? = null
        val priceMatch = Regex("""(\d+[.,]\d{2})\s*(?:zł|/l|zł/l)""").find(lower)
        if (priceMatch != null) {
            priceZloty = priceMatch.groupValues[1].replace(",", ".").toDoubleOrNull()
        }
        if (priceZloty == null && costZloty != null && amount != null && amount!! > 0.0) {
            priceZloty = costZloty!! / amount!!
        }

        return ParsedReceipt(
            amount = amount,
            unitPrice = priceZloty?.let { Math.round(it * 100.0) },
            cost = costZloty?.let { Math.round(it * 100.0) }
        )
    }
}
