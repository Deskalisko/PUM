package pl.kuras.motolog.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import pl.kuras.motolog.ui.components.FormCard
import pl.kuras.motolog.ui.components.GlowSurface
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.LocalAppLanguage
import pl.kuras.motolog.ui.i18n.ThemeMode
import pl.kuras.motolog.ui.i18n.tr
import pl.kuras.motolog.ui.icons.MotoIcons

@Composable
fun OnboardingScreen(
    onDone: () -> Unit,
    isFirstRun: Boolean = true,
    currentLanguage: AppLanguage = LocalAppLanguage.current,
    onLanguageChange: ((AppLanguage) -> Unit)? = null,
    currentTheme: ThemeMode = ThemeMode.SYSTEM,
    onThemeChange: ((ThemeMode) -> Unit)? = null
) {
    GlowSurface {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MotoLog",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    if (!isFirstRun) {
                        IconButton(onClick = onDone) {
                            Icon(
                                painterResource(MotoIcons.Close),
                                contentDescription = tr("Zamknij", "Close")
                            )
                        }
                    }
                }

                Text(
                    text = tr(
                        "Wybierz język i motyw na start.",
                        "Choose your language and theme to get started."
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FormCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(tr("Język", "Language"), style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = currentLanguage == AppLanguage.PL,
                                onClick = { onLanguageChange?.invoke(AppLanguage.PL) },
                                label = { Text("Polski") }
                            )
                            FilterChip(
                                selected = currentLanguage == AppLanguage.EN,
                                onClick = { onLanguageChange?.invoke(AppLanguage.EN) },
                                label = { Text("English") }
                            )
                        }
                    }
                }

                FormCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(tr("Motyw", "Theme"), style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = currentTheme == ThemeMode.SYSTEM,
                                onClick = { onThemeChange?.invoke(ThemeMode.SYSTEM) },
                                label = { Text(tr("System", "System")) }
                            )
                            FilterChip(
                                selected = currentTheme == ThemeMode.LIGHT,
                                onClick = { onThemeChange?.invoke(ThemeMode.LIGHT) },
                                label = { Text(tr("Jasny", "Light")) }
                            )
                            FilterChip(
                                selected = currentTheme == ThemeMode.DARK,
                                onClick = { onThemeChange?.invoke(ThemeMode.DARK) },
                                label = { Text(tr("Ciemny", "Dark")) }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                Button(
                    onClick = onDone,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isFirstRun) tr("Rozpocznij", "Get started") else tr("Gotowe", "Done"))
                }
            }
        }
    }
}
