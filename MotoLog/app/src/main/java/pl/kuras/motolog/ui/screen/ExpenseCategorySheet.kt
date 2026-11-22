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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import pl.kuras.motolog.domain.model.ExpenseCategory

private data class CategoryOption(
    val category: ExpenseCategory,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val container: Color,
    val tint: Color
)

private val options = listOf(
    CategoryOption(ExpenseCategory.INSURANCE, "Polisa", "OC, AC, NNW, Assistance", Icons.Filled.Shield, Color(0xFF3E3052), Color(0xFFD8BCFA)),
    CategoryOption(ExpenseCategory.INSPECTION, "Przegląd", "Badanie i następny termin", Icons.Filled.Check, Color(0xFF123A47), Color(0xFF8BD9F8)),
    CategoryOption(ExpenseCategory.SERVICE, "Serwis", "Naprawy, części i warsztat", Icons.Filled.Build, Color(0xFF2B471A), Color(0xFFBDF56F)),
    CategoryOption(ExpenseCategory.LEASING, "Leasing / rata", "Cykliczna płatność", Icons.Filled.Payments, Color(0xFF571716), Color(0xFFFFB4AB)),
    CategoryOption(ExpenseCategory.OTHER, "Inny", "Własna nazwa i termin", Icons.Filled.MoreHoriz, Color(0xFF1E251C), Color(0xFFA8B4A4))
)

@Composable
fun ExpenseCategorySheet(onDismiss: () -> Unit, onSelect: (ExpenseCategory) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Rodzaj wydatku", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            IconButton(onClick = onDismiss) {
                Icon(Icons.Filled.Close, contentDescription = "Zamknij")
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
private fun CategoryRow(first: CategoryOption, second: CategoryOption, onSelect: (ExpenseCategory) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        CategoryCard(first, Modifier.weight(1f)) { onSelect(first.category) }
        CategoryCard(second, Modifier.weight(1f)) { onSelect(second.category) }
    }
}

@Composable
private fun CategoryCard(option: CategoryOption, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier.height(132.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Column(Modifier.padding(14.dp)) {
            Box(
                Modifier.size(46.dp).background(option.container, MaterialTheme.shapes.small),
                contentAlignment = Alignment.Center
            ) {
                Icon(option.icon, contentDescription = null, tint = option.tint, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(option.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                option.subtitle,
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
    AssistChip(
        onClick = onClick,
        label = { Text("Zmień rodzaj wydatku") },
        leadingIcon = {
            Icon(
                Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(AssistChipDefaults.IconSize)
            )
        },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            labelColor = MaterialTheme.colorScheme.primary,
            leadingIconContentColor = MaterialTheme.colorScheme.primary
        )
    )
}
