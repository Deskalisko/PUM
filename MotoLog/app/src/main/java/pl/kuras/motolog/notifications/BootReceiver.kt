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

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val app = context.applicationContext as? MotoLogApp ?: return
        val isDebuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (app.container.settings.notificationsEnabled.first()) {
                    val reminders = app.container.repository.syncRecurringReminders(java.time.LocalDate.now())
                    reminders.forEach { ReminderScheduler.schedule(context, it) }
                }
            } catch (e: Exception) {
                if (isDebuggable) {
                    Log.e("MotoLogBoot", "Failed to reschedule reminders", e)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
