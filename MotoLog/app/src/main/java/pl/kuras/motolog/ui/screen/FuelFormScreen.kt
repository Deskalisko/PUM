package pl.kuras.motolog.ui.screen

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pl.kuras.motolog.common.DateUtils
import pl.kuras.motolog.ui.AppViewModel
import pl.kuras.motolog.ui.components.ErrorText
import pl.kuras.motolog.ui.components.FormCard
import pl.kuras.motolog.ui.components.FormPicker
import pl.kuras.motolog.ui.components.FormTextField
import pl.kuras.motolog.ui.components.OutlineActionButton
import pl.kuras.motolog.ui.components.PrimaryButton
import pl.kuras.motolog.ui.components.SectionTitle
import pl.kuras.motolog.ui.components.SheetHeader
import pl.kuras.motolog.ui.components.SheetSurface
import pl.kuras.motolog.ui.icons.MotoIcons
import pl.kuras.motolog.ui.ocr.OcrHelper
import pl.kuras.motolog.ui.ocr.ReceiptParser
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FuelFormScreen(vm: AppViewModel, entryId: Long?, onDone: () -> Unit, onBack: () -> Unit) {
    val vehicle by vm.activeVehicle.collectAsStateWithLifecycle()
    val entries by vm.entries.collectAsStateWithLifecycle()
    val existing = remember(entryId, entries) { entries.firstOrNull { it.id == entryId } }

    var date by remember(existing) { mutableStateOf(existing?.date ?: DateUtils.todayEpochDay()) }
    var odometerText by remember(existing) { mutableStateOf(existing?.odometer?.toString() ?: "") }
    var amountText by remember(existing) { mutableStateOf(existing?.refueling?.amount?.toString() ?: "") }
    var priceText by remember(existing) { mutableStateOf(existing?.refueling?.unitPrice?.let { DateUtils.formatMoneyInput(it) } ?: "") }
    var costText by remember(existing) { mutableStateOf(existing?.cost?.let { DateUtils.formatMoneyInput(it) } ?: "") }
    var full by remember(existing) { mutableStateOf(existing?.refueling?.full ?: true) }
    var skipped by remember(existing) { mutableStateOf(existing?.refueling?.skippedPrevious ?: false) }
    var noteText by remember(existing) { mutableStateOf(existing?.note ?: "") }
    var sourceId by remember(existing, vehicle) {
        mutableStateOf(existing?.refueling?.sourceId ?: vehicle?.sources?.firstOrNull()?.id ?: 0L)
    }
    var showDate by remember { mutableStateOf(false) }
    var showSources by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var tempUri by remember { mutableStateOf<Uri?>(null) }
    val context = LocalContext.current

    fun recomputeCost() {
        val amount = DateUtils.parseNumber(amountText)
        val price = DateUtils.parseNumber(priceText)
        if (amount != null && price != null && amount > 0 && price > 0) {
            costText = String.format(java.util.Locale("pl", "PL"), "%.2f", amount * price)
        }
    }

    fun recomputePrice() {
        val amount = DateUtils.parseNumber(amountText)
        val cost = DateUtils.parseNumber(costText)
        if (amount != null && cost != null && amount > 0 && cost > 0) {
            priceText = String.format(java.util.Locale("pl", "PL"), "%.2f", cost / amount)
        }
    }

    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val uri = tempUri
        if (success && uri != null) {
            OcrHelper.recognizeFromUri(context, uri) { text ->
                val parsed = ReceiptParser.parse(text)
                parsed.amount?.let { amountText = String.format(java.util.Locale.ROOT, "%.2f", it) }
                parsed.unitPrice?.let { priceText = DateUtils.formatMoneyInput(it) }
                parsed.cost?.let { costText = DateUtils.formatMoneyInput(it) }
                recomputeCost()
            }
        }
    }

    fun launchScan() {
        val dir = File(context.cacheDir, "ocr").apply { mkdirs() }
        val file = File(dir, "scan_" + System.currentTimeMillis() + ".jpg")
        val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
        tempUri = uri
        try {
            takePicture.launch(uri)
        } catch (_: ActivityNotFoundException) {
            error = "Brak aplikacji aparatu na urządzeniu."
        } catch (_: SecurityException) {
            error = "Brak uprawnień do uruchomienia aparatu."
        }
    }

    val vehicleValue = vehicle
    if (vehicleValue == null) {
        Text("Brak pojazdu.")
        return
    }

    fun save() {
        val odometer = DateUtils.parseLong(odometerText)
        val amount = DateUtils.parseNumber(amountText)
        val cost = DateUtils.parseMoneyToGrosze(costText)
        val price = DateUtils.parseMoneyToGrosze(priceText) ?: 0L
        if (odometer == null || amount == null || cost == null || amount <= 0 || cost <= 0 || price <= 0) {
            error = "Uzupełnij przebieg, ilość i koszt."
        } else {
            vm.saveRefueling(
                entryId = existing?.id,
                vehicleId = vehicleValue.id,
                date = date,
                odometer = odometer,
                cost = cost,
                note = noteText.ifBlank { null },
                sourceId = sourceId,
                amount = amount,
                unitPrice = price,
                full = full,
                skippedPrevious = skipped,
                onDone = onDone
            )
        }
    }

    SheetSurface {
        Column(Modifier.fillMaxSize().imePadding()) {
            SheetHeader(if (entryId == null) "Nowe tankowanie" else "Edycja tankowania", onClose = onBack)
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(18.dp))
                FormPicker("Data", DateUtils.formatDate(date), onClick = { showDate = true })
                Spacer(Modifier.height(14.dp))
                OutlineActionButton("Skanuj paragon (OCR)", onClick = { launchScan() })

                Spacer(Modifier.height(22.dp))
                SectionTitle("Tankowanie")
                Spacer(Modifier.height(12.dp))
                FormCard {
                    Box {
                        val sourceLabel = vehicleValue.sources.firstOrNull { it.id == sourceId }?.kind?.label ?: "Wybierz"
                        FormPicker("Źródło zasilania", sourceLabel, onClick = { showSources = true })
                        DropdownMenu(expanded = showSources, onDismissRequest = { showSources = false }) {
                            vehicleValue.sources.forEach { source ->
                                DropdownMenuItem(text = { Text(source.kind.label) }, onClick = {
                                    sourceId = source.id
                                    showSources = false
                                })
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    FormTextField(
                        odometerText, { odometerText = it }, "Stan licznika", Modifier.fillMaxWidth(),
                        placeholder = "0", keyboardType = KeyboardType.Number, suffix = "km"
                    )
                    Spacer(Modifier.height(14.dp))
                    val unit = vehicleValue.sources.firstOrNull { it.id == sourceId }?.kind?.unit ?: "l"
                    FormTextField(
                        amountText, { amountText = it; recomputeCost() }, "Ilość paliwa / energii",
                        Modifier.fillMaxWidth(), placeholder = "0", keyboardType = KeyboardType.Decimal, suffix = unit
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FormTextField(
                            priceText, { priceText = it; recomputeCost() }, "Cena jedn.",
                            Modifier.weight(1f), placeholder = "0,00", keyboardType = KeyboardType.Decimal, suffix = "zł"
                        )
                        FormTextField(
                            costText, { costText = it; recomputePrice() }, "Koszt",
                            Modifier.weight(1f), placeholder = "0,00", keyboardType = KeyboardType.Decimal, suffix = "zł"
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    SwitchRow("Tankowanie do pełna", full) { full = it }
                    SwitchRow("Pominięto ostatnie tankowanie", skipped) { skipped = it }
                }

                Spacer(Modifier.height(16.dp))
                FormTextField(
                    noteText, { noteText = it }, "Notatka · opcjonalnie", Modifier.fillMaxWidth(),
                    placeholder = "np. trasa w górach", singleLine = false
                )

                if (error != null) {
                    ErrorText(error!!)
                }
                Spacer(Modifier.height(24.dp))
                PrimaryButton("Zapisz tankowanie", onClick = { save() })
                if (existing != null) {
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(painterResource(MotoIcons.Delete), contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Usuń tankowanie")
                    }
                }
                Spacer(Modifier.height(36.dp))
            }
        }
    }

    if (showDeleteConfirm && existing != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Usunąć tankowanie?") },
            text = { Text("Tej operacji nie można cofnąć. Wpis zostanie usunięty z historii.") },
            confirmButton = {
                Button(
                    onClick = { vm.deleteEntry(existing.id, onDone = onBack) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text("Usuń")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Anuluj") }
            }
        )
    }

    if (showDate) {
        val state = androidx.compose.material3.rememberDatePickerState(
            initialSelectedDateMillis = date * 86_400_000L
        )
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { date = it / 86_400_000L }
                    showDate = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDate = false }) { Text("Anuluj") } }
        ) {
            DatePicker(state = state)
        }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
