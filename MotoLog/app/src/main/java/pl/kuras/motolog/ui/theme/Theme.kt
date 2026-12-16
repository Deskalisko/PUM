package pl.kuras.motolog.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.kuras.motolog.ui.i18n.AccessibilitySettings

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

private val MotoLogHighContrastColors = MotoLogColors.copy(
    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = Color(0xFFE4ECD9),
    outline = Color(0xFFB5C4A8),
    outlineVariant = Color(0xFF7B8A70)
)

private fun TextStyle.withAccessibility(bold: Boolean, wide: Boolean): TextStyle = copy(
    fontWeight = if (bold) {
        when (fontWeight) {
            FontWeight.Normal, null -> FontWeight.Medium
            FontWeight.Medium -> FontWeight.SemiBold
            else -> FontWeight.Bold
        }
    } else fontWeight,
    lineHeight = if (wide && lineHeight.isSp) (lineHeight.value * 1.28f).sp else lineHeight,
    letterSpacing = if (wide && letterSpacing.isSp) (letterSpacing.value + 0.45f).sp else letterSpacing
)

private fun buildTypography(bold: Boolean, wide: Boolean): Typography =
    if (!bold && !wide) MotoLogTypography
    else Typography(
        displayLarge = MotoLogTypography.displayLarge.withAccessibility(bold, wide),
        displayMedium = MotoLogTypography.displayMedium.withAccessibility(bold, wide),
        displaySmall = MotoLogTypography.displaySmall.withAccessibility(bold, wide),
        headlineLarge = MotoLogTypography.headlineLarge.withAccessibility(bold, wide),
        headlineMedium = MotoLogTypography.headlineMedium.withAccessibility(bold, wide),
        headlineSmall = MotoLogTypography.headlineSmall.withAccessibility(bold, wide),
        titleLarge = MotoLogTypography.titleLarge.withAccessibility(bold, wide),
        titleMedium = MotoLogTypography.titleMedium.withAccessibility(bold, wide),
        titleSmall = MotoLogTypography.titleSmall.withAccessibility(bold, wide),
        bodyLarge = MotoLogTypography.bodyLarge.withAccessibility(bold, wide),
        bodyMedium = MotoLogTypography.bodyMedium.withAccessibility(bold, wide),
        bodySmall = MotoLogTypography.bodySmall.withAccessibility(bold, wide),
        labelLarge = MotoLogTypography.labelLarge.withAccessibility(bold, wide),
        labelMedium = MotoLogTypography.labelMedium.withAccessibility(bold, wide),
        labelSmall = MotoLogTypography.labelSmall.withAccessibility(bold, wide)
    )

@Composable
fun MotoLogTheme(
    accessibility: AccessibilitySettings = AccessibilitySettings(),
    content: @Composable () -> Unit
) {
    val colors = if (accessibility.highContrast) MotoLogHighContrastColors else MotoLogColors
    val typography = remember(accessibility.boldText, accessibility.wideSpacing) {
        buildTypography(accessibility.boldText, accessibility.wideSpacing)
    }
    val minTouch = if (accessibility.largeTouchTargets) 56.dp else 48.dp
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minTouch) {
        MaterialTheme(
            colorScheme = colors,
            typography = typography,
            shapes = MotoLogShapes,
            content = content
        )
    }
}
