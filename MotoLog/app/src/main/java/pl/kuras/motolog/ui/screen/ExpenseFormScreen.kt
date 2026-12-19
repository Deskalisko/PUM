package pl.kuras.motolog.ui.screen

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import pl.kuras.motolog.domain.model.RecurrenceUnit
import pl.kuras.motolog.domain.model.Reminder
import pl.kuras.motolog.domain.model.ServiceCategory
import pl.kuras.motolog.domain.model.ServiceInfo
import pl.kuras.motolog.notifications.Notifications
import pl.kuras.motolog.ui.AppViewModel
import pl.kuras.motolog.ui.components.ErrorText
import pl.kuras.motolog.ui.components.FormCard
import pl.kuras.motolog.ui.components.FormDateField
import pl.kuras.motolog.ui.components.FormPicker
import pl.kuras.motolog.ui.components.FormTextField
import pl.kuras.motolog.ui.components.OutlineActionButton
import pl.kuras.motolog.ui.components.PrimaryButton
import pl.kuras.motolog.ui.components.SectionTitle
import pl.kuras.motolog.ui.components.SheetHeader
import pl.kuras.motolog.ui.icons.MotoIcons
import pl.kuras.motolog.ui.components.SheetSurface
import pl.kuras.motolog.ui.components.TimePickerModal
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.LocalAppLanguage
import pl.kuras.motolog.ui.i18n.tr

private data class ReminderDraft(val name: String, val date: Long, val time: String)

private fun defaultReminderName(category: ExpenseCategory, leadDays: Int, english: Boolean): String {
    val whenPl = when {
        leadDays <= 0 -> "w dniu terminu"
        leadDays == 1 -> "1 dzień przed terminem"
        else -> "$leadDays dni przed terminem"
    }
    val whenEn = when {
        leadDays <= 0 -> "on due date"
        leadDays == 1 -> "1 day before due"
        else -> "$leadDays days before due"
    }
    return if (english) {
        when (category) {
            ExpenseCategory.INSURANCE -> "Policy – $whenEn"
            ExpenseCategory.INSPECTION -> "Inspection – $whenEn"
            ExpenseCategory.SERVICE -> "Service – $whenEn"
            ExpenseCategory.LEASING -> "Installment – $whenEn"
            ExpenseCategory.OTHER -> "Expense – $whenEn"
        }
    } else {
        when (category) {
            ExpenseCategory.INSURANCE -> "Polisa – $whenPl"
            ExpenseCategory.INSPECTION -> "Przegląd – $whenPl"
            ExpenseCategory.SERVICE -> "Serwis – $whenPl"
            ExpenseCategory.LEASING -> "Rata – $whenPl"
            ExpenseCategory.OTHER -> "Wydatek – $whenPl"
        }
    }
}

private fun defaultEndDate(startEpochDay: Long): Long =
    LocalDate.ofEpochDay(startEpochDay).plusYears(1).minusDays(1).toEpochDay()

private fun defaultName(category: ExpenseCategory, english: Boolean): String = if (english) {
    when (category) {
        ExpenseCategory.INSURANCE -> "Insurance policy"
        ExpenseCategory.INSPECTION -> "Technical inspection"
        ExpenseCategory.SERVICE -> "Service"
        ExpenseCategory.LEASING -> "Leasing installment"
        ExpenseCategory.OTHER -> "Expense"
    }
} else {
    when (category) {
        ExpenseCategory.INSURANCE -> "Polisa"
        ExpenseCategory.INSPECTION -> "Badanie techniczne"
        ExpenseCategory.SERVICE -> "Serwis"
        ExpenseCategory.LEASING -> "Rata leasingowa"
        ExpenseCategory.OTHER -> "Wydatek"
    }
}

