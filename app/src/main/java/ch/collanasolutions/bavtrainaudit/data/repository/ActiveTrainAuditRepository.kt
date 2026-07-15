// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.repository

import ch.collanasolutions.bavtrainaudit.data.local.dao.ActiveTrainAuditDao
import ch.collanasolutions.bavtrainaudit.data.local.entities.ActiveTrainAuditEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.ActiveTrainAuditWithWagons
import kotlinx.coroutines.flow.Flow
import timber.log.Timber

/**
 * Repository for Active Train Audit data operations
 * Provides a clean API for accessing active train audit data
 */
class ActiveTrainAuditRepository(
    private val activeTrainAuditDao: ActiveTrainAuditDao
) {
    
    /**
     * Get all active train audits as Flow
     */
    fun getAllActiveAudits(): Flow<List<ActiveTrainAuditEntity>> {
        return activeTrainAuditDao.getAllFlow()
    }
    
    /**
     * Get train audit by ID
     */
    suspend fun getAuditById(id: Long): ActiveTrainAuditEntity? {
        return activeTrainAuditDao.getById(id)
    }
    
    /**
     * Get train audit by train_id
     */
    suspend fun getAuditByTrainId(trainId: String): ActiveTrainAuditEntity? {
        return activeTrainAuditDao.getByTrainId(trainId)
    }
    
    /**
     * Get train audit by ID with Flow
     */
    fun getAuditByIdFlow(id: Long): Flow<ActiveTrainAuditEntity?> {
        return activeTrainAuditDao.getByIdFlow(id)
    }
    
    /**
     * Get complete train audit with all wagons and errors
     */
    suspend fun getAuditWithWagons(id: Long): ActiveTrainAuditWithWagons? {
        return activeTrainAuditDao.getTrainAuditWithWagons(id)
    }
    
    /**
     * Get complete train audit with all wagons and errors (Flow)
     */
    fun getAuditWithWagonsFlow(id: Long): Flow<ActiveTrainAuditWithWagons?> {
        return activeTrainAuditDao.getTrainAuditWithWagonsFlow(id)
    }
    
    /**
     * Get all complete train audits with wagons and errors
     */
    fun getAllAuditsWithWagons(): Flow<List<ActiveTrainAuditWithWagons>> {
        return activeTrainAuditDao.getAllTrainAuditsWithWagonsFlow()
    }
    
    /**
     * Get audits by status
     */
    fun getAuditsByStatus(status: String): Flow<List<ActiveTrainAuditEntity>> {
        return activeTrainAuditDao.getByStatus(status)
    }
    
    /**
     * Get audits by train number
     */
    fun getAuditsByTrainNumber(trainNumber: Int): Flow<List<ActiveTrainAuditEntity>> {
        return activeTrainAuditDao.getByTrainNumber(trainNumber)
    }
    
    /**
     * Get the current IN_PROGRESS audit (typically only one exists)
     */
    suspend fun getCurrentInProgressAudit(): ActiveTrainAuditEntity? {
        return activeTrainAuditDao.getCurrentInProgressAudit()
    }
    
    /**
     * Insert a new train audit
     * @return the ID of the inserted audit
     */
    suspend fun insertAudit(audit: ActiveTrainAuditEntity): Long {
        val id = activeTrainAuditDao.insert(audit)
        Timber.d("Inserted train audit with ID: $id, train number: ${audit.trainNumber}")
        return id
    }

    suspend fun upsertAudit(audit: ActiveTrainAuditEntity) {
        activeTrainAuditDao.upsertByTrainId(audit)
        Timber.d("Upserted train audit with ID: ${audit.id}")
    }
    
    /**
     * Update an existing train audit
     */
    suspend fun updateAudit(audit: ActiveTrainAuditEntity) {
        activeTrainAuditDao.update(audit)
        Timber.d("Updated train audit with ID: ${audit.id}")
    }
    
    /**
     * Update audit status
     */
    suspend fun updateAuditStatus(id: Long, status: String) {
        activeTrainAuditDao.updateStatus(id, status)
        Timber.d("Updated audit $id status to: $status")
    }
    
    /**
     * Delete a train audit (cascade deletes wagons and errors)
     */
    suspend fun deleteAudit(audit: ActiveTrainAuditEntity) {
        activeTrainAuditDao.delete(audit)
        Timber.d("Deleted train audit with ID: ${audit.id}")
    }

    /**
     * Delete train audit by TrainID
     */
    suspend fun deleteAuditByTrainId(trainId: String) {
        activeTrainAuditDao.deleteByTrainId(trainId)
        Timber.d("Deleted all active train audits with ID: $trainId")
    }



    suspend fun deleteAllAudits() {
        activeTrainAuditDao.deleteAll()
        Timber.d("Deleted all active train audits")
    }
    
    /**
     * Get total count of active audits
     */
    suspend fun getAuditCount(): Int {
        return activeTrainAuditDao.getCount()
    }
}
