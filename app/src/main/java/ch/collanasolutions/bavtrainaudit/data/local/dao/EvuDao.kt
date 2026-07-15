// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.local.dao

import androidx.room.*
import ch.collanasolutions.bavtrainaudit.data.local.entities.EvuEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for EVU (Railway Operating Company) operations
 */
@Dao
interface EvuDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(evu: EvuEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(evus: List<EvuEntity>)
    
    @Update
    suspend fun update(evu: EvuEntity)
    
    @Delete
    suspend fun delete(evu: EvuEntity)
    
    @Query("DELETE FROM evu")
    suspend fun deleteAll()
    
    @Query("SELECT * FROM evu ORDER BY name_unternehmen ASC")
    fun getAllFlow(): Flow<List<EvuEntity>>
    
    @Query("SELECT * FROM evu ORDER BY name_unternehmen ASC")
    suspend fun getAll(): List<EvuEntity>
    
    @Query("SELECT * FROM evu WHERE id_unternehmen = :id")
    suspend fun getById(id: Int): EvuEntity?
    
    @Query("SELECT * FROM evu WHERE abkurzung_unternehmen = :abbreviation")
    fun getByAbbreviation(abbreviation: String): Flow<List<EvuEntity>>

    @Query("""
        SELECT * FROM evu 
        WHERE name_unternehmen LIKE '%' || :query || '%'
        OR abkurzung_unternehmen LIKE '%' || :query || '%'
        ORDER BY name_unternehmen ASC
    """)
    fun searchByName(query: String): Flow<List<EvuEntity>>
    
    @Query("SELECT COUNT(*) FROM evu")
    suspend fun getCount(): Int
}
