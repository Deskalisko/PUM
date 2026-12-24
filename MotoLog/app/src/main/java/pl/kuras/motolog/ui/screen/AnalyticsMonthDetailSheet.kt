package pl.kuras.motolog.ui.screen

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import pl.kuras.motolog.common.DateUtils
import pl.kuras.motolog.domain.logic.HistoryCategoryFilter
import pl.kuras.motolog.domain.logic.PeriodBreakdown
import pl.kuras.motolog.ui.components.LocalWindowWidthClass
import pl.kuras.motolog.ui.components.WindowWidthClass
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.LocalAccessibilitySettings
import pl.kuras.motolog.ui.i18n.LocalAppLanguage
import pl.kuras.motolog.ui.i18n.appLocale
import pl.kuras.motolog.ui.i18n.tr
import pl.kuras.motolog.ui.icons.MotoIcons
import kotlin.math.abs

internal data class AnalyticsBarPeriod(
    val startEpoch: Long,
    val endEpoch: Long,
    val isSingleMonth: Boolean,
    val title: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AnalyticsMonthDetailOverlay(
    period: AnalyticsBarPeriod,
    breakdown: PeriodBreakdown,
    scopeAll: Boolean,
    onDismiss: () -> Unit,
    onSelectCategory: (HistoryCategoryFilter) -> Unit,
    onSelectVehicle: (Long) -> Unit,
    onViewAll: () -> Unit
) {
    val isExpanded = LocalWindowWidthClass.current == WindowWidthClass.Expanded
    val reduceMotion = LocalAccessibilitySettings.current.reduceMotion
    if (isExpanded) {
        val visibleState = remember { MutableTransitionState(reduceMotion).apply { targetState = true } }
        val transition = rememberTransition(transitionState = visibleState, label = "month_dialog_transition")
        val alpha by transition.animateFloat(
            transitionSpec = { tween(if (reduceMotion) 0 else 220, easing = FastOutSlowInEasing) },
            label = "month_dialog_alpha"
        ) { shown -> if (shown) 1f else 0f }
        val scale by transition.animateFloat(
            transitionSpec = { tween(if (reduceMotion) 0 else 220, easing = FastOutSlowInEasing) },
            label = "month_dialog_scale"
        ) { shown -> if (shown) 1f else 0.94f }
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxWidth(0.9f)
                    .fillMaxHeight(0.86f)
                    .padding(24.dp)
                    .graphicsLayer {
                        this.alpha = alpha
                        this.scaleX = scale
                        this.scaleY = scale
                    },
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                AnalyticsMonthDetailContent(
                    period = period,
                    breakdown = breakdown,
                    scopeAll = scopeAll,
                    onDismiss = onDismiss,
                    onSelectCategory = onSelectCategory,
                    onSelectVehicle = onSelectVehicle,
                    onViewAll = onViewAll
                )
            }
        }
    } else {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Box(Modifier.fillMaxWidth().fillMaxHeight(0.88f)) {
                AnalyticsMonthDetailContent(
                    period = period,
                    breakdown = breakdown,
                    scopeAll = scopeAll,
                    onDismiss = onDismiss,
                    onSelectCategory = onSelectCategory,
                    onSelectVehicle = onSelectVehicle,
                    onViewAll = onViewAll
                )
            }
        }
    }
}

