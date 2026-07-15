// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.repository

import ch.collanasolutions.bavtrainaudit.data.local.dao.TrainlistDao
import ch.collanasolutions.bavtrainaudit.data.local.entities.TrainlistEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber

/**
 * Repository for Trainlist data operations
 * Provides a clean API for accessing trainlist data
 */
class TrainlistRepository(
    private val trainlistDao: TrainlistDao
) {
    private val _trainData = MutableStateFlow<List<TrainlistEntity>?>(null)
    val trainData: StateFlow<List<TrainlistEntity>?> = _trainData.asStateFlow()

    /**
     * Get all trainlist entries as Flow
     */
    fun getAllTrainlist(): Flow<List<TrainlistEntity>> {
        return trainlistDao.getAllFlow()
    }
    
    /**
     * Get trainlist entry by ID
     */
    suspend fun getTrainlistById(id: Int): TrainlistEntity? {
        return trainlistDao.getById(id)
    }
    
    /**
     * Get trainlist entries by Train ID (unique per import)
     */
    fun getTrainlistByTrainId(trainId: String): Flow<List<TrainlistEntity>> {
        return trainlistDao.getByTrainId(trainId)
    }
    
    /**
     * Get trainlist entries by Trassen-ID
     */
    fun getTrainlistByTrassenId(trassenId: String): Flow<List<TrainlistEntity>> {
        return trainlistDao.getByTrassenId(trassenId)
    }
    
    /**
     * Get trainlist entries by Wagon number
     */
    fun getTrainlistByWagonNr(wgNr: String): Flow<List<TrainlistEntity>> {
        return trainlistDao.getByWagonNr(wgNr)
    }
    
    /**
     * Get trainlist entries by Betriebstag
     */
    fun getTrainlistByBetriebstag(betriebstag: String): Flow<List<TrainlistEntity>> {
        return trainlistDao.getByBetriebstag(betriebstag)
    }
    
    /**
     * Search trainlist by query
     */
    fun searchTrainlist(query: String): Flow<List<TrainlistEntity>> {
        return if (query.isBlank()) {
            trainlistDao.getAllFlow()
        } else {
            trainlistDao.searchByTrassenIdOrWagonNr(query)
        }
    }
    
    /**
     * Insert a single trainlist entry
     */
    suspend fun insertTrainlist(trainlist: TrainlistEntity) {
        trainlistDao.insert(trainlist)
        Timber.d("Inserted trainlist with Trassen-ID: ${trainlist.trassenId}")
    }
    
    /**
     * Insert multiple trainlist entries (batch import)
     */
    suspend fun insertTrainlist(trainlist: List<TrainlistEntity>) {
        trainlistDao.insertAll(trainlist)
        Timber.d("Inserted ${trainlist.size} trainlist entries")
    }
    
    /**
     * Update a trainlist entry
     */
    suspend fun updateTrainlist(trainlist: TrainlistEntity) {
        trainlistDao.update(trainlist)
        Timber.d("Updated trainlist with Trassen-ID: ${trainlist.trassenId}")
    }




    /**
     * Delete a trainlist entries where trainId matches
     */
    suspend fun deleteTrainlistByTrainId(trainId: String) {
        trainlistDao.deleteByTrainId(trainId)
        Timber.d("Deleted trainlist with train-ID: $trainId")
    }


    /**
     * Delete a trainlist entry
     */
    suspend fun deleteTrainlist(trainlist: TrainlistEntity) {
        trainlistDao.delete(trainlist)
        Timber.d("Deleted trainlist with Trassen-ID: ${trainlist.trassenId}")
    }
    
    /**
     * Delete all trainlist entries (for fresh import)
     */
    suspend fun deleteAllTrainlist() {
        trainlistDao.deleteAll()
        Timber.d("Deleted all trainlist entries from database")
    }
    
    /**
     * Get total count of trainlist entries
     */
    suspend fun getTrainlistCount(): Int {
        return trainlistDao.getCount()
    }
    
    /**
     * Get distinct Trassen-IDs
     */
    suspend fun getDistinctTrassenIds(): List<String> {
        return trainlistDao.getDistinctTrassenIds()
    }
    
    /**
     * Get distinct Betriebstage
     */
    suspend fun getDistinctBetriebstage(): List<String> {
        return trainlistDao.getDistinctBetriebstage()
    }
    
    /**
     * Import trainlist from CSV data
     * Replaces all existing data
     */
    suspend fun importFromCsv(trainlist: List<TrainlistEntity>): Result<Int> {
        return try {
            // Delete existing data
            //deleteAllTrainlist()
            
            // Insert new data in chunks for better performance
            trainlist.chunked(100).forEach { chunk ->
                insertTrainlist(chunk)
            }

            //update dataSet
            _trainData.value = trainlist

            val finalCount = getTrainlistCount()
            Timber.i("Successfully imported $finalCount trainlist entries")
            Result.success(finalCount)
        } catch (e: Exception) {
            Timber.e(e, "Failed to import trainlist")
            Result.failure(e)
        }
    }
}
