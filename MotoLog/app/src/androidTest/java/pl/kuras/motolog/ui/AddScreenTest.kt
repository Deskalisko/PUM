package pl.kuras.motolog.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pl.kuras.motolog.ui.screen.AddScreen
import pl.kuras.motolog.ui.theme.MotoLogTheme

@RunWith(AndroidJUnit4::class)
class AddScreenTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun clickingFuelCardInvokesFuelCallback() {
        var fuelClicked = false
        compose.setContent {
            MotoLogTheme {
                AddScreen(onFuel = { fuelClicked = true }, onExpense = {})
            }
        }
        compose.onNodeWithText("Tankowanie").performClick()
        assertTrue(fuelClicked)
    }

    @Test
    fun clickingExpenseCardInvokesExpenseCallback() {
        var expenseClicked = false
        compose.setContent {
            MotoLogTheme {
                AddScreen(onFuel = {}, onExpense = { expenseClicked = true })
            }
        }
        compose.onNodeWithText("Wydatek").performClick()
        assertTrue(expenseClicked)
    }
}
