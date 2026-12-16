package pl.kuras.motolog

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import pl.kuras.motolog.ui.MotoLogRoot
import pl.kuras.motolog.ui.theme.MotoLogTheme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MotoLogTheme {
                MotoLogRoot()
            }
        }
    }
}
