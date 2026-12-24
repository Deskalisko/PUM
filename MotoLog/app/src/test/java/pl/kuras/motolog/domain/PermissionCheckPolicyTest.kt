package pl.kuras.motolog.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.kuras.motolog.domain.logic.PermissionCheckPolicy
import pl.kuras.motolog.domain.logic.PermissionCheckState

class PermissionCheckPolicyTest {

    @Test
    fun neverShowsOnInitialLaunchWithoutBaseline() {
        val state = PermissionCheckState(dismissedForever = false, lastPromptEpochDay = null, launchesSincePrompt = 1)
        assertFalse(PermissionCheckPolicy.shouldShowPrompt(state, hasMissingPermission = true, todayEpochDay = 20_000L))
    }

    @Test
    fun neverShowsWhenDismissedForever() {
        val state = PermissionCheckState(dismissedForever = true, lastPromptEpochDay = 10_000L, launchesSincePrompt = 999)
        assertFalse(PermissionCheckPolicy.shouldShowPrompt(state, hasMissingPermission = true, todayEpochDay = 20_000L))
    }

    @Test
    fun neverShowsWhenAllPermissionsGranted() {
        val state = PermissionCheckState(dismissedForever = false, lastPromptEpochDay = 19_900L, launchesSincePrompt = 500)
        assertFalse(PermissionCheckPolicy.shouldShowPrompt(state, hasMissingPermission = false, todayEpochDay = 20_000L))
    }

    @Test
    fun waitsUntilThirtyDaysOrThreeHundredLaunches() {
        val belowBoth = PermissionCheckState(dismissedForever = false, lastPromptEpochDay = 19_971L, launchesSincePrompt = 299)
        assertFalse(PermissionCheckPolicy.shouldShowPrompt(belowBoth, hasMissingPermission = true, todayEpochDay = 20_000L))

        val atThirtyDays = PermissionCheckState(dismissedForever = false, lastPromptEpochDay = 19_970L, launchesSincePrompt = 1)
        assertTrue(PermissionCheckPolicy.shouldShowPrompt(atThirtyDays, hasMissingPermission = true, todayEpochDay = 20_000L))

        val atThreeHundredLaunches = PermissionCheckState(dismissedForever = false, lastPromptEpochDay = 19_999L, launchesSincePrompt = 300)
        assertTrue(PermissionCheckPolicy.shouldShowPrompt(atThreeHundredLaunches, hasMissingPermission = true, todayEpochDay = 20_000L))
    }
}
