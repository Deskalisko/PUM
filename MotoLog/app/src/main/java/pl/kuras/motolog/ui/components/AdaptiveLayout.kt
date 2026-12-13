package pl.kuras.motolog.ui.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier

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

val LocalWindowWidthClass = compositionLocalOf { WindowWidthClass.Compact }

@Composable
fun AdaptiveWindowContainer(content: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val widthClass = windowWidthClassFor(maxWidth.value.toInt())
        CompositionLocalProvider(LocalWindowWidthClass provides widthClass) {
            content()
        }
    }
}
