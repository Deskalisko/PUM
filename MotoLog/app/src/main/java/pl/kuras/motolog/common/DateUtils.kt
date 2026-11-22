package pl.kuras.motolog.common

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateUtils {

    private val PL: Locale = Locale("pl", "PL")
    private val dateFmt: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy", PL)
    private val monthFmt: DateTimeFormatter = DateTimeFormatter.ofPattern("LLLL yyyy", PL)
    private val shortMonthFmt: DateTimeFormatter = DateTimeFormatter.ofPattern("LLL", PL)

    fun todayEpochDay(): Long = LocalDate.now().toEpochDay()

    fun toLocalDate(epochDay: Long): LocalDate = LocalDate.ofEpochDay(epochDay)

    fun formatDate(epochDay: Long?): String =
        epochDay?.let { toLocalDate(it).format(dateFmt) } ?: ""

    fun formatMonth(epochDay: Long): String = toLocalDate(epochDay).format(monthFmt)

    fun formatShortMonth(epochDay: Long): String = toLocalDate(epochDay).format(shortMonthFmt)

    fun currentMonthKey(): String {
        val d = LocalDate.now()
        return String.format(Locale.ROOT, "%04d-%02d", d.year, d.monthValue)
    }

    fun monthKey(epochDay: Long): String {
        val d = toLocalDate(epochDay)
        return String.format(Locale.ROOT, "%04d-%02d", d.year, d.monthValue)
    }

    fun formatKm(value: Long): String =
        NumberFormat.getIntegerInstance(PL).format(value) + " km"

    fun formatMoney(grosze: Long): String {
        val nf = NumberFormat.getNumberInstance(PL)
        nf.minimumFractionDigits = 2
        nf.maximumFractionDigits = 2
        return nf.format(grosze / 100.0) + " zł"
    }

    fun formatMoney(zloty: Double): String = formatMoney((zloty * 100).toLong())

    fun formatConsumption(value: Double, unit: String): String =
        String.format(PL, "%.1f %s/100 km", value, unit)

    fun formatMoneyInput(grosze: Long): String {
        val nf = NumberFormat.getNumberInstance(PL)
        nf.minimumFractionDigits = 2
        nf.maximumFractionDigits = 2
        return nf.format(grosze / 100.0)
    }

    fun parseMoneyToGrosze(text: String): Long? =
        parseNumber(text)?.let { Math.round(it * 100.0) }

    private val groupingSpace = Regex("[\\s\\u00A0\\u202F]")

    fun parseNumber(text: String): Double? =
        text.replace(groupingSpace, "").replace(",", ".").toDoubleOrNull()

    fun parseLong(text: String): Long? =
        text.replace(groupingSpace, "").toLongOrNull()
}
