package pl.kuras.motolog.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import pl.kuras.motolog.ui.components.AdaptiveWindowContainer
import pl.kuras.motolog.ui.components.MIN_SUPPORTED_WIDTH_DP
import pl.kuras.motolog.ui.components.isScreenWidthSupported
import pl.kuras.motolog.ui.screen.AddSheet
import pl.kuras.motolog.ui.screen.ExpenseCategorySheet
import pl.kuras.motolog.ui.screen.OnboardingScreen
import pl.kuras.motolog.ui.theme.MotoLogTheme

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ScreenResolutionsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val twentyResolutions = listOf(
        Triple("01_min_320x568", 320, 568),
        Triple("02_compact_340x740", 340, 740),
        Triple("03_compact_360x640", 360, 640),
        Triple("04_compact_360x760", 360, 760),
        Triple("05_galaxy_s24_360x780", 360, 780),
        Triple("06_midrange_360x800", 360, 800),
        Triple("07_compact_375x812", 375, 812),
        Triple("08_xperia_21_9_384x854", 384, 854),
        Triple("09_phone_390x844", 390, 844),
        Triple("10_pixel_8_393x851", 393, 851),
        Triple("11_pixel_pro_412x915", 412, 915),
        Triple("12_large_phone_430x932", 430, 932),
        Triple("13_landscape_phone_480x853", 480, 853),
        Triple("14_small_tablet_600x960", 600, 960),
        Triple("15_foldable_674x841", 674, 841),
        Triple("16_tablet_8_768x1024", 768, 1024),
        Triple("17_tablet_10_800x1280", 800, 1280),
        Triple("18_tablet_expanded_840x1200", 840, 1200),
        Triple("19_tablet_landscape_1024x768", 1024, 768),
        Triple("20_large_tablet_1280x800", 1280, 800)
    )

    @Test
    fun tooSmallScreens_areBlockedBelow320dp() {
        assertFalse(isScreenWidthSupported(240))
        assertFalse(isScreenWidthSupported(319))
        assertTrue(isScreenWidthSupported(320))

        composeRule.setContent {
            MotoLogTheme {
                Box(Modifier.size(240.dp, 320.dp)) {
                    AdaptiveWindowContainer {
                        OnboardingScreen(onDone = {})
                    }
                }
            }
        }
        composeRule.onNodeWithText("Ekran jest za mały (min. $MIN_SUPPORTED_WIDTH_DP dp). Powiększ okno aplikacji.")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Witaj w MotoLog").assertDoesNotExist()
    }

    @Test
    fun onboardingAndSheets_renderCleanlyAcross20Resolutions() {
        assertEquals(20, twentyResolutions.size)
        var currentWidth by mutableIntStateOf(twentyResolutions.first().second)
        var currentHeight by mutableIntStateOf(twentyResolutions.first().third)
        var screenMode by mutableIntStateOf(0)
        var resetKey by mutableIntStateOf(0)

        composeRule.setContent {
            MotoLogTheme {
                Box(Modifier.size(currentWidth.dp, currentHeight.dp)) {
                    AdaptiveWindowContainer {
                        when (screenMode) {
                            0 -> androidx.compose.runtime.key(resetKey) {
                                OnboardingScreen(onDone = {})
                            }
                            1 -> AddSheet(onDismiss = {}, onFuel = {}, onExpense = {})
                            else -> ExpenseCategorySheet(onDismiss = {}, onSelect = {})
                        }
                    }
                }
            }
        }

        for ((_, widthDp, heightDp) in twentyResolutions) {
            composeRule.runOnIdle {
                currentWidth = widthDp
                currentHeight = heightDp
                screenMode = 0
                resetKey++
            }
            composeRule.onNodeWithText("Witaj w MotoLog").assertIsDisplayed()
            composeRule.onNodeWithText("Dalej").assertIsDisplayed().performClick()
            composeRule.onNodeWithText("Sedan 1.6").assertIsDisplayed()

            composeRule.runOnIdle { screenMode = 1 }
            composeRule.onNodeWithText("Tankowanie").assertIsDisplayed()
            composeRule.onNodeWithText("Wydatek").assertIsDisplayed()

            composeRule.runOnIdle { screenMode = 2 }
            composeRule.onNodeWithText("Polisa").assertIsDisplayed()
            composeRule.onNodeWithText("Inny").assertIsDisplayed()
        }
    }
}
