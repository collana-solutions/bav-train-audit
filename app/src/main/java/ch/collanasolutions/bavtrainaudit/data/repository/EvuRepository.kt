// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.repository

import ch.collanasolutions.bavtrainaudit.data.local.dao.EvuDao
import ch.collanasolutions.bavtrainaudit.data.local.entities.EvuEntity
import kotlinx.coroutines.flow.Flow
import timber.log.Timber

class EvuRepository(
    private val evuDao: EvuDao
) {
    
    fun getAllEvus(): Flow<List<EvuEntity>> {
        return evuDao.getAllFlow()
    }
    
    suspend fun getEvuById(id: Int): EvuEntity? {
        return evuDao.getById(id)
    }
    
    suspend fun getEvuByAbbreviation(abbreviation: String): Flow<List<EvuEntity>> {
        return evuDao.getByAbbreviation(abbreviation)
    }
    
    fun searchEvus(query: String): Flow<List<EvuEntity>> {
        return if (query.isBlank()) {
            evuDao.getAllFlow()
        } else {
            evuDao.searchByName(query)
        }
    }
    
    suspend fun insertEvus(evus: List<EvuEntity>) {
        evuDao.insertAll(evus)
        Timber.d("Inserted ${evus.size} EVU entries")
    }
    
    suspend fun deleteAllEvus() {
        evuDao.deleteAll()
        Timber.d("Deleted all EVU entries")
    }
    
    suspend fun getEvuCount(): Int {
        return evuDao.getCount()
    }
    
    suspend fun importFromCsv(evus: List<EvuEntity>): Result<Int> {
        return try {
            deleteAllEvus()
            evus.chunked(100).forEach { chunk ->
                insertEvus(chunk)
            }
            val finalCount = getEvuCount()
            Timber.i("Successfully imported $finalCount EVU entries")
            Result.success(finalCount)
        } catch (e: Exception) {
            Timber.e(e, "Failed to import EVUs")
            Result.failure(e)
        }
    }
}
