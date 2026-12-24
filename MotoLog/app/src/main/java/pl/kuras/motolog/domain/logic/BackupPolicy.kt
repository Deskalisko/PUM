package pl.kuras.motolog.domain.logic

import java.time.LocalDate
import java.time.LocalTime

data class BackupSettingsState(
    val reminderDismissedForever: Boolean = false,
    val reminderLastPromptEpochDay: Long? = null,
    val autoBackupEnabled: Boolean = false,
    val autoBackupIntervalDays: Int = BackupPolicy.DEFAULT_INTERVAL_DAYS,
    val autoBackupMaxCopies: Int = BackupPolicy.DEFAULT_MAX_COPIES,
    val autoBackupTreeUri: String? = null,
    val autoBackupLastEpochDay: Long? = null,
    val autoBackupError: String? = null
)

object BackupPolicy {
    const val DEFAULT_REMINDER_DAYS = 30L
    const val DEFAULT_INTERVAL_DAYS = 30
    const val DEFAULT_MAX_COPIES = 3
    const val MIN_MAX_COPIES = 1
    const val MAX_MAX_COPIES = 10
    const val AUTO_BACKUP_PREFIX = "motolog_auto_backup_"
    val INTERVAL_OPTIONS = listOf(7, 14, 30, 60)

    fun shouldShowReminderPrompt(
        state: BackupSettingsState,
        hasData: Boolean,
        todayEpochDay: Long
    ): Boolean {
        if (state.reminderDismissedForever) return false
        if (!hasData) return false
        val autoBackupHealthy = state.autoBackupEnabled &&
            !state.autoBackupTreeUri.isNullOrBlank() &&
            state.autoBackupError.isNullOrBlank()
        if (autoBackupHealthy) return false
        val lastDay = state.reminderLastPromptEpochDay ?: return false
        return (todayEpochDay - lastDay) >= DEFAULT_REMINDER_DAYS
    }

    fun shouldRunAutoBackup(
        state: BackupSettingsState,
        hasData: Boolean,
        todayEpochDay: Long
    ): Boolean {
        if (!state.autoBackupEnabled) return false
        if (state.autoBackupTreeUri.isNullOrBlank()) return false
        if (!hasData) return false
        val lastDay = state.autoBackupLastEpochDay ?: return true
        val interval = state.autoBackupIntervalDays.coerceAtLeast(1)
        return (todayEpochDay - lastDay) >= interval
    }

    fun buildAutoBackupFileName(date: LocalDate, time: LocalTime): String {
        val hh = time.hour.toString().padStart(2, '0')
        val mm = time.minute.toString().padStart(2, '0')
        return "$AUTO_BACKUP_PREFIX${date}_$hh$mm.csv"
    }

    /**
     * Given `(documentIdOrName, lastModifiedMillis)` paired with `displayName`,
     * returns the IDs of auto-backup files to remove so at most [maxCopies] newest remain.
     * Manual exports without [AUTO_BACKUP_PREFIX] are never returned.
     */
    fun backupsToDelete(
        files: List<BackupFileEntry>,
        maxCopies: Int
    ): List<BackupFileEntry> {
        val limit = maxCopies.coerceIn(MIN_MAX_COPIES, MAX_MAX_COPIES)
        val managed = files
            .filter {
                it.displayName.startsWith(AUTO_BACKUP_PREFIX) &&
                    it.displayName.contains(".csv", ignoreCase = true)
            }
            .sortedWith(compareByDescending<BackupFileEntry> { it.lastModified }.thenByDescending { it.displayName })
        return if (managed.size <= limit) emptyList() else managed.drop(limit)
    }
}

data class BackupFileEntry(
    val id: String,
    val displayName: String,
    val lastModified: Long
)