@Composable
internal fun AnalyticsMonthDetailContent(
    period: AnalyticsBarPeriod,
    breakdown: PeriodBreakdown,
    scopeAll: Boolean,
    onDismiss: () -> Unit,
    onSelectCategory: (HistoryCategoryFilter) -> Unit,
    onSelectVehicle: (Long) -> Unit,
    onViewAll: () -> Unit
) {
    val isEn = LocalAppLanguage.current == AppLanguage.EN
    val locale = appLocale()

    Column(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    period.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    if (isEn) {
                        "${breakdown.entryCount} entries"
                    } else {
                        "${breakdown.entryCount} wpisów"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(
                    painterResource(MotoIcons.Close),
                    contentDescription = tr("Zamknij", "Close")
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        tr("ŁĄCZNY KOSZT", "TOTAL COST"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Text(
                        DateUtils.formatMoney(breakdown.totalCost),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    breakdown.diffPercent?.let { diff ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painterResource(if (diff >= 0) MotoIcons.ArrowUpward else MotoIcons.ArrowDownward),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                " ${abs(diff)}" + tr("% względem poprzedniego miesiąca", "% vs previous month"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            if (breakdown.refuelCount > 0) {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painterResource(MotoIcons.LocalGasStation),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                tr("Paliwo i spalanie", "Fuel & consumption"),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                DateUtils.formatMoney(breakdown.fuelTotalCost),
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        breakdown.fuelStats.forEachIndexed { idx, stat ->
                            if (idx > 0) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        stat.kind.label(isEn),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    val countLabel = tr("${stat.count}×", "${stat.count}×")
                                    val amtText = String.format(locale, "%.1f", stat.totalAmount) + " " + stat.kind.unit
                                    val consText = stat.averageConsumption?.let {
                                        " · " + tr("śr. ", "avg. ") + String.format(locale, "%.1f", it) + " ${stat.kind.unit}/100 km"
                                    } ?: ""
                                    Text(
                                        "$countLabel · $amtText$consText",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    DateUtils.formatMoney(stat.totalCost),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }

            if (scopeAll && breakdown.vehicleShares.isNotEmpty()) {
                Text(
                    tr("Wydatki na pojazdy", "Spend by vehicle"),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
                breakdown.vehicleShares.forEach { share ->
                    DrillDownShareCard(
                        iconRes = MotoIcons.DirectionsCar,
                        iconTint = MaterialTheme.colorScheme.primary,
                        iconContainer = MaterialTheme.colorScheme.primaryContainer,
                        title = share.vehicle.displayName,
                        subtitle = "${share.vehicle.plate} · " + tr("${share.entryCount} wpisów", "${share.entryCount} entries"),
                        amountText = DateUtils.formatMoney(share.totalCost),
                        percent = share.percent,
                        barColor = MaterialTheme.colorScheme.primary,
                        onClick = { onSelectVehicle(share.vehicle.id) }
                    )
                }
            }

            if (breakdown.categoryShares.isNotEmpty()) {
                Text(
                    tr("Kategorie wydatków", "Expense categories"),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
                breakdown.categoryShares.forEach { share ->
                    val tint = when (share.filter) {
                        HistoryCategoryFilter.REFUELING -> MaterialTheme.colorScheme.primary
                        HistoryCategoryFilter.INSURANCE,
                        HistoryCategoryFilter.INSPECTION -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.secondary
                    }
                    val container = when (share.filter) {
                        HistoryCategoryFilter.REFUELING -> MaterialTheme.colorScheme.primaryContainer
                        HistoryCategoryFilter.INSURANCE,
                        HistoryCategoryFilter.INSPECTION -> MaterialTheme.colorScheme.tertiaryContainer
                        else -> MaterialTheme.colorScheme.secondaryContainer
                    }
                    DrillDownShareCard(
                        iconRes = historyFilterIcon(share.filter),
                        iconTint = tint,
                        iconContainer = container,
                        title = share.filter.label(isEn),
                        subtitle = tr("${share.entryCount} wpisów", "${share.entryCount} entries"),
                        amountText = DateUtils.formatMoney(share.totalCost),
                        percent = share.percent,
                        barColor = tint,
                        onClick = { onSelectCategory(share.filter) }
                    )
                }
            } else {
                Text(
                    tr("Brak wpisów w tym okresie.", "No entries in this period."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Button(
                onClick = onViewAll,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(tr("Zobacz wszystkie wpisy w Historii", "View all entries in History"))
            }
        }
    }
}

@Composable
private fun DrillDownShareCard(
    @DrawableRes iconRes: Int,
    iconTint: Color,
    iconContainer: Color,
    title: String,
    subtitle: String,
    amountText: String,
    percent: Int,
    barColor: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(38.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(iconContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painterResource(iconRes),
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(amountText, style = MaterialTheme.typography.titleSmall)
                    Text("$percent%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.width(4.dp))
                Icon(
                    painterResource(MotoIcons.KeyboardArrowRight),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            val reduceMotion = LocalAccessibilitySettings.current.reduceMotion
            var barEntered by remember { mutableStateOf(reduceMotion) }
            LaunchedEffect(Unit) { barEntered = true }
            val animatedFraction by animateFloatAsState(
                targetValue = if (barEntered) (percent / 100f).coerceIn(0f, 1f) else 0f,
                animationSpec = tween(if (reduceMotion) 0 else 420, easing = FastOutSlowInEasing),
                label = "share_bar"
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(animatedFraction)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(barColor)
                )
            }
        }
    }
}

@DrawableRes
private fun historyFilterIcon(filter: HistoryCategoryFilter): Int = when (filter) {
    HistoryCategoryFilter.REFUELING -> MotoIcons.LocalGasStation
    HistoryCategoryFilter.SERVICE -> MotoIcons.Build
    HistoryCategoryFilter.INSURANCE -> MotoIcons.Shield
    HistoryCategoryFilter.INSPECTION -> MotoIcons.Search
    HistoryCategoryFilter.LEASING -> MotoIcons.Payments
    HistoryCategoryFilter.OTHER,
    HistoryCategoryFilter.ALL -> MotoIcons.ReceiptLong
}
