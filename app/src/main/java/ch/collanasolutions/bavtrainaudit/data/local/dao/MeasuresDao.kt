// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.local.dao

import androidx.room.*
import ch.collanasolutions.bavtrainaudit.data.local.entities.MeasuresEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Measures operations
 */
@Dao
interface MeasuresDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(measure: MeasuresEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(measures: List<MeasuresEntity>)
    
    @Update
    suspend fun update(measure: MeasuresEntity)
    
    @Delete
    suspend fun delete(measure: MeasuresEntity)
    
    @Query("DELETE FROM measures")
    suspend fun deleteAll()
    
    @Query("SELECT * FROM measures ORDER BY id_massnahme_zug ASC")
    fun getAllFlow(): Flow<List<MeasuresEntity>>
    
    @Query("SELECT * FROM measures ORDER BY id_massnahme_zug ASC")
    suspend fun getAll(): List<MeasuresEntity>
    
    @Query("SELECT * FROM measures WHERE id_massnahme_zug = :id")
    suspend fun getById(id: Int): MeasuresEntity?
    
    @Query("SELECT COUNT(*) FROM measures")
    suspend fun getCount(): Int
}
