// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.local.dao

import androidx.room.*
import ch.collanasolutions.bavtrainaudit.data.local.entities.TrainlistEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Trainlist
 * Provides methods to interact with the trainlist table
 */
@Dao
interface TrainlistDao {
    
    /**
     * Insert a single trainlist entry
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(trainlist: TrainlistEntity)
    
    /**
     * Insert multiple trainlist entries (for batch import)
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(trainlist: List<TrainlistEntity>)
    
    /**
     * Update an existing trainlist entry
     */
    @Update
    suspend fun update(trainlist: TrainlistEntity)
    
    /**
     * Delete a trainlist entry
     */
    @Delete
    suspend fun delete(trainlist: TrainlistEntity)

    /**
     * Delete all trainlist entries by trainId
     */
    @Query("DELETE FROM trainlist WHERE train_id = :trainId")
    suspend fun deleteByTrainId(trainId: String)

    /**
     * Delete all trainlist entries (for fresh import)
     */
    @Query("DELETE FROM trainlist")
    suspend fun deleteAll()
    
    /**
     * Get all trainlist entries
     * Returns Flow for reactive updates
     */
    @Query("SELECT * FROM trainlist ORDER BY trassen_id, betriebstag")
    fun getAllFlow(): Flow<List<TrainlistEntity>>
    
    /**
     * Get all trainlist entries as list
     */
    @Query("SELECT * FROM trainlist ORDER BY trassen_id, betriebstag")
    suspend fun getAll(): List<TrainlistEntity>
    
    /**
     * Get trainlist entry by ID
     */
    @Query("SELECT * FROM trainlist WHERE id = :id")
    suspend fun getById(id: Int): TrainlistEntity?
    
    /**
     * Get trainlist entries by Train ID (unique per import)
     */
    @Query("SELECT * FROM trainlist WHERE train_id = :trainId")
    fun getByTrainId(trainId: String): Flow<List<TrainlistEntity>>
    
    /**
     * Get trainlist entries by Trassen-ID
     */
    @Query("SELECT * FROM trainlist WHERE trassen_id = :trassenId ORDER BY betriebstag")
    fun getByTrassenId(trassenId: String): Flow<List<TrainlistEntity>>
    
    /**
     * Get trainlist entries by Wagon number
     */
    @Query("SELECT * FROM trainlist WHERE wg_nr = :wgNr ORDER BY betriebstag")
    fun getByWagonNr(wgNr: String): Flow<List<TrainlistEntity>>
    
    /**
     * Get trainlist entries by Betriebstag (operating day)
     */
    @Query("SELECT * FROM trainlist WHERE betriebstag = :betriebstag ORDER BY trassen_id")
    fun getByBetriebstag(betriebstag: String): Flow<List<TrainlistEntity>>
    
    /**
     * Search trainlist by trassen_id or wagon number
     */
    @Query("""
        SELECT * FROM trainlist 
        WHERE trassen_id LIKE '%' || :query || '%'
        OR wg_nr LIKE '%' || :query || '%'
        ORDER BY trassen_id, betriebstag
    """)
    fun searchByTrassenIdOrWagonNr(query: String): Flow<List<TrainlistEntity>>
    
    /**
     * Get count of all trainlist entries
     */
    @Query("SELECT COUNT(*) FROM trainlist")
    suspend fun getCount(): Int
    
    /**
     * Get distinct Trassen-IDs for filtering
     */
    @Query("SELECT DISTINCT trassen_id FROM trainlist ORDER BY trassen_id")
    suspend fun getDistinctTrassenIds(): List<String>
    
    /**
     * Get distinct Betriebstag values for filtering
     */
    @Query("SELECT DISTINCT betriebstag FROM trainlist ORDER BY betriebstag")
    suspend fun getDistinctBetriebstage(): List<String>

    /**
     * Get all distinct import_date values (for cleanup filtering in Kotlin)
     */
    @Query("SELECT DISTINCT import_date FROM trainlist WHERE import_date IS NOT NULL")
    suspend fun getDistinctImportDates(): List<String>

    /**
     * Delete all trainlist entries with a specific import_date
     */
    @Query("DELETE FROM trainlist WHERE import_date = :importDate")
    suspend fun deleteByImportDate(importDate: String)
}
