package pl.kuras.motolog.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import pl.kuras.motolog.common.DateUtils
import pl.kuras.motolog.domain.logic.ConsumptionCalculator
import pl.kuras.motolog.domain.logic.HistoryCategoryFilter
import pl.kuras.motolog.domain.logic.HistoryDatePreset
import pl.kuras.motolog.domain.logic.HistoryFilterEngine
import pl.kuras.motolog.domain.logic.HistoryFilterPreset
import pl.kuras.motolog.domain.logic.HistoryFilterState
import pl.kuras.motolog.domain.logic.HistorySortOrder
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.ExpenseCategory
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import pl.kuras.motolog.ui.AppViewModel
import pl.kuras.motolog.ui.components.EntryRow
import pl.kuras.motolog.ui.components.GlowSurface
import pl.kuras.motolog.ui.components.LocalWindowWidthClass
import pl.kuras.motolog.ui.components.MotoLogDateRangeDialog
import pl.kuras.motolog.ui.components.VehicleSelector
import pl.kuras.motolog.ui.components.WindowWidthClass
import pl.kuras.motolog.ui.components.tutorialTarget
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.LocalAccessibilitySettings
import pl.kuras.motolog.ui.i18n.LocalAppLanguage
import pl.kuras.motolog.ui.i18n.appLocale
import pl.kuras.motolog.ui.i18n.tr
import pl.kuras.motolog.ui.icons.MotoIcons

