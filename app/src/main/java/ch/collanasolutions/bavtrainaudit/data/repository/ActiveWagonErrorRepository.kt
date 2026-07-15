// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.repository

import ch.collanasolutions.bavtrainaudit.data.local.dao.ActiveWagonErrorDao
import ch.collanasolutions.bavtrainaudit.data.local.entities.ActiveWagonErrorEntity
import kotlinx.coroutines.flow.Flow
import timber.log.Timber

/**
 * Repository for Active Wagon Error operations
 * Provides a clean API for accessing wagon error data
 */
class ActiveWagonErrorRepository(
    private val activeWagonErrorDao: ActiveWagonErrorDao
) {
    
    /**
     * Get error by ID
     */
    suspend fun getErrorById(id: Long): ActiveWagonErrorEntity? {
        return activeWagonErrorDao.getById(id)
    }
    
    /**
     * Get error by ID with Flow
     */
    fun getErrorByIdFlow(id: Long): Flow<ActiveWagonErrorEntity?> {
        return activeWagonErrorDao.getByIdFlow(id)
    }
    
    /**
     * Get all errors for a specific wagon
     */
    fun getErrorsByWagonId(wagonId: Long): Flow<List<ActiveWagonErrorEntity>> {
        return activeWagonErrorDao.getErrorsByWagonId(wagonId)
    }
    
    /**
     * Get all errors for a specific wagon as list
     */
    suspend fun getErrorsByWagonIdList(wagonId: Long): List<ActiveWagonErrorEntity> {
        return activeWagonErrorDao.getErrorsByWagonIdList(wagonId)
    }
    
    /**
     * Get errors by error code
     */
    fun getErrorsByCode(errorCode: String): Flow<List<ActiveWagonErrorEntity>> {
        return activeWagonErrorDao.getErrorsByCode(errorCode)
    }
    
    /**
     * Get errors by severity
     */
    fun getErrorsBySeverity(severity: String): Flow<List<ActiveWagonErrorEntity>> {
        return activeWagonErrorDao.getErrorsByDeficit(severity)
    }
    
    /**
     * Insert a new error
     * @return the ID of the inserted error
     */
    suspend fun insertError(error: ActiveWagonErrorEntity): Long {
        val id = activeWagonErrorDao.insert(error)
        Timber.d("Inserted error with ID: $id, error code: ${error.errorCode}")
        return id
    }
    
    /**
     * Insert multiple errors
     */
    suspend fun insertErrors(errors: List<ActiveWagonErrorEntity>) {
        activeWagonErrorDao.insertAll(errors)
        Timber.d("Inserted ${errors.size} errors")
    }
    
    /**
     * Update an existing error
     */
    suspend fun updateError(error: ActiveWagonErrorEntity) {
        activeWagonErrorDao.update(error)
        Timber.d("Updated error with ID: ${error.id}")
    }
    
    /**
     * Delete an error
     */
    suspend fun deleteError(error: ActiveWagonErrorEntity) {
        activeWagonErrorDao.delete(error)
        Timber.d("Deleted error with ID: ${error.id}")
    }
    
    /**
     * Delete all errors for a specific wagon
     */
    suspend fun deleteErrorsByWagonId(wagonId: Long) {
        activeWagonErrorDao.deleteByWagonId(wagonId)
        Timber.d("Deleted all errors for wagon: $wagonId")
    }
    
    /**
     * Get count of errors for a wagon
     */
    suspend fun getErrorCount(wagonId: Long): Int {
        return activeWagonErrorDao.getErrorCount(wagonId)
    }
}
