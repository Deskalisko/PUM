package pl.kuras.motolog.ui.screen

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pl.kuras.motolog.common.DateUtils
import java.time.LocalDate
import kotlinx.coroutines.delay
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.domain.model.InspectionInfo
import pl.kuras.motolog.domain.model.LeasingInfo
import pl.kuras.motolog.domain.model.OtherInfo
import pl.kuras.motolog.domain.model.PolicyInfo
import pl.kuras.motolog.domain.model.Recurrence
import pl.kuras.motolog.domain.model.Reminder
import pl.kuras.motolog.domain.model.ServiceCategory
import pl.kuras.motolog.domain.model.ServiceInfo
import pl.kuras.motolog.notifications.Notifications
import pl.kuras.motolog.ui.AppViewModel
import pl.kuras.motolog.ui.components.ErrorText
import pl.kuras.motolog.ui.components.FormCard
import pl.kuras.motolog.ui.components.FormDateField
import pl.kuras.motolog.ui.components.FormPicker
import pl.kuras.motolog.ui.components.FormSwitchRow
import pl.kuras.motolog.ui.components.FormTextField
import pl.kuras.motolog.ui.components.OutlineActionButton
import pl.kuras.motolog.ui.components.PrimaryButton
import pl.kuras.motolog.ui.components.SectionTitle
import pl.kuras.motolog.ui.components.SheetHeader
import pl.kuras.motolog.ui.icons.MotoIcons
import pl.kuras.motolog.ui.components.SheetSurface
import pl.kuras.motolog.ui.components.TimePickerModal

private data class ReminderDraft(val name: String, val date: Long, val time: String)

private fun defaultReminderName(category: ExpenseCategory): String = when (category) {
    ExpenseCategory.INSURANCE -> "Polisa – 7 dni przed końcem"
    ExpenseCategory.INSPECTION -> "Przegląd – 7 dni przed terminem"
    ExpenseCategory.SERVICE -> "Serwis – 7 dni przed terminem"
    ExpenseCategory.LEASING -> "Rata – 7 dni przed terminem"
    ExpenseCategory.OTHER -> "Wydatek – 7 dni przed terminem"
}

private fun defaultEndDate(startEpochDay: Long): Long =
    LocalDate.ofEpochDay(startEpochDay).plusYears(1).minusDays(1).toEpochDay()

private fun defaultName(category: ExpenseCategory): String = when (category) {
    ExpenseCategory.INSURANCE -> "Polisa"
    ExpenseCategory.INSPECTION -> "Badanie techniczne"
    ExpenseCategory.SERVICE -> "Serwis"
    ExpenseCategory.LEASING -> "Rata leasingowa"
    ExpenseCategory.OTHER -> "Wydatek"
}

