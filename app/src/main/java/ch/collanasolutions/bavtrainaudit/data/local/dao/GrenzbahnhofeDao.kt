package ch.collanasolutions.bavtrainaudit.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ch.collanasolutions.bavtrainaudit.data.local.entities.GrenzbahnhofeEntity

/**
 * Data Access Object for Grenzbahnhofe operations
 */
@Dao
interface GrenzbahnhofeDao {
    
    /**
     * Insert a single grenzbahnhof entry
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(grenzbahnhof: GrenzbahnhofeEntity): Long
    
    /**
     * Insert multiple grenzbahnhofe entries
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(grenzbahnhofe: List<GrenzbahnhofeEntity>)
    
    /**
     * Delete all grenzbahnhofe entries
     */
    @Query("DELETE FROM grenzbahnhofe")
    suspend fun deleteAll()
    
    /**
     * Get all grenzbahnhofe entries
     */
    @Query("SELECT * FROM grenzbahnhofe ORDER BY gbf_name ASC")
    suspend fun getAll(): List<GrenzbahnhofeEntity>
    
    /**
     * Get grenzbahnhof by name
     */
    @Query("SELECT * FROM grenzbahnhofe WHERE gbf_name = :name LIMIT 1")
    suspend fun getByName(name: String): GrenzbahnhofeEntity?
    
    /**
     * Search grenzbahnhofe by name pattern
     */
    @Query("SELECT * FROM grenzbahnhofe WHERE gbf_name LIKE '%' || :query || '%' ORDER BY gbf_name ASC")
    suspend fun searchByName(query: String): List<GrenzbahnhofeEntity>
    
    /**
     * Get count of grenzbahnhofe entries
     */
    @Query("SELECT COUNT(*) FROM grenzbahnhofe")
    suspend fun getCount(): Int
}
