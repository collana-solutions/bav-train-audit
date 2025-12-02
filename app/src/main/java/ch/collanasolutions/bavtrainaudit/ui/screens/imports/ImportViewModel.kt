package ch.collanasolutions.bavtrainaudit.ui.screens.imports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ch.collanasolutions.bavtrainaudit.data.csv.AuditorCsvParser
import ch.collanasolutions.bavtrainaudit.data.csv.BahnhofeCsvParser
import ch.collanasolutions.bavtrainaudit.data.csv.ErrorKatalogueCsvParser
import ch.collanasolutions.bavtrainaudit.data.csv.GrenzbahnhofeCsvParser
import ch.collanasolutions.bavtrainaudit.data.csv.ZuglisteCsvParser
import ch.collanasolutions.bavtrainaudit.data.repository.AuditorRepository
import ch.collanasolutions.bavtrainaudit.data.repository.BahnhofeRepository
import ch.collanasolutions.bavtrainaudit.data.repository.ErrorKatalogueRepository
import ch.collanasolutions.bavtrainaudit.data.repository.GrenzbahnhofeRepository
import ch.collanasolutions.bavtrainaudit.data.repository.ZuglisteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import java.io.File

/**
 * ViewModel for CSV import functionality
 */
class ImportViewModel(
    private val errorKatalogueRepository: ErrorKatalogueRepository,
    private val zuglisteRepository: ZuglisteRepository,
    private val bahnhofeRepository: BahnhofeRepository,
    private val auditorRepository: AuditorRepository,
    private val grenzbahnhofeRepository: GrenzbahnhofeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ImportUiState>(ImportUiState.Idle)
    val uiState: StateFlow<ImportUiState> = _uiState.asStateFlow()

    private val errorKatalogueCsvParser = ErrorKatalogueCsvParser()
    private val zuglisteCsvParser = ZuglisteCsvParser()
    private val bahnhofeCsvParser = BahnhofeCsvParser()
    private val auditorCsvParser = AuditorCsvParser()
    private val grenzbahnhofeCsvParser = GrenzbahnhofeCsvParser()

    /**
     * Import ErrorKatalogue from CSV file
     */
    fun importErrorKatalogue(file: File) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _uiState.value = ImportUiState.Loading(
                    message = "Parsing CSV file...",
                    progress = 0.2f
                )

                // Parse CSV file
                val parseResult = errorKatalogueCsvParser.parseFile(file)

                parseResult.onSuccess { errors ->
                    if (errors.isEmpty()) {
                        _uiState.value = ImportUiState.Error("No data found in CSV file")
                        return@launch
                    }

                    _uiState.value = ImportUiState.Loading(
                        message = "Importing ${errors.size} error codes...",
                        progress = 0.5f
                    )

                    // Import to database
                    val importResult = errorKatalogueRepository.importFromCsv(errors)

                    importResult.onSuccess { count ->
                        _uiState.value = ImportUiState.Success(
                            message = "Successfully imported $count error codes",
                            itemCount = count
                        )
                        Timber.i("Successfully imported $count error codes")
                    }.onFailure { exception ->
                        _uiState.value = ImportUiState.Error(
                            exception.message ?: "Failed to import to database"
                        )
                        Timber.e(exception, "Failed to import to database")
                    }
                }.onFailure { exception ->
                    _uiState.value = ImportUiState.Error(
                        exception.message ?: "Failed to parse CSV file"
                    )
                    Timber.e(exception, "Failed to parse CSV file")
                }
            } catch (e: Exception) {
                _uiState.value = ImportUiState.Error(
                    e.message ?: "Unexpected error during import"
                )
                Timber.e(e, "Unexpected error during import")
            }
        }
    }
    
    /**
     * Import Zugliste from CSV file
     */
    fun importZugliste(file: File) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _uiState.value = ImportUiState.Loading(
                    message = "Parsing CSV file...",
                    progress = 0.2f
                )

                // Parse CSV file
                val parseResult = zuglisteCsvParser.parseFile(file)

                parseResult.onSuccess { zuglist ->
                    if (zuglist.isEmpty()) {
                        _uiState.value = ImportUiState.Error("No data found in CSV file")
                        return@launch
                    }

                    _uiState.value = ImportUiState.Loading(
                        message = "Importing ${zuglist.size} train list entries...",
                        progress = 0.5f
                    )

                    // Import to database
                    val importResult = zuglisteRepository.importFromCsv(zuglist)

                    importResult.onSuccess { count ->
                        _uiState.value = ImportUiState.Success(
                            message = "Successfully imported $count train list entries",
                            itemCount = count
                        )
                        Timber.i("Successfully imported $count train list entries")
                    }.onFailure { exception ->
                        _uiState.value = ImportUiState.Error(
                            exception.message ?: "Failed to import to database"
                        )
                        Timber.e(exception, "Failed to import to database")
                    }
                }.onFailure { exception ->
                    _uiState.value = ImportUiState.Error(
                        exception.message ?: "Failed to parse CSV file"
                    )
                    Timber.e(exception, "Failed to parse CSV file")
                }
            } catch (e: Exception) {
                _uiState.value = ImportUiState.Error(
                    e.message ?: "Unexpected error during import"
                )
                Timber.e(e, "Unexpected error during import")
            }
        }
    }
    
    /**
     * Import Bahnhofe from CSV file
     */
    fun importBahnhofe(file: File) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _uiState.value = ImportUiState.Loading(
                    message = "Parsing CSV file...",
                    progress = 0.2f
                )

                val parseResult = bahnhofeCsvParser.parseFile(file)

                parseResult.onSuccess { bahnhofe ->
                    if (bahnhofe.isEmpty()) {
                        _uiState.value = ImportUiState.Error("No data found in CSV file")
                        return@launch
                    }

                    _uiState.value = ImportUiState.Loading(
                        message = "Importing ${bahnhofe.size} station entries...",
                        progress = 0.5f
                    )

                    val importResult = bahnhofeRepository.importFromCsv(bahnhofe)

                    importResult.onSuccess { count ->
                        _uiState.value = ImportUiState.Success(
                            message = "Successfully imported $count station entries",
                            itemCount = count
                        )
                        Timber.i("Successfully imported $count station entries")
                    }.onFailure { exception ->
                        _uiState.value = ImportUiState.Error(
                            exception.message ?: "Failed to import to database"
                        )
                        Timber.e(exception, "Failed to import to database")
                    }
                }.onFailure { exception ->
                    _uiState.value = ImportUiState.Error(
                        exception.message ?: "Failed to parse CSV file"
                    )
                    Timber.e(exception, "Failed to parse CSV file")
                }
            } catch (e: Exception) {
                _uiState.value = ImportUiState.Error(
                    e.message ?: "Unexpected error during import"
                )
                Timber.e(e, "Unexpected error during import")
            }
        }
    }
    
    /**
     * Import Auditor from CSV file
     */
    fun importAuditor(file: File) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _uiState.value = ImportUiState.Loading(
                    message = "Parsing CSV file...",
                    progress = 0.2f
                )

                val parseResult = auditorCsvParser.parseFile(file)

                parseResult.onSuccess { auditors ->
                    if (auditors.isEmpty()) {
                        _uiState.value = ImportUiState.Error("No data found in CSV file")
                        return@launch
                    }

                    _uiState.value = ImportUiState.Loading(
                        message = "Importing ${auditors.size} auditor entries...",
                        progress = 0.5f
                    )

                    val importResult = auditorRepository.importFromCsv(auditors)

                    importResult.onSuccess { count ->
                        _uiState.value = ImportUiState.Success(
                            message = "Successfully imported $count auditor entries",
                            itemCount = count
                        )
                        Timber.i("Successfully imported $count auditor entries")
                    }.onFailure { exception ->
                        _uiState.value = ImportUiState.Error(
                            exception.message ?: "Failed to import to database"
                        )
                        Timber.e(exception, "Failed to import to database")
                    }
                }.onFailure { exception ->
                    _uiState.value = ImportUiState.Error(
                        exception.message ?: "Failed to parse CSV file"
                    )
                    Timber.e(exception, "Failed to parse CSV file")
                }
            } catch (e: Exception) {
                _uiState.value = ImportUiState.Error(
                    e.message ?: "Unexpected error during import"
                )
                Timber.e(e, "Unexpected error during import")
            }
        }
    }
    
    /**
     * Import Grenzbahnhofe from CSV file
     */
    fun importGrenzbahnhofe(file: File) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _uiState.value = ImportUiState.Loading(
                    message = "Parsing CSV file...",
                    progress = 0.2f
                )

                val parseResult = grenzbahnhofeCsvParser.parseFile(file)

                parseResult.onSuccess { grenzbahnhofe ->
                    if (grenzbahnhofe.isEmpty()) {
                        _uiState.value = ImportUiState.Error("No data found in CSV file")
                        return@launch
                    }

                    _uiState.value = ImportUiState.Loading(
                        message = "Importing ${grenzbahnhofe.size} grenzbahnhofe entries...",
                        progress = 0.5f
                    )

                    val importResult = grenzbahnhofeRepository.importFromCsv(grenzbahnhofe)

                    importResult.onSuccess { count ->
                        _uiState.value = ImportUiState.Success(
                            message = "Successfully imported $count grenzbahnhofe entries",
                            itemCount = count
                        )
                        Timber.i("Successfully imported $count grenzbahnhofe entries")
                    }.onFailure { exception ->
                        _uiState.value = ImportUiState.Error(
                            exception.message ?: "Failed to import to database"
                        )
                        Timber.e(exception, "Failed to import to database")
                    }
                }.onFailure { exception ->
                    _uiState.value = ImportUiState.Error(
                        exception.message ?: "Failed to parse CSV file"
                    )
                    Timber.e(exception, "Failed to parse CSV file")
                }
            } catch (e: Exception) {
                _uiState.value = ImportUiState.Error(
                    e.message ?: "Unexpected error during import"
                )
                Timber.e(e, "Unexpected error during import")
            }
        }
    }
    
    /**
     * Get current error count from database
     */
    fun getCurrentErrorCount() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val count = errorKatalogueRepository.getErrorCount()
                _uiState.value = ImportUiState.DatabaseInfo(count)
            } catch (e: Exception) {
                Timber.e(e, "Failed to get error count")
            }
        }
    }

    /**
     * Reset UI state to idle
     */
    fun resetState() {
        _uiState.value = ImportUiState.Idle
    }

    /**
     * Clear all error catalogue data
     */
    fun clearAllData() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _uiState.value = ImportUiState.Loading(
                    message = "Clearing database...",
                    progress = 0.5f
                )

                errorKatalogueRepository.deleteAllErrors()

                _uiState.value = ImportUiState.Success(
                    message = "Database cleared successfully",
                    itemCount = 0
                )
            } catch (e: Exception) {
                _uiState.value = ImportUiState.Error(
                    e.message ?: "Failed to clear database"
                )
                Timber.e(e, "Failed to clear database")
            }
        }
    }
}

/**
 * UI State for import screen
 */
sealed class ImportUiState {
    object Idle : ImportUiState()

    data class Loading(
        val message: String,
        val progress: Float // 0.0 to 1.0
    ) : ImportUiState()

    data class Success(
        val message: String,
        val itemCount: Int
    ) : ImportUiState()

    data class Error(
        val message: String
    ) : ImportUiState()

    data class DatabaseInfo(
        val errorCount: Int
    ) : ImportUiState()
}
