package pl.kuras.motolog.ui.ocr

import pl.kuras.motolog.domain.model.FuelKind
import kotlin.math.abs
import kotlin.math.roundToLong

data class ParsedReceipt(
    val amount: Double?,
    val unitPrice: Long?,
    val cost: Long?,
    val label: String? = null,
    val fuelKind: FuelKind? = null
)

object ReceiptParser {

    private val fuelHints = listOf(
        "95", "98", "e5", "e10", "b7", "pb", "on", "diesel", "ekodiesel", "verva",
        "effecta", "miles", "v-power", "vpower", "ultimate", "eurosuper", "dynamic",
        "lpg", "autogaz", "gaz", "paliwo", "benzyna", "olej nap", "kwh", "energia",
        "adblue", "suprema", "pro", "evo", "fuelsave", "ładowanie", "ladowanie"
    )

    private val nonFuelWords = listOf(
        "baton", "kawa", "hot dog", "hotdog", "zapiekanka", "woda", "napój", "napoj",
        "płyn", "plyn", "spryskiw", "żarówka", "zarowka", "myjnia", "olej silnikowy",
        "5w30", "5w40", "10w40", "chips", "kanapka", "ciastko"
    )

    private val badTotalWords = listOf(
        "ptu", "vat", "sp.op", "sp op", "sp . op", "sprzedaż op", "sprzedaz op",
        "podatek", "reszta", "gotówka", "gotowka", "karta", "punkt", "vitay",
        "rabat", "opust", "netto"
    )

    private val mulPattern = Regex(
        """(\d{1,4}[.,]\d{1,3})\s*(?:l|litr(?:ów|y)?|kwh|szt)?\s*[*x×]\s*(\d{1,2}[., ]\d{2,3})(?:\s+(\d{1,4}[., -]{1,2}\d{2,3}))?""",
        RegexOption.IGNORE_CASE
    )
    private val pairPattern = Regex(
        """(\d{1,4}[.,]\d{1,3})\s*(?:l|litr(?:ów|y)?|kwh|1\s*[*x×]|l\s*[*x×]|[*x×])?\s*(\d{1,2}[., ]\d{2,3})(?:\s+(\d{1,4}[., -]{1,2}\d{2,3}))?""",
        RegexOption.IGNORE_CASE
    )
    private val literPattern = Regex("""(\d{1,3}[.,]\d{1,3})\s*(?:l|litr(?:ów|y)?|kwh)\b""", RegexOption.IGNORE_CASE)
    private val unitPricePattern = Regex("""(\d{1,2}[.,]\d{2,3})\s*(?:zł|pln)?\s*/\s*(?:l|litr|kwh)\b""", RegexOption.IGNORE_CASE)
    private val moneyPattern = Regex("""(\d{1,3}(?:[ ]\d{3})*[., ]\d{2})""")
    private val totalKeywordPattern = Regex("""\b(do zapłaty|do zaplaty|razem|suma|total|kwota|wartość|wartosc)\b""")

    private data class Candidate(
        val score: Double,
        val lineIndex: Int,
        val amount: Double,
        val price: Double,
        val lineTotal: Double,
        val label: String?,
        val fuelKind: FuelKind?
    )

    internal fun detectFuelKind(raw: String): FuelKind? {
        val low = raw.lowercase()
        return when {
            "lpg" in low || "autogaz" in low || "gaz" in low -> FuelKind.LPG
            "kwh" in low || "energia" in low || "ładowanie" in low || "ladowanie" in low -> FuelKind.ELECTRIC
            "diesel" in low || "ekodiesel" in low || "olej nap" in low || Regex("""\bb7\b""").containsMatchIn(low) ||
                Regex("""\bon\b""").containsMatchIn(low) ||
                ("verva" in low && !Regex("""\b9[58]\b""").containsMatchIn(low)) ||
                ("effecta" in low && !Regex("""\b9[58]\b""").containsMatchIn(low)) -> FuelKind.DIESEL
            Regex("""(?:^|[^.,\d])(?:pb\s*)?98(?:\b|[^.,\d])""").containsMatchIn(low) ||
                Regex("""(?:^|[^.,\d])(?:pb\s*)?95(?:\b|[^.,\d])""").containsMatchIn(low) ||
                "eurosuper" in low || Regex("""\be(10|5)\b""").containsMatchIn(low) || "benzyna" in low -> FuelKind.PETROL_95
            else -> null
        }
    }

    private fun extractLabel(line: String, prevLine: String, matchStart: Int): String? {
        val prefix = line.substring(0, matchStart).trim(' ', ':', '-', '*')
        if (prefix.isNotEmpty() && prefix.any(Char::isLetter)) return prefix.take(32)
        val prev = prevLine.trim(' ', ':', '-', '*')
        if (prev.isNotEmpty() && prev.any(Char::isLetter) && badTotalWords.none { it in prev.lowercase() }) {
            return prev.take(32)
        }
        return null
    }

