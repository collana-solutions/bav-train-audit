package ch.collanasolutions.bavtrainaudit.data.repository

import ch.collanasolutions.bavtrainaudit.data.local.dao.BahnhofeDao
import ch.collanasolutions.bavtrainaudit.data.local.entities.BahnhofeEntity
import kotlinx.coroutines.flow.Flow
import timber.log.Timber

class BahnhofeRepository(
    private val bahnhofeDao: BahnhofeDao
) {
    
    fun getAllBahnhofe(): Flow<List<BahnhofeEntity>> {
        return bahnhofeDao.getAllFlow()
    }
    
    suspend fun getBahnhofById(id: Int): BahnhofeEntity? {
        return bahnhofeDao.getById(id)
    }
    
    suspend fun getBahnhofByCode(bhfCode: String): BahnhofeEntity? {
        return bahnhofeDao.getByCode(bhfCode)
    }
    
    fun searchBahnhofe(query: String): Flow<List<BahnhofeEntity>> {
        return if (query.isBlank()) {
            bahnhofeDao.getAllFlow()
        } else {
            bahnhofeDao.searchByName(query)
        }
    }
    
    suspend fun insertBahnhofe(bahnhofe: List<BahnhofeEntity>) {
        bahnhofeDao.insertAll(bahnhofe)
        Timber.d("Inserted ${bahnhofe.size} bahnhofe entries")
    }
    
    suspend fun deleteAllBahnhofe() {
        bahnhofeDao.deleteAll()
        Timber.d("Deleted all bahnhofe entries")
    }
    
    suspend fun getBahnhofeCount(): Int {
        return bahnhofeDao.getCount()
    }
    
    suspend fun importFromCsv(bahnhofe: List<BahnhofeEntity>): Result<Int> {
        return try {
            deleteAllBahnhofe()
            bahnhofe.chunked(100).forEach { chunk ->
                insertBahnhofe(chunk)
            }
            val finalCount = getBahnhofeCount()
            Timber.i("Successfully imported $finalCount bahnhofe entries")
            Result.success(finalCount)
        } catch (e: Exception) {
            Timber.e(e, "Failed to import bahnhofe")
            Result.failure(e)
        }
    }
}
