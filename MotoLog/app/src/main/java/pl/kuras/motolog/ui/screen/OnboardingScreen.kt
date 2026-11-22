package pl.kuras.motolog.ui.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import pl.kuras.motolog.ui.components.GlowSurface

private const val STEP_COUNT = 6

private val demoTitles = listOf(
    "Witaj w MotoLog",
    "Dodaj pojazd",
    "Zapisuj tankowania",
    "Dodawaj wydatki",
    "Czytaj analizy",
    "Przykładowa historia"
)

private val demoDescriptions = listOf(
    "Twój dziennik pojazdu — tankowania, koszty, serwisy i przypomnienia. Wszystko lokalnie, bez konta i bez internetu.",
    "W zakładce Dodaj wybierasz pojazd. Uzupełnij markę, model, rejestrację i rocznik, wskaż źródło zasilania i jego pojemność oraz aktualny przebieg. Bez pojazdu nie zapiszesz wpisów, ale możesz najpierw przejść ten instruktaż.",
    "Tankowanie zapisujesz z datą, stanem licznika, ilością i kosztem. Włącz „do pełna”, żeby spalanie liczyło się poprawnie. Możesz też zeskanować paragon — OCR uzupełni ilość i cenę.",
    "Wydatki to polisy, przeglądy, serwisy, leasing i inne koszty. Przy każdym możesz ustawić przypomnienie z datą i godziną — aplikacja powiadomi Cię wcześniej.",
    "Start pokazuje zasięg, wydatki miesiąca, przebieg i średnie spalanie (liczone z pełnych tankowań). Analizy dodają prognozę budżetu i wykresy kosztów.",
    "Tak będą wyglądać Twoje wpisy. Poniżej przykładowe dane — po dodaniu pojazdu zobaczysz tu własną historię."
)

@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    val progress by animateFloatAsState((step + 1).toFloat() / STEP_COUNT, tween(320), label = "progress")

    GlowSurface {
        Column(Modifier.fillMaxSize()) {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(24.dp))
                Text("INSTRUKTOR", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(6.dp)
                )
                Spacer(Modifier.height(20.dp))
                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        (fadeIn(tween(240)) + slideInVertically(tween(240)) { it / 10 }) togetherWith
                            (fadeOut(tween(140)) + slideOutVertically(tween(140)) { -it / 10 })
                    },
                    label = "tutorialStep"
                ) { current ->
                    Column {
                        Text(demoTitles[current], style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            demoDescriptions[current],
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(20.dp))
                        when (current) {
                            1 -> VehicleDemo()
                            2 -> FuelDemo()
                            3 -> ExpenseDemo()
                            4 -> StartDemo()
                            5 -> ExampleHistory()
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }

            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDone) { Text("Pomiń") }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (step > 0) {
                        TextButton(onClick = { step-- }) { Text("Wstecz") }
                    }
                    Button(onClick = {
                        if (step < STEP_COUNT - 1) step++ else onDone()
                    }) {
                        Text(if (step < STEP_COUNT - 1) "Dalej" else "Zaczynamy")
                    }
                }
            }
        }
    }
}

@Composable
private fun DemoField(label: String, value: String, hint: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(4.dp))
            Text(hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun VehicleDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DemoField("MARKA I MODEL", "Toyota Corolla", "Tu wpisujesz markę i model pojazdu.")
        DemoField("NUMER REJESTRACYJNY", "RZ 12345", "Numer rejestracyjny musi być unikalny.")
        DemoField("ROCZNIK", "2020", "Rok produkcji — do walidacji i statystyk.")
        DemoField("ŹRÓDŁO ZASILANIA", "Benzyna 95 · 50 l", "Wybierz paliwo lub prąd i podaj pojemność zbiornika/baterii.")
        DemoField("AKTUALNY PRZEBIEG", "150 000 km", "Stan licznika w dniu dodania pojazdu.")
    }
}

@Composable
private fun FuelDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DemoField("DATA", "22 lis 2026", "Data tankowania.")
        DemoField("STAN LICZNIKA", "152 300 km", "Przebieg z licznika — bez niego nie policzymy spalania.")
        DemoField("ILOŚĆ I KOSZT", "38,5 l · 250,00 zł", "Możesz zeskanować paragon, a OCR uzupełni pola.")
        DemoField("DO PEŁNA", "Tak", "Spalanie liczymy tylko między kolejnymi pełnymi tankowaniami.")
    }
}

@Composable
private fun ExpenseDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DemoRow(Icons.Filled.ReceiptLong, "Polisa, przegląd, serwis, leasing", "Wybierz kategorię i podaj koszt.")
        DemoRow(Icons.Filled.LocalGasStation, "Serwis z następnym terminem", "Możesz podać datę lub przebieg następnej wizyty.")
        DemoRow(Icons.Filled.Notifications, "Przypomnienie", "Ustaw datę i godzinę — dostaniesz powiadomienie.")
    }
}

@Composable
private fun StartDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DemoRow(Icons.Filled.DirectionsCar, "Karta zasięgu", "Szacowany zasięg z pojemności i średniego spalania.")
        DemoRow(Icons.Filled.BarChart, "Kafelki statystyk", "Wydatki miesiąca, przebieg, spalanie i liczba wpisów.")
        DemoRow(Icons.Filled.LocalGasStation, "Ostatnie wpisy", "Dotknij wpisu, aby go edytować.")
    }
}

@Composable
private fun DemoRow(icon: ImageVector, title: String, subtitle: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(36.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ExampleHistory() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("PRZYKŁAD", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        DemoEntry(Icons.Filled.LocalGasStation, "Benzyna 95 · 38,5 l", "Tankowanie do pełna · 22 lis 2026", "250,00 zł")
        DemoEntry(Icons.Filled.ReceiptLong, "Serwis · Olej i filtry", "Następny: 1 300 km lub 12 maj 2027", "890,00 zł")
        DemoEntry(Icons.Filled.Notifications, "Polisa OC", "Następny: 12 gru 2026", "1 240,00 zł")
        Text(
            "Po dodaniu pojazdu ta lista pokaże Twoje prawdziwe wpisy.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DemoEntry(icon: ImageVector, title: String, subtitle: String, amount: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(40.dp).background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(amount, style = MaterialTheme.typography.titleSmall)
        }
    }
}