private const val PAGE_SIZE = 30

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    vm: AppViewModel,
    onEditEntry: (Entry) -> Unit,
    onDeleteEntry: (Long) -> Unit = {},
    onAddVehicle: () -> Unit = {},
    onEditVehicle: (Long) -> Unit = {},
    pendingPreset: HistoryFilterPreset? = null,
    onConsumePreset: () -> Unit = {}
) {
    val vehicle by vm.activeVehicle.collectAsStateWithLifecycle()
    val vehicles by vm.vehicles.collectAsStateWithLifecycle()
    val allEntries by vm.allEntries.collectAsStateWithLifecycle()

    val vehicleById = remember(vehicles) { vehicles.associateBy { it.id } }
    val consumptionMap = remember(allEntries) {
        allEntries.groupBy { it.vehicleId }.values
            .flatMap { list -> ConsumptionCalculator.consumptionByEntry(list).entries }
            .associate { it.key to it.value }
    }

    var categoryFilterName by rememberSaveable { mutableStateOf(HistoryCategoryFilter.ALL.name) }
    var scopeAll by rememberSaveable { mutableStateOf(false) }
    var sortOrderName by rememberSaveable { mutableStateOf(HistorySortOrder.NEWEST.name) }
    var datePresetName by rememberSaveable { mutableStateOf(HistoryDatePreset.ALL.name) }
    var customFrom by rememberSaveable { mutableStateOf<Long?>(null) }
    var customTo by rememberSaveable { mutableStateOf<Long?>(null) }
    var showFiltersSheet by rememberSaveable { mutableStateOf(false) }
    var selectorExpanded by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val reduceMotion = LocalAccessibilitySettings.current.reduceMotion

    val openFiltersSheet: () -> Unit = {
        if (selectorExpanded) {
            selectorExpanded = false
            if (reduceMotion) {
                showFiltersSheet = true
            } else {
                scope.launch {
                    delay(200)
                    showFiltersSheet = true
                }
            }
        } else {
            showFiltersSheet = true
        }
    }

    val categoryFilter = remember(categoryFilterName) {
        runCatching { HistoryCategoryFilter.valueOf(categoryFilterName) }.getOrDefault(HistoryCategoryFilter.ALL)
    }
    val sortOrder = remember(sortOrderName) {
        runCatching { HistorySortOrder.valueOf(sortOrderName) }.getOrDefault(HistorySortOrder.NEWEST)
    }
    val datePreset = remember(datePresetName) {
        runCatching { HistoryDatePreset.valueOf(datePresetName) }.getOrDefault(HistoryDatePreset.ALL)
    }

    val filterState = remember(categoryFilter, scopeAll, sortOrder, datePreset, customFrom, customTo) {
        HistoryFilterState(
            category = categoryFilter,
            scopeAll = scopeAll,
            sort = sortOrder,
            datePreset = datePreset,
            customFrom = customFrom,
            customTo = customTo
        )
    }

    var shown by rememberSaveable { mutableIntStateOf(PAGE_SIZE) }
    var lastFilterKey by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(pendingPreset) {
        val preset = pendingPreset ?: return@LaunchedEffect
        categoryFilterName = preset.category.name
        scopeAll = preset.scopeAll
        sortOrderName = preset.sort.name
        datePresetName = HistoryDatePreset.CUSTOM.name
        customFrom = preset.fromEpochDay
        customTo = preset.toEpochDay
        shown = PAGE_SIZE
        if (!preset.scopeAll && preset.vehicleId != null) {
            vm.selectVehicle(preset.vehicleId)
        }
        onConsumePreset()
    }

    val filterKey = "${filterState.category.name}|${filterState.scopeAll}|${filterState.sort.name}|${filterState.datePreset.name}|${filterState.customFrom}|${filterState.customTo}|${vehicle?.id}"
    LaunchedEffect(filterKey) {
        if (lastFilterKey.isNotEmpty() && lastFilterKey != filterKey) {
            shown = PAGE_SIZE
        }
        lastFilterKey = filterKey
    }

    val today = remember { LocalDate.now() }
    val visible = remember(allEntries, vehicle?.id, filterState, today) {
        HistoryFilterEngine.apply(
            allEntries = allEntries,
            activeVehicleId = vehicle?.id,
            state = filterState,
            today = today
        )
    }
    val isExpanded = LocalWindowWidthClass.current == WindowWidthClass.Expanded
    val isEn = LocalAppLanguage.current == AppLanguage.EN
    var selectedEntryId by rememberSaveable { mutableStateOf<Long?>(null) }
    val selectedEntry = remember(visible, selectedEntryId) {
        visible.firstOrNull { it.id == selectedEntryId } ?: visible.firstOrNull()
    }

    val resetAllFilters: () -> Unit = {
        categoryFilterName = HistoryCategoryFilter.ALL.name
        scopeAll = false
        sortOrderName = HistorySortOrder.NEWEST.name
        datePresetName = HistoryDatePreset.ALL.name
        customFrom = null
        customTo = null
        shown = PAGE_SIZE
    }

    val activeFilterSummary = remember(filterState, isEn) {
        buildList {
            if (filterState.datePreset != HistoryDatePreset.ALL) {
                val dateLabel = if (filterState.datePreset == HistoryDatePreset.CUSTOM &&
                    filterState.customFrom != null && filterState.customTo != null
                ) {
                    "${DateUtils.formatDate(filterState.customFrom)} – ${DateUtils.formatDate(filterState.customTo)}"
                } else {
                    filterState.datePreset.label(isEn)
                }
                add(dateLabel)
            }
            if (filterState.sort != HistorySortOrder.NEWEST) add(filterState.sort.label(isEn))
        }
    }

    val odometerForVehicle: (Long) -> Long? = { vId ->
        allEntries.asSequence().filter { it.vehicleId == vId }.mapNotNull { it.odometer }.maxOrNull()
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
                                odometerFor = { veh -> odometerForVehicle(veh.id) },
                                onSelect = { scopeAll = false; vm.selectVehicle(it) },
                                onAddVehicle = onAddVehicle,
                                onEditVehicle = onEditVehicle,
                                allVehiclesSelected = scopeAll,
                                onSelectAllVehicles = { scopeAll = true },
                                expanded = selectorExpanded,
                                onExpandedChange = { selectorExpanded = it }
                            )
                        }
                    }
                    item {
                        HistoryFiltersBar(
                            filterState = filterState,
                            isEn = isEn,
                            onOpenFilters = openFiltersSheet,
                            onSelectCategory = { categoryFilterName = it.name }
                        )
                    }
                    item {
                        val heroInk = MaterialTheme.colorScheme.onPrimaryContainer
                        val heroMuted = heroInk.copy(alpha = 0.78f)
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = MaterialTheme.shapes.extraLarge,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Text(tr("WIDOCZNE WPISY", "VISIBLE ENTRIES"), style = MaterialTheme.typography.labelSmall, color = heroMuted)
                                        Text(visible.size.toString(), style = MaterialTheme.typography.titleLarge, color = heroInk)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(tr("ŁĄCZNE KOSZTY", "TOTAL COST"), style = MaterialTheme.typography.labelSmall, color = heroMuted)
                                        Text(DateUtils.formatMoney(visible.sumOf { it.cost }), style = MaterialTheme.typography.titleLarge, color = heroInk)
                                    }
                                }
                                if (activeFilterSummary.isNotEmpty()) {
                                    Text(
                                        text = activeFilterSummary.joinToString(" · "),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = heroMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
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
                            val entryVehicle = vehicleById[entry.vehicleId] ?: vehicle
                            val source = entryVehicle?.sources?.firstOrNull { it.id == entry.refueling?.sourceId }
                            val isSelected = entry.id == selectedEntry?.id
                            EntryRow(
                                entry = entry,
                                sourceLabel = source?.kind?.shortLabel,
                                onClick = { selectedEntryId = entry.id },
                                consumption = consumptionMap[entry.id]?.consumption,
                                unit = source?.kind?.unit ?: "l",
                                vehicleBadge = if (scopeAll) entryVehicle?.let { "${it.displayName} · ${it.plate}" } else null,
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
                        val entryVehicle = vehicleById[selectedEntry.vehicleId] ?: vehicle
                        val source = entryVehicle?.sources?.firstOrNull { it.id == selectedEntry.refueling?.sourceId }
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
                        odometerFor = { veh -> odometerForVehicle(veh.id) },
                        onSelect = { scopeAll = false; vm.selectVehicle(it) },
                        onAddVehicle = onAddVehicle,
                        onEditVehicle = onEditVehicle,
                        allVehiclesSelected = scopeAll,
                        onSelectAllVehicles = { scopeAll = true },
                        expanded = selectorExpanded,
                        onExpandedChange = { selectorExpanded = it }
                    )
                }
            }
            item {
                HistoryFiltersBar(
                    filterState = filterState,
                    isEn = isEn,
                    onOpenFilters = openFiltersSheet,
                    onSelectCategory = { categoryFilterName = it.name }
                )
            }
            item {
                val heroInk = MaterialTheme.colorScheme.onPrimaryContainer
                val heroMuted = heroInk.copy(alpha = 0.78f)
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.extraLarge,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(tr("WIDOCZNE WPISY", "VISIBLE ENTRIES"), style = MaterialTheme.typography.labelSmall, color = heroMuted)
                                Text(visible.size.toString(), style = MaterialTheme.typography.titleLarge, color = heroInk)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(tr("ŁĄCZNE KOSZTY", "TOTAL COST"), style = MaterialTheme.typography.labelSmall, color = heroMuted)
                                Text(DateUtils.formatMoney(visible.sumOf { it.cost }), style = MaterialTheme.typography.titleLarge, color = heroInk)
                            }
                        }
                        if (activeFilterSummary.isNotEmpty()) {
                            Text(
                                text = activeFilterSummary.joinToString(" · "),
                                style = MaterialTheme.typography.labelMedium,
                                color = heroMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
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
                    val entryVehicle = vehicleById[entry.vehicleId] ?: vehicle
                    val source = entryVehicle?.sources?.firstOrNull { it.id == entry.refueling?.sourceId }
                    EntryRow(
                        entry = entry,
                        sourceLabel = source?.kind?.shortLabel,
                        onClick = { onEditEntry(entry) },
                        consumption = consumptionMap[entry.id]?.consumption,
                        unit = source?.kind?.unit ?: "l",
                        vehicleBadge = if (scopeAll) entryVehicle?.let { "${it.displayName} · ${it.plate}" } else null,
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
        }
    }

    if (showFiltersSheet) {
        val filterSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val closeFiltersSheet: () -> Unit = {
            if (reduceMotion) {
                showFiltersSheet = false
            } else {
                scope.launch { filterSheetState.hide() }.invokeOnCompletion {
                    if (!filterSheetState.isVisible) {
                        showFiltersSheet = false
                    }
                }
            }
        }
        ModalBottomSheet(
            onDismissRequest = { showFiltersSheet = false },
            sheetState = filterSheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            HistoryFilterSheetContent(
                initialSort = sortOrder,
                initialDatePreset = datePreset,
                initialCustomFrom = customFrom,
                initialCustomTo = customTo,
                isEn = isEn,
                onDismiss = closeFiltersSheet,
                onReset = {
                    sortOrderName = HistorySortOrder.NEWEST.name
                    datePresetName = HistoryDatePreset.ALL.name
                    customFrom = null
                    customTo = null
                    closeFiltersSheet()
                },
                onApply = { newSort, newPreset, newFrom, newTo ->
                    sortOrderName = newSort.name
                    datePresetName = newPreset.name
                    customFrom = newFrom
                    customTo = newTo
                    closeFiltersSheet()
                }
            )
        }
    }
}

