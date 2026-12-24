package pl.kuras.motolog.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.ThemeMode
import pl.kuras.motolog.ui.i18n.tr
import pl.kuras.motolog.ui.icons.MotoIcons
import pl.kuras.motolog.ui.Routes

class TutorialTargetRegistry {
    private val targets = mutableStateMapOf<String, Rect>()

    fun register(key: String, rect: Rect) {
        targets[key] = rect
    }

    operator fun get(key: String): Rect? = targets[key]
}

val LocalTutorialTargetRegistry = compositionLocalOf<TutorialTargetRegistry?> { null }

/**
 * Registers the exact bounding box of a composable for the spotlight tutorial overlay.
 */
@Composable
fun Modifier.tutorialTarget(key: String): Modifier {
    val registry = LocalTutorialTargetRegistry.current ?: return this
    return this.onGloballyPositioned { coordinates ->
        if (coordinates.isAttached) {
            registry.register(key, coordinates.boundsInRoot())
        }
    }
}

private data class SpotlightStep(
    val titlePl: String,
    val titleEn: String,
    val descriptionPl: String,
    val descriptionEn: String,
    val route: String,
    val targetKey: String,
    val fallbackTopFraction: Float,
    val fallbackHeightDp: Float,
    val isSetupStep: Boolean = false,
    val isWidgetPreviewStep: Boolean = false,
    val isAnalyticsPreviewStep: Boolean = false
)

