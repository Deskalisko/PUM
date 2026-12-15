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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.annotation.DrawableRes
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import pl.kuras.motolog.ui.components.GlowSurface
import pl.kuras.motolog.ui.components.LocalWindowWidthClass
import pl.kuras.motolog.ui.components.WindowWidthClass
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.LocalAppLanguage
import pl.kuras.motolog.ui.i18n.tr
import pl.kuras.motolog.ui.icons.MotoIcons

private const val STEP_COUNT = 6

private val demoTitlesPl = listOf(
    "Witaj w MotoLog",
    "Dodaj pojazd",
    "Zapisuj tankowania",
    "Dodawaj wydatki",
    "Czytaj analizy",
    "Przykładowa historia"
)

private val demoTitlesEn = listOf(
    "Welcome to MotoLog",
    "Add a vehicle",
    "Log refuelings",
    "Track expenses",
    "Read analytics",
    "Sample history"
)

private val demoDescriptionsPl = listOf(
    "Twój dziennik pojazdu — tankowania, koszty, serwisy i przypomnienia. Wszystko lokalnie, bez konta i bez internetu.",
    "W zakładce Dodaj wybierasz pojazd. Uzupełnij markę, model, rejestrację i rocznik, wskaż źródło zasilania i jego pojemność oraz aktualny przebieg. Bez pojazdu nie zapiszesz wpisów, ale możesz najpierw przejść ten instruktaż.",
    "Tankowanie zapisujesz z datą, stanem licznika, ilością i kosztem. Włącz „do pełna”, żeby spalanie liczyło się poprawnie. Możesz też zeskanować paragon — OCR uzupełni ilość i cenę.",
    "Wydatki to polisy, przeglądy, serwisy, leasing i inne koszty. Przy każdym możesz ustawić przypomnienie z datą i godziną — aplikacja powiadomi Cię wcześniej.",
    "Start pokazuje zasięg, wydatki miesiąca, przebieg i średnie spalanie (liczone z pełnych tankowań). Analizy dodają prognozę budżetu i wykresy kosztów.",
    "Tak będą wyglądać Twoje wpisy. Poniżej przykładowe dane — po dodaniu pojazdu zobaczysz tu własną historię."
)

private val demoDescriptionsEn = listOf(
    "Your vehicle logbook — refuelings, costs, services, and reminders. Everything stays local, with no account or internet required.",
    "In the Add tab, pick your vehicle. Enter make, model, plate, and year, choose power source and capacity, plus current odometer. You need a vehicle to save entries, or you can finish this guide first.",
    "Log refuelings with date, odometer, amount, and cost. Enable 'full tank' for accurate consumption. You can also scan a receipt — OCR fills in amount and price.",
    "Expenses cover policies, inspections, service, leasing, and other costs. Set reminders with date and time so the app notifies you ahead of due dates.",
    "Home shows estimated range, monthly spend, odometer, and average consumption. Analytics adds budget forecasts and cost charts.",
    "This is how your entries will look. Below is sample data — once you add a vehicle, your own history appears here."
)

