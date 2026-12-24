package pl.kuras.motolog.ui.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pl.kuras.motolog.domain.logic.OdometerReminderEvaluator
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.ui.AppViewModel
import pl.kuras.motolog.ui.components.GlowSurface
import pl.kuras.motolog.ui.components.LocalWindowWidthClass
import pl.kuras.motolog.ui.components.WindowWidthClass
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.tr
import pl.kuras.motolog.ui.icons.MotoIcons

@Composable
fun MoreScreen(
    vm: AppViewModel,
    onOpenCategory: (MoreCategory) -> Unit,
    onOpenTutorial: () -> Unit,
    onOpenExpense: (Long, ExpenseCategory) -> Unit = { _, _ -> }
) {
    val vehicles by vm.vehicles.collectAsStateWithLifecycle()
    val reminders by vm.reminders.collectAsStateWithLifecycle()
    val allEntries by vm.allEntries.collectAsStateWithLifecycle()
    val appLanguage by vm.appLanguage.collectAsStateWithLifecycle()
    val uiScale by vm.uiScale.collectAsStateWithLifecycle()
    val notificationsEnabled by vm.notificationsEnabled.collectAsStateWithLifecycle()
    val backupSettings by vm.backupSettings.collectAsStateWithLifecycle()
    val accessibility by vm.accessibility.collectAsStateWithLifecycle()

    val widthClass = LocalWindowWidthClass.current
    val isExpanded = widthClass == WindowWidthClass.Expanded
    var selectedCategoryName by rememberSaveable { mutableStateOf(MoreCategory.APPEARANCE.name) }
    val selectedCategory = MoreCategory.fromName(selectedCategoryName)

    val odometerAlertsCount = remember(vehicles, allEntries) {
        vehicles.sumOf { veh ->
            val vehEntries = allEntries.filter { it.vehicleId == veh.id }
            OdometerReminderEvaluator.activeServiceAlerts(veh, vehEntries).size
        }
    }
    val activeRemindersCount = reminders.size + odometerAlertsCount

    val appearanceSummary = "${if (appLanguage == AppLanguage.EN) "EN" else "PL"} · ${(uiScale.factor * 100).toInt()}%"
    val notificationsSummary = if (notificationsEnabled) {
        if (activeRemindersCount > 0) {
            tr("Włączone · $activeRemindersCount zaplanowanych", "On · $activeRemindersCount scheduled")
        } else {
            tr("Włączone", "On")
        }
    } else {
        if (activeRemindersCount > 0) {
            tr("Wyłączone · $activeRemindersCount zaplanowanych", "Off · $activeRemindersCount scheduled")
        } else {
            tr("Wyłączone", "Off")
        }
    }
    val backupSummary = when {
        !backupSettings.autoBackupError.isNullOrBlank() -> tr("Błąd dostępu do folderu", "Folder access error")
        backupSettings.autoBackupEnabled && !backupSettings.autoBackupTreeUri.isNullOrBlank() ->
            tr("Auto: co ${backupSettings.autoBackupIntervalDays} dni", "Auto: every ${backupSettings.autoBackupIntervalDays}d")
        else -> tr("Eksport, import i auto-kopia", "Export, import & auto-backup")
    }
    val accessibilitySummary = if (accessibility.activeCount == 0) {
        tr("Kontrast, czcionka, dotyk", "Contrast, font, touch")
    } else {
        tr("Aktywnych: ${accessibility.activeCount}", "Active: ${accessibility.activeCount}")
    }

    val openCategory: (MoreCategory) -> Unit = { cat ->
        if (isExpanded) {
            selectedCategoryName = cat.name
        } else {
            onOpenCategory(cat)
        }
    }

    val hubList: @Composable () -> Unit = {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = if (isExpanded) 0.dp else 16.dp,
                end = if (isExpanded) 0.dp else 16.dp,
                top = 12.dp,
                bottom = if (isExpanded) 24.dp else 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    tr("Ustawienia", "Settings"),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                )
            }

            item {
                SettingsGroup {
                    SettingsGroupCard(
                        index = 0,
                        count = 4,
                        selected = isExpanded && selectedCategory == MoreCategory.APPEARANCE,
                        onClick = { openCategory(MoreCategory.APPEARANCE) }
                    ) {
                        MoreCategoryRow(
                            iconRes = MotoIcons.Edit,
                            badgeContainer = MaterialTheme.colorScheme.tertiaryContainer,
                            badgeContent = MaterialTheme.colorScheme.onTertiaryContainer,
                            title = tr("Wygląd i język", "Appearance & language"),
                            subtitle = appearanceSummary,
                            showChevron = !isExpanded
                        )
                    }
                    SettingsGroupCard(
                        index = 1,
                        count = 4,
                        selected = isExpanded && selectedCategory == MoreCategory.NOTIFICATIONS,
                        onClick = { openCategory(MoreCategory.NOTIFICATIONS) }
                    ) {
                        MoreCategoryRow(
                            iconRes = MotoIcons.Notifications,
                            badgeContainer = MaterialTheme.colorScheme.secondaryContainer,
                            badgeContent = MaterialTheme.colorScheme.onSecondaryContainer,
                            title = tr("Powiadomienia", "Notifications"),
                            subtitle = notificationsSummary,
                            showChevron = !isExpanded
                        )
                    }
                    SettingsGroupCard(
                        index = 2,
                        count = 4,
                        selected = isExpanded && selectedCategory == MoreCategory.DATA,
                        onClick = { openCategory(MoreCategory.DATA) }
                    ) {
                        MoreCategoryRow(
                            iconRes = MotoIcons.FileDownload,
                            badgeContainer = MaterialTheme.colorScheme.primaryContainer,
                            badgeContent = MaterialTheme.colorScheme.onPrimaryContainer,
                            title = tr("Dane i kopia CSV", "Data & CSV backup"),
                            subtitle = backupSummary,
                            showChevron = !isExpanded
                        )
                    }
                    SettingsGroupCard(
                        index = 3,
                        count = 4,
                        selected = isExpanded && selectedCategory == MoreCategory.ACCESSIBILITY,
                        onClick = { openCategory(MoreCategory.ACCESSIBILITY) }
                    ) {
                        MoreCategoryRow(
                            iconRes = MotoIcons.Info,
                            badgeContainer = MaterialTheme.colorScheme.surfaceContainerHighest,
                            badgeContent = MaterialTheme.colorScheme.onSurfaceVariant,
                            title = tr("Dostępność", "Accessibility"),
                            subtitle = accessibilitySummary,
                            showChevron = !isExpanded
                        )
                    }
                }
            }

            item {
                SettingsGroup {
                    SettingsGroupCard(
                        index = 0,
                        count = 1,
                        selected = isExpanded && selectedCategory == MoreCategory.HELP,
                        onClick = { openCategory(MoreCategory.HELP) }
                    ) {
                        MoreCategoryRow(
                            iconRes = MotoIcons.Shield,
                            badgeContainer = MaterialTheme.colorScheme.secondaryContainer,
                            badgeContent = MaterialTheme.colorScheme.onSecondaryContainer,
                            title = tr("Pomoc i informacje", "Help & about"),
                            subtitle = tr("Instruktor, zgłoszenia, prywatność", "Guide, feedback, privacy"),
                            showChevron = !isExpanded
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
            }
        }
    }

    GlowSurface {
        if (isExpanded) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Box(Modifier.weight(0.36f).fillMaxSize()) {
                    hubList()
                }
                Box(Modifier.weight(0.64f).fillMaxSize()) {
                    val duration = if (accessibility.reduceMotion) 0 else 220
                    AnimatedContent(
                        targetState = selectedCategory,
                        transitionSpec = {
                            (fadeIn(tween(duration, easing = FastOutSlowInEasing)) +
                                slideInHorizontally(tween(duration, easing = FastOutSlowInEasing)) { it / 18 }) togetherWith
                                (fadeOut(tween((duration * 0.7f).toInt())) +
                                    slideOutHorizontally(tween((duration * 0.7f).toInt())) { -it / 18 })
                        },
                        label = "more_tablet_detail"
                    ) { category ->
                        MoreDetailScreen(
                            vm = vm,
                            category = category,
                            showBack = false,
                            onBack = {},
                            onOpenTutorial = onOpenTutorial,
                            onOpenExpense = onOpenExpense
                        )
                    }
                }
            }
        } else {
            hubList()
        }
    }
}

@Composable
private fun MoreCategoryRow(
    iconRes: Int,
    badgeContainer: Color,
    badgeContent: Color,
    title: String,
    subtitle: String,
    showChevron: Boolean
) {
    ListItem(
        leadingContent = {
            SettingsCategoryBadge(
                iconRes = iconRes,
                containerColor = badgeContainer,
                contentColor = badgeContent
            )
        },
        headlineContent = {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        supportingContent = {
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        trailingContent = if (showChevron) {
            {
                Icon(
                    painter = painterResource(MotoIcons.KeyboardArrowRight),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else null,
        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
    )
}
