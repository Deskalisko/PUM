package pl.kuras.motolog.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.util.Log
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.VerticalScrollMode
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import pl.kuras.motolog.MainActivity
import pl.kuras.motolog.MotoLogApp
import pl.kuras.motolog.R
import pl.kuras.motolog.common.DateUtils
import pl.kuras.motolog.data.repository.SettingsRepository
import pl.kuras.motolog.ui.i18n.AppLanguage

private val KEY_WIDGET_REVISION = longPreferencesKey("widget_revision")

class MotoLogAppWidget : GlanceAppWidget() {

    override val stateDefinition = PreferencesGlanceStateDefinition
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as MotoLogApp
        val initialBundle = loadWidgetBundle(app)

        provideContent {
            val prefs = currentState<Preferences>()
            val revision = prefs[KEY_WIDGET_REVISION] ?: 0L
            var bundle by remember { mutableStateOf(initialBundle) }
            val isDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES

            LaunchedEffect(revision) {
                bundle = loadWidgetBundle(app)
            }

            val entriesByVehicle = remember(bundle.entries) {
                bundle.entries.groupBy { it.vehicleId }
            }
            val today = remember(revision) { DateUtils.todayEpochDay() }
            val activeFirst = remember(bundle.vehicles, bundle.activeVehicleId) {
                val ordered = bundle.vehicles
                val activeId = bundle.activeVehicleId
                if (activeId == null) ordered
                else ordered.sortedBy { if (it.id == activeId) 0 else 1 }
            }
            val snapshots = remember(activeFirst, entriesByVehicle, today, bundle.isEnglish) {
                activeFirst.map { vehicle ->
                    MotoLogWidgetLogic.buildSnapshot(
                        vehicles = activeFirst,
                        vehicle = vehicle,
                        vehicleEntries = entriesByVehicle[vehicle.id].orEmpty(),
                        todayEpochDay = today,
                        isEnglish = bundle.isEnglish
                    )
                }
            }

            MotoLogWidgetContent(
                context = context,
                snapshots = snapshots,
                isEnglish = bundle.isEnglish,
                isDark = isDark
            )
        }
    }

    override fun onCompositionError(
        context: Context,
        glanceId: GlanceId,
        appWidgetId: Int,
        throwable: Throwable
    ) {
        val isDebuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        if (isDebuggable) {
            Log.e("MotoLogWidget", "Widget composition error", throwable)
        }
        val views = RemoteViews(context.packageName, R.layout.motolog_widget_error)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            context,
            appWidgetId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_error_root, pending)
        AppWidgetManager.getInstance(context).updateAppWidget(appWidgetId, views)
    }

    companion object {
        suspend fun refreshAll(context: Context) {
            runCatching {
                val manager = GlanceAppWidgetManager(context)
                val widget = MotoLogAppWidget()
                val glanceIds = manager.getGlanceIds(MotoLogAppWidget::class.java)
                val nextRevision = System.currentTimeMillis()
                glanceIds.forEach { glanceId ->
                    updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { prefs ->
                        prefs.toMutablePreferences().apply {
                            this[KEY_WIDGET_REVISION] = nextRevision
                        }
                    }
                    widget.update(context, glanceId)
                }
            }
        }
    }
}

private suspend fun loadWidgetBundle(app: MotoLogApp): WidgetDataBundle = withContext(Dispatchers.IO) {
    val recentIds = app.container.settings.recentVehicleIds.first()
    val v = SettingsRepository.orderByRecent(app.container.repository.vehiclesOnce(), recentIds)
    val e = app.container.repository.entriesOnce()
    val a = app.container.settings.activeVehicleId.first()
    val en = app.container.settings.appLanguage.first() == AppLanguage.EN
    WidgetDataBundle(v, e, a, en)
}

private data class WidgetDataBundle(
    val vehicles: List<pl.kuras.motolog.domain.model.Vehicle>,
    val entries: List<pl.kuras.motolog.domain.model.Entry>,
    val activeVehicleId: Long?,
    val isEnglish: Boolean
)

private data class WidgetPalette(
    val bg: Color,
    val title: Color,
    val muted: Color,
    val range: Color,
    val primaryBg: Color,
    val primaryText: Color,
    val secondaryBg: Color,
    val secondaryText: Color
)

private fun widgetPalette(isDark: Boolean): WidgetPalette = if (isDark) {
    WidgetPalette(
        bg = Color(0xFF161C15),
        title = Color(0xFFF2F6EE),
        muted = Color(0xFFA8B4A4),
        range = Color(0xFFBDF56F),
        primaryBg = Color(0xFFBDF56F),
        primaryText = Color(0xFF17270B),
        secondaryBg = Color(0xFF272F25),
        secondaryText = Color(0xFFF2F6EE)
    )
} else {
    WidgetPalette(
        bg = Color(0xFFF7FAF2),
        title = Color(0xFF181D15),
        muted = Color(0xFF43493E),
        range = Color(0xFF356800),
        primaryBg = Color(0xFFBDF56F),
        primaryText = Color(0xFF17270B),
        secondaryBg = Color(0xFFE5EAE0),
        secondaryText = Color(0xFF181D15)
    )
}

