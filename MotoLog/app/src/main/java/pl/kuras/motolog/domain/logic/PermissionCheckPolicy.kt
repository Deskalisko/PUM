package pl.kuras.motolog.domain.logic

data class PermissionCheckState(
    val dismissedForever: Boolean = false,
    val lastPromptEpochDay: Long? = null,
    val launchesSincePrompt: Int = 0
)

object PermissionCheckPolicy {
    const val MIN_DAYS_BETWEEN_PROMPTS = 30L
    const val MIN_LAUNCHES_BETWEEN_PROMPTS = 300

    fun shouldShowPrompt(
        state: PermissionCheckState,
        hasMissingPermission: Boolean,
        todayEpochDay: Long
    ): Boolean {
        if (state.dismissedForever) return false
        if (!hasMissingPermission) return false
        val lastDay = state.lastPromptEpochDay ?: return false
        return (todayEpochDay - lastDay) >= MIN_DAYS_BETWEEN_PROMPTS ||
            state.launchesSincePrompt >= MIN_LAUNCHES_BETWEEN_PROMPTS
    }
}
