package ch.collanasolutions.bavtrainaudit.ui.state.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ch.collanasolutions.bavtrainaudit.data.csv.AuditorCsvParser
import ch.collanasolutions.bavtrainaudit.data.csv.EvuCsvParser
import ch.collanasolutions.bavtrainaudit.data.csv.MeasuresCsvParser
import ch.collanasolutions.bavtrainaudit.data.csv.TrainStationCsvParser
import ch.collanasolutions.bavtrainaudit.data.csv.ErrorCatalogueCsvParser
import ch.collanasolutions.bavtrainaudit.data.csv.TrainBorderStationCsvParser
import ch.collanasolutions.bavtrainaudit.data.csv.TrainlistCsvParser
import ch.collanasolutions.bavtrainaudit.data.repository.AuditorRepository
import ch.collanasolutions.bavtrainaudit.data.repository.EvuRepository
import ch.collanasolutions.bavtrainaudit.data.repository.ImportMetadataRepository
import ch.collanasolutions.bavtrainaudit.data.repository.MeasuresRepository
import ch.collanasolutions.bavtrainaudit.data.repository.TrainStationRepository
import ch.collanasolutions.bavtrainaudit.data.repository.ErrorCatalogueRepository
import ch.collanasolutions.bavtrainaudit.data.repository.TrainBorderStationRepository
import ch.collanasolutions.bavtrainaudit.data.repository.TrainlistRepository
import ch.collanasolutions.bavtrainaudit.ui.state.data.ImportUiState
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
    private val errorCatalogueRepository: ErrorCatalogueRepository,
    private val trainlistRepository: TrainlistRepository,
    private val trainStationRepository: TrainStationRepository,
    private val auditorRepository: AuditorRepository,
    private val trainBorderStationRepository: TrainBorderStationRepository,
    private val evuRepository: EvuRepository,
    private val measuresRepository: MeasuresRepository,
    private val importMetadataRepository: ImportMetadataRepository
) : ViewModel() {

    private val _uiStateImport = MutableStateFlow<ImportUiState>(ImportUiState.Idle)
    val uiStateImport: StateFlow<ImportUiState> = _uiStateImport.asStateFlow()
    
    // Expose last import timestamps for each import type
    val lastImportErrorCatalogue = importMetadataRepository.getMetadataByTypeFlow("error_catalogue")
    val lastImportTrainlist = importMetadataRepository.getMetadataByTypeFlow("trainlist")
    val lastImportTrainStation = importMetadataRepository.getMetadataByTypeFlow("train_station")
    val lastImportAuditor = importMetadataRepository.getMetadataByTypeFlow("auditor")
    val lastImportTrainBorderStation = importMetadataRepository.getMetadataByTypeFlow("train_border_station")
    val lastImportEvu = importMetadataRepository.getMetadataByTypeFlow("evu")
    val lastImportMeasures = importMetadataRepository.getMetadataByTypeFlow("measures")

    private val errorCatalogueCsvParser = ErrorCatalogueCsvParser()
    private val trainlistCsvParser = TrainlistCsvParser()
    private val trainStationCsvParser = TrainStationCsvParser()
    private val auditorCsvParser = AuditorCsvParser()
    private val trainBorderStationCsvParser = TrainBorderStationCsvParser()
    private val evuCsvParser = EvuCsvParser()
    private val measuresCsvParser = MeasuresCsvParser()

    /**
     * Import ErrorCatalogue from CSV file
     */
    fun importErrorCatalogue(file: File) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _uiStateImport.value = ImportUiState.Loading(
                    message = "Parsing CSV file...",
                    progress = 0.2f
                )

                // Parse CSV file
                val parseResult = errorCatalogueCsvParser.parseFile(file)

                parseResult.onSuccess { errors ->
                    if (errors.isEmpty()) {
                        _uiStateImport.value = ImportUiState.Error("No data found in CSV file")
                        return@launch
                    }

                    _uiStateImport.value = ImportUiState.Loading(
                        message = "Importing ${errors.size} error codes...",
                        progress = 0.5f
                    )

                    // Import to database
                    val importResult = errorCatalogueRepository.importFromCsv(errors)

                    importResult.onSuccess { count ->
                        // Update import metadata
                        importMetadataRepository.updateImportMetadata("error_catalogue", count)
                        
                        _uiStateImport.value = ImportUiState.Success(
                            message = "Successfully imported $count error codes",
                            itemCount = count
                        )
                        Timber.i("Successfully imported $count error codes")
                    }.onFailure { exception ->
                        _uiStateImport.value = ImportUiState.Error(
                            exception.message ?: "Failed to import to database"
                        )
                        Timber.e(exception, "Failed to import to database")
                    }
                }.onFailure { exception ->
                    _uiStateImport.value = ImportUiState.Error(
                        exception.message ?: "Failed to parse CSV file"
                    )
                    Timber.e(exception, "Failed to parse CSV file")
                }
            } catch (e: Exception) {
                _uiStateImport.value = ImportUiState.Error(
                    e.message ?: "Unexpected error during import"
                )
                Timber.e(e, "Unexpected error during import")
            }
        }
    }
    
    /**
     * Import Trainlist from CSV file
     */
    fun importTrainlist(file: File) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _uiStateImport.value = ImportUiState.Loading(
                    message = "Parsing CSV file...",
                    progress = 0.2f
                )

                // Parse CSV file
                val parseResult = trainlistCsvParser.parseFile(file)

                parseResult.onSuccess { trainlist ->
                    if (trainlist.isEmpty()) {
                        _uiStateImport.value = ImportUiState.Error("No data found in CSV file")
                        return@launch
                    }

                    _uiStateImport.value = ImportUiState.Loading(
                        message = "Importing ${trainlist.size} train list entries...",
                        progress = 0.5f
                    )

                    // Import to database
                    val importResult = trainlistRepository.importFromCsv(trainlist)

                    importResult.onSuccess { count ->
                        // Update import metadata
                        importMetadataRepository.updateImportMetadata("trainlist", count)
                        
                        _uiStateImport.value = ImportUiState.Success(
                            message = "Successfully imported $count train list entries",
                            itemCount = count
                        )
                        Timber.i("Successfully imported $count train list entries")
                    }.onFailure { exception ->
                        _uiStateImport.value = ImportUiState.Error(
                            exception.message ?: "Failed to import to database"
                        )
                        Timber.e(exception, "Failed to import to database")
                    }
                }.onFailure { exception ->
                    _uiStateImport.value = ImportUiState.Error(
                        exception.message ?: "Failed to parse CSV file"
                    )
                    Timber.e(exception, "Failed to parse CSV file")
                }
            } catch (e: Exception) {
                _uiStateImport.value = ImportUiState.Error(
                    e.message ?: "Unexpected error during import"
                )
                Timber.e(e, "Unexpected error during import")
            }
        }
    }
    
    /**
     * Import TrainStation from CSV file
     */
    fun importTrainStation(file: File) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _uiStateImport.value = ImportUiState.Loading(
                    message = "Parsing CSV file...",
                    progress = 0.2f
                )

                val parseResult = trainStationCsvParser.parseFile(file)

                parseResult.onSuccess { trainStations ->
                    if (trainStations.isEmpty()) {
                        _uiStateImport.value = ImportUiState.Error("No data found in CSV file")
                        return@launch
                    }

                    _uiStateImport.value = ImportUiState.Loading(
                        message = "Importing ${trainStations.size} station entries...",
                        progress = 0.5f
                    )

                    val importResult = trainStationRepository.importFromCsv(trainStations)

                    importResult.onSuccess { count ->
                        // Update import metadata
                        importMetadataRepository.updateImportMetadata("train_station", count)
                        
                        _uiStateImport.value = ImportUiState.Success(
                            message = "Successfully imported $count station entries",
                            itemCount = count
                        )
                        Timber.i("Successfully imported $count station entries")
                    }.onFailure { exception ->
                        _uiStateImport.value = ImportUiState.Error(
                            exception.message ?: "Failed to import to database"
                        )
                        Timber.e(exception, "Failed to import to database")
                    }
                }.onFailure { exception ->
                    _uiStateImport.value = ImportUiState.Error(
                        exception.message ?: "Failed to parse CSV file"
                    )
                    Timber.e(exception, "Failed to parse CSV file")
                }
            } catch (e: Exception) {
                _uiStateImport.value = ImportUiState.Error(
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
                _uiStateImport.value = ImportUiState.Loading(
                    message = "Parsing CSV file...",
                    progress = 0.2f
                )

                val parseResult = auditorCsvParser.parseFile(file)

                parseResult.onSuccess { auditors ->
                    if (auditors.isEmpty()) {
                        _uiStateImport.value = ImportUiState.Error("No data found in CSV file")
                        return@launch
                    }

                    _uiStateImport.value = ImportUiState.Loading(
                        message = "Importing ${auditors.size} auditor entries...",
                        progress = 0.5f
                    )

                    val importResult = auditorRepository.importFromCsv(auditors)

                    importResult.onSuccess { count ->
                        // Update import metadata
                        importMetadataRepository.updateImportMetadata("auditor", count)
                        
                        _uiStateImport.value = ImportUiState.Success(
                            message = "Successfully imported $count auditor entries",
                            itemCount = count
                        )
                        Timber.i("Successfully imported $count auditor entries")
                    }.onFailure { exception ->
                        _uiStateImport.value = ImportUiState.Error(
                            exception.message ?: "Failed to import to database"
                        )
                        Timber.e(exception, "Failed to import to database")
                    }
                }.onFailure { exception ->
                    _uiStateImport.value = ImportUiState.Error(
                        exception.message ?: "Failed to parse CSV file"
                    )
                    Timber.e(exception, "Failed to parse CSV file")
                }
            } catch (e: Exception) {
                _uiStateImport.value = ImportUiState.Error(
                    e.message ?: "Unexpected error during import"
                )
                Timber.e(e, "Unexpected error during import")
            }
        }
    }
    
    /**
     * Import Train Border Stations from CSV file
     */
    fun importTrainBorderStation(file: File) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _uiStateImport.value = ImportUiState.Loading(
                    message = "Parsing CSV file...",
                    progress = 0.2f
                )

                val parseResult = trainBorderStationCsvParser.parseFile(file)

                parseResult.onSuccess { trainBorderStations ->
                    if (trainBorderStations.isEmpty()) {
                        _uiStateImport.value = ImportUiState.Error("No data found in CSV file")
                        return@launch
                    }

                    _uiStateImport.value = ImportUiState.Loading(
                        message = "Importing ${trainBorderStations.size} border station entries...",
                        progress = 0.5f
                    )

                    val importResult = trainBorderStationRepository.importFromCsv(trainBorderStations)

                    importResult.onSuccess { count ->
                        // Update import metadata
                        importMetadataRepository.updateImportMetadata("train_border_station", count)
                        
                        _uiStateImport.value = ImportUiState.Success(
                            message = "Successfully imported $count border station entries",
                            itemCount = count
                        )
                        Timber.i("Successfully imported $count border station entries")
                    }.onFailure { exception ->
                        _uiStateImport.value = ImportUiState.Error(
                            exception.message ?: "Failed to import to database"
                        )
                        Timber.e(exception, "Failed to import to database")
                    }
                }.onFailure { exception ->
                    _uiStateImport.value = ImportUiState.Error(
                        exception.message ?: "Failed to parse CSV file"
                    )
                    Timber.e(exception, "Failed to parse CSV file")
                }
            } catch (e: Exception) {
                _uiStateImport.value = ImportUiState.Error(
                    e.message ?: "Unexpected error during import"
                )
                Timber.e(e, "Unexpected error during import")
            }
        }
    }
    
    /**
     * Import EVU (Railway Operating Company) from CSV file
     */
    fun importEvu(file: File) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _uiStateImport.value = ImportUiState.Loading(
                    message = "Parsing CSV file...",
                    progress = 0.2f
                )

                val parseResult = evuCsvParser.parseFile(file)

                parseResult.onSuccess { evus ->
                    if (evus.isEmpty()) {
                        _uiStateImport.value = ImportUiState.Error("No data found in CSV file")
                        return@launch
                    }

                    _uiStateImport.value = ImportUiState.Loading(
                        message = "Importing ${evus.size} EVU entries...",
                        progress = 0.5f
                    )

                    val importResult = evuRepository.importFromCsv(evus)

                    importResult.onSuccess { count ->
                        // Update import metadata
                        importMetadataRepository.updateImportMetadata("evu", count)
                        
                        _uiStateImport.value = ImportUiState.Success(
                            message = "Successfully imported $count EVU entries",
                            itemCount = count
                        )
                        Timber.i("Successfully imported $count EVU entries")
                    }.onFailure { exception ->
                        _uiStateImport.value = ImportUiState.Error(
                            exception.message ?: "Failed to import to database"
                        )
                        Timber.e(exception, "Failed to import to database")
                    }
                }.onFailure { exception ->
                    _uiStateImport.value = ImportUiState.Error(
                        exception.message ?: "Failed to parse CSV file"
                    )
                    Timber.e(exception, "Failed to parse CSV file")
                }
            } catch (e: Exception) {
                _uiStateImport.value = ImportUiState.Error(
                    e.message ?: "Unexpected error during import"
                )
                Timber.e(e, "Unexpected error during import")
            }
        }
    }
    
    /**
     * Import Measures (Massnahmen) from CSV file
     */
    fun importMeasures(file: File) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _uiStateImport.value = ImportUiState.Loading(
                    message = "Parsing CSV file...",
                    progress = 0.2f
                )

                val parseResult = measuresCsvParser.parseFile(file)

                parseResult.onSuccess { measures ->
                    if (measures.isEmpty()) {
                        _uiStateImport.value = ImportUiState.Error("No data found in CSV file")
                        return@launch
                    }

                    _uiStateImport.value = ImportUiState.Loading(
                        message = "Importing ${measures.size} Measures entries...",
                        progress = 0.5f
                    )

                    val importResult = measuresRepository.importFromCsv(measures)

                    importResult.onSuccess { count ->
                        // Update import metadata
                        importMetadataRepository.updateImportMetadata("measures", count)
                        
                        _uiStateImport.value = ImportUiState.Success(
                            message = "Successfully imported $count Measures entries",
                            itemCount = count
                        )
                        Timber.i("Successfully imported $count Measures entries")
                    }.onFailure { exception ->
                        _uiStateImport.value = ImportUiState.Error(
                            exception.message ?: "Failed to import to database"
                        )
                        Timber.e(exception, "Failed to import to database")
                    }
                }.onFailure { exception ->
                    _uiStateImport.value = ImportUiState.Error(
                        exception.message ?: "Failed to parse CSV file"
                    )
                    Timber.e(exception, "Failed to parse CSV file")
                }
            } catch (e: Exception) {
                _uiStateImport.value = ImportUiState.Error(
                    e.message ?: "Unexpected error during import"
                )
                Timber.e(e, "Unexpected error during import")
            }
        }
    }
    
    /**
     * Get current error count from database
     */
    /*
    fun getCurrentErrorCount() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val count = errorCatalogueRepository.getErrorCount()
                _uiStateImport.value = ImportUiState.DatabaseInfo(count)
            } catch (e: Exception) {
                Timber.e(e, "Failed to get error count")
            }
        }
    }*/

    /**
     * Reset UI state to idle
     */
    fun resetState() {
        _uiStateImport.value = ImportUiState.Idle
    }

    /**
     * Clear all error catalogue data
     */
    /*
    fun clearAllData() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _uiStateImport.value = ImportUiState.Loading(
                    message = "Clearing database...",
                    progress = 0.5f
                )

                errorCatalogueRepository.deleteAllErrors()

                _uiStateImport.value = ImportUiState.Success(
                    message = "Database cleared successfully",
                    itemCount = 0
                )
            } catch (e: Exception) {
                _uiStateImport.value = ImportUiState.Error(
                    e.message ?: "Failed to clear database"
                )
                Timber.e(e, "Failed to clear database")
            }
        }
    }*/
}

/**
 * UI State for import screen
 */
