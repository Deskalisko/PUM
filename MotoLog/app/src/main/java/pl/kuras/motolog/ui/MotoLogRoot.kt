package pl.kuras.motolog.ui

import android.content.ActivityNotFoundException
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import pl.kuras.motolog.domain.logic.HistoryFilterPreset
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.notifications.Notifications
import pl.kuras.motolog.ui.components.AdaptiveWindowContainer
import pl.kuras.motolog.ui.components.BackupReminderDialog
import pl.kuras.motolog.ui.components.LocalWindowWidthClass
import pl.kuras.motolog.ui.components.PermissionCheckDialog
import pl.kuras.motolog.ui.components.ShortcutVehiclePickerDialog
import pl.kuras.motolog.ui.components.TutorialOverlay
import pl.kuras.motolog.ui.components.TutorialTargetRegistry
import pl.kuras.motolog.ui.components.LocalTutorialTargetRegistry
import pl.kuras.motolog.ui.components.WindowWidthClass
import pl.kuras.motolog.ui.components.tutorialTarget
import pl.kuras.motolog.ui.i18n.LocalAccessibilitySettings
import pl.kuras.motolog.ui.i18n.LocalAppLanguage
import pl.kuras.motolog.ui.i18n.ThemeMode
import pl.kuras.motolog.ui.i18n.tr
import pl.kuras.motolog.ui.icons.MotoIcons
import pl.kuras.motolog.ui.theme.MotoLogTheme
import pl.kuras.motolog.ui.screen.AddSheet
import pl.kuras.motolog.ui.screen.AnalyticsScreen
import pl.kuras.motolog.ui.screen.CalculatorScreen
import pl.kuras.motolog.ui.screen.ExpenseCategorySheet
import pl.kuras.motolog.ui.screen.ExpenseFormScreen
import pl.kuras.motolog.ui.screen.FuelFormScreen
import pl.kuras.motolog.ui.screen.HistoryScreen
import pl.kuras.motolog.ui.screen.HomeScreen
import pl.kuras.motolog.ui.screen.MoreCategory
import pl.kuras.motolog.ui.screen.MoreDetailScreen
import pl.kuras.motolog.ui.screen.MoreScreen
import pl.kuras.motolog.ui.screen.OnboardingScreen
import pl.kuras.motolog.ui.screen.EmptyGarageScreen
import pl.kuras.motolog.ui.screen.VehicleFormScreen
import pl.kuras.motolog.widget.LaunchRequest
import pl.kuras.motolog.widget.LaunchTarget

object Routes {
    const val HOME = "home"
    const val HISTORY = "history"
    const val ANALYTICS = "analytics"
    const val REMINDERS = "reminders"
    const val MORE = "more"
    const val CALCULATOR = "calculator"
    const val FUEL = "fuel?entryId={entryId}&autoScan={autoScan}"
    const val EXPENSE = "expense/{category}?entryId={entryId}"
    const val VEHICLE = "vehicle?vehicleId={vehicleId}"
    const val SETTINGS = "settings"
    const val MORE_DETAIL = "more_detail/{category}"
    const val TUTORIAL = "tutorial"

    fun fuel(entryId: Long? = null, autoScan: Boolean = false): String =
        "fuel?entryId=" + (entryId ?: -1L) + "&autoScan=" + autoScan
    fun expense(category: ExpenseCategory, entryId: Long? = null): String = "expense/" + category.name + "?entryId=" + (entryId ?: -1L)
    fun vehicle(vehicleId: Long? = null): String = "vehicle?vehicleId=" + (vehicleId ?: -1L)
    fun moreDetail(category: MoreCategory): String = "more_detail/${category.name}"
}

private val mainTabRoutes = setOf(Routes.HOME, Routes.HISTORY, Routes.ANALYTICS, Routes.REMINDERS, Routes.MORE)

private fun tabIndex(route: String?): Int = when (route) {
    Routes.HOME -> 0
    Routes.HISTORY -> 1
    Routes.ANALYTICS -> 2
    Routes.MORE -> 3
    else -> -1
}

