package ch.collanasolutions.bavtrainaudit.data.repository

import ch.collanasolutions.bavtrainaudit.data.local.dao.ErrorKatalogueDao
import ch.collanasolutions.bavtrainaudit.data.local.entities.ErrorKatalogueEntity
import kotlinx.coroutines.flow.Flow
import timber.log.Timber

/**
 * Repository for ErrorKatalogue data operations
 * Provides a clean API for accessing error catalogue data
 */
class ErrorKatalogueRepository(
    private val errorKatalogueDao: ErrorKatalogueDao
) {
    
    /**
     * Get all error catalogue entries as Flow
     */
    fun getAllErrors(): Flow<List<ErrorKatalogueEntity>> {
        return errorKatalogueDao.getAllFlow()
    }
    
    /**
     * Get error by ID
     */
    suspend fun getErrorById(id: Int): ErrorKatalogueEntity? {
        return errorKatalogueDao.getById(id)
    }
    
    /**
     * Get error by code
     */
    suspend fun getErrorByCode(code: String): ErrorKatalogueEntity? {
        return errorKatalogueDao.getByCode(code)
    }
    
    /**
     * Search errors by query string
     */
    fun searchErrors(query: String): Flow<List<ErrorKatalogueEntity>> {
        return if (query.isBlank()) {
            errorKatalogueDao.getAllFlow()
        } else {
            errorKatalogueDao.searchByCodeOrDescription(query)
        }
    }
    
    /**
     * Search errors with language support
     */
    fun searchErrors(query: String, language: String): Flow<List<ErrorKatalogueEntity>> {
        return if (query.isBlank()) {
            errorKatalogueDao.getAllFlow()
        } else {
            errorKatalogueDao.searchByCodeOrDescriptionWithLanguage(query, language)
        }
    }
    
    /**
     * Get errors by class
     */
    fun getErrorsByKlasse(klasse: Int): Flow<List<ErrorKatalogueEntity>> {
        return errorKatalogueDao.getByKlasse(klasse)
    }
    
    /**
     * Get errors by chapter
     */
    fun getErrorsByChapter(kapitelId: Int): Flow<List<ErrorKatalogueEntity>> {
        return errorKatalogueDao.getByKapitelId(kapitelId)
    }
    
    /**
     * Get errors by department
     */
    fun getErrorsByDepartment(abteilungId: Int): Flow<List<ErrorKatalogueEntity>> {
        return errorKatalogueDao.getByAbteilungId(abteilungId)
    }
    
    /**
     * Get errors by L1 measure type
     */
    fun getErrorsByMeasureType(massnahmeArt: String): Flow<List<ErrorKatalogueEntity>> {
        return errorKatalogueDao.getByL1MassnahmeArt(massnahmeArt)
    }
    
    /**
     * Insert a single error
     */
    suspend fun insertError(error: ErrorKatalogueEntity) {
        errorKatalogueDao.insert(error)
        Timber.d("Inserted error with code: ${error.code}")
    }
    
    /**
     * Insert multiple errors (batch import)
     */
    suspend fun insertErrors(errors: List<ErrorKatalogueEntity>) {
        errorKatalogueDao.insertAll(errors)
        Timber.d("Inserted ${errors.size} errors")
    }
    
    /**
     * Update an error
     */
    suspend fun updateError(error: ErrorKatalogueEntity) {
        errorKatalogueDao.update(error)
        Timber.d("Updated error with code: ${error.code}")
    }
    
    /**
     * Delete an error
     */
    suspend fun deleteError(error: ErrorKatalogueEntity) {
        errorKatalogueDao.delete(error)
        Timber.d("Deleted error with code: ${error.code}")
    }
    
    /**
     * Delete all errors (for fresh import)
     */
    suspend fun deleteAllErrors() {
        errorKatalogueDao.deleteAll()
        Timber.d("Deleted all errors from database")
    }
    
    /**
     * Get total count of errors
     */
    suspend fun getErrorCount(): Int {
        return errorKatalogueDao.getCount()
    }
    
    /**
     * Import errors from CSV data
     * Replaces all existing data
     */
    suspend fun importFromCsv(errors: List<ErrorKatalogueEntity>): Result<Int> {
        return try {
            // Delete existing data
            deleteAllErrors()
            
            // Insert new data in chunks for better performance
            errors.chunked(100).forEach { chunk ->
                insertErrors(chunk)
            }
            
            val finalCount = getErrorCount()
            Timber.i("Successfully imported $finalCount error catalogue entries")
            Result.success(finalCount)
        } catch (e: Exception) {
            Timber.e(e, "Failed to import error catalogue")
            Result.failure(e)
        }
    }
}
