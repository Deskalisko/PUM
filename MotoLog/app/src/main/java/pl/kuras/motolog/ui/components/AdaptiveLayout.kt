package pl.kuras.motolog.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

const val MIN_SUPPORTED_WIDTH_DP = 320

enum class WindowWidthClass {
    Compact,
    Medium,
    Expanded
}

fun windowWidthClassFor(widthDp: Int): WindowWidthClass = when {
    widthDp < 600 -> WindowWidthClass.Compact
    widthDp < 840 -> WindowWidthClass.Medium
    else -> WindowWidthClass.Expanded
}

fun isScreenWidthSupported(widthDp: Int): Boolean = widthDp >= MIN_SUPPORTED_WIDTH_DP

val LocalWindowWidthClass = compositionLocalOf { WindowWidthClass.Compact }

@Composable
fun AdaptiveWindowContainer(content: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val widthDp = maxWidth.value.toInt()
        if (!isScreenWidthSupported(widthDp)) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.onBackground
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Ekran jest za mały (min. $MIN_SUPPORTED_WIDTH_DP dp). Powiększ okno aplikacji.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            val widthClass = windowWidthClassFor(widthDp)
            CompositionLocalProvider(LocalWindowWidthClass provides widthClass) {
                content()
            }
        }
    }
}
