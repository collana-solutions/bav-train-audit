// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.local.dao

import androidx.room.*
import ch.collanasolutions.bavtrainaudit.data.local.entities.AuditorEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Auditor
 */
@Dao
interface AuditorDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(auditor: AuditorEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(auditors: List<AuditorEntity>)
    
    @Update
    suspend fun update(auditor: AuditorEntity)
    
    @Delete
    suspend fun delete(auditor: AuditorEntity)
    
    @Query("DELETE FROM auditor")
    suspend fun deleteAll()
    
    @Query("SELECT * FROM auditor ORDER BY name_auditor, vorname_auditor")
    fun getAllFlow(): Flow<List<AuditorEntity>>
    
    @Query("SELECT * FROM auditor ORDER BY name_auditor, vorname_auditor")
    suspend fun getAll(): List<AuditorEntity>
    
    @Query("SELECT * FROM auditor WHERE id_auditor = :id")
    suspend fun getById(id: Int): AuditorEntity?
    
    @Query("SELECT * FROM auditor WHERE abkurzung_auditor = :abkurzung")
    suspend fun getByAbkurzung(abkurzung: String): AuditorEntity?
    
    @Query("""
        SELECT * FROM auditor 
        WHERE name_auditor LIKE '%' || :query || '%'
        OR vorname_auditor LIKE '%' || :query || '%'
        OR abkurzung_auditor LIKE '%' || :query || '%'
        ORDER BY name_auditor, vorname_auditor
    """)
    fun searchByName(query: String): Flow<List<AuditorEntity>>
    
    @Query("SELECT COUNT(*) FROM auditor")
    suspend fun getCount(): Int
}
