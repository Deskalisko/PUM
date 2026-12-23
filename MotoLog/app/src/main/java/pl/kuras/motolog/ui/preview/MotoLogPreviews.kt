package pl.kuras.motolog.ui.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.PowerSource
import pl.kuras.motolog.domain.model.Vehicle
import pl.kuras.motolog.ui.components.GlowSurface
import pl.kuras.motolog.ui.components.VehicleSelector
import pl.kuras.motolog.ui.theme.MotoLogTheme

private val sampleVehicles = listOf(
    Vehicle(
        id = 1L,
        make = "Skoda",
        model = "Octavia",
        plate = "RZ 8LPG",
        year = 2019,
        initialOdometer = 128_450L,
        photoPath = null,
        sources = listOf(
            PowerSource(id = 1L, vehicleId = 1L, kind = FuelKind.LPG, capacity = 42.0, consumption = 9.2),
            PowerSource(id = 2L, vehicleId = 1L, kind = FuelKind.PETROL_95, capacity = 50.0, consumption = 6.8)
        )
    ),
    Vehicle(
        id = 2L,
        make = "Yamaha",
        model = "MT-07",
        plate = "RZ 07MT",
        year = 2022,
        initialOdometer = 18_320L,
        photoPath = null,
        sources = listOf(
            PowerSource(id = 3L, vehicleId = 2L, kind = FuelKind.PETROL_95, capacity = 14.0, consumption = 4.3)
        )
    )
)

@Composable
private fun MotoLogPreviewSample(isTablet: Boolean = false) {
    GlowSurface {
        val content: @Composable (Modifier) -> Unit = { mod ->
            Column(
                modifier = mod.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VehicleSelector(
                    vehicles = sampleVehicles,
                    active = sampleVehicles.first(),
                    odometerFor = { it.initialOdometer },
                    onSelect = {},
                    onAddVehicle = {},
                    onEditVehicle = {}
                )
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text(
                            "Szacowany zasięg",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "642 km",
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "LPG 248 km · PB 394 km",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PreviewMetricTile("Koszty w tym mies.", "842,50 zł", Modifier.weight(1f))
                    PreviewMetricTile("Przebieg", "128 450 km", Modifier.weight(1f))
                }
            }
        }

        if (isTablet) {
            Row(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                content(Modifier.weight(0.55f))
                Column(
                    modifier = Modifier.weight(0.45f).padding(top = 16.dp, end = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Ostatnie wpisy", style = MaterialTheme.typography.titleMedium)
                    PreviewMetricTile("Tankowanie · LPG", "124,80 zł · 9,2 l/100 km", Modifier.fillMaxWidth())
                    PreviewMetricTile("Serwis okresowy", "480,00 zł · 128 100 km", Modifier.fillMaxWidth())
                }
            }
        } else {
            content(Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun PreviewMetricTile(title: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Preview(name = "MotoLog · Dark (Phone)", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun MotoLogHomeDarkPreview() {
    MotoLogTheme(darkTheme = true) {
        MotoLogPreviewSample(isTablet = false)
    }
}

@Preview(name = "MotoLog · Light (Phone)", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun MotoLogHomeLightPreview() {
    MotoLogTheme(darkTheme = false) {
        MotoLogPreviewSample(isTablet = false)
    }
}

@Preview(
    name = "MotoLog · Dark (Tablet)",
    showBackground = true,
    device = "spec:width=1280dp,height=800dp,dpi=240"
)
@Composable
private fun MotoLogTabletDarkPreview() {
    MotoLogTheme(darkTheme = true) {
        MotoLogPreviewSample(isTablet = true)
    }
}
