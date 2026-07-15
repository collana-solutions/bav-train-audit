// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.repository

import ch.collanasolutions.bavtrainaudit.data.local.dao.TrainStationDao
import ch.collanasolutions.bavtrainaudit.data.local.entities.TrainStationEntity
import kotlinx.coroutines.flow.Flow
import timber.log.Timber

class TrainStationRepository(
    private val trainStationDao: TrainStationDao
) {
    
    fun getAllTrainStations(): Flow<List<TrainStationEntity>> {
        return trainStationDao.getAllFlow()
    }
    
    suspend fun getTrainStationById(id: Int): TrainStationEntity? {
        return trainStationDao.getById(id)
    }
    
    suspend fun getTrainStationByCode(bhfCode: String): TrainStationEntity? {
        return trainStationDao.getByCode(bhfCode)
    }
    
    fun searchTrainStations(query: String): Flow<List<TrainStationEntity>> {
        return if (query.isBlank()) {
            trainStationDao.getAllFlow()
        } else {
            trainStationDao.searchByName(query)
        }
    }
    
    suspend fun insertTrainStations(trainStations: List<TrainStationEntity>) {
        trainStationDao.insertAll(trainStations)
        Timber.d("Inserted ${trainStations.size} train station entries")
    }
    
    suspend fun deleteAllTrainStations() {
        trainStationDao.deleteAll()
        Timber.d("Deleted all train station entries")
    }
    
    suspend fun getTrainStationCount(): Int {
        return trainStationDao.getCount()
    }
    
    suspend fun importFromCsv(trainStations: List<TrainStationEntity>): Result<Int> {
        return try {
            deleteAllTrainStations()
            trainStations.chunked(100).forEach { chunk ->
                insertTrainStations(chunk)
            }
            val finalCount = getTrainStationCount()
            Timber.i("Successfully imported $finalCount train station entries")
            Result.success(finalCount)
        } catch (e: Exception) {
            Timber.e(e, "Failed to import train stations")
            Result.failure(e)
        }
    }
}