private val TUTORIAL_STEPS = listOf(
    SpotlightStep(
        titlePl = "Ustawienia na start",
        titleEn = "Quick setup",
        descriptionPl = "Wybierz język i motyw.",
        descriptionEn = "Choose your language and theme.",
        route = Routes.HOME,
        targetKey = "target_setup",
        fallbackTopFraction = 0.25f,
        fallbackHeightDp = 180f,
        isSetupStep = true
    ),
    SpotlightStep(
        titlePl = "Wybór pojazdu",
        titleEn = "Vehicle selector",
        descriptionPl = "Tu przełączasz pojazdy (a w Historii także na cały garaż), dodajesz nowy albo edytujesz obecny.",
        descriptionEn = "Switch vehicles (or whole garage in History), add a new one, or edit the current one.",
        route = Routes.HOME,
        targetKey = "target_vehicle_selector",
        fallbackTopFraction = 0.08f,
        fallbackHeightDp = 72f
    ),
    SpotlightStep(
        titlePl = "Zasięg na głównej",
        titleEn = "Home range",
        descriptionPl = "Szacowany zasięg i poziom paliwa. Uwzględnia też dni od ostatniego wpisu.",
        descriptionEn = "Estimated range and fuel level. Also counts days since your last entry.",
        route = Routes.HOME,
        targetKey = "target_home_range",
        fallbackTopFraction = 0.19f,
        fallbackHeightDp = 155f
    ),
    SpotlightStep(
        titlePl = "Wydatki i przebieg",
        titleEn = "Spend and odometer",
        descriptionPl = "Koszty z tego miesiąca, aktualny licznik i najbliższe przypomnienie.",
        descriptionEn = "Current month spend, latest odometer, and your next reminder.",
        route = Routes.HOME,
        targetKey = "target_home_metrics",
        fallbackTopFraction = 0.42f,
        fallbackHeightDp = 120f
    ),
    SpotlightStep(
        titlePl = "Dodaj wpis",
        titleEn = "Add entry",
        descriptionPl = "Kliknij plus, żeby dodać tankowanie (również z paragonu OCR) albo wydatek.",
        descriptionEn = "Tap plus to log a refueling (including OCR receipt scan) or an expense.",
        route = Routes.HOME,
        targetKey = "target_fab_add",
        fallbackTopFraction = 0.80f,
        fallbackHeightDp = 64f
    ),
    SpotlightStep(
        titlePl = "Historia",
        titleEn = "History",
        descriptionPl = "Lista wszystkich tankowań i wydatków. Dotknij wpisu, żeby go edytować lub usunąć.",
        descriptionEn = "All refuelings and expenses. Tap an entry to edit or delete it.",
        route = Routes.HISTORY,
        targetKey = "target_tab_history",
        fallbackTopFraction = 0.90f,
        fallbackHeightDp = 64f
    ),
    SpotlightStep(
        titlePl = "Filtry w historii",
        titleEn = "History filters",
        descriptionPl = "Filtrujesz po kategoriach, a pod przyciskiem Filtry ustawiasz sortowanie i zakres dat.",
        descriptionEn = "Filter by category, and open Filters for sort order and custom date range.",
        route = Routes.HISTORY,
        targetKey = "target_history_filters",
        fallbackTopFraction = 0.18f,
        fallbackHeightDp = 56f
    ),
    SpotlightStep(
        titlePl = "Kalkulator zasięgu",
        titleEn = "Range calculator",
        descriptionPl = "Pokazuje zasięg od dokładnie wpisanego przebiegu, bez doliczania dni od ostatniego wpisu.",
        descriptionEn = "Shows range from the exact odometer you enter, without adding days since the last entry.",
        route = Routes.CALCULATOR,
        targetKey = "target_calc_range",
        fallbackTopFraction = 0.16f,
        fallbackHeightDp = 160f
    ),
    SpotlightStep(
        titlePl = "Analizy",
        titleEn = "Analytics",
        descriptionPl = "Wykresy kosztów, prognoza i porównanie aut w jednym miejscu.",
        descriptionEn = "Cost charts, forecast, and vehicle comparison in one place.",
        route = Routes.ANALYTICS,
        targetKey = "target_tab_analytics",
        fallbackTopFraction = 0.90f,
        fallbackHeightDp = 64f
    ),
    SpotlightStep(
        titlePl = "Klikalne wykresy",
        titleEn = "Interactive charts",
        descriptionPl = "Dotknij słupek miesiąca albo zużycia, żeby otworzyć szczegóły i przejść do wpisów.",
        descriptionEn = "Tap a month or consumption bar to open details and jump to entries.",
        route = Routes.ANALYTICS,
        targetKey = "target_analytics_preview",
        fallbackTopFraction = 0.24f,
        fallbackHeightDp = 150f,
        isAnalyticsPreviewStep = true
    ),
    SpotlightStep(
        titlePl = "Powiadomienia i terminy",
        titleEn = "Notifications & due dates",
        descriptionPl = "Tu ustawisz godzinę i wyprzedzenie alertów, a niżej rozwiniesz listę zaplanowanych przypomnień po dacie i przebiegu.",
        descriptionEn = "Set alert lead time and hour here, and expand the list of scheduled date and mileage reminders below.",
        route = Routes.REMINDERS,
        targetKey = "target_settings_content",
        fallbackTopFraction = 0.12f,
        fallbackHeightDp = 240f
    ),
    SpotlightStep(
        titlePl = "Ustawienia",
        titleEn = "Settings",
        descriptionPl = "Jedno miejsce na wygląd, powiadomienia, kopie CSV, dostępność i pomoc. Na tablecie lista i szczegóły otwierają się obok siebie.",
        descriptionEn = "One place for appearance, notifications, CSV backups, accessibility, and help. On tablets, the list and details open side by side.",
        route = Routes.MORE,
        targetKey = "target_tab_more",
        fallbackTopFraction = 0.90f,
        fallbackHeightDp = 64f
    ),
    SpotlightStep(
        titlePl = "Dane i kopia CSV",
        titleEn = "Data & CSV backup",
        descriptionPl = "Ręczny eksport i import CSV, przypomnienie co 30 dni oraz opcjonalna automatyczna kopia zapasowa do wybranego folderu.",
        descriptionEn = "Manual CSV export and import, a 30-day backup reminder, and optional automatic backups to a chosen folder.",
        route = Routes.SETTINGS,
        targetKey = "target_settings_content",
        fallbackTopFraction = 0.12f,
        fallbackHeightDp = 280f
    ),
    SpotlightStep(
        titlePl = "Widżet i szybkie skróty",
        titleEn = "Widget and quick shortcuts",
        descriptionPl = "Na pulpicie telefonu możesz dodać widżet MotoLog i dopisywać tankowania albo wydatki jednym kliknięciem. Jeśli masz kilka aut, przewijaj je na widżecie w górę i w dół. Po przytrzymaniu ikony aplikacji wyskoczą też szybkie skróty, w tym skanowanie paragonu.",
        descriptionEn = "Add the MotoLog widget to your home screen to log refuelings or expenses in one tap. With multiple vehicles, scroll up and down right on the widget. Long-press the app icon for quick shortcuts, including receipt scanning.",
        route = Routes.HOME,
        targetKey = "target_widget_preview",
        fallbackTopFraction = 0.24f,
        fallbackHeightDp = 150f,
        isWidgetPreviewStep = true
    )
)