@Composable
private fun MotoLogWidgetContent(
    context: Context,
    snapshots: List<WidgetVehicleSnapshot>,
    isEnglish: Boolean,
    isDark: Boolean
) {
    val size = LocalSize.current
    val palette = widgetPalette(isDark)

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(24.dp)
            .background(palette.bg),
        contentAlignment = Alignment.Center
    ) {
        when {
            snapshots.isEmpty() -> {
                val openAppIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .clickable(actionStartActivity(openAppIntent)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "MotoLog",
                        style = TextStyle(
                            color = ColorProvider(palette.title),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(GlanceModifier.height(2.dp))
                    Text(
                        text = if (isEnglish) "Tap to add your first vehicle" else "Dotknij, aby dodać pojazd",
                        style = TextStyle(
                            color = ColorProvider(palette.muted),
                            fontSize = 12.sp
                        )
                    )
                }
            }
            snapshots.size == 1 -> {
                VehicleWidgetCard(
                    context = context,
                    snapshot = snapshots.first(),
                    isEnglish = isEnglish,
                    palette = palette,
                    modifier = GlanceModifier.fillMaxSize()
                )
            }
            else -> {
                val scrollMode = if (Build.VERSION.SDK_INT >= 37) {
                    VerticalScrollMode.SnapScrollMatchHeight(size.height)
                } else {
                    VerticalScrollMode.Normal
                }
                LazyColumn(
                    modifier = GlanceModifier.fillMaxSize(),
                    verticalScrollMode = scrollMode
                ) {
                    items(items = snapshots, itemId = { it.vehicleId }) { item ->
                        VehicleWidgetCard(
                            context = context,
                            snapshot = item,
                            isEnglish = isEnglish,
                            palette = palette,
                            modifier = GlanceModifier.size(size.width, size.height)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VehicleWidgetCard(
    context: Context,
    snapshot: WidgetVehicleSnapshot,
    isEnglish: Boolean,
    palette: WidgetPalette,
    modifier: GlanceModifier = GlanceModifier
) {
    val refuelIntent = Intent(context, MainActivity::class.java).apply {
        action = MotoLogWidgetLogic.ACTION_ADD_REFUELING
        data = Uri.parse("motolog://widget/refuel/${snapshot.vehicleId}")
        putExtra(MotoLogWidgetLogic.EXTRA_VEHICLE_ID, snapshot.vehicleId)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val expenseIntent = Intent(context, MainActivity::class.java).apply {
        action = MotoLogWidgetLogic.ACTION_ADD_EXPENSE
        data = Uri.parse("motolog://widget/expense/${snapshot.vehicleId}")
        putExtra(MotoLogWidgetLogic.EXTRA_VEHICLE_ID, snapshot.vehicleId)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }

    val endPadding = if (snapshot.totalCount > 1 && Build.VERSION.SDK_INT >= 37) 26.dp else 16.dp

    Column(
        modifier = modifier.padding(start = 16.dp, end = endPadding, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = snapshot.title,
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight(),
                style = TextStyle(
                    color = ColorProvider(palette.title),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(GlanceModifier.width(10.dp))
            Text(
                text = snapshot.rangeKm?.let { "~$it km" } ?: "— km",
                maxLines = 1,
                style = TextStyle(
                    color = ColorProvider(palette.range),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        Spacer(GlanceModifier.height(10.dp))

        Row(modifier = GlanceModifier.fillMaxWidth()) {
            Box(
                modifier = GlanceModifier
                    .defaultWeight()
                    .height(34.dp)
                    .cornerRadius(17.dp)
                    .background(palette.primaryBg)
                    .clickable(actionStartActivity(refuelIntent)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isEnglish) "+ Refuel" else "+ Tankowanie",
                    maxLines = 1,
                    style = TextStyle(
                        color = ColorProvider(palette.primaryText),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
            Spacer(GlanceModifier.width(8.dp))
            Box(
                modifier = GlanceModifier
                    .defaultWeight()
                    .height(34.dp)
                    .cornerRadius(17.dp)
                    .background(palette.secondaryBg)
                    .clickable(actionStartActivity(expenseIntent)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isEnglish) "+ Expense" else "+ Wydatek",
                    maxLines = 1,
                    style = TextStyle(
                        color = ColorProvider(palette.secondaryText),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}
