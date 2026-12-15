package pl.kuras.motolog.ui.screen

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.ui.AppViewModel
import pl.kuras.motolog.ui.components.GlowSurface
import pl.kuras.motolog.ui.components.LocalWindowWidthClass
import pl.kuras.motolog.ui.components.WindowWidthClass
import pl.kuras.motolog.ui.i18n.tr
import pl.kuras.motolog.ui.icons.MotoIcons

@Composable
fun MoreScreen(
    vm: AppViewModel,
    onOpenReminders: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTutorial: () -> Unit,
    onOpenExpense: (Long, ExpenseCategory) -> Unit = { _, _ -> }
) {
    val vehicles by vm.vehicles.collectAsStateWithLifecycle()
    val importingCsv by vm.importingCsv.collectAsStateWithLifecycle()
    val widthClass = LocalWindowWidthClass.current
    val isExpanded = widthClass == WindowWidthClass.Expanded
    var selectedPane by rememberSaveable { mutableStateOf("reminders") }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showExportDialog by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var pendingImport by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showBugReportDialog by remember { mutableStateOf(false) }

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
            importLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain", "*/*"))
        } catch (_: ActivityNotFoundException) {
            vm.showMessage(noFilePickerMsg)
        }
    }

    GlowSurface {
        if (isExpanded) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                LazyColumn(
                    modifier = Modifier.weight(0.40f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Spacer(Modifier.height(4.dp))
                        Text(tr("Więcej", "More"), style = MaterialTheme.typography.headlineMedium)
                        Text(tr("Dane, ustawienia i pomoc", "Data, settings and help"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (importingCsv) {
                        item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
                    }
                    item {
                        MoreItem(
                            MotoIcons.Notifications,
                            tr("Przypomnienia", "Reminders"),
                            tr("Terminy i powiadomienia", "Due dates & notifications"),
                            onClick = { selectedPane = "reminders" },
                            selected = selectedPane == "reminders"
                        )
                    }
                    item { MoreItem(MotoIcons.FileDownload, tr("Eksport danych", "Export data"), tr("Zapisz historię do CSV", "Save history to CSV"), { selectedIds = emptySet(); showExportDialog = true }) }
                    item { MoreItem(MotoIcons.FileUpload, tr("Import danych", "Import data"), tr("Wczytaj plik CSV", "Load CSV file"), launchImport) }
                    item { MoreItem(MotoIcons.Edit, tr("Instruktor", "Guide"), tr("Przejdź ponownie przez samouczek", "Walk through the tutorial again"), onOpenTutorial) }
                    item { MoreItem(MotoIcons.Info, tr("Zgłoś problem", "Report a problem"), tr("Wyślij opis i zrzut ekranu", "Send description and screenshot"), { showBugReportDialog = true }) }
                    item { MoreItem(MotoIcons.Shield, tr("Polityka prywatności", "Privacy policy"), tr("Informacje o danych offline", "Offline data information"), { showPrivacyDialog = true }) }
                    item {
                        MoreItem(
                            MotoIcons.Settings,
                            tr("Ustawienia", "Settings"),
                            tr("Język, skala, przypomnienia", "Language, scale, reminders"),
                            onClick = { selectedPane = "settings" },
                            selected = selectedPane == "settings"
                        )
                    }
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
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Spacer(Modifier.height(4.dp))
                    Text(tr("Więcej", "More"), style = MaterialTheme.typography.headlineMedium)
                    Text(tr("Dane, ustawienia i pomoc", "Data, settings and help"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (importingCsv) {
                    item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
                }
                item { MoreItem(MotoIcons.Notifications, tr("Przypomnienia", "Reminders"), tr("Terminy i powiadomienia", "Due dates & notifications"), onOpenReminders) }
                item { MoreItem(MotoIcons.FileDownload, tr("Eksport danych", "Export data"), tr("Zapisz historię do CSV", "Save history to CSV"), { selectedIds = emptySet(); showExportDialog = true }) }
                item { MoreItem(MotoIcons.FileUpload, tr("Import danych", "Import data"), tr("Wczytaj plik CSV", "Load CSV file"), launchImport) }
                item { MoreItem(MotoIcons.Edit, tr("Instruktor", "Guide"), tr("Przejdź ponownie przez samouczek", "Walk through the tutorial again"), onOpenTutorial) }
                item { MoreItem(MotoIcons.Info, tr("Zgłoś problem", "Report a problem"), tr("Wyślij opis i zrzut ekranu", "Send description and screenshot"), { showBugReportDialog = true }) }
                item { MoreItem(MotoIcons.Shield, tr("Polityka prywatności", "Privacy policy"), tr("Informacje o danych offline", "Offline data information"), { showPrivacyDialog = true }) }
                item { MoreItem(MotoIcons.Settings, tr("Ustawienia", "Settings"), tr("Język, skala, przypomnienia", "Language, scale, reminders"), onOpenSettings) }
            }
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
            dismissButton = {
                TextButton(onClick = { showPrivacyDialog = false }) { Text(tr("Anuluj", "Cancel")) }
            }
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
private fun MoreItem(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    selected: Boolean = false
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        ListItem(
            headlineContent = { Text(title, style = MaterialTheme.typography.titleSmall) },
            supportingContent = {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            },
            leadingContent = {
                Box(
                    Modifier.size(40.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(painterResource(iconRes), contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(20.dp))
                }
            },
            trailingContent = {
                Icon(painterResource(MotoIcons.KeyboardArrowRight), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
        )
    }
}
