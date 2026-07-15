// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.local.dao

import androidx.room.*
import ch.collanasolutions.bavtrainaudit.data.local.entities.ActiveWagonErrorEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Active Wagon Errors
 * Provides methods to interact with the active_wagon_error table
 */
@Dao
interface ActiveWagonErrorDao {
    
    /**
     * Insert a new error
     * @return the ID of the inserted error
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(error: ActiveWagonErrorEntity): Long
    
    /**
     * Insert multiple errors
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(errors: List<ActiveWagonErrorEntity>)
    
    /**
     * Update an existing error
     */
    @Update
    suspend fun update(error: ActiveWagonErrorEntity)
    
    /**
     * Delete an error
     */
    @Delete
    suspend fun delete(error: ActiveWagonErrorEntity)
    
    /**
     * Get error by ID
     */
    @Query("SELECT * FROM active_wagon_error WHERE id = :id")
    suspend fun getById(id: Long): ActiveWagonErrorEntity?
    
    /**
     * Get error by ID with Flow
     */
    @Query("SELECT * FROM active_wagon_error WHERE id = :id")
    fun getByIdFlow(id: Long): Flow<ActiveWagonErrorEntity?>
    
    /**
     * Get all errors for a specific wagon
     */
    @Query("SELECT * FROM active_wagon_error WHERE wagon_id = :wagonId ORDER BY created_at")
    fun getErrorsByWagonId(wagonId: Long): Flow<List<ActiveWagonErrorEntity>>
    
    /**
     * Get all errors for a specific wagon as list
     */
    @Query("SELECT * FROM active_wagon_error WHERE wagon_id = :wagonId ORDER BY created_at")
    suspend fun getErrorsByWagonIdList(wagonId: Long): List<ActiveWagonErrorEntity>
    
    /**
     * Get count of errors for a wagon
     */
    @Query("SELECT COUNT(*) FROM active_wagon_error WHERE wagon_id = :wagonId")
    suspend fun getErrorCount(wagonId: Long): Int
    
    /**
     * Delete all errors for a specific wagon
     */
    @Query("DELETE FROM active_wagon_error WHERE wagon_id = :wagonId")
    suspend fun deleteByWagonId(wagonId: Long)
    
    /**
     * Get errors by error code
     */
    @Query("SELECT * FROM active_wagon_error WHERE error_code = :errorCode ORDER BY created_at DESC")
    fun getErrorsByCode(errorCode: String): Flow<List<ActiveWagonErrorEntity>>
    
    /**
     * Get errors by severity
     */
    @Query("SELECT * FROM active_wagon_error WHERE error_department = :deficit ORDER BY created_at DESC")
    fun getErrorsByDeficit(deficit: String): Flow<List<ActiveWagonErrorEntity>>
}
