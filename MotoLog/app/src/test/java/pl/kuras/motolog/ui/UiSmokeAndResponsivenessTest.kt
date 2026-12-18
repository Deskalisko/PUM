package pl.kuras.motolog.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import pl.kuras.motolog.common.DateUtils
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.EntryType
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.domain.model.ExpenseDetail
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.RefuelingDetail
import pl.kuras.motolog.domain.model.ServiceCategory
import pl.kuras.motolog.domain.model.ServiceInfo
import pl.kuras.motolog.ui.components.AdaptiveWindowContainer
import pl.kuras.motolog.ui.components.EntryRow
import pl.kuras.motolog.ui.components.WindowWidthClass
import pl.kuras.motolog.ui.components.windowWidthClassFor
import pl.kuras.motolog.ui.i18n.AccessibilitySettings
import pl.kuras.motolog.ui.screen.AddSheet
import pl.kuras.motolog.ui.screen.EntryDetailPane
import pl.kuras.motolog.ui.screen.ExpenseCategorySheet
import pl.kuras.motolog.ui.screen.OnboardingScreen
import pl.kuras.motolog.ui.screen.VehiclePhotoSection
import pl.kuras.motolog.ui.theme.Background
import pl.kuras.motolog.ui.theme.LightBackground
import pl.kuras.motolog.ui.theme.LightPrimary
import pl.kuras.motolog.ui.theme.Lime
import pl.kuras.motolog.ui.theme.MotoLogTheme

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class UiSmokeAndResponsivenessTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun addSheet_rendersAndTriggersCallbacks() {
        var fuelClicked = false
        composeRule.setContent {
            MotoLogTheme {
                AddSheet(
                    onDismiss = {},
                    onFuel = { fuelClicked = true },
                    onExpense = {}
                )
            }
        }
        composeRule.onNodeWithText("Co chcesz dodać?").assertIsDisplayed()
        composeRule.onNodeWithText("Tankowanie").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Wydatek").assertIsDisplayed()
        assertTrue(fuelClicked)
    }

    @Test
    fun expenseCategorySheet_rendersAllFiveCategories() {
        composeRule.setContent {
            MotoLogTheme {
                ExpenseCategorySheet(onDismiss = {}, onSelect = {})
            }
        }
        composeRule.onNodeWithText("Rodzaj wydatku").assertIsDisplayed()
        composeRule.onNodeWithText("Polisa").assertIsDisplayed()
        composeRule.onNodeWithText("Przegląd").assertIsDisplayed()
        composeRule.onNodeWithText("Serwis").assertIsDisplayed()
        composeRule.onNodeWithText("Leasing / rata").assertIsDisplayed()
        composeRule.onNodeWithText("Inny").assertIsDisplayed()
    }

    @Test
    fun onboardingScreen_smallScreen_usesNeutralDemo() {
        assertOnboardingAtSize(360, 640)
    }

    @Test
    fun onboardingScreen_mediumScreen_usesNeutralDemo() {
        assertOnboardingAtSize(411, 915)
    }

    @Test
    fun onboardingScreen_largeScreen_usesNeutralDemo() {
        assertOnboardingAtSize(840, 1200)
    }

    private fun assertOnboardingAtSize(widthDp: Int, heightDp: Int) {
        composeRule.setContent {
            MotoLogTheme {
                Box(Modifier.size(widthDp.dp, heightDp.dp)) {
                    OnboardingScreen(onDone = {})
                }
            }
        }
        composeRule.onNodeWithText("Witaj w MotoLog").assertIsDisplayed()
        composeRule.onNodeWithText("Dalej").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Sedan 1.6").assertIsDisplayed()
        composeRule.onNodeWithText("Toyota Corolla").assertDoesNotExist()
    }

    @Test
    fun vehiclePhotoSection_emptyState_showsAddButton() {
        var picked = false
        composeRule.setContent {
            MotoLogTheme {
                VehiclePhotoSection(
                    photoPath = null,
                    onPick = { picked = true },
                    onRemove = {}
                )
            }
        }
        composeRule.onNodeWithText("Brak zdjęcia pojazdu").assertIsDisplayed()
        composeRule.onNodeWithText("Dodaj zdjęcie").assertIsDisplayed().performClick()
        assertTrue(picked)
    }

    @Test
    fun vehiclePhotoSection_withPhoto_showsPreviewAndActions() {
        var changed = false
        var removed = false
        composeRule.setContent {
            MotoLogTheme {
                VehiclePhotoSection(
                    photoPath = "/tmp/nonexistent_preview.jpg",
                    onPick = { changed = true },
                    onRemove = { removed = true }
                )
            }
        }
        composeRule.onNodeWithText("Podgląd miniatury 1:1").assertIsDisplayed()
        composeRule.onNodeWithText("Zmień").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Usuń").assertIsDisplayed().performClick()
        assertTrue(changed && removed)
    }

    @Test
    fun windowWidthClass_breakpoints_matchMd3() {
        assertEquals(WindowWidthClass.Compact, windowWidthClassFor(360))
        assertEquals(WindowWidthClass.Compact, windowWidthClassFor(599))
        assertEquals(WindowWidthClass.Medium, windowWidthClassFor(600))
        assertEquals(WindowWidthClass.Medium, windowWidthClassFor(839))
        assertEquals(WindowWidthClass.Expanded, windowWidthClassFor(840))
        assertEquals(WindowWidthClass.Expanded, windowWidthClassFor(1280))
    }

    @Test
    fun onboardingScreen_tabletExpanded_rendersTwoColumns() {
        composeRule.setContent {
            MotoLogTheme {
                Box(Modifier.size(1280.dp, 800.dp)) {
                    AdaptiveWindowContainer {
                        OnboardingScreen(onDone = {})
                    }
                }
            }
        }
        composeRule.onNodeWithText("Witaj w MotoLog").assertIsDisplayed()
        composeRule.onNodeWithText("Dalej").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Sedan 1.6").assertIsDisplayed()
    }

    @Test
    fun entryDetailPane_refueling_showsFieldsAndTriggersActions() {
        var edited = false
        var deleted = false
        val entry = Entry(
            id = 1L,
            vehicleId = 1L,
            type = EntryType.REFUELING,
            date = 20000L,
            odometer = 123456L,
            cost = 25000L,
            note = "Testowa notatka",
            refueling = RefuelingDetail(
                sourceId = 10L,
                amount = 40.5,
                unitPrice = 617L,
                full = true,
                skippedPrevious = false
            )
        )
        composeRule.setContent {
            MotoLogTheme {
                EntryDetailPane(
                    entry = entry,
                    sourceLabel = "Benzyna 95",
                    onEdit = { edited = true },
                    onDelete = { deleted = true }
                )
            }
        }
        composeRule.onNodeWithText("Tankowanie · Benzyna 95").assertIsDisplayed()
        composeRule.onNodeWithText("Testowa notatka").assertIsDisplayed()
        composeRule.onNodeWithText("Edytuj").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Usuń").assertIsDisplayed().performClick()
        assertTrue(edited && deleted)
    }

    @Test
    fun entryDetailPane_expenseService_showsServiceDetails() {
        val entry = Entry(
            id = 2L,
            vehicleId = 1L,
            type = EntryType.EXPENSE,
            date = 20005L,
            odometer = 124000L,
            cost = 85000L,
            note = null,
            expense = ExpenseDetail(
                category = ExpenseCategory.SERVICE,
                name = "Wymiana oleju",
                service = ServiceInfo(
                    serviceCategory = ServiceCategory.OIL_FILTERS,
                    workshop = "AutoSerwis Kowalski",
                    partsCost = 35000L,
                    laborCost = 50000L,
                    nextDate = null,
                    nextOdometer = 139000L
                )
            )
        )
        composeRule.setContent {
            MotoLogTheme {
                EntryDetailPane(
                    entry = entry,
                    sourceLabel = null,
                    onEdit = {},
                    onDelete = {}
                )
            }
        }
        composeRule.onNodeWithText("Wymiana oleju").assertIsDisplayed()
        composeRule.onNodeWithText("Olej i filtry").assertIsDisplayed()
        composeRule.onNodeWithText("AutoSerwis Kowalski").assertIsDisplayed()
    }

    @Test
    fun motoLogTheme_lightAndDarkModes_applyExpectedColorSchemes() {
        var lightBg: Color? = null
        var lightPrimary: Color? = null
        var darkBg: Color? = null
        var darkPrimary: Color? = null
        var lightHcOnBg: Color? = null
        var darkHcOnBg: Color? = null

        composeRule.setContent {
            MotoLogTheme(darkTheme = false) {
                lightBg = MaterialTheme.colorScheme.background
                lightPrimary = MaterialTheme.colorScheme.primary
                AddSheet(onDismiss = {}, onFuel = {}, onExpense = {})
            }
            MotoLogTheme(darkTheme = true) {
                darkBg = MaterialTheme.colorScheme.background
                darkPrimary = MaterialTheme.colorScheme.primary
            }
            MotoLogTheme(darkTheme = false, accessibility = AccessibilitySettings(highContrast = true)) {
                lightHcOnBg = MaterialTheme.colorScheme.onBackground
            }
            MotoLogTheme(darkTheme = true, accessibility = AccessibilitySettings(highContrast = true)) {
                darkHcOnBg = MaterialTheme.colorScheme.onBackground
            }
        }

        assertEquals(LightBackground, lightBg)
        assertEquals(LightPrimary, lightPrimary)
        assertEquals(Background, darkBg)
        assertEquals(Lime, darkPrimary)
        assertEquals(Color.Black, lightHcOnBg)
        assertEquals(Color.White, darkHcOnBg)
    }

    @Test
    fun entryRow_refueling_showsShortFuelLabelAndConsumption() {
        val entry = Entry(
            id = 10L,
            vehicleId = 1L,
            type = EntryType.REFUELING,
            date = 20010L,
            odometer = 100500L,
            cost = 25000L,
            note = null,
            refueling = RefuelingDetail(
                sourceId = 1L,
                amount = 40.0,
                unitPrice = 625L,
                full = true,
                skippedPrevious = false
            )
        )
        composeRule.setContent {
            MotoLogTheme {
                EntryRow(
                    entry = entry,
                    sourceLabel = FuelKind.PETROL_95.shortLabel,
                    onClick = {},
                    consumption = 8.0,
                    unit = FuelKind.PETROL_95.unit
                )
            }
        }
        composeRule.onNodeWithText("PB · 40,0 l · 8,0 l/100 km · ${DateUtils.formatKm(100500L)}").assertIsDisplayed()
    }
}
