// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.repository

import ch.collanasolutions.bavtrainaudit.data.local.dao.TrainBorderStationDao
import ch.collanasolutions.bavtrainaudit.data.local.entities.TrainBorderStationEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.TrainStationEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import timber.log.Timber

/**
 * Repository for Train Border Station data operations
 */
class TrainBorderStationRepository(
    private val trainBorderStationDao: TrainBorderStationDao
) {
    
    /**
     * Import train border stations from CSV parsed data
     * @param trainBorderStations List of TrainBorderStationEntity to import
     * @return Result with count of imported entries
     */
    suspend fun importFromCsv(trainBorderStations: List<TrainBorderStationEntity>): Result<Int> {
        return withContext(Dispatchers.IO) {
            try {
                // Delete existing data
                trainBorderStationDao.deleteAll()
                Timber.d("Deleted existing train border station data")
                
                // Insert new data in chunks for better performance
                val chunkSize = 100
                trainBorderStations.chunked(chunkSize).forEach { chunk ->
                    trainBorderStationDao.insertAll(chunk)
                }
                
                val count = trainBorderStationDao.getCount()
                Timber.d("Imported $count train border station entries")
                Result.success(count)
            } catch (e: Exception) {
                Timber.e(e, "Failed to import train border stations")
                Result.failure(e)
            }
        }
    }

    fun getAllTrainBorderStations(): Flow<List<TrainBorderStationEntity>> {
        return trainBorderStationDao.getAllFlow()
    }
    /**
     * Get all train border stations
     */
    suspend fun getAll(): List<TrainBorderStationEntity> {
        return withContext(Dispatchers.IO) {
            trainBorderStationDao.getAll()
        }
    }
    
    /**
     * Search train border stations by name
     */
    suspend fun searchByName(query: String): List<TrainBorderStationEntity> {
        return withContext(Dispatchers.IO) {
            trainBorderStationDao.searchByName(query)
        }
    }
    
    /**
     * Get count of train border stations
     */
    suspend fun getCount(): Int {
        return withContext(Dispatchers.IO) {
            trainBorderStationDao.getCount()
        }
    }
}
