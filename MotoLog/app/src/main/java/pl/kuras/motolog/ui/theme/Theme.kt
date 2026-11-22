package pl.kuras.motolog.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MotoLogColors = darkColorScheme(
    primary = Lime,
    onPrimary = OnLime,
    primaryContainer = LimeContainer,
    onPrimaryContainer = LimeSoft,
    inversePrimary = LimeContainer,
    secondary = Blue,
    onSecondary = Color(0xFF05202B),
    secondaryContainer = BlueContainer,
    onSecondaryContainer = Color(0xFFCFF3FF),
    tertiary = Purple,
    onTertiary = Color(0xFF271340),
    tertiaryContainer = PurpleContainer,
    onTertiaryContainer = Color(0xFFF1E5FF),
    background = Background,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = Surface2,
    onSurfaceVariant = TextMuted,
    surfaceTint = Lime,
    surfaceDim = Background,
    surfaceBright = Surface4,
    surfaceContainerLowest = Color(0xFF0B0E0B),
    surfaceContainerLow = Surface,
    surfaceContainer = Surface2,
    surfaceContainerHigh = Surface3,
    surfaceContainerHighest = Surface4,
    outline = Outline,
    outlineVariant = OutlineSoft,
    error = ErrorColor,
    onError = Color(0xFF3B0A06),
    errorContainer = ErrorContainer,
    onErrorContainer = Color(0xFFFFDAD5),
    scrim = Color(0xFF000000),
    inverseSurface = TextPrimary,
    inverseOnSurface = Surface
)

@Composable
fun MotoLogTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MotoLogColors,
        typography = MotoLogTypography,
        shapes = MotoLogShapes,
        content = content
    )
}
