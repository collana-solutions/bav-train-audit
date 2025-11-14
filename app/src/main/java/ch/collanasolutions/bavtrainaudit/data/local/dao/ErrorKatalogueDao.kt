package ch.collanasolutions.bavtrainaudit.data.local.dao

import androidx.room.*
import ch.collanasolutions.bavtrainaudit.data.local.entities.ErrorKatalogueEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data class for chapter information
 */
data class Chapter(
    val kapitel_id: Int,
    val kapitel_de: String,
    val kapitel_fr: String?,
    val kapitel_it: String?,
    val kapitel_en: String?
)

/**
 * Data class for department information
 */
data class Department(
    val abteilung_id: Int,
    val abteilung_de: String,
    val abteilung_fr: String?,
    val abteilung_it: String?,
    val abteilung_en: String?
)

/**
 * Data Access Object for ErrorKatalogue
 * Provides methods to interact with the error_katalogue table
 */
@Dao
interface ErrorKatalogueDao {
    
    /**
     * Insert a single error catalogue entry
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(error: ErrorKatalogueEntity)
    
    /**
     * Insert multiple error catalogue entries (for batch import)
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(errors: List<ErrorKatalogueEntity>)
    
    /**
     * Update an existing error catalogue entry
     */
    @Update
    suspend fun update(error: ErrorKatalogueEntity)
    
    /**
     * Delete an error catalogue entry
     */
    @Delete
    suspend fun delete(error: ErrorKatalogueEntity)
    
    /**
     * Delete all error catalogue entries (for fresh import)
     */
    @Query("DELETE FROM error_katalogue")
    suspend fun deleteAll()
    
    /**
     * Get all error catalogue entries
     * Returns Flow for reactive updates
     */
    @Query("SELECT * FROM error_katalogue ORDER BY code")
    fun getAllFlow(): Flow<List<ErrorKatalogueEntity>>
    
    /**
     * Get all error catalogue entries as list
     */
    @Query("SELECT * FROM error_katalogue ORDER BY code")
    suspend fun getAll(): List<ErrorKatalogueEntity>
    
    /**
     * Get error catalogue entry by ID
     */
    @Query("SELECT * FROM error_katalogue WHERE id = :id")
    suspend fun getById(id: Int): ErrorKatalogueEntity?
    
    /**
     * Get error catalogue entry by code (e.g., "1.1.1.0")
     */
    @Query("SELECT * FROM error_katalogue WHERE code = :code")
    suspend fun getByCode(code: String): ErrorKatalogueEntity?
    
    /**
     * Search error catalogue by code or description
     * Searches in German fields for now, can be extended for multilingual search
     */
    @Query("""
        SELECT * FROM error_katalogue 
        WHERE code LIKE '%' || :query || '%'
        OR l1_mangel_de LIKE '%' || :query || '%'
        OR titel_de LIKE '%' || :query || '%'
        OR kapitel_de LIKE '%' || :query || '%'
        ORDER BY code
    """)
    fun searchByCodeOrDescription(query: String): Flow<List<ErrorKatalogueEntity>>
    
    /**
     * Search error catalogue by code or description with language parameter
     */
    @Query("""
        SELECT * FROM error_katalogue 
        WHERE code LIKE '%' || :query || '%'
        OR (CASE :language
            WHEN 'DE' THEN l1_mangel_de LIKE '%' || :query || '%' OR titel_de LIKE '%' || :query || '%'
            WHEN 'FR' THEN l1_mangel_fr LIKE '%' || :query || '%' OR titel_fr LIKE '%' || :query || '%'
            WHEN 'IT' THEN l1_mangel_it LIKE '%' || :query || '%' OR titel_it LIKE '%' || :query || '%'
            WHEN 'EN' THEN l1_mangel_en LIKE '%' || :query || '%' OR titel_en LIKE '%' || :query || '%'
            ELSE 0
        END)
        ORDER BY code
    """)
    fun searchByCodeOrDescriptionWithLanguage(query: String, language: String): Flow<List<ErrorKatalogueEntity>>
    
    /**
     * Get error catalogue entries by class
     */
    @Query("SELECT * FROM error_katalogue WHERE klasse = :klasse ORDER BY code")
    fun getByKlasse(klasse: Int): Flow<List<ErrorKatalogueEntity>>
    
    /**
     * Get error catalogue entries by chapter ID
     */
    @Query("SELECT * FROM error_katalogue WHERE kapitel_id = :kapitelId ORDER BY code")
    fun getByKapitelId(kapitelId: Int): Flow<List<ErrorKatalogueEntity>>
    
    /**
     * Get error catalogue entries by department ID
     */
    @Query("SELECT * FROM error_katalogue WHERE abteilung_id = :abteilungId ORDER BY code")
    fun getByAbteilungId(abteilungId: Int): Flow<List<ErrorKatalogueEntity>>
    
    /**
     * Get count of all error catalogue entries
     */
    @Query("SELECT COUNT(*) FROM error_katalogue")
    suspend fun getCount(): Int
    
    /**
     * Get distinct chapters for filtering
     */
    @Query("""
        SELECT DISTINCT kapitel_id, kapitel_de, kapitel_fr, kapitel_it, kapitel_en 
        FROM error_katalogue 
        ORDER BY kapitel_id
    """)
    suspend fun getDistinctChapters(): List<Chapter>
    
    /**
     * Get distinct departments for filtering
     */
    @Query("""
        SELECT DISTINCT abteilung_id, abteilung_de, abteilung_fr, abteilung_it, abteilung_en 
        FROM error_katalogue 
        ORDER BY abteilung_id
    """)
    suspend fun getDistinctDepartments(): List<Department>
    
    /**
     * Get errors by L1 measure type (for filtering by action required)
     */
    @Query("SELECT * FROM error_katalogue WHERE l1_massnahme_art = :massnahmeArt ORDER BY code")
    fun getByL1MassnahmeArt(massnahmeArt: String): Flow<List<ErrorKatalogueEntity>>
}
