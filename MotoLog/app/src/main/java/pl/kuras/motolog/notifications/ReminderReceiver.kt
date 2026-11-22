package pl.kuras.motolog.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Przypomnienie MotoLog"
        Notifications.show(context, title, "Zaplanowane zdarzenie w MotoLog")
    }

    companion object {
        const val EXTRA_TITLE = "extra_title"
    }
}
