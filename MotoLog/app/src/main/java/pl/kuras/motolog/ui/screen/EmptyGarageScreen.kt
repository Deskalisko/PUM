package pl.kuras.motolog.ui.screen

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import pl.kuras.motolog.ui.AppViewModel
import pl.kuras.motolog.ui.components.GlowSurface
import pl.kuras.motolog.ui.components.LocalWindowWidthClass
import pl.kuras.motolog.ui.components.WindowWidthClass
import pl.kuras.motolog.ui.i18n.tr
import pl.kuras.motolog.ui.icons.MotoIcons





@Composable
fun EmptyGarageScreen(vm: AppViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val message by vm.message.collectAsStateWithLifecycle()
    val importingCsv by vm.importingCsv.collectAsStateWithLifecycle()
    val widthClass = LocalWindowWidthClass.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showVehicleForm by rememberSaveable { mutableStateOf(false) }
    var readingImport by remember { mutableStateOf(false) }
    var pendingImport by remember { mutableStateOf<Pair<String, String>?>(null) }

    val readErrMsg = tr("Nie udało się odczytać pliku CSV.", "Could not read CSV file.")
    val noFilePickerMsg = tr("Brak aplikacji do wyboru pliku.", "No file picker app found.")
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            readingImport = true
            scope.launch {
                val text = runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }.getOrNull()
                if (text.isNullOrBlank()) {
                    snackbarHostState.showSnackbar(readErrMsg)
                } else {
                    pendingImport = readCsvFileName(context, uri) to text
                }
                readingImport = false
            }
        }
    }

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearMessage()
        }
    }

    if (showVehicleForm) {
        VehicleFormScreen(
            vm = vm,
            vehicleId = null,
            onDone = {},
            onBack = { showVehicleForm = false }
        )
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        GlowSurface {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .then(if (widthClass != WindowWidthClass.Compact) Modifier.widthIn(max = 560.dp) else Modifier)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("MotoLog", style = MaterialTheme.typography.headlineLarge)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        tr(
                            "Nie masz jeszcze żadnego pojazdu. Dodaj pierwszy pojazd albo wczytaj gotową historię z pliku CSV.",
                            "You have no vehicles yet. Add your first vehicle or import history from a CSV file."
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(28.dp))

                    Card(
                        onClick = { showVehicleForm = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        androidx.compose.foundation.layout.Row(
                            Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painterResource(MotoIcons.DirectionsCar),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    tr("Dodaj pojazd", "Add vehicle"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    tr("Ręcznie uzupełnij profil i zacznij od zera.", "Fill in vehicle details manually and start fresh."),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Icon(
                                painterResource(MotoIcons.ArrowForward),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Card(
                        onClick = {
                            try {
                                importLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain", "*/*"))
                            } catch (_: ActivityNotFoundException) {
                                vm.showMessage(noFilePickerMsg)
                            }
                        },
                        enabled = !readingImport && !importingCsv,
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        )
                    ) {
                        androidx.compose.foundation.layout.Row(
                            Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painterResource(MotoIcons.FileUpload),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    if (readingImport || importingCsv) tr("Importowanie danych…", "Importing data…") else tr("Importuj historię (CSV)", "Import history (CSV)"),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    tr("Wczytaj plik .csv — pojazdy i wpisy dodadzą się automatycznie.", "Load a .csv file — vehicles and entries will be added automatically."),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                painterResource(MotoIcons.ArrowForward),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (readingImport || importingCsv) {
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                    }

                    Spacer(Modifier.height(16.dp))
                    Text(
                        tr("Wczytaj historię pojazdów i wpisów z pliku CSV.", "Load vehicle and entry history from a CSV file."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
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
                            "Znaleziono: ${preview.vehicles} pojazdów, ${preview.entries} wpisów.",
                            "Found: ${preview.vehicles} vehicles, ${preview.entries} entries."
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
}
