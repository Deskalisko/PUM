package pl.kuras.motolog.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import pl.kuras.motolog.common.DateUtils
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.domain.model.Vehicle
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.LocalAccessibilitySettings
import pl.kuras.motolog.ui.i18n.LocalAppLanguage
import pl.kuras.motolog.ui.i18n.appLocale
import pl.kuras.motolog.ui.i18n.tr
import pl.kuras.motolog.ui.icons.MotoIcons

@Composable
fun GlowSurface(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Box(modifier = Modifier.fillMaxSize(), content = content)
    }
}

@Composable
fun VehiclePill(
    vehicle: Vehicle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    expanded: Boolean = false
) {
    val reduceMotion = LocalAccessibilitySettings.current.reduceMotion
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(if (reduceMotion) 0 else 220, easing = FastOutSlowInEasing),
        label = "vehicle_pill_chevron"
    )
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        border = BorderStroke(
            width = 1.dp,
            color = if (expanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (expanded) MaterialTheme.colorScheme.surfaceContainerHighest
            else MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(46.dp).clip(MaterialTheme.shapes.medium).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                val path = vehicle.photoPath
                if (path != null) {
                    AsyncImage(
                        model = java.io.File(path),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(46.dp).clip(MaterialTheme.shapes.medium)
                    )
                } else {
                    Icon(painterResource(MotoIcons.DirectionsCar), contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(vehicle.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val isEn = LocalAppLanguage.current == AppLanguage.EN
                Text(
                    vehicle.plate + " · " + vehicle.sources.joinToString(" + ") { it.kind.label(isEn) },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                painterResource(MotoIcons.KeyboardArrowDown),
                contentDescription = null,
                tint = if (expanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.graphicsLayer { rotationZ = rotation }
            )
        }
    }
}

@Composable
fun AllVehiclesPill(
    vehicleCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    expanded: Boolean = false
) {
    val reduceMotion = LocalAccessibilitySettings.current.reduceMotion
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(if (reduceMotion) 0 else 220, easing = FastOutSlowInEasing),
        label = "all_vehicles_pill_chevron"
    )
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        border = BorderStroke(
            width = 1.dp,
            color = if (expanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
            else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.32f)
        )
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(46.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(MotoIcons.BarChart),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    tr("Wszystkie pojazdy", "All vehicles"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    tr("Cały garaż · $vehicleCount pojazdów", "Whole garage · $vehicleCount vehicles"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                painterResource(MotoIcons.KeyboardArrowDown),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.graphicsLayer { rotationZ = rotation }
            )
        }
    }
}

@Composable
fun entryTitle(entry: Entry): String = entry.expense?.name ?: tr("Tankowanie", "Refueling")

@Composable
fun entrySubtitle(
    entry: Entry,
    sourceLabel: String?,
    consumption: Double? = null,
    unit: String = "l"
): String {
    val isEn = LocalAppLanguage.current == AppLanguage.EN
    val odometer = entry.odometer?.let { DateUtils.formatKm(it) }
    if (entry.refueling != null) {
        val ref = entry.refueling
        val label = sourceLabel ?: tr("Paliwo", "Fuel")
        val locale = appLocale()
        val consumptionText = consumption?.let { " · " + String.format(locale, "%.1f", it) + " $unit/100 km" } ?: ""
        return label + " · " + String.format(locale, "%.1f", ref.amount) + " " + unit + consumptionText + (odometer?.let { " · " + it } ?: "")
    }
    val expense = entry.expense ?: return ""
    val service = expense.service
    val categoryText = if (service != null) service.serviceCategory.label(isEn) else expense.category.label(isEn)
    val nextParts = mutableListOf<String>()
    expense.policy?.validUntil?.let { nextParts.add(DateUtils.formatDate(it)) }
    expense.inspection?.nextDate?.let { nextParts.add(DateUtils.formatDate(it)) }
    service?.nextDate?.let { nextParts.add(DateUtils.formatDate(it)) }
    service?.nextOdometer?.let { nextParts.add(DateUtils.formatKm(it)) }
    expense.leasing?.nextDate?.let { nextParts.add(DateUtils.formatDate(it)) }
    expense.other?.nextDate?.let { nextParts.add(DateUtils.formatDate(it)) }
    var text = categoryText + (odometer?.let { " · " + it } ?: "")
    if (nextParts.isNotEmpty()) {
        val nextPrefix = tr(" · Następny: ", " · Next: ")
        val orJoiner = tr(" lub ", " or ")
        text = text + nextPrefix + nextParts.joinToString(orJoiner)
    }
    return text
}

@Composable
private fun entryIcon(entry: Entry): Triple<Int, Color, Color> {
    val expense = entry.expense
    val c = MaterialTheme.colorScheme
    return when {
        entry.refueling != null -> Triple(MotoIcons.LocalGasStation, c.primary, c.primaryContainer)
        expense?.category == ExpenseCategory.INSURANCE -> Triple(MotoIcons.Shield, c.tertiary, c.tertiaryContainer)
        expense?.category == ExpenseCategory.INSPECTION -> Triple(MotoIcons.Search, c.tertiary, c.tertiaryContainer)
        expense?.category == ExpenseCategory.SERVICE -> Triple(MotoIcons.Build, c.secondary, c.secondaryContainer)
        expense?.category == ExpenseCategory.LEASING -> Triple(MotoIcons.Payments, c.secondary, c.secondaryContainer)
        else -> Triple(MotoIcons.ReceiptLong, c.onSurfaceVariant, c.surfaceContainerHighest)
    }
}

@Composable
fun EntryRow(
    entry: Entry,
    sourceLabel: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    consumption: Double? = null,
    unit: String = "l",
    vehicleBadge: String? = null
) {
    val (iconRes, tint, container) = entryIcon(entry)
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
                Icon(painterResource(iconRes), contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(entryTitle(entry), style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    entrySubtitle(entry, sourceLabel, consumption, unit),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (vehicleBadge != null) {
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHighest
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painterResource(MotoIcons.DirectionsCar),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                vehicleBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(DateUtils.formatMoney(entry.cost), style = MaterialTheme.typography.titleSmall)
                Text(DateUtils.formatDate(entry.date), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(8.dp))
        }
    }
}