private fun shortTitle(category: ExpenseCategory, english: Boolean): String = category.label(english)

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
    val isEn = LocalAppLanguage.current == AppLanguage.EN
    val costRequiredErr = tr("Podaj koszt wydatku.", "Enter expense cost.")
    val reminderCharsErr = tr("Nazwa przypomnienia nie może zawierać znaków ~ ani | (używane w eksporcie CSV).", "Reminder name cannot contain ~ or | (used in CSV export).")
    val reminderNameErr = tr("Podaj nazwę przypomnienia.", "Enter a reminder name.")
    val notificationsEnabled by vm.notificationsEnabled.collectAsStateWithLifecycle()
    val notificationPermissionAsked by vm.notificationPermissionAsked.collectAsStateWithLifecycle()
    val leadDays by vm.reminderLeadDays.collectAsStateWithLifecycle()
    val defaultHour by vm.reminderHour.collectAsStateWithLifecycle()
    val defaultMinute by vm.reminderMinute.collectAsStateWithLifecycle()
    val defaultTime = remember(defaultHour, defaultMinute) {
        defaultHour.toString().padStart(2, '0') + ":" + defaultMinute.toString().padStart(2, '0')
    }
    var showNotificationRationale by remember { mutableStateOf(false) }
    var showEnableNotificationsDialog by remember { mutableStateOf(false) }
    var showOpenNotificationSettingsDialog by remember { mutableStateOf(false) }
    var enableNotificationsOnPermissionResult by remember { mutableStateOf(false) }
    val vehicle by vm.activeVehicle.collectAsStateWithLifecycle()
    val allEntries by vm.allEntries.collectAsStateWithLifecycle()
    val existing = remember(entryId, allEntries) { allEntries.firstOrNull { it.id == entryId } }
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
    var nameText by remember(existing) { mutableStateOf(detail?.name ?: defaultName(category, isEn)) }
    var noteText by remember(existing) { mutableStateOf(existing?.note ?: "") }

    var insurer by remember(existing) { mutableStateOf(detail?.policy?.insurer ?: "") }
    var policyNumber by remember(existing) { mutableStateOf(detail?.policy?.policyNumber ?: "") }
    var validUntil by remember(existing) { mutableStateOf(detail?.policy?.validUntil?.takeIf { it > 0 } ?: defaultEndDate(date)) }
    var defaultReminderActive by remember(existing) { mutableStateOf(existing == null) }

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
    var intervalMonthsText by remember(existing) {
        mutableStateOf((detail?.leasing?.intervalMonths ?: detail?.other?.intervalMonths ?: 1).toString())
    }
    var intervalUnit by remember(existing) {
        mutableStateOf(detail?.leasing?.intervalUnit ?: detail?.other?.intervalUnit ?: RecurrenceUnit.MONTHS)
    }
    var endDate by remember(existing) {
        mutableStateOf(detail?.leasing?.endDate ?: detail?.other?.endDate ?: 0L)
    }
    var otherNext by remember(existing) { mutableStateOf(detail?.other?.nextDate ?: 0L) }

    var showServiceMenu by remember { mutableStateOf(false) }
    var pendingDeleteReminder by remember { mutableStateOf<Triple<String, Boolean, Int>?>(null) }
    var showRecurrenceMenu by remember { mutableStateOf(false) }
    var showUnitMenu by remember { mutableStateOf(false) }

    var reminders by remember(existing) {
        mutableStateOf<List<ReminderDraft>>(
            existing?.reminders?.map { ReminderDraft(it.name, it.date, it.time) } ?: emptyList()
        )
    }
    var reminderName by remember { mutableStateOf("") }
    var reminderDate by remember { mutableStateOf(DateUtils.todayEpochDay()) }
    var reminderTime by remember(defaultTime) { mutableStateOf(defaultTime) }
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
        val parsedInterval = (intervalMonthsText.toIntOrNull() ?: 1).coerceAtLeast(1)
        val leasing = if (category == ExpenseCategory.LEASING) LeasingInfo(
            installmentNoText.toIntOrNull(),
            installmentsTotalText.toIntOrNull(),
            leasingNext.takeIf { it > 0 },
            recurrence,
            parsedInterval,
            endDate.takeIf { it > 0 },
            intervalUnit
        ) else null
        val other = if (category == ExpenseCategory.OTHER) OtherInfo(
            otherNext.takeIf { it > 0 },
            recurrence,
            parsedInterval,
            endDate.takeIf { it > 0 },
            intervalUnit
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
            extraReminders.add(ReminderDraft(defaultReminderName(category, leadDays, isEn), nextDateForReminder - leadDays, defaultTime))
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
    ) { granted ->
        vm.markNotificationPermissionAsked()
        if (granted && enableNotificationsOnPermissionResult) {
            vm.setNotificationsEnabled(true)
        }
        enableNotificationsOnPermissionResult = false
        performSave()
    }

    var attemptedSubmit by remember { mutableStateOf(false) }

    val positiveCostErr = tr("Podaj kwotę większą od 0.", "Enter an amount > 0.")
    val nonNegativeErr = tr("Wartość nie może być ujemna.", "Value cannot be negative.")
    val invalidNumErr = tr("Wpisz poprawną liczbę.", "Enter a valid number.")
    val installmentOrderErr = tr("Liczba rat ≥ nr raty.", "Total ≥ installment #.")
    val intervalErr = tr("Podaj liczbę ≥ 1.", "Enter a number ≥ 1.")

    val parsedCost = DateUtils.parseMoneyToGrosze(costText)
    val costError = when {
        costText.isNotBlank() && (parsedCost == null || parsedCost <= 0L) -> positiveCostErr
        attemptedSubmit && (parsedCost == null || parsedCost <= 0L) -> positiveCostErr
        else -> null
    }
    val parsedOdo = DateUtils.parseLong(odometerText)
    val odoError = when {
        odometerText.isBlank() -> null
        parsedOdo == null -> invalidNumErr
        parsedOdo < 0L -> nonNegativeErr
        else -> null
    }
    val parsedParts = DateUtils.parseMoneyToGrosze(partsCostText)
    val partsError = when {
        partsCostText.isBlank() || category != ExpenseCategory.SERVICE -> null
        parsedParts == null -> invalidNumErr
        parsedParts < 0L -> nonNegativeErr
        else -> null
    }
    val parsedLabor = DateUtils.parseMoneyToGrosze(laborCostText)
    val laborError = when {
        laborCostText.isBlank() || category != ExpenseCategory.SERVICE -> null
        parsedLabor == null -> invalidNumErr
        parsedLabor < 0L -> nonNegativeErr
        else -> null
    }
    val parsedServiceNextOdo = DateUtils.parseLong(serviceNextOdometerText)
    val serviceNextOdoError = when {
        serviceNextOdometerText.isBlank() || category != ExpenseCategory.SERVICE -> null
        parsedServiceNextOdo == null -> invalidNumErr
        parsedServiceNextOdo < 0L -> nonNegativeErr
        else -> null
    }
    val parsedInstNo = installmentNoText.toIntOrNull()
    val parsedInstTotal = installmentsTotalText.toIntOrNull()
    val instNoError = when {
        installmentNoText.isBlank() || category != ExpenseCategory.LEASING -> null
        parsedInstNo == null || parsedInstNo < 1 -> intervalErr
        else -> null
    }
    val instTotalError = when {
        installmentsTotalText.isBlank() || category != ExpenseCategory.LEASING -> null
        parsedInstTotal == null || parsedInstTotal < 1 -> intervalErr
        parsedInstNo != null && parsedInstTotal < parsedInstNo -> installmentOrderErr
        else -> null
    }
    val parsedCustomInterval = intervalMonthsText.toIntOrNull()
    val customIntervalError = when {
        (category != ExpenseCategory.LEASING && category != ExpenseCategory.OTHER) || recurrence != Recurrence.CUSTOM -> null
        intervalMonthsText.isNotBlank() && (parsedCustomInterval == null || parsedCustomInterval < 1) -> intervalErr
        attemptedSubmit && (parsedCustomInterval == null || parsedCustomInterval < 1) -> intervalErr
        else -> null
    }

    fun save() {
        attemptedSubmit = true
        val cost = parsedCost
        if (cost == null || cost <= 0) {
            error = costRequiredErr
            return
        }
        if (odoError != null || partsError != null || laborError != null || serviceNextOdoError != null ||
            instNoError != null || instTotalError != null || customIntervalError != null
        ) {
            error = null
            return
        }
        error = null
        val nextDateForReminder = when (category) {
            ExpenseCategory.INSURANCE -> validUntil
            ExpenseCategory.INSPECTION -> inspectionNext
            ExpenseCategory.SERVICE -> serviceNext
            ExpenseCategory.LEASING -> leasingNext
            ExpenseCategory.OTHER -> otherNext
        }
        val hasAnyReminder = reminders.isNotEmpty() || (defaultReminderActive && nextDateForReminder > 0)
        if (hasAnyReminder && !notificationsEnabled) {
            showEnableNotificationsDialog = true
            return
        }
        if (hasAnyReminder &&
            notificationsEnabled &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !Notifications.hasPermission(context)
        ) {
            val activity = context.findActivity()
            val canAsk = !notificationPermissionAsked || (
                activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
                    activity,
                    Manifest.permission.POST_NOTIFICATIONS
                )
            )
            if (canAsk) {
                showNotificationRationale = true
            } else {
                showOpenNotificationSettingsDialog = true
            }
            return
        }
        performSave()
    }

    SheetSurface {
        Column(Modifier.fillMaxSize().imePadding()) {
            SheetHeader(if (entryId == null) shortTitle(category, isEn) else tr("Edycja: ", "Edit: ") + shortTitle(category, isEn), onClose = onBack)
            Column(Modifier.weight(1f).verticalScroll(scrollState).animateContentSize().padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(18.dp))
                ChangeCategoryButton { showCategorySheet = true }
                Spacer(Modifier.height(16.dp))
                FormTextField(nameText, { nameText = it }, tr("Nazwa", "Name"), Modifier.fillMaxWidth(), placeholder = defaultName(category, isEn))
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FormTextField(
                        costText, { costText = it }, tr("Kwota", "Amount"), Modifier.weight(1f),
                        placeholder = "0,00", keyboardType = KeyboardType.Decimal, suffix = "zł",
                        isError = costError != null, supportingText = costError
                    )
                    FormDateField(tr("Data", "Date"), date, onDate = { newDate ->
                        val previousDefault = defaultEndDate(date)
                        date = newDate
                        if (validUntil == previousDefault) validUntil = defaultEndDate(newDate)
                        if (inspectionNext == previousDefault) inspectionNext = defaultEndDate(newDate)
                    }, modifier = Modifier.weight(1f))
                }
                val targetVehicleId = existing?.vehicleId ?: vehicle?.id
                val latestEntryDate = remember(allEntries, targetVehicleId, existing?.id) {
                    allEntries.filter { targetVehicleId != null && it.vehicleId == targetVehicleId && it.id != existing?.id }.maxOfOrNull { it.date }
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

                Spacer(Modifier.height(22.dp))
                FormCard {
                    when (category) {
                        ExpenseCategory.INSURANCE -> {
                            FormTextField(insurer, { insurer = it }, tr("Ubezpieczyciel", "Insurer"), Modifier.fillMaxWidth(), placeholder = tr("np. Ubezpieczyciel", "e.g. Insurer"))
                            Spacer(Modifier.height(14.dp))
                            FormTextField(policyNumber, { policyNumber = it }, tr("Numer polisy", "Policy number"), Modifier.fillMaxWidth())
                            Spacer(Modifier.height(14.dp))
                            FormDateField(tr("Data ważności", "Expiry date"), validUntil.takeIf { it > 0 }, onDate = { validUntil = it })
                        }
                        ExpenseCategory.INSPECTION -> {
                            FormTextField(station, { station = it }, tr("Stacja kontroli", "Inspection station"), Modifier.fillMaxWidth())
                            Spacer(Modifier.height(14.dp))
                            FormDateField(tr("Termin następnego badania", "Next inspection date"), inspectionNext.takeIf { it > 0 }, onDate = { inspectionNext = it })
                        }
                        ExpenseCategory.SERVICE -> {
                            Box {
                                FormPicker(tr("Kategoria serwisu", "Service category"), serviceCategory.label(isEn), onClick = { showServiceMenu = true })
                                DropdownMenu(expanded = showServiceMenu, onDismissRequest = { showServiceMenu = false }) {
                                    ServiceCategory.values().forEach { sc ->
                                        DropdownMenuItem(text = { Text(sc.label(isEn)) }, onClick = { serviceCategory = sc; showServiceMenu = false })
                                    }
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            FormTextField(workshop, { workshop = it }, tr("Warsztat", "Workshop"), Modifier.fillMaxWidth())
                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                FormTextField(
                                    partsCostText, { partsCostText = it }, tr("Koszt części", "Parts cost"),
                                    Modifier.weight(1f), placeholder = "0,00", keyboardType = KeyboardType.Decimal, suffix = "zł",
                                    isError = partsError != null, supportingText = partsError
                                )
                                FormTextField(
                                    laborCostText, { laborCostText = it }, tr("Robocizna", "Labor cost"),
                                    Modifier.weight(1f), placeholder = "0,00", keyboardType = KeyboardType.Decimal, suffix = "zł",
                                    isError = laborError != null, supportingText = laborError
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                FormDateField(tr("Data następnego serwisu", "Next service date"), serviceNext.takeIf { it > 0 }, onDate = { serviceNext = it }, modifier = Modifier.weight(1f))
                                FormTextField(
                                    serviceNextOdometerText, { serviceNextOdometerText = it }, tr("Przebieg następnego", "Next service odometer"),
                                    Modifier.weight(1f), placeholder = "0", keyboardType = KeyboardType.Number, suffix = "km",
                                    isError = serviceNextOdoError != null, supportingText = serviceNextOdoError
                                )
                            }
                        }
                        ExpenseCategory.LEASING -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                FormTextField(
                                    installmentNoText, { installmentNoText = it }, tr("Nr raty", "Installment #"),
                                    Modifier.weight(1f), placeholder = "1", keyboardType = KeyboardType.Number,
                                    isError = instNoError != null, supportingText = instNoError
                                )
                                FormTextField(
                                    installmentsTotalText, { installmentsTotalText = it }, tr("Liczba rat", "Total installments"),
                                    Modifier.weight(1f), placeholder = "36", keyboardType = KeyboardType.Number,
                                    isError = instTotalError != null, supportingText = instTotalError
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                FormDateField(tr("Od kiedy", "Start date"), leasingNext.takeIf { it > 0 }, onDate = { leasingNext = it }, modifier = Modifier.weight(1f))
                                FormDateField(tr("Do kiedy · opcjonalnie", "End date · optional"), endDate.takeIf { it > 0 }, onDate = { endDate = it }, modifier = Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(14.dp))
                            Box {
                                FormPicker(tr("Powtarzaj", "Repeat"), recurrence.label(isEn), onClick = { showRecurrenceMenu = true })
                                DropdownMenu(expanded = showRecurrenceMenu, onDismissRequest = { showRecurrenceMenu = false }) {
                                    Recurrence.values().forEach { r ->
                                        DropdownMenuItem(text = { Text(r.label(isEn)) }, onClick = { recurrence = r; showRecurrenceMenu = false })
                                    }
                                }
                            }
                            if (recurrence == Recurrence.CUSTOM) {
                                Spacer(Modifier.height(14.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    FormTextField(
                                        intervalMonthsText,
                                        { intervalMonthsText = it.filter { ch -> ch.isDigit() } },
                                        tr("Co ile", "Every"),
                                        Modifier.weight(1f),
                                        placeholder = "2",
                                        keyboardType = KeyboardType.Number,
                                        isError = customIntervalError != null,
                                        supportingText = customIntervalError
                                    )
                                    Box(Modifier.weight(1f)) {
                                        FormPicker(tr("Jednostka", "Unit"), intervalUnit.label(isEn), onClick = { showUnitMenu = true })
                                        DropdownMenu(expanded = showUnitMenu, onDismissRequest = { showUnitMenu = false }) {
                                            RecurrenceUnit.values().forEach { u ->
                                                DropdownMenuItem(text = { Text(u.label(isEn)) }, onClick = { intervalUnit = u; showUnitMenu = false })
                                            }
                                        }
                                    }
                                }
                            }
                            if (recurrence != Recurrence.NONE) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    tr("Przypomnienia i prognoza odnawiają się automatycznie aż do końca okresu.", "Reminders and forecast renew automatically until the end date."),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        ExpenseCategory.OTHER -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                FormDateField(tr("Od kiedy", "Start date"), otherNext.takeIf { it > 0 }, onDate = { otherNext = it }, modifier = Modifier.weight(1f))
                                Box(Modifier.weight(1f)) {
                                    FormPicker(tr("Powtarzaj", "Repeat"), recurrence.label(isEn), onClick = { showRecurrenceMenu = true })
                                    DropdownMenu(expanded = showRecurrenceMenu, onDismissRequest = { showRecurrenceMenu = false }) {
                                        Recurrence.values().forEach { r ->
                                            DropdownMenuItem(text = { Text(r.label(isEn)) }, onClick = { recurrence = r; showRecurrenceMenu = false })
                                        }
                                    }
                                }
                            }
                            if (recurrence != Recurrence.NONE) {
                                Spacer(Modifier.height(14.dp))
                                FormDateField(tr("Do kiedy · opcjonalnie", "End date · optional"), endDate.takeIf { it > 0 }, onDate = { endDate = it })
                                if (recurrence == Recurrence.CUSTOM) {
                                    Spacer(Modifier.height(14.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        FormTextField(
                                            intervalMonthsText,
                                            { intervalMonthsText = it.filter { ch -> ch.isDigit() } },
                                            tr("Co ile", "Every"),
                                            Modifier.weight(1f),
                                            placeholder = "2",
                                            keyboardType = KeyboardType.Number,
                                            isError = customIntervalError != null,
                                            supportingText = customIntervalError
                                        )
                                        Box(Modifier.weight(1f)) {
                                            FormPicker(tr("Jednostka", "Unit"), intervalUnit.label(isEn), onClick = { showUnitMenu = true })
                                            DropdownMenu(expanded = showUnitMenu, onDismissRequest = { showUnitMenu = false }) {
                                                RecurrenceUnit.values().forEach { u ->
                                                    DropdownMenuItem(text = { Text(u.label(isEn)) }, onClick = { intervalUnit = u; showUnitMenu = false })
                                                }
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    tr("Przypomnienia i prognoza odnawiają się automatycznie aż do końca okresu.", "Reminders and forecast renew automatically until the end date."),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                FormTextField(
                    odometerText, { odometerText = it }, tr("Przebieg · opcjonalnie", "Odometer · optional"), Modifier.fillMaxWidth(),
                    placeholder = "0", keyboardType = KeyboardType.Number, suffix = "km",
                    isError = odoError != null, supportingText = odoError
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
                    ReminderDraft(defaultReminderName(category, leadDays, isEn), nextDateForReminder - leadDays, defaultTime)
                } else null
                val allReminders = reminders + listOfNotNull(defaultReminder)
                SectionTitle(tr("Przypomnienia", "Reminders"), allReminders.size.toString() + tr(" aktywne", " active"))
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val hasDefaultReminder = defaultReminder != null
                    val leadLabel = when {
                        leadDays == 0 -> tr("W dniu", "On due date")
                        leadDays == 1 -> tr("1 dzień", "1 day")
                        else -> "$leadDays " + tr("dni", "days")
                    }
                    val baseReminderDate = nextDateForReminder.takeIf { it > 0 } ?: date
                    val presets = listOf(
                        leadDays to leadLabel,
                        1 to tr("1 dzień", "1 day"),
                        0 to tr("W dniu", "On due date")
                    ).distinctBy { it.first }
                    presets.forEach { preset ->
                        val presetName = tr("Przypomnienie ", "Reminder ") + preset.second
                        val hasPreset = reminders.any { it.name == presetName }
                        val selected = hasPreset || (preset.first == leadDays && hasDefaultReminder)
                        FilterChip(
                            selected = selected,
                            onClick = {
                                reminders = when {
                                    hasPreset -> reminders.filterNot { it.name == presetName }
                                    preset.first == leadDays && hasDefaultReminder -> {
                                        defaultReminderActive = false
                                        reminders
                                    }
                                    else -> reminders + ReminderDraft(presetName, baseReminderDate - preset.first, defaultTime)
                                }
                            },
                            label = { Text(preset.second + " · " + defaultTime) },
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
                                reminderTime = defaultTime
                                showReminderForm = true
                            }
                        },
                        label = { Text(if (showReminderForm) tr("Anuluj", "Cancel") else tr("Dodaj własny termin", "Add custom date")) },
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
                                        tr("Dotknij, aby edytować", "Tap to edit"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    pendingDeleteReminder = Triple(reminder.name, isDefaultReminder, editIndex)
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
                                Text(tr("Usuń", "Delete"), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
                if (showReminderForm) {
                    Spacer(Modifier.height(10.dp))
                    FormCard {
                        Text(
                            if (editingReminderIndex >= 0) tr("Edytuj przypomnienie", "Edit reminder") else tr("Nowe przypomnienie", "New reminder"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(12.dp))
                        FormTextField(reminderName, { reminderName = it }, tr("Nazwa przypomnienia", "Reminder name"), Modifier.fillMaxWidth())
                        Spacer(Modifier.height(14.dp))
                        FormDateField(tr("Data przypomnienia", "Reminder date"), reminderDate, onDate = { reminderDate = it })
                        Spacer(Modifier.height(14.dp))
                        FormPicker(tr("Godzina", "Time"), reminderTime, onClick = { showTimePicker = true })
                        Spacer(Modifier.height(12.dp))
                        OutlineActionButton(
                            if (editingReminderIndex >= 0) tr("Zapisz przypomnienie", "Save reminder") else tr("Dodaj przypomnienie", "Add reminder")
                        ) {
                            if (reminderName.contains('~') || reminderName.contains('|')) {
                                error = reminderCharsErr
                            } else if (reminderName.isBlank()) {
                                error = reminderNameErr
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
                FormTextField(noteText, { noteText = it }, tr("Notatka · opcjonalnie", "Note · optional"), Modifier.fillMaxWidth(), singleLine = false)

                if (error != null) {
                    ErrorText(error!!)
                }
                Spacer(Modifier.height(24.dp))
                PrimaryButton(if (entryId == null) tr("Dodaj wydatek", "Add expense") else tr("Zapisz zmiany", "Save changes"), onClick = { save() })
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
                        Text(tr("Usuń wydatek", "Delete expense"))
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
                    val previousDefault = defaultName(category, isEn)
                    category = newCategory
                    if (nameText.isBlank() || nameText == previousDefault) nameText = defaultName(newCategory, isEn)
                    showCategorySheet = false
                }
            )
        }
    }

    if (showDeleteConfirm && existing != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(tr("Usunąć wydatek?", "Delete expense?")) },
            text = { Text(tr("Tej operacji nie można cofnąć. Wydatek i jego przypomnienia zostaną usunięte.", "This action cannot be undone. The expense and its reminders will be removed.")) },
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

    val remToDelete = pendingDeleteReminder
    if (remToDelete != null) {
        val (remName, isDef, remIdx) = remToDelete
        AlertDialog(
            onDismissRequest = { pendingDeleteReminder = null },
            title = { Text(tr("Usunąć przypomnienie?", "Delete reminder?")) },
            text = {
                Text(
                    tr(
                        "Przypomnienie „$remName” zostanie usunięte po zapisaniu wydatku.",
                        "Reminder \"$remName\" will be removed after you save the expense."
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (isDef) {
                            defaultReminderActive = false
                        } else if (remIdx in reminders.indices) {
                            reminders = reminders.toMutableList().also { it.removeAt(remIdx) }
                            if (editingReminderIndex == remIdx) {
                                editingReminderIndex = -1
                                showReminderForm = false
                            } else if (editingReminderIndex > remIdx) {
                                editingReminderIndex -= 1
                            }
                        }
                        pendingDeleteReminder = null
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
                TextButton(onClick = { pendingDeleteReminder = null }) { Text(tr("Anuluj", "Cancel")) }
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

    if (showEnableNotificationsDialog) {
        AlertDialog(
            onDismissRequest = { showEnableNotificationsDialog = false },
            title = { Text(tr("Powiadomienia są wyłączone", "Notifications are disabled")) },
            text = {
                Text(
                    tr(
                        "Ten wydatek ma zaplanowane przypomnienia, ale powiadomienia w ustawieniach aplikacji są wyłączone. Czy chcesz je teraz włączyć?",
                        "This expense has scheduled reminders, but notifications are disabled in app settings. Would you like to enable them now?"
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showEnableNotificationsDialog = false
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !Notifications.hasPermission(context)) {
                        val activity = context.findActivity()
                        val canAsk = !notificationPermissionAsked || (
                            activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
                                activity,
                                Manifest.permission.POST_NOTIFICATIONS
                            )
                        )
                        if (canAsk) {
                            enableNotificationsOnPermissionResult = true
                            showNotificationRationale = true
                        } else {
                            showOpenNotificationSettingsDialog = true
                        }
                    } else {
                        vm.setNotificationsEnabled(true)
                        performSave()
                    }
                }) { Text(tr("Włącz i zapisz", "Enable and save")) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showEnableNotificationsDialog = false
                    performSave()
                }) { Text(tr("Pozostaw wyłączone", "Keep disabled")) }
            }
        )
    }

    if (showOpenNotificationSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showOpenNotificationSettingsDialog = false },
            title = { Text(tr("Uprawnienie powiadomień zablokowane", "Notification permission blocked")) },
            text = {
                Text(
                    tr(
                        "Powiadomienia dla MotoLog są zablokowane w ustawieniach systemu Android. Otwórz ustawienia, aby je włączyć, lub zapisz wydatek bez nich.",
                        "Notifications for MotoLog are blocked in Android system settings. Open settings to enable them, or save the expense anyway."
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showOpenNotificationSettingsDialog = false
                    vm.setNotificationsEnabled(true)
                    Notifications.openNotificationSettings(context)
                    performSave()
                }) { Text(tr("Otwórz ustawienia", "Open settings")) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showOpenNotificationSettingsDialog = false
                    performSave()
                }) { Text(tr("Zapisz mimo to", "Save anyway")) }
            }
        )
    }

    if (showNotificationRationale) {
        AlertDialog(
            onDismissRequest = {
                showNotificationRationale = false
                vm.markNotificationPermissionAsked()
                performSave()
            },
            title = { Text(tr("Powiadomienia o terminach", "Due date notifications")) },
            text = {
                Text(
                    tr(
                        "Aby wyświetlać lokalne przypomnienia o zbliżającym się terminie, MotoLog potrzebuje zgody na powiadomienia.",
                        "To show local reminders before due dates, MotoLog needs notification permission."
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showNotificationRationale = false
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        performSave()
                    }
                }) { Text(tr("Zezwól", "Allow")) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showNotificationRationale = false
                    vm.markNotificationPermissionAsked()
                    performSave()
                }) { Text(tr("Nie teraz", "Not now")) }
            }
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
