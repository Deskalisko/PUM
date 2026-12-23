package pl.kuras.motolog.ui.screen

import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import pl.kuras.motolog.common.DateUtils
import pl.kuras.motolog.domain.logic.ConsumptionCalculator
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.ui.AppViewModel
import pl.kuras.motolog.ui.components.EntryRow
import pl.kuras.motolog.ui.components.GlowSurface
import pl.kuras.motolog.ui.components.LocalWindowWidthClass
import pl.kuras.motolog.ui.components.VehicleSelector
import pl.kuras.motolog.ui.components.WindowWidthClass
import pl.kuras.motolog.ui.components.tutorialTarget
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.LocalAppLanguage
import pl.kuras.motolog.ui.i18n.appLocale
import pl.kuras.motolog.ui.i18n.tr
import pl.kuras.motolog.ui.icons.MotoIcons

private val filtersPl = listOf("Wszystkie", "Tankowania", "Serwisy", "Polisy", "Przeglądy")
private val filtersEn = listOf("All", "Refuelings", "Services", "Policies", "Inspections")
private const val PAGE_SIZE = 30

@Composable
fun HistoryScreen(
    vm: AppViewModel,
    onEditEntry: (Entry) -> Unit,
    onDeleteEntry: (Long) -> Unit = {},
    onAddVehicle: () -> Unit = {},
    onEditVehicle: (Long) -> Unit = {}
) {
    val vehicle by vm.activeVehicle.collectAsStateWithLifecycle()
    val vehicles by vm.vehicles.collectAsStateWithLifecycle()
    val entries by vm.entries.collectAsStateWithLifecycle()
    val consumptionMap = remember(entries) { ConsumptionCalculator.consumptionByEntry(entries) }
    var filterIndex by rememberSaveable { mutableIntStateOf(0) }

    var shown by rememberSaveable { mutableIntStateOf(PAGE_SIZE) }
    var lastFilterIndex by rememberSaveable { mutableIntStateOf(filterIndex) }
    var lastVehicleId by rememberSaveable { mutableStateOf(vehicle?.id) }
    LaunchedEffect(filterIndex, vehicle?.id) {
        val currentVehicleId = vehicle?.id
        if (filterIndex != lastFilterIndex || (lastVehicleId != null && currentVehicleId != null && currentVehicleId != lastVehicleId)) {
            shown = PAGE_SIZE
        }
        lastFilterIndex = filterIndex
        if (currentVehicleId != null) lastVehicleId = currentVehicleId
    }

    val visible = entries.filter { entry ->
        when (filterIndex) {
            0 -> true
            1 -> entry.refueling != null
            2 -> entry.expense?.category == ExpenseCategory.SERVICE
            3 -> entry.expense?.category == ExpenseCategory.INSURANCE
            4 -> entry.expense?.category == ExpenseCategory.INSPECTION
            else -> true
        }
    }
    val isExpanded = LocalWindowWidthClass.current == WindowWidthClass.Expanded
    val isEn = LocalAppLanguage.current == AppLanguage.EN
    val filters = if (isEn) filtersEn else filtersPl
    var selectedEntryId by rememberSaveable { mutableStateOf<Long?>(null) }
    val selectedEntry = remember(visible, selectedEntryId) {
        visible.firstOrNull { it.id == selectedEntryId } ?: visible.firstOrNull()
    }

    GlowSurface {
        if (isExpanded) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                LazyColumn(
                    modifier = Modifier.weight(0.46f).fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        vehicle?.let { v ->
                            VehicleSelector(
                                vehicles = vehicles,
                                active = v,
                                odometerFor = { veh ->
                                    if (veh.id == v.id) entries.mapNotNull { it.odometer }.maxOrNull() else null
                                },
                                onSelect = { vm.selectVehicle(it) },
                                onAddVehicle = onAddVehicle,
                                onEditVehicle = onEditVehicle
                            )
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).tutorialTarget("target_history_filters"),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            filters.forEachIndexed { index, label ->
                                val selected = filterIndex == index
                                FilterChip(
                                    selected = selected,
                                    onClick = { filterIndex = index },
                                    label = { Text(label) },
                                    leadingIcon = if (selected) ({ Icon(painterResource(MotoIcons.Check), contentDescription = null, modifier = Modifier.size(16.dp)) }) else null,
                                    shape = CircleShape,
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                        labelColor = MaterialTheme.colorScheme.onSurface,
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                )
                            }
                        }
                    }
                    item {
                        val heroInk = MaterialTheme.colorScheme.onPrimaryContainer
                        val heroMuted = heroInk.copy(alpha = 0.78f)
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = MaterialTheme.shapes.extraLarge,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(Modifier.padding(18.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text(tr("WSZYSTKIE WPISY", "ALL ENTRIES"), style = MaterialTheme.typography.labelSmall, color = heroMuted)
                                    Text(visible.size.toString(), style = MaterialTheme.typography.titleLarge, color = heroInk)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(tr("ŁĄCZNE KOSZTY", "TOTAL COST"), style = MaterialTheme.typography.labelSmall, color = heroMuted)
                                    Text(DateUtils.formatMoney(visible.sumOf { it.cost }), style = MaterialTheme.typography.titleLarge, color = heroInk)
                                }
                            }
                        }
                    }
                    if (visible.isEmpty()) {
                        item {
                            Text(
                                tr("Brak wpisów w tym filtrze.", "No entries for this filter."),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 24.dp)
                            )
                        }
                    } else {
                        val paged = visible.take(shown)
                        items(paged, key = { it.id }, contentType = { "entry" }) { entry ->
                            val source = vehicle?.sources?.firstOrNull { it.id == entry.refueling?.sourceId }
                            val isSelected = entry.id == selectedEntry?.id
                            EntryRow(
                                entry = entry,
                                sourceLabel = source?.kind?.shortLabel,
                                onClick = { selectedEntryId = entry.id },
                                consumption = consumptionMap[entry.id]?.consumption,
                                unit = source?.kind?.unit ?: "l",
                                modifier = Modifier
                                    .animateItem()
                                    .clip(MaterialTheme.shapes.large)
                                    .then(
                                        if (isSelected) Modifier.border(
                                            1.5.dp,
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.shapes.large
                                        ) else Modifier
                                    )
                            )
                        }
                        if (visible.size > paged.size) {
                            item {
                                Box(
                                    Modifier.fillMaxWidth().padding(vertical = 18.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(26.dp),
                                        strokeWidth = 3.dp
                                    )
                                }
                                LaunchedEffect(shown, visible.size) {
                                    delay(150)
                                    shown = (shown + PAGE_SIZE).coerceAtMost(visible.size)
                                }
                            }
                        } else if (visible.isNotEmpty()) {
                            item {
                                Text(
                                    tr("Pokazano wszystkie ${visible.size} wpisów", "Showing all ${visible.size} entries"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Box(modifier = Modifier.weight(0.54f).fillMaxSize()) {
                    if (selectedEntry != null) {
                        val source = vehicle?.sources?.firstOrNull { it.id == selectedEntry.refueling?.sourceId }
                        val label = source?.kind?.label(isEn)
                        EntryDetailPane(
                            entry = selectedEntry,
                            sourceLabel = label,
                            onEdit = { onEditEntry(selectedEntry) },
                            onDelete = { onDeleteEntry(selectedEntry.id) },
                            consumption = consumptionMap[selectedEntry.id]?.consumption,
                            unit = source?.kind?.unit ?: "l"
                        )
                    } else {
                        Card(
                            modifier = Modifier.fillMaxSize(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                        ) {
                            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    tr("Wybierz wpis z listy, aby zobaczyć szczegóły.", "Select an entry from the list to view details."),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        } else {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                vehicle?.let { v ->
                    VehicleSelector(
                        vehicles = vehicles,
                        active = v,
                        odometerFor = { veh ->
                            if (veh.id == v.id) entries.mapNotNull { it.odometer }.maxOrNull() else null
                        },
                        onSelect = { vm.selectVehicle(it) },
                        onAddVehicle = onAddVehicle,
                        onEditVehicle = onEditVehicle
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).tutorialTarget("target_history_filters"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filters.forEachIndexed { index, label ->
                        val selected = filterIndex == index
                        FilterChip(
                            selected = selected,
                            onClick = { filterIndex = index },
                            label = { Text(label) },
                            leadingIcon = if (selected) ({ Icon(painterResource(MotoIcons.Check), contentDescription = null, modifier = Modifier.size(16.dp)) }) else null,
                            shape = CircleShape,
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                labelColor = MaterialTheme.colorScheme.onSurface,
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }
            item {
                val heroInk = MaterialTheme.colorScheme.onPrimaryContainer
                val heroMuted = heroInk.copy(alpha = 0.78f)
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.extraLarge,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(18.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(tr("WSZYSTKIE WPISY", "ALL ENTRIES"), style = MaterialTheme.typography.labelSmall, color = heroMuted)
                            Text(visible.size.toString(), style = MaterialTheme.typography.titleLarge, color = heroInk)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(tr("ŁĄCZNE KOSZTY", "TOTAL COST"), style = MaterialTheme.typography.labelSmall, color = heroMuted)
                            Text(DateUtils.formatMoney(visible.sumOf { it.cost }), style = MaterialTheme.typography.titleLarge, color = heroInk)
                        }
                    }
                }
            }
            if (visible.isEmpty()) {
                item {
                    Text(
                        "Brak wpisów w tym filtrze.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            } else {
                val paged = visible.take(shown)
                items(paged, key = { it.id }, contentType = { "entry" }) { entry ->
                    val source = vehicle?.sources?.firstOrNull { it.id == entry.refueling?.sourceId }
                    EntryRow(
                        entry = entry,
                        sourceLabel = source?.kind?.shortLabel,
                        onClick = { onEditEntry(entry) },
                        consumption = consumptionMap[entry.id]?.consumption,
                        unit = source?.kind?.unit ?: "l",
                        modifier = Modifier.animateItem()
                    )
                }
                if (visible.size > paged.size) {
                    item {
                        Box(
                            Modifier.fillMaxWidth().padding(vertical = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(26.dp),
                                strokeWidth = 3.dp
                            )
                        }
                        LaunchedEffect(shown, visible.size) {
                            delay(150)
                            shown = (shown + PAGE_SIZE).coerceAtMost(visible.size)
                        }
                    }
                } else if (visible.isNotEmpty()) {
                    item {
                        Text(
                            "Pokazano wszystkie " + visible.size + " wpisów",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
internal fun EntryDetailPane(
    entry: Entry,
    sourceLabel: String?,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    consumption: Double? = null,
    unit: String = "l"
) {
    val isEn = LocalAppLanguage.current == AppLanguage.EN
    val locale = appLocale()
    val refuelingWord = tr("Tankowanie", "Refueling")
    var showDeleteConfirm by remember(entry.id) { mutableStateOf(false) }
    val title = when {
        entry.refueling != null -> if (sourceLabel != null) "$refuelingWord · $sourceLabel" else refuelingWord
        else -> entry.expense?.name ?: tr("Wydatek", "Expense")
    }
    Card(
        modifier = modifier.fillMaxSize(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        DateUtils.formatDate(entry.date),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    DateUtils.formatMoney(entry.cost),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            HorizontalDivider()
            entry.odometer?.let { DetailLine(tr("Przebieg", "Odometer"), DateUtils.formatKm(it)) }
            entry.refueling?.let { ref ->
                sourceLabel?.let { DetailLine(tr("Źródło", "Source"), it) }
                DetailLine(tr("Ilość", "Amount"), String.format(locale, "%.2f", ref.amount) + " " + unit)
                DetailLine(tr("Cena jednostkowa", "Unit price"), DateUtils.formatMoney(ref.unitPrice))
                consumption?.let {
                    DetailLine(tr("Średnie spalanie", "Avg. consumption"), String.format(locale, "%.1f %s/100 km", it, unit))
                }
                DetailLine(tr("Do pełna", "Full tank"), if (ref.full) tr("Tak", "Yes") else tr("Nie", "No"))
                if (ref.skippedPrevious) {
                    DetailLine(tr("Pominięto poprzednie", "Skipped previous"), tr("Tak", "Yes"))
                }
            }
            entry.expense?.let { exp ->
                DetailLine(tr("Kategoria", "Category"), exp.category.label(isEn))
                exp.policy?.let { p ->
                    p.insurer?.let { DetailLine(tr("Ubezpieczyciel", "Insurer"), it) }
                    p.policyNumber?.let { DetailLine(tr("Numer polisy", "Policy number"), it) }
                    p.validUntil?.let { DetailLine(tr("Ważna do", "Valid until"), DateUtils.formatDate(it)) }
                }
                exp.inspection?.let { i ->
                    i.station?.let { DetailLine(tr("Stacja", "Station"), it) }
                    i.nextDate?.let { DetailLine(tr("Następny przegląd", "Next inspection"), DateUtils.formatDate(it)) }
                }
                exp.service?.let { s ->
                    DetailLine(tr("Typ serwisu", "Service type"), s.serviceCategory.label(isEn))
                    s.workshop?.let { DetailLine(tr("Warsztat", "Workshop"), it) }
                    s.partsCost?.let { DetailLine(tr("Części", "Parts"), DateUtils.formatMoney(it)) }
                    s.laborCost?.let { DetailLine(tr("Robocizna", "Labor"), DateUtils.formatMoney(it)) }
                    s.nextDate?.let { DetailLine(tr("Następny serwis", "Next service"), DateUtils.formatDate(it)) }
                    s.nextOdometer?.let { DetailLine(tr("Następny przy", "Next at"), DateUtils.formatKm(it)) }
                }
                exp.leasing?.let { l ->
                    if (l.installmentNo != null && l.installmentsTotal != null) {
                        DetailLine(tr("Rata", "Installment"), "${l.installmentNo} / ${l.installmentsTotal}")
                    }
                    l.nextDate?.let { DetailLine(tr("Następna rata", "Next payment"), DateUtils.formatDate(it)) }
                }
                exp.other?.nextDate?.let { DetailLine(tr("Następny termin", "Next due date"), DateUtils.formatDate(it)) }
            }
            entry.note?.takeIf { it.isNotBlank() }?.let { DetailLine(tr("Notatka", "Note"), it) }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onEdit, modifier = Modifier.weight(1f)) {
                    Text(tr("Edytuj", "Edit"))
                }
                OutlinedButton(onClick = { showDeleteConfirm = true }, modifier = Modifier.weight(1f)) {
                    Text(tr("Usuń", "Delete"))
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(tr("Usunąć wpis?", "Delete entry?")) },
            text = {
                Text(
                    tr(
                        "Wpis „$title” zostanie trwale usunięty z historii.",
                        "\"$title\" will be permanently deleted from history."
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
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
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}
