package pl.kuras.motolog.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import pl.kuras.motolog.common.DateUtils
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.domain.model.Vehicle
import pl.kuras.motolog.ui.theme.Background

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MotoLogTopBar(title: String, onBack: (() -> Unit)? = null, actions: @Composable RowScope.() -> Unit = {}) {
    TopAppBar(
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Wróć") }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
    )
}

@Composable
fun GlowSurface(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = modifier.fillMaxSize().background(Background),
        content = content
    )
}

@Composable
fun VehiclePill(vehicle: Vehicle, onClick: () -> Unit, modifier: Modifier = Modifier.fillMaxWidth()) {
    OutlinedCard(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(48.dp).clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                val path = vehicle.photoPath
                if (path != null) {
                    AsyncImage(model = java.io.File(path), contentDescription = null, modifier = Modifier.size(48.dp).clip(MaterialTheme.shapes.small))
                } else {
                    Icon(Icons.Filled.DirectionsCar, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(24.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(vehicle.displayName, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    vehicle.plate + " · " + vehicle.sourceLabels,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun StatCard(label: String, value: String, accent: Boolean = false, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (accent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = if (accent) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                color = if (accent) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun SectionHeader(title: String, actionText: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        if (actionText != null && onAction != null) {
            TextButton(onClick = onAction) { Text(actionText, style = MaterialTheme.typography.labelLarge) }
        }
    }
}

fun entryTitle(entry: Entry): String = entry.expense?.name ?: "Tankowanie"

fun entrySubtitle(entry: Entry, sourceLabel: String?): String {
    val odometer = entry.odometer?.let { DateUtils.formatKm(it) }
    if (entry.refueling != null) {
        val ref = entry.refueling
        val label = sourceLabel ?: "Paliwo"
        return label + " · " + String.format(java.util.Locale("pl", "PL"), "%.1f", ref.amount) + " l" + (odometer?.let { " · " + it } ?: "")
    }
    val expense = entry.expense ?: return ""
    val service = expense.service
    val categoryText = if (service != null) service.serviceCategory.label else expense.category.label
    val nextParts = mutableListOf<String>()
    expense.policy?.validUntil?.let { nextParts.add(DateUtils.formatDate(it)) }
    expense.inspection?.nextDate?.let { nextParts.add(DateUtils.formatDate(it)) }
    service?.nextDate?.let { nextParts.add(DateUtils.formatDate(it)) }
    service?.nextOdometer?.let { nextParts.add(DateUtils.formatKm(it)) }
    expense.leasing?.nextDate?.let { nextParts.add(DateUtils.formatDate(it)) }
    expense.other?.nextDate?.let { nextParts.add(DateUtils.formatDate(it)) }
    var text = categoryText + (odometer?.let { " · " + it } ?: "")
    if (nextParts.isNotEmpty()) text = text + " · Następny: " + nextParts.joinToString(" lub ")
    return text
}

@Composable
private fun entryIcon(entry: Entry): Triple<ImageVector, Color, Color> {
    val expense = entry.expense
    val c = MaterialTheme.colorScheme
    return when {
        entry.refueling != null -> Triple(Icons.Filled.LocalGasStation, c.primary, c.primaryContainer)
        expense?.category == ExpenseCategory.INSURANCE -> Triple(Icons.Filled.Shield, c.tertiary, c.tertiaryContainer)
        expense?.category == ExpenseCategory.INSPECTION -> Triple(Icons.Filled.Search, c.tertiary, c.tertiaryContainer)
        expense?.category == ExpenseCategory.SERVICE -> Triple(Icons.Filled.Build, c.secondary, c.secondaryContainer)
        expense?.category == ExpenseCategory.LEASING -> Triple(Icons.Filled.Payments, c.secondary, c.secondaryContainer)
        else -> Triple(Icons.Filled.ReceiptLong, c.onSurfaceVariant, c.surfaceContainerHighest)
    }
}

@Composable
fun EntryRow(entry: Entry, sourceLabel: String?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val (icon, tint, container) = entryIcon(entry)
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Row(Modifier.padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(42.dp).clip(MaterialTheme.shapes.small).background(container),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(entryTitle(entry), style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    entrySubtitle(entry, sourceLabel),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(DateUtils.formatMoney(entry.cost), style = MaterialTheme.typography.titleSmall)
                Text(DateUtils.formatDate(entry.date), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(8.dp))
        }
    }
}

@Composable
fun EmptyHint(text: String) {
    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