@Composable
fun TutorialOverlay(
    currentLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    currentTheme: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    onNavigateToRoute: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val registry = LocalTutorialTargetRegistry.current
    var currentStepIndex by rememberSaveable { mutableIntStateOf(0) }
    val totalSteps = TUTORIAL_STEPS.size
    val currentStep = TUTORIAL_STEPS[currentStepIndex]
    val density = LocalDensity.current

    LaunchedEffect(currentStepIndex) {
        if (!currentStep.isSetupStep) {
            onNavigateToRoute(currentStep.route)
        }
    }

    BackHandler {
        onDismiss()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { /* Consume touches while spotlight is active */ }
    ) {
        val screenWidthPx = constraints.maxWidth.toFloat()
        val screenHeightPx = constraints.maxHeight.toFloat()

        val registeredRect = registry?.get(currentStep.targetKey)
        val rawRect = registeredRect ?: Rect(
            left = with(density) { 12.dp.toPx() },
            top = screenHeightPx * currentStep.fallbackTopFraction,
            right = screenWidthPx - with(density) { 12.dp.toPx() },
            bottom = screenHeightPx * currentStep.fallbackTopFraction + with(density) { currentStep.fallbackHeightDp.dp.toPx() }
        )

        val paddingPx = with(density) { 6.dp.toPx() }
        val inflatedRect = Rect(
            left = (rawRect.left - paddingPx).coerceAtLeast(4f),
            top = (rawRect.top - paddingPx).coerceAtLeast(4f),
            right = (rawRect.right + paddingPx).coerceAtMost(screenWidthPx - 4f),
            bottom = (rawRect.bottom + paddingPx).coerceAtMost(screenHeightPx - 4f)
        )

        val isCenteredStep = currentStep.isSetupStep || currentStep.isWidgetPreviewStep || currentStep.isAnalyticsPreviewStep
        val spotlightAlpha by animateFloatAsState(
            targetValue = if (!isCenteredStep && registeredRect != null) 1f else 0f,
            animationSpec = tween(220, easing = FastOutSlowInEasing),
            label = "spot_alpha"
        )
        val spotAnimMs = if (isCenteredStep || registeredRect == null) 0 else 280
        val animatedLeft by animateFloatAsState(inflatedRect.left, tween(spotAnimMs, easing = FastOutSlowInEasing), label = "spot_l")
        val animatedTop by animateFloatAsState(inflatedRect.top, tween(spotAnimMs, easing = FastOutSlowInEasing), label = "spot_t")
        val animatedRight by animateFloatAsState(inflatedRect.right, tween(spotAnimMs, easing = FastOutSlowInEasing), label = "spot_r")
        val animatedBottom by animateFloatAsState(inflatedRect.bottom, tween(spotAnimMs, easing = FastOutSlowInEasing), label = "spot_b")

        val spotlightTopLeft = Offset(animatedLeft, animatedTop)
        val spotlightSize = Size(
            (animatedRight - animatedLeft).coerceAtLeast(10f),
            (animatedBottom - animatedTop).coerceAtLeast(10f)
        )

        val outlineColor = MaterialTheme.colorScheme.primary
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        ) {
            drawRect(color = Color.Black.copy(alpha = 0.80f))
            if (spotlightAlpha > 0.01f) {
                drawRoundRect(
                    color = Color.Black.copy(alpha = spotlightAlpha),
                    topLeft = spotlightTopLeft,
                    size = spotlightSize,
                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                    blendMode = BlendMode.DstOut
                )
                drawRoundRect(
                    color = outlineColor.copy(alpha = spotlightAlpha),
                    topLeft = spotlightTopLeft,
                    size = spotlightSize,
                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                    style = Stroke(width = 2.5.dp.toPx())
                )
            }
        }

        val isTargetNearBottom = !isCenteredStep && inflatedRect.center.y > screenHeightPx * 0.60f
        val cardAlignment = when {
            isCenteredStep -> Alignment.Center
            isTargetNearBottom -> Alignment.TopCenter
            else -> Alignment.BottomCenter
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = if (isCenteredStep) 24.dp else if (isTargetNearBottom) 56.dp else 0.dp,
                    bottom = if (isCenteredStep) 24.dp else if (!isTargetNearBottom) 36.dp else 0.dp
                ),
            contentAlignment = cardAlignment
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = tr(
                                    "Krok ${currentStepIndex + 1} / $totalSteps",
                                    "Step ${currentStepIndex + 1} / $totalSteps"
                                ),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        TextButton(
                            onClick = onDismiss,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = tr("Pomiń", "Skip"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    AnimatedContent(
                        targetState = currentStep,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(180)) },
                        label = "tutorial_step_content"
                    ) { step ->
                        if (step.isAnalyticsPreviewStep) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = tr(step.titlePl, step.titleEn),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = tr(step.descriptionPl, step.descriptionEn),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Card(
                                        shape = RoundedCornerShape(18.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = tr("Koszty", "Costs"),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.Bottom
                                            ) {
                                                listOf(0.45f, 0.72f, 1f, 0.6f).forEachIndexed { idx, frac ->
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height((48 * frac).dp)
                                                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                                            .background(
                                                                if (idx == 2) MaterialTheme.colorScheme.primary
                                                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
                                                            )
                                                    )
                                                }
                                            }
                                            Text(
                                                text = tr("Słupek → miesiąc", "Bar → month"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Card(
                                        shape = RoundedCornerShape(18.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = tr("Zużycie", "Consumption"),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.Bottom
                                            ) {
                                                listOf(0.8f, 0.62f, 0.92f, 0.7f).forEachIndexed { idx, frac ->
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height((48 * frac).dp)
                                                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                                            .background(
                                                                if (idx == 2) Color(0xFFBDF56F)
                                                                else MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
                                                            )
                                                    )
                                                }
                                            }
                                            Text(
                                                text = tr("Słupek → tankowanie", "Bar → refueling"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        } else if (step.isWidgetPreviewStep) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = tr(step.titlePl, step.titleEn),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = tr(step.descriptionPl, step.descriptionEn),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                // Mockup of the 4x1 home-screen widget
                                Card(
                                    shape = RoundedCornerShape(22.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 14.dp, end = 10.dp, top = 12.dp, bottom = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Toyota RAV4",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "~485 km",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(30.dp)
                                                        .clip(RoundedCornerShape(15.dp))
                                                        .background(Color(0xFFBDF56F)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = tr("+ Tankowanie", "+ Refuel"),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = Color(0xFF17270B)
                                                    )
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(30.dp)
                                                        .clip(RoundedCornerShape(15.dp))
                                                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = tr("+ Wydatek", "+ Expense"),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            repeat(3) { idx ->
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (idx == 0) MaterialTheme.colorScheme.primary
                                                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                                        )
                                                )
                                            }
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    listOf(
                                        Pair(MotoIcons.LocalGasStation, tr("Tankowanie", "Refuel")),
                                        Pair(MotoIcons.PhotoCamera, tr("Skanuj", "Scan")),
                                        Pair(MotoIcons.ReceiptLong, tr("Wydatek", "Expense"))
                                    ).forEach { (iconRes, label) ->
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    painterResource(iconRes),
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        } else if (step.isSetupStep) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = tr(step.titlePl, step.titleEn),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = tr(step.descriptionPl, step.descriptionEn),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(tr("Język", "Language"), style = MaterialTheme.typography.labelLarge)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilterChip(
                                            selected = currentLanguage == AppLanguage.PL,
                                            onClick = { onLanguageChange(AppLanguage.PL) },
                                            label = { Text("Polski") }
                                        )
                                        FilterChip(
                                            selected = currentLanguage == AppLanguage.EN,
                                            onClick = { onLanguageChange(AppLanguage.EN) },
                                            label = { Text("English") }
                                        )
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(tr("Motyw", "Theme"), style = MaterialTheme.typography.labelLarge)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilterChip(
                                            selected = currentTheme == ThemeMode.SYSTEM,
                                            onClick = { onThemeChange(ThemeMode.SYSTEM) },
                                            label = { Text(tr("System", "System")) }
                                        )
                                        FilterChip(
                                            selected = currentTheme == ThemeMode.LIGHT,
                                            onClick = { onThemeChange(ThemeMode.LIGHT) },
                                            label = { Text(tr("Jasny", "Light")) }
                                        )
                                        FilterChip(
                                            selected = currentTheme == ThemeMode.DARK,
                                            onClick = { onThemeChange(ThemeMode.DARK) },
                                            label = { Text(tr("Ciemny", "Dark")) }
                                        )
                                    }
                                }
                            }
                        } else {
                            Column {
                                Text(
                                    text = tr(step.titlePl, step.titleEn),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = tr(step.descriptionPl, step.descriptionEn),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(totalSteps) { idx ->
                                val isCurrent = idx == currentStepIndex
                                val dotWidth by animateDpAsState(
                                    targetValue = if (isCurrent) 14.dp else 5.dp,
                                    label = "dot_width"
                                )
                                Box(
                                    modifier = Modifier
                                        .height(5.dp)
                                        .width(dotWidth)
                                        .clip(CircleShape)
                                        .background(
                                            if (isCurrent) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                        )
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (currentStepIndex > 0) {
                                OutlinedButton(
                                    onClick = { currentStepIndex-- },
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = tr("Wstecz", "Back"),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    if (currentStepIndex < totalSteps - 1) {
                                        currentStepIndex++
                                    } else {
                                        onDismiss()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = if (currentStepIndex == totalSteps - 1) tr("Gotowe", "Done") else tr("Dalej", "Next"),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    painter = painterResource(
                                        if (currentStepIndex == totalSteps - 1) MotoIcons.Check else MotoIcons.ArrowForward
                                    ),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
