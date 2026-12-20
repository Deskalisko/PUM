package pl.kuras.motolog.ui.screen

import android.Manifest
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pl.kuras.motolog.notifications.Notifications
import pl.kuras.motolog.ui.AppViewModel
import pl.kuras.motolog.ui.components.GlowSurface
import pl.kuras.motolog.ui.components.tutorialTarget
import pl.kuras.motolog.ui.components.TimePickerModal
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.ThemeMode
import pl.kuras.motolog.ui.i18n.UiScale
import pl.kuras.motolog.ui.i18n.tr
import pl.kuras.motolog.ui.icons.MotoIcons

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(vm: AppViewModel, onOpenTutorial: () -> Unit) {
    val context = LocalContext.current
    val leadDays by vm.reminderLeadDays.collectAsStateWithLifecycle()
    val hour by vm.reminderHour.collectAsStateWithLifecycle()
    val minute by vm.reminderMinute.collectAsStateWithLifecycle()
    val formattedTime = hour.toString().padStart(2, '0') + ":" + minute.toString().padStart(2, '0')
    val notifications by vm.notificationsEnabled.collectAsStateWithLifecycle()
    val appLanguage by vm.appLanguage.collectAsStateWithLifecycle()
    val themeMode by vm.themeMode.collectAsStateWithLifecycle()
    val uiScale by vm.uiScale.collectAsStateWithLifecycle()
    val accessibility by vm.accessibility.collectAsStateWithLifecycle()
    val notificationPermissionAsked by vm.notificationPermissionAsked.collectAsStateWithLifecycle()
    var showTimePicker by remember { mutableStateOf(false) }
    var showNotificationRationale by remember { mutableStateOf(false) }
    var showDisableNotificationsConfirm by remember { mutableStateOf(false) }
    var showOpenNotificationSettingsDialog by remember { mutableStateOf(false) }
    var pendingEnableFromSystemSettings by remember { mutableStateOf(false) }
    var hasSystemNotificationPermission by remember { mutableStateOf(Notifications.hasPermission(context)) }
    var showWipeConfirm by remember { mutableStateOf(false) }
    var showAccessibilitySection by rememberSaveable { mutableStateOf(accessibility.activeCount > 0) }

    val lifecycleOwner = LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val granted = Notifications.hasPermission(context)
                hasSystemNotificationPermission = granted
                if (granted && pendingEnableFromSystemSettings) {
                    pendingEnableFromSystemSettings = false
                    vm.setNotificationsEnabled(true)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val deniedMessage = tr("Brak zgody na powiadomienia systemowe.", "Notification permission was not granted.")
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        vm.markNotificationPermissionAsked()
        hasSystemNotificationPermission = granted
        if (granted) {
            vm.setNotificationsEnabled(true)
        } else {
            vm.setNotificationsEnabled(false)
            val activity = context.findFragmentActivity()
            val canAskAgain = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                activity != null &&
                ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.POST_NOTIFICATIONS)
            if (!canAskAgain) {
                showOpenNotificationSettingsDialog = true
            } else {
                vm.showMessage(deniedMessage)
            }
        }
    }

    GlowSurface {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).tutorialTarget("target_settings_content")
        ) {
            Text(tr("Ustawienia", "Settings"), style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))

            Text(
                tr("Wygląd i język", "Appearance & language"),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
            )
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(tr("Język aplikacji", "App language"), style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    val languages = AppLanguage.values()
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        languages.forEachIndexed { index, lang ->
                            SegmentedButton(
                                selected = appLanguage == lang,
                                onClick = { vm.setAppLanguage(lang) },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = languages.size)
                            ) {
                                Text(
                                    if (lang == AppLanguage.PL) "Polski" else "English",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(Modifier.height(14.dp))
                    Text(tr("Motyw aplikacji", "App theme"), style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    val themes = ThemeMode.values()
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        themes.forEachIndexed { index, mode ->
                            val label = when (mode) {
                                ThemeMode.SYSTEM -> tr("Systemowy", "System")
                                ThemeMode.LIGHT -> tr("Jasny", "Light")
                                ThemeMode.DARK -> tr("Ciemny", "Dark")
                            }
                            SegmentedButton(
                                selected = themeMode == mode,
                                onClick = { vm.setThemeMode(mode) },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = themes.size)
                            ) {
                                Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(Modifier.height(14.dp))
                    Text(
                        tr("Skala interfejsu i czcionki", "Interface & font scale") + " · ${uiScale.percentLabel}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(Modifier.height(8.dp))
                    val scales = UiScale.values()
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        scales.forEachIndexed { index, scale ->
                            val label = when (scale) {
                                UiScale.SMALL -> tr("Mniejszy", "Smaller")
                                UiScale.NORMAL -> tr("Normalny", "Normal")
                                UiScale.LARGE -> tr("Większy", "Larger")
                            }
                            SegmentedButton(
                                selected = uiScale == scale,
                                onClick = { vm.setUiScale(scale) },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = scales.size)
                            ) {
                                Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            Text(
                tr("Powiadomienia", "Notifications"),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
            )
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    ListItem(
                        headlineContent = { Text(tr("Powiadomienia systemowe", "System notifications"), style = MaterialTheme.typography.titleSmall) },
                        supportingContent = {
                            Text(tr("Przypomnienia w pasku powiadomień", "Reminders in notification shade"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        },
                        trailingContent = {
                            Switch(
                                checked = notifications,
                                onCheckedChange = { enabled ->
                                    if (!enabled) {
                                        showDisableNotificationsConfirm = true
                                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !Notifications.hasPermission(context)) {
                                        val activity = context.findFragmentActivity()
                                        val canAsk = !notificationPermissionAsked || (
                                            activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
                                                activity,
                                                Manifest.permission.POST_NOTIFICATIONS
                                            )
                                        )
                                        if (canAsk) {
                                            showNotificationRationale = true
                                        } else {
                                            showOpenNotificationSettingsDialog = true
                                        }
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
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Text(tr("Dni przed terminem: ", "Days before due date: ") + leadDays, style = MaterialTheme.typography.bodyMedium)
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
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ListItem(
                        headlineContent = { Text(tr("Godzina przypomnienia", "Reminder hour"), style = MaterialTheme.typography.bodyLarge) },
                        supportingContent = {
                            Text(
                                tr("Domyślna godzina powiadomień", "Default notification time"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        trailingContent = {
                            Text(
                                formattedTime,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        },
                        modifier = Modifier.clickable { showTimePicker = true },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ListItem(
                        headlineContent = {
                            Text(tr("Ustawienia powiadomień w systemie", "System notification settings"), style = MaterialTheme.typography.bodyLarge)
                        },
                        supportingContent = {
                            Text(
                                if (hasSystemNotificationPermission) {
                                    tr("Uprawnienie systemowe włączone", "System permission granted")
                                } else {
                                    tr("Zablokowane w systemie — dotknij, aby włączyć", "Blocked in system — tap to enable")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (hasSystemNotificationPermission) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error
                            )
                        },
                        trailingContent = {
                            Icon(
                                painterResource(MotoIcons.KeyboardArrowRight),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        modifier = Modifier.clickable { Notifications.openNotificationSettings(context) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                    )
                }
            }
            Spacer(Modifier.height(16.dp))

            Text(
                tr("Dostępność", "Accessibility"),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
            )
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    ListItem(
                        headlineContent = { Text(tr("Tryb dostępności", "Accessibility options"), style = MaterialTheme.typography.titleSmall) },
                        supportingContent = {
                            Text(
                                if (accessibility.activeCount == 0) {
                                    tr("Domyślnie wyłączony · kliknij, aby rozwinąć", "Disabled by default · tap to expand")
                                } else {
                                    tr("Aktywnych opcji: ${accessibility.activeCount}", "Active options: ${accessibility.activeCount}")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        trailingContent = {
                            Icon(
                                painterResource(MotoIcons.KeyboardArrowDown),
                                contentDescription = tr("Rozwiń dostępność", "Expand accessibility")
                            )
                        },
                        modifier = Modifier.clickable { showAccessibilitySection = !showAccessibilitySection },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                    )
                    AnimatedVisibility(visible = showAccessibilitySection) {
                        Column {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            AccessibilitySwitchRow(
                                title = tr("Wysoki kontrast", "High contrast"),
                                subtitle = tr("Wyraźniejsze napisy pomocnicze i obramowania", "Higher contrast labels and borders"),
                                checked = accessibility.highContrast,
                                onCheckedChange = { on -> vm.updateAccessibility { it.copy(highContrast = on) } }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            AccessibilitySwitchRow(
                                title = tr("Pogrubiony tekst", "Bold text"),
                                subtitle = tr("Zwiększa grubość czcionek w aplikacji", "Increases font weight across the app"),
                                checked = accessibility.boldText,
                                onCheckedChange = { on -> vm.updateAccessibility { it.copy(boldText = on) } }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            AccessibilitySwitchRow(
                                title = tr("Większe odstępy tekstu", "Larger line & letter spacing"),
                                subtitle = tr("Zwiększa interlinię i odstępy między znakami", "Increases line height and letter spacing"),
                                checked = accessibility.wideSpacing,
                                onCheckedChange = { on -> vm.updateAccessibility { it.copy(wideSpacing = on) } }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            AccessibilitySwitchRow(
                                title = tr("Ogranicz animacje", "Reduce motion"),
                                subtitle = tr("Wyłącza animacje przejść między ekranami", "Disables screen transition animations"),
                                checked = accessibility.reduceMotion,
                                onCheckedChange = { on -> vm.updateAccessibility { it.copy(reduceMotion = on) } }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            AccessibilitySwitchRow(
                                title = tr("Większe pola dotykowe (56 dp)", "Larger touch targets (56 dp)"),
                                subtitle = tr("Powiększa minimalny obszar dotknięcia", "Increases minimum touch target size"),
                                checked = accessibility.largeTouchTargets,
                                onCheckedChange = { on -> vm.updateAccessibility { it.copy(largeTouchTargets = on) } }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            AccessibilitySwitchRow(
                                title = tr("Proste sterowanie kadrem", "Simple crop controls"),
                                subtitle = tr("Przyciski zamiast szczypania przy zdjęciu pojazdu", "Tap buttons instead of pinch gestures for photos"),
                                checked = accessibility.simpleGestures,
                                onCheckedChange = { on -> vm.updateAccessibility { it.copy(simpleGestures = on) } }
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = { showWipeConfirm = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                ),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(painterResource(MotoIcons.Delete), contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(tr("Usuń wszelkie dane", "Delete all data"))
            }
            Spacer(Modifier.height(16.dp))
            Text(
                tr("MotoLog 1.0 · dane lokalne, 100% offline", "MotoLog 1.0 · local data, 100% offline"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(80.dp))
        }
    }

    if (showTimePicker) {
        TimePickerModal(
            initial = formattedTime,
            onDismiss = { showTimePicker = false },
            onConfirm = { picked ->
                val h = picked.substringBefore(":").toIntOrNull()
                val m = picked.substringAfter(":", "0").toIntOrNull() ?: 0
                if (h != null) vm.setReminderTime(h, m)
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
            title = { Text(tr("Powiadomienia o terminach", "Due date notifications")) },
            text = {
                Text(
                    tr(
                        "MotoLog wykorzystuje lokalne powiadomienia wyłącznie do przypomnień o polisach, przeglądach, serwisach i innych terminach pojazdu.",
                        "MotoLog uses local notifications solely to remind you about policies, inspections, services, and other vehicle due dates."
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showNotificationRationale = false
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }) { Text(tr("Zezwól", "Allow")) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showNotificationRationale = false
                    vm.markNotificationPermissionAsked()
                    vm.setNotificationsEnabled(false)
                }) { Text(tr("Nie teraz", "Not now")) }
            }
        )
    }

    if (showDisableNotificationsConfirm) {
        AlertDialog(
            onDismissRequest = { showDisableNotificationsConfirm = false },
            title = { Text(tr("Wyłączyć powiadomienia?", "Disable notifications?")) },
            text = {
                Text(
                    tr(
                        "Nie otrzymasz przypomnień na pasku powiadomień o zbliżających się polisach, przeglądach, serwisach i ratach.",
                        "You will not receive notification shade reminders for upcoming policies, inspections, services, and installments."
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showDisableNotificationsConfirm = false
                    vm.setNotificationsEnabled(false)
                }) { Text(tr("Wyłącz", "Disable")) }
            },
            dismissButton = {
                TextButton(onClick = { showDisableNotificationsConfirm = false }) { Text(tr("Anuluj", "Cancel")) }
            }
        )
    }

    if (showOpenNotificationSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showOpenNotificationSettingsDialog = false },
            title = { Text(tr("Uprawnienie powiadomień zablokowane", "Notification permission blocked")) },
            text = {
                Text(
                    tr(
                        "Powiadomienia dla MotoLog są zablokowane w systemie Android. Otwórz ustawienia systemowe aplikacji, aby je włączyć.",
                        "Notifications for MotoLog are blocked in Android settings. Open system app settings to enable them."
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showOpenNotificationSettingsDialog = false
                    pendingEnableFromSystemSettings = true
                    Notifications.openNotificationSettings(context)
                }) { Text(tr("Otwórz ustawienia", "Open settings")) }
            },
            dismissButton = {
                TextButton(onClick = { showOpenNotificationSettingsDialog = false }) { Text(tr("Anuluj", "Cancel")) }
            }
        )
    }

    if (showWipeConfirm) {
        val promptTitle = tr("Potwierdź tożsamość", "Verify identity")
        val promptSubtitle = tr(
            "Użyj biometrii lub blokady ekranu, aby trwale usunąć wszystkie dane.",
            "Use biometrics or device lock to permanently delete all data."
        )
        val authErrorMessage = tr("Uwierzytelnienie nie powiodło się.", "Authentication failed.")
        AlertDialog(
            onDismissRequest = { showWipeConfirm = false },
            title = { Text(tr("Usunąć wszelkie dane?", "Delete all data?")) },
            text = {
                Text(
                    tr(
                        "Tej operacji nie można cofnąć. Zostaną usunięte wszystkie pojazdy, wpisy historii, zdjęcia i przypomnienia.",
                        "This cannot be undone. All vehicles, history entries, photos and reminders will be permanently deleted."
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showWipeConfirm = false
                        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
                            BiometricManager.Authenticators.DEVICE_CREDENTIAL
                        val canAuth = BiometricManager.from(context).canAuthenticate(authenticators)
                        val activity = context.findFragmentActivity()
                        if (canAuth == BiometricManager.BIOMETRIC_SUCCESS && activity != null) {
                            val executor = ContextCompat.getMainExecutor(context)
                            val prompt = BiometricPrompt(
                                activity,
                                executor,
                                object : BiometricPrompt.AuthenticationCallback() {
                                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                                        vm.wipeAllData()
                                    }

                                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                                        if (errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
                                            errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON
                                        ) {
                                            vm.showMessage(authErrorMessage)
                                        }
                                    }
                                }
                            )
                            val info = BiometricPrompt.PromptInfo.Builder()
                                .setTitle(promptTitle)
                                .setSubtitle(promptSubtitle)
                                .setAllowedAuthenticators(authenticators)
                                .build()
                            prompt.authenticate(info)
                        } else {
                            vm.wipeAllData()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(tr("Usuń wszystko", "Delete everything"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showWipeConfirm = false }) { Text(tr("Anuluj", "Cancel")) }
            }
        )
    }
}

private tailrec fun Context.findFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findFragmentActivity()
    else -> null
}

@Composable
private fun AccessibilitySwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    ListItem(
        headlineContent = { Text(title, style = MaterialTheme.typography.titleSmall) },
        supportingContent = {
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        },
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                thumbContent = if (checked) {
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
