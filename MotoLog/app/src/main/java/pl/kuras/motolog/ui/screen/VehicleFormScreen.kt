package pl.kuras.motolog.ui.screen

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import pl.kuras.motolog.common.DateUtils
import pl.kuras.motolog.domain.logic.Validation
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.PowerSource
import pl.kuras.motolog.domain.model.Vehicle
import pl.kuras.motolog.ui.AppViewModel
import pl.kuras.motolog.ui.components.ErrorText
import pl.kuras.motolog.ui.components.FieldLabel
import pl.kuras.motolog.ui.components.FormCard
import pl.kuras.motolog.ui.components.FormPicker
import pl.kuras.motolog.ui.components.FormTextField
import pl.kuras.motolog.ui.components.OutlineActionButton
import pl.kuras.motolog.ui.components.PrimaryButton
import pl.kuras.motolog.ui.components.SectionTitle
import pl.kuras.motolog.ui.components.SheetHeader
import pl.kuras.motolog.ui.components.SheetSurface
import pl.kuras.motolog.ui.components.SourceCardHeader
import pl.kuras.motolog.ui.components.VehiclePhotoCropDialog
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.LocalAppLanguage
import pl.kuras.motolog.ui.i18n.tr
import pl.kuras.motolog.ui.icons.MotoIcons
import java.io.File

