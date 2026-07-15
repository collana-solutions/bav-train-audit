// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.local.dao

import androidx.room.*
import ch.collanasolutions.bavtrainaudit.data.local.entities.ImportMetadataEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Import Metadata
 * Provides methods to track import history for each CSV type
 */
@Dao
interface ImportMetadataDao {
    
    /**
     * Insert or update import metadata
     * Uses REPLACE strategy to update if import_type already exists
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(metadata: ImportMetadataEntity)
    
    /**
     * Get metadata for a specific import type
     */
    @Query("SELECT * FROM import_metadata WHERE import_type = :importType")
    suspend fun getByImportType(importType: String): ImportMetadataEntity?
    
    /**
     * Get metadata for a specific import type as Flow
     */
    @Query("SELECT * FROM import_metadata WHERE import_type = :importType")
    fun getByImportTypeFlow(importType: String): Flow<ImportMetadataEntity?>
    
    /**
     * Get all import metadata entries
     */
    @Query("SELECT * FROM import_metadata ORDER BY last_import_timestamp DESC")
    fun getAllFlow(): Flow<List<ImportMetadataEntity>>
    
    /**
     * Get all import metadata entries as list
     */
    @Query("SELECT * FROM import_metadata ORDER BY last_import_timestamp DESC")
    suspend fun getAll(): List<ImportMetadataEntity>
    
    /**
     * Delete metadata for a specific import type
     */
    @Query("DELETE FROM import_metadata WHERE import_type = :importType")
    suspend fun deleteByImportType(importType: String)
    
    /**
     * Delete all import metadata
     */
    @Query("DELETE FROM import_metadata")
    suspend fun deleteAll()
    
    /**
     * Get count of import types tracked
     */
    @Query("SELECT COUNT(*) FROM import_metadata")
    suspend fun getCount(): Int
}
