package pl.kuras.motolog.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import pl.kuras.motolog.common.DateUtils
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.ui.AppViewModel
import pl.kuras.motolog.ui.components.EntryRow
import pl.kuras.motolog.ui.components.GlowSurface
import pl.kuras.motolog.ui.components.VehicleSelector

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

    GlowSurface {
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
                            leadingIcon = if (selected) ({ Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }) else null,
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
                Box(
                    Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
                        .background(Brush.linearGradient(listOf(Color(0xFFD9FF9D), Color(0xFFBDF56F))))
                        .padding(18.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("WSZYSTKIE WPISY", style = MaterialTheme.typography.labelSmall, color = Color(0xFF3F5526))
                            Text(visible.size.toString(), style = MaterialTheme.typography.titleLarge, color = Color(0xFF17270B))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("ŁĄCZNE KOSZTY", style = MaterialTheme.typography.labelSmall, color = Color(0xFF3F5526))
                            Text(DateUtils.formatMoney(visible.sumOf { it.cost }), style = MaterialTheme.typography.titleLarge, color = Color(0xFF17270B))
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
