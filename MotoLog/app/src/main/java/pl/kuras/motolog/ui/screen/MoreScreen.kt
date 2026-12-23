package pl.kuras.motolog.ui.screen

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.ui.AppViewModel
import pl.kuras.motolog.ui.components.GlowSurface
import pl.kuras.motolog.ui.components.LocalWindowWidthClass
import pl.kuras.motolog.ui.components.WindowWidthClass
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.tr
import pl.kuras.motolog.ui.icons.MotoIcons
import java.time.LocalDate

@Composable
fun MoreScreen(
    vm: AppViewModel,
    onOpenReminders: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTutorial: () -> Unit,
    onOpenExpense: (Long, ExpenseCategory) -> Unit = { _, _ -> }
) {
    val vehicles by vm.vehicles.collectAsStateWithLifecycle()
    val reminders by vm.reminders.collectAsStateWithLifecycle()
    val importingCsv by vm.importingCsv.collectAsStateWithLifecycle()
    val appLanguage by vm.appLanguage.collectAsStateWithLifecycle()
    val uiScale by vm.uiScale.collectAsStateWithLifecycle()

    val widthClass = LocalWindowWidthClass.current
    val isExpanded = widthClass == WindowWidthClass.Expanded
    var selectedPane by rememberSaveable { mutableStateOf("reminders") }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showExportDialog by rememberSaveable { mutableStateOf(false) }
    val selectedIdsSaver = remember {
        listSaver<Set<Long>, Long>(
            save = { it.toList() },
            restore = { it.toSet() }
        )
    }
    var selectedIds by rememberSaveable(stateSaver = selectedIdsSaver) { mutableStateOf<Set<Long>>(emptySet()) }
    var pendingImport by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showPrivacyDialog by rememberSaveable { mutableStateOf(false) }
    var showBugReportDialog by rememberSaveable { mutableStateOf(false) }

    val todayEpoch = LocalDate.now().toEpochDay()
    val activeRemindersCount = remember(reminders, todayEpoch) {
        reminders.count { it.date >= todayEpoch }
    }
    val settingsSummary = "${if (appLanguage == AppLanguage.EN) "EN" else "PL"} · ${(uiScale.factor * 100).toInt()}%"

    val exportOkMsg = tr("Wyeksportowano dane do CSV.", "Data exported to CSV.")
    val exportErrMsg = tr("Nie udało się zapisać pliku CSV.", "Could not save CSV file.")
    val importReadErrMsg = tr("Nie udało się odczytać pliku CSV.", "Could not read CSV file.")
    val noFilePickerMsg = tr("Brak aplikacji do wyboru pliku.", "No file picker app found.")
    val noFileSaverMsg = tr("Brak aplikacji do zapisu pliku.", "No file saver app found.")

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

    val launchImport = {
        try {
            importLauncher.launch(arrayOf("text/*", "text/csv", "text/comma-separated-values", "application/csv"))
        } catch (_: ActivityNotFoundException) {
            vm.showMessage(noFilePickerMsg)
        }
    }

    val menuContent: @Composable (isTablet: Boolean) -> Unit = { isTablet ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = if (isTablet) 0.dp else 16.dp,
                top = 12.dp,
                end = if (isTablet) 0.dp else 16.dp,
                bottom = if (isTablet) 24.dp else 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(tr("Więcej", "More"), style = MaterialTheme.typography.headlineMedium)
            }
            if (importingCsv) {
                item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickMoreTile(
                        iconRes = MotoIcons.Notifications,
                        title = tr("Przypomnienia", "Reminders"),
                        subtitle = if (activeRemindersCount > 0) {
                            tr("$activeRemindersCount aktywne", "$activeRemindersCount active")
                        } else {
                            tr("Brak terminów", "No due dates")
                        },
                        selected = isTablet && selectedPane == "reminders",
                        onClick = {
                            if (isTablet) selectedPane = "reminders" else onOpenReminders()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    QuickMoreTile(
                        iconRes = MotoIcons.Settings,
                        title = tr("Ustawienia", "Settings"),
                        subtitle = settingsSummary,
                        selected = isTablet && selectedPane == "settings",
                        onClick = {
                            if (isTablet) selectedPane = "settings" else onOpenSettings()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                MoreSectionLabel(tr("Dane i kopia", "Data & backup"))
                Spacer(Modifier.height(6.dp))
                MoreGroupSurface {
                    MoreListRow(
                        iconRes = MotoIcons.FileDownload,
                        title = tr("Eksport do CSV", "Export to CSV"),
                        subtitle = tr("Zapisz historię pojazdów", "Save vehicle history"),
                        onClick = { selectedIds = emptySet(); showExportDialog = true }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    MoreListRow(
                        iconRes = MotoIcons.FileUpload,
                        title = tr("Import z CSV", "Import from CSV"),
                        subtitle = tr("Wczytaj dane z pliku", "Load data from file"),
                        onClick = launchImport
                    )
                }
            }

            item {
                MoreSectionLabel(tr("Pomoc i aplikacja", "Help & app"))
                Spacer(Modifier.height(6.dp))
                MoreGroupSurface {
                    MoreListRow(
                        iconRes = MotoIcons.Edit,
                        title = tr("Instruktor", "Guide"),
                        subtitle = tr("Samouczek krok po kroku", "Step-by-step tutorial"),
                        onClick = onOpenTutorial
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    MoreListRow(
                        iconRes = MotoIcons.Info,
                        title = tr("Zgłoś problem", "Report a problem"),
                        subtitle = tr("Opis błędu i zrzut ekranu", "Bug description and screenshot"),
                        onClick = { showBugReportDialog = true }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    MoreListRow(
                        iconRes = MotoIcons.Shield,
                        title = tr("Polityka prywatności", "Privacy policy"),
                        subtitle = tr("Zasady przetwarzania danych", "Data processing policy"),
                        onClick = { showPrivacyDialog = true }
                    )
                }
            }

            item {
                Box(Modifier.fillMaxWidth().padding(top = 4.dp), contentAlignment = Alignment.Center) {
                    Text(
                        tr("MotoLog · 100% offline", "MotoLog · 100% offline"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    GlowSurface {
        if (isExpanded) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Box(Modifier.weight(0.40f).fillMaxSize()) {
                    menuContent(true)
                }
                Box(Modifier.weight(0.60f).fillMaxSize()) {
                    if (selectedPane == "settings") {
                        SettingsScreen(vm = vm, onOpenTutorial = onOpenTutorial)
                    } else {
                        RemindersScreen(vm = vm, onOpenExpense = onOpenExpense)
                    }
                }
            }
        } else {
            menuContent(false)
        }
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
                            leadingContent = {
                                Checkbox(checked = checked, onCheckedChange = null)
                            },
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
            dismissButton = {
                TextButton(onClick = { pendingImport = null }) { Text(tr("Anuluj", "Cancel")) }
            }
        )
    }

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

internal fun readCsvFileName(context: Context, uri: Uri): String {
    val name = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }.getOrNull()
    return name?.takeIf { it.isNotBlank() } ?: (uri.lastPathSegment ?: "plik.csv")
}

@Composable
internal fun QuickMoreTile(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                Modifier
                    .size(38.dp)
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(iconRes),
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MoreSectionLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
internal fun MoreGroupSurface(content: @Composable () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column { content() }
    }
}

@Composable
internal fun MoreListRow(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = { Text(title, style = MaterialTheme.typography.titleSmall) },
        supportingContent = {
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        },
        leadingContent = {
            Box(
                Modifier.size(36.dp).background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(iconRes), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            }
        },
        trailingContent = {
            Icon(painterResource(MotoIcons.KeyboardArrowRight), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.clickable(onClick = onClick)
    )
}
