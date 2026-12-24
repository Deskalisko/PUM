package pl.kuras.motolog.data.repository

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import pl.kuras.motolog.domain.logic.BackupFileEntry
import pl.kuras.motolog.domain.logic.BackupPolicy

object AutoBackupStorage {

    fun writeAutoBackup(
        context: Context,
        treeUriString: String,
        fileName: String,
        csvContent: String,
        maxCopies: Int
    ): Result<Unit> = runCatching {
        val resolver = context.contentResolver
        val treeUri = Uri.parse(treeUriString)
        val hasPersistedPermission = resolver.persistedUriPermissions.any {
            it.uri == treeUri && it.isWritePermission && it.isReadPermission
        }
        if (!hasPersistedPermission) {
            error("No persisted folder permission")
        }

        val bytes = csvContent.toByteArray(Charsets.UTF_8)
        if (bytes.isEmpty()) {
            error("Backup content is empty")
        }

        val parentDocId = DocumentsContract.getTreeDocumentId(treeUri)
        val parentDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, parentDocId)
        val createdUri = DocumentsContract.createDocument(resolver, parentDocUri, "text/csv", fileName)
            ?: error("Could not create backup file")

        try {
            val stream = resolver.openOutputStream(createdUri, "w") ?: error("Output stream unavailable")
            stream.use {
                it.write(bytes)
                it.flush()
            }
        } catch (e: Exception) {
            runCatching { DocumentsContract.deleteDocument(resolver, createdUri) }
            throw e
        }

        // Delete oldest auto-backups only after the new file is safely written.
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED
        )
        val existing = mutableListOf<BackupFileEntry>()
        resolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
            val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            val modIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
            while (cursor.moveToNext()) {
                val docId = if (idIdx >= 0) cursor.getString(idIdx) else null
                val name = if (nameIdx >= 0) cursor.getString(nameIdx) else null
                val modified = if (modIdx >= 0) cursor.getLong(modIdx) else 0L
                if (!docId.isNullOrBlank() && !name.isNullOrBlank()) {
                    existing.add(BackupFileEntry(docId, name, modified))
                }
            }
        }
        BackupPolicy.backupsToDelete(existing, maxCopies).forEach { entry ->
            val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, entry.id)
            runCatching { DocumentsContract.deleteDocument(resolver, docUri) }
        }
    }

    fun getFolderDisplayName(treeUriString: String?): String? {
        if (treeUriString.isNullOrBlank()) return null
        return runCatching {
            val uri = Uri.parse(treeUriString)
            val docId = DocumentsContract.getTreeDocumentId(uri)
            val afterColon = docId.substringAfter(':', docId)
            afterColon.ifBlank { docId }
        }.getOrNull()
    }
}
