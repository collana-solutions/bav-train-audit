// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.local.dao

import androidx.room.*
import ch.collanasolutions.bavtrainaudit.data.local.entities.ActiveWagonDataEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.ActiveWagonWithErrors
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Active Wagon Data
 * Provides methods to interact with the active_wagon_data table
 */
@Dao
interface ActiveWagonDataDao {
    
    /**
     * Insert a new wagon
     * @return the ID of the inserted wagon
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(wagon: ActiveWagonDataEntity): Long
    
    /**
     * Insert multiple wagons
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(wagons: List<ActiveWagonDataEntity>)
    
    /**
     * Update an existing wagon
     */
    @Update
    suspend fun update(wagon: ActiveWagonDataEntity)
    
    /**
     * Delete a wagon (cascade deletes errors)
     */
    @Delete
    suspend fun delete(wagon: ActiveWagonDataEntity)
    
    /**
     * Get wagon by ID
     */
    @Query("SELECT * FROM active_wagon_data WHERE id = :id")
    suspend fun getById(id: Long): ActiveWagonDataEntity?
    
    /**
     * Get wagon by ID with Flow
     */
    @Query("SELECT * FROM active_wagon_data WHERE id = :id")
    fun getByIdFlow(id: Long): Flow<ActiveWagonDataEntity?>
    
    /**
     * Get all wagons for a specific train audit
     */
    @Query("SELECT * FROM active_wagon_data WHERE train_audit_id = :trainAuditId ORDER BY wagon_nr")
    fun getWagonsByTrainAuditId(trainAuditId: Long): Flow<List<ActiveWagonDataEntity>>
    
    /**
     * Get wagon with errors by ID
     */
    @Transaction
    @Query("SELECT * FROM active_wagon_data WHERE id = :id")
    suspend fun getWagonWithErrors(id: Long): ActiveWagonWithErrors?
    
    /**
     * Get wagon with errors by ID (Flow)
     */
    @Transaction
    @Query("SELECT * FROM active_wagon_data WHERE id = :id")
    fun getWagonWithErrorsFlow(id: Long): Flow<ActiveWagonWithErrors?>
    
    /**
     * Get all wagons with errors for a train audit
     */
    @Transaction
    @Query("SELECT * FROM active_wagon_data WHERE train_audit_id = :trainAuditId ORDER BY wagon_nr")
    fun getWagonsWithErrorsByTrainAuditId(trainAuditId: Long): Flow<List<ActiveWagonWithErrors>>
    
    /**
     * Get count of wagons for a train audit
     */
    @Query("SELECT COUNT(*) FROM active_wagon_data WHERE train_audit_id = :trainAuditId")
    suspend fun getWagonCount(trainAuditId: Long): Int
    
    /**
     * Delete all wagons for a specific train audit
     */
    @Query("DELETE FROM active_wagon_data WHERE train_audit_id = :trainAuditId")
    suspend fun deleteByTrainAuditId(trainAuditId: Long)
    
    /**
     * Update wagon status color
     */
    @Query("UPDATE active_wagon_data SET status_color = :statusColor WHERE id = :id")
    suspend fun updateStatusColor(id: Long, statusColor: String)
}
