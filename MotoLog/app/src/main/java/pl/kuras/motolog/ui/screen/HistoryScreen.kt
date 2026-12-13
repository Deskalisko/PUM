package pl.kuras.motolog.ui.screen

import androidx.compose.foundation.background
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import pl.kuras.motolog.common.DateUtils
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.ui.AppViewModel
import pl.kuras.motolog.ui.components.EntryRow
import pl.kuras.motolog.ui.components.GlowSurface
import pl.kuras.motolog.ui.components.LocalWindowWidthClass
import pl.kuras.motolog.ui.components.VehicleSelector
import pl.kuras.motolog.ui.components.WindowWidthClass
import pl.kuras.motolog.ui.icons.MotoIcons
import java.util.Locale

private val filters = listOf("Wszystkie", "Tankowania", "Serwisy", "Polisy", "Przeglądy")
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
    var filterIndex by remember { mutableIntStateOf(0) }

    var shown by remember { mutableIntStateOf(PAGE_SIZE) }
    LaunchedEffect(filterIndex, vehicle?.id) { shown = PAGE_SIZE }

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
    var selectedEntryId by remember { mutableStateOf<Long?>(null) }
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
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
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
                        val heroInk = MaterialTheme.colorScheme.onPrimary
                        val heroMuted = heroInk.copy(alpha = 0.72f)
                        Box(
                            Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
                                .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.onPrimaryContainer, MaterialTheme.colorScheme.primary)))
                                .padding(18.dp)
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text("WSZYSTKIE WPISY", style = MaterialTheme.typography.labelSmall, color = heroMuted)
                                    Text(visible.size.toString(), style = MaterialTheme.typography.titleLarge, color = heroInk)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("ŁĄCZNE KOSZTY", style = MaterialTheme.typography.labelSmall, color = heroMuted)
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
                            val label = vehicle?.sources?.firstOrNull { it.id == entry.refueling?.sourceId }?.kind?.label
                            val isSelected = entry.id == selectedEntry?.id
                            EntryRow(
                                entry = entry,
                                sourceLabel = label,
                                onClick = { selectedEntryId = entry.id },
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

                Box(modifier = Modifier.weight(0.54f).fillMaxSize()) {
                    if (selectedEntry != null) {
                        val label = vehicle?.sources?.firstOrNull { it.id == selectedEntry.refueling?.sourceId }?.kind?.label
                        EntryDetailPane(
                            entry = selectedEntry,
                            sourceLabel = label,
                            onEdit = { onEditEntry(selectedEntry) },
                            onDelete = { onDeleteEntry(selectedEntry.id) }
                        )
                    } else {
                        Card(
                            modifier = Modifier.fillMaxSize(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                        ) {
                            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    "Wybierz wpis z listy, aby zobaczyć szczegóły.",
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
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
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
                val heroInk = MaterialTheme.colorScheme.onPrimary
                val heroMuted = heroInk.copy(alpha = 0.72f)
                Box(
                    Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
                        .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.onPrimaryContainer, MaterialTheme.colorScheme.primary)))
                        .padding(18.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("WSZYSTKIE WPISY", style = MaterialTheme.typography.labelSmall, color = heroMuted)
                            Text(visible.size.toString(), style = MaterialTheme.typography.titleLarge, color = heroInk)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("ŁĄCZNE KOSZTY", style = MaterialTheme.typography.labelSmall, color = heroMuted)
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
                    val label = vehicle?.sources?.firstOrNull { it.id == entry.refueling?.sourceId }?.kind?.label
                    EntryRow(
                        entry = entry,
                        sourceLabel = label,
                        onClick = { onEditEntry(entry) },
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
    modifier: Modifier = Modifier
) {
    val locale = remember { Locale("pl", "PL") }
    val title = when {
        entry.refueling != null -> if (sourceLabel != null) "Tankowanie · $sourceLabel" else "Tankowanie"
        else -> entry.expense?.name ?: "Wydatek"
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
            entry.odometer?.let { DetailLine("Przebieg", DateUtils.formatKm(it)) }
            entry.refueling?.let { ref ->
                sourceLabel?.let { DetailLine("Źródło", it) }
                DetailLine("Ilość", String.format(locale, "%.2f", ref.amount))
                DetailLine("Cena jednostkowa", DateUtils.formatMoney(ref.unitPrice))
                DetailLine("Do pełna", if (ref.full) "Tak" else "Nie")
                if (ref.skippedPrevious) {
                    DetailLine("Pominięto poprzednie", "Tak")
                }
            }
            entry.expense?.let { exp ->
                DetailLine("Kategoria", exp.category.label)
                exp.policy?.let { p ->
                    p.insurer?.let { DetailLine("Ubezpieczyciel", it) }
                    p.policyNumber?.let { DetailLine("Numer polisy", it) }
                    p.validUntil?.let { DetailLine("Ważna do", DateUtils.formatDate(it)) }
                }
                exp.inspection?.let { i ->
                    i.station?.let { DetailLine("Stacja", it) }
                    i.nextDate?.let { DetailLine("Następny przegląd", DateUtils.formatDate(it)) }
                }
                exp.service?.let { s ->
                    DetailLine("Typ serwisu", s.serviceCategory.label)
                    s.workshop?.let { DetailLine("Warsztat", it) }
                    s.partsCost?.let { DetailLine("Części", DateUtils.formatMoney(it)) }
                    s.laborCost?.let { DetailLine("Robocizna", DateUtils.formatMoney(it)) }
                    s.nextDate?.let { DetailLine("Następny serwis", DateUtils.formatDate(it)) }
                    s.nextOdometer?.let { DetailLine("Następny przy", DateUtils.formatKm(it)) }
                }
                exp.leasing?.let { l ->
                    if (l.installmentNo != null && l.installmentsTotal != null) {
                        DetailLine("Rata", "${l.installmentNo} / ${l.installmentsTotal}")
                    }
                    l.nextDate?.let { DetailLine("Następna rata", DateUtils.formatDate(it)) }
                }
                exp.other?.nextDate?.let { DetailLine("Następny termin", DateUtils.formatDate(it)) }
            }
            entry.note?.takeIf { it.isNotBlank() }?.let { DetailLine("Notatka", it) }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onEdit, modifier = Modifier.weight(1f)) {
                    Text("Edytuj")
                }
                OutlinedButton(onClick = onDelete, modifier = Modifier.weight(1f)) {
                    Text("Usuń")
                }
            }
        }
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
