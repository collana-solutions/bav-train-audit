// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ch.collanasolutions.bavtrainaudit.data.local.entities.TrainBorderStationEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.TrainStationEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Train Border Stations operations
 */
@Dao
interface TrainBorderStationDao {
    
    /**
     * Insert a single train border station entry
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(trainBorderStation: TrainBorderStationEntity): Long
    
    /**
     * Insert multiple train border station entries
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(trainBorderStations: List<TrainBorderStationEntity>)
    
    /**
     * Delete all train border station entries
     */
    @Query("DELETE FROM train_border_station")
    suspend fun deleteAll()
    
    /**
     * Get all train border station entries
     */
    @Query("SELECT * FROM train_border_station ORDER BY gbf_name ASC")
    suspend fun getAll(): List<TrainBorderStationEntity>

    /**
     * Get all train border station entries as Flow
     */

    @Query("SELECT * FROM train_border_station ORDER BY gbf_name ASC")
    fun getAllFlow(): Flow<List<TrainBorderStationEntity>>

    /**
     * Get train border station by name
     */
    @Query("SELECT * FROM train_border_station WHERE gbf_name = :name LIMIT 1")
    suspend fun getByName(name: String): TrainBorderStationEntity?
    
    /**
     * Search train border stations by name pattern
     */
    @Query("SELECT * FROM train_border_station WHERE gbf_name LIKE '%' || :query || '%' ORDER BY gbf_name ASC")
    suspend fun searchByName(query: String): List<TrainBorderStationEntity>
    
    /**
     * Get count of train border station entries
     */
    @Query("SELECT COUNT(*) FROM train_border_station")
    suspend fun getCount(): Int
}
