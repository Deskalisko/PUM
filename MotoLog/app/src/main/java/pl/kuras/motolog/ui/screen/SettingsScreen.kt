package pl.kuras.motolog.ui.screen

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pl.kuras.motolog.notifications.Notifications
import pl.kuras.motolog.ui.AppViewModel
import pl.kuras.motolog.ui.components.GlowSurface
import pl.kuras.motolog.ui.components.TimePickerModal
import pl.kuras.motolog.ui.icons.MotoIcons

private const val PRIVACY_POLICY_URL = "https://example.com/motolog/privacy-policy.html"

@Composable
fun SettingsScreen(vm: AppViewModel, onOpenTutorial: () -> Unit) {
    val context = LocalContext.current
    val leadDays by vm.reminderLeadDays.collectAsStateWithLifecycle()
    val hour by vm.reminderHour.collectAsStateWithLifecycle()
    val notifications by vm.notificationsEnabled.collectAsStateWithLifecycle()
    var showTimePicker by remember { mutableStateOf(false) }
    var showNotificationRationale by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        vm.markNotificationPermissionAsked()
        if (granted) {
            vm.setNotificationsEnabled(true)
        } else {
            vm.setNotificationsEnabled(false)
            vm.showMessage("Brak zgody na powiadomienia systemowe.")
        }
    }

    GlowSurface {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
        ) {
            Text("Ustawienia", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Domyślne przypomnienie", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Text("Dni przed terminem: " + leadDays, style = MaterialTheme.typography.bodyMedium)
                    Slider(
                        value = leadDays.toFloat(),
                        onValueChange = { vm.setReminderLeadDays(it.toInt()) },
                        valueRange = 0f..30f,
                        steps = 29,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        )
                    )
                    ListItem(
                        headlineContent = { Text("Godzina przypomnienia", style = MaterialTheme.typography.bodyLarge) },
                        supportingContent = {
                            Text(
                                "Domyślna godzina powiadomień",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        trailingContent = {
                            Text(
                                hour.toString().padStart(2, '0') + ":00",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        },
                        modifier = Modifier.clickable { showTimePicker = true },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                ListItem(
                    headlineContent = { Text("Powiadomienia systemowe", style = MaterialTheme.typography.titleSmall) },
                    supportingContent = {
                        Text("Przypomnienia w pasku powiadomień", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    },
                    trailingContent = {
                        Switch(
                            checked = notifications,
                            onCheckedChange = { enabled ->
                                if (!enabled) {
                                    vm.setNotificationsEnabled(false)
                                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !Notifications.hasPermission(context)) {
                                    showNotificationRationale = true
                                } else {
                                    vm.setNotificationsEnabled(true)
                                }
                            },
                            thumbContent = if (notifications) {
                                {
                                    Icon(
                                        painterResource(MotoIcons.Check),
                                        contentDescription = null,
                                        modifier = Modifier.size(SwitchDefaults.IconSize)
                                    )
                                }
                            } else null,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.primary,
                                checkedTrackColor = MaterialTheme.colorScheme.primaryContainer,
                                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                            )
                        )
                    },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                )
            }
            Spacer(Modifier.height(16.dp))

            FilledTonalButton(onClick = onOpenTutorial, modifier = Modifier.fillMaxWidth()) {
                Text("Instruktor (samouczek)")
            }
            Spacer(Modifier.height(12.dp))
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                ListItem(
                    headlineContent = { Text("Polityka prywatności", style = MaterialTheme.typography.titleSmall) },
                    supportingContent = {
                        Text(
                            "Informacje o lokalnym przetwarzaniu danych offline",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingContent = {
                        Icon(
                            painterResource(MotoIcons.KeyboardArrowRight),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    modifier = Modifier.clickable { showPrivacyDialog = true },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                )
            }
            Spacer(Modifier.height(24.dp))
            Text(
                "MotoLog 1.0 · dane lokalne, 100% offline",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(80.dp))
        }
    }

    if (showTimePicker) {
        TimePickerModal(
            initial = hour.toString().padStart(2, '0') + ":00",
            onDismiss = { showTimePicker = false },
            onConfirm = { picked ->
                picked.substringBefore(":").toIntOrNull()?.let { vm.setReminderHour(it) }
                showTimePicker = false
            }
        )
    }

    if (showNotificationRationale) {
        AlertDialog(
            onDismissRequest = {
                showNotificationRationale = false
                vm.markNotificationPermissionAsked()
                vm.setNotificationsEnabled(false)
            },
            title = { Text("Powiadomienia o terminach") },
            text = {
                Text("MotoLog wykorzystuje lokalne powiadomienia wyłącznie do przypomnień o polisach, przeglądach, serwisach i innych terminach pojazdu.")
            },
            confirmButton = {
                TextButton(onClick = {
                    showNotificationRationale = false
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }) { Text("Zezwól") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showNotificationRationale = false
                    vm.markNotificationPermissionAsked()
                    vm.setNotificationsEnabled(false)
                }) { Text("Nie teraz") }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Polityka prywatności") },
            text = {
                Text(
                    "MotoLog działa w 100% lokalnie (offline). Dane pojazdów, wydatki, zdjęcia i skany OCR paragonów są przechowywane i przetwarzane wyłącznie na Twoim urządzeniu. Aplikacja nie posiada kont, reklam ani połączenia z internetem."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showPrivacyDialog = false
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL)))
                    } catch (_: ActivityNotFoundException) {
                        vm.showMessage("Brak przeglądarki do otwarcia strony.")
                    }
                }) { Text("Otwórz pełną") }
            },
            dismissButton = {
                TextButton(onClick = { showPrivacyDialog = false }) { Text("Zamknij") }
            }
        )
    }
}
