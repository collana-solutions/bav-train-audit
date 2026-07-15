// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.repository

import ch.collanasolutions.bavtrainaudit.data.local.dao.ImportMetadataDao
import ch.collanasolutions.bavtrainaudit.data.local.entities.ImportMetadataEntity
import kotlinx.coroutines.flow.Flow
import timber.log.Timber
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Repository for Import Metadata operations
 * Provides a clean API for tracking import history
 */
class ImportMetadataRepository(
    private val importMetadataDao: ImportMetadataDao
) {
    
    /**
     * Get metadata for a specific import type
     */
    suspend fun getMetadataByType(importType: String): ImportMetadataEntity? {
        return importMetadataDao.getByImportType(importType)
    }
    
    /**
     * Get metadata for a specific import type as Flow
     */
    fun getMetadataByTypeFlow(importType: String): Flow<ImportMetadataEntity?> {
        return importMetadataDao.getByImportTypeFlow(importType)
    }
    
    /**
     * Get all import metadata
     */
    fun getAllMetadata(): Flow<List<ImportMetadataEntity>> {
        return importMetadataDao.getAllFlow()
    }
    
    /**
     * Update import metadata after successful import
     * Increments import count if entry already exists
     */
    suspend fun updateImportMetadata(
        importType: String,
        recordCount: Int
    ) {
        val now = System.currentTimeMillis()
        val formatted = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
        )
        
        // Get existing metadata to increment count
        val existing = importMetadataDao.getByImportType(importType)
        val newCount = (existing?.importCount ?: 0) + 1
        
        val metadata = ImportMetadataEntity(
            importType = importType,
            lastImportTimestamp = now,
            lastImportDateFormatted = formatted,
            importCount = newCount,
            lastRecordCount = recordCount
        )
        
        importMetadataDao.upsert(metadata)
        Timber.d("Updated import metadata for $importType: $recordCount records at $formatted (import #$newCount)")
    }
    
    /**
     * Delete metadata for a specific import type
     */
    suspend fun deleteMetadata(importType: String) {
        importMetadataDao.deleteByImportType(importType)
        Timber.d("Deleted import metadata for $importType")
    }
    
    /**
     * Delete all import metadata
     */
    suspend fun deleteAllMetadata() {
        importMetadataDao.deleteAll()
        Timber.d("Deleted all import metadata")
    }
    
    /**
     * Get count of tracked import types
     */
    suspend fun getMetadataCount(): Int {
        return importMetadataDao.getCount()
    }
}
