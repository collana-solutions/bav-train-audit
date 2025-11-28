package ch.collanasolutions.bavtrainaudit.data.repository

import ch.collanasolutions.bavtrainaudit.data.local.dao.ZuglisteDao
import ch.collanasolutions.bavtrainaudit.data.local.entities.ZuglisteEntity
import kotlinx.coroutines.flow.Flow
import timber.log.Timber

/**
 * Repository for Zugliste data operations
 * Provides a clean API for accessing zugliste data
 */
class ZuglisteRepository(
    private val zuglisteDao: ZuglisteDao
) {
    
    /**
     * Get all zugliste entries as Flow
     */
    fun getAllZugliste(): Flow<List<ZuglisteEntity>> {
        return zuglisteDao.getAllFlow()
    }
    
    /**
     * Get zugliste entry by ID
     */
    suspend fun getZuglisteById(id: Int): ZuglisteEntity? {
        return zuglisteDao.getById(id)
    }
    
    /**
     * Get zugliste entries by Trassen-ID
     */
    fun getZuglisteByTrassenId(trassenId: String): Flow<List<ZuglisteEntity>> {
        return zuglisteDao.getByTrassenId(trassenId)
    }
    
    /**
     * Get zugliste entries by Wagon number
     */
    fun getZuglisteByWagonNr(wgNr: String): Flow<List<ZuglisteEntity>> {
        return zuglisteDao.getByWagonNr(wgNr)
    }
    
    /**
     * Get zugliste entries by Betriebstag
     */
    fun getZuglisteByBetriebstag(betriebstag: String): Flow<List<ZuglisteEntity>> {
        return zuglisteDao.getByBetriebstag(betriebstag)
    }
    
    /**
     * Search zugliste by query
     */
    fun searchZugliste(query: String): Flow<List<ZuglisteEntity>> {
        return if (query.isBlank()) {
            zuglisteDao.getAllFlow()
        } else {
            zuglisteDao.searchByTrassenIdOrWagonNr(query)
        }
    }
    
    /**
     * Insert a single zugliste entry
     */
    suspend fun insertZugliste(zugliste: ZuglisteEntity) {
        zuglisteDao.insert(zugliste)
        Timber.d("Inserted zugliste with Trassen-ID: ${zugliste.trassenId}")
    }
    
    /**
     * Insert multiple zugliste entries (batch import)
     */
    suspend fun insertZugliste(zuglist: List<ZuglisteEntity>) {
        zuglisteDao.insertAll(zuglist)
        Timber.d("Inserted ${zuglist.size} zugliste entries")
    }
    
    /**
     * Update a zugliste entry
     */
    suspend fun updateZugliste(zugliste: ZuglisteEntity) {
        zuglisteDao.update(zugliste)
        Timber.d("Updated zugliste with Trassen-ID: ${zugliste.trassenId}")
    }
    
    /**
     * Delete a zugliste entry
     */
    suspend fun deleteZugliste(zugliste: ZuglisteEntity) {
        zuglisteDao.delete(zugliste)
        Timber.d("Deleted zugliste with Trassen-ID: ${zugliste.trassenId}")
    }
    
    /**
     * Delete all zugliste entries (for fresh import)
     */
    suspend fun deleteAllZugliste() {
        zuglisteDao.deleteAll()
        Timber.d("Deleted all zugliste entries from database")
    }
    
    /**
     * Get total count of zugliste entries
     */
    suspend fun getZuglisteCount(): Int {
        return zuglisteDao.getCount()
    }
    
    /**
     * Get distinct Trassen-IDs
     */
    suspend fun getDistinctTrassenIds(): List<String> {
        return zuglisteDao.getDistinctTrassenIds()
    }
    
    /**
     * Get distinct Betriebstage
     */
    suspend fun getDistinctBetriebstage(): List<String> {
        return zuglisteDao.getDistinctBetriebstage()
    }
    
    /**
     * Import zugliste from CSV data
     * Replaces all existing data
     */
    suspend fun importFromCsv(zuglist: List<ZuglisteEntity>): Result<Int> {
        return try {
            // Delete existing data
            deleteAllZugliste()
            
            // Insert new data in chunks for better performance
            zuglist.chunked(100).forEach { chunk ->
                insertZugliste(chunk)
            }
            
            val finalCount = getZuglisteCount()
            Timber.i("Successfully imported $finalCount zugliste entries")
            Result.success(finalCount)
        } catch (e: Exception) {
            Timber.e(e, "Failed to import zugliste")
            Result.failure(e)
        }
    }
}
