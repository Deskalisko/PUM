package pl.kuras.motolog.ui.screen

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.annotation.DrawableRes
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pl.kuras.motolog.common.DateUtils
import pl.kuras.motolog.data.local.RefuelingPoint
import pl.kuras.motolog.domain.logic.AnalyticsMonthBreakdown
import pl.kuras.motolog.domain.logic.AnalyticsPeriod
import pl.kuras.motolog.ui.icons.MotoIcons
import pl.kuras.motolog.domain.logic.ConsumptionCalculator
import pl.kuras.motolog.domain.logic.ConsumptionSegmentCalculator
import pl.kuras.motolog.domain.logic.ForecastCalculator
import pl.kuras.motolog.domain.logic.HistoryCategoryFilter
import pl.kuras.motolog.domain.logic.HistoryFilterPreset
import pl.kuras.motolog.domain.logic.HistorySortOrder
import pl.kuras.motolog.domain.logic.RecurrenceSchedule
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.domain.model.Vehicle
import pl.kuras.motolog.ui.AppViewModel
import pl.kuras.motolog.ui.components.GlowSurface
import pl.kuras.motolog.ui.components.MotoLogDateRangeDialog
import pl.kuras.motolog.ui.components.OutlineActionButton
import pl.kuras.motolog.ui.components.PrimaryButton
import pl.kuras.motolog.ui.components.LocalWindowWidthClass
import pl.kuras.motolog.ui.components.VehicleSelector
import pl.kuras.motolog.ui.components.WindowWidthClass
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.LocalAccessibilitySettings
import pl.kuras.motolog.ui.i18n.LocalAppLanguage
import pl.kuras.motolog.ui.i18n.appLocale
import pl.kuras.motolog.ui.i18n.tr
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

private val PL = Locale("pl", "PL")

private data class ChartBar(
    val label: String,
    val display: String,
    val value: Double,
    val startEpoch: Long? = null,
    val endEpoch: Long? = null,
    val isSingleMonth: Boolean = true,
    val entryId: Long? = null
)

private data class PlannedItem(val name: String, val vehicleName: String, val date: LocalDate, val cost: Long)

private data class VehicleComparison(val vehicle: Vehicle, val total: Long, val perKm: Double?, val km: Long)

