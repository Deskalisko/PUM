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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.saveable.rememberSaveable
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
import pl.kuras.motolog.data.local.RefuelingPoint
import pl.kuras.motolog.domain.logic.ConsumptionCalculator
import pl.kuras.motolog.notifications.Notifications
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
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.LocalAppLanguage
import pl.kuras.motolog.ui.i18n.appLocale
import pl.kuras.motolog.ui.i18n.tr
import pl.kuras.motolog.ui.icons.MotoIcons
import pl.kuras.motolog.ui.ocr.OcrHelper
import pl.kuras.motolog.ui.ocr.ParsedReceipt
import pl.kuras.motolog.ui.ocr.ReceiptParser
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FuelFormScreen(
    vm: AppViewModel,
    entryId: Long?,
    onDone: () -> Unit,
    onBack: () -> Unit,
    autoScan: Boolean = false
) {
    val vehicle by vm.activeVehicle.collectAsStateWithLifecycle()
    val entries by vm.entries.collectAsStateWithLifecycle()
    val existing = remember(entryId, entries) { entries.firstOrNull { it.id == entryId } }

    var date by rememberSaveable(existing?.id) { mutableStateOf(existing?.date ?: DateUtils.todayEpochDay()) }
    var odometerText by rememberSaveable(existing?.id) { mutableStateOf(existing?.odometer?.toString() ?: "") }
    var amountText by rememberSaveable(existing?.id) { mutableStateOf(existing?.refueling?.amount?.toString() ?: "") }
    var priceText by rememberSaveable(existing?.id) { mutableStateOf(existing?.refueling?.unitPrice?.let { DateUtils.formatMoneyInput(it) } ?: "") }
    var costText by rememberSaveable(existing?.id) { mutableStateOf(existing?.cost?.let { DateUtils.formatMoneyInput(it) } ?: "") }
    var full by rememberSaveable(existing?.id) { mutableStateOf(existing?.refueling?.full ?: true) }
    var skipped by rememberSaveable(existing?.id) { mutableStateOf(existing?.refueling?.skippedPrevious ?: false) }
    var noteText by rememberSaveable(existing?.id) { mutableStateOf(existing?.note ?: "") }
    var sourceId by rememberSaveable(existing?.id, vehicle?.id) {
        mutableStateOf(existing?.refueling?.sourceId ?: vehicle?.sources?.firstOrNull()?.id ?: 0L)
    }
    var showDate by rememberSaveable { mutableStateOf(false) }
    var showSources by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }
    var showCameraPermissionDialog by rememberSaveable { mutableStateOf(false) }
    var ocrChoices by remember { mutableStateOf<List<ParsedReceipt>>(emptyList()) }
    var ocrNotice by rememberSaveable { mutableStateOf<String?>(null) }
    var tempUriString by rememberSaveable { mutableStateOf<String?>(null) }
    var tempFilePath by rememberSaveable { mutableStateOf<String?>(null) }
    val isEn = LocalAppLanguage.current == AppLanguage.EN
    val noCameraAppErr = tr("Brak aplikacji aparatu na urządzeniu.", "No camera app found on device.")
    val missingFieldsErr = tr("Uzupełnij przebieg, ilość i koszt.", "Enter odometer, amount, and cost.")

    val context = LocalContext.current
    fun recomputeCost() {
        val amount = DateUtils.parseNumber(amountText)
        val price = DateUtils.parseNumber(priceText)
        if (amount != null && price != null && amount > 0 && price > 0) {
            costText = String.format(java.util.Locale.forLanguageTag("pl-PL"), "%.2f", amount * price)
        }
    }

    fun applyParsedReceipt(parsed: ParsedReceipt) {
        parsed.amount?.let { amt ->
            val fmt3 = String.format(java.util.Locale.ROOT, "%.3f", amt)
            amountText = if (fmt3.endsWith("0")) fmt3.dropLast(1) else fmt3
        }
        parsed.unitPrice?.let { priceText = DateUtils.formatMoneyInput(it) }
        if (parsed.cost != null) {
            costText = DateUtils.formatMoneyInput(parsed.cost)
        } else {
            recomputeCost()
        }
        val matchedSource = parsed.fuelKind?.let { kind ->
            vehicle?.sources?.firstOrNull { it.kind.matchesCategory(kind) }
        }
        if (matchedSource != null) {
            sourceId = matchedSource.id
        }
        error = null
    }

    fun recomputePriceOrAmount() {
        val amount = DateUtils.parseNumber(amountText)
        val cost = DateUtils.parseNumber(costText)
        val price = DateUtils.parseNumber(priceText)
        if (amount != null && cost != null && amount > 0 && cost > 0) {
            priceText = String.format(java.util.Locale.forLanguageTag("pl-PL"), "%.2f", cost / amount)
        } else if ((amount == null || amount <= 0) && cost != null && price != null && cost > 0 && price > 0) {
            amountText = String.format(java.util.Locale.forLanguageTag("pl-PL"), "%.2f", cost / price)
        }
    }

    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val uri = tempUriString?.let(Uri::parse)
        if (success && uri != null) {
            OcrHelper.recognizeFromUri(
                context = context,
                uri = uri,
                onComplete = {
                    tempFilePath?.let { File(it).delete() }
                    tempFilePath = null
                    tempUriString = null
                }
            ) { text ->
                val items = ReceiptParser.parseAll(text)
                if ((context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
                    android.util.Log.d("MotoLogOCR", "=== PARSED RECEIPT ITEMS (${items.size}) === $items")
                }
                ocrNotice = null
                val sources = vehicle?.sources.orEmpty()
                when {
                    items.size > 1 -> {
                        val matching = items.filter { item ->
                            val kind = item.fuelKind ?: return@filter false
                            sources.any { it.kind.matchesCategory(kind) }
                        }
                        if (sources.size == 1 && matching.size == 1) {
                            val onlySource = sources.first()
                            applyParsedReceipt(matching.first())
                            ocrNotice = if (isEn) {
                                "Detected ${items.size} fuel items on receipt; selected ${onlySource.kind.label(true)} (vehicle's only source)."
                            } else {
                                "Wykryto ${items.size} paliwa na paragonie, wybrano tylko ${onlySource.kind.label(false)} (jedyne źródło pojazdu)."
                            }
                        } else if (sources.size > 1 && matching.size == 1) {
                            val matchedKind = matching.first().fuelKind
                            applyParsedReceipt(matching.first())
                            ocrNotice = if (isEn) {
                                "Detected ${items.size} fuel items on receipt; selected ${matchedKind?.label(true) ?: "fuel"} matching your vehicle."
                            } else {
                                "Wykryto ${items.size} paliwa na paragonie, wybrano ${matchedKind?.label(false) ?: "paliwo"} pasujące do pojazdu."
                            }
                        } else {
                            ocrChoices = if (matching.size >= 2) matching else items
                        }
                    }
                    items.size == 1 -> applyParsedReceipt(items.first())
                    else -> error = if (isEn) {
                        "Could not read receipt data. Enter values manually."
                    } else {
                        "Nie udało się odczytać danych z paragonu. Wpisz wartości ręcznie."
                    }
                }
            }
        } else {
            tempFilePath?.let { File(it).delete() }
            tempFilePath = null
            tempUriString = null
        }
    }

    fun launchScan() {
        val dir = File(context.cacheDir, "ocr").apply { mkdirs() }
        val file = File(dir, "scan_" + System.currentTimeMillis() + ".jpg")
        val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
        tempFilePath = file.absolutePath
        tempUriString = uri.toString()
        try {
            takePicture.launch(uri)
        } catch (_: ActivityNotFoundException) {
            error = noCameraAppErr
        } catch (_: SecurityException) {
            tempFilePath?.let { File(it).delete() }
            tempFilePath = null
            tempUriString = null
            showCameraPermissionDialog = true
        }
    }

    val vehicleValue = vehicle
    if (vehicleValue == null) {
        Text(tr("Brak pojazdu.", "No vehicle."))
        return
    }

    var autoScanTriggered by rememberSaveable { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(autoScan) {
        if (autoScan && entryId == null && !autoScanTriggered) {
            autoScanTriggered = true
            launchScan()
        }
    }

    var attemptedSubmit by remember { mutableStateOf(false) }
    val odoEmptyErr = tr("Podaj stan licznika.", "Enter odometer.")
    val odoNegErr = tr("Przebieg nie może być ujemny.", "Odometer cannot be negative.")
    val positiveNumErr = tr("Wpisz wartość większą od 0.", "Enter a value > 0.")

    val parsedOdo = DateUtils.parseLong(odometerText)
    val parsedAmount = DateUtils.parseNumber(amountText)
    val parsedPrice = DateUtils.parseMoneyToGrosze(priceText)
    val parsedCost = DateUtils.parseMoneyToGrosze(costText)

    val odoError = when {
        odometerText.isNotBlank() && parsedOdo == null -> odoEmptyErr
        parsedOdo != null && parsedOdo < 0L -> odoNegErr
        attemptedSubmit && odometerText.isBlank() -> odoEmptyErr
        else -> null
    }
    val amountError = when {
        amountText.isNotBlank() && (parsedAmount == null || parsedAmount <= 0.0) -> positiveNumErr
        attemptedSubmit && (parsedAmount == null || parsedAmount <= 0.0) -> positiveNumErr
        else -> null
    }
    val priceError = when {
        priceText.isNotBlank() && (parsedPrice == null || parsedPrice <= 0L) -> positiveNumErr
        attemptedSubmit && (parsedPrice == null || parsedPrice <= 0L) -> positiveNumErr
        else -> null
    }
    val costError = when {
        costText.isNotBlank() && (parsedCost == null || parsedCost <= 0L) -> positiveNumErr
        attemptedSubmit && (parsedCost == null || parsedCost <= 0L) -> positiveNumErr
        else -> null
    }

    fun save() {
        attemptedSubmit = true
        val odometer = parsedOdo
        val amount = parsedAmount
        val cost = parsedCost
        val price = parsedPrice ?: 0L
        if (odometer == null || odometer < 0L || amount == null || cost == null || amount <= 0 || cost <= 0 || price <= 0) {
            error = missingFieldsErr
        } else {
            error = null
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
            SheetHeader(if (entryId == null) tr("Nowe tankowanie", "New refueling") else tr("Edycja tankowania", "Edit refueling"), onClose = onBack)
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(18.dp))
                FormPicker(tr("Data", "Date"), DateUtils.formatDate(date), onClick = { showDate = true })
                val latestEntryDate = remember(entries, existing?.id) {
                    entries.filter { it.id != existing?.id }.maxOfOrNull { it.date }
                }
                if (latestEntryDate != null && date < latestEntryDate) {
                    Spacer(Modifier.height(10.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painterResource(MotoIcons.Info),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                tr("Wybrana data jest wcześniejsza niż ostatni wpis (", "Selected date is earlier than the last entry (") + DateUtils.formatDate(latestEntryDate) + ").",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                OutlineActionButton(tr("Skanuj paragon (OCR)", "Scan receipt (OCR)"), onClick = { launchScan() })
                ocrNotice?.let { notice ->
                    Spacer(Modifier.height(10.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painterResource(MotoIcons.Info),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                notice,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))
                SectionTitle(tr("Tankowanie", "Refueling"))
                Spacer(Modifier.height(12.dp))
                FormCard {
                    Box {
                        val sourceLabel = vehicleValue.sources.firstOrNull { it.id == sourceId }?.kind?.label(isEn) ?: tr("Wybierz", "Select")
                        FormPicker(tr("Źródło zasilania", "Power source"), sourceLabel, onClick = { showSources = true })
                        DropdownMenu(expanded = showSources, onDismissRequest = { showSources = false }) {
                            vehicleValue.sources.forEach { source ->
                                DropdownMenuItem(text = { Text(source.kind.label(isEn)) }, onClick = {
                                    sourceId = source.id
                                    showSources = false
                                })
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    FormTextField(
                        odometerText, { odometerText = it }, tr("Stan licznika", "Odometer"), Modifier.fillMaxWidth(),
                        placeholder = "0", keyboardType = KeyboardType.Number, suffix = "km",
                        isError = odoError != null, supportingText = odoError
                    )
                    Spacer(Modifier.height(14.dp))
                    val unit = vehicleValue.sources.firstOrNull { it.id == sourceId }?.kind?.unit ?: "l"
                    FormTextField(
                        amountText, { amountText = it; recomputeCost() }, tr("Ilość paliwa / energii", "Fuel / energy amount"),
                        Modifier.fillMaxWidth(), placeholder = "0", keyboardType = KeyboardType.Decimal, suffix = unit,
                        isError = amountError != null, supportingText = amountError
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FormTextField(
                            priceText, { priceText = it; recomputeCost(); if (costText.isNotBlank() && amountText.isBlank()) recomputePriceOrAmount() }, tr("Cena jedn.", "Unit price"),
                            Modifier.weight(1f), placeholder = "0,00", keyboardType = KeyboardType.Decimal, suffix = "zł",
                            isError = priceError != null, supportingText = priceError
                        )
                        FormTextField(
                            costText, { costText = it; recomputePriceOrAmount() }, tr("Koszt", "Cost"),
                            Modifier.weight(1f), placeholder = "0,00", keyboardType = KeyboardType.Decimal, suffix = "zł",
                            isError = costError != null, supportingText = costError
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    SwitchRow(tr("Tankowanie do pełna", "Full tank"), full) { full = it }
                    SwitchRow(tr("Pominięto ostatnie tankowanie", "Skipped previous refueling"), skipped) { skipped = it }

                    val targetId = existing?.id ?: Long.MAX_VALUE
                    val sourcePoints = remember(entries, existing?.id, sourceId) {
                        entries.mapNotNull { entry ->
                            if (entry.id == existing?.id) return@mapNotNull null
                            val ref = entry.refueling ?: return@mapNotNull null
                            if (ref.sourceId != sourceId) return@mapNotNull null
                            RefuelingPoint(
                                entryId = entry.id,
                                date = entry.date,
                                odometer = entry.odometer,
                                amount = ref.amount,
                                isFull = ref.full,
                                wasSkipped = ref.skippedPrevious
                            )
                        }
                    }
                    val liveConsumption = remember(sourcePoints, targetId, date, parsedOdo, parsedAmount, full, skipped) {
                        val odo = parsedOdo
                        val amt = parsedAmount
                        if (odo == null || amt == null || amt <= 0.0 || sourceId <= 0L) {
                            null
                        } else {
                            val currentPoint = RefuelingPoint(
                                entryId = targetId,
                                date = date,
                                odometer = odo,
                                amount = amt,
                                isFull = full,
                                wasSkipped = skipped
                            )
                            ConsumptionCalculator.compute(sourcePoints + currentPoint)
                                .points
                                .firstOrNull { it.entryId == targetId }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    val avgValue = if (liveConsumption != null) {
                        String.format(appLocale(), "%.1f", liveConsumption.consumption)
                    } else {
                        "—"
                    }
                    val prevFullOdo = remember(sourcePoints, date, parsedOdo) {
                        sourcePoints
                            .filter { it.isFull && !it.wasSkipped && it.odometer != null && it.date <= date }
                            .maxWithOrNull(compareBy({ it.date }, { it.odometer }))
                            ?.odometer
                    }
                    val activeSourceName = vehicleValue.sources.firstOrNull { it.id == sourceId }?.kind?.label(isEn) ?: tr("tego paliwa", "this fuel")
                    val avgSupport = when {
                        liveConsumption != null -> tr(
                            "Wyliczone z dystansu ${DateUtils.formatKm(liveConsumption.distanceKm)}",
                            "Calculated from ${DateUtils.formatKm(liveConsumption.distanceKm)}"
                        )
                        !full -> tr(
                            "Zaznacz \"Tankowanie do pełna\", aby wyliczyć spalanie",
                            "Enable \"Full tank\" to calculate consumption"
                        )
                        skipped -> tr(
                            "Wyłącz \"Pominięto ostatnie tankowanie\", aby wyliczyć spalanie",
                            "Disable \"Skipped previous\" to calculate consumption"
                        )
                        prevFullOdo == null -> tr(
                            "Brak wcześniejszego pełnego tankowania dla: $activeSourceName",
                            "No previous full refueling for: $activeSourceName"
                        )
                        parsedOdo != null && parsedOdo <= prevFullOdo -> tr(
                            "Przebieg musi być > ${DateUtils.formatKm(prevFullOdo)}",
                            "Odometer must be > ${DateUtils.formatKm(prevFullOdo)}"
                        )
                        else -> tr(
                            "Wpisz przebieg i ilość paliwa",
                            "Enter odometer and fuel amount"
                        )
                    }
                    FormTextField(
                        value = avgValue,
                        onValueChange = {},
                        label = tr("Średnie spalanie", "Avg. consumption"),
                        modifier = Modifier.fillMaxWidth(),
                        suffix = "$unit/100 km",
                        enabled = false,
                        supportingText = avgSupport
                    )
                }

                Spacer(Modifier.height(16.dp))
                FormTextField(
                    noteText, { noteText = it }, tr("Notatka · opcjonalnie", "Note · optional"), Modifier.fillMaxWidth(),
                    placeholder = tr("np. trasa w górach", "e.g. highway trip"), singleLine = false
                )

                if (error != null) {
                    ErrorText(error!!)
                }
                Spacer(Modifier.height(24.dp))
                PrimaryButton(tr("Zapisz tankowanie", "Save refueling"), onClick = { save() })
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
                        Text(tr("Usuń tankowanie", "Delete refueling"))
                    }
                }
                Spacer(Modifier.height(36.dp))
            }
        }
    }

    if (ocrChoices.size > 1) {
        AlertDialog(
            onDismissRequest = { ocrChoices = emptyList() },
            title = { Text(tr("Wybierz pozycję z paragonu", "Choose fuel item from receipt")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        tr(
                            "Wykryto kilka pozycji paliwowych. Wybierz tę, którą chcesz wpisać:",
                            "Multiple fuel items detected. Pick the one to fill in:"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ocrChoices.forEach { item ->
                        val itemTitle = item.label?.takeIf { it.isNotBlank() } ?: tr("Paliwo", "Fuel")
                        val parts = buildList {
                            item.amount?.let { add(String.format(java.util.Locale.forLanguageTag("pl-PL"), "%.2f", it)) }
                            item.unitPrice?.let { add(DateUtils.formatMoney(it) + "/j") }
                            item.cost?.let { add(DateUtils.formatMoney(it)) }
                        }.joinToString(" · ")
                        Card(
                            onClick = {
                                applyParsedReceipt(item)
                                ocrChoices = emptyList()
                            },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text(itemTitle, style = MaterialTheme.typography.titleSmall)
                                if (parts.isNotEmpty()) {
                                    Text(
                                        parts,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { ocrChoices = emptyList() }) { Text(tr("Anuluj", "Cancel")) }
            }
        )
    }

    if (showDeleteConfirm && existing != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(tr("Usunąć tankowanie?", "Delete refueling?")) },
            text = { Text(tr("Tej operacji nie można cofnąć. Wpis zostanie usunięty z historii.", "This action cannot be undone. The entry will be removed from history.")) },
            confirmButton = {
                Button(
                    onClick = { vm.deleteEntry(existing.id, onDone = onBack) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(tr("Usuń", "Delete"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text(tr("Anuluj", "Cancel")) }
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
            dismissButton = { TextButton(onClick = { showDate = false }) { Text(tr("Anuluj", "Cancel")) } }
        ) {
            DatePicker(state = state)
        }
    }

    if (showCameraPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showCameraPermissionDialog = false },
            title = { Text(tr("Brak dostępu do aparatu", "Camera access blocked")) },
            text = {
                Text(
                    tr(
                        "Aby zeskanować paragon, zezwól aplikacji na korzystanie z aparatu w ustawieniach systemu.",
                        "To scan a receipt, allow camera access in system app settings."
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showCameraPermissionDialog = false
                    Notifications.openAppSettings(context)
                }) { Text(tr("Otwórz ustawienia", "Open settings")) }
            },
            dismissButton = {
                TextButton(onClick = { showCameraPermissionDialog = false }) { Text(tr("Anuluj", "Cancel")) }
            }
        )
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