    private fun parseNum(raw: String): Double? {
        var s = raw.trim().replace(",", ".").replace(".-", ".").replace("-.", ".")
        if ("-" in s) {
            val parts = s.split("-")
            if (parts.size == 2 && parts[0].all(Char::isDigit) && parts[1].all(Char::isDigit)) {
                s = "${parts[0]}.${parts[1].take(2)}"
            }
        }
        if (" " in s) {
            val parts = s.split(Regex("""\s+"""))
            s = if (parts.size == 2 && parts[1].length == 2 && parts[0].all(Char::isDigit) && parts[1].all(Char::isDigit)) {
                "${parts[0]}.${parts[1]}"
            } else {
                parts.joinToString("")
            }
        }
        return s.toDoubleOrNull()
    }

    private fun stripGluedOctane(amt: Double): Double {
        if (amt <= 500.0) return amt
        val text = amt.toString()
        return if (text.startsWith("95") || text.startsWith("98")) {
            text.drop(2).toDoubleOrNull() ?: amt
        } else {
            amt
        }
    }

    fun parse(text: String): ParsedReceipt =
        parseAll(text).firstOrNull() ?: ParsedReceipt(null, null, null)

    fun parseAll(text: String): List<ParsedReceipt> {
        val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }

        var receiptTotal: Double? = null
        for (line in lines) {
            val low = line.lowercase()
            if (badTotalWords.any { it in low }) continue
            if (totalKeywordPattern.containsMatchIn(low)) {
                val matches = moneyPattern.findAll(low).toList()
                if (matches.isNotEmpty()) {
                    receiptTotal = parseNum(matches.last().groupValues[1])
                    break
                }
            }
        }

        val perLineBest = mutableMapOf<Int, Candidate>()
        for (i in lines.indices) {
            val low = lines[i].lowercase()
            val prevLine = if (i > 0) lines[i - 1] else ""
            val prevLow = prevLine.lowercase()
            if (nonFuelWords.any { it in low }) continue
            val hasHint = fuelHints.any { it in low || it in prevLow }

            for ((pat, hasMul) in listOf(mulPattern to true, pairPattern to false)) {
                for (m in pat.findAll(low)) {
                    val rawAmt = parseNum(m.groupValues[1]) ?: continue
                    val amt = stripGluedOctane(rawAmt)
                    val prc = parseNum(m.groupValues[2]) ?: continue
                    val lineTotal = m.groupValues[3].takeIf { it.isNotEmpty() }?.let(::parseNum)
                    if (amt !in 0.5..500.0 || prc !in 0.5..30.0) continue
                    if (!hasHint && amt == amt.toLong().toDouble() && amt <= 10.0) continue
                    val expected = amt * prc
                    if (lineTotal != null && abs(lineTotal - expected) > 1.5) continue
                    if (!hasMul && lineTotal == null) {
                        if (receiptTotal == null || abs(expected - receiptTotal) > 1.5) continue
                    }
                    val score = (if (hasHint) 1000.0 else 0.0) + (if (hasMul) 200.0 else 0.0) + expected
                    val label = extractLabel(lines[i], prevLine, m.range.first)
                    val kind = detectFuelKind(label ?: lines[i])
                    val cand = Candidate(score, i, amt, prc, lineTotal ?: expected, label, kind)
                    val existing = perLineBest[i]
                    if (existing == null || score > existing.score) {
                        perLineBest[i] = cand
                    }
                }
            }
        }

        var candidates = perLineBest.values.sortedBy { it.lineIndex }
        if (candidates.isNotEmpty()) {
            val maxScore = candidates.maxOf { it.score }
            if (maxScore >= 1000.0) {
                candidates = candidates.filter { it.score >= 1000.0 }
            }
            val single = candidates.size == 1
            return candidates.map { c ->
                val costZ = if (single && receiptTotal != null && receiptTotal <= c.lineTotal + 0.50) {
                    receiptTotal
                } else {
                    Math.round(c.lineTotal * 100.0) / 100.0
                }
                ParsedReceipt(
                    amount = Math.round(c.amount * 1000.0) / 1000.0,
                    unitPrice = (c.price * 100.0).roundToLong(),
                    cost = (costZ * 100.0).roundToLong(),
                    label = c.label,
                    fuelKind = c.fuelKind
                )
            }
        }

        val fuelOnlyText = lines.filterNot { line ->
            val low = line.lowercase()
            nonFuelWords.any { it in low }
        }.joinToString("\n").lowercase()
        var amount: Double? = null
        var priceZloty: Double? = null
        literPattern.find(fuelOnlyText)?.let { amount = parseNum(it.groupValues[1]) }
        unitPricePattern.find(fuelOnlyText)?.let { priceZloty = parseNum(it.groupValues[1]) }

        var costZloty = receiptTotal
        if (costZloty == null) {
            costZloty = moneyPattern.findAll(text.lowercase())
                .mapNotNull { parseNum(it.groupValues[1]) }
                .maxOrNull()
        }
        if (priceZloty == null && costZloty != null && amount != null && amount!! > 0.0) {
            priceZloty = costZloty / amount!!
        }

        if (amount == null && priceZloty == null && costZloty == null) return emptyList()
        return listOf(
            ParsedReceipt(
                amount = amount?.let { Math.round(it * 1000.0) / 1000.0 },
                unitPrice = priceZloty?.let { (it * 100.0).roundToLong() },
                cost = costZloty?.let { (it * 100.0).roundToLong() },
                fuelKind = detectFuelKind(fuelOnlyText)
            )
        )
    }
}