@Composable
fun MotoLogRoot(
    vm: AppViewModel = viewModel(),
    launchRequest: LaunchRequest? = null,
    onLaunchRequestConsumed: () -> Unit = {}
) {
    val onboarding by vm.onboardingCompleted.collectAsStateWithLifecycle()
    val vehicles by vm.vehicles.collectAsStateWithLifecycle()
    val language by vm.appLanguage.collectAsStateWithLifecycle()
    val themeMode by vm.themeMode.collectAsStateWithLifecycle()
    val uiScale by vm.uiScale.collectAsStateWithLifecycle()
    val accessibility by vm.accessibility.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val context = LocalContext.current
    LaunchedEffect(isDark) {
        (context as? ComponentActivity)?.enableEdgeToEdge(
            statusBarStyle = if (isDark) {
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
            },
            navigationBarStyle = if (isDark) {
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
            }
        )
    }
    val baseDensity = LocalDensity.current
    val scaledDensity = remember(baseDensity, uiScale) {
        Density(density = baseDensity.density * uiScale.factor, fontScale = baseDensity.fontScale)
    }
    CompositionLocalProvider(
        LocalAppLanguage provides language,
        LocalAccessibilitySettings provides accessibility,
        LocalDensity provides scaledDensity
    ) {
        MotoLogTheme(darkTheme = isDark, accessibility = accessibility) {
            AdaptiveWindowContainer {
                when {
                    !onboarding -> OnboardingScreen(
                        onDone = { vm.markOnboardingCompleted() },
                        isFirstRun = true,
                        currentLanguage = language,
                        onLanguageChange = { vm.setAppLanguage(it) },
                        currentTheme = themeMode,
                        onThemeChange = { vm.setThemeMode(it) }
                    )
                    vehicles.isEmpty() -> EmptyGarageScreen(vm = vm)
                    else -> MainNavigation(
                        vm = vm,
                        launchRequest = launchRequest,
                        onLaunchRequestConsumed = onLaunchRequestConsumed
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainNavigation(
    vm: AppViewModel,
    launchRequest: LaunchRequest?,
    onLaunchRequestConsumed: () -> Unit
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Routes.HOME
    val snackbarHostState = remember { SnackbarHostState() }
    val message by vm.message.collectAsStateWithLifecycle()
    var showAdd by rememberSaveable { mutableStateOf(false) }
    var showCategoryPicker by rememberSaveable { mutableStateOf(false) }
    var showTutorialOverlay by rememberSaveable { mutableStateOf(false) }
    var pendingShortcutTarget by rememberSaveable { mutableStateOf<LaunchTarget?>(null) }
    var pendingHistoryPreset by remember { mutableStateOf<HistoryFilterPreset?>(null) }
    val tutorialRegistry = remember { TutorialTargetRegistry() }
    val currentLang by vm.appLanguage.collectAsStateWithLifecycle()
    val currentTheme by vm.themeMode.collectAsStateWithLifecycle()
    val vehicles by vm.vehicles.collectAsStateWithLifecycle()
    val activeVehicle by vm.activeVehicle.collectAsStateWithLifecycle()
    val showPermissionCheck by vm.showPermissionCheck.collectAsStateWithLifecycle()
    val showBackupReminder by vm.showBackupReminder.collectAsStateWithLifecycle()
    val autoBackupInProgress by vm.autoBackupInProgress.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val addSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val backupExportOkMsg = tr("Wyeksportowano dane do CSV.", "Data exported to CSV.")
    val backupExportErrMsg = tr("Nie udało się zapisać pliku CSV.", "Could not save CSV file.")
    val noFileSaverMsg = tr("Brak aplikacji do zapisu pliku.", "No file saver app found.")
    val backupExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = runCatching {
                    val csv = vm.buildCsv(null)
                    context.contentResolver.openOutputStream(uri)?.use { it.write(csv.toByteArray()) }
                        ?: error("Output stream unavailable")
                }.isSuccess
                vm.showMessage(if (ok) backupExportOkMsg else backupExportErrMsg)
            }
        }
    }

    fun openLaunchTarget(target: LaunchTarget) {
        when (target) {
            LaunchTarget.ADD_REFUELING -> {
                navController.navigate(Routes.fuel()) { launchSingleTop = true }
            }
            LaunchTarget.SCAN_RECEIPT -> {
                navController.navigate(Routes.fuel(autoScan = true)) { launchSingleTop = true }
            }
            LaunchTarget.ADD_EXPENSE -> {
                showCategoryPicker = true
            }
        }
    }

    LaunchedEffect(Unit) {
        vm.evaluatePermissionCheckOnLaunch(hasMissingPermission = !Notifications.hasPermission(context))
    }

    LaunchedEffect(launchRequest, vehicles.size) {
        val req = launchRequest ?: return@LaunchedEffect
        if (vehicles.isEmpty()) return@LaunchedEffect
        if (req.vehicleId != null) {
            vm.selectVehicle(req.vehicleId)
            openLaunchTarget(req.target)
        } else if (vehicles.size == 1) {
            vm.selectVehicle(vehicles.first().id)
            openLaunchTarget(req.target)
        } else {
            pendingShortcutTarget = req.target
        }
        onLaunchRequestConsumed()
    }

    LaunchedEffect(message) {
        val text = message
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            vm.clearMessage()
        }
    }

    fun editEntry(entry: Entry) {
        if (entry.refueling != null) {
            navController.navigate(Routes.fuel(entry.id))
        } else {
            navController.navigate(Routes.expense(entry.expense?.category ?: ExpenseCategory.OTHER, entry.id))
        }
    }

    val widthClass = LocalWindowWidthClass.current
    val useRail = widthClass != WindowWidthClass.Compact

    CompositionLocalProvider(LocalTutorialTargetRegistry provides tutorialRegistry) {
    Box(Modifier.fillMaxSize()) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (!useRail && currentRoute in mainTabRoutes) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    tonalElevation = 0.dp
                ) {
                    val navColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.onSurface,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    NavigationBarItem(selected = currentRoute == Routes.HOME, onClick = { navController.navigate(Routes.HOME) { launchSingleTop = true } }, icon = { Icon(painterResource(MotoIcons.Home), contentDescription = null) }, label = { Text(tr("Start", "Home")) }, colors = navColors)
                    NavigationBarItem(selected = currentRoute == Routes.HISTORY, onClick = { navController.navigate(Routes.HISTORY) { launchSingleTop = true } }, icon = { Icon(painterResource(MotoIcons.History), contentDescription = null) }, label = { Text(tr("Historia", "History")) }, colors = navColors, modifier = Modifier.tutorialTarget("target_tab_history"))
                    NavigationBarItem(selected = currentRoute == Routes.ANALYTICS, onClick = { navController.navigate(Routes.ANALYTICS) { launchSingleTop = true } }, icon = { Icon(painterResource(MotoIcons.BarChart), contentDescription = null) }, label = { Text(tr("Analizy", "Analytics")) }, colors = navColors, modifier = Modifier.tutorialTarget("target_tab_analytics"))
                    NavigationBarItem(selected = currentRoute == Routes.MORE, onClick = { navController.navigate(Routes.MORE) { launchSingleTop = true } }, icon = { Icon(painterResource(MotoIcons.Settings), contentDescription = null) }, label = { Text(tr("Ustawienia", "Settings")) }, colors = navColors, modifier = Modifier.tutorialTarget("target_tab_more"))
                }
            }
        },
        floatingActionButton = {
            if (!useRail && currentRoute in mainTabRoutes) {
                FloatingActionButton(
                    onClick = { showAdd = true },
                    shape = MaterialTheme.shapes.large,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(56.dp).tutorialTarget("target_fab_add")
                ) {
                    Icon(painterResource(MotoIcons.Add), contentDescription = tr("Dodaj", "Add"))
                }
            }
        },
        floatingActionButtonPosition = FabPosition.End
    ) { innerPadding ->
        Row(Modifier.fillMaxSize().padding(innerPadding)) {
            if (useRail && currentRoute in mainTabRoutes) {
                val railColors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    header = {
                        Spacer(Modifier.height(8.dp))
                        FloatingActionButton(
                            onClick = { showAdd = true },
                            shape = MaterialTheme.shapes.large,
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(56.dp).tutorialTarget("target_fab_add")
                        ) {
                            Icon(painterResource(MotoIcons.Add), contentDescription = tr("Dodaj", "Add"))
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                ) {
                    NavigationRailItem(selected = currentRoute == Routes.HOME, onClick = { navController.navigate(Routes.HOME) { launchSingleTop = true } }, icon = { Icon(painterResource(MotoIcons.Home), contentDescription = null) }, label = { Text(tr("Start", "Home")) }, colors = railColors)
                    NavigationRailItem(selected = currentRoute == Routes.HISTORY, onClick = { navController.navigate(Routes.HISTORY) { launchSingleTop = true } }, icon = { Icon(painterResource(MotoIcons.History), contentDescription = null) }, label = { Text(tr("Historia", "History")) }, colors = railColors, modifier = Modifier.tutorialTarget("target_tab_history"))
                    NavigationRailItem(selected = currentRoute == Routes.ANALYTICS, onClick = { navController.navigate(Routes.ANALYTICS) { launchSingleTop = true } }, icon = { Icon(painterResource(MotoIcons.BarChart), contentDescription = null) }, label = { Text(tr("Analizy", "Analytics")) }, colors = railColors, modifier = Modifier.tutorialTarget("target_tab_analytics"))
                    NavigationRailItem(selected = currentRoute == Routes.MORE, onClick = { navController.navigate(Routes.MORE) { launchSingleTop = true } }, icon = { Icon(painterResource(MotoIcons.Settings), contentDescription = null) }, label = { Text(tr("Ustawienia", "Settings")) }, colors = railColors, modifier = Modifier.tutorialTarget("target_tab_more"))
                }
                VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            }
            val reduceMotion = LocalAccessibilitySettings.current.reduceMotion
            Box(Modifier.weight(1f).fillMaxSize()) {
                NavHost(
                navController = navController,
                startDestination = Routes.HOME,
                enterTransition = {
                    if (reduceMotion) EnterTransition.None
                    else {
                        val from = tabIndex(initialState.destination.route)
                        val to = tabIndex(targetState.destination.route)
                        if (from >= 0 && to >= 0 && from != to) {
                            val forward = to > from
                            slideInHorizontally(
                                animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow)
                            ) { width ->
                                if (forward) width else -width
                            } + fadeIn(tween(200)) +
                                scaleIn(initialScale = 0.94f, animationSpec = tween(280, easing = FastOutSlowInEasing))
                        } else {
                            fadeIn(tween(240)) +
                                slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) { it / 5 } +
                                scaleIn(initialScale = 0.96f, animationSpec = tween(280))
                        }
                    }
                },
                exitTransition = {
                    if (reduceMotion) ExitTransition.None
                    else {
                        val from = tabIndex(initialState.destination.route)
                        val to = tabIndex(targetState.destination.route)
                        if (from >= 0 && to >= 0 && from != to) {
                            val forward = to > from
                            slideOutHorizontally(
                                animationSpec = spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow)
                            ) { width ->
                                if (forward) -width / 3 else width / 3
                            } + fadeOut(tween(160)) +
                                scaleOut(targetScale = 1.03f, animationSpec = tween(260, easing = FastOutSlowInEasing))
                        } else {
                            fadeOut(tween(160)) +
                                slideOutHorizontally(tween(240, easing = FastOutSlowInEasing)) { -it / 10 }
                        }
                    }
                },
                popEnterTransition = {
                    if (reduceMotion) EnterTransition.None
                    else fadeIn(tween(200)) +
                        slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { -it / 8 } +
                        scaleIn(initialScale = 0.97f, animationSpec = tween(260))
                },
                popExitTransition = {
                    if (reduceMotion) ExitTransition.None
                    else fadeOut(tween(160)) +
                        slideOutHorizontally(tween(240, easing = FastOutSlowInEasing)) { it / 8 }
                }
            ) {
                composable(Routes.HOME) {
                    HomeScreen(
                        vm = vm,
                        onOpenHistory = { navController.navigate(Routes.HISTORY) { launchSingleTop = true } },
                        onOpenAnalytics = { navController.navigate(Routes.ANALYTICS) { launchSingleTop = true } },
                        onOpenCalculator = { navController.navigate(Routes.CALCULATOR) },
                        onAddVehicle = { navController.navigate(Routes.vehicle()) },
                        onEditVehicle = { vehicleId -> navController.navigate(Routes.vehicle(vehicleId)) },
                        onOpenTutorial = { showTutorialOverlay = true },
                        onEditEntry = { entry -> editEntry(entry) },
                        onAdd = { showAdd = true },
                        onDeleteEntry = { id -> vm.deleteEntry(id) }
                    )
                }
                composable(Routes.HISTORY) {
                    HistoryScreen(
                        vm = vm,
                        onEditEntry = { entry -> editEntry(entry) },
                        onDeleteEntry = { id -> vm.deleteEntry(id) },
                        onAddVehicle = { navController.navigate(Routes.vehicle()) },
                        onEditVehicle = { vehicleId -> navController.navigate(Routes.vehicle(vehicleId)) },
                        pendingPreset = pendingHistoryPreset,
                        onConsumePreset = { pendingHistoryPreset = null }
                    )
                }
                composable(Routes.ANALYTICS) {
                    AnalyticsScreen(
                        vm = vm,
                        onAddVehicle = { navController.navigate(Routes.vehicle()) },
                        onEditVehicle = { vehicleId -> navController.navigate(Routes.vehicle(vehicleId)) },
                        onDrillDownToHistory = { preset ->
                            pendingHistoryPreset = preset
                            navController.navigate(Routes.HISTORY) { launchSingleTop = true }
                        },
                        onEditEntry = { entry -> editEntry(entry) }
                    )
                }
                composable(Routes.REMINDERS) {
                    MoreDetailScreen(
                        vm = vm,
                        category = MoreCategory.NOTIFICATIONS,
                        showBack = true,
                        onBack = { navController.popBackStack() },
                        onOpenTutorial = { showTutorialOverlay = true },
                        onOpenExpense = { entryId, category ->
                            navController.navigate(Routes.expense(category, entryId))
                        }
                    )
                }
                composable(Routes.MORE) {
                    MoreScreen(
                        vm = vm,
                        onOpenCategory = { category ->
                            navController.navigate(Routes.moreDetail(category))
                        },
                        onOpenTutorial = { showTutorialOverlay = true },
                        onOpenExpense = { entryId, category ->
                            navController.navigate(Routes.expense(category, entryId))
                        }
                    )
                }
                composable(
                    Routes.MORE_DETAIL,
                    arguments = listOf(navArgument("category") { type = NavType.StringType })
                ) { backStackEntry ->
                    val category = MoreCategory.fromName(backStackEntry.arguments?.getString("category"))
                    MoreDetailScreen(
                        vm = vm,
                        category = category,
                        showBack = true,
                        onBack = { navController.popBackStack() },
                        onOpenTutorial = { showTutorialOverlay = true },
                        onOpenExpense = { entryId, category ->
                            navController.navigate(Routes.expense(category, entryId))
                        }
                    )
                }
                composable(Routes.TUTORIAL) {
                    val currentLang by vm.appLanguage.collectAsStateWithLifecycle()
                    val currentTheme by vm.themeMode.collectAsStateWithLifecycle()
                    OnboardingScreen(
                        onDone = { navController.popBackStack() },
                        isFirstRun = false,
                        currentLanguage = currentLang,
                        onLanguageChange = { vm.setAppLanguage(it) },
                        currentTheme = currentTheme,
                        onThemeChange = { vm.setThemeMode(it) }
                    )
                }
                composable(Routes.SETTINGS) {
                    MoreDetailScreen(
                        vm = vm,
                        category = MoreCategory.DATA,
                        showBack = true,
                        onBack = { navController.popBackStack() },
                        onOpenTutorial = { showTutorialOverlay = true },
                        onOpenExpense = { entryId, category ->
                            navController.navigate(Routes.expense(category, entryId))
                        }
                    )
                }
                composable(Routes.CALCULATOR) {
                    CalculatorScreen(vm = vm, onBack = { navController.popBackStack() })
                }
                composable(
                    Routes.FUEL,
                    arguments = listOf(
                        navArgument("entryId") { type = NavType.LongType; defaultValue = -1L },
                        navArgument("autoScan") { type = NavType.BoolType; defaultValue = false }
                    )
                ) { backStackEntry ->
                    val entryId = backStackEntry.arguments?.getLong("entryId")?.takeIf { it > 0 }
                    val autoScan = backStackEntry.arguments?.getBoolean("autoScan") ?: false
                    FuelFormScreen(
                        vm = vm,
                        entryId = entryId,
                        autoScan = autoScan,
                        onDone = { navController.popBackStack() },
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(
                    Routes.EXPENSE,
                    arguments = listOf(
                        navArgument("category") { type = NavType.StringType },
                        navArgument("entryId") { type = NavType.LongType; defaultValue = -1L }
                    )
                ) { backStackEntry ->
                    val category = runCatching {
                        ExpenseCategory.valueOf(backStackEntry.arguments?.getString("category") ?: "")
                    }.getOrDefault(ExpenseCategory.OTHER)
                    val entryId = backStackEntry.arguments?.getLong("entryId")?.takeIf { it > 0 }
                    ExpenseFormScreen(vm = vm, initialCategory = category, entryId = entryId, onDone = { navController.popBackStack() }, onBack = { navController.popBackStack() })
                }
                composable(
                    Routes.VEHICLE,
                    arguments = listOf(navArgument("vehicleId") { type = NavType.LongType; defaultValue = -1L })
                ) { backStackEntry ->
                    val vehicleId = backStackEntry.arguments?.getLong("vehicleId")?.takeIf { it > 0 }
                    VehicleFormScreen(vm = vm, vehicleId = vehicleId, onDone = { navController.popBackStack() }, onBack = { navController.popBackStack() })
                }
            }
        }
        }
    }

        if (showTutorialOverlay) {
            TutorialOverlay(
                currentLanguage = currentLang,
                onLanguageChange = { vm.setAppLanguage(it) },
                currentTheme = currentTheme,
                onThemeChange = { vm.setThemeMode(it) },
                onNavigateToRoute = { route ->
                    if (currentRoute != route) {
                        navController.navigate(route) {
                            launchSingleTop = true
                            popUpTo(Routes.HOME) { inclusive = false }
                        }
                    }
                },
                onDismiss = { showTutorialOverlay = false }
            )
        }
    }
    }

    if (showPermissionCheck && !showTutorialOverlay && pendingShortcutTarget == null) {
        PermissionCheckDialog(
            notificationsMissing = !Notifications.hasPermission(context),
            onOpenNotifications = { Notifications.openNotificationSettings(context) },
            onDismiss = { neverShowAgain -> vm.dismissPermissionCheck(neverShowAgain) }
        )
    }

    if (showBackupReminder && !showPermissionCheck && !showTutorialOverlay && pendingShortcutTarget == null) {
        BackupReminderDialog(
            onExportCsv = {
                try {
                    backupExportLauncher.launch("motolog_backup_${java.time.LocalDate.now()}.csv")
                } catch (_: ActivityNotFoundException) {
                    vm.showMessage(noFileSaverMsg)
                }
            },
            onOpenSettings = {
                navController.navigate(Routes.moreDetail(MoreCategory.DATA)) { launchSingleTop = true }
            },
            onDismiss = { neverShowAgain -> vm.dismissBackupReminder(neverShowAgain) }
        )
    }

    if (autoBackupInProgress) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { /* Block interactions while automatic backup writes the CSV snapshot */ },
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
                    Text(
                        tr("Tworzenie kopii zapasowej…", "Creating backup…"),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }

    pendingShortcutTarget?.let { target ->
        ShortcutVehiclePickerDialog(
            vehicles = vehicles,
            activeVehicleId = activeVehicle?.id,
            onSelect = { vehicleId ->
                pendingShortcutTarget = null
                vm.selectVehicle(vehicleId)
                openLaunchTarget(target)
            },
            onDismiss = { pendingShortcutTarget = null }
        )
    }

    if (showAdd) {
        ModalBottomSheet(
            onDismissRequest = { showAdd = false },
            sheetState = addSheetState
        ) {
            AddSheet(
                onDismiss = { showAdd = false },
                onFuel = { showAdd = false; navController.navigate(Routes.fuel()) },
                onExpense = { showAdd = false; showCategoryPicker = true }
            )
        }
    }

    if (showCategoryPicker) {
        ModalBottomSheet(
            onDismissRequest = { showCategoryPicker = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            ExpenseCategorySheet(
                onDismiss = { showCategoryPicker = false },
                onSelect = { category ->
                    showCategoryPicker = false
                    navController.navigate(Routes.expense(category))
                }
            )
        }
    }
}