private fun fuelKindOrder(kind: FuelKind): Int = when (kind) {
    FuelKind.ELECTRIC -> 0
    FuelKind.PETROL_95, FuelKind.PETROL_98 -> 1
    FuelKind.DIESEL -> 2
    FuelKind.LPG -> 3
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    vm: AppViewModel,
    onAddVehicle: () -> Unit = {},
    onEditVehicle: (Long) -> Unit = {},
    onDrillDownToHistory: (HistoryFilterPreset) -> Unit = {},
    onEditEntry: (Entry) -> Unit = {}
) {
    val vehicles by vm.vehicles.collectAsStateWithLifecycle()
    val allEntries by vm.allEntries.collectAsStateWithLifecycle()
    val active by vm.activeVehicle.collectAsStateWithLifecycle()

    
    var scopeAll by rememberSaveable { mutableStateOf(false) }
    var rangeMode by rememberSaveable { mutableIntStateOf(6) }
    var customFrom by rememberSaveable { mutableStateOf<Long?>(null) }
    var selectedConsumptionEntryId by rememberSaveable { mutableStateOf<Long?>(null) }
    var customTo by rememberSaveable { mutableStateOf<Long?>(null) }
    var showCustom by rememberSaveable { mutableStateOf(false) }
    var sourceIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedBarStart by rememberSaveable { mutableStateOf<Long?>(null) }
    var selectedBarEnd by rememberSaveable { mutableStateOf<Long?>(null) }
    var selectedBarIsMonth by rememberSaveable { mutableStateOf(true) }

    val handleBarClick: (ChartBar) -> Unit = { bar ->
        if (bar.startEpoch != null && bar.endEpoch != null) {
            selectedBarStart = bar.startEpoch
            selectedBarEnd = bar.endEpoch
            selectedBarIsMonth = bar.isSingleMonth
        }
    }

    val isEn = LocalAppLanguage.current == AppLanguage.EN
    val locale = appLocale()
    val today = LocalDate.now()
    val scoped = remember(allEntries, scopeAll, active) {
        if (scopeAll || active == null) allEntries else allEntries.filter { it.vehicleId == active!!.id }
    }

    val (start, end) = remember(today, rangeMode, customFrom, customTo) {
        AnalyticsPeriod.resolve(today, rangeMode, customFrom, customTo)
    }

    val periodEntries = remember(scoped, start, end) {
        scoped.filter { entry ->
            val date = LocalDate.ofEpochDay(entry.date)
            !date.isBefore(start) && !date.isAfter(end)
        }
    }

    val vehicleById = remember(vehicles) { vehicles.associateBy { it.id } }
    val forecast = remember(scoped, today, start, end) { ForecastCalculator.compute(scoped, today, start, end) }
    val nextMonth = today.plusMonths(1)
    val nextMonthStart = nextMonth.withDayOfMonth(1)
    val nextMonthEnd = nextMonthStart.plusMonths(1)
    val nextMonthLabel = nextMonth.month.getDisplayName(TextStyle.FULL_STANDALONE, locale) + " " + nextMonth.year

    val fallbackExpenseName = tr("Wydatek", "Expense")
    val fallbackVehicleName = tr("Pojazd", "Vehicle")
    val plannedItems = remember(scoped, nextMonthStart, nextMonthEnd, fallbackExpenseName, fallbackVehicleName) {
        RecurrenceSchedule.activeForForecast(scoped).flatMap { entry ->
            RecurrenceSchedule.occurrencesInRange(entry, nextMonthStart, nextMonthEnd).map { date ->
                PlannedItem(
                    name = entry.expense?.name ?: fallbackExpenseName,
                    vehicleName = vehicleById[entry.vehicleId]?.displayName ?: fallbackVehicleName,
                    date = date,
                    cost = entry.cost
                )
            }
        }.sortedBy { it.date }
    }

    val allEntriesByVehicle = remember(allEntries, vehicles, today, start, end) {
        vehicles.map { vehicle ->
            val entries = allEntries.filter { it.vehicleId == vehicle.id }
            vehicle to ForecastCalculator.compute(entries, today, start, end)
        }
    }

    val periodTotal = periodEntries.sumOf { it.cost }
    val monthCount = when {
        rangeMode == 0 -> maxOf(1, ChronoUnit.DAYS.between(start, end).toDouble().div(30.0).toInt())
        else -> rangeMode
    }
    val periodStartEpoch = start.toEpochDay()
    val periodEndEpoch = end.toEpochDay()

    val bars = remember(periodEntries, rangeMode, periodStartEpoch, periodEndEpoch) {
        buildBars(periodEntries, start, end, rangeMode, periodStartEpoch, periodEndEpoch)
    }

    val currentMonthKey = DateUtils.currentMonthKey()
    val currentMonthEntries = scoped.filter { DateUtils.monthKey(it.date) == currentMonthKey }
    val currentMonthCost = currentMonthEntries.sumOf { it.cost }
    val previousMonth = today.minusMonths(1)
    val previousMonthKey = String.format(Locale.ROOT, "%04d-%02d", previousMonth.year, previousMonth.monthValue)
    val previousMonthCost = scoped.filter { DateUtils.monthKey(it.date) == previousMonthKey }.sumOf { it.cost }
    val monthDiff = if (previousMonthCost > 0) ((currentMonthCost - previousMonthCost) * 100 / previousMonthCost).toInt() else 0
    val avgPerEntry = if (currentMonthEntries.isEmpty()) 0L else currentMonthCost / currentMonthEntries.size
    val maxEntryCost = currentMonthEntries.maxOfOrNull { it.cost } ?: 1L

    
    
    val fuelKindOptions = remember(scopeAll, vehicles, active) {
        if (scopeAll) {
            vehicles.flatMap { it.sources }.map { it.kind }.distinct().sortedBy(::fuelKindOrder)
        } else {
            active?.sources?.map { it.kind }?.distinct() ?: emptyList()
        }
    }
    LaunchedEffect(scopeAll, fuelKindOptions) {
        if (sourceIndex !in fuelKindOptions.indices) sourceIndex = 0
    }
    val selectedKind = fuelKindOptions.getOrNull(sourceIndex) ?: fuelKindOptions.firstOrNull()
    val fuelPoints = remember(scoped, selectedKind, scopeAll, active, vehicles) {
        
        
        val points = scoped.sortedBy { it.date }.mapNotNull { entry ->
            val ref = entry.refueling ?: return@mapNotNull null
            val kind = vehicles.firstOrNull { it.id == entry.vehicleId }
                ?.sources?.firstOrNull { it.id == ref.sourceId }?.kind
            val matches = if (scopeAll) {
                selectedKind != null && kind == selectedKind
            } else {
                entry.vehicleId == active?.id && kind == selectedKind
            }
            if (!matches) return@mapNotNull null
            val odometer = entry.odometer ?: return@mapNotNull null
            RefuelingPoint(entry.id, entry.date, odometer, ref.amount, ref.full, ref.skippedPrevious)
        }
        ConsumptionCalculator.compute(points)
    }
    val fuelBars = remember(fuelPoints, periodEntries, locale) {
        val allowedIds = periodEntries.map { it.id }.toSet()
        fuelPoints.points
            .filter { it.entryId in allowedIds }
            .map { point ->
                val date = LocalDate.ofEpochDay(point.date)
                ChartBar(
                    label = date.format(DateTimeFormatter.ofPattern("MM-dd", locale)),
                    display = String.format(locale, "%.1f", point.consumption),
                    value = point.consumption,
                    entryId = point.entryId
                )
            }
    }
    val fuelAverage = remember(fuelPoints, periodEntries) {
        val allowedIds = periodEntries.map { it.id }.toSet()
        val values = fuelPoints.points.filter { it.entryId in allowedIds }.map { it.consumption }
        if (values.isEmpty()) null else values.average()
    }

    val fuelCost = periodEntries.filter { it.refueling != null }.sumOf { it.cost }
    val otherCost = periodTotal - fuelCost
    val refuelCount = periodEntries.count { it.refueling != null }
    val expenseCount = periodEntries.count { it.expense != null }

    val comparison = remember(vehicles, periodEntries) {
        vehicles.map { vehicle ->
            val entries = periodEntries.filter { it.vehicleId == vehicle.id }
            val total = entries.sumOf { it.cost }
            val odometers = entries.mapNotNull { it.odometer }
            val km = if (odometers.size >= 2) {
                odometers.max() - odometers.min()
            } else {
                val maxOdo = odometers.maxOrNull() ?: 0L
                (maxOdo - vehicle.initialOdometer).coerceAtLeast(0L)
            }
            VehicleComparison(vehicle, total, if (km > 0) total / 100.0 / (km / 100.0) else null, km)
        }
    }

    val isExpanded = LocalWindowWidthClass.current == WindowWidthClass.Expanded

    GlowSurface {
        if (isExpanded) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.weight(0.55f)) {
                        active?.let { current ->
                            VehicleSelector(
                                vehicles = vehicles,
                                active = current,
                                odometerFor = { vehicle ->
                                    if (vehicle.id == current.id) allEntries.filter { it.vehicleId == current.id }.mapNotNull { it.odometer }.maxOrNull()
                                    else allEntries.filter { it.vehicleId == vehicle.id }.mapNotNull { it.odometer }.maxOrNull()
                                },
                                onSelect = { vm.selectVehicle(it) },
                                onAddVehicle = onAddVehicle,
                                onEditVehicle = onEditVehicle
                            )
                        }
                    }
                    Box(Modifier.weight(0.45f)) {
                        AnalyticsScopeSelector(
                            vehicleName = active?.displayName ?: tr("Pojazd", "Vehicle"),
                            scopeAll = scopeAll,
                            onScopeChange = { scopeAll = it }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier.weight(0.48f).fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            AnalyticsMonthSummaryCard(currentMonthCost, monthDiff, avgPerEntry, maxEntryCost)
                        }
                        item {
                            Text(tr("Prognoza na ", "Forecast for ") + nextMonthLabel, style = MaterialTheme.typography.titleMedium)
                        }
                        item {
                            AnalyticsForecastHeroCard(forecast)
                        }
                        item {
                            AnalyticsForecastTilesRow(forecast)
                        }
                        item {
                            AnalyticsPlannedItemsCard(plannedItems, scopeAll, allEntriesByVehicle)
                        }
                        item {
                            AnalyticsCategoriesCard(periodTotal, fuelCost, periodEntries)
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(0.52f).fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            AnalyticsCostOverTimeCard(
                                rangeMode = rangeMode,
                                onSelectRange = { rangeMode = it },
                                onOpenCustom = { showCustom = true },
                                customFrom = customFrom,
                                customTo = customTo,
                                bars = bars,
                                periodTotal = periodTotal,
                                monthCount = monthCount,
                                onBarClick = handleBarClick
                            )
                        }
                        if (!scopeAll) {
                            item {
                                AnalyticsFuelUsageCard(
                                    selectedKind = selectedKind,
                                    fuelAverage = fuelAverage,
                                    fuelKindOptions = fuelKindOptions,
                                    onSelectSource = { sourceIndex = it },
                                    fuelBars = fuelBars,
                                    onBarClick = { bar -> selectedConsumptionEntryId = bar.entryId }
                                )
                            }
                        }
                        if (vehicles.size > 1) {
                            item {
                                AnalyticsComparisonCard(comparison, active?.id)
                            }
                        }
                        item {
                            AnalyticsBottomTiles(fuelCost, otherCost, refuelCount, expenseCount)
                        }
                    }
                }
            }
        } else {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                active?.let { current ->
                    VehicleSelector(
                        vehicles = vehicles,
                        active = current,
                        odometerFor = { vehicle ->
                            if (vehicle.id == current.id) allEntries.filter { it.vehicleId == current.id }.mapNotNull { it.odometer }.maxOrNull()
                            else allEntries.filter { it.vehicleId == vehicle.id }.mapNotNull { it.odometer }.maxOrNull()
                        },
                        onSelect = { vm.selectVehicle(it) },
                        onAddVehicle = onAddVehicle,
                        onEditVehicle = onEditVehicle
                    )
                }
            }
            item {
                AnalyticsScopeSelector(
                    vehicleName = active?.displayName ?: tr("Pojazd", "Vehicle"),
                    scopeAll = scopeAll,
                    onScopeChange = { scopeAll = it }
                )
            }
            item {
                AnalyticsMonthSummaryCard(currentMonthCost, monthDiff, avgPerEntry, maxEntryCost)
            }
            item {
                Text(tr("Prognoza na ", "Forecast for ") + nextMonthLabel, style = MaterialTheme.typography.titleMedium)
            }
            item {
                AnalyticsForecastHeroCard(forecast)
            }
            item {
                AnalyticsForecastTilesRow(forecast)
            }
            item {
                AnalyticsPlannedItemsCard(plannedItems, scopeAll, allEntriesByVehicle)
            }
            item {
                AnalyticsCostOverTimeCard(
                    rangeMode = rangeMode,
                    onSelectRange = { rangeMode = it },
                    onOpenCustom = { showCustom = true },
                    customFrom = customFrom,
                    customTo = customTo,
                    bars = bars,
                    periodTotal = periodTotal,
                    monthCount = monthCount,
                    onBarClick = handleBarClick
                )
            }
            item {
                if (!scopeAll) {
                    AnalyticsFuelUsageCard(
                        selectedKind = selectedKind,
                        fuelAverage = fuelAverage,
                        fuelKindOptions = fuelKindOptions,
                        onSelectSource = { sourceIndex = it },
                        fuelBars = fuelBars,
                        onBarClick = { bar -> selectedConsumptionEntryId = bar.entryId }
                    )
                }
            }
            item {
                AnalyticsCategoriesCard(periodTotal, fuelCost, periodEntries)
            }
            if (vehicles.size > 1) {
                item {
                    AnalyticsComparisonCard(comparison, active?.id)
                }
            }
            item {
                AnalyticsBottomTiles(fuelCost, otherCost, refuelCount, expenseCount)
            }
        }
        }
    }

    if (showCustom) {
        ModalBottomSheet(
            onDismissRequest = { showCustom = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            CustomRangeSheet(
                initialFrom = customFrom,
                initialTo = customTo,
                onDismiss = { showCustom = false },
                onApply = { from, to ->
                    customFrom = from
                    customTo = to
                    rangeMode = 0
                    showCustom = false
                }
            )
        }
    }

    val barStart = selectedBarStart
    val barEnd = selectedBarEnd
    if (barStart != null && barEnd != null) {
        val breakdown = remember(scoped, vehicles, barStart, barEnd, selectedBarIsMonth) {
            AnalyticsMonthBreakdown.compute(
                scopedEntries = scoped,
                vehicles = vehicles,
                startEpoch = barStart,
                endEpoch = barEnd,
                isSingleMonth = selectedBarIsMonth
            )
        }
        val title = remember(barStart, barEnd, selectedBarIsMonth, locale) {
            if (selectedBarIsMonth) {
                val monthDate = LocalDate.ofEpochDay(barStart)
                val monthName = monthDate.month.getDisplayName(TextStyle.FULL_STANDALONE, locale)
                    .replaceFirstChar { it.titlecase(locale) }
                "$monthName ${monthDate.year}"
            } else {
                DateUtils.formatDate(barStart)
            }
        }
        val closeSheet = {
            selectedBarStart = null
            selectedBarEnd = null
        }
        AnalyticsMonthDetailOverlay(
            period = AnalyticsBarPeriod(
                startEpoch = barStart,
                endEpoch = barEnd,
                isSingleMonth = selectedBarIsMonth,
                title = title
            ),
            breakdown = breakdown,
            scopeAll = scopeAll,
            onDismiss = closeSheet,
            onSelectCategory = { category ->
                closeSheet()
                onDrillDownToHistory(
                    HistoryFilterPreset(
                        category = category,
                        scopeAll = scopeAll,
                        vehicleId = active?.id,
                        sort = HistorySortOrder.COST_DESC,
                        fromEpochDay = barStart,
                        toEpochDay = barEnd
                    )
                )
            },
            onSelectVehicle = { vehicleId ->
                closeSheet()
                onDrillDownToHistory(
                    HistoryFilterPreset(
                        category = HistoryCategoryFilter.ALL,
                        scopeAll = false,
                        vehicleId = vehicleId,
                        sort = HistorySortOrder.COST_DESC,
                        fromEpochDay = barStart,
                        toEpochDay = barEnd
                    )
                )
            },
            onViewAll = {
                closeSheet()
                onDrillDownToHistory(
                    HistoryFilterPreset(
                        category = HistoryCategoryFilter.ALL,
                        scopeAll = scopeAll,
                        vehicleId = active?.id,
                        sort = HistorySortOrder.COST_DESC,
                        fromEpochDay = barStart,
                        toEpochDay = barEnd
                    )
                )
            }
        )
    }

    val selConsumptionId = selectedConsumptionEntryId
    val selVehicle = active
    if (selConsumptionId != null && selVehicle != null && !scopeAll) {
        val selPoint = fuelPoints.points.firstOrNull { it.entryId == selConsumptionId }
        val detail = remember(selPoint, selVehicle, allEntries) {
            if (selPoint == null) null
            else ConsumptionSegmentCalculator.build(
                vehicle = selVehicle,
                vehicleEntries = allEntries.filter { it.vehicleId == selVehicle.id },
                point = selPoint
            )
        }
        if (detail != null) {
            AnalyticsConsumptionDetailOverlay(
                detail = detail,
                onDismiss = { selectedConsumptionEntryId = null },
                onEditEntry = { entry ->
                    selectedConsumptionEntryId = null
                    onEditEntry(entry)
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AnalyticsScopeSelector(
    vehicleName: String,
    scopeAll: Boolean,
    onScopeChange: (Boolean) -> Unit
) {
    val scopeOptions = listOf(vehicleName, tr("Wszystkie pojazdy", "All vehicles"))
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        scopeOptions.forEachIndexed { index, label ->
            SegmentedButton(
                selected = if (index == 0) !scopeAll else scopeAll,
                onClick = { onScopeChange(index == 1) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = scopeOptions.size),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            )
        }
    }
}

@Composable
internal fun AnalyticsMonthSummaryCard(
    currentMonthCost: Long,
    monthDiff: Int,
    avgPerEntry: Long,
    maxEntryCost: Long
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), shape = MaterialTheme.shapes.large) {
        Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(tr("KOSZTY W TYM MIESIĄCU", "SPEND THIS MONTH"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text(DateUtils.formatMoney(currentMonthCost), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painterResource(if (monthDiff >= 0) MotoIcons.ArrowUpward else MotoIcons.ArrowDownward),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        " " + kotlin.math.abs(monthDiff) + tr("% względem poprzedniego", "% vs previous month"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Box(Modifier.size(82.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { (avgPerEntry.toFloat() / maxEntryCost.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier.size(82.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f),
                    strokeWidth = 8.dp
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        (avgPerEntry / 100).toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(tr("zł / wpis", "PLN / entry"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
    }
}

@Composable
internal fun AnalyticsForecastHeroCard(forecast: ForecastCalculator.Forecast) {
    val heroInk = MaterialTheme.colorScheme.onPrimaryContainer
    val heroMuted = heroInk.copy(alpha = 0.78f)
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = MaterialTheme.shapes.extraLarge,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(tr("SZACOWANE WYDATKI", "ESTIMATED SPEND"), style = MaterialTheme.typography.labelSmall, color = heroMuted)
                Text(DateUtils.formatMoney(forecast.totalGrosze), style = MaterialTheme.typography.displaySmall, color = heroInk)
                Text(tr("paliwo + zaplanowane terminy", "fuel + planned due dates"), style = MaterialTheme.typography.bodySmall, color = heroMuted)
            }
            Box(Modifier.size(86.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { forecast.plannedPercent / 100f },
                    modifier = Modifier.size(86.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = heroInk.copy(alpha = 0.16f),
                    strokeWidth = 8.dp
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(forecast.plannedPercent.toString() + "%", style = MaterialTheme.typography.titleSmall, color = heroInk)
                    Text(tr("planowane", "planned"), style = MaterialTheme.typography.labelSmall, color = heroMuted)
                }
            }
        }
    }
}

@Composable
private fun AnalyticsForecastTilesRow(forecast: ForecastCalculator.Forecast) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        ForecastTile(
            label = tr("ŚREDNIA PALIWA · WYBRANY OKRES", "FUEL AVG · SELECTED PERIOD"),
            value = if (forecast.hasRecentFuel) DateUtils.formatMoney(forecast.fuelGrosze) else tr("Nie zanotowano żadnego tankowania", "No refuelings recorded"),
            iconRes = MotoIcons.LocalGasStation,
            modifier = Modifier.weight(1f),
            isPlaceholderValue = !forecast.hasRecentFuel
        )
        ForecastTile(
            label = tr("POLISY, SERWISY I PRZEGLĄDY", "POLICIES, SERVICES & INSPECTIONS"),
            value = DateUtils.formatMoney(forecast.plannedGrosze),
            iconRes = MotoIcons.Shield,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun AnalyticsPlannedItemsCard(
    plannedItems: List<PlannedItem>,
    scopeAll: Boolean,
    allEntriesByVehicle: List<Pair<Vehicle, ForecastCalculator.Forecast>>
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer), shape = MaterialTheme.shapes.large) {
        Column(Modifier.padding(16.dp)) {
            if (plannedItems.isEmpty()) {
                Text(
                    tr("Brak zaplanowanych wydatków w kolejnym miesiącu.", "No planned expenses next month."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                plannedItems.forEachIndexed { index, item ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(item.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                item.vehicleName + " · " + DateUtils.formatDate(item.date.toEpochDay()),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(DateUtils.formatMoney(item.cost), style = MaterialTheme.typography.titleSmall)
                    }
                    if (index != plannedItems.lastIndex) HorizontalDivider()
                }
            }
            if (scopeAll && allEntriesByVehicle.any { it.second.totalGrosze > 0 }) {
                Spacer(Modifier.height(12.dp))
                Text(tr("PROGNOZA ŁĄCZNIE", "TOTAL FORECAST"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                allEntriesByVehicle.forEach { (vehicle, vehicleForecast) ->
                    if (vehicleForecast.totalGrosze > 0) {
                        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(36.dp).clip(MaterialTheme.shapes.small)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(painterResource(MotoIcons.DirectionsCar), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(vehicle.displayName, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Text(DateUtils.formatMoney(vehicleForecast.totalGrosze), style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalyticsCostOverTimeCard(
    rangeMode: Int,
    onSelectRange: (Int) -> Unit,
    onOpenCustom: () -> Unit,
    customFrom: Long?,
    customTo: Long?,
    bars: List<ChartBar>,
    periodTotal: Long,
    monthCount: Int,
    onBarClick: (ChartBar) -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer), shape = MaterialTheme.shapes.large) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Koszty w czasie", "Costs over time"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(rangeLabel(rangeMode, customFrom, customTo, LocalAppLanguage.current == AppLanguage.EN), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(3, 6, 12).forEach { months ->
                    FilterChip(
                        selected = rangeMode == months,
                        onClick = { onSelectRange(months) },
                        label = { Text(months.toString() + tr(" mies.", " mos.")) },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            labelColor = MaterialTheme.colorScheme.onSurface,
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
                FilterChip(
                    selected = rangeMode == 0,
                    onClick = onOpenCustom,
                    label = { Text(tr("Własny", "Custom")) },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        labelColor = MaterialTheme.colorScheme.onSurface,
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
            Spacer(Modifier.height(14.dp))
            if (bars.isEmpty()) {
                Text(
                    tr("Brak wpisów w wybranym zakresie.", "No entries in the selected range."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                ScrollableBars(
                    bars = bars,
                    highlightLast = true,
                    highlightColor = MaterialTheme.colorScheme.primary,
                    onBarClick = onBarClick
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    tr("Dotknij słupek, aby zobaczyć szczegóły miesiąca", "Tap a bar to see month details"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                SummaryCell(tr("KOSZTY W OKRESIE", "PERIOD COST"), DateUtils.formatMoney(periodTotal), Modifier.weight(1f))
                SummaryCell(tr("ŚREDNIO / MIES.", "AVG / MONTH"), DateUtils.formatMoney(if (monthCount <= 0) 0L else periodTotal / monthCount), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun AnalyticsFuelUsageCard(
    selectedKind: FuelKind?,
    fuelAverage: Double?,
    fuelKindOptions: List<FuelKind>,
    onSelectSource: (Int) -> Unit,
    fuelBars: List<ChartBar>,
    onBarClick: (ChartBar) -> Unit = {}
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer), shape = MaterialTheme.shapes.large) {
        val isEn = LocalAppLanguage.current == AppLanguage.EN
        val locale = appLocale()
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (selectedKind == FuelKind.ELECTRIC) tr("Zużycie energii", "Energy usage") else tr("Zużycie paliwa", "Fuel consumption"),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    if (fuelAverage == null) tr("brak danych", "no data") else tr("śr. ", "avg. ") + String.format(locale, "%.1f", fuelAverage) + " " + (selectedKind?.unit ?: "l") + "/100 km",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (fuelKindOptions.size > 1) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    fuelKindOptions.forEachIndexed { index, kind ->
                        FilterChip(
                            selected = selectedKind == kind,
                            onClick = { onSelectSource(index) },
                            label = { Text(kind.label(isEn)) },
                            shape = CircleShape,
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                labelColor = MaterialTheme.colorScheme.onSurface,
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            if (fuelBars.isEmpty()) {
                Text(
                    tr("Brak danych o zużyciu w tym zakresie.", "No consumption data in this range."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                ScrollableBars(
                    bars = fuelBars,
                    highlightLast = false,
                    highlightColor = MaterialTheme.colorScheme.primary,
                    barUseGradient = true,
                    onBarClick = onBarClick
                )
            }
        }
    }
}

@Composable
private fun AnalyticsCategoriesCard(
    periodTotal: Long,
    fuelCost: Long,
    periodEntries: List<Entry>
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer), shape = MaterialTheme.shapes.large) {
        val isEn = LocalAppLanguage.current == AppLanguage.EN
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Kategorie wydatków", "Expense categories"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(DateUtils.formatMoney(periodTotal), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(10.dp))
            val categoryTotal = periodTotal.coerceAtLeast(1L)
            CategoryRow(tr("Paliwo", "Fuel"), fuelCost, categoryTotal, MaterialTheme.colorScheme.primary, MotoIcons.LocalGasStation)
            ExpenseCategory.values().forEach { category ->
                val sum = periodEntries.filter { it.expense?.category == category }.sumOf { it.cost }
                CategoryRow(
                    name = category.label(isEn),
                    amount = sum,
                    total = categoryTotal,
                    color = MaterialTheme.colorScheme.secondary,
                    iconRes = categoryIcon(category)
                )
            }
        }
    }
}

@Composable
private fun AnalyticsComparisonCard(
    comparison: List<VehicleComparison>,
    activeVehicleId: Long?
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer), shape = MaterialTheme.shapes.large) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Porównanie pojazdów", "Vehicle comparison"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(tr("koszt całkowity", "total cost"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(10.dp))
            val maxTotal = comparison.maxOfOrNull { it.total }?.coerceAtLeast(1L) ?: 1L
            comparison.forEachIndexed { index, row ->
                VehicleComparisonRow(row, maxTotal, activeVehicleId == row.vehicle.id)
                if (index != comparison.lastIndex) Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun AnalyticsBottomTiles(
    fuelCost: Long,
    otherCost: Long,
    refuelCount: Int,
    expenseCount: Int
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AnalyticsTile(tr("PALIWO", "FUEL"), DateUtils.formatMoney(fuelCost), accent = true, modifier = Modifier.weight(1f))
            AnalyticsTile(tr("POZOSTAŁE", "OTHER"), DateUtils.formatMoney(otherCost), modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AnalyticsTile(tr("TANKOWANIA", "REFUELINGS"), refuelCount.toString(), modifier = Modifier.weight(1f))
            AnalyticsTile(tr("WYDATKI", "EXPENSES"), expenseCount.toString(), modifier = Modifier.weight(1f))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomRangeSheet(
    initialFrom: Long?,
    initialTo: Long?,
    onDismiss: () -> Unit,
    onApply: (Long?, Long?) -> Unit
) {
    var draftFrom by remember { mutableStateOf(initialFrom) }
    var draftTo by remember { mutableStateOf(initialTo) }
    var showPicker by remember { mutableStateOf(false) }
    val valid = draftFrom != null && draftTo != null && draftTo!! >= draftFrom!!
    val isEn = LocalAppLanguage.current == AppLanguage.EN

    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Niestandardowy zakres", "Custom range"), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            IconButton(onClick = onDismiss) {
                Icon(painterResource(MotoIcons.Close), contentDescription = tr("Zamknij", "Close"))
            }
        }
        Box(
            Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.primaryContainer).padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(MotoIcons.Search), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(tr("WYBRANY OKRES", "SELECTED PERIOD"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(rangePreview(draftFrom, draftTo, isEn), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Box(Modifier.fillMaxWidth()) {
            OutlineActionButton(if (draftFrom == null) tr("Wybierz zakres dat", "Select date range") else tr("Zmień zakres dat", "Change date range")) {
                showPicker = true
            }
        }
        if (draftFrom != null && draftTo != null && draftTo!! < draftFrom!!) {
            Spacer(Modifier.height(8.dp))
            Text(
                tr("Data końcowa nie może być wcześniejsza od początkowej.", "End date cannot be earlier than start date."),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f)) {
                OutlineActionButton(tr("Anuluj", "Cancel"), onClick = onDismiss)
            }
            Box(Modifier.weight(1f)) {
                PrimaryButton(tr("Zastosuj", "Apply"), enabled = valid, onClick = { onApply(draftFrom, draftTo) })
            }
        }
    }

    if (showPicker) {
        MotoLogDateRangeDialog(
            initialFromEpochDay = draftFrom,
            initialToEpochDay = draftTo,
            onDismiss = { showPicker = false },
            onConfirm = { from, to ->
                draftFrom = from
                draftTo = to
                showPicker = false
            }
        )
    }
}

@Composable
private fun ForecastTile(
    label: String,
    value: String,
    @DrawableRes iconRes: Int,
    modifier: Modifier = Modifier,
    isPlaceholderValue: Boolean = false
) {
    Card(modifier = modifier, shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(38.dp).clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(iconRes), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                if (isPlaceholderValue) {
                    Text(value, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                } else {
                    Text(value, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun SummaryCell(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
        Column(Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun ScrollableBars(
    bars: List<ChartBar>,
    highlightLast: Boolean,
    highlightColor: Color,
    modifier: Modifier = Modifier,
    barUseGradient: Boolean = false,
    onBarClick: ((ChartBar) -> Unit)? = null
) {
    val maxValue = bars.maxOf { it.value }.coerceAtLeast(1.0)
    if (bars.size <= 8) {
        Row(
            modifier = modifier.fillMaxWidth().height(BAR_AREA_HEIGHT),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            bars.forEachIndexed { index, bar ->
                BarColumn(
                    bar = bar,
                    index = index,
                    lastIndex = bars.lastIndex,
                    maxValue = maxValue,
                    highlightLast = highlightLast,
                    highlightColor = highlightColor,
                    barUseGradient = barUseGradient,
                    onClick = onBarClick?.let { cb -> { cb(bar) } },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    } else {
        val state = rememberLazyListState()
        LaunchedEffect(bars.size) {
            if (bars.isNotEmpty()) state.scrollToItem(bars.lastIndex)
        }
        LazyRow(
            state = state,
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(bars.size) { index ->
                val bar = bars[index]
                BarColumn(
                    bar = bar,
                    index = index,
                    lastIndex = bars.lastIndex,
                    maxValue = maxValue,
                    highlightLast = highlightLast,
                    highlightColor = highlightColor,
                    barUseGradient = barUseGradient,
                    onClick = onBarClick?.let { cb -> { cb(bar) } },
                    modifier = Modifier.width(if (onBarClick != null) 48.dp else 44.dp)
                )
            }
        }
    }
}

private val BAR_AREA_HEIGHT = 156.dp

@Composable
private fun BarColumn(
    bar: ChartBar,
    index: Int,
    lastIndex: Int,
    maxValue: Double,
    highlightLast: Boolean,
    highlightColor: Color,
    barUseGradient: Boolean,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalAccessibilitySettings.current.reduceMotion
    val targetFraction = (bar.value / maxValue).toFloat().coerceIn(0f, 1f)
    val fraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(if (reduceMotion) 0 else 380, easing = FastOutSlowInEasing),
        label = "bar_height"
    )
    val isHighlight = highlightLast && index == lastIndex
    val clickModifier = if (onClick != null) {
        Modifier
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
            .semantics { contentDescription = "${bar.label}: ${bar.display}" }
    } else {
        Modifier
    }
    Column(
        modifier = modifier.height(BAR_AREA_HEIGHT).then(clickModifier),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            bar.display,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier.fillMaxWidth(0.52f).height((6f + fraction * 88f).dp)
                .clip(MaterialTheme.shapes.small)
                .background(
                    when {
                        isHighlight -> SolidColor(highlightColor)
                        barUseGradient -> Brush.verticalGradient(listOf(highlightColor, highlightColor.copy(alpha = 0.35f)))
                        else -> SolidColor(MaterialTheme.colorScheme.surfaceContainerHighest)
                    }
                )
        )
        Spacer(Modifier.height(6.dp))
        Text(
            bar.label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun CategoryRow(name: String, amount: Long, total: Long, color: Color, @DrawableRes iconRes: Int) {
    if (amount <= 0L) return
    val fraction = (amount.toFloat() / total.toFloat()).coerceIn(0f, 1f)
    val percent = (amount * 100 / total).toInt()
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(iconRes), contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Text(DateUtils.formatMoney(amount) + " · " + percent + "%", style = MaterialTheme.typography.labelMedium)
        }
        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHighest)) {
            Box(Modifier.fillMaxWidth(fraction).height(8.dp).clip(CircleShape).background(color))
        }
    }
}

@Composable
private fun VehicleComparisonRow(row: VehicleComparison, maxTotal: Long, active: Boolean) {
    val color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(36.dp).clip(MaterialTheme.shapes.small)
                    .background(if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(MotoIcons.DirectionsCar), contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(row.vehicle.displayName, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    row.perKm?.let { String.format(appLocale(), "%.2f", it) + " zł/km" } ?: tr("brak przebiegu", "no odometer"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(DateUtils.formatMoney(row.total), style = MaterialTheme.typography.titleSmall)
        }
        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth().height(7.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHighest)) {
            Box(
                Modifier.fillMaxWidth((row.total.toFloat() / maxTotal.toFloat()).coerceIn(0f, 1f))
                    .height(7.dp).clip(CircleShape).background(color)
            )
        }
    }
}

@Composable
private fun AnalyticsTile(label: String, value: String, accent: Boolean = false, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (accent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = if (accent) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                color = if (accent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun buildBars(entries: List<Entry>, start: LocalDate, end: LocalDate, rangeMode: Int, startEpoch: Long, endEpoch: Long): List<ChartBar> {
    val days = ChronoUnit.DAYS.between(start, end)
    val daily = rangeMode == 0 && days <= 45
    return if (daily) {
        val byDay = entries.groupBy { it.date }
        val bars = mutableListOf<ChartBar>()
        var day = start
        while (!day.isAfter(end)) {
            val epoch = day.toEpochDay()
            val value = byDay[epoch]?.sumOf { it.cost } ?: 0L
            bars.add(
                ChartBar(
                    label = day.format(DateTimeFormatter.ofPattern("dd.MM", PL)),
                    display = (value / 100).toString(),
                    value = value.toDouble(),
                    startEpoch = epoch,
                    endEpoch = epoch,
                    isSingleMonth = false
                )
            )
            day = day.plusDays(1)
        }
        bars
    } else {
        val byMonth = entries.groupBy { DateUtils.monthKey(it.date) }
        val bars = mutableListOf<ChartBar>()
        var month = YearMonth.from(start)
        val lastMonth = YearMonth.from(end)
        while (!month.isAfter(lastMonth)) {
            val key = String.format(Locale.ROOT, "%04d-%02d", month.year, month.monthValue)
            val value = byMonth[key]?.sumOf { it.cost } ?: 0L
            bars.add(
                ChartBar(
                    label = DateUtils.formatShortMonth(month.atDay(1).toEpochDay()).uppercase(PL),
                    display = (value / 100).toString(),
                    value = value.toDouble(),
                    startEpoch = month.atDay(1).toEpochDay(),
                    endEpoch = month.atEndOfMonth().toEpochDay(),
                    isSingleMonth = true
                )
            )
            month = month.plusMonths(1)
        }
        bars
    }
}

@DrawableRes
private fun categoryIcon(category: ExpenseCategory): Int = when (category) {
    ExpenseCategory.INSURANCE -> MotoIcons.Shield
    ExpenseCategory.INSPECTION -> MotoIcons.Search
    ExpenseCategory.SERVICE -> MotoIcons.Build
    ExpenseCategory.LEASING -> MotoIcons.Payments
    ExpenseCategory.OTHER -> MotoIcons.ReceiptLong
}

private fun rangeLabel(rangeMode: Int, customFrom: Long?, customTo: Long?, english: Boolean): String = when (rangeMode) {
    3 -> if (english) "3 mos." else "3 mies."
    6 -> if (english) "6 mos." else "6 mies."
    12 -> if (english) "12 mos." else "12 mies."
    else -> rangePreview(customFrom, customTo, english)
}

private fun rangePreview(from: Long?, to: Long?, english: Boolean): String {
    if (from == null || to == null) return if (english) "Select date range" else "Wybierz zakres dat"
    return DateUtils.formatDate(from) + " – " + DateUtils.formatDate(to)
}