private fun shortTitle(category: ExpenseCategory): String = when (category) {
    ExpenseCategory.INSURANCE -> "Polisa"
    ExpenseCategory.INSPECTION -> "Przegląd"
    ExpenseCategory.SERVICE -> "Serwis"
    ExpenseCategory.LEASING -> "Leasing / rata"
    ExpenseCategory.OTHER -> "Inny"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseFormScreen(
    vm: AppViewModel,
    initialCategory: ExpenseCategory,
    entryId: Long?,
    onDone: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val notificationsEnabled by vm.notificationsEnabled.collectAsStateWithLifecycle()
    val notificationPermissionAsked by vm.notificationPermissionAsked.collectAsStateWithLifecycle()
    var showNotificationRationale by remember { mutableStateOf(false) }
    val vehicle by vm.activeVehicle.collectAsStateWithLifecycle()
    val entries by vm.entries.collectAsStateWithLifecycle()
    val existing = remember(entryId, entries) { entries.firstOrNull { it.id == entryId } }
    val detail = existing?.expense

    var category by remember(existing) { mutableStateOf(existing?.expense?.category ?: initialCategory) }
    var showCategorySheet by remember { mutableStateOf(false) }
    var showReminderForm by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var editingReminderIndex by remember { mutableStateOf(-1) }
    val scrollState = rememberScrollState()

    LaunchedEffect(showReminderForm, editingReminderIndex) {
        if (showReminderForm) {
            delay(120)
            scrollState.animateScrollTo(scrollState.maxValue)
            delay(80)
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }
    var date by remember(existing) { mutableStateOf(existing?.date ?: DateUtils.todayEpochDay()) }
    var costText by remember(existing) { mutableStateOf(existing?.cost?.let { DateUtils.formatMoneyInput(it) } ?: "") }
    var odometerText by remember(existing) { mutableStateOf(existing?.odometer?.toString() ?: "") }
    var nameText by remember(existing) { mutableStateOf(detail?.name ?: defaultName(category)) }
    var noteText by remember(existing) { mutableStateOf(existing?.note ?: "") }

    var insurer by remember(existing) { mutableStateOf(detail?.policy?.insurer ?: "") }
    var policyNumber by remember(existing) { mutableStateOf(detail?.policy?.policyNumber ?: "") }
    var validUntil by remember(existing) { mutableStateOf(detail?.policy?.validUntil?.takeIf { it > 0 } ?: defaultEndDate(date)) }
    var defaultReminderActive by remember(existing) { mutableStateOf(true) }

    var station by remember(existing) { mutableStateOf(detail?.inspection?.station ?: "") }
    var inspectionNext by remember(existing) { mutableStateOf(detail?.inspection?.nextDate?.takeIf { it > 0 } ?: defaultEndDate(date)) }

    var serviceCategory by remember(existing) { mutableStateOf(detail?.service?.serviceCategory ?: ServiceCategory.OIL_FILTERS) }
    var workshop by remember(existing) { mutableStateOf(detail?.service?.workshop ?: "") }
    var partsCostText by remember(existing) { mutableStateOf(detail?.service?.partsCost?.let { DateUtils.formatMoneyInput(it) } ?: "") }
    var laborCostText by remember(existing) { mutableStateOf(detail?.service?.laborCost?.let { DateUtils.formatMoneyInput(it) } ?: "") }
    var serviceNext by remember(existing) { mutableStateOf(detail?.service?.nextDate ?: 0L) }
    var serviceNextOdometerText by remember(existing) { mutableStateOf(detail?.service?.nextOdometer?.toString() ?: "") }

    var installmentNoText by remember(existing) { mutableStateOf(detail?.leasing?.installmentNo?.toString() ?: "") }
    var installmentsTotalText by remember(existing) { mutableStateOf(detail?.leasing?.installmentsTotal?.toString() ?: "") }
    var leasingNext by remember(existing) { mutableStateOf(detail?.leasing?.nextDate ?: 0L) }
    var recurrence by remember(existing) { mutableStateOf(detail?.leasing?.recurrence ?: detail?.other?.recurrence ?: Recurrence.MONTHLY) }
    var otherNext by remember(existing) { mutableStateOf(detail?.other?.nextDate ?: 0L) }

    var showServiceMenu by remember { mutableStateOf(false) }
    var showRecurrenceMenu by remember { mutableStateOf(false) }

    var reminders by remember(existing) {
        mutableStateOf<List<ReminderDraft>>(
            existing?.reminders?.map { ReminderDraft(it.name, it.date, it.time) } ?: emptyList()
        )
    }
    var reminderName by remember { mutableStateOf("") }
    var reminderDate by remember { mutableStateOf(DateUtils.todayEpochDay()) }
    var reminderTime by remember { mutableStateOf("09:00") }
    var error by remember { mutableStateOf<String?>(null) }

    if (vehicle == null) {
        Text("Brak pojazdu.")
        return
    }

    fun performSave() {
        val cost = DateUtils.parseMoneyToGrosze(costText) ?: return
        val policy = if (category == ExpenseCategory.INSURANCE) PolicyInfo(
            insurer.ifBlank { null }, policyNumber.ifBlank { null }, validUntil.takeIf { it > 0 }, false
        ) else null
        val inspection = if (category == ExpenseCategory.INSPECTION) InspectionInfo(
            station.ifBlank { null }, inspectionNext.takeIf { it > 0 }
        ) else null
        val service = if (category == ExpenseCategory.SERVICE) ServiceInfo(
            serviceCategory,
            workshop.ifBlank { null },
            DateUtils.parseMoneyToGrosze(partsCostText),
            DateUtils.parseMoneyToGrosze(laborCostText),
            serviceNext.takeIf { it > 0 },
            DateUtils.parseLong(serviceNextOdometerText)
        ) else null
        val leasing = if (category == ExpenseCategory.LEASING) LeasingInfo(
            installmentNoText.toIntOrNull(),
            installmentsTotalText.toIntOrNull(),
            leasingNext.takeIf { it > 0 },
            recurrence
        ) else null
        val other = if (category == ExpenseCategory.OTHER) OtherInfo(
            otherNext.takeIf { it > 0 }, recurrence
        ) else null

        val extraReminders = mutableListOf<ReminderDraft>()
        val nextDateForReminder = when (category) {
            ExpenseCategory.INSURANCE -> validUntil
            ExpenseCategory.INSPECTION -> inspectionNext
            ExpenseCategory.SERVICE -> serviceNext
            ExpenseCategory.LEASING -> leasingNext
            ExpenseCategory.OTHER -> otherNext
        }
        if (defaultReminderActive && nextDateForReminder > 0) {
            extraReminders.add(ReminderDraft(defaultReminderName(category), nextDateForReminder - 7, "09:00"))
        }

        vm.saveExpense(
            entryId = existing?.id,
            vehicleId = existing?.vehicleId ?: vehicle!!.id,
            date = date,
            odometer = DateUtils.parseLong(odometerText),
            cost = cost,
            note = noteText.ifBlank { null },
            category = category,
            name = nameText,
            policy = policy,
            inspection = inspection,
            service = service,
            leasing = leasing,
            other = other,
            reminders = (reminders + extraReminders).map { Reminder(0L, 0L, it.name, it.date, it.time) },
            onDone = onDone
        )
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        vm.markNotificationPermissionAsked()
        performSave()
    }

    fun save() {
        val cost = DateUtils.parseMoneyToGrosze(costText)
        if (cost == null || cost <= 0) {
            error = "Podaj koszt wydatku."
            return
        }
        val nextDateForReminder = when (category) {
            ExpenseCategory.INSURANCE -> validUntil
            ExpenseCategory.INSPECTION -> inspectionNext
            ExpenseCategory.SERVICE -> serviceNext
            ExpenseCategory.LEASING -> leasingNext
            ExpenseCategory.OTHER -> otherNext
        }
        val hasAnyReminder = reminders.isNotEmpty() || (defaultReminderActive && nextDateForReminder > 0)
        if (hasAnyReminder &&
            notificationsEnabled &&
            !notificationPermissionAsked &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !Notifications.hasPermission(context)
        ) {
            showNotificationRationale = true
            return
        }
        performSave()
    }

    SheetSurface {
        Column(Modifier.fillMaxSize().imePadding()) {
            SheetHeader(if (entryId == null) shortTitle(category) else "Edycja: " + shortTitle(category), onClose = onBack)
            Column(Modifier.weight(1f).verticalScroll(scrollState).animateContentSize().padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(18.dp))
                ChangeCategoryButton { showCategorySheet = true }
                Spacer(Modifier.height(16.dp))
                FormTextField(nameText, { nameText = it }, "Nazwa", Modifier.fillMaxWidth(), placeholder = defaultName(category))
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FormTextField(
                        costText, { costText = it }, "Kwota", Modifier.weight(1f),
                        placeholder = "0,00", keyboardType = KeyboardType.Decimal, suffix = "zł"
                    )
                    FormDateField("Data", date, onDate = { newDate ->
                        val previousDefault = defaultEndDate(date)
                        date = newDate
                        if (validUntil == previousDefault) validUntil = defaultEndDate(newDate)
                        if (inspectionNext == previousDefault) inspectionNext = defaultEndDate(newDate)
                    }, modifier = Modifier.weight(1f))
                }

                Spacer(Modifier.height(22.dp))
                FormCard {
                    when (category) {
                        ExpenseCategory.INSURANCE -> {
                            FormTextField(insurer, { insurer = it }, "Ubezpieczyciel", Modifier.fillMaxWidth(), placeholder = "np. Ubezpieczyciel")
                            Spacer(Modifier.height(14.dp))
                            FormTextField(policyNumber, { policyNumber = it }, "Numer polisy", Modifier.fillMaxWidth())
                            Spacer(Modifier.height(14.dp))
                            FormDateField("Data ważności", validUntil.takeIf { it > 0 }, onDate = { validUntil = it })
                        }
                        ExpenseCategory.INSPECTION -> {
                            FormTextField(station, { station = it }, "Stacja kontroli", Modifier.fillMaxWidth())
                            Spacer(Modifier.height(14.dp))
                            FormDateField("Termin następnego badania", inspectionNext.takeIf { it > 0 }, onDate = { inspectionNext = it })
                        }
                        ExpenseCategory.SERVICE -> {
                            Box {
                                FormPicker("Kategoria serwisu", serviceCategory.label, onClick = { showServiceMenu = true })
                                DropdownMenu(expanded = showServiceMenu, onDismissRequest = { showServiceMenu = false }) {
                                    ServiceCategory.values().forEach { sc ->
                                        DropdownMenuItem(text = { Text(sc.label) }, onClick = { serviceCategory = sc; showServiceMenu = false })
                                    }
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            FormTextField(workshop, { workshop = it }, "Warsztat", Modifier.fillMaxWidth())
                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                FormTextField(partsCostText, { partsCostText = it }, "Koszt części", Modifier.weight(1f), placeholder = "0,00", keyboardType = KeyboardType.Decimal, suffix = "zł")
                                FormTextField(laborCostText, { laborCostText = it }, "Robocizna", Modifier.weight(1f), placeholder = "0,00", keyboardType = KeyboardType.Decimal, suffix = "zł")
                            }
                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                FormDateField("Data następnego serwisu", serviceNext.takeIf { it > 0 }, onDate = { serviceNext = it }, modifier = Modifier.weight(1f))
                                FormTextField(
                                    serviceNextOdometerText, { serviceNextOdometerText = it }, "Przebieg następnego",
                                    Modifier.weight(1f), placeholder = "0", keyboardType = KeyboardType.Number, suffix = "km"
                                )
                            }
                        }
                        ExpenseCategory.LEASING -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                FormTextField(installmentNoText, { installmentNoText = it }, "Nr raty", Modifier.weight(1f), placeholder = "1", keyboardType = KeyboardType.Number)
                                FormTextField(installmentsTotalText, { installmentsTotalText = it }, "Liczba rat", Modifier.weight(1f), placeholder = "36", keyboardType = KeyboardType.Number)
                            }
                            Spacer(Modifier.height(14.dp))
                            FormDateField("Następny termin", leasingNext.takeIf { it > 0 }, onDate = { leasingNext = it })
                            Spacer(Modifier.height(14.dp))
                            Box {
                                FormPicker("Powtarzaj", recurrence.label, onClick = { showRecurrenceMenu = true })
                                DropdownMenu(expanded = showRecurrenceMenu, onDismissRequest = { showRecurrenceMenu = false }) {
                                    Recurrence.values().forEach { r ->
                                        DropdownMenuItem(text = { Text(r.label) }, onClick = { recurrence = r; showRecurrenceMenu = false })
                                    }
                                }
                            }
                        }
                        ExpenseCategory.OTHER -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                FormDateField("Kolejny termin", otherNext.takeIf { it > 0 }, onDate = { otherNext = it }, modifier = Modifier.weight(1f))
                                Box(Modifier.weight(1f)) {
                                    FormPicker("Powtarzaj", recurrence.label, onClick = { showRecurrenceMenu = true })
                                    DropdownMenu(expanded = showRecurrenceMenu, onDismissRequest = { showRecurrenceMenu = false }) {
                                        Recurrence.values().forEach { r ->
                                            DropdownMenuItem(text = { Text(r.label) }, onClick = { recurrence = r; showRecurrenceMenu = false })
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                FormTextField(
                    odometerText, { odometerText = it }, "Przebieg · opcjonalnie", Modifier.fillMaxWidth(),
                    placeholder = "0", keyboardType = KeyboardType.Number, suffix = "km"
                )

                Spacer(Modifier.height(22.dp))
                val nextDateForReminder = when (category) {
                    ExpenseCategory.INSURANCE -> validUntil
                    ExpenseCategory.INSPECTION -> inspectionNext
                    ExpenseCategory.SERVICE -> serviceNext
                    ExpenseCategory.LEASING -> leasingNext
                    ExpenseCategory.OTHER -> otherNext
                }
                val defaultReminder = if (defaultReminderActive && nextDateForReminder > 0) {
                    ReminderDraft(defaultReminderName(category), nextDateForReminder - 7, "09:00")
                } else null
                val allReminders = reminders + listOfNotNull(defaultReminder)
                SectionTitle("Przypomnienia", allReminders.size.toString() + " aktywne")
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val hasDefaultReminder = defaultReminder != null
                    listOf(7 to "7 dni", 1 to "1 dzień", 0 to "W dniu").forEach { preset ->
                        val presetName = "Przypomnienie " + preset.second
                        val hasPreset = reminders.any { it.name == presetName }
                        val selected = hasPreset || (preset.first == 7 && hasDefaultReminder)
                        FilterChip(
                            selected = selected,
                            onClick = {
                                reminders = when {
                                    hasPreset -> reminders.filterNot { it.name == presetName }
                                    preset.first == 7 && hasDefaultReminder -> {
                                        defaultReminderActive = false
                                        reminders
                                    }
                                    else -> reminders + ReminderDraft(presetName, date - preset.first, "09:00")
                                }
                            },
                            label = { Text(preset.second + " · 09:00") },
                            leadingIcon = if (selected) {
                                {
                                    Icon(
                                        painterResource(MotoIcons.Check),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            shape = CircleShape,
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                labelColor = MaterialTheme.colorScheme.onSurface,
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                    AssistChip(
                        onClick = {
                            if (showReminderForm) {
                                showReminderForm = false
                                editingReminderIndex = -1
                            } else {
                                editingReminderIndex = -1
                                reminderName = ""
                                reminderDate = DateUtils.todayEpochDay()
                                reminderTime = "09:00"
                                showReminderForm = true
                            }
                        },
                        label = { Text(if (showReminderForm) "Anuluj" else "Dodaj własny termin") },
                        leadingIcon = {
                            Icon(
                                painterResource(MotoIcons.Add),
                                contentDescription = null,
                                modifier = Modifier.size(AssistChipDefaults.IconSize)
                            )
                        },
                        shape = CircleShape,
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            labelColor = MaterialTheme.colorScheme.onSurface,
                            leadingIconContentColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
                Spacer(Modifier.height(10.dp))
                allReminders.forEach { reminder ->
                    val isDefaultReminder = defaultReminder != null && reminder.name == defaultReminder.name
                    val editIndex = reminders.indexOf(reminder)
                    FormCard(
                        onClick = if (isDefaultReminder || editIndex < 0) null else {
                            {
                                editingReminderIndex = editIndex
                                reminderName = reminder.name
                                reminderDate = reminder.date
                                reminderTime = reminder.time
                                showReminderForm = true
                            }
                        }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(reminder.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    DateUtils.formatDate(reminder.date) + " · " + reminder.time,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (!isDefaultReminder) {
                                    Text(
                                        "Dotknij, aby edytować",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    if (isDefaultReminder) {
                                        defaultReminderActive = false
                                    } else if (editIndex >= 0) {
                                        reminders = reminders.toMutableList().also { it.removeAt(editIndex) }
                                        if (editingReminderIndex == editIndex) {
                                            editingReminderIndex = -1
                                            showReminderForm = false
                                        } else if (editingReminderIndex > editIndex) {
                                            editingReminderIndex -= 1
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                                ),
                                shape = MaterialTheme.shapes.small,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Icon(painterResource(MotoIcons.Delete), contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Usuń", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
                if (showReminderForm) {
                    Spacer(Modifier.height(10.dp))
                    FormCard {
                        Text(
                            if (editingReminderIndex >= 0) "Edytuj przypomnienie" else "Nowe przypomnienie",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(12.dp))
                        FormTextField(reminderName, { reminderName = it }, "Nazwa przypomnienia", Modifier.fillMaxWidth())
                        Spacer(Modifier.height(14.dp))
                        FormDateField("Data przypomnienia", reminderDate, onDate = { reminderDate = it })
                        Spacer(Modifier.height(14.dp))
                        FormPicker("Godzina", reminderTime, onClick = { showTimePicker = true })
                        Spacer(Modifier.height(12.dp))
                        OutlineActionButton(
                            if (editingReminderIndex >= 0) "Zapisz przypomnienie" else "Dodaj przypomnienie"
                        ) {
                            if (reminderName.contains('~') || reminderName.contains('|')) {
                                error = "Nazwa przypomnienia nie może zawierać znaków ~ ani | (używane w eksporcie CSV)."
                            } else if (reminderName.isBlank()) {
                                error = "Podaj nazwę przypomnienia."
                            } else {
                                val draft = ReminderDraft(reminderName, reminderDate, reminderTime)
                                reminders = if (editingReminderIndex in reminders.indices) {
                                    reminders.toMutableList().also { it[editingReminderIndex] = draft }
                                } else {
                                    reminders + draft
                                }
                                editingReminderIndex = -1
                                reminderName = ""
                                showReminderForm = false
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                FormTextField(noteText, { noteText = it }, "Notatka · opcjonalnie", Modifier.fillMaxWidth(), singleLine = false)

                if (error != null) {
                    ErrorText(error!!)
                }
                Spacer(Modifier.height(24.dp))
                PrimaryButton(if (entryId == null) "Dodaj wydatek" else "Zapisz zmiany", onClick = { save() })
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
                        Text("Usuń wydatek")
                    }
                }
                Spacer(Modifier.height(36.dp))
            }
        }
    }

    if (showCategorySheet) {
        androidx.compose.material3.ModalBottomSheet(
            onDismissRequest = { showCategorySheet = false },
            sheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            ExpenseCategorySheet(
                onDismiss = { showCategorySheet = false },
                onSelect = { newCategory ->
                    val previousDefault = defaultName(category)
                    category = newCategory
                    if (nameText.isBlank() || nameText == previousDefault) nameText = defaultName(newCategory)
                    showCategorySheet = false
                }
            )
        }
    }

    if (showDeleteConfirm && existing != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Usunąć wydatek?") },
            text = { Text("Tej operacji nie można cofnąć. Wydatek i jego przypomnienia zostaną usunięte.") },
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

    if (showTimePicker) {
        TimePickerModal(
            initial = reminderTime,
            onDismiss = { showTimePicker = false },
            onConfirm = { reminderTime = it; showTimePicker = false }
        )
    }

    if (showNotificationRationale) {
        AlertDialog(
            onDismissRequest = {
                showNotificationRationale = false
                vm.markNotificationPermissionAsked()
                performSave()
            },
            title = { Text("Powiadomienia o terminach") },
            text = {
                Text("Aby wyświetlać lokalne przypomnienia o zbliżającym się terminie, MotoLog potrzebuje zgody na powiadomienia.")
            },
            confirmButton = {
                TextButton(onClick = {
                    showNotificationRationale = false
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        performSave()
                    }
                }) { Text("Zezwól") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showNotificationRationale = false
                    vm.markNotificationPermissionAsked()
                    performSave()
                }) { Text("Nie teraz") }
            }
        )
    }
}
