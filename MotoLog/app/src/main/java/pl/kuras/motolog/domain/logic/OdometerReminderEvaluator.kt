package pl.kuras.motolog.domain.logic

import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.Reminder
import pl.kuras.motolog.domain.model.Vehicle
import kotlin.math.max

enum class OdometerStage {
    APPROACHING,
    DUE
}

data class OdometerReminderAlert(
    val entry: Entry,
    val serviceName: String,
    val targetOdometer: Long,
    val currentOdometer: Long,
    val remainingKm: Long,
    val stage: OdometerStage
) {
    val dedupKey: String
        get() = "${entry.id}:$targetOdometer:${stage.name}"
}

sealed interface UpcomingHomeReminder {
    data class Timed(val reminder: Reminder, val entry: Entry, val daysLeft: Long) : UpcomingHomeReminder
    data class ByOdometer(val alert: OdometerReminderAlert) : UpcomingHomeReminder
}

object OdometerReminderEvaluator {

    const val DAYS_THRESHOLD = 30L
    const val ODOMETER_LEAD_KM = 1000L

    fun currentOdometer(vehicle: Vehicle?, entries: List<Entry>): Long {
        val fromEntries = entries.mapNotNull { it.odometer }.maxOrNull() ?: 0L
        return max(vehicle?.initialOdometer ?: 0L, fromEntries)
    }

    fun activeServiceAlerts(vehicle: Vehicle?, entries: List<Entry>): List<OdometerReminderAlert> {
        val currentOdo = currentOdometer(vehicle, entries)
        val latestByCategory = entries
            .filter { it.expense?.service != null }
            .groupBy { it.expense!!.service!!.serviceCategory }
            .mapValues { (_, list) ->
                list.maxWithOrNull(compareBy<Entry>({ it.date }, { it.odometer ?: Long.MIN_VALUE }, { it.id }))
            }
            .values
            .filterNotNull()

        return latestByCategory.mapNotNull { entry ->
            val service = entry.expense?.service ?: return@mapNotNull null
            val targetOdo = service.nextOdometer ?: return@mapNotNull null
            val remaining = targetOdo - currentOdo
            val stage = if (remaining <= 0L) OdometerStage.DUE else OdometerStage.APPROACHING
            OdometerReminderAlert(
                entry = entry,
                serviceName = entry.expense.name,
                targetOdometer = targetOdo,
                currentOdometer = currentOdo,
                remainingKm = remaining,
                stage = stage
            )
        }.sortedBy { it.remainingKm }
    }

    fun findTriggeredAlerts(vehicle: Vehicle?, entries: List<Entry>): List<OdometerReminderAlert> =
        activeServiceAlerts(vehicle, entries).filter { it.remainingKm <= ODOMETER_LEAD_KM }

    fun findNextHomeReminder(
        vehicle: Vehicle?,
        entries: List<Entry>,
        todayEpoch: Long
    ): UpcomingHomeReminder? {
        val timedPair = entries
            .flatMap { entry -> entry.reminders.map { it to entry } }
            .filter { (rem, _) -> rem.date in todayEpoch..(todayEpoch + DAYS_THRESHOLD) }
            .minByOrNull { (rem, _) -> rem.date }

        val odoAlert = findTriggeredAlerts(vehicle, entries).firstOrNull()

        if (timedPair == null && odoAlert == null) return null
        if (timedPair == null) return UpcomingHomeReminder.ByOdometer(odoAlert!!)
        val (rem, entry) = timedPair
        val daysLeft = rem.date - todayEpoch
        if (odoAlert == null) return UpcomingHomeReminder.Timed(rem, entry, daysLeft)

        val timeUrgency = daysLeft.toDouble() / DAYS_THRESHOLD.toDouble()
        val odoUrgency = odoAlert.remainingKm.coerceAtLeast(0L).toDouble() / ODOMETER_LEAD_KM.toDouble()
        return if (odoUrgency < timeUrgency) {
            UpcomingHomeReminder.ByOdometer(odoAlert)
        } else {
            UpcomingHomeReminder.Timed(rem, entry, daysLeft)
        }
    }
}
