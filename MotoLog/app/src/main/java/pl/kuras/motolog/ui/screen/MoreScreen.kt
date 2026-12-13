package pl.kuras.motolog.ui.screen

import android.content.ActivityNotFoundException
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
    var pendingImport by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) {
            scope.launch {
                val csv = vm.buildCsv(if (selectedIds.isEmpty()) null else selectedIds)
                context.contentResolver.openOutputStream(uri)?.use { it.write(csv.toByteArray()) }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                pendingImport = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }
        }
    }

    val launchImport = {
        try {
            importLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain", "*/*"))
        } catch (_: ActivityNotFoundException) {
            vm.showMessage("Brak aplikacji do wyboru pliku.")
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
                        Text("Więcej", style = MaterialTheme.typography.headlineMedium)
                        Text("Dane, ustawienia i pomoc", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (importingCsv) {
                        item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
                    }
                    item {
                        MoreItem(
                            MotoIcons.Notifications,
                            "Przypomnienia",
                            "Terminy i powiadomienia",
                            onClick = { selectedPane = "reminders" },
                            selected = selectedPane == "reminders"
                        )
                    }
                    item { MoreItem(MotoIcons.FileDownload, "Eksport danych", "Zapisz historię do CSV", { selectedIds = emptySet(); showExportDialog = true }) }
                    item { MoreItem(MotoIcons.FileUpload, "Import danych", "Wczytaj CSV (scal lub zastąp)", launchImport) }
                    item {
                        MoreItem(
                            MotoIcons.Settings,
                            "Ustawienia",
                            "Przypomnienia, powiadomienia, samouczek",
                            onClick = { selectedPane = "settings" },
                            selected = selectedPane == "settings"
                        )
                    }
                    item { MoreItem(MotoIcons.Edit, "Instruktor", "Przejdź ponownie przez samouczek", onOpenTutorial) }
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
                    Text("Więcej", style = MaterialTheme.typography.headlineMedium)
                    Text("Dane, ustawienia i pomoc", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (importingCsv) {
                    item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
                }
                item { MoreItem(MotoIcons.Notifications, "Przypomnienia", "Terminy i powiadomienia", onOpenReminders) }
                item { MoreItem(MotoIcons.FileDownload, "Eksport danych", "Zapisz historię do CSV", { selectedIds = emptySet(); showExportDialog = true }) }
                item { MoreItem(MotoIcons.FileUpload, "Import danych", "Wczytaj CSV (scal lub zastąp)", launchImport) }
                item { MoreItem(MotoIcons.Settings, "Ustawienia", "Przypomnienia, powiadomienia, samouczek", onOpenSettings) }
                item { MoreItem(MotoIcons.Edit, "Instruktor", "Przejdź ponownie przez samouczek", onOpenTutorial) }
            }
        }
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Eksport CSV") },
            text = {
                Column {
                    Text("Wybierz pojazdy do eksportu (puste = wszystkie).")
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
                        vm.showMessage("Brak aplikacji do zapisu pliku.")
                    }
                }) { Text("Eksportuj") }
            },
            dismissButton = { TextButton(onClick = { showExportDialog = false }) { Text("Anuluj") } }
        )
    }

    val text = pendingImport
    if (text != null) {
        AlertDialog(
            onDismissRequest = { pendingImport = null },
            title = { Text("Import danych") },
            text = { Text("Scal z istniejącymi danymi czy zastąpić całą bazę?") },
            confirmButton = {
                TextButton(onClick = {
                    vm.importCsv(text, replace = false)
                    pendingImport = null
                }) { Text("Scal") }
            },
            dismissButton = {
                TextButton(onClick = {
                    vm.importCsv(text, replace = true)
                    pendingImport = null
                }) { Text("Zastąp", color = MaterialTheme.colorScheme.error) }
            }
        )
    }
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
