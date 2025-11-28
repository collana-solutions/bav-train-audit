package ch.collanasolutions.bavtrainaudit.data.local.dao

import androidx.room.*
import ch.collanasolutions.bavtrainaudit.data.local.entities.ZuglisteEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Zugliste
 * Provides methods to interact with the zugliste table
 */
@Dao
interface ZuglisteDao {
    
    /**
     * Insert a single zugliste entry
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(zugliste: ZuglisteEntity)
    
    /**
     * Insert multiple zugliste entries (for batch import)
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(zuglist: List<ZuglisteEntity>)
    
    /**
     * Update an existing zugliste entry
     */
    @Update
    suspend fun update(zugliste: ZuglisteEntity)
    
    /**
     * Delete a zugliste entry
     */
    @Delete
    suspend fun delete(zugliste: ZuglisteEntity)
    
    /**
     * Delete all zugliste entries (for fresh import)
     */
    @Query("DELETE FROM zugliste")
    suspend fun deleteAll()
    
    /**
     * Get all zugliste entries
     * Returns Flow for reactive updates
     */
    @Query("SELECT * FROM zugliste ORDER BY trassen_id, betriebstag")
    fun getAllFlow(): Flow<List<ZuglisteEntity>>
    
    /**
     * Get all zugliste entries as list
     */
    @Query("SELECT * FROM zugliste ORDER BY trassen_id, betriebstag")
    suspend fun getAll(): List<ZuglisteEntity>
    
    /**
     * Get zugliste entry by ID
     */
    @Query("SELECT * FROM zugliste WHERE id = :id")
    suspend fun getById(id: Int): ZuglisteEntity?
    
    /**
     * Get zugliste entries by Trassen-ID
     */
    @Query("SELECT * FROM zugliste WHERE trassen_id = :trassenId ORDER BY betriebstag")
    fun getByTrassenId(trassenId: String): Flow<List<ZuglisteEntity>>
    
    /**
     * Get zugliste entries by Wagon number
     */
    @Query("SELECT * FROM zugliste WHERE wg_nr = :wgNr ORDER BY betriebstag")
    fun getByWagonNr(wgNr: String): Flow<List<ZuglisteEntity>>
    
    /**
     * Get zugliste entries by Betriebstag (operating day)
     */
    @Query("SELECT * FROM zugliste WHERE betriebstag = :betriebstag ORDER BY trassen_id")
    fun getByBetriebstag(betriebstag: String): Flow<List<ZuglisteEntity>>
    
    /**
     * Search zugliste by trassen_id or wagon number
     */
    @Query("""
        SELECT * FROM zugliste 
        WHERE trassen_id LIKE '%' || :query || '%'
        OR wg_nr LIKE '%' || :query || '%'
        ORDER BY trassen_id, betriebstag
    """)
    fun searchByTrassenIdOrWagonNr(query: String): Flow<List<ZuglisteEntity>>
    
    /**
     * Get count of all zugliste entries
     */
    @Query("SELECT COUNT(*) FROM zugliste")
    suspend fun getCount(): Int
    
    /**
     * Get distinct Trassen-IDs for filtering
     */
    @Query("SELECT DISTINCT trassen_id FROM zugliste ORDER BY trassen_id")
    suspend fun getDistinctTrassenIds(): List<String>
    
    /**
     * Get distinct Betriebstag values for filtering
     */
    @Query("SELECT DISTINCT betriebstag FROM zugliste ORDER BY betriebstag")
    suspend fun getDistinctBetriebstage(): List<String>
}
