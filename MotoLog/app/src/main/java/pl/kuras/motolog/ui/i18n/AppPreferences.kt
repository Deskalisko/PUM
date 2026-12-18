package pl.kuras.motolog.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import java.util.Locale

enum class AppLanguage(val code: String) {
    PL("pl"),
    EN("en")
}

enum class UiScale(val factor: Float, val percentLabel: String) {
    SMALL(0.88f, "88%"),
    NORMAL(1.00f, "100%"),
    LARGE(1.15f, "115%")
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

data class AccessibilitySettings(
    val highContrast: Boolean = false,
    val boldText: Boolean = false,
    val wideSpacing: Boolean = false,
    val reduceMotion: Boolean = false,
    val largeTouchTargets: Boolean = false,
    val simpleGestures: Boolean = false
) {
    val activeCount: Int
        get() = listOf(highContrast, boldText, wideSpacing, reduceMotion, largeTouchTargets, simpleGestures).count { it }
}

val LocalAppLanguage = compositionLocalOf { AppLanguage.PL }
val LocalAccessibilitySettings = compositionLocalOf { AccessibilitySettings() }

@Composable
fun tr(pl: String, en: String): String =
    if (LocalAppLanguage.current == AppLanguage.EN) en else pl

fun tr(lang: AppLanguage, pl: String, en: String): String =
    if (lang == AppLanguage.EN) en else pl

@Composable
fun appLocale(): Locale =
    if (LocalAppLanguage.current == AppLanguage.EN) Locale.ENGLISH else Locale.forLanguageTag("pl-PL")
