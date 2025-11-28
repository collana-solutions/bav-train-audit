package ch.collanasolutions.bavtrainaudit.data.local.dao

import androidx.room.*
import ch.collanasolutions.bavtrainaudit.data.local.entities.BahnhofeEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Bahnhofe (Train Stations)
 */
@Dao
interface BahnhofeDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bahnhof: BahnhofeEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(bahnhofe: List<BahnhofeEntity>)
    
    @Update
    suspend fun update(bahnhof: BahnhofeEntity)
    
    @Delete
    suspend fun delete(bahnhof: BahnhofeEntity)
    
    @Query("DELETE FROM bahnhofe")
    suspend fun deleteAll()
    
    @Query("SELECT * FROM bahnhofe ORDER BY bhf_bahnhofname")
    fun getAllFlow(): Flow<List<BahnhofeEntity>>
    
    @Query("SELECT * FROM bahnhofe ORDER BY bhf_bahnhofname")
    suspend fun getAll(): List<BahnhofeEntity>
    
    @Query("SELECT * FROM bahnhofe WHERE id = :id")
    suspend fun getById(id: Int): BahnhofeEntity?
    
    @Query("SELECT * FROM bahnhofe WHERE bhf_code = :bhfCode")
    suspend fun getByCode(bhfCode: String): BahnhofeEntity?
    
    @Query("SELECT * FROM bahnhofe WHERE bhf_landcode = :landcode ORDER BY bhf_bahnhofname")
    fun getByLandcode(landcode: String): Flow<List<BahnhofeEntity>>
    
    @Query("""
        SELECT * FROM bahnhofe 
        WHERE bhf_bahnhofname LIKE '%' || :query || '%'
        OR bhf_abkuerzung LIKE '%' || :query || '%'
        OR bhf_landname LIKE '%' || :query || '%'
        ORDER BY bhf_bahnhofname
    """)
    fun searchByName(query: String): Flow<List<BahnhofeEntity>>
    
    @Query("SELECT COUNT(*) FROM bahnhofe")
    suspend fun getCount(): Int
    
    @Query("SELECT DISTINCT bhf_landname FROM bahnhofe ORDER BY bhf_landname")
    suspend fun getDistinctCountries(): List<String>
}
