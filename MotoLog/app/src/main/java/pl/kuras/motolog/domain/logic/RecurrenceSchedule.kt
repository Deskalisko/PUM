package pl.kuras.motolog.domain.logic

import pl.kuras.motolog.common.DateUtils
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.Recurrence
import pl.kuras.motolog.domain.model.RecurrenceUnit
import java.time.LocalDate

object RecurrenceSchedule {

    private const val MAX_OCCURRENCES = 1200

    private fun resolveCycle(recurrence: Recurrence, step: Int, unit: RecurrenceUnit): Pair<Int, RecurrenceUnit>? =
        when (recurrence) {
            Recurrence.NONE -> null
            Recurrence.WEEKLY -> 1 to RecurrenceUnit.WEEKS
            Recurrence.MONTHLY -> 1 to RecurrenceUnit.MONTHS
            Recurrence.YEARLY -> 1 to RecurrenceUnit.YEARS
            Recurrence.CUSTOM -> step.coerceAtLeast(1) to unit
        }

    fun isRecurring(entry: Entry): Boolean = specOf(entry) != null

    /**
     * For leasing/installment series, keeps only the latest entry per vehicle and installment count
     * so historical paid installments (e.g. 1/24..11/24) are not projected again into future months.
     */
    fun activeForForecast(entries: List<Entry>): List<Entry> {
        val result = mutableListOf<Entry>()
        val leasingGroups = linkedMapOf<Triple<Long, Int, String>, MutableList<Entry>>()
        for (entry in entries) {
            val leasing = entry.expense?.leasing
            if (leasing != null) {
                val key = Triple(
                    entry.vehicleId,
                    leasing.installmentsTotal ?: -1,
                    entry.expense?.name?.trim()?.lowercase().orEmpty()
                )
                leasingGroups.getOrPut(key) { mutableListOf() }.add(entry)
            } else {
                result.add(entry)
            }
        }
        leasingGroups.values.forEach { group ->
            val latest = group.maxWithOrNull(
                compareBy({ it.date }, { it.expense?.leasing?.installmentNo ?: 0 }, { it.id })
            )
            if (latest != null) result.add(latest)
        }
        return result
    }

    fun describe(entry: Entry, english: Boolean = false): String? {
        val spec = specOf(entry) ?: return null
        val cycle = if (english) {
            when (spec.unit) {
                RecurrenceUnit.WEEKS -> if (spec.step == 1) "weekly" else "every ${spec.step} wks"
                RecurrenceUnit.MONTHS -> if (spec.step == 1) "monthly" else "every ${spec.step} mos"
                RecurrenceUnit.YEARS -> if (spec.step == 1) "yearly" else "every ${spec.step} yrs"
            }
        } else {
            when (spec.unit) {
                RecurrenceUnit.WEEKS -> if (spec.step == 1) "co tydz." else "co ${spec.step} tyg."
                RecurrenceUnit.MONTHS -> if (spec.step == 1) "co mies." else "co ${spec.step} mies."
                RecurrenceUnit.YEARS -> when {
                    spec.step == 1 -> "co rok"
                    spec.step % 10 in 2..4 && spec.step % 100 !in 12..14 -> "co ${spec.step} lata"
                    else -> "co ${spec.step} lat"
                }
            }
        }
        val untilPrefix = if (english) " · until " else " · do "
        val end = spec.endDate?.let { untilPrefix + DateUtils.formatDate(it.toEpochDay()) }.orEmpty()
        return cycle + end
    }

