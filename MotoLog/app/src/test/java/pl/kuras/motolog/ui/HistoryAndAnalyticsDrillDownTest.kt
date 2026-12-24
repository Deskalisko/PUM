package pl.kuras.motolog.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import pl.kuras.motolog.domain.logic.CategoryPeriodShare
import pl.kuras.motolog.domain.logic.FuelKindPeriodStats
import pl.kuras.motolog.domain.logic.HistoryCategoryFilter
import pl.kuras.motolog.domain.logic.PeriodBreakdown
import pl.kuras.motolog.domain.logic.VehiclePeriodShare
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.EntryType
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.domain.model.ExpenseDetail
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.Vehicle
import pl.kuras.motolog.ui.components.EntryRow
import pl.kuras.motolog.ui.screen.AnalyticsBarPeriod
import pl.kuras.motolog.ui.screen.AnalyticsMonthDetailContent
import pl.kuras.motolog.ui.theme.MotoLogTheme
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HistoryAndAnalyticsDrillDownTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun analyticsMonthDetailContentInvokesCategoryVehicleAndViewAllCallbacks() {
        val vehicle = Vehicle(
            id = 42L,
            make = "Skoda",
            model = "Octavia",
            plate = "RZ 814LG",
            year = 2019,
            initialOdometer = 100_000L,
            photoPath = null
        )
        val breakdown = PeriodBreakdown(
            startEpoch = LocalDate.of(2026, 10, 1).toEpochDay(),
            endEpoch = LocalDate.of(2026, 10, 31).toEpochDay(),
            isSingleMonth = true,
            totalCost = 210_000L,
            entryCount = 3,
            previousPeriodCost = 100_000L,
            diffPercent = 110,
            refuelCount = 2,
            fuelTotalCost = 30_000L,
            fuelStats = listOf(
                FuelKindPeriodStats(
                    kind = FuelKind.PETROL_95,
                    count = 2,
                    totalCost = 30_000L,
                    totalAmount = 50.0,
                    averageConsumption = 6.4
                )
            ),
            vehicleShares = listOf(
                VehiclePeriodShare(vehicle = vehicle, totalCost = 210_000L, entryCount = 3, percent = 100)
            ),
            categoryShares = listOf(
                CategoryPeriodShare(filter = HistoryCategoryFilter.INSURANCE, totalCost = 180_000L, entryCount = 1, percent = 86),
                CategoryPeriodShare(filter = HistoryCategoryFilter.REFUELING, totalCost = 30_000L, entryCount = 2, percent = 14)
            )
        )

        var selectedCategory: HistoryCategoryFilter? = null
        var selectedVehicleId: Long? = null
        var viewedAll = false

        composeRule.setContent {
            MotoLogTheme(darkTheme = true) {
                AnalyticsMonthDetailContent(
                    period = AnalyticsBarPeriod(
                        startEpoch = breakdown.startEpoch,
                        endEpoch = breakdown.endEpoch,
                        isSingleMonth = true,
                        title = "Październik 2026"
                    ),
                    breakdown = breakdown,
                    scopeAll = true,
                    onDismiss = {},
                    onSelectCategory = { selectedCategory = it },
                    onSelectVehicle = { selectedVehicleId = it },
                    onViewAll = { viewedAll = true }
                )
            }
        }

        composeRule.onNodeWithText("Październik 2026").assertIsDisplayed()
        composeRule.onNodeWithText("Paliwo i spalanie").assertIsDisplayed()

        composeRule.onNodeWithText("Polisy").performScrollTo().performClick()
        assertEquals(HistoryCategoryFilter.INSURANCE, selectedCategory)

        composeRule.onNodeWithText("Skoda Octavia").performScrollTo().performClick()
        assertEquals(42L, selectedVehicleId)

        composeRule.onNodeWithText("Zobacz wszystkie wpisy w Historii").performClick()
        assertTrue(viewedAll)
    }

    @Test
    fun entryRowShowsVehicleBadgeWhenProvided() {
        val entry = Entry(
            id = 7L,
            vehicleId = 42L,
            type = EntryType.EXPENSE,
            date = LocalDate.of(2026, 10, 12).toEpochDay(),
            odometer = null,
            cost = 9_900L,
            note = null,
            expense = ExpenseDetail(category = ExpenseCategory.INSPECTION, name = "Przegląd SKP")
        )

        composeRule.setContent {
            MotoLogTheme(darkTheme = false) {
                EntryRow(
                    entry = entry,
                    sourceLabel = null,
                    onClick = {},
                    vehicleBadge = "Skoda Octavia · RZ 814LG"
                )
            }
        }

        composeRule.onNodeWithText("Przegląd SKP").assertIsDisplayed()
        composeRule.onNodeWithText("Skoda Octavia · RZ 814LG").assertIsDisplayed()
    }
}
