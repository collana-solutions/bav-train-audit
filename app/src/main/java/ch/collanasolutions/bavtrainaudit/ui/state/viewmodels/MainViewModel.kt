package ch.collanasolutions.bavtrainaudit.ui.state.viewmodels

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.remember
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ch.collanasolutions.bavtrainaudit.data.csv.TrainAuditCsvExporter
import ch.collanasolutions.bavtrainaudit.data.email.EmailHelper
import ch.collanasolutions.bavtrainaudit.data.email.EmailTemplates
import ch.collanasolutions.bavtrainaudit.data.local.entities.ActiveTrainAuditEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.ErrorCatalogueEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.MeasuresEntity
import ch.collanasolutions.bavtrainaudit.data.mappers.toActiveTrainAuditEntity
import ch.collanasolutions.bavtrainaudit.data.mappers.toActiveWagonsWithErrors
import ch.collanasolutions.bavtrainaudit.data.pdf.BavInspectionPdfGenerator
import ch.collanasolutions.bavtrainaudit.data.pdf.PdfReportData
import ch.collanasolutions.bavtrainaudit.ui.state.data.TrainUiState
import ch.collanasolutions.bavtrainaudit.data.service.DatabaseService
import ch.collanasolutions.bavtrainaudit.ui.state.data.TrainInfoState
import ch.collanasolutions.bavtrainaudit.ui.state.enums.TrainStatusType
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonDataState
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonErrorCodeState
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonErrorEntryState
import ch.collanasolutions.bavtrainaudit.ui.state.enums.WagonStatusColorType
import ch.collanasolutions.bavtrainaudit.ui.state.enums.WagonStatusFilterType
import ch.collanasolutions.bavtrainaudit.utils.PreferencesManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import timber.log.Timber
import java.io.File
import java.io.IOException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class MainViewModel(
    private val context: Context,
    private val databaseService: DatabaseService,
) : ViewModel(), KoinComponent {

    //managing UI states
    private val _uiState = MutableStateFlow(TrainUiState())
    val uiState: StateFlow<TrainUiState> = _uiState.asStateFlow()

    val preferencesManager = PreferencesManager(context)

    // trainData collection
    /*val trainData: StateFlow<List<TrainlistEntity>?> = trainlistRepository.trainData.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )
*/

    // ---------- DOMAIN STATE USED FIELDS ----------

    private val _allTrains = MutableStateFlow<List<TrainInfoState>>(emptyList())
    val allTrains: StateFlow<List<TrainInfoState>> = _allTrains.asStateFlow()

    private val _selectedTrain = MutableStateFlow<TrainInfoState?>(null)
    val selectedTrain: StateFlow<TrainInfoState?> = _selectedTrain.asStateFlow()

    private val _selectedWagon = MutableStateFlow<WagonDataState?>(null)
    val selectedWagon: StateFlow<WagonDataState?> = _selectedWagon.asStateFlow()

    private val _errorCodes = MutableStateFlow<List<WagonErrorCodeState>>(emptyList())
    val errorCodes: StateFlow<List<WagonErrorCodeState>> = _errorCodes.asStateFlow()

    private val _stationOption = MutableStateFlow<List<String>>(emptyList())
    val stationOption: StateFlow<List<String>> = _stationOption.asStateFlow()

    private val _borderStationOption = MutableStateFlow<List<String>>(emptyList())
    val borderStationOption: StateFlow<List<String>> = _borderStationOption.asStateFlow()

    private val _evuIdOptions = MutableStateFlow<List<String>>(emptyList())
    val evuIdOptions: StateFlow<List<String>> = _evuIdOptions.asStateFlow()

    private val _auditorOptions = MutableStateFlow<List<String>>(emptyList())
    val auditorOptions: StateFlow<List<String>> = _auditorOptions.asStateFlow()

    private val _measuresOptions = MutableStateFlow<List<MeasuresEntity>>(emptyList())
    val measuresOptions: StateFlow<List<MeasuresEntity>> = _measuresOptions.asStateFlow()

    private val _errorCodesOptions = MutableStateFlow<List<String>>(emptyList())
    val errorCodesOptions: StateFlow<List<String>> = _errorCodesOptions.asStateFlow()

    // Wagon overview filters (survive navigation to WagonErrorScreen)
    private val _wagonSearchQuery = MutableStateFlow("")
    val wagonSearchQuery: StateFlow<String> = _wagonSearchQuery.asStateFlow()

    private val _wagonSelectedStatus = MutableStateFlow(WagonStatusFilterType.ALL)
    val wagonSelectedStatus: StateFlow<WagonStatusFilterType> = _wagonSelectedStatus.asStateFlow()

    fun setWagonSearchQuery(query: String) {
        _wagonSearchQuery.value = query
    }

    fun setWagonSelectedStatus(status: WagonStatusFilterType) {
        _wagonSelectedStatus.value = status
    }

    fun resetWagonFilters() {
        _wagonSearchQuery.value = ""
        _wagonSelectedStatus.value = WagonStatusFilterType.ALL
    }

    // CSV Exporter
    private val csvExporter = TrainAuditCsvExporter(context)
    val csvExportState: StateFlow<TrainAuditCsvExporter.ExportState> = csvExporter.exportState
    
    // PDF Generator
    private val pdfGenerator = BavInspectionPdfGenerator(context)
    val pdfGenerationState: StateFlow<BavInspectionPdfGenerator.PdfGenerationState> = pdfGenerator.pdfState
    
    // Email Helper
    private val emailHelper = EmailHelper()

    // TODO _importFile1State
    
    init {
        Timber.d("MainViewModel created - instance: ${System.identityHashCode(this)}")
        // Preload all form options at ViewModel initialization
        // This prevents slow loading when TrainInfoScreen opens
        reloadFormOptions()
    }
    
    /**
     * Reloads all form options from the database.
     * Should be called after importing CSV files to refresh the options.
     */
    fun reloadFormOptions() {
        viewModelScope.launch(Dispatchers.IO) {
            loadStationOptions()
            loadEvuIdOptions()
            loadBorderStationOptions()
            loadAuditorOptions()
            loadMeasuresOptions()
            loadErrorCodesOptions()
        }
    }
    
    /**
     * Reloads a specific form option based on the import type.
     * More efficient than reloading all options.
     * @param importType The type of data that was imported (e.g., "train_station", "evu", etc.)
     */
    fun reloadFormOption(importType: String) {
        Timber.d("reloadFormOption called for: $importType")
        viewModelScope.launch(Dispatchers.IO) {
            when (importType) {
                "train_station" -> {
                    Timber.d("Reloading station options")
                    loadStationOptions()
                }
                "evu" -> {
                    Timber.d("Reloading EVU options")
                    loadEvuIdOptions()
                }
                "train_border_station" -> {
                    Timber.d("Reloading border station options")
                    loadBorderStationOptions()
                }
                "auditoren" -> {
                    Timber.d("Reloading auditor options")
                    loadAuditorOptions()
                }
                "massnahmen" -> {
                    Timber.d("Reloading measures options")
                    loadMeasuresOptions()
                }
                "fehlercodes" -> {
                    Timber.d("Reloading error codes options")
                    loadErrorCodesOptions()
                }
                "trainlist" -> {
                    Timber.d("Trainlist import - no form options to reload")
                } // Trainlist doesn't affect form options
                else -> Timber.w("Unknown import type: $importType")
            }
        }
    }

    // ---------- TRAIN SELECTION & UPDATE ----------

    // curre

    /// seelcted
    fun selectTrain(train: TrainInfoState?) {
        _selectedWagon.value = null
        
        // Set the train immediately so UI can render
        _selectedTrain.value = train

        // Launch async database operations - don't block UI
        viewModelScope.launch(Dispatchers.IO) {
            try {
                if (train != null) {
                    // Try to get active audit
                    val activeAudit = databaseService.getActiveTrainAuditByTrainId(train.trainId)
                    
                    if (activeAudit != null) {
                        Timber.d("Found active audit for train ${train.trainId}")
                        Timber.d("  - status: ${activeAudit.status}")
                        Timber.d("  - endTime: ${activeAudit.endTime}")
                        Timber.d("  - trainControlStation: ${activeAudit.trainControlStation}")
                        Timber.d("  - trainBorderOne: ${activeAudit.trainBorderOne}")
                        Timber.d("  - wagons count: ${activeAudit.wagons.size}")
                        // Update with the active audit data
                        kotlinx.coroutines.withContext(Dispatchers.Main) {
                            _selectedTrain.value = activeAudit
                        }
                    } else {
                        Timber.d("No active audit found for train ${train.trainId}, using trainlist data")
                        Timber.d("  - trainControlStation: ${train.trainControlStation}")
                        Timber.d("  - trainBorderOne: ${train.trainBorderOne}")
                    }
                }
                
                databaseService.setSelectedTrain(_selectedTrain.value)
            } catch (e: Exception) {
                // Handle error: keep using the original train
                Timber.e(e, "DBError selectTrain")
            }
        }
    }

    fun deleteTrain(train: TrainInfoState) {
        _allTrains.value = _allTrains.value.filterNot { it.trainId == train.trainId }
        _selectedWagon.value = null

        viewModelScope.launch(Dispatchers.IO) {
            try {
                //databaseService.deleteTrain(train)
                databaseService.deleteTrainByTrainId(trainId = train.trainId)
                databaseService.setSelectedTrain(null)
            } catch (e: Exception) {
                // Handle persistence error:
                Timber.log(1, "DBError deleteTrain $e")
            }
        }
    }

    fun sendEmailandCreatePDFreport(train: TrainInfoState, emailWithConfirmation: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val outputDir = context.getExternalFilesDir(null) ?: throw IOException("External storage not available")
                
                // Generate PDF report
                val pdfPath = "${outputDir.absolutePath}/BAV-inspection_report_ID-${train.trainId}.pdf"
                
                // Get EVU data for the report
                val evuData = train.trainIdEvu?.let { evuId ->
                    databaseService.getEvuByAbreviation(evuId).firstOrNull()?.firstOrNull()
                }
                
                // Get wagons with errors for the report
                val wagonsWithErrors = train.toActiveWagonsWithErrors()
                
                // Count controlled wagons (those with status_color != NONE but exclude wagonNr = 0 for train)
                val controlledWagons = train.wagons.count { it.statusColor != WagonStatusColorType.NONE && it.wagonNr != "0" }
                
                // Resolve measure text from measureId
                val measureEntity = train.measureId?.let { databaseService.getMeasureById(it) }
                val measureText = resolveMeasureText(measureEntity, train.trainLanguage)
                val measureShortText = resolveMeasureShortText(measureEntity, train.trainLanguage)

                //val trainAuditorForSignature = databaseService.getAuditorByCode(train.trainIdAuditor.toString().substringBefore(" "))
                val trainAuditorForSignature = databaseService.getAuditorById(train.trainIdAuditor.toString().substringBefore(" ").toInt())
                
                // Build error catalogue map for translated PDF descriptions
                val errorCodes = wagonsWithErrors
                    .flatMap { it.errors }
                    .map { it.errorCode }
                    .distinct()
                val errorCatalogueMap = mutableMapOf<String, ErrorCatalogueEntity>()
                for (code in errorCodes) {
                    databaseService.getErrorCatalogueByCode(code)?.let {
                        errorCatalogueMap[code] = it
                    }
                }

                // Create report data
                val reportData = PdfReportData(
                    trainAudit = train.toActiveTrainAuditEntity(),
                    evu = evuData,
                    controlNumber = train.trainNumber ?: 0,
                    wagonsWithErrors = wagonsWithErrors,
                    measureText = measureText,
                    protocolCreatedAt = System.currentTimeMillis(),
                    controlledWagons = controlledWagons,
                    trainAuditorForSignature = trainAuditorForSignature,
                    errorCatalogueMap = errorCatalogueMap,
                )
                
                pdfGenerator.createInspectionReport(pdfPath, reportData)
                Timber.d("PDF report created: $pdfPath")
                
                // Generate CSV export
                val csvResult = csvExporter.exportTrainAudit(
                    outputDir = outputDir,
                    train = train,
                    measureId = train.measureId,
                    measureText = measureShortText
                )
                var csvPath: String? = null
                csvResult.onSuccess { path ->
                    csvPath = path
                    Timber.d("CSV export created: $path")
                }.onFailure { error ->
                    Timber.e(error, "CSV export failed")
                }

                //close the dialog



                // Send email with attachments
                kotlinx.coroutines.withContext(Dispatchers.Main) {
                    try {
                        val attachments = mutableListOf<File>()
                        
                        // Add PDF attachment
                        val pdfFile = File(pdfPath)
                        if (pdfFile.exists()) {
                            attachments.add(pdfFile)
                        }
                        
                        // Add CSV attachment if it was successfully created
                        csvPath?.let { path ->
                            val csvFile = File(path)
                            if (csvFile.exists()) {
                                attachments.add(csvFile)
                            }
                        }

                        // Get recipient email "TO" from train data, fallback to empty if not set
                        val emailTo = databaseService.getEvuByAbreviation(train.trainIdEvu.toString()).first().map { it.eMailUnternehmen }
                        val recipients = if (emailTo.isNotEmpty()) {
                            emailTo.filterNotNull().toTypedArray()
                        } else {
                            arrayOf("") // User will need to fill in email app
                        }

                        // Get recipient email "CC" from train data, fallback to empty if not set
                        val auditorCodeFromEvu = databaseService.getEvuByAbreviation(train.trainIdEvu.toString()).firstOrNull()?.map { it.apBavP21Unternehmen }?.firstOrNull()
                        val recepientsCC_1 = auditorCodeFromEvu?.let { code ->
                            databaseService.getAuditorByCode(code.toString())?.eMailAuditor
                        } ?: ""
                        println("EMAIL CC 1: $recepientsCC_1")

                        //Get recepient email "CC" from train data auditorEmailFromAuditors
                        val recepientsCC_2 = databaseService.getAuditorByCode(train.trainIdAuditor?.substringBefore(" ").toString())?.eMailAuditor ?: ""
                        println("EMAIL CC 2: $recepientsCC_2")

                        val recepientsCC = listOf(recepientsCC_1, recepientsCC_2)
                            .filter { it.isNotEmpty() }
                            .distinct()
                            .toTypedArray()

                        Timber.log(1, "Email CC: ", recepientsCC.contentToString())
                        println("EMAIL CC: " + recepientsCC.contentToString())

                        //BCC from Shared Pref filled in ImportScreen
                        val emailBCCvalue = preferencesManager.getEmailBCC()
                        val recepientBCC = listOf(emailBCCvalue)
                            .filter { it.isNotEmpty() }
                            .distinct()
                            .toTypedArray()

                        println("EMAIL BCC: " + recepientBCC.contentToString())

                        val dateStamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                        val subject = "BAV_${train.trainNumber ?: train.trainId}_${train.trainControlStation}_$dateStamp"
                        
                        // Send email with attachments
                        if (attachments.isNotEmpty()) {
                            emailHelper.sendEmailWithMultipleAttachments(
                                context = context,
                                recipients = recipients,
                                ccRecipients = recepientsCC,
                                bccRecipients = recepientBCC,
                                subject = subject,
                                languageTemplate = when (train.trainLanguage) {
                                    "DE" -> EmailTemplates.Language.DE
                                    "IT" -> EmailTemplates.Language.IT
                                    "FR" -> EmailTemplates.Language.FR
                                    else -> {EmailTemplates.Language.DE}
                                },
                                confirmation = emailWithConfirmation,
                                attachmentFiles = attachments
                            )
                            Timber.d("Email intent launched with ${attachments.size} attachments")
                        } else {
                            Timber.w("No attachments available for email")
                        }
                        
                        // TODO: Update train status to SENT after email is sent
                        // Note: We can't know if email was actually sent, only if intent was launched
                        val updatedTrain = train.copy(
                            status = TrainStatusType.SENT,
                        )
                        updateSelectedTrain(updatedTrain)


                    } catch (e: Exception) {
                        Timber.e(e, "Error sending email")
                    }


                    // Open the PDF with an intent
                    /*
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        val file = File(pdfPath)
                        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(uri, "application/pdf")
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
                        }
                        context.startActivity(intent)
                    }*/
                }
                
            } catch (e: Exception) {
                Timber.e(e, "Error in sendEmailandCreatePDFreport")
            }
        }
    }

    /**
     * Updates selectedTrain and keeps allTrains in sync.
     */
    fun updateSelectedTrain(trainInfoUpdated: TrainInfoState) {
        _selectedTrain.value = trainInfoUpdated
        val allTrainsUpdated = _allTrains.value.map { train ->
            if (train.trainId == trainInfoUpdated.trainId) trainInfoUpdated else train
        }
        _allTrains.value = allTrainsUpdated
        
        // If train has a status other than NOT_OPEN, it should be saved to active_train_audit
        if (trainInfoUpdated.status != TrainStatusType.NOT_OPEN) {
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    Timber.d("Saving train ${trainInfoUpdated.trainId} to active_train_audit table")
                    databaseService.saveActualTrain(trainInfoUpdated)
                    
                    // Reload the train from database to get the special wagon and any other DB-generated data
                    val reloadedTrain = databaseService.getActiveTrainAuditByTrainId(trainInfoUpdated.trainId)
                    if (reloadedTrain != null) {
                        kotlinx.coroutines.withContext(Dispatchers.Main) {
                            _selectedTrain.value = reloadedTrain
                            // Also update in allTrains
                            val updatedAllTrains = _allTrains.value.map { train ->
                                if (train.trainId == reloadedTrain.trainId) reloadedTrain else train
                            }
                            _allTrains.value = updatedAllTrains
                        }
                    }
                } catch (e: Exception) {
                    Timber.e(e, "DBError updateSelectedTrain - saving to active_train_audit")
                }
            }
        }
    }

    // ---------- WAGON SELECTION & ERRORS ----------

    fun changeWagonColorStatus(colorStatus: WagonStatusColorType) {
        val current = _selectedWagon.value ?: return
        val updatedWagon = current.copy(
            statusColor = colorStatus,
        )
        updateSelectedWagonAndTrain(updatedWagon)

    }

    fun selectWagon(wagon: WagonDataState?) {
        _selectedWagon.value = wagon
        viewModelScope.launch(Dispatchers.IO) {
            try {
                databaseService.setSelectedWagon(_selectedTrain.value, wagon)
            } catch (e: Exception) {
                // Handle persistence error:
                Timber.log(1, "DBError selectWagon $e")
            }
        }
    }

    /**
     * Helper to update a single wagon in the currently selected train,
     * and then propagate the change to allTrains.
     */
    private fun updateSelectedWagonAndTrain(updatedWagon: WagonDataState) {
        val currentTrain = _selectedTrain.value ?: return
        val updatedWagons = currentTrain.wagons.map { wagon ->
            if (wagon.wagonNr == updatedWagon.wagonNr) updatedWagon else wagon
        }
        val updatedTrain = currentTrain.copy(wagons = updatedWagons)
        _selectedWagon.value = updatedWagon
        updateSelectedTrain(updatedTrain)
    }

    fun addWagonError(errorEntry: WagonErrorEntryState) {
        val current = _selectedWagon.value ?: return
        val updatedErrors = current.errors + errorEntry
        val updatedWagon = current.copy(
            vkm = errorEntry.carOwner,
            errors = updatedErrors,
            numberOfRegisteredErrors = updatedErrors.size,
            statusColor = when(updatedErrors.size) {
                0 -> WagonStatusColorType.NONE
                1 -> WagonStatusColorType.YELLOW
                else -> WagonStatusColorType.ORANGE
            }
        )
        updateSelectedWagonAndTrain(updatedWagon)
    }

    fun removeWagonError(errorEntry: WagonErrorEntryState) {
        val current = _selectedWagon.value ?: return
        val updatedErrors = current.errors.filterNot { it == errorEntry }
        val updatedWagon = current.copy(
            errors = updatedErrors,
            numberOfRegisteredErrors = updatedErrors.size,
            statusColor = when(updatedErrors.size) {
                0 -> WagonStatusColorType.NONE
                1 -> WagonStatusColorType.YELLOW
                else -> WagonStatusColorType.ORANGE
            }
        )
        updateSelectedWagonAndTrain(updatedWagon)
    }

    fun updateWagonError(index: Int, newEntry: WagonErrorEntryState) {
        val current = _selectedWagon.value ?: return
        if (index !in current.errors.indices) return

        val updatedErrors = current.errors.toMutableList().apply {
            this[index] = newEntry
        }
        val updatedWagon = current.copy(
            vkm = newEntry.carOwner,
            errors = updatedErrors,
            // statusColor stays the same since count doesn't change
        )
        updateSelectedWagonAndTrain(updatedWagon)
    }

    fun deleteAllWagonErrors() {
        val current = _selectedWagon.value ?: return
        
        // Update wagon to remove all errors and set status to NONE
        val updatedWagon = current.copy(
            errors = emptyList(),
            numberOfRegisteredErrors = 0,
            statusColor = WagonStatusColorType.NONE
        )
        // updateSelectedWagonAndTrain will handle both state and database updates
        updateSelectedWagonAndTrain(updatedWagon)
    }


    //save train object to active train audit table
    fun saveActualTrain(trainInfoState: TrainInfoState) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                databaseService.saveActualTrain(trainInfoState)
            } catch (e: Exception) {
                // Handle persistence error:
                Timber.log(1, "DBError saveActualTrain $e")
            }
        }
    }



    // TESTING INITIAL DATA LOADING

    fun loadInitialTrainListData() {
        viewModelScope.launch(Dispatchers.IO) {
            databaseService.getAllTrains().collect { trainInfoStates ->
                _allTrains.value = trainInfoStates

            }
        }
    }

    //load the stations from DB
    private suspend fun loadStationOptions() {
        val stationOptions = databaseService.getStationOptions().first()
        Timber.d("Loaded ${stationOptions.size} station options")
        _stationOption.value = stationOptions.map { it.bhfBahnhofname }
    }

    //load border stattion from DB
    private suspend fun loadBorderStationOptions() {
        val borderStationOptions = databaseService.getBorderStationOptions().first()
        Timber.d("Loaded ${borderStationOptions.size} border station options")
        _borderStationOption.value = borderStationOptions.map { it.gbfName }
    }

    //load the evuIdOptions from DB
    private suspend fun loadEvuIdOptions() {
        val evuIdOptions = databaseService.getEvuIdOptions().first()
        Timber.d("Loaded ${evuIdOptions.size} EVU options")
        val mapped = evuIdOptions.map { it.abkurzungUnternehmen }
        _evuIdOptions.value = mapped
        Timber.d("StateFlow updated - new value size: ${_evuIdOptions.value.size}, instance: ${System.identityHashCode(this)}")
    }

    //load auditors options
    private suspend fun loadAuditorOptions() {
        val auditorOption = databaseService.getAuditorOptions().first()
        Timber.d("Loaded ${auditorOption.size} auditor options")
        val mapped = auditorOption.map { it.idAuditor.toString() + " " + it.abkurzungAuditor + " " + it.nameAuditor + " " + it.vornameAuditor }
        _auditorOptions.value = mapped
        Timber.d("StateFlow updated - new value size: ${_auditorOptions.value.size}, instance: ${System.identityHashCode(this)}")
    }

    //load measures options
    private suspend fun loadMeasuresOptions() {
        val measuresOption = databaseService.getMeasuresOptions().first()
        Timber.d("Loaded ${measuresOption.size} measures options")
        _measuresOptions.value = measuresOption
    }

    //load error codes options
    private suspend fun loadErrorCodesOptions() {
        val errorcodesOption = databaseService.getAllErrorCodes().first()
        Timber.d("Loaded ${errorcodesOption.size} error code options")
        _errorCodes.value = errorcodesOption
    }


    // ---------- DUMMY DATA ----------

    // FIXME: This must be changed for a database call that fills everything previously saved
    fun loadDummyDataToTest() {
        val errorCode1 = WagonErrorCodeState(
            code = "1.3.1.1",
            chapter = "Chapter",
            department = "Department",
            subrgoup = "Subgroup",
            deficit = "Deficit"
        )
        val errorCode2 = WagonErrorCodeState(
            code = "3.3.3.3",
            chapter = "Chapter",
            department = "Department",
            subrgoup = "Subgroup",
            deficit = "Deficit"
        )
        val errorCode3 = WagonErrorCodeState(
            code = "6.6.6.6",
            chapter = "Chapter",
            department = "Department",
            subrgoup = "Subgroup",
            deficit = "Deficit"
        )

        _errorCodes.value = listOf(
            errorCode1, errorCode2, errorCode3,
        )

        _allTrains.value = listOf(
            // ===== TRAIN 43099 =====
            TrainInfoState(
                trainNumber = 43099,
                trainId = "43099_041120250917",
                trainStartStation = "Kaan-Marienborn",
                trainEndStation = "Zabcice",
                trainDate = "20.10.2025 09:11",
                status = TrainStatusType.IN_PROGRESS,
                hasAlert = true,
                emailSent = true,
                wagons = listOf(
                    WagonDataState(
                        wagonNr = "3385 4506 2014",
                        tara = "22",
                        weightNet = "59.52",
                        weightBrute = "81.85",
                        unoGs = "33/1170",
                        numberOfRegisteredErrors = 0,
                        errors = emptyList(),
                        statusColor = WagonStatusColorType.GREEN
                    ),
                    WagonDataState(
                        wagonNr = "3385 4506 2001",
                        tara = "22",
                        weightNet = "59.52",
                        weightBrute = "81.85",
                        unoGs = "33/1170",
                        numberOfRegisteredErrors = 2,
                        errors = listOf(
                            WagonErrorEntryState(
                                errorCode = errorCode1,
                                carOwner = "",
                                wagonUn = "",
                                comments = "comments of the error",
                            ), WagonErrorEntryState(
                                errorCode = errorCode2,
                                carOwner = "",
                                wagonUn = "",
                                comments = "comments of the error",
                            )
                        ),
                        statusColor = WagonStatusColorType.YELLOW
                    ),
                    WagonDataState(
                        wagonNr = "3385 4506 2067",
                        tara = "22",
                        weightNet = "59.52",
                        weightBrute = "81.85",
                        unoGs = "33/1170",
                        numberOfRegisteredErrors = 5,
                        errors = listOf(
                            WagonErrorEntryState(
                                errorCode = errorCode1,
                                carOwner = "",
                                wagonUn = "",
                                comments = "comments of the error",
                            ),
                            WagonErrorEntryState(
                                errorCode = errorCode2,
                                carOwner = "",
                                wagonUn = "",
                                comments = "comments of the error",
                            ),
                            WagonErrorEntryState(
                                errorCode = errorCode3,
                                carOwner = "",
                                wagonUn = "",
                                comments = "comments of the error",
                            ),
                            WagonErrorEntryState(
                                errorCode = errorCode3,
                                carOwner = "",
                                wagonUn = "",
                                comments = "comments of the error",
                            ),
                            WagonErrorEntryState(
                                errorCode = errorCode3,
                                carOwner = "",
                                wagonUn = "",
                                comments = "comments of the error",
                            ),
                        ),
                        statusColor = WagonStatusColorType.YELLOW
                    ),
                    WagonDataState(
                        wagonNr = "3385 4506 2066",
                        tara = "22",
                        weightNet = "59.52",
                        weightBrute = "81.85",
                        unoGs = "33/1170",
                        numberOfRegisteredErrors = 0,
                        errors = emptyList(),
                        statusColor = WagonStatusColorType.GREEN
                    ),
                )
            ),

            // ===== TRAIN 43098 =====
            TrainInfoState(
                trainNumber = 43098,
                trainId = "43098_041120250917",
                trainStartStation = "Milano",
                trainEndStation = "Zürich HB",
                trainDate = "20.10.2025 09:11",
                status = TrainStatusType.IN_PROGRESS,
                hasAlert = true,
                emailSent = false,
                wagons = listOf(
                    WagonDataState(
                        wagonNr = "3385 1111 0001",
                        tara = "21",
                        weightNet = "58.00",
                        weightBrute = "79.00",
                        unoGs = "33/1203",
                        numberOfRegisteredErrors = 1,
                        errors = listOf(
                            WagonErrorEntryState(
                                errorCode = errorCode1,
                                carOwner = "FS",
                                wagonUn = "1203",
                                comments = "Left wheel",
                            )
                        ),
                        statusColor = WagonStatusColorType.YELLOW
                    ), WagonDataState(
                        wagonNr = "3385 1111 0002",
                        tara = "23",
                        weightNet = "60.10",
                        weightBrute = "83.10",
                        unoGs = "30/1993",
                        numberOfRegisteredErrors = 0,
                        errors = emptyList(),
                        statusColor = WagonStatusColorType.GREEN
                    ), WagonDataState(
                        wagonNr = "3385 1111 0003",
                        tara = "24",
                        weightNet = "61.45",
                        weightBrute = "85.45",
                        unoGs = "33/1170",
                        numberOfRegisteredErrors = 3,
                        errors = listOf(
                            WagonErrorEntryState(
                                errorCode = errorCode2,
                                carOwner = "",
                                wagonUn = "",
                                comments = "comments of the error",
                            ),
                            WagonErrorEntryState(
                                errorCode = errorCode3,
                                carOwner = "",
                                wagonUn = "",
                                comments = "comments of the error",
                            ),
                            WagonErrorEntryState(
                                errorCode = errorCode3,
                                carOwner = "",
                                wagonUn = "",
                                comments = "Repeated defect",
                            ),
                        ),
                        statusColor = WagonStatusColorType.YELLOW
                    )
                )
            ),

            // ===== TRAIN 41022 =====
            TrainInfoState(
                trainNumber = 41022,
                trainId = "41022_041120250917",
                trainStartStation = "Basel SBB",
                trainEndStation = "Rotterdam",
                trainDate = "20.10.2025 09:11",
                status = TrainStatusType.COMPLETED,
                hasAlert = false,
                emailSent = false,
                wagons = listOf(
                    WagonDataState(
                        wagonNr = "3385 2222 1001",
                        tara = "22",
                        weightNet = "59.52",
                        weightBrute = "81.85",
                        unoGs = "33/1170",
                        numberOfRegisteredErrors = 0,
                        errors = emptyList(),
                        statusColor = WagonStatusColorType.GREEN
                    ), WagonDataState(
                        wagonNr = "3385 2222 1002",
                        tara = "22",
                        weightNet = "59.52",
                        weightBrute = "81.85",
                        unoGs = "33/1170",
                        numberOfRegisteredErrors = 2,
                        errors = listOf(
                            WagonErrorEntryState(
                                errorCode = errorCode2,
                                carOwner = "",
                                wagonUn = "",
                                comments = "comments of the error",
                            ),
                            WagonErrorEntryState(
                                errorCode = errorCode2,
                                carOwner = "",
                                wagonUn = "",
                                comments = "Same side",
                            ),
                        ),
                        statusColor = WagonStatusColorType.YELLOW
                    )
                )
            ),

            // ===== TRAIN 41020 =====
            TrainInfoState(
                trainNumber = 41020,
                trainId = "41020_041120250917",
                trainStartStation = "Basel SBB",
                trainEndStation = "München",
                trainDate = "19.10.2025 09:50",
                status = TrainStatusType.SENT,
                hasAlert = false,
                emailSent = true,
                wagons = listOf(
                    WagonDataState(
                        wagonNr = "3385 3333 2001",
                        tara = "21",
                        weightNet = "57.00",
                        weightBrute = "78.00",
                        unoGs = "33/1202",
                        numberOfRegisteredErrors = 0,
                        errors = emptyList(),
                        statusColor = WagonStatusColorType.GREEN
                    ), WagonDataState(
                        wagonNr = "3385 3333 2002",
                        tara = "22",
                        weightNet = "59.00",
                        weightBrute = "81.00",
                        unoGs = "33/1170",
                        numberOfRegisteredErrors = 1,
                        errors = listOf(
                            WagonErrorEntryState(
                                errorCode = errorCode1,
                                carOwner = "",
                                wagonUn = "",
                                comments = "comments of the error",
                            )
                        ),
                        statusColor = WagonStatusColorType.YELLOW
                    )
                )
            ),

            // ===== TRAIN 41323 =====
            TrainInfoState(
                trainNumber = 41323,
                trainId = "41323_041120250917",
                trainStartStation = "Bern SBB",
                trainEndStation = "Prague",
                trainDate = "19.10.2025 09:50",
                status = TrainStatusType.NOT_OPEN,
                hasAlert = false,
                emailSent = false,
                wagons = listOf(
                    WagonDataState(
                        wagonNr = "3385 4444 3001",
                        tara = "22",
                        weightNet = "59.52",
                        weightBrute = "81.85",
                        unoGs = "33/1170",
                        numberOfRegisteredErrors = 0,
                        errors = emptyList(),
                        statusColor = WagonStatusColorType.GREEN
                    ), WagonDataState(
                        wagonNr = "3385 4444 3002",
                        tara = "22",
                        weightNet = "59.52",
                        weightBrute = "81.85",
                        unoGs = "33/1170",
                        numberOfRegisteredErrors = 4,
                        errors = listOf(
                            WagonErrorEntryState(
                                errorCode = errorCode1, carOwner = "", wagonUn = "", comments = "comments of the error"
                            ),
                            WagonErrorEntryState(
                                errorCode = errorCode2, carOwner = "", wagonUn = "", comments = "comments of the error"
                            ),
                            WagonErrorEntryState(
                                errorCode = errorCode3, carOwner = "", wagonUn = "", comments = "comments of the error"
                            ),
                            WagonErrorEntryState(
                                errorCode = errorCode3,
                                carOwner = "",
                                wagonUn = "",
                                comments = "Critical"
                            ),
                        ),
                        statusColor = WagonStatusColorType.YELLOW
                    )
                )
            ),

            // ===== TRAIN 41042 =====
            TrainInfoState(
                trainNumber = 41042,
                trainId = "41042_041120250917",
                trainStartStation = "Alicante SBB",
                trainEndStation = "Granada",
                trainDate = "19.10.2025 09:50",
                status = TrainStatusType.NOT_OPEN,
                hasAlert = false,
                emailSent = false,
                wagons = listOf(
                    WagonDataState(
                        wagonNr = "3385 5555 4001",
                        tara = "21",
                        weightNet = "58.30",
                        weightBrute = "79.30",
                        unoGs = "33/1202",
                        numberOfRegisteredErrors = 0,
                        errors = emptyList(),
                        statusColor = WagonStatusColorType.GREEN
                    ), WagonDataState(
                        wagonNr = "3385 5555 4002",
                        tara = "23",
                        weightNet = "60.00",
                        weightBrute = "83.00",
                        unoGs = "33/1993",
                        numberOfRegisteredErrors = 2,
                        errors = listOf(
                            WagonErrorEntryState(
                                errorCode = errorCode2, carOwner = "", wagonUn = "", comments = "comments of the error"
                            ),
                            WagonErrorEntryState(
                                errorCode = errorCode3, carOwner = "", wagonUn = "", comments = "comments of the error"
                            ),
                        ),
                        statusColor = WagonStatusColorType.YELLOW
                    )
                )
            ),
        )
    }


    // ---------- MEASURE TEXT HELPERS ----------

    /**
     * Resolves the full (long) measure text from a MeasuresEntity based on the train language.
     * Used for PDF generation.
     */
    private fun resolveMeasureText(entity: MeasuresEntity?, language: String?): String {
        if (entity == null) return ""
        return when (language) {
            "FR" -> entity.massnahmeTextFr
            "IT" -> entity.massnahmeTextIt
            "EN" -> entity.massnahmeTextEn
            else -> entity.massnahmeTextDe
        }
    }

    /**
     * Resolves the short measure text from a MeasuresEntity based on the train language.
     * Used for CSV export and display.
     */
    private fun resolveMeasureShortText(entity: MeasuresEntity?, language: String?): String {
        if (entity == null) return ""
        return when (language) {
            "FR" -> entity.massnahmeKurzFr
            "IT" -> entity.massnahmeKurzIt
            "EN" -> entity.massnahmeKurzEn
            else -> entity.massnahmeKurzDe
        }
    }
}
