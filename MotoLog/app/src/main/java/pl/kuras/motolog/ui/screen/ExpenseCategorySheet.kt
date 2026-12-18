package pl.kuras.motolog.ui.screen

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
import androidx.annotation.DrawableRes
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.ui.i18n.tr
import pl.kuras.motolog.ui.icons.MotoIcons

private data class CategoryOption(
    val category: ExpenseCategory,
    val titlePl: String,
    val titleEn: String,
    val subtitlePl: String,
    val subtitleEn: String,
    @DrawableRes val iconRes: Int
)

private val options = listOf(
    CategoryOption(ExpenseCategory.INSURANCE, "Polisa", "Insurance", "OC, AC, NNW, Assistance", "Liability, comprehensive, roadside", MotoIcons.Shield),
    CategoryOption(ExpenseCategory.INSPECTION, "Przegląd", "Inspection", "Badanie i następny termin", "Technical check & next due date", MotoIcons.Check),
    CategoryOption(ExpenseCategory.SERVICE, "Serwis", "Service", "Naprawy, części i warsztat", "Repairs, parts & workshop", MotoIcons.Build),
    CategoryOption(ExpenseCategory.LEASING, "Leasing / rata", "Leasing / loan", "Cykliczna płatność", "Recurring payment", MotoIcons.Payments),
    CategoryOption(ExpenseCategory.OTHER, "Inny", "Other", "Własna nazwa i termin", "Custom name & due date", MotoIcons.MoreHoriz)
)

@Composable
private fun categoryColors(category: ExpenseCategory): Pair<Color, Color> = when (category) {
    ExpenseCategory.INSURANCE -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
    ExpenseCategory.INSPECTION -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    ExpenseCategory.SERVICE -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    ExpenseCategory.LEASING -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    ExpenseCategory.OTHER -> MaterialTheme.colorScheme.surfaceContainerHighest to MaterialTheme.colorScheme.onSurfaceVariant
}

@Composable
fun ExpenseCategorySheet(onDismiss: () -> Unit, onSelect: (ExpenseCategory) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Rodzaj wydatku", "Expense category"), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            IconButton(onClick = onDismiss) {
                Icon(painterResource(MotoIcons.Close), contentDescription = tr("Zamknij", "Close"))
            }
        }
        Spacer(Modifier.height(8.dp))
        CategoryRow(options[0], options[1], onSelect)
        Spacer(Modifier.height(10.dp))
        CategoryRow(options[2], options[3], onSelect)
        Spacer(Modifier.height(10.dp))
        CategoryCard(options[4], onClick = { onSelect(options[4].category) })
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
internal fun ExpenseCategoryPreviewGrid(onSelect: (ExpenseCategory) -> Unit = {}) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        CategoryRow(options[0], options[1], onSelect)
        CategoryRow(options[2], options[3], onSelect)
        CategoryCard(options[4], onClick = { onSelect(options[4].category) })
    }
}

@Composable
private fun CategoryRow(first: CategoryOption, second: CategoryOption, onSelect: (ExpenseCategory) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        CategoryCard(first, Modifier.weight(1f)) { onSelect(first.category) }
        CategoryCard(second, Modifier.weight(1f)) { onSelect(second.category) }
    }
}

@Composable
private fun CategoryCard(option: CategoryOption, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val (container, tint) = categoryColors(option.category)
    Card(
        onClick = onClick,
        modifier = modifier.height(132.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Column(Modifier.padding(14.dp)) {
            Box(
                Modifier.size(46.dp).background(container, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(option.iconRes), contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(tr(option.titlePl, option.titleEn), style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                tr(option.subtitlePl, option.subtitleEn),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ChangeCategoryButton(onClick: () -> Unit) {
    FilledTonalButton(onClick = onClick) {
        Icon(
            painterResource(MotoIcons.ArrowForward),
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(tr("Zmień rodzaj wydatku", "Change expense category"))
    }
}
