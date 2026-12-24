package pl.kuras.motolog.ui.screen

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import pl.kuras.motolog.common.DateUtils
import pl.kuras.motolog.data.repository.AutoBackupStorage
import pl.kuras.motolog.domain.logic.BackupPolicy
import pl.kuras.motolog.domain.logic.OdometerReminderEvaluator
import pl.kuras.motolog.domain.logic.RecurrenceSchedule
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.notifications.Notifications
import pl.kuras.motolog.ui.AppViewModel
import pl.kuras.motolog.ui.components.GlowSurface
import pl.kuras.motolog.ui.components.TimePickerModal
import pl.kuras.motolog.ui.components.tutorialTarget
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.LocalAppLanguage
import pl.kuras.motolog.ui.i18n.ThemeMode
import pl.kuras.motolog.ui.i18n.UiScale
import pl.kuras.motolog.ui.i18n.tr
import pl.kuras.motolog.ui.icons.MotoIcons
import java.time.LocalDate

@Composable
fun MoreDetailScreen(
    vm: AppViewModel,
    category: MoreCategory,
    showBack: Boolean,
    onBack: () -> Unit,
    onOpenTutorial: () -> Unit,
    onOpenExpense: (Long, ExpenseCategory) -> Unit = { _, _ -> }
) {
    val paddingModifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(horizontal = 16.dp, vertical = 12.dp)
        .tutorialTarget("target_settings_content")

    GlowSurface {
        Column(modifier = paddingModifier) {
            when (category) {
                MoreCategory.APPEARANCE -> AppearanceSettingsPane(vm, showBack, onBack)
                MoreCategory.NOTIFICATIONS -> NotificationsSettingsPane(vm, showBack, onBack, onOpenExpense)
                MoreCategory.DATA -> DataBackupSettingsPane(vm, showBack, onBack)
                MoreCategory.ACCESSIBILITY -> AccessibilitySettingsPane(vm, showBack, onBack)
                MoreCategory.HELP -> HelpSettingsPane(vm, showBack, onBack, onOpenTutorial)
            }
            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
fun AppearanceSettingsPane(
    vm: AppViewModel,
    showBack: Boolean,
    onBack: () -> Unit
) {
    val appLanguage by vm.appLanguage.collectAsStateWithLifecycle()
    val themeMode by vm.themeMode.collectAsStateWithLifecycle()
    val uiScale by vm.uiScale.collectAsStateWithLifecycle()

    SettingsDetailHeader(
        title = tr("Wygląd i język", "Appearance & language"),
        showBack = showBack,
        onBack = onBack
    )
    SettingsGroup {
        SettingsGroupCard(index = 0, count = 3) {
            Column(Modifier.padding(16.dp)) {
                Text(tr("Język aplikacji", "App language"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(10.dp))
                val languages = AppLanguage.entries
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
            }
        }
        SettingsGroupCard(index = 1, count = 3) {
            Column(Modifier.padding(16.dp)) {
                Text(tr("Motyw aplikacji", "App theme"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(10.dp))
                val themes = ThemeMode.entries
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
            }
        }
        SettingsGroupCard(index = 2, count = 3) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    tr("Skala interfejsu i czcionki", "Interface & font scale") + " · ${uiScale.percentLabel}",
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(Modifier.height(10.dp))
                val scales = UiScale.entries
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
    }
}

@Composable
fun NotificationsSettingsPane(
    vm: AppViewModel,
    showBack: Boolean,
    onBack: () -> Unit,
    onOpenExpense: (Long, ExpenseCategory) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val leadDays by vm.reminderLeadDays.collectAsStateWithLifecycle()
    val hour by vm.reminderHour.collectAsStateWithLifecycle()
    val minute by vm.reminderMinute.collectAsStateWithLifecycle()
    val formattedTime = hour.toString().padStart(2, '0') + ":" + minute.toString().padStart(2, '0')
    val notifications by vm.notificationsEnabled.collectAsStateWithLifecycle()
    val notificationPermissionAsked by vm.notificationPermissionAsked.collectAsStateWithLifecycle()
    val permissionPromptEnabled by vm.permissionPromptEnabled.collectAsStateWithLifecycle()
    val reminders by vm.reminders.collectAsStateWithLifecycle()
    val entries by vm.allEntries.collectAsStateWithLifecycle()
    val vehicles by vm.vehicles.collectAsStateWithLifecycle()
    val accessibility by vm.accessibility.collectAsStateWithLifecycle()

    var showTimePicker by remember { mutableStateOf(false) }
    var showNotificationRationale by remember { mutableStateOf(false) }
    var showDisableNotificationsConfirm by remember { mutableStateOf(false) }
    var showOpenNotificationSettingsDialog by remember { mutableStateOf(false) }
    var pendingEnableFromSystemSettings by remember { mutableStateOf(false) }
    var hasSystemNotificationPermission by remember { mutableStateOf(Notifications.hasPermission(context)) }
    var showScheduled by rememberSaveable { mutableStateOf(false) }

    val sortedReminders = remember(reminders) { reminders.sortedBy { it.date } }
    val todayEpoch = LocalDate.now().toEpochDay()
    val odometerAlerts = remember(vehicles, entries) {
        vehicles.flatMap { veh ->
            val vehEntries = entries.filter { it.vehicleId == veh.id }
            OdometerReminderEvaluator.activeServiceAlerts(veh, vehEntries).map { veh to it }
        }.sortedBy { (_, alert) -> alert.remainingKm }
    }
    val totalScheduled = sortedReminders.size + odometerAlerts.size
    val animDuration = if (accessibility.reduceMotion) 0 else 240
    val scheduledArrowRotation by animateFloatAsState(
        targetValue = if (showScheduled) 180f else 0f,
        animationSpec = tween(animDuration, easing = FastOutSlowInEasing),
        label = "scheduled_reminders_arrow"
    )
    val expandAnim = expandVertically(tween(animDuration, easing = FastOutSlowInEasing)) +
        fadeIn(tween(if (accessibility.reduceMotion) 0 else 200))
    val shrinkAnim = shrinkVertically(tween(if (accessibility.reduceMotion) 0 else 200, easing = FastOutSlowInEasing)) +
        fadeOut(tween(if (accessibility.reduceMotion) 0 else 150))

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, context) {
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
            val activity = context.findFragmentActivityCompat()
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

    SettingsDetailHeader(
        title = tr("Powiadomienia", "Notifications"),
        showBack = showBack,
        onBack = onBack
    )

    SettingsGroup(label = tr("Harmonogram", "Schedule")) {
        SettingsGroupCard(index = 0, count = 3) {
            SettingsSwitchRow(
                title = tr("Powiadomienia systemowe", "System notifications"),
                subtitle = tr("Przypomnienia o OC, przeglądach i serwisach", "Reminders for insurance, inspections and service"),
                checked = notifications,
                onCheckedChange = { enabled ->
                    if (!enabled) {
                        showDisableNotificationsConfirm = true
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !Notifications.hasPermission(context)) {
                        val activity = context.findFragmentActivityCompat()
                        val canAsk = !notificationPermissionAsked || (
                            activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
                                activity,
                                Manifest.permission.POST_NOTIFICATIONS
                            )
                        )
                        if (canAsk) showNotificationRationale = true else showOpenNotificationSettingsDialog = true
                    } else {
                        vm.setNotificationsEnabled(true)
                    }
                }
            )
        }
        SettingsGroupCard(index = 1, count = 3) {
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
        }
        SettingsGroupCard(index = 2, count = 3, onClick = { showTimePicker = true }) {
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
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
        }
    }

    Spacer(Modifier.height(18.dp))

    SettingsGroup(label = tr("System i uprawnienia", "System & permissions")) {
        SettingsGroupCard(index = 0, count = 2, onClick = { Notifications.openNotificationSettings(context) }) {
            ListItem(
                headlineContent = {
                    Text(tr("Ustawienia w systemie", "System notification settings"), style = MaterialTheme.typography.bodyLarge)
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
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
        }
        SettingsGroupCard(index = 1, count = 2) {
            SettingsSwitchRow(
                title = tr("Przypomnienia o uprawnieniach", "Permission prompts"),
                subtitle = tr("Pyta co 30 dni lub 300 uruchomień, jeśli brakuje zgody", "Asks every 30 days or 300 launches if missing"),
                checked = permissionPromptEnabled,
                onCheckedChange = { vm.setPermissionPromptEnabled(it) }
            )
        }
    }

    Spacer(Modifier.height(18.dp))

    SettingsGroup(label = tr("Zaplanowane", "Scheduled")) {
        SettingsGroupCard(index = 0, count = 1, onClick = { showScheduled = !showScheduled }) {
            ListItem(
                headlineContent = {
                    Text(
                        tr("Zaplanowane przypomnienia ($totalScheduled)", "Scheduled reminders ($totalScheduled)"),
                        style = MaterialTheme.typography.titleSmall
                    )
                },
                supportingContent = {
                    Text(
                        if (totalScheduled == 0) {
                            tr("Brak terminów do wyświetlenia", "No upcoming reminders")
                        } else {
                            tr("Dotknij, aby rozwinąć listę i edytować w wydatku", "Tap to expand and edit in expense")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingContent = {
                    Icon(
                        painterResource(MotoIcons.KeyboardArrowDown),
                        contentDescription = tr("Rozwiń zaplanowane", "Expand scheduled"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.graphicsLayer { rotationZ = scheduledArrowRotation }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
        }
        AnimatedVisibility(visible = showScheduled, enter = expandAnim, exit = shrinkAnim) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (totalScheduled == 0) {
                    SettingsGroupCard(index = 0, count = 1) {
                        Text(
                            tr(
                                "Dodaj wydatek z przypomnieniem, aby pojawił się na liście.",
                                "Add an expense with a reminder to see it here."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    val isEn = LocalAppLanguage.current == AppLanguage.EN
                    if (odometerAlerts.isNotEmpty()) {
                        Text(
                            tr("Według przebiegu", "By mileage"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 8.dp, top = 4.dp, bottom = 4.dp)
                        )
                        odometerAlerts.forEachIndexed { odoIndex, (veh, alert) ->
                            val isDue = alert.remainingKm <= 0L
                            val isApproaching = alert.remainingKm in 1L..OdometerReminderEvaluator.ODOMETER_LEAD_KM
                            val pillContainer = when {
                                isDue -> MaterialTheme.colorScheme.errorContainer
                                isApproaching -> MaterialTheme.colorScheme.secondaryContainer
                                else -> MaterialTheme.colorScheme.surfaceContainerHigh
                            }
                            val pillContent = when {
                                isDue -> MaterialTheme.colorScheme.onErrorContainer
                                isApproaching -> MaterialTheme.colorScheme.onSecondaryContainer
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            val pillText = if (isDue) {
                                tr("osiągnięto", "due")
                            } else {
                                tr("za ${DateUtils.formatKm(alert.remainingKm)}", "in ${DateUtils.formatKm(alert.remainingKm)}")
                            }
                            SettingsGroupCard(
                                index = odoIndex,
                                count = odometerAlerts.size,
                                onClick = { onOpenExpense(alert.entry.id, ExpenseCategory.SERVICE) }
                            ) {
                                ListItem(
                                    leadingContent = {
                                        Box(
                                            Modifier.size(36.dp).background(pillContainer, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                painterResource(MotoIcons.Build),
                                                contentDescription = null,
                                                tint = pillContent,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    },
                                    headlineContent = {
                                        Text(alert.serviceName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    },
                                    supportingContent = {
                                        Text(
                                            "${veh.plate} · ${tr("cel", "target")} ${DateUtils.formatKm(alert.targetOdometer)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    trailingContent = {
                                        Surface(color = pillContainer, shape = CircleShape) {
                                            Text(
                                                pillText,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = pillContent,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    },
                                    colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                                )
                            }
                        }
                    }
                    if (sortedReminders.isNotEmpty()) {
                        Text(
                            tr("Według daty", "By date"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(
                                start = 8.dp,
                                top = if (odometerAlerts.isNotEmpty()) 12.dp else 4.dp,
                                bottom = 4.dp
                            )
                        )
                        sortedReminders.forEachIndexed { dateIndex, reminder ->
                            val entry = entries.firstOrNull { it.id == reminder.entryId }
                            val category = entry?.expense?.category
                            val entryVehicle = vehicles.firstOrNull { it.id == entry?.vehicleId }
                            val cycleLabel = entry?.let { RecurrenceSchedule.describe(it, english = isEn) }
                            val daysLeft = reminder.date - todayEpoch
                            val daysLabel = when {
                                daysLeft < 0L -> tr("po terminie", "overdue")
                                daysLeft == 0L -> tr("dziś", "today")
                                daysLeft == 1L -> tr("jutro", "tomorrow")
                                else -> tr("za $daysLeft dni", "in $daysLeft d")
                            }
                            val pillContainer = when {
                                daysLeft < 0L -> MaterialTheme.colorScheme.errorContainer
                                daysLeft <= 7L -> MaterialTheme.colorScheme.secondaryContainer
                                else -> MaterialTheme.colorScheme.surfaceContainerHigh
                            }
                            val pillText = when {
                                daysLeft < 0L -> MaterialTheme.colorScheme.onErrorContainer
                                daysLeft <= 7L -> MaterialTheme.colorScheme.onSecondaryContainer
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            SettingsGroupCard(
                                index = dateIndex,
                                count = sortedReminders.size,
                                onClick = if (entry != null && category != null) {
                                    { onOpenExpense(entry.id, category) }
                                } else null
                            ) {
                                ListItem(
                                    leadingContent = {
                                        Box(
                                            Modifier.size(36.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                painterResource(MotoIcons.Notifications),
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    },
                                    headlineContent = {
                                        Text(reminder.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    },
                                    supportingContent = {
                                        Text(
                                            (entry?.expense?.name ?: tr("Wydarzenie", "Event")) +
                                                (entryVehicle?.let { " · " + it.plate } ?: "") +
                                                (cycleLabel?.let { " · " + it } ?: ""),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    trailingContent = {
                                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Surface(color = pillContainer, shape = CircleShape) {
                                                Text(
                                                    daysLabel,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                                    color = pillText,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                            Text(
                                                DateUtils.formatDate(reminder.date),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    },
                                    colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                                )
                            }
                        }
                    }
                }
            }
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
            title = { Text(tr("Wyłączyć powiadomienia?", "Turn off notifications?")) },
            text = {
                Text(
                    tr(
                        "Nie dostaniesz przypomnień o kończącym się OC, przeglądach ani serwisach.",
                        "You won't receive reminders for expiring insurance, inspections, or services."
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showDisableNotificationsConfirm = false
                    vm.setNotificationsEnabled(false)
                }) { Text(tr("Wyłącz", "Turn off")) }
            },
            dismissButton = {
                TextButton(onClick = { showDisableNotificationsConfirm = false }) { Text(tr("Anuluj", "Cancel")) }
            }
        )
    }

    if (showOpenNotificationSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showOpenNotificationSettingsDialog = false },
            title = { Text(tr("Powiadomienia zablokowane", "Notifications blocked")) },
            text = {
                Text(
                    tr(
                        "Włącz powiadomienia dla MotoLog w ustawieniach systemowych telefonu.",
                        "Enable notifications for MotoLog in your phone's system settings."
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
}

@Composable
fun DataBackupSettingsPane(
    vm: AppViewModel,
    showBack: Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val vehicles by vm.vehicles.collectAsStateWithLifecycle()
    val importingCsv by vm.importingCsv.collectAsStateWithLifecycle()
    val backupSettings by vm.backupSettings.collectAsStateWithLifecycle()
    val autoBackupInProgress by vm.autoBackupInProgress.collectAsStateWithLifecycle()
    val accessibility by vm.accessibility.collectAsStateWithLifecycle()

    var showExportDialog by rememberSaveable { mutableStateOf(false) }
    val selectedIdsSaver = remember {
        listSaver<Set<Long>, Long>(save = { it.toList() }, restore = { it.toSet() })
    }
    var selectedIds by rememberSaveable(stateSaver = selectedIdsSaver) { mutableStateOf<Set<Long>>(emptySet()) }
    var pendingImport by remember { mutableStateOf<Pair<String, String>?>(null) }
    var pendingEnableAutoBackupAfterPick by rememberSaveable { mutableStateOf(false) }
    var showWipeConfirm by remember { mutableStateOf(false) }

    val animDuration = if (accessibility.reduceMotion) 0 else 240
    val expandAnim = expandVertically(tween(animDuration, easing = FastOutSlowInEasing)) +
        fadeIn(tween(if (accessibility.reduceMotion) 0 else 200))
    val shrinkAnim = shrinkVertically(tween(if (accessibility.reduceMotion) 0 else 200, easing = FastOutSlowInEasing)) +
        fadeOut(tween(if (accessibility.reduceMotion) 0 else 150))

    val exportOkMsg = tr("Wyeksportowano dane do CSV.", "Data exported to CSV.")
    val exportErrMsg = tr("Nie udało się zapisać pliku CSV.", "Could not save CSV file.")
    val importReadErrMsg = tr("Nie udało się odczytać pliku CSV.", "Could not read CSV file.")
    val noFilePickerMsg = tr("Brak aplikacji do wyboru pliku.", "No file picker app found.")
    val noFileSaverMsg = tr("Brak aplikacji do zapisu pliku.", "No file saver app found.")
    val noFolderPickerMsg = tr("Brak aplikacji do wyboru folderu.", "No folder picker app found.")

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = runCatching {
                    val csv = vm.buildCsv(if (selectedIds.isEmpty()) null else selectedIds)
                    context.contentResolver.openOutputStream(uri)?.use { it.write(csv.toByteArray()) }
                        ?: error("Output stream unavailable")
                }.isSuccess
                vm.showMessage(if (ok) exportOkMsg else exportErrMsg)
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val text = runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }.getOrNull()
                if (text.isNullOrBlank()) {
                    vm.showMessage(importReadErrMsg)
                } else {
                    pendingImport = readCsvFileName(context, uri) to text
                }
            }
        }
    }

    val folderPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            runCatching { context.contentResolver.takePersistableUriPermission(uri, flags) }
            vm.setAutoBackupTreeUri(uri.toString())
            if (pendingEnableAutoBackupAfterPick) vm.setAutoBackupEnabled(true)
        }
        pendingEnableAutoBackupAfterPick = false
    }

    val openFolderPicker = {
        try {
            folderPickerLauncher.launch(null)
        } catch (_: ActivityNotFoundException) {
            pendingEnableAutoBackupAfterPick = false
            vm.showMessage(noFolderPickerMsg)
        }
    }

    val hasBackupError = !backupSettings.autoBackupError.isNullOrBlank()

    SettingsDetailHeader(
        title = tr("Dane i kopia CSV", "Data & CSV backup"),
        showBack = showBack,
        onBack = onBack
    )

    if (importingCsv) {
        LinearProgressIndicator(Modifier.fillMaxWidth().padding(bottom = 12.dp))
    }

    SettingsGroup(label = tr("Ręcznie", "Manual")) {
        SettingsGroupCard(index = 0, count = 2, onClick = { selectedIds = emptySet(); showExportDialog = true }) {
            ListItem(
                leadingContent = {
                    SettingsCategoryBadge(
                        MotoIcons.FileDownload,
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.onPrimaryContainer
                    )
                },
                headlineContent = { Text(tr("Eksport do CSV", "Export to CSV"), style = MaterialTheme.typography.titleSmall) },
                supportingContent = { Text(tr("Zapisz wybrane lub wszystkie pojazdy", "Save selected or all vehicles"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                trailingContent = { Icon(painterResource(MotoIcons.KeyboardArrowRight), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
        }
        SettingsGroupCard(index = 1, count = 2, onClick = {
            try {
                importLauncher.launch(arrayOf("text/*", "text/csv", "text/comma-separated-values", "application/csv"))
            } catch (_: ActivityNotFoundException) {
                vm.showMessage(noFilePickerMsg)
            }
        }) {
            ListItem(
                leadingContent = {
                    SettingsCategoryBadge(
                        MotoIcons.FileUpload,
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.onPrimaryContainer
                    )
                },
                headlineContent = { Text(tr("Import z CSV", "Import from CSV"), style = MaterialTheme.typography.titleSmall) },
                supportingContent = { Text(tr("Scal dane z pliku bez usuwania obecnych", "Merge from file without wiping existing data"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                trailingContent = { Icon(painterResource(MotoIcons.KeyboardArrowRight), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
        }
    }

    Spacer(Modifier.height(18.dp))

    SettingsGroup(label = tr("Automatyczna kopia", "Automatic backup")) {
        SettingsGroupCard(index = 0, count = 1) {
            Column {
                SettingsSwitchRow(
                    title = tr("Automatyczna kopia CSV", "Automatic CSV backup"),
                    subtitle = tr("Zapisuje kopię przy starcie aplikacji bez potwierdzania", "Saves a snapshot on app launch without prompting"),
                    checked = backupSettings.autoBackupEnabled,
                    onCheckedChange = { enabled ->
                        if (enabled && backupSettings.autoBackupTreeUri.isNullOrBlank()) {
                            pendingEnableAutoBackupAfterPick = true
                            openFolderPicker()
                        } else {
                            vm.setAutoBackupEnabled(enabled)
                        }
                    }
                )
                AnimatedVisibility(visible = !backupSettings.autoBackupEnabled || hasBackupError, enter = expandAnim, exit = shrinkAnim) {
                    SettingsSwitchRow(
                        title = tr("Przypomnienia o kopii CSV", "CSV backup prompts"),
                        subtitle = tr("Co 30 dni przypomina o ręcznym eksporcie", "Reminds every 30 days to export manually"),
                        checked = !backupSettings.reminderDismissedForever,
                        onCheckedChange = { vm.setBackupReminderEnabled(it) }
                    )
                }
                AnimatedVisibility(visible = backupSettings.autoBackupEnabled || hasBackupError, enter = expandAnim, exit = shrinkAnim) {
                    Column {
                        val folderLabel = AutoBackupStorage.getFolderDisplayName(backupSettings.autoBackupTreeUri)
                        ListItem(
                            headlineContent = { Text(tr("Folder zapisu", "Backup folder"), style = MaterialTheme.typography.bodyLarge) },
                            supportingContent = {
                                Text(
                                    when {
                                        hasBackupError -> tr("Brak dostępu do folderu — wybierz ponownie", "Folder access lost — pick again")
                                        folderLabel != null -> folderLabel
                                        else -> tr("Nie wybrano folderu", "No folder selected")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (hasBackupError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            trailingContent = {
                                TextButton(onClick = { pendingEnableAutoBackupAfterPick = false; openFolderPicker() }) {
                                    Text(if (folderLabel == null) tr("Wybierz", "Choose") else tr("Zmień", "Change"))
                                }
                            },
                            modifier = Modifier.clickable { pendingEnableAutoBackupAfterPick = false; openFolderPicker() },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                        )
                        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Text(tr("Co ile dni tworzyć kopię", "Backup interval"), style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(8.dp))
                            val intervals = BackupPolicy.INTERVAL_OPTIONS
                            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                                intervals.forEachIndexed { index, days ->
                                    SegmentedButton(
                                        selected = backupSettings.autoBackupIntervalDays == days,
                                        onClick = { vm.setAutoBackupIntervalDays(days) },
                                        shape = SegmentedButtonDefaults.itemShape(index = index, count = intervals.size)
                                    ) {
                                        Text(tr("$days dni", "${days}d"), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            Text(
                                tr("Maksymalna liczba kopii: ", "Max kept backups: ") + backupSettings.autoBackupMaxCopies,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Slider(
                                value = backupSettings.autoBackupMaxCopies.toFloat(),
                                onValueChange = { vm.setAutoBackupMaxCopies(it.toInt()) },
                                valueRange = BackupPolicy.MIN_MAX_COPIES.toFloat()..BackupPolicy.MAX_MAX_COPIES.toFloat(),
                                steps = BackupPolicy.MAX_MAX_COPIES - BackupPolicy.MIN_MAX_COPIES - 1,
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.primary,
                                    activeTrackColor = MaterialTheme.colorScheme.primary,
                                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                                )
                            )
                        }
                        ListItem(
                            headlineContent = { Text(tr("Ostatnia kopia", "Last backup"), style = MaterialTheme.typography.bodyLarge) },
                            supportingContent = {
                                val lastDay = backupSettings.autoBackupLastEpochDay
                                Text(
                                    if (lastDay != null) DateUtils.formatDate(lastDay)
                                    else tr("Jeszcze nie wykonano", "Not created yet"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            trailingContent = {
                                TextButton(
                                    onClick = { vm.runAutoBackupNow() },
                                    enabled = !autoBackupInProgress && !backupSettings.autoBackupTreeUri.isNullOrBlank()
                                ) { Text(tr("Zapisz teraz", "Back up now")) }
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                        )
                    }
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

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text(tr("Eksport CSV", "CSV Export")) },
            text = {
                Column {
                    Text(tr("Wybierz pojazdy do eksportu (puste = wszystkie).", "Select vehicles to export (empty = all)."))
                    Spacer(Modifier.height(8.dp))
                    vehicles.forEach { vehicle ->
                        val checked = vehicle.id in selectedIds
                        ListItem(
                            headlineContent = { Text(vehicle.displayName) },
                            leadingContent = { Checkbox(checked = checked, onCheckedChange = null) },
                            modifier = Modifier.toggleable(
                                value = checked,
                                role = Role.Checkbox,
                                onValueChange = { on ->
                                    selectedIds = if (on) selectedIds + vehicle.id else selectedIds - vehicle.id
                                }
                            ),
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showExportDialog = false
                    try {
                        exportLauncher.launch("motolog.csv")
                    } catch (_: ActivityNotFoundException) {
                        vm.showMessage(noFileSaverMsg)
                    }
                }) { Text(tr("Eksportuj", "Export")) }
            },
            dismissButton = { TextButton(onClick = { showExportDialog = false }) { Text(tr("Anuluj", "Cancel")) } }
        )
    }

    val pending = pendingImport
    if (pending != null) {
        val (fileName, csvText) = pending
        val preview = remember(csvText) { vm.previewCsv(csvText) }
        AlertDialog(
            onDismissRequest = { pendingImport = null },
            title = { Text(tr("Potwierdź import CSV", "Confirm CSV import")) },
            text = {
                Text(
                    tr("Plik: ", "File: ") + fileName + "\n" +
                        tr(
                            "Znaleziono: ${preview.vehicles} pojazdów, ${preview.entries} wpisów.\n\nIstniejące dane na telefonie pozostaną bezpieczne — identyczne wpisy zostaną pominięte.",
                            "Found: ${preview.vehicles} vehicles, ${preview.entries} entries.\n\nExisting data on your device will stay safe — identical entries will be skipped."
                        )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.importCsv(csvText)
                        pendingImport = null
                    },
                    enabled = preview.entries > 0
                ) { Text(tr("Importuj", "Import")) }
            },
            dismissButton = { TextButton(onClick = { pendingImport = null }) { Text(tr("Anuluj", "Cancel")) } }
        )
    }

    if (showWipeConfirm) {
        AlertDialog(
            onDismissRequest = { showWipeConfirm = false },
            title = { Text(tr("Usunąć wszystkie dane?", "Delete all data?")) },
            text = {
                Text(
                    tr(
                        "Wszystkie pojazdy, tankowania, wydatki, zdjęcia i przypomnienia zostaną trwale usunięte z telefonu.",
                        "All vehicles, refuelings, expenses, photos, and reminders will be permanently deleted from this device."
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showWipeConfirm = false
                        vm.wipeAllData()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text(tr("Usuń", "Delete")) }
            },
            dismissButton = { TextButton(onClick = { showWipeConfirm = false }) { Text(tr("Anuluj", "Cancel")) } }
        )
    }
}

@Composable
fun AccessibilitySettingsPane(
    vm: AppViewModel,
    showBack: Boolean,
    onBack: () -> Unit
) {
    val accessibility by vm.accessibility.collectAsStateWithLifecycle()

    SettingsDetailHeader(
        title = tr("Dostępność", "Accessibility"),
        subtitle = if (accessibility.activeCount == 0) {
            tr("Wszystkie ułatwienia wyłączone", "All options disabled")
        } else {
            tr("Aktywnych opcji: ${accessibility.activeCount}", "Active options: ${accessibility.activeCount}")
        },
        showBack = showBack,
        onBack = onBack
    )
    SettingsGroup {
        SettingsGroupCard(index = 0, count = 6) {
            SettingsSwitchRow(
                title = tr("Wysoki kontrast", "High contrast"),
                subtitle = tr("Wyraźniejsze napisy pomocnicze i obramowania", "Higher contrast labels and borders"),
                checked = accessibility.highContrast,
                onCheckedChange = { on -> vm.updateAccessibility { it.copy(highContrast = on) } }
            )
        }
        SettingsGroupCard(index = 1, count = 6) {
            SettingsSwitchRow(
                title = tr("Pogrubiony tekst", "Bold text"),
                subtitle = tr("Zwiększa grubość czcionek w aplikacji", "Increases font weight across the app"),
                checked = accessibility.boldText,
                onCheckedChange = { on -> vm.updateAccessibility { it.copy(boldText = on) } }
            )
        }
        SettingsGroupCard(index = 2, count = 6) {
            SettingsSwitchRow(
                title = tr("Większe odstępy tekstu", "Larger line & letter spacing"),
                subtitle = tr("Zwiększa interlinię i odstępy między znakami", "Increases line height and letter spacing"),
                checked = accessibility.wideSpacing,
                onCheckedChange = { on -> vm.updateAccessibility { it.copy(wideSpacing = on) } }
            )
        }
        SettingsGroupCard(index = 3, count = 6) {
            SettingsSwitchRow(
                title = tr("Ogranicz animacje", "Reduce motion"),
                subtitle = tr("Wyłącza animacje przejść między ekranami", "Disables screen transition animations"),
                checked = accessibility.reduceMotion,
                onCheckedChange = { on -> vm.updateAccessibility { it.copy(reduceMotion = on) } }
            )
        }
        SettingsGroupCard(index = 4, count = 6) {
            SettingsSwitchRow(
                title = tr("Większe pola dotykowe", "Larger touch targets"),
                subtitle = tr("Powiększa minimalny obszar dotknięcia", "Increases minimum touch target size"),
                checked = accessibility.largeTouchTargets,
                onCheckedChange = { on -> vm.updateAccessibility { it.copy(largeTouchTargets = on) } }
            )
        }
        SettingsGroupCard(index = 5, count = 6) {
            SettingsSwitchRow(
                title = tr("Proste sterowanie kadrem", "Simple crop controls"),
                subtitle = tr("Przyciski zamiast szczypania przy zdjęciu pojazdu", "Tap buttons instead of pinch gestures for photos"),
                checked = accessibility.simpleGestures,
                onCheckedChange = { on -> vm.updateAccessibility { it.copy(simpleGestures = on) } }
            )
        }
    }
}

@Composable
fun HelpSettingsPane(
    vm: AppViewModel,
    showBack: Boolean,
    onBack: () -> Unit,
    onOpenTutorial: () -> Unit
) {
    val context = LocalContext.current
    var showPrivacyDialog by rememberSaveable { mutableStateOf(false) }
    var showBugReportDialog by rememberSaveable { mutableStateOf(false) }

    SettingsDetailHeader(
        title = tr("Pomoc i informacje", "Help & about"),
        showBack = showBack,
        onBack = onBack
    )
    SettingsGroup {
        SettingsGroupCard(index = 0, count = 3, onClick = onOpenTutorial) {
            ListItem(
                leadingContent = {
                    SettingsCategoryBadge(
                        MotoIcons.Edit,
                        MaterialTheme.colorScheme.secondaryContainer,
                        MaterialTheme.colorScheme.onSecondaryContainer
                    )
                },
                headlineContent = { Text(tr("Instruktor", "Guide"), style = MaterialTheme.typography.titleSmall) },
                supportingContent = { Text(tr("Samouczek krok po kroku", "Step-by-step tutorial"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                trailingContent = { Icon(painterResource(MotoIcons.KeyboardArrowRight), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
        }
        SettingsGroupCard(index = 1, count = 3, onClick = { showBugReportDialog = true }) {
            ListItem(
                leadingContent = {
                    SettingsCategoryBadge(
                        MotoIcons.Info,
                        MaterialTheme.colorScheme.tertiaryContainer,
                        MaterialTheme.colorScheme.onTertiaryContainer
                    )
                },
                headlineContent = { Text(tr("Zgłoś problem", "Report issue"), style = MaterialTheme.typography.titleSmall) },
                supportingContent = { Text(tr("Opis błędu i zrzut ekranu", "Bug description and screenshot"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                trailingContent = { Icon(painterResource(MotoIcons.KeyboardArrowRight), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
        }
        SettingsGroupCard(index = 2, count = 3, onClick = { showPrivacyDialog = true }) {
            ListItem(
                leadingContent = {
                    SettingsCategoryBadge(
                        MotoIcons.Shield,
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.onPrimaryContainer
                    )
                },
                headlineContent = { Text(tr("Polityka prywatności", "Privacy policy"), style = MaterialTheme.typography.titleSmall) },
                supportingContent = { Text(tr("Zasady przetwarzania danych", "Data processing policy"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                trailingContent = { Icon(painterResource(MotoIcons.KeyboardArrowRight), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
        }
    }
    Spacer(Modifier.height(20.dp))

    if (showPrivacyDialog) {
        val noBrowserMsg = tr("Brak przeglądarki do otwarcia strony.", "No browser available to open the page.")
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text(tr("Polityka prywatności", "Privacy policy")) },
            text = {
                Text(
                    tr(
                        "Czy chcesz otworzyć politykę prywatności w zewnętrznej przeglądarce?",
                        "Do you want to open the privacy policy in an external browser?"
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showPrivacyDialog = false
                    try {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse("https://deskalisko.github.io/PUM/privacy-policy.html"))
                        )
                    } catch (_: ActivityNotFoundException) {
                        vm.showMessage(noBrowserMsg)
                    }
                }) { Text(tr("Otwórz", "Open")) }
            },
            dismissButton = { TextButton(onClick = { showPrivacyDialog = false }) { Text(tr("Anuluj", "Cancel")) } }
        )
    }

    if (showBugReportDialog) {
        BugReportDialog(
            onDismiss = { showBugReportDialog = false },
            onResultMessage = { msg -> vm.showMessage(msg) }
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    ListItem(
        headlineContent = { Text(title, style = MaterialTheme.typography.titleSmall) },
        supportingContent = { Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) },
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                thumbContent = if (checked) {
                    { Icon(painterResource(MotoIcons.Check), contentDescription = null, modifier = Modifier.size(SwitchDefaults.IconSize)) }
                } else null,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.primary,
                    checkedTrackColor = MaterialTheme.colorScheme.primaryContainer,
                    uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            )
        },
        modifier = Modifier.toggleable(
            value = checked,
            role = Role.Switch,
            onValueChange = onCheckedChange
        ),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
    )
}

internal fun readCsvFileName(context: Context, uri: Uri): String {
    val name = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }.getOrNull()
    return name?.takeIf { it.isNotBlank() } ?: (uri.lastPathSegment ?: "plik.csv")
}

private tailrec fun Context.findFragmentActivityCompat(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findFragmentActivityCompat()
    else -> null
}