    fun occurrencesInRange(
        entry: Entry,
        rangeStart: LocalDate,
        rangeEndExclusive: LocalDate
    ): List<LocalDate> {
        val spec = specOf(entry)
        if (spec == null) {
            val single = singleDateOf(entry)?.let(LocalDate::ofEpochDay) ?: return emptyList()
            return if (!single.isBefore(rangeStart) && single.isBefore(rangeEndExclusive)) listOf(single) else emptyList()
        }

        val result = mutableListOf<LocalDate>()
        var k = 0
        while (k < MAX_OCCURRENCES) {
            if (spec.maxOccurrences != null && k >= spec.maxOccurrences) break
            val candidate = advance(spec.startDate, k, spec.step, spec.unit)
            if (spec.endDate != null && candidate.isAfter(spec.endDate)) break
            if (!candidate.isBefore(rangeEndExclusive)) break
            if (!candidate.isBefore(rangeStart)) result.add(candidate)
            k++
        }
        return result
    }

    fun nextReminderDate(
        entry: Entry,
        currentReminderEpochDay: Long,
        today: LocalDate,
        strictAfterCurrent: Boolean
    ): Long? {
        val spec = specOf(entry) ?: return null
        val occurrences = allOccurrences(spec)
        if (occurrences.isEmpty()) return null

        val anchor = occurrences.firstOrNull { it.toEpochDay() >= currentReminderEpochDay } ?: occurrences.last()
        val leadDays = (anchor.toEpochDay() - currentReminderEpochDay).coerceAtLeast(0L)
        val todayEpoch = today.toEpochDay()

        for (occ in occurrences) {
            val remEpoch = occ.toEpochDay() - leadDays
            if (strictAfterCurrent && remEpoch <= currentReminderEpochDay) continue
            if (remEpoch >= todayEpoch) return remEpoch
        }
        return null
    }

    private fun advance(start: LocalDate, k: Int, step: Int, unit: RecurrenceUnit): LocalDate {
        val offset = k.toLong() * step
        return when (unit) {
            RecurrenceUnit.WEEKS -> start.plusWeeks(offset)
            RecurrenceUnit.MONTHS -> start.plusMonths(offset)
            RecurrenceUnit.YEARS -> start.plusYears(offset)
        }
    }

    private fun allOccurrences(spec: Spec): List<LocalDate> {
        val result = mutableListOf<LocalDate>()
        var k = 0
        while (k < MAX_OCCURRENCES) {
            if (spec.maxOccurrences != null && k >= spec.maxOccurrences) break
            val candidate = advance(spec.startDate, k, spec.step, spec.unit)
            if (spec.endDate != null && candidate.isAfter(spec.endDate)) break
            result.add(candidate)
            k++
        }
        return result
    }

    private data class Spec(
        val startDate: LocalDate,
        val step: Int,
        val unit: RecurrenceUnit,
        val endDate: LocalDate?,
        val maxOccurrences: Int?
    )

    private fun specOf(entry: Entry): Spec? {
        val expense = entry.expense ?: return null
        expense.leasing?.let { l ->
            val (step, unit) = resolveCycle(l.recurrence, l.intervalMonths, l.intervalUnit) ?: return null
            val start = LocalDate.ofEpochDay(l.nextDate ?: entry.date)
            val end = l.endDate?.let(LocalDate::ofEpochDay)
            val maxOcc = l.installmentsTotal?.takeIf { it > 0 }?.let { total ->
                (total - (l.installmentNo ?: 1) + 1).coerceAtLeast(0)
            }
            return Spec(start, step, unit, end, maxOcc)
        }
        expense.other?.let { o ->
            val (step, unit) = resolveCycle(o.recurrence, o.intervalMonths, o.intervalUnit) ?: return null
            val start = LocalDate.ofEpochDay(o.nextDate ?: entry.date)
            val end = o.endDate?.let(LocalDate::ofEpochDay)
            return Spec(start, step, unit, end, null)
        }
        return null
    }

    private fun singleDateOf(entry: Entry): Long? {
        val expense = entry.expense ?: return null
        return expense.policy?.validUntil
            ?: expense.inspection?.nextDate
            ?: expense.service?.nextDate
            ?: expense.leasing?.nextDate
            ?: expense.other?.nextDate
    }
}
