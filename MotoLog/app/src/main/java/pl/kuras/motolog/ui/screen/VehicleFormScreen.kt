package pl.kuras.motolog.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
import java.io.File
import java.util.UUID

private data class SourceDraft(val id: Long, val kind: FuelKind, val capacity: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleFormScreen(vm: AppViewModel, vehicleId: Long?, onDone: () -> Unit, onBack: () -> Unit) {
    val vehicles by vm.vehicles.collectAsStateWithLifecycle()
    val existing = remember(vehicleId, vehicles) { vehicles.firstOrNull { it.id == vehicleId } }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var make by remember(existing) { mutableStateOf(existing?.make ?: "") }
    var model by remember(existing) { mutableStateOf(existing?.model ?: "") }
    var plate by remember(existing) { mutableStateOf(existing?.plate ?: "") }
    var yearText by remember(existing) { mutableStateOf(existing?.year?.toString() ?: "") }
    var odometerText by remember(existing) { mutableStateOf(existing?.initialOdometer?.toString() ?: "") }
    var photoPath by remember(existing) { mutableStateOf(existing?.photoPath) }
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
            scope.launch {
                val target = withContext(Dispatchers.IO) {
                    val dir = File(context.filesDir, "vehicles").apply { mkdirs() }
                    val file = File(dir, UUID.randomUUID().toString() + ".jpg")
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        file.outputStream().use { output -> input.copyTo(output) }
                    }
                    file.absolutePath
                }
                photoPath = target
            }
        }
    }

    fun save() {
        val year = yearText.toIntOrNull() ?: 0
        val odometer = DateUtils.parseLong(odometerText)
        val capacity = sources.firstOrNull()?.capacity?.toDoubleOrNull() ?: 0.0
        val capacityInvalid = capacity < 1.0 || capacity > 300.0
        odometerError = if (existing != null) null else when {
            odometerText.isBlank() -> "Podaj przebieg w kilometrach."
            odometer == null -> "Przebieg musi być liczbą."
            odometer < 0L -> "Przebieg nie może być ujemny."
            else -> null
        }
        showCapacityError = capacityInvalid
        val otherErrors = Validation.vehicle(make, model, plate, year, capacity)
            .filterNot { it.startsWith("Pojemność") }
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
                            capacity = draft.capacity.toDoubleOrNull() ?: 0.0,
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
                OutlineActionButton(
                    text = if (photoPath == null) "Dodaj zdjęcie pojazdu" else "Zmień zdjęcie",
                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                )
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FormTextField(make, { make = it }, "Marka", Modifier.weight(1f), placeholder = "np. Toyota")
                    FormTextField(model, { model = it }, "Model", Modifier.weight(1f), placeholder = "np. Corolla")
                }
                Spacer(Modifier.height(16.dp))
                FormTextField(plate, { plate = it }, "Numer rejestracyjny", Modifier.fillMaxWidth(), placeholder = "np. RZ 12345")
                Spacer(Modifier.height(16.dp))
                FormTextField(yearText, { yearText = it }, "Rocznik", Modifier.fillMaxWidth(), placeholder = "np. 2020", keyboardType = KeyboardType.Number)

                Spacer(Modifier.height(22.dp))
                SectionTitle("Źródła zasilania", sources.size.toString() + "/2")
                Spacer(Modifier.height(12.dp))
                sources.forEachIndexed { index, draft ->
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
                        capacityError = if (showCapacityError) "Pojemność musi być w zakresie 1–300." else null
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
                        Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Usuń pojazd (usuwa historię)")
                    }
                }
                Spacer(Modifier.height(36.dp))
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
    capacityError: String? = null
) {
    FormCard {
        SourceCardHeader(Icons.Filled.DirectionsCar, title, "Źródło zasilania")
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
    }
}
