// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.local.dao

import androidx.room.*
import ch.collanasolutions.bavtrainaudit.data.local.entities.TrainStationEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Train Stations
 */
@Dao
interface TrainStationDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(trainStation: TrainStationEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(trainStations: List<TrainStationEntity>)
    
    @Update
    suspend fun update(trainStation: TrainStationEntity)
    
    @Delete
    suspend fun delete(trainStation: TrainStationEntity)
    
    @Query("DELETE FROM train_station")
    suspend fun deleteAll()
    
    @Query("SELECT * FROM train_station ORDER BY bhf_bahnhofname")
    fun getAllFlow(): Flow<List<TrainStationEntity>>
    
    @Query("SELECT * FROM train_station ORDER BY bhf_bahnhofname")
    suspend fun getAll(): List<TrainStationEntity>
    
    @Query("SELECT * FROM train_station WHERE id = :id")
    suspend fun getById(id: Int): TrainStationEntity?
    
    @Query("SELECT * FROM train_station WHERE bhf_code = :bhfCode")
    suspend fun getByCode(bhfCode: String): TrainStationEntity?
    
    @Query("SELECT * FROM train_station WHERE bhf_landcode = :landcode ORDER BY bhf_bahnhofname")
    fun getByLandcode(landcode: String): Flow<List<TrainStationEntity>>
    
    @Query("""
        SELECT * FROM train_station 
        WHERE bhf_bahnhofname LIKE '%' || :query || '%'
        OR bhf_abkuerzung LIKE '%' || :query || '%'
        OR bhf_landname LIKE '%' || :query || '%'
        ORDER BY bhf_bahnhofname
    """)
    fun searchByName(query: String): Flow<List<TrainStationEntity>>
    
    @Query("SELECT COUNT(*) FROM train_station")
    suspend fun getCount(): Int
    
    @Query("SELECT DISTINCT bhf_landname FROM train_station ORDER BY bhf_landname")
    suspend fun getDistinctCountries(): List<String>
}
