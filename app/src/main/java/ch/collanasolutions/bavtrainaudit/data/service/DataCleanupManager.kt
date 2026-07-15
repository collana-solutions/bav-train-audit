// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.service

import android.content.Context
import ch.collanasolutions.bavtrainaudit.data.local.dao.ActiveTrainAuditDao
import ch.collanasolutions.bavtrainaudit.data.local.dao.TrainlistDao
import timber.log.Timber
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Manages automatic cleanup of old data from the app.
 *
 * Deletes:
 * - trainlist DB rows older than [RETENTION_DAYS] based on import_date
 * - active_train_audit DB rows (and cascaded wagon_data/wagon_error) older than [RETENTION_DAYS] based on import_date
 * - Generated PDF and CSV files older than [RETENTION_DAYS] based on file lastModified timestamp
 *
 * Designed to be called once on every app start from [TrainAuditApplication.onCreate].
 */
class DataCleanupManager(
    private val context: Context,
    private val trainlistDao: TrainlistDao,
    private val activeTrainAuditDao: ActiveTrainAuditDao
) {

    companion object {
        /** Number of days to retain data before cleanup. */
        const val RETENTION_DAYS = 7L

        /** The date-time format used in the import_date columns. */
        private val IMPORT_DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")

        /** File extensions considered for cleanup. */
        private val CLEANUP_EXTENSIONS = setOf("pdf", "csv")
    }

    /**
     * Performs the full cleanup: database records and generated files.
     * Safe to call from a coroutine; all database operations are suspend functions.
     */
    suspend fun performCleanup() {
        val cutoff = LocalDateTime.now().minus(RETENTION_DAYS, ChronoUnit.DAYS)
        Timber.d("DataCleanupManager: Starting cleanup. Cutoff date: $cutoff")

        try {
            cleanupTrainlistRecords(cutoff)
        } catch (e: Exception) {
            Timber.e(e, "DataCleanupManager: Error cleaning trainlist records")
        }

        try {
            cleanupActiveTrainAuditRecords(cutoff)
        } catch (e: Exception) {
            Timber.e(e, "DataCleanupManager: Error cleaning active_train_audit records")
        }

        try {
            cleanupGeneratedFiles(cutoff)
        } catch (e: Exception) {
            Timber.e(e, "DataCleanupManager: Error cleaning generated files")
        }

        Timber.d("DataCleanupManager: Cleanup completed")
    }

    // -------------------- Database cleanup --------------------

    /**
     * Deletes trainlist rows whose import_date is older than [cutoff].
     */
    private suspend fun cleanupTrainlistRecords(cutoff: LocalDateTime) {
        val importDates = trainlistDao.getDistinctImportDates()
        var deletedBatches = 0

        for (dateString in importDates) {
            if (isOlderThanCutoff(dateString, cutoff)) {
                trainlistDao.deleteByImportDate(dateString)
                deletedBatches++
                Timber.d("DataCleanupManager: Deleted trainlist batch with import_date=$dateString")
            }
        }

        if (deletedBatches > 0) {
            Timber.i("DataCleanupManager: Removed $deletedBatches old trainlist import batch(es)")
        }
    }

    /**
     * Deletes active_train_audit rows (cascading to wagon_data and wagon_error)
     * whose import_date is older than [cutoff].
     */
    private suspend fun cleanupActiveTrainAuditRecords(cutoff: LocalDateTime) {
        val importDates = activeTrainAuditDao.getDistinctImportDates()
        var deletedBatches = 0

        for (dateString in importDates) {
            if (isOlderThanCutoff(dateString, cutoff)) {
                activeTrainAuditDao.deleteByImportDate(dateString)
                deletedBatches++
                Timber.d("DataCleanupManager: Deleted active_train_audit batch with import_date=$dateString")
            }
        }

        if (deletedBatches > 0) {
            Timber.i("DataCleanupManager: Removed $deletedBatches old active_train_audit import batch(es)")
        }
    }

    // -------------------- File cleanup --------------------

    /**
     * Deletes PDF and CSV files from external files directory that are older than [cutoff].
     */
    private fun cleanupGeneratedFiles(cutoff: LocalDateTime) {
        val externalDir = context.getExternalFilesDir(null) ?: run {
            Timber.w("DataCleanupManager: External files directory not available, skipping file cleanup")
            return
        }

        val cutoffMillis = cutoff.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        var deletedCount = 0

        externalDir.listFiles()?.forEach { file ->
            if (file.isFile && isCleanupCandidate(file) && file.lastModified() < cutoffMillis) {
                val deleted = file.delete()
                if (deleted) {
                    deletedCount++
                    Timber.d("DataCleanupManager: Deleted old file: ${file.name}")
                } else {
                    Timber.w("DataCleanupManager: Failed to delete file: ${file.name}")
                }
            }
        }

        if (deletedCount > 0) {
            Timber.i("DataCleanupManager: Removed $deletedCount old generated file(s)")
        }
    }

    // -------------------- Helpers --------------------

    /**
     * Parses [dateString] with the expected import_date format and checks whether it is
     * strictly before [cutoff].
     *
     * Returns false (= keep the record) if parsing fails, to avoid accidental data loss.
     */
    private fun isOlderThanCutoff(dateString: String, cutoff: LocalDateTime): Boolean {
        return try {
            val parsed = LocalDateTime.parse(dateString, IMPORT_DATE_FORMAT)
            parsed.isBefore(cutoff)
        } catch (e: Exception) {
            Timber.w("DataCleanupManager: Could not parse import_date '$dateString', skipping")
            false
        }
    }

    /**
     * Checks whether a file should be considered for cleanup based on its extension.
     */
    private fun isCleanupCandidate(file: File): Boolean {
        val extension = file.extension.lowercase()
        return extension in CLEANUP_EXTENSIONS
    }
}
