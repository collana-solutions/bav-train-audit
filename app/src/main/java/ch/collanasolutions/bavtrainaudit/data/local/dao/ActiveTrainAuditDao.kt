// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.local.dao

import androidx.room.*
import ch.collanasolutions.bavtrainaudit.data.local.entities.ActiveTrainAuditEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.ActiveTrainAuditWithWagons
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Active Train Audits
 * Provides methods to interact with the active_train_audit table
 */
@Dao
interface ActiveTrainAuditDao {
    
    /**
     * Insert a new train audit
     * @return the ID of the inserted audit
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(audit: ActiveTrainAuditEntity): Long
    
    /**
     * Update an existing train audit
     */
    @Update
    suspend fun update(audit: ActiveTrainAuditEntity)
    
    /**
     * Delete a train audit (cascade deletes wagons and errors)
     */
    @Delete
    suspend fun delete(audit: ActiveTrainAuditEntity)
    
    /**
     * Delete all train audits
     */
    @Query("DELETE FROM active_train_audit")
    suspend fun deleteAll()

    /**
     * Delete train by trainID
     */
    @Query("DELETE FROM active_train_audit WHERE train_id = :trainId")
    suspend fun deleteByTrainId(trainId: String)

    /**
     * Get all active train audits
     * Returns Flow for reactive updates
     */
    @Query("SELECT * FROM active_train_audit ORDER BY created_at DESC")
    fun getAllFlow(): Flow<List<ActiveTrainAuditEntity>>
    
    /**
     * Get all active train audits as list
     */
    @Query("SELECT * FROM active_train_audit ORDER BY created_at DESC")
    suspend fun getAll(): List<ActiveTrainAuditEntity>
    
    /**
     * Get train audit by ID
     */
    @Query("SELECT * FROM active_train_audit WHERE id = :id")
    suspend fun getById(id: Long): ActiveTrainAuditEntity?
    
    /**
     * Get train audit by ID with Flow
     */
    @Query("SELECT * FROM active_train_audit WHERE id = :id")
    fun getByIdFlow(id: Long): Flow<ActiveTrainAuditEntity?>
    
    /**
     * Get complete train audit with all wagons and errors
     */
    @Transaction
    @Query("SELECT * FROM active_train_audit WHERE id = :id")
    suspend fun getTrainAuditWithWagons(id: Long): ActiveTrainAuditWithWagons?
    
    /**
     * Get complete train audit with all wagons and errors (Flow)
     */
    @Transaction
    @Query("SELECT * FROM active_train_audit WHERE id = :id")
    fun getTrainAuditWithWagonsFlow(id: Long): Flow<ActiveTrainAuditWithWagons?>
    
    /**
     * Get all complete train audits with wagons and errors
     */
    @Transaction
    @Query("SELECT * FROM active_train_audit ORDER BY created_at DESC")
    fun getAllTrainAuditsWithWagonsFlow(): Flow<List<ActiveTrainAuditWithWagons>>
    
    /**
     * Get train audits by status
     */
    @Query("SELECT * FROM active_train_audit WHERE status = :status ORDER BY created_at DESC")
    fun getByStatus(status: String): Flow<List<ActiveTrainAuditEntity>>
    
    /**
     * Get train audits by train number
     */
    @Query("SELECT * FROM active_train_audit WHERE train_number = :trainNumber ORDER BY created_at DESC")
    fun getByTrainNumber(trainNumber: Int): Flow<List<ActiveTrainAuditEntity>>
    
    /**
     * Get the most recent IN_PROGRESS audit (typically only one should exist)
     */
    @Query("SELECT * FROM active_train_audit WHERE status = 'IN_PROGRESS' ORDER BY updated_at DESC LIMIT 1")
    suspend fun getCurrentInProgressAudit(): ActiveTrainAuditEntity?
    
    /**
     * Get count of active audits
     */
    @Query("SELECT COUNT(*) FROM active_train_audit")
    suspend fun getCount(): Int
    
    /**
     * Update audit status
     */
    @Query("UPDATE active_train_audit SET status = :status, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, updatedAt: Long = System.currentTimeMillis())
    
    /**
     * Get train audit by train_id
     */
    @Query("SELECT * FROM active_train_audit WHERE train_id = :trainId")
    suspend fun getByTrainId(trainId: String): ActiveTrainAuditEntity?
    
    /**
     * Upsert (insert or update) train audit based on train_id
     * If a record with the same train_id exists, it will be updated
     * Otherwise, a new record will be inserted
     */
    @Transaction
    suspend fun upsertByTrainId(audit: ActiveTrainAuditEntity) {
        val existing = getByTrainId(audit.trainId)
        if (existing != null) {
            // Update existing record, preserving the original id
            update(audit.copy(id = existing.id, updatedAt = System.currentTimeMillis()))
        } else {
            // Insert new record
            insert(audit)
        }
    }

    /**
     * Get all distinct import_date values (for cleanup filtering in Kotlin)
     */
    @Query("SELECT DISTINCT import_date FROM active_train_audit WHERE import_date IS NOT NULL")
    suspend fun getDistinctImportDates(): List<String>

    /**
     * Delete all active train audit entries with a specific import_date.
     * Cascade will delete related active_wagon_data and active_wagon_error.
     */
    @Query("DELETE FROM active_train_audit WHERE import_date = :importDate")
    suspend fun deleteByImportDate(importDate: String)
}
