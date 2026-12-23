package pl.kuras.motolog.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pl.kuras.motolog.common.DateUtils
import pl.kuras.motolog.domain.logic.ConsumptionWindow
import pl.kuras.motolog.domain.logic.RangeMode
import pl.kuras.motolog.domain.logic.RangeStatus
import pl.kuras.motolog.domain.logic.SourceRangeState
import pl.kuras.motolog.domain.logic.VehicleRangeEngine
import pl.kuras.motolog.domain.logic.VehicleRangeSnapshot
import pl.kuras.motolog.domain.model.PowerSource
import pl.kuras.motolog.ui.AppViewModel
import pl.kuras.motolog.ui.components.GlowSurface
import pl.kuras.motolog.ui.components.LocalWindowWidthClass
import pl.kuras.motolog.ui.components.WindowWidthClass
import pl.kuras.motolog.ui.components.tutorialTarget
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.LocalAppLanguage
import pl.kuras.motolog.ui.i18n.appLocale
import pl.kuras.motolog.ui.i18n.tr
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max

@Composable
fun CalculatorScreen(vm: AppViewModel, onBack: () -> Unit) {
    val vehicle by vm.activeVehicle.collectAsStateWithLifecycle()
    val entries by vm.entries.collectAsStateWithLifecycle()
    val isExpanded = LocalWindowWidthClass.current == WindowWidthClass.Expanded

    GlowSurface {
        Column(
            Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isExpanded) 24.dp else 16.dp, vertical = 16.dp)
        ) {
            val isEn = LocalAppLanguage.current == AppLanguage.EN
            val locale = appLocale()
            val lang = LocalAppLanguage.current

            Text(tr("Kalkulator", "Calculator"), style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(12.dp))

            val activeVehicle = vehicle
            if (activeVehicle == null) {
                TripPlannerCard(
                    defaultConsumption = null,
                    defaultUnitPrice = null,
                    isEn = isEn,
                    locale = locale
                )
                Spacer(Modifier.height(24.dp))
                return@Column
            }

            if (activeVehicle.sources.isEmpty()) {
                Text(tr("Brak źródła zasilania.", "No power source."))
                return@Column
            }

            var window by rememberSaveable(activeVehicle.id) { mutableStateOf(ConsumptionWindow.LAST_THREE) }
            val maxOdometer = entries.mapNotNull { it.odometer }.maxOrNull() ?: activeVehicle.initialOdometer
            val baseSnapshot = remember(activeVehicle, entries, maxOdometer, window) {
                VehicleRangeEngine.evaluate(activeVehicle, entries, maxOdometer, window)
            }

            val manualOverrides = rememberSaveable(
                activeVehicle.id,
                window,
                saver = listSaver(
                    save = { map -> map.entries.flatMap { listOf(it.key.toString(), it.value.toString()) } },
                    restore = { flat ->
                        mutableStateMapOf<Long, Double>().apply {
                            flat.chunked(2).forEach { chunk ->
                                if (chunk.size == 2) {
                                    val k = chunk[0].toLongOrNull()
                                    val v = chunk[1].toDoubleOrNull()
                                    if (k != null && v != null) put(k, v)
                                }
                            }
                        }
                    }
                )
            ) { mutableStateMapOf<Long, Double>() }
            var odometerText by rememberSaveable(activeVehicle.id, maxOdometer) { mutableStateOf(maxOdometer.toString()) }
            val consumptionTexts = remember(activeVehicle.id, window, baseSnapshot) {
                mutableStateMapOf<Long, String>().apply {
                    activeVehicle.sources.forEach { src ->
                        val avg = manualOverrides[src.id]
                            ?: baseSnapshot.perSource.firstOrNull { it.sourceId == src.id }?.average
                        put(src.id, avg?.let { String.format(locale, "%.1f", it) } ?: "")
                    }
                }
            }

            val parsedOdometer = DateUtils.parseLong(odometerText)
            val currentOdometer = (parsedOdometer ?: maxOdometer).coerceAtLeast(maxOdometer)
            val liveSnapshot = remember(activeVehicle, entries, currentOdometer, window, manualOverrides.toMap()) {
                VehicleRangeEngine.evaluate(activeVehicle, entries, currentOdometer, window, manualOverrides.toMap())
            }

            val primaryStateWithAvg = liveSnapshot.perSource.firstOrNull { it.average != null }
                ?: liveSnapshot.perSource.firstOrNull()
            val primarySourceId = primaryStateWithAvg?.sourceId
            val lastUnitPricePln = remember(entries, primarySourceId) {
                if (primarySourceId == null) null
                else entries
                    .filter { it.refueling?.sourceId == primarySourceId && (it.refueling.unitPrice ?: 0L) > 0L }
                    .maxWithOrNull(compareBy({ it.date }, { it.id }))
                    ?.refueling?.unitPrice?.let { it / 100.0 }
            }

            val vehicleColumn: @Composable () -> Unit = {
                CockpitRangeSection(
                    snapshot = liveSnapshot,
                    isEn = isEn,
                    locale = locale
                )
                Spacer(Modifier.height(12.dp))
                QuickSimulationSection(
                    sources = activeVehicle.sources,
                    window = window,
                    onSelectWindow = { window = it },
                    windowLabel = { w ->
                        when (w) {
                            ConsumptionWindow.LAST -> tr(lang, "Ostatnie", "Last")
                            ConsumptionWindow.LAST_THREE -> tr(lang, "Ostatnie 3", "Last 3")
                            ConsumptionWindow.ALL -> tr(lang, "Wszystko", "All")
                        }
                    },
                    odometerText = odometerText,
                    currentOdometer = currentOdometer,
                    minOdometer = maxOdometer,
                    onOdometerChange = { odometerText = it },
                    consumptionTexts = consumptionTexts,
                    onConsumptionChange = { sourceId, text ->
                        consumptionTexts[sourceId] = text
                        val parsed = DateUtils.parseNumber(text)?.takeIf { it > 0.0 }
                        if (parsed != null) {
                            manualOverrides[sourceId] = parsed
                        } else {
                            manualOverrides.remove(sourceId)
                        }
                    },
                    liveStates = liveSnapshot.perSource,
                    hasCustomValues = manualOverrides.isNotEmpty() || currentOdometer != maxOdometer,
                    onReset = {
                        manualOverrides.clear()
                        odometerText = maxOdometer.toString()
                        activeVehicle.sources.forEach { src ->
                            val avg = baseSnapshot.perSource.firstOrNull { it.sourceId == src.id }?.average
                            consumptionTexts[src.id] = avg?.let { String.format(locale, "%.1f", it) } ?: ""
                        }
                    },
                    isEn = isEn,
                    locale = locale
                )
            }

            val tripColumn: @Composable () -> Unit = {
                TripPlannerCard(
                    defaultConsumption = primaryStateWithAvg?.average,
                    defaultUnitPrice = lastUnitPricePln,
                    isEn = isEn,
                    locale = locale
                )
            }

            if (isExpanded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Column(Modifier.weight(0.5f)) { vehicleColumn() }
                    Column(Modifier.weight(0.5f)) { tripColumn() }
                }
            } else {
                vehicleColumn()
                Spacer(Modifier.height(14.dp))
                tripColumn()
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
internal fun CockpitRangeSection(
    snapshot: VehicleRangeSnapshot,
    isEn: Boolean,
    locale: Locale
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = MaterialTheme.shapes.extraLarge,
            modifier = Modifier.fillMaxWidth().tutorialTarget("target_calc_range")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        tr("ZASIĘG TERAZ", "RANGE NOW"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            if (snapshot.status == RangeStatus.NO_DATA) "—" else String.format(locale, "%.0f", snapshot.totalRemainingKm),
                            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        if (snapshot.status != RangeStatus.NO_DATA) {
                            Text(
                                "km",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                    }

                    val pillText = when (snapshot.status) {
                        RangeStatus.NO_DATA -> tr("Brak danych w historii", "No history data")
                        RangeStatus.REFUEL_REQUIRED -> tr("Zbiorniki puste", "Tanks empty")
                        RangeStatus.LOW_FUEL_WARNING -> tr("Rezerwa — zatankuj", "Low reserve")
                        RangeStatus.BATTERY_EMPTY_ON_FUEL -> tr("Bateria pusta · Paliwo", "Battery empty · Fuel")
                        RangeStatus.LPG_EMPTY_ON_PETROL -> tr("LPG puste · Benzyna", "LPG empty · Petrol")
                        RangeStatus.NORMAL -> when (snapshot.mode) {
                            RangeMode.PHEV -> tr("Faza 1 · Prąd → Paliwo", "Phase 1 · EV → Fuel")
                            RangeMode.LPG_HYBRID -> tr("Faza 1 · LPG → Benzyna", "Phase 1 · LPG → Petrol")
                            else -> if (snapshot.totalFullTankKm > 0.0) {
                                tr("Pełny: ~", "Full: ~") + String.format(locale, "%.0f km", snapshot.totalFullTankKm)
                            } else null
                        }
                    }
                    if (pillText != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f),
                            shape = CircleShape
                        ) {
                            Text(
                                pillText,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                if (snapshot.status != RangeStatus.NO_DATA && snapshot.totalFullTankKm > 0.0) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(72.dp)) {
                        CircularProgressIndicator(
                            progress = { snapshot.gauge },
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.16f),
                            strokeWidth = 6.dp,
                            strokeCap = StrokeCap.Round
                        )
                        Text(
                            "${(snapshot.gauge * 100).toInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            snapshot.perSource.forEach { state ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            state.kind.label(isEn),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            state.rangeKm?.let { String.format(locale, "%.0f km", it) } ?: "—",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            "${String.format(locale, "%.1f", state.remaining)} / ${String.format(locale, "%.1f", state.effectiveCapacity)} ${state.kind.unit}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        state.average?.let { avg ->
                            Text(
                                "${String.format(locale, "%.1f", avg)} ${state.kind.unit}/100",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickSimulationSection(
    sources: List<PowerSource>,
    window: ConsumptionWindow,
    onSelectWindow: (ConsumptionWindow) -> Unit,
    windowLabel: (ConsumptionWindow) -> String,
    odometerText: String,
    currentOdometer: Long,
    minOdometer: Long,
    onOdometerChange: (String) -> Unit,
    consumptionTexts: Map<Long, String>,
    onConsumptionChange: (Long, String) -> Unit,
    liveStates: List<SourceRangeState>,
    hasCustomValues: Boolean,
    onReset: () -> Unit,
    isEn: Boolean,
    locale: Locale
) {
    var showConsumptionEditor by remember { mutableStateOf(false) }

    val parsedOdo = DateUtils.parseLong(odometerText)
    val odoTooLow = parsedOdo != null && parsedOdo < minOdometer
    val odoInvalid = odometerText.isNotBlank() && parsedOdo == null

    val latestFull = liveStates
        .filter { it.lastFullOdometer != null && it.lastFullDate != null }
        .maxByOrNull { it.lastFullOdometer ?: 0L }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        tr("Aktualny przebieg", "Current odometer"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        DateUtils.formatKm(currentOdometer),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (hasCustomValues || odoTooLow) {
                    TextButton(onClick = onReset) {
                        Text(tr("Resetuj", "Reset"))
                    }
                }
            }

            FilledCalcField(
                value = odometerText,
                onValueChange = onOdometerChange,
                label = tr("Wpisz przebieg ręcznie", "Enter odometer"),
                suffix = "km",
                isError = odoTooLow || odoInvalid,
                keyboardType = KeyboardType.Number,
                modifier = Modifier.fillMaxWidth()
            )
            if (odoTooLow) {
                Text(
                    tr(
                        "Przebieg nie może być niższy niż ostatni zapisany (${DateUtils.formatKm(minOdometer)}).",
                        "Odometer cannot be lower than last recorded (${DateUtils.formatKm(minOdometer)})."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(10L, 50L, 100L).forEach { delta ->
                        FilledTonalButton(
                            onClick = { onOdometerChange((currentOdometer + delta).toString()) },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("+$delta km", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(-10L, -50L, -100L).forEach { delta ->
                        OutlinedButton(
                            enabled = currentOdometer > minOdometer,
                            onClick = { onOdometerChange(maxOf(minOdometer, currentOdometer + delta).toString()) },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("$delta km", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                ConsumptionWindow.entries.forEachIndexed { index, option ->
                    SegmentedButton(
                        selected = window == option,
                        onClick = { onSelectWindow(option) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = ConsumptionWindow.entries.size),
                        label = { Text(windowLabel(option), maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (latestFull != null) {
                        tr("Ostatnie pełne: ", "Last full: ") +
                            DateUtils.formatDate(latestFull.lastFullDate!!) +
                            " (${DateUtils.formatKm(latestFull.lastFullOdometer!!)})"
                    } else {
                        tr("Brak pełnego tankowania", "No full refueling")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { showConsumptionEditor = !showConsumptionEditor }) {
                    Text(
                        if (showConsumptionEditor) tr("Ukryj spalanie", "Hide avg")
                        else tr("Zmień spalanie", "Edit avg")
                    )
                }
            }

            AnimatedVisibility(visible = showConsumptionEditor) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    sources.forEach { src ->
                        FilledCalcField(
                            value = consumptionTexts[src.id] ?: "",
                            onValueChange = { onConsumptionChange(src.id, it) },
                            label = src.kind.label(isEn),
                            suffix = "${src.kind.unit}/100",
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TripPlannerCard(
    defaultConsumption: Double?,
    defaultUnitPrice: Double?,
    isEn: Boolean,
    locale: Locale
) {
    var distanceText by rememberSaveable { mutableStateOf("") }
    var consumptionText by rememberSaveable { mutableStateOf("") }
    var fuelText by rememberSaveable { mutableStateOf("") }
    var priceText by rememberSaveable { mutableStateOf("") }

    val distRaw = DateUtils.parseNumber(distanceText)
    val consRaw = DateUtils.parseNumber(consumptionText)
    val fuelRaw = DateUtils.parseNumber(fuelText)
    val priceRaw = DateUtils.parseNumber(priceText)

    val distInvalid = distanceText.isNotBlank() && (distRaw == null || distRaw <= 0.0)
    val consInvalid = consumptionText.isNotBlank() && (consRaw == null || consRaw <= 0.0)
    val fuelInvalid = fuelText.isNotBlank() && (fuelRaw == null || fuelRaw <= 0.0)
    val priceInvalid = priceText.isNotBlank() && (priceRaw == null || priceRaw <= 0.0)

    val dist = distRaw?.takeIf { it > 0.0 }
    val cons = consRaw?.takeIf { it > 0.0 }
    val fuel = fuelRaw?.takeIf { it > 0.0 }
    val price = priceRaw?.takeIf { it > 0.0 }

    val expectedFuel = if (dist != null && cons != null) dist * cons / 100.0 else null
    val expectedCons = if (dist != null && fuel != null) fuel / dist * 100.0 else null
    val isInconsistent = dist != null && cons != null && fuel != null &&
        abs(fuel - (dist * cons / 100.0)) > max(0.05, fuel * 0.015)

    val hasError = distInvalid || consInvalid || fuelInvalid || priceInvalid || isInconsistent
    val filledCount = listOfNotNull(dist, cons, fuel).size

    val computedConsumption = if (!hasError && filledCount >= 2) {
        if (dist != null && fuel != null) fuel / dist * 100.0 else cons
    } else null
    val computedFuel = if (!hasError && filledCount >= 2) {
        if (dist != null && cons != null) dist * cons / 100.0 else fuel
    } else null
    val computedDistance = if (!hasError && filledCount >= 2) {
        if (fuel != null && cons != null) fuel / cons * 100.0 else dist
    } else null
    val totalCost = if (computedFuel != null && price != null) computedFuel * price else null
    val costPer100 = if (computedConsumption != null && price != null) computedConsumption * price else null

    val hasAnyInput = distanceText.isNotBlank() || consumptionText.isNotBlank() || fuelText.isNotBlank() || priceText.isNotBlank()

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    tr("Planer trasy", "Trip planner"),
                    style = MaterialTheme.typography.titleMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (defaultConsumption != null || defaultUnitPrice != null) {
                        FilledTonalButton(
                            onClick = {
                                if (defaultConsumption != null) {
                                    consumptionText = String.format(locale, "%.1f", defaultConsumption)
                                }
                                if (defaultUnitPrice != null) {
                                    priceText = String.format(locale, "%.2f", defaultUnitPrice)
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                        ) {
                            Text(tr("Z auta", "From car"), maxLines = 1)
                        }
                    }
                    if (hasAnyInput) {
                        TextButton(onClick = {
                            distanceText = ""
                            consumptionText = ""
                            fuelText = ""
                            priceText = ""
                        }) {
                            Text(tr("Wyczyść", "Clear"))
                        }
                    }
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilledCalcField(
                    value = distanceText,
                    onValueChange = { distanceText = it },
                    label = tr("Dystans", "Distance"),
                    suffix = "km",
                    isError = distInvalid || isInconsistent,
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f)
                )
                FilledCalcField(
                    value = consumptionText,
                    onValueChange = { consumptionText = it },
                    label = tr("Spalanie", "Avg"),
                    suffix = "/100",
                    isError = consInvalid || isInconsistent,
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilledCalcField(
                    value = fuelText,
                    onValueChange = { fuelText = it },
                    label = tr("Paliwo", "Fuel"),
                    suffix = "l/kWh",
                    isError = fuelInvalid || isInconsistent,
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f)
                )
                FilledCalcField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = tr("Cena", "Price"),
                    suffix = if (isEn) "PLN" else "zł",
                    isError = priceInvalid,
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f)
                )
            }

            if (isInconsistent && expectedCons != null && expectedFuel != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        tr(
                            "Wartości są sprzeczne (dla %.0f km i %.1f /100 potrzeba %.2f). Wyczyść 1 z 3 pól."
                                .format(locale, dist, cons, expectedFuel),
                            "Values contradict (%.0f km at %.1f /100 needs %.2f). Clear 1 of 3 fields."
                                .format(locale, dist, cons, expectedFuel)
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else if (computedConsumption != null || computedFuel != null || computedDistance != null) {
                val currency = if (isEn) "PLN" else "zł"
                val headlineLabel: String
                val headlineValue: String
                when {
                    totalCost != null -> {
                        headlineLabel = tr("Szacowany koszt trasy", "Estimated trip cost")
                        headlineValue = String.format(locale, "%.2f %s", totalCost, currency)
                    }
                    dist == null && computedDistance != null -> {
                        headlineLabel = tr("Wyliczony dystans", "Calculated distance")
                        headlineValue = String.format(locale, "%.0f km", computedDistance)
                    }
                    cons == null && computedConsumption != null -> {
                        headlineLabel = tr("Wyliczone spalanie", "Calculated consumption")
                        headlineValue = String.format(locale, "%.2f /100 km", computedConsumption)
                    }
                    else -> {
                        headlineLabel = tr("Potrzebne paliwo / energia", "Fuel / energy needed")
                        headlineValue = String.format(locale, "%.2f l / kWh", computedFuel ?: 0.0)
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            headlineLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                        )
                        Text(
                            headlineValue,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            computedDistance?.let {
                                Text(
                                    String.format(locale, "%.0f km", it),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                            computedConsumption?.let {
                                Text(
                                    String.format(locale, "%.1f /100", it),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                            computedFuel?.let {
                                Text(
                                    String.format(locale, "%.2f l/kWh", it),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                            costPer100?.let {
                                Text(
                                    String.format(locale, "%.2f %s/100", it, currency),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilledCalcField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    suffix: String,
    keyboardType: KeyboardType,
    modifier: Modifier = Modifier,
    isError: Boolean = false
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        suffix = { Text(suffix, style = MaterialTheme.typography.bodySmall) },
        isError = isError,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = MaterialTheme.shapes.medium,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            errorContainerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            errorIndicatorColor = Color.Transparent
        ),
        modifier = modifier
    )
}
