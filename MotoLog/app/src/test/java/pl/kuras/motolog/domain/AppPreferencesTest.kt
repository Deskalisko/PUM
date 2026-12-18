package pl.kuras.motolog.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import pl.kuras.motolog.domain.logic.RecurrenceSchedule
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.EntryType
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.domain.model.ExpenseDetail
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.OtherInfo
import pl.kuras.motolog.domain.model.Recurrence
import pl.kuras.motolog.domain.model.RecurrenceUnit
import pl.kuras.motolog.domain.model.ServiceCategory
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.ThemeMode
import pl.kuras.motolog.ui.i18n.UiScale
import pl.kuras.motolog.ui.i18n.tr
import java.time.LocalDate

class AppPreferencesTest {

    @Test
    fun uiScaleFactorsAndLabelsMatchExpectedPresets() {
        assertEquals(0.88f, UiScale.SMALL.factor, 0.001f)
        assertEquals("88%", UiScale.SMALL.percentLabel)
        assertEquals(1.00f, UiScale.NORMAL.factor, 0.001f)
        assertEquals("100%", UiScale.NORMAL.percentLabel)
        assertEquals(1.15f, UiScale.LARGE.factor, 0.001f)
        assertEquals("115%", UiScale.LARGE.percentLabel)
    }

    @Test
    fun themeModeContainsSystemLightAndDark() {
        assertEquals(listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT, ThemeMode.DARK), ThemeMode.values().toList())
    }

    @Test
    fun translationHelperReturnsPolishOrEnglish() {
        assertEquals("Ustawienia", tr(AppLanguage.PL, "Ustawienia", "Settings"))
        assertEquals("Settings", tr(AppLanguage.EN, "Ustawienia", "Settings"))
    }

    @Test
    fun enumsProvidePolishAndEnglishLabels() {
        assertEquals("Benzyna", FuelKind.PETROL_95.label(false))
        assertEquals("Petrol", FuelKind.PETROL_95.label(true))
        assertEquals("Benzyna", FuelKind.PETROL_98.label(false))
        assertEquals("Petrol", FuelKind.PETROL_98.label(true))
        assertEquals("Polisa", ExpenseCategory.INSURANCE.label(false))
        assertEquals("Insurance", ExpenseCategory.INSURANCE.label(true))
        assertEquals("Olej i filtry", ServiceCategory.OIL_FILTERS.label(false))
        assertEquals("Oil & filters", ServiceCategory.OIL_FILTERS.label(true))
        assertEquals("Własna", Recurrence.CUSTOM.label(false))
        assertEquals("Custom", Recurrence.CUSTOM.label(true))
        assertEquals("tygodni", RecurrenceUnit.WEEKS.label(false))
        assertEquals("weeks", RecurrenceUnit.WEEKS.label(true))
    }

    @Test
    fun recurrenceScheduleDescribeSupportsEnglish() {
        val entry = Entry(
            id = 1L,
            vehicleId = 1L,
            type = EntryType.EXPENSE,
            date = LocalDate.of(2026, 3, 1).toEpochDay(),
            odometer = null,
            cost = 20000L,
            note = null,
            expense = ExpenseDetail(
                category = ExpenseCategory.OTHER,
                name = "Wash",
                other = OtherInfo(
                    nextDate = LocalDate.of(2026, 3, 1).toEpochDay(),
                    recurrence = Recurrence.CUSTOM,
                    intervalMonths = 2,
                    endDate = LocalDate.of(2026, 5, 1).toEpochDay(),
                    intervalUnit = RecurrenceUnit.WEEKS
                )
            )
        )
        assertEquals("co 2 tyg. · do 01.05.2026", RecurrenceSchedule.describe(entry, english = false))
        assertEquals("every 2 wks · until 01.05.2026", RecurrenceSchedule.describe(entry, english = true))
    }
}