@Composable
private fun HistoryFiltersBar(
    filterState: HistoryFilterState,
    isEn: Boolean,
    onOpenFilters: () -> Unit,
    onSelectCategory: (HistoryCategoryFilter) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .tutorialTarget("target_history_filters"),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val advCount = filterState.activeAdvancedCount
        FilterChip(
            selected = advCount > 0,
            onClick = onOpenFilters,
            leadingIcon = {
                Icon(
                    painterResource(MotoIcons.DateRange),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            },
            label = {
                Text(
                    if (advCount > 0) tr("Filtry ($advCount)", "Filters ($advCount)")
                    else tr("Filtry", "Filters")
                )
            },
            shape = CircleShape,
            colors = FilterChipDefaults.filterChipColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                labelColor = MaterialTheme.colorScheme.onSurface,
                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
        )
        HistoryCategoryFilter.entries.forEach { category ->
            val selected = filterState.category == category
            FilterChip(
                selected = selected,
                onClick = { onSelectCategory(category) },
                label = { Text(category.label(isEn)) },
                leadingIcon = if (selected) ({
                    Icon(
                        painterResource(MotoIcons.Check),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }) else null,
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun HistoryFilterSheetContent(
    initialSort: HistorySortOrder,
    initialDatePreset: HistoryDatePreset,
    initialCustomFrom: Long?,
    initialCustomTo: Long?,
    isEn: Boolean,
    onDismiss: () -> Unit,
    onReset: () -> Unit,
    onApply: (HistorySortOrder, HistoryDatePreset, Long?, Long?) -> Unit
) {
    var draftSortName by rememberSaveable { mutableStateOf(initialSort.name) }
    var draftDatePresetName by rememberSaveable { mutableStateOf(initialDatePreset.name) }
    var draftFrom by rememberSaveable { mutableStateOf(initialCustomFrom) }
    var draftTo by rememberSaveable { mutableStateOf(initialCustomTo) }
    var showDatePicker by remember { mutableStateOf(false) }

    val draftSort = remember(draftSortName) {
        runCatching { HistorySortOrder.valueOf(draftSortName) }.getOrDefault(HistorySortOrder.NEWEST)
    }
    val draftDatePreset = remember(draftDatePresetName) {
        runCatching { HistoryDatePreset.valueOf(draftDatePresetName) }.getOrDefault(HistoryDatePreset.ALL)
    }

    val reduceMotion = LocalAccessibilitySettings.current.reduceMotion
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .then(if (reduceMotion) Modifier else Modifier.animateContentSize())
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                tr("Filtry historii", "History filters"),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onDismiss) { Text(tr("Zamknij", "Close")) }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(tr("Sortowanie", "Sort by"), style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HistorySortOrder.entries.forEach { order ->
                    val selected = draftSort == order
                    FilterChip(
                        selected = selected,
                        onClick = { draftSortName = order.name },
                        label = { Text(order.label(isEn)) },
                        leadingIcon = if (selected) ({
                            Icon(painterResource(MotoIcons.Check), contentDescription = null, modifier = Modifier.size(16.dp))
                        }) else null,
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(tr("Zakres dat", "Date range"), style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HistoryDatePreset.entries.forEach { preset ->
                    val selected = draftDatePreset == preset
                    FilterChip(
                        selected = selected,
                        onClick = {
                            draftDatePresetName = preset.name
                            if (preset == HistoryDatePreset.CUSTOM && draftFrom == null && draftTo == null) {
                                showDatePicker = true
                            }
                        },
                        label = { Text(preset.label(isEn)) },
                        leadingIcon = if (selected) ({
                            Icon(painterResource(MotoIcons.Check), contentDescription = null, modifier = Modifier.size(16.dp))
                        }) else null,
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
            if (draftDatePreset == HistoryDatePreset.CUSTOM) {
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(painterResource(MotoIcons.DateRange), contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    val text = if (draftFrom != null && draftTo != null) {
                        "${DateUtils.formatDate(draftFrom!!)} – ${DateUtils.formatDate(draftTo!!)}"
                    } else {
                        tr("Wybierz daty od – do", "Pick start – end dates")
                    }
                    Text(text)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onReset,
                modifier = Modifier.weight(1f)
            ) {
                Text(tr("Resetuj", "Reset"))
            }
            Button(
                onClick = {
                    val effectivePreset = if (draftDatePreset == HistoryDatePreset.CUSTOM && (draftFrom == null || draftTo == null)) {
                        HistoryDatePreset.ALL
                    } else {
                        draftDatePreset
                    }
                    onApply(draftSort, effectivePreset, draftFrom, draftTo)
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(tr("Zastosuj", "Apply"))
            }
        }
    }

    if (showDatePicker) {
        MotoLogDateRangeDialog(
            initialFromEpochDay = draftFrom,
            initialToEpochDay = draftTo,
            onDismiss = { showDatePicker = false },
            onConfirm = { from, to ->
                draftFrom = from
                draftTo = to
                showDatePicker = false
            }
        )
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
                    DetailLine(tr("Średnie zużycie", "Avg. consumption"), String.format(locale, "%.1f %s/100 km", it, unit))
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
