package pl.kuras.motolog.ui.screen

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch
import pl.kuras.motolog.common.DateUtils
import pl.kuras.motolog.domain.logic.ConsumptionSegmentDetail
import pl.kuras.motolog.domain.logic.OtherSourceSegmentDetail
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.ui.components.LocalWindowWidthClass
import pl.kuras.motolog.ui.components.WindowWidthClass
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.LocalAccessibilitySettings
import pl.kuras.motolog.ui.i18n.LocalAppLanguage
import pl.kuras.motolog.ui.i18n.appLocale
import pl.kuras.motolog.ui.i18n.tr
import pl.kuras.motolog.ui.icons.MotoIcons

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsConsumptionDetailOverlay(
    detail: ConsumptionSegmentDetail,
    onDismiss: () -> Unit,
    onEditEntry: (Entry) -> Unit
) {
    val isExpanded = LocalWindowWidthClass.current == WindowWidthClass.Expanded
    val reduceMotion = LocalAccessibilitySettings.current.reduceMotion
    val scope = rememberCoroutineScope()

    if (isExpanded) {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .widthIn(max = 600.dp)
            ) {
                ConsumptionDetailContent(
                    detail = detail,
                    showCloseButton = true,
                    onClose = onDismiss,
                    onEditEntry = onEditEntry
                )
            }
        }
    } else {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val closeSheet: () -> Unit = {
            if (reduceMotion) {
                onDismiss()
            } else {
                scope.launch { sheetState.hide() }.invokeOnCompletion {
                    if (!sheetState.isVisible) onDismiss()
                }
            }
        }
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            ConsumptionDetailContent(
                detail = detail,
                showCloseButton = false,
                onClose = closeSheet,
                onEditEntry = { entry ->
                    if (reduceMotion) {
                        onEditEntry(entry)
                    } else {
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            if (!sheetState.isVisible) {
                                onEditEntry(entry)
                            }
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun ConsumptionDetailContent(
    detail: ConsumptionSegmentDetail,
    showCloseButton: Boolean,
    onClose: () -> Unit,
    onEditEntry: (Entry) -> Unit
) {
    val isEn = LocalAppLanguage.current == AppLanguage.EN
    val locale = appLocale()
    val unit = detail.source.kind.unit
    val point = detail.point

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .animateContentSize(
                animationSpec = tween(
                    durationMillis = if (LocalAccessibilitySettings.current.reduceMotion) 0 else 220,
                    easing = FastOutSlowInEasing
                )
            )
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    detail.source.kind.label(isEn),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "${DateUtils.formatKm(point.fromOdometer)} – ${DateUtils.formatKm(point.odometer)} · ${DateUtils.formatKm(point.distanceKm)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (showCloseButton) {
                IconButton(onClick = onClose) {
                    Icon(painterResource(MotoIcons.Close), contentDescription = tr("Zamknij", "Close"))
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricTile(
                modifier = Modifier.weight(1f),
                label = tr("Zużycie", "Consumption"),
                value = String.format(locale, "%.1f", point.consumption) + " $unit",
                highlight = true
            )
            MetricTile(
                modifier = Modifier.weight(1f),
                label = tr("Zatankowano", "Amount"),
                value = String.format(locale, "%.1f", point.amount) + " $unit"
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricTile(
                modifier = Modifier.weight(1f),
                label = tr("Koszt", "Cost"),
                value = DateUtils.formatMoney(detail.totalCost)
            )
            MetricTile(
                modifier = Modifier.weight(1f),
                label = tr("Koszt / km", "Cost / km"),
                value = detail.costPerKm?.let { String.format(locale, "%.2f zł", it) } ?: "—"
            )
        }

        SettingsGroup(label = tr("Tankowania (${detail.source.kind.label(isEn)})", "Refuelings (${detail.source.kind.label(isEn)})")) {
            detail.entries.forEachIndexed { index, entry ->
                SettingsGroupCard(
                    index = index,
                    count = detail.entries.size,
                    onClick = { onEditEntry(entry) }
                ) {
                    RefuelingDetailRow(entry = entry, unit = unit)
                }
            }
        }

        detail.otherSources.forEach { other ->
            OtherSourceSection(
                other = other,
                isEn = isEn,
                onEditEntry = onEditEntry
            )
        }
    }
}

@Composable
private fun OtherSourceSection(
    other: OtherSourceSegmentDetail,
    isEn: Boolean,
    onEditEntry: (Entry) -> Unit
) {
    val locale = appLocale()
    val unit = other.source.kind.unit
    val label = other.source.kind.label(isEn)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            tr("$label w tym odcinku", "$label in this range"),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(start = 8.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricTile(
                modifier = Modifier.weight(1f),
                label = tr("Ilość", "Amount"),
                value = String.format(locale, "%.1f", other.totalAmount) + " $unit"
            )
            MetricTile(
                modifier = Modifier.weight(1f),
                label = tr("Koszt", "Cost"),
                value = DateUtils.formatMoney(other.totalCost)
            )
            other.averageConsumption?.let { avg ->
                MetricTile(
                    modifier = Modifier.weight(1f),
                    label = tr("Śr.", "Avg"),
                    value = String.format(locale, "%.1f", avg) + " $unit"
                )
            }
        }
        other.costPerKm?.let { cpk ->
            Text(
                tr("Koszt / km ($label): ", "Cost / km ($label): ") + String.format(locale, "%.2f zł", cpk),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
        SettingsGroup {
            other.entries.forEachIndexed { index, entry ->
                SettingsGroupCard(
                    index = index,
                    count = other.entries.size,
                    onClick = { onEditEntry(entry) }
                ) {
                    RefuelingDetailRow(entry = entry, unit = unit)
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = if (highlight) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = if (highlight) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (highlight) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RefuelingDetailRow(entry: Entry, unit: String) {
    val locale = appLocale()
    val ref = entry.refueling
    val amountText = ref?.let { String.format(locale, "%.1f %s", it.amount, unit) }.orEmpty()
    val odoText = entry.odometer?.let { DateUtils.formatKm(it) }.orEmpty()
    ListItem(
        leadingContent = {
            Box(
                Modifier.size(36.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(MotoIcons.LocalGasStation),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
        },
        headlineContent = {
            Text(
                listOf(DateUtils.formatDate(entry.date), odoText).filter { it.isNotBlank() }.joinToString(" · "),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        supportingContent = {
            Text(
                if (ref?.full == true) "$amountText · ${tr("do pełna", "full")}" else "$amountText · ${tr("niepełne", "partial")}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(DateUtils.formatMoney(entry.cost), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.width(4.dp))
                Icon(
                    painterResource(MotoIcons.KeyboardArrowRight),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
    )
}
