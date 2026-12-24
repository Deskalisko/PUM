package pl.kuras.motolog.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class BackupPolicyTest {

    @Test
    fun reminderShowsAfter30DaysWhenDataExistsAndAutoBackupOff() {
        val state = BackupSettingsState(
            reminderDismissedForever = false,
            reminderLastPromptEpochDay = 100L,
            autoBackupEnabled = false
        )
        assertFalse(BackupPolicy.shouldShowReminderPrompt(state, hasData = true, todayEpochDay = 129L))
        assertTrue(BackupPolicy.shouldShowReminderPrompt(state, hasData = true, todayEpochDay = 130L))
    }

    @Test
    fun reminderHiddenWhenEmptyGarageOrDismissedForever() {
        val base = BackupSettingsState(reminderLastPromptEpochDay = 100L)
        assertFalse(BackupPolicy.shouldShowReminderPrompt(base, hasData = false, todayEpochDay = 200L))
        assertFalse(
            BackupPolicy.shouldShowReminderPrompt(
                base.copy(reminderDismissedForever = true),
                hasData = true,
                todayEpochDay = 200L
            )
        )
    }

    @Test
    fun reminderSuppressedOnlyWhenAutoBackupHealthy() {
        val healthy = BackupSettingsState(
            reminderLastPromptEpochDay = 100L,
            autoBackupEnabled = true,
            autoBackupTreeUri = "content://tree/backup",
            autoBackupError = null
        )
        assertFalse(BackupPolicy.shouldShowReminderPrompt(healthy, hasData = true, todayEpochDay = 200L))

        val broken = healthy.copy(autoBackupError = "Folder removed")
        assertTrue(BackupPolicy.shouldShowReminderPrompt(broken, hasData = true, todayEpochDay = 200L))
    }

    @Test
    fun autoBackupRunsOnlyWhenEnabledWithFolderDataAndIntervalElapsed() {
        val state = BackupSettingsState(
            autoBackupEnabled = true,
            autoBackupTreeUri = "content://tree/backup",
            autoBackupIntervalDays = 14,
            autoBackupLastEpochDay = 100L
        )
        assertFalse(BackupPolicy.shouldRunAutoBackup(state, hasData = true, todayEpochDay = 113L))
        assertTrue(BackupPolicy.shouldRunAutoBackup(state, hasData = true, todayEpochDay = 114L))
        assertTrue(BackupPolicy.shouldRunAutoBackup(state.copy(autoBackupLastEpochDay = null), hasData = true, todayEpochDay = 100L))
        assertFalse(BackupPolicy.shouldRunAutoBackup(state, hasData = false, todayEpochDay = 200L))
        assertFalse(BackupPolicy.shouldRunAutoBackup(state.copy(autoBackupEnabled = false), hasData = true, todayEpochDay = 200L))
        assertFalse(BackupPolicy.shouldRunAutoBackup(state.copy(autoBackupTreeUri = null), hasData = true, todayEpochDay = 200L))
    }

    @Test
    fun backupsToDeletePrunesOnlyOldestManagedFiles() {
        val files = listOf(
            BackupFileEntry("manual", "moje_tankowania.csv", 10L),
            BackupFileEntry("b1", "motolog_auto_backup_2026-10-01_0900.csv", 100L),
            BackupFileEntry("b2", "motolog_auto_backup_2026-11-01_0900.csv", 200L),
            BackupFileEntry("b3", "motolog_auto_backup_2026-12-01_0900.csv", 300L),
            BackupFileEntry("b4", "motolog_auto_backup_2026-12-15_0900.csv", 400L)
        )
        val toDelete = BackupPolicy.backupsToDelete(files, maxCopies = 2)
        assertEquals(listOf("b2", "b1"), toDelete.map { it.id })
    }

    @Test
    fun buildAutoBackupFileNameFormatsDateAndTime() {
        val name = BackupPolicy.buildAutoBackupFileName(
            LocalDate.of(2026, 12, 24),
            LocalTime.of(9, 5)
        )
        assertEquals("motolog_auto_backup_2026-12-24_0905.csv", name)
    }
}
