// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.repository

import ch.collanasolutions.bavtrainaudit.data.local.dao.ActiveWagonDataDao
import ch.collanasolutions.bavtrainaudit.data.local.entities.ActiveWagonDataEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.ActiveWagonWithErrors
import kotlinx.coroutines.flow.Flow
import timber.log.Timber

/**
 * Repository for Active Wagon Data operations
 * Provides a clean API for accessing wagon data
 */
class ActiveWagonDataRepository(
    private val activeWagonDataDao: ActiveWagonDataDao
) {
    
    /**
     * Get wagon by ID
     */
    suspend fun getWagonById(id: Long): ActiveWagonDataEntity? {
        return activeWagonDataDao.getById(id)
    }
    
    /**
     * Get wagon by ID with Flow
     */
    fun getWagonByIdFlow(id: Long): Flow<ActiveWagonDataEntity?> {
        return activeWagonDataDao.getByIdFlow(id)
    }
    
    /**
     * Get all wagons for a specific train audit
     */
    fun getWagonsByTrainAuditId(trainAuditId: Long): Flow<List<ActiveWagonDataEntity>> {
        return activeWagonDataDao.getWagonsByTrainAuditId(trainAuditId)
    }
    
    /**
     * Get wagon with errors by ID
     */
    suspend fun getWagonWithErrors(id: Long): ActiveWagonWithErrors? {
        return activeWagonDataDao.getWagonWithErrors(id)
    }
    
    /**
     * Get wagon with errors by ID (Flow)
     */
    fun getWagonWithErrorsFlow(id: Long): Flow<ActiveWagonWithErrors?> {
        return activeWagonDataDao.getWagonWithErrorsFlow(id)
    }
    
    /**
     * Get all wagons with errors for a train audit
     */
    fun getWagonsWithErrorsByTrainAuditId(trainAuditId: Long): Flow<List<ActiveWagonWithErrors>> {
        return activeWagonDataDao.getWagonsWithErrorsByTrainAuditId(trainAuditId)
    }
    
    /**
     * Insert a new wagon
     * @return the ID of the inserted wagon
     */
    suspend fun insertWagon(wagon: ActiveWagonDataEntity): Long {
        val id = activeWagonDataDao.insert(wagon)
        Timber.d("Inserted wagon with ID: $id, wagon number: ${wagon.wagonNr}")
        return id
    }
    
    /**
     * Insert multiple wagons
     */
    suspend fun insertWagons(wagons: List<ActiveWagonDataEntity>) {
        activeWagonDataDao.insertAll(wagons)
        Timber.d("Inserted ${wagons.size} wagons")
    }
    
    /**
     * Update an existing wagon
     */
    suspend fun updateWagon(wagon: ActiveWagonDataEntity) {
        activeWagonDataDao.update(wagon)
        Timber.d("Updated wagon with ID: ${wagon.id}")
    }
    
    /**
     * Update wagon status color
     */
    suspend fun updateWagonStatusColor(id: Long, statusColor: String) {
        activeWagonDataDao.updateStatusColor(id, statusColor)
        Timber.d("Updated wagon $id status color to: $statusColor")
    }
    
    /**
     * Delete a wagon (cascade deletes errors)
     */
    suspend fun deleteWagon(wagon: ActiveWagonDataEntity) {
        activeWagonDataDao.delete(wagon)
        Timber.d("Deleted wagon with ID: ${wagon.id}")
    }
    
    /**
     * Delete all wagons for a specific train audit
     */
    suspend fun deleteWagonsByTrainAuditId(trainAuditId: Long) {
        activeWagonDataDao.deleteByTrainAuditId(trainAuditId)
        Timber.d("Deleted all wagons for train audit: $trainAuditId")
    }
    
    /**
     * Get count of wagons for a train audit
     */
    suspend fun getWagonCount(trainAuditId: Long): Int {
        return activeWagonDataDao.getWagonCount(trainAuditId)
    }
}