@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    val progress by animateFloatAsState((step + 1).toFloat() / STEP_COUNT, tween(320), label = "progress")
    val widthClass = LocalWindowWidthClass.current
    val isExpanded = widthClass == WindowWidthClass.Expanded
    val isEn = LocalAppLanguage.current == AppLanguage.EN
    val demoTitles = if (isEn) demoTitlesEn else demoTitlesPl
    val demoDescriptions = if (isEn) demoDescriptionsEn else demoDescriptionsPl

    GlowSurface {
        if (isExpanded) {
            Column(Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 20.dp)) {
                Text(tr("INSTRUKTOR", "GUIDE"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(6.dp)
                )
                Spacer(Modifier.height(24.dp))
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(0.45f).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.Center
                    ) {
                        AnimatedContent(targetState = step, label = "tutorialText") { current ->
                            Column {
                                Text(demoTitles[current], style = MaterialTheme.typography.headlineLarge)
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    demoDescriptions[current],
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier.weight(0.55f).fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            Modifier.fillMaxWidth().widthIn(max = 560.dp).verticalScroll(rememberScrollState())
                        ) {
                            AnimatedContent(targetState = step, label = "tutorialPreview") { current ->
                                when (current) {
                                    0 -> DemoField(
                                        tr("TRYB OFFLINE", "OFFLINE MODE"),
                                        tr("100% lokalnie na urządzeniu", "100% local on your device"),
                                        tr("Wszystkie dane pojazdów i paragonów zostają w Twoim telefonie lub tablecie.", "All vehicle and receipt data stays on your phone or tablet.")
                                    )
                                    1 -> VehicleDemo()
                                    2 -> FuelDemo()
                                    3 -> ExpenseDemo()
                                    4 -> StartDemo()
                                    else -> ExampleHistory()
                                }
                            }
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth().padding(top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDone) { Text(tr("Pomiń", "Skip")) }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (step > 0) {
                            TextButton(onClick = { step-- }) { Text(tr("Wstecz", "Back")) }
                        }
                        Button(onClick = {
                            if (step < STEP_COUNT - 1) step++ else onDone()
                        }) {
                            Text(if (step < STEP_COUNT - 1) tr("Dalej", "Next") else tr("Zaczynamy", "Get started"))
                        }
                    }
                }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                Column(
                    Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
                ) {
                    Spacer(Modifier.height(24.dp))
                    Text(tr("INSTRUKTOR", "GUIDE"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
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
                    TextButton(onClick = onDone) { Text(tr("Pomiń", "Skip")) }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (step > 0) {
                            TextButton(onClick = { step-- }) { Text(tr("Wstecz", "Back")) }
                        }
                        Button(onClick = {
                            if (step < STEP_COUNT - 1) step++ else onDone()
                        }) {
                            Text(if (step < STEP_COUNT - 1) tr("Dalej", "Next") else tr("Zaczynamy", "Get started"))
                        }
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
        DemoField(tr("MARKA I MODEL", "MAKE & MODEL"), "Sedan 1.6", tr("Tu wpisujesz markę i model pojazdu.", "Enter your vehicle's make and model."))
        DemoField(tr("NUMER REJESTRACYJNY", "LICENSE PLATE"), "RZ 12345", tr("Numer rejestracyjny musi być unikalny.", "License plate must be unique."))
        DemoField(tr("ROCZNIK", "YEAR"), "2020", tr("Rok produkcji — do walidacji i statystyk.", "Production year — for validation and stats."))
        DemoField(tr("ŹRÓDŁO ZASILANIA", "POWER SOURCE"), tr("Benzyna 95 · 50 l", "Petrol 95 · 50 l"), tr("Wybierz paliwo lub prąd i podaj pojemność zbiornika/baterii.", "Select fuel or electric and enter tank/battery capacity."))
        DemoField(tr("AKTUALNY PRZEBIEG", "CURRENT ODOMETER"), "150 000 km", tr("Stan licznika w dniu dodania pojazdu.", "Odometer reading when adding the vehicle."))
    }
}

@Composable
private fun FuelDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DemoField(tr("DATA", "DATE"), tr("22 lis 2026", "22 Nov 2026"), tr("Data tankowania.", "Refueling date."))
        DemoField(tr("STAN LICZNIKA", "ODOMETER"), "152 300 km", tr("Przebieg z licznika — bez niego nie policzymy spalania.", "Odometer reading — needed to compute consumption."))
        DemoField(tr("ILOŚĆ I KOSZT", "AMOUNT & COST"), tr("38,5 l · 250,00 zł", "38.5 l · 250.00 PLN"), tr("Możesz zeskanować paragon, a OCR uzupełni pola.", "You can scan a receipt and OCR will fill the fields."))
        DemoField(tr("DO PEŁNA", "FULL TANK"), tr("Tak", "Yes"), tr("Spalanie liczymy tylko między kolejnymi pełnymi tankowaniami.", "Consumption is calculated between consecutive full tanks."))
    }
}

@Composable
private fun ExpenseDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DemoRow(MotoIcons.ReceiptLong, tr("Polisa, przegląd, serwis, leasing", "Policy, inspection, service, leasing"), tr("Wybierz kategorię i podaj koszt.", "Choose a category and enter the cost."))
        DemoRow(MotoIcons.LocalGasStation, tr("Serwis z następnym terminem", "Service with next due date"), tr("Możesz podać datę lub przebieg następnej wizyty.", "You can specify the date or odometer for the next visit."))
        DemoRow(MotoIcons.Notifications, tr("Przypomnienie", "Reminder"), tr("Ustaw datę i godzinę — dostaniesz powiadomienie.", "Set date and time — you'll get a notification."))
    }
}

@Composable
private fun StartDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DemoRow(MotoIcons.DirectionsCar, tr("Karta zasięgu", "Range card"), tr("Szacowany zasięg z pojemności i średniego spalania.", "Estimated range from capacity and average consumption."))
        DemoRow(MotoIcons.BarChart, tr("Kafelki statystyk", "Stats tiles"), tr("Wydatki miesiąca, przebieg, spalanie i liczba wpisów.", "Monthly spend, odometer, consumption, and entry count."))
        DemoRow(MotoIcons.LocalGasStation, tr("Ostatnie wpisy", "Recent entries"), tr("Dotknij wpisu, aby go edytować.", "Tap an entry to edit it."))
    }
}

@Composable
private fun DemoRow(@DrawableRes iconRes: Int, title: String, subtitle: String) {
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
                Icon(painterResource(iconRes), contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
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
        Text(tr("PRZYKŁAD", "EXAMPLE"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        DemoEntry(MotoIcons.LocalGasStation, tr("Benzyna 95 · 38,5 l", "Petrol 95 · 38.5 l"), tr("Tankowanie do pełna · 22 lis 2026", "Full tank · 22 Nov 2026"), "250,00 zł")
        DemoEntry(MotoIcons.ReceiptLong, tr("Serwis · Olej i filtry", "Service · Oil & filters"), tr("Następny: 1 300 km lub 12 maj 2027", "Next: 1,300 km or 12 May 2027"), "890,00 zł")
        DemoEntry(MotoIcons.Notifications, tr("Polisa OC", "Insurance"), tr("Następny: 12 gru 2026", "Next: 12 Dec 2026"), "1 240,00 zł")
        Text(
            tr("Po dodaniu pojazdu ta lista pokaże Twoje prawdziwe wpisy.", "Once you add a vehicle, this list will show your real entries."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DemoEntry(@DrawableRes iconRes: Int, title: String, subtitle: String, amount: String) {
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
                Icon(painterResource(iconRes), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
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
