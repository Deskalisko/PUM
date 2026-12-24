package pl.kuras.motolog

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import pl.kuras.motolog.ui.MotoLogRoot
import pl.kuras.motolog.widget.LaunchRequest
import pl.kuras.motolog.widget.MotoLogWidgetLogic

class MainActivity : FragmentActivity() {
    private val pendingLaunchRequest = mutableStateOf<LaunchRequest?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            pendingLaunchRequest.value = extractLaunchRequest(intent)
        }
        enableEdgeToEdge()
        setContent {
            MotoLogRoot(
                launchRequest = pendingLaunchRequest.value,
                onLaunchRequestConsumed = { pendingLaunchRequest.value = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractLaunchRequest(intent)?.let { pendingLaunchRequest.value = it }
    }

    private fun extractLaunchRequest(intent: Intent?): LaunchRequest? {
        if (intent == null) return null
        val fromExtra = intent.getLongExtra(MotoLogWidgetLogic.EXTRA_VEHICLE_ID, -1L)
        val fromData = intent.data?.lastPathSegment?.toLongOrNull() ?: -1L
        val vehicleId = if (fromExtra > 0L) fromExtra else fromData
        return MotoLogWidgetLogic.parseLaunchRequest(
            action = intent.action,
            vehicleIdExtra = vehicleId
        )
    }
}
