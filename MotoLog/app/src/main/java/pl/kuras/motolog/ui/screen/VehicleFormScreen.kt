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
import androidx.compose.material3.Button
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
import pl.kuras.motolog.ui.icons.MotoIcons
import java.io.File

private data class SourceDraft(val id: Long, val kind: FuelKind, val capacity: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleFormScreen(vm: AppViewModel, vehicleId: Long?, onDone: () -> Unit, onBack: () -> Unit) {
    val vehicles by vm.vehicles.collectAsStateWithLifecycle()
    val existing = remember(vehicleId, vehicles) { vehicles.firstOrNull { it.id == vehicleId } }
    val context = LocalContext.current

    var make by remember(existing) { mutableStateOf(existing?.make ?: "") }
    var model by remember(existing) { mutableStateOf(existing?.model ?: "") }
    var plate by remember(existing) { mutableStateOf(existing?.plate ?: "") }
    var yearText by remember(existing) { mutableStateOf(existing?.year?.toString() ?: "") }
    var odometerText by remember(existing) { mutableStateOf(existing?.initialOdometer?.toString() ?: "") }
    var photoPath by remember(existing) { mutableStateOf(existing?.photoPath) }
    var pendingCropUri by remember { mutableStateOf<Uri?>(null) }
    var sources by remember(existing) {
        mutableStateOf(
            existing?.sources?.map { SourceDraft(it.id, it.kind, it.capacity.toString()) }
                ?: listOf(SourceDraft(0L, FuelKind.PETROL_95, ""))
        )
    }
    var openMenu by remember { mutableStateOf(-1) }
    var error by remember { mutableStateOf<String?>(null) }
    var odometerError by remember { mutableStateOf<String?>(null) }
    var showCapacityError by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            pendingCropUri = uri
        }
    }

    fun save() {
        val year = yearText.toIntOrNull() ?: 0
        val odometer = DateUtils.parseLong(odometerText)
        val parsedSources = sources.map { it.kind to DateUtils.parseNumber(it.capacity) }
        val capacityInvalid = parsedSources.any { (_, cap) -> cap == null || cap < 1.0 || cap > 300.0 }
        odometerError = if (existing != null) null else when {
            odometerText.isBlank() -> "Podaj przebieg w kilometrach."
            odometer == null -> "Przebieg musi być liczbą."
            odometer < 0L -> "Przebieg nie może być ujemny."
            else -> null
        }
        showCapacityError = capacityInvalid
        val sourceErrors = Validation.powerSources(parsedSources)
            .filterNot { it.startsWith("Pojemność") }
        val firstCap = parsedSources.firstOrNull()?.second ?: 0.0
        val otherErrors = Validation.vehicle(make, model, plate, year, firstCap)
            .filterNot { it.startsWith("Pojemność") } + sourceErrors
        error = otherErrors.takeIf { it.isNotEmpty() }?.joinToString(" ")
        if (otherErrors.isNotEmpty() || odometerError != null || capacityInvalid) {
            return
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
            SheetHeader(if (vehicleId == null) "Dodaj pojazd" else "Edytuj pojazd", onClose = onBack)
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(18.dp))
                FieldLabel("Zdjęcie pojazdu · opcjonalnie")
                VehiclePhotoSection(
                    photoPath = photoPath,
                    onPick = {
                        try {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        } catch (_: ActivityNotFoundException) {
                            vm.showMessage("Brak aplikacji galerii na urządzeniu.")
                        }
                    },
                    onRemove = {
                        photoPath = null
                    }
                )
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FormTextField(make, { make = it }, "Marka", Modifier.weight(1f), placeholder = "np. Marka")
                    FormTextField(model, { model = it }, "Model", Modifier.weight(1f), placeholder = "np. Model")
                }
                Spacer(Modifier.height(16.dp))
                FormTextField(plate, { plate = it }, "Numer rejestracyjny", Modifier.fillMaxWidth(), placeholder = "np. RZ 12345")
                Spacer(Modifier.height(16.dp))
                FormTextField(yearText, { yearText = it }, "Rocznik", Modifier.fillMaxWidth(), placeholder = "np. 2020", keyboardType = KeyboardType.Number)

                Spacer(Modifier.height(22.dp))
                SectionTitle("Źródła zasilania", sources.size.toString() + "/2")
                Spacer(Modifier.height(12.dp))
                sources.forEachIndexed { index, draft ->
                    val capVal = DateUtils.parseNumber(draft.capacity)
                    val capInvalid = showCapacityError && (capVal == null || capVal < 1.0 || capVal > 300.0)
                    SourceEditor(
                        title = if (index == 0) "Główne źródło" else "Drugie źródło",
                        draft = draft,
                        expanded = openMenu == index,
                        onOpen = { openMenu = index },
                        onDismiss = { openMenu = -1 },
                        onKind = { kind ->
                            sources = sources.toMutableList().also { it[index] = draft.copy(kind = kind) }
                            openMenu = -1
                        },
                        onCapacity = { v -> sources = sources.toMutableList().also { it[index] = draft.copy(capacity = v) } },
                        capacityError = if (capInvalid) "Pojemność musi być w zakresie 1–300." else null,
                        onRemove = if (index > 0) {
                            { sources = sources.toMutableList().also { it.removeAt(index) } }
                        } else null
                    )
                    if (index == sources.lastIndex && sources.size < 2) {
                        Spacer(Modifier.height(12.dp))
                        OutlineActionButton("Dodaj drugie źródło") {
                            val used = sources.map { it.kind }.toSet()
                            val next = FuelKind.values().firstOrNull { it !in used } ?: FuelKind.ELECTRIC
                            sources = sources + SourceDraft(0L, next, "")
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }

                if (existing == null) {
                    Spacer(Modifier.height(10.dp))
                    SectionTitle("Aktualny przebieg")
                    Spacer(Modifier.height(12.dp))
                    FormTextField(
                        value = odometerText,
                        onValueChange = { odometerText = it },
                        label = "Przebieg",
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = "np. 150000",
                        keyboardType = KeyboardType.Number,
                        suffix = "km",
                        isError = odometerError != null,
                        supportingText = odometerError
                    )
                }

                if (error != null) {
                    ErrorText(error!!)
                }
                Spacer(Modifier.height(24.dp))
                PrimaryButton("Zapisz pojazd", onClick = { save() })
                if (existing != null) {
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = { vm.deleteVehicle(existing.id, onDone = onDone) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(painterResource(MotoIcons.Delete), contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Usuń pojazd (usuwa historię)")
                    }
                }
                Spacer(Modifier.height(36.dp))
            }
        }
    }

    val cropUri = pendingCropUri
    if (cropUri != null) {
        VehiclePhotoCropDialog(
            sourceUri = cropUri,
            onDismiss = { pendingCropUri = null },
            onCropped = { croppedPath ->
                photoPath = croppedPath
                pendingCropUri = null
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
                    Text("Brak zdjęcia pojazdu", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Wyświetlane jako miniatura 1:1 na ekranie startowym.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    FilledTonalButton(onClick = onPick) {
                        Text("Dodaj zdjęcie")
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
                        contentDescription = "Podgląd zdjęcia pojazdu",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(84.dp)
                            .clip(MaterialTheme.shapes.medium)
                    )
                    Column(Modifier.weight(1f)) {
                        Text("Podgląd miniatury 1:1", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Tak zdjęcie będzie wyglądać w kafelku pojazdu.",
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
                        Text("Zmień")
                    }
                    TextButton(
                        onClick = onRemove,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Usuń")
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
        SourceCardHeader(MotoIcons.DirectionsCar, title, "Źródło zasilania")
        Spacer(Modifier.height(16.dp))
        Box {
            FormPicker("Rodzaj paliwa / energii", draft.kind.label, onClick = onOpen)
            DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
                FuelKind.values().forEach { kind ->
                    DropdownMenuItem(text = { Text(kind.label) }, onClick = { onKind(kind) })
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        FormTextField(
            value = draft.capacity,
            onValueChange = onCapacity,
            label = "Pojemność zbiornika",
            modifier = Modifier.fillMaxWidth(),
            placeholder = "0",
            keyboardType = KeyboardType.Decimal,
            suffix = draft.kind.unit,
            isError = capacityError != null,
            supportingText = capacityError ?: "Zakres 1–300 " + draft.kind.unit
        )
        if (onRemove != null) {
            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick = onRemove,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Usuń źródło")
            }
        }
    }
}
