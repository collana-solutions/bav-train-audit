package ch.collanasolutions.bavtrainaudit.data.repository

import ch.collanasolutions.bavtrainaudit.data.local.dao.GrenzbahnhofeDao
import ch.collanasolutions.bavtrainaudit.data.local.entities.GrenzbahnhofeEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber

/**
 * Repository for Grenzbahnhofe data operations
 */
class GrenzbahnhofeRepository(
    private val grenzbahnhofeDao: GrenzbahnhofeDao
) {
    
    /**
     * Import grenzbahnhofe from CSV parsed data
     * @param grenzbahnhofe List of GrenzbahnhofeEntity to import
     * @return Result with count of imported entries
     */
    suspend fun importFromCsv(grenzbahnhofe: List<GrenzbahnhofeEntity>): Result<Int> {
        return withContext(Dispatchers.IO) {
            try {
                // Delete existing data
                grenzbahnhofeDao.deleteAll()
                Timber.d("Deleted existing grenzbahnhofe data")
                
                // Insert new data in chunks for better performance
                val chunkSize = 100
                grenzbahnhofe.chunked(chunkSize).forEach { chunk ->
                    grenzbahnhofeDao.insertAll(chunk)
                }
                
                val count = grenzbahnhofeDao.getCount()
                Timber.d("Imported $count grenzbahnhofe entries")
                Result.success(count)
            } catch (e: Exception) {
                Timber.e(e, "Failed to import grenzbahnhofe")
                Result.failure(e)
            }
        }
    }
    
    /**
     * Get all grenzbahnhofe
     */
    suspend fun getAll(): List<GrenzbahnhofeEntity> {
        return withContext(Dispatchers.IO) {
            grenzbahnhofeDao.getAll()
        }
    }
    
    /**
     * Search grenzbahnhofe by name
     */
    suspend fun searchByName(query: String): List<GrenzbahnhofeEntity> {
        return withContext(Dispatchers.IO) {
            grenzbahnhofeDao.searchByName(query)
        }
    }
    
    /**
     * Get count of grenzbahnhofe
     */
    suspend fun getCount(): Int {
        return withContext(Dispatchers.IO) {
            grenzbahnhofeDao.getCount()
        }
    }
}
