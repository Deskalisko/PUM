package pl.kuras.motolog.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import pl.kuras.motolog.MotoLogApp
import pl.kuras.motolog.ui.i18n.tr
import java.time.LocalDate

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val rawTitle = intent.getStringExtra(EXTRA_TITLE)
        val reminderId = intent.getLongExtra(EXTRA_REMINDER_ID, -1L)
        val app = context.applicationContext as? MotoLogApp ?: return
        val isDebuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (app.container.settings.notificationsEnabled.first()) {
                    val lang = app.container.settings.appLanguage.first()
                    val title = rawTitle?.takeIf { it.isNotBlank() }
                        ?: tr(lang, "Przypomnienie MotoLog", "MotoLog reminder")
                    val body = tr(lang, "Zaplanowane zdarzenie w MotoLog", "Scheduled event in MotoLog")
                    Notifications.show(context, title, body)
                    if (reminderId > 0L) {
                        val next = app.container.repository.advanceRecurringReminderAfterFire(
                            reminderId = reminderId,
                            today = LocalDate.now()
                        )
                        if (next != null) {
                            ReminderScheduler.schedule(context, next)
                        }
                    }
                }
            } catch (e: Exception) {
                if (isDebuggable) {
                    Log.e("MotoLogReminder", "Failed to handle reminder", e)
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
