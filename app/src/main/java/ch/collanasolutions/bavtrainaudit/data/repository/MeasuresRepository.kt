package ch.collanasolutions.bavtrainaudit.data.repository

import ch.collanasolutions.bavtrainaudit.data.local.dao.MeasuresDao
import ch.collanasolutions.bavtrainaudit.data.local.entities.MeasuresEntity
import kotlinx.coroutines.flow.Flow
import timber.log.Timber

class MeasuresRepository(
    private val measuresDao: MeasuresDao
) {
    
    fun getAllMeasures(): Flow<List<MeasuresEntity>> {
        return measuresDao.getAllFlow()
    }
    
    suspend fun getMeasureById(id: Int): MeasuresEntity? {
        return measuresDao.getById(id)
    }
    
    suspend fun getMeasureByCode(code: String): MeasuresEntity? {
        return measuresDao.getByCode(code)
    }
    
    suspend fun insertMeasures(measures: List<MeasuresEntity>) {
        measuresDao.insertAll(measures)
        Timber.d("Inserted ${measures.size} Measures entries")
    }
    
    suspend fun deleteAllMeasures() {
        measuresDao.deleteAll()
        Timber.d("Deleted all Measures entries")
    }
    
    suspend fun getMeasuresCount(): Int {
        return measuresDao.getCount()
    }
    
    suspend fun importFromCsv(measures: List<MeasuresEntity>): Result<Int> {
        return try {
            deleteAllMeasures()
            measures.chunked(100).forEach { chunk ->
                insertMeasures(chunk)
            }
            val finalCount = getMeasuresCount()
            Timber.i("Successfully imported $finalCount Measures entries")
            Result.success(finalCount)
        } catch (e: Exception) {
            Timber.e(e, "Failed to import Measures")
            Result.failure(e)
        }
    }
}