private data class SourceDraft(val id: Long, val kind: FuelKind, val capacity: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleFormScreen(vm: AppViewModel, vehicleId: Long?, onDone: () -> Unit, onBack: () -> Unit) {
    val vehicles by vm.vehicles.collectAsStateWithLifecycle()
    val existing = remember(vehicleId, vehicles) { vehicles.firstOrNull { it.id == vehicleId } }
    val context = LocalContext.current

    var make by rememberSaveable(existing?.id) { mutableStateOf(existing?.make ?: "") }
    var model by rememberSaveable(existing?.id) { mutableStateOf(existing?.model ?: "") }
    var plate by rememberSaveable(existing?.id) { mutableStateOf(existing?.plate ?: "") }
    var yearText by rememberSaveable(existing?.id) { mutableStateOf(existing?.year?.toString() ?: "") }
    var odometerText by rememberSaveable(existing?.id) { mutableStateOf(existing?.initialOdometer?.toString() ?: "") }
    var photoPath by rememberSaveable(existing?.id) { mutableStateOf(existing?.photoPath) }
    var pendingCropUriString by rememberSaveable { mutableStateOf<String?>(null) }
    val sourcesSaver = remember {
        listSaver<List<SourceDraft>, String>(
            save = { list -> list.flatMap { listOf(it.id.toString(), it.kind.name, it.capacity) } },
            restore = { flat ->
                flat.chunked(3).mapNotNull { chunk ->
                    if (chunk.size != 3) null
                    else {
                        val id = chunk[0].toLongOrNull() ?: 0L
                        val kind = runCatching { FuelKind.valueOf(chunk[1]) }.getOrNull() ?: FuelKind.PETROL_95
                        SourceDraft(id, kind, chunk[2])
                    }
                }
            }
        )
    }
    var sources by rememberSaveable(existing?.id, stateSaver = sourcesSaver) {
        mutableStateOf(
            existing?.sources?.map { SourceDraft(it.id, it.kind, it.capacity.toString()) }
                ?: listOf(SourceDraft(0L, FuelKind.PETROL_95, ""))
        )
    }
    var openMenu by remember { mutableStateOf(-1) }
    var error by remember { mutableStateOf<String?>(null) }
    var attemptedSubmit by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showRemovePhotoConfirm by remember { mutableStateOf(false) }
    var pendingRemoveSourceIndex by remember { mutableStateOf<Int?>(null) }

    val isEn = LocalAppLanguage.current == AppLanguage.EN
    val noGalleryMsg = tr("Brak aplikacji galerii na urządzeniu.", "No gallery app found on device.")
    val capRangeError = tr("Pojemność musi być w zakresie 1–300.", "Capacity must be between 1 and 300.")
    val makeErrText = tr("Podaj markę pojazdu.", "Enter vehicle make.")
    val modelErrText = tr("Podaj model pojazdu.", "Enter vehicle model.")
    val plateErrText = tr("Podaj numer rejestracyjny.", "Enter license plate.")
    val plateDupErrText = tr("Pojazd o tym numerze już istnieje.", "A vehicle with this plate already exists.")
    val maxYear = remember { java.time.LocalDate.now().year + 1 }
    val yearErrText = tr("Rocznik: 1900–$maxYear.", "Year: 1900–$maxYear.")
    val odoEmptyErr = tr("Podaj przebieg w km.", "Enter odometer in km.")
    val odoNumErr = tr("Przebieg musi być liczbą.", "Odometer must be a number.")
    val odoNegErr = tr("Przebieg nie może być ujemny.", "Odometer cannot be negative.")

    val makeError = if (attemptedSubmit && make.isBlank()) makeErrText else null
    val modelError = if (attemptedSubmit && model.isBlank()) modelErrText else null
    val normalizedPlate = plate.trim().uppercase()
    val plateDuplicate = normalizedPlate.isNotBlank() && vehicles.any {
        it.id != existing?.id && it.plate.trim().uppercase() == normalizedPlate
    }
    val plateError = when {
        plateDuplicate -> plateDupErrText
        attemptedSubmit && plate.isBlank() -> plateErrText
        else -> null
    }
    val parsedYear = yearText.toIntOrNull()
    val yearInvalid = (yearText.isNotBlank() && (parsedYear == null || parsedYear !in 1900..maxYear)) ||
        (attemptedSubmit && (parsedYear == null || parsedYear !in 1900..maxYear))
    val yearError = if (yearInvalid) yearErrText else null

    val parsedOdometer = DateUtils.parseLong(odometerText)
    val odometerError = if (existing != null) null else when {
        odometerText.isNotBlank() && parsedOdometer == null -> odoNumErr
        parsedOdometer != null && parsedOdometer < 0L -> odoNegErr
        attemptedSubmit && odometerText.isBlank() -> odoEmptyErr
        else -> null
    }
    val showCapacityError = attemptedSubmit

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            pendingCropUriString = uri.toString()
        }
    }

    fun save() {
        attemptedSubmit = true
        val year = parsedYear ?: 0
        val odometer = parsedOdometer
        val parsedSources = sources.map { it.kind to DateUtils.parseNumber(it.capacity) }
        val capacityInvalid = parsedSources.any { (_, cap) -> cap == null || cap < 1.0 || cap > 300.0 }
        val odoInvalid = existing == null && (odometerText.isBlank() || odometer == null || odometer < 0L)
        val sourceErrors = Validation.powerSources(parsedSources)
            .filterNot { it.startsWith("Pojemność") }
        val fieldsInvalid = make.isBlank() || model.isBlank() || plate.isBlank() || plateDuplicate || year !in 1900..maxYear
        error = sourceErrors.takeIf { it.isNotEmpty() }?.joinToString(" ")
        if (fieldsInvalid || sourceErrors.isNotEmpty() || odoInvalid || capacityInvalid) {
            return
        }
        val oldPhoto = existing?.photoPath
        if (oldPhoto != null && oldPhoto != photoPath) {
            runCatching { File(oldPhoto).delete() }
        }
        run {
            vm.saveVehicle(
                Vehicle(
                    id = existing?.id ?: 0L,
                    make = make,
                    model = model,
                    plate = plate,
                    year = year,
                    initialOdometer = odometer ?: 0L,
                    photoPath = photoPath,
                    sources = sources.map { draft ->
                        PowerSource(
                            id = draft.id,
                            vehicleId = existing?.id ?: 0L,
                            kind = draft.kind,
                            capacity = DateUtils.parseNumber(draft.capacity) ?: 0.0,
                            consumption = 0.0
                        )
                    }
                ),
                onDone = onDone
            )
        }
    }

    SheetSurface {
        Column(Modifier.fillMaxSize().imePadding()) {
            SheetHeader(if (vehicleId == null) tr("Dodaj pojazd", "Add vehicle") else tr("Edytuj pojazd", "Edit vehicle"), onClose = onBack)
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(18.dp))
                FieldLabel(tr("Zdjęcie pojazdu · opcjonalnie", "Vehicle photo · optional"))
                VehiclePhotoSection(
                    photoPath = photoPath,
                    onPick = {
                        try {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        } catch (_: ActivityNotFoundException) {
                            vm.showMessage(noGalleryMsg)
                        }
                    },
                    onRemove = {
                        showRemovePhotoConfirm = true
                    }
                )
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FormTextField(
                        make, { make = it }, tr("Marka", "Make"), Modifier.weight(1f),
                        placeholder = tr("np. Marka", "e.g. Make"),
                        isError = makeError != null, supportingText = makeError
                    )
                    FormTextField(
                        model, { model = it }, tr("Model", "Model"), Modifier.weight(1f),
                        placeholder = tr("np. Model", "e.g. Model"),
                        isError = modelError != null, supportingText = modelError
                    )
                }
                Spacer(Modifier.height(14.dp))
                FormTextField(
                    plate, { plate = it }, tr("Numer rejestracyjny", "License plate"), Modifier.fillMaxWidth(),
                    placeholder = tr("np. RZ 12345", "e.g. AB 12345"),
                    isError = plateError != null, supportingText = plateError
                )
                Spacer(Modifier.height(14.dp))
                if (existing == null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FormTextField(
                            yearText, { yearText = it }, tr("Rocznik", "Year"), Modifier.weight(1f),
                            placeholder = tr("np. 2020", "e.g. 2020"), keyboardType = KeyboardType.Number,
                            isError = yearError != null, supportingText = yearError
                        )
                        FormTextField(
                            value = odometerText,
                            onValueChange = { odometerText = it },
                            label = tr("Przebieg", "Odometer"),
                            modifier = Modifier.weight(1f),
                            placeholder = tr("np. 150000", "e.g. 150000"),
                            keyboardType = KeyboardType.Number,
                            suffix = "km",
                            isError = odometerError != null,
                            supportingText = odometerError
                        )
                    }
                } else {
                    FormTextField(
                        yearText, { yearText = it }, tr("Rocznik", "Year"), Modifier.fillMaxWidth(),
                        placeholder = tr("np. 2020", "e.g. 2020"), keyboardType = KeyboardType.Number,
                        isError = yearError != null, supportingText = yearError
                    )
                }

                Spacer(Modifier.height(22.dp))
                SectionTitle(tr("Źródła zasilania", "Power sources"), sources.size.toString() + "/2")
                Spacer(Modifier.height(12.dp))
                sources.forEachIndexed { index, draft ->
                    val capVal = DateUtils.parseNumber(draft.capacity)
                    val capInvalid = showCapacityError && (capVal == null || capVal < 1.0 || capVal > 300.0)
                    SourceEditor(
                        title = if (index == 0) tr("Główne źródło", "Primary source") else tr("Drugie źródło", "Secondary source"),
                        draft = draft,
                        expanded = openMenu == index,
                        onOpen = { openMenu = index },
                        onDismiss = { openMenu = -1 },
                        onKind = { kind ->
                            sources = sources.toMutableList().also { it[index] = draft.copy(kind = kind) }
                            openMenu = -1
                        },
                        onCapacity = { v -> sources = sources.toMutableList().also { it[index] = draft.copy(capacity = v) } },
                        capacityError = if (capInvalid) capRangeError else null,
                        onRemove = if (index > 0) {
                            { pendingRemoveSourceIndex = index }
                        } else null
                    )
                    if (index == sources.lastIndex && sources.size < 2) {
                        Spacer(Modifier.height(12.dp))
                        OutlineActionButton(tr("Dodaj drugie źródło", "Add second source")) {
                            val used = sources.map { it.kind }.toSet()
                            val next = FuelKind.selectableValues.firstOrNull { cand -> used.none { it.matchesCategory(cand) } } ?: FuelKind.ELECTRIC
                            sources = sources + SourceDraft(0L, next, "")
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }

                if (error != null) {
                    ErrorText(error!!)
                }
                Spacer(Modifier.height(24.dp))
                PrimaryButton(tr("Zapisz pojazd", "Save vehicle"), onClick = { save() })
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
                        Icon(painterResource(MotoIcons.Delete), contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(tr("Usuń pojazd (usuwa historię)", "Delete vehicle (deletes history)"))
                    }
                }
                Spacer(Modifier.height(36.dp))
            }
        }
    }

    if (showDeleteConfirm && existing != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(tr("Usunąć pojazd?", "Delete vehicle?")) },
            text = {
                Text(
                    tr(
                        "Usunięcie pojazdu ${existing.displayName} trwale skasuje także całą jego historię tankowań, wydatków i przypomnień.",
                        "Deleting ${existing.displayName} will permanently remove all its refuelings, expenses, and reminders."
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        vm.deleteVehicle(existing.id, onDone = onDone)
                    },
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

    if (showRemovePhotoConfirm) {
        AlertDialog(
            onDismissRequest = { showRemovePhotoConfirm = false },
            title = { Text(tr("Usunąć zdjęcie pojazdu?", "Remove vehicle photo?")) },
            text = {
                Text(
                    tr(
                        "Zdjęcie zniknie z karty pojazdu po zapisaniu zmian.",
                        "The photo will be removed from this vehicle after you save."
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        photoPath = null
                        showRemovePhotoConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(tr("Usuń", "Remove"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemovePhotoConfirm = false }) { Text(tr("Anuluj", "Cancel")) }
            }
        )
    }

    val removeSourceIndex = pendingRemoveSourceIndex
    if (removeSourceIndex != null && removeSourceIndex in sources.indices) {
        val srcLabel = sources[removeSourceIndex].kind.label(isEn)
        AlertDialog(
            onDismissRequest = { pendingRemoveSourceIndex = null },
            title = { Text(tr("Usunąć drugie źródło?", "Remove second source?")) },
            text = {
                Text(
                    tr(
                        "Źródło $srcLabel zostanie usunięte z pojazdu po zapisaniu zmian.",
                        "$srcLabel will be removed from this vehicle after you save."
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        sources = sources.toMutableList().also {
                            if (removeSourceIndex in it.indices) it.removeAt(removeSourceIndex)
                        }
                        pendingRemoveSourceIndex = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(tr("Usuń", "Remove"))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRemoveSourceIndex = null }) { Text(tr("Anuluj", "Cancel")) }
            }
        )
    }

    val cropUri = pendingCropUriString?.let(Uri::parse)
    if (cropUri != null) {
        VehiclePhotoCropDialog(
            sourceUri = cropUri,
            onDismiss = { pendingCropUriString = null },
            onCropped = { croppedPath ->
                photoPath = croppedPath
                pendingCropUriString = null
            }
        )
    }
}

@Composable
internal fun VehiclePhotoSection(
    photoPath: String?,
    onPick: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (photoPath == null) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painterResource(MotoIcons.DirectionsCar),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(tr("Brak zdjęcia pojazdu", "No vehicle photo"), style = MaterialTheme.typography.titleSmall)
                    Text(
                        tr("Wyświetlane jako miniatura 1:1 na ekranie startowym.", "Displayed as a 1:1 thumbnail on the home screen."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    FilledTonalButton(onClick = onPick) {
                        Text(tr("Dodaj zdjęcie", "Add photo"))
                    }
                }
            }
        } else {
            Column(Modifier.fillMaxWidth().padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AsyncImage(
                        model = File(photoPath),
                        contentDescription = tr("Podgląd zdjęcia pojazdu", "Vehicle photo preview"),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(84.dp)
                            .clip(MaterialTheme.shapes.medium)
                    )
                    Column(Modifier.weight(1f)) {
                        Text(tr("Podgląd miniatury 1:1", "1:1 thumbnail preview"), style = MaterialTheme.typography.titleSmall)
                        Text(
                            tr("Tak zdjęcie będzie wyglądać w kafelku pojazdu.", "This is how the photo will appear on the vehicle tile."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalButton(onClick = onPick, modifier = Modifier.weight(1f)) {
                        Text(tr("Zmień", "Change"))
                    }
                    TextButton(
                        onClick = onRemove,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text(tr("Usuń", "Remove"))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SourceEditor(
    title: String,
    draft: SourceDraft,
    expanded: Boolean,
    onOpen: () -> Unit,
    onDismiss: () -> Unit,
    onKind: (FuelKind) -> Unit,
    onCapacity: (String) -> Unit,
    capacityError: String? = null,
    onRemove: (() -> Unit)? = null
) {
    FormCard {
        val isEn = LocalAppLanguage.current == AppLanguage.EN
        SourceCardHeader(MotoIcons.DirectionsCar, title, tr("Źródło zasilania", "Power source"))
        Spacer(Modifier.height(16.dp))
        Box {
            FormPicker(tr("Rodzaj paliwa / energii", "Fuel / energy type"), draft.kind.label(isEn), onClick = onOpen)
            DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
                FuelKind.selectableValues.forEach { kind ->
                    DropdownMenuItem(text = { Text(kind.label(isEn)) }, onClick = { onKind(kind) })
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        FormTextField(
            value = draft.capacity,
            onValueChange = onCapacity,
            label = tr("Pojemność zbiornika", "Tank / battery capacity"),
            modifier = Modifier.fillMaxWidth(),
            placeholder = "0",
            keyboardType = KeyboardType.Decimal,
            suffix = draft.kind.unit,
            isError = capacityError != null,
            supportingText = capacityError ?: tr("Zakres 1–300 ", "Range 1–300 ") + draft.kind.unit
        )
        if (onRemove != null) {
            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick = onRemove,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Text(tr("Usuń źródło", "Remove source"))
            }
        }
    }
}
