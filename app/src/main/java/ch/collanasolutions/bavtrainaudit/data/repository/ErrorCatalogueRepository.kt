// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.repository

import ch.collanasolutions.bavtrainaudit.data.local.dao.ErrorCatalogueDao
import ch.collanasolutions.bavtrainaudit.data.local.entities.ErrorCatalogueEntity
import kotlinx.coroutines.flow.Flow
import timber.log.Timber

/**
 * Repository for ErrorCatalogue data operations
 * Provides a clean API for accessing error catalogue data
 */
class ErrorCatalogueRepository(
    private val errorCatalogueDao: ErrorCatalogueDao
) {
    
    /**
     * Get all error catalogue entries as Flow
     */
    fun getAllErrors(): Flow<List<ErrorCatalogueEntity>> {
        return errorCatalogueDao.getAllFlow()
    }
    
    /**
     * Get error by ID
     */
    suspend fun getErrorById(id: Int): ErrorCatalogueEntity? {
        return errorCatalogueDao.getById(id)
    }
    
    /**
     * Get error by code
     */
    suspend fun getErrorByCode(code: String): ErrorCatalogueEntity? {
        return errorCatalogueDao.getByCode(code)
    }
    
    /**
     * Search errors by query string
     */
    fun searchErrors(query: String): Flow<List<ErrorCatalogueEntity>> {
        return if (query.isBlank()) {
            errorCatalogueDao.getAllFlow()
        } else {
            errorCatalogueDao.searchByCodeOrDescription(query)
        }
    }
    
    /**
     * Search errors with language support
     */
    fun searchErrors(query: String, language: String): Flow<List<ErrorCatalogueEntity>> {
        return if (query.isBlank()) {
            errorCatalogueDao.getAllFlow()
        } else {
            errorCatalogueDao.searchByCodeOrDescriptionWithLanguage(query, language)
        }
    }
    
    /**
     * Get errors by class
     */
    fun getErrorsByKlasse(klasse: Int): Flow<List<ErrorCatalogueEntity>> {
        return errorCatalogueDao.getByKlasse(klasse)
    }
    
    /**
     * Get errors by chapter
     */
    fun getErrorsByChapter(kapitelId: Int): Flow<List<ErrorCatalogueEntity>> {
        return errorCatalogueDao.getByKapitelId(kapitelId)
    }
    
    /**
     * Get errors by department
     */
    fun getErrorsByDepartment(abteilungId: Int): Flow<List<ErrorCatalogueEntity>> {
        return errorCatalogueDao.getByAbteilungId(abteilungId)
    }
    
    /**
     * Get errors by L1 measure type
     */
    fun getErrorsByMeasureType(massnahmeArt: String): Flow<List<ErrorCatalogueEntity>> {
        return errorCatalogueDao.getByL1MassnahmeArt(massnahmeArt)
    }
    
    /**
     * Insert a single error
     */
    suspend fun insertError(error: ErrorCatalogueEntity) {
        errorCatalogueDao.insert(error)
        Timber.d("Inserted error with code: ${error.code}")
    }
    
    /**
     * Insert multiple errors (batch import)
     */
    suspend fun insertErrors(errors: List<ErrorCatalogueEntity>) {
        errorCatalogueDao.insertAll(errors)
        Timber.d("Inserted ${errors.size} errors")
    }
    
    /**
     * Update an error
     */
    suspend fun updateError(error: ErrorCatalogueEntity) {
        errorCatalogueDao.update(error)
        Timber.d("Updated error with code: ${error.code}")
    }
    
    /**
     * Delete an error
     */
    suspend fun deleteError(error: ErrorCatalogueEntity) {
        errorCatalogueDao.delete(error)
        Timber.d("Deleted error with code: ${error.code}")
    }
    
    /**
     * Delete all errors (for fresh import)
     */
    suspend fun deleteAllErrors() {
        errorCatalogueDao.deleteAll()
        Timber.d("Deleted all errors from database")
    }
    
    /**
     * Get total count of errors
     */
    suspend fun getErrorCount(): Int {
        return errorCatalogueDao.getCount()
    }
    
    /**
     * Import errors from CSV data
     * Replaces all existing data
     */
    suspend fun importFromCsv(errors: List<ErrorCatalogueEntity>): Result<Int> {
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
