package pl.kuras.motolog.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import pl.kuras.motolog.MotoLogApp
import java.time.LocalDate

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Przypomnienie MotoLog"
        Notifications.show(context, title, "Zaplanowane zdarzenie w MotoLog")

        val reminderId = intent.getLongExtra(EXTRA_REMINDER_ID, -1L)
        if (reminderId <= 0L) return
        val app = context.applicationContext as? MotoLogApp ?: return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (app.container.settings.notificationsEnabled.first()) {
                    val next = app.container.repository.advanceRecurringReminderAfterFire(
                        reminderId = reminderId,
                        today = LocalDate.now()
                    )
                    if (next != null) {
                        ReminderScheduler.schedule(context, next)
                    }
                }
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_REMINDER_ID = "extra_reminder_id"
    }
}
