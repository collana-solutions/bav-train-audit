// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.repository

import ch.collanasolutions.bavtrainaudit.data.local.dao.AuditorDao
import ch.collanasolutions.bavtrainaudit.data.local.entities.AuditorEntity
import kotlinx.coroutines.flow.Flow
import timber.log.Timber

class AuditorRepository(
    private val auditorDao: AuditorDao
) {
    
    fun getAllAuditors(): Flow<List<AuditorEntity>> {
        return auditorDao.getAllFlow()
    }
    
    suspend fun getAuditorById(id: Int): AuditorEntity? {
        return auditorDao.getById(id)
    }
    
    suspend fun getAuditorByAbkurzung(abkurzung: String): AuditorEntity? {
        return auditorDao.getByAbkurzung(abkurzung)
    }
    
    fun searchAuditors(query: String): Flow<List<AuditorEntity>> {
        return if (query.isBlank()) {
            auditorDao.getAllFlow()
        } else {
            auditorDao.searchByName(query)
        }
    }
    
    suspend fun insertAuditors(auditors: List<AuditorEntity>) {
        auditorDao.insertAll(auditors)
        Timber.d("Inserted ${auditors.size} auditor entries")
    }
    
    suspend fun deleteAllAuditors() {
        auditorDao.deleteAll()
        Timber.d("Deleted all auditor entries")
    }
    
    suspend fun getAuditorCount(): Int {
        return auditorDao.getCount()
    }
    
    suspend fun importFromCsv(auditors: List<AuditorEntity>): Result<Int> {
        return try {
            deleteAllAuditors()
            auditors.chunked(100).forEach { chunk ->
                insertAuditors(chunk)
            }
            val finalCount = getAuditorCount()
            Timber.i("Successfully imported $finalCount auditor entries")
            Result.success(finalCount)
        } catch (e: Exception) {
            Timber.e(e, "Failed to import auditors")
            Result.failure(e)
        }
    }
}
