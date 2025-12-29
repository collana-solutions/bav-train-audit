package ch.collanasolutions.bavtrainaudit.data.service

import ch.collanasolutions.bavtrainaudit.data.local.entities.ActiveTrainAuditEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.AuditorEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.ErrorCatalogueEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.EvuEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.MeasuresEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.TrainBorderStationEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.TrainStationEntity
import ch.collanasolutions.bavtrainaudit.data.mappers.toActiveTrainAuditEntity
import ch.collanasolutions.bavtrainaudit.data.mappers.toActiveWagonDataEntity
import ch.collanasolutions.bavtrainaudit.data.mappers.toActiveWagonErrorEntity
import ch.collanasolutions.bavtrainaudit.data.mappers.toTrainInfoState
import ch.collanasolutions.bavtrainaudit.data.mappers.toTrainInfoStateList
import ch.collanasolutions.bavtrainaudit.data.mappers.toTrainlistEntity
import ch.collanasolutions.bavtrainaudit.data.mappers.toWagonErrorCodeStateList
import ch.collanasolutions.bavtrainaudit.data.repository.ActiveTrainAuditRepository
import ch.collanasolutions.bavtrainaudit.data.repository.ActiveWagonDataRepository
import ch.collanasolutions.bavtrainaudit.data.repository.ActiveWagonErrorRepository
import ch.collanasolutions.bavtrainaudit.data.repository.AuditorRepository
import ch.collanasolutions.bavtrainaudit.data.repository.ErrorCatalogueRepository
import ch.collanasolutions.bavtrainaudit.data.repository.EvuRepository
import ch.collanasolutions.bavtrainaudit.data.repository.MeasuresRepository
import ch.collanasolutions.bavtrainaudit.data.repository.TrainBorderStationRepository
import ch.collanasolutions.bavtrainaudit.data.repository.TrainStationRepository
import ch.collanasolutions.bavtrainaudit.data.repository.TrainlistRepository
import ch.collanasolutions.bavtrainaudit.ui.state.data.TrainInfoState
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonDataState
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonErrorCodeState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.File

class DatabaseServiceImpl(
    private val trainlistRepository: TrainlistRepository,
    private val trainStationRepository: TrainStationRepository,
    private val evuRepository: EvuRepository,
    private val trainBorderStationRepository: TrainBorderStationRepository,
    private val auditorRepository: AuditorRepository,
    private val measuresRepository: MeasuresRepository,
    private val errorCatalogueRepository: ErrorCatalogueRepository,
    private val activeTrainAuditRepository: ActiveTrainAuditRepository,
    private val activeWagonDataRepository: ActiveWagonDataRepository,
    private val activeWagonErrorRepository: ActiveWagonErrorRepository
) : DatabaseService {

    override suspend fun getAllTrains(): Flow<List<TrainInfoState>> {
        // Combine trainlist with active audits to show complete info
        return combine(
            trainlistRepository.getAllTrainlist(),
            activeTrainAuditRepository.getAllActiveAudits()
        ) { trainlistEntities, activeAudits ->
            // Convert trainlist to TrainInfoState
            val trainlistStates = trainlistEntities.toTrainInfoStateList()
            
            // Create a map of trainId -> activeAudit for quick lookup
            val activeAuditMap = activeAudits.associateBy { it.trainId }
            
            // Merge: if active audit exists, update status (and other fields if needed)
            trainlistStates.map { train ->
                val activeAudit = activeAuditMap[train.trainId]
                if (activeAudit != null) {
                    // Train has an active audit - use its status
                    train.copy(
                        status = ch.collanasolutions.bavtrainaudit.ui.state.enums.TrainStatusType.valueOf(activeAudit.status),
                        hasAlert = activeAudit.hasAlert,
                        emailSent = activeAudit.emailSent
                    )
                } else {
                    // No active audit - keep default status
                    train
                }
            }
        }
    }

    override suspend fun getSelectedTrain(): TrainInfoState? {
        throw Exception("Not yet implemented, gets current selected train")
    }

    override suspend fun setSelectedTrain(train: TrainInfoState?) {
        //throw Exception("Not yet implemented, used to selected working train for inspection, should only save ID")
       // myRepository.saveTrainInfo(train.toDatabaseModel() )
    }

    override suspend fun upsertTrainList(trains: List<TrainInfoState>) {
        throw Exception("Not yet implemented, used to update train list when selected train updates")
    }

    override suspend fun deleteTrain(train: TrainInfoState) {
        trainlistRepository.deleteTrainlist(train.toTrainlistEntity())
    }

    override suspend fun deleteTrainByTrainId(trainId: String) {
        trainlistRepository.deleteTrainlistByTrainId(trainId)
        activeTrainAuditRepository.deleteAuditByTrainId(trainId)
    }

    // ----------- STATIONS
    override suspend fun getStationOptions(): Flow<List<TrainStationEntity>> {
        return trainStationRepository.getAllTrainStations()
    }

    // ----------- BORDER STATIONS
    override suspend fun getBorderStationOptions(): Flow<List<TrainBorderStationEntity>> {
        return trainBorderStationRepository.getAllTrainBorderStations()
    }


    // ----------- EVU ---------
    override suspend fun getEvuIdOptions(): Flow<List<EvuEntity>> {
        return evuRepository.getAllEvus()
    }

    // ---------- AUDITORS
    override suspend fun getAuditorOptions(): Flow<List<AuditorEntity>> {
        return auditorRepository.getAllAuditors()
    }

    // ---------- MEASURES
    override suspend fun getMeasuresOptions(): Flow<List<MeasuresEntity>> {
        return measuresRepository.getAllMeasures()
    }

// --------------- ERROR CODES

    override suspend fun getAllErrorCodes(): Flow<List<WagonErrorCodeState>> {
        return errorCatalogueRepository.getAllErrors().map { errorEntities ->
            errorEntities.toWagonErrorCodeStateList("DE") // Default to German, can be made configurable
        }
    }

    // ------------- WAGONS

    override suspend fun setSelectedWagon(train: TrainInfoState?, wagon: WagonDataState?) {
        throw Exception("Not yet implemented, used on WagonOverview, should only save ID")
    }



    // ACTUAL TRAIN AUDIT

    override suspend fun saveActualTrain(trainInfoState: TrainInfoState) {
        // Save the train audit entity
        val trainEntity = trainInfoState.toActiveTrainAuditEntity()
        activeTrainAuditRepository.upsertAudit(trainEntity)
        
        // Get the train audit ID (either the existing one or newly inserted)
        val savedAudit = activeTrainAuditRepository.getAuditByTrainId(trainInfoState.trainId)
        val trainAuditId = savedAudit?.id ?: return
        
        // Delete existing wagons for this train (cascade deletes errors too)
        activeWagonDataRepository.deleteWagonsByTrainAuditId(trainAuditId)
        
        // Save wagons if any exist
        if (trainInfoState.wagons.isNotEmpty()) {
            val wagonEntities = trainInfoState.wagons.map { wagonState ->
                wagonState.toActiveWagonDataEntity(trainAuditId)
            }
            activeWagonDataRepository.insertWagons(wagonEntities)
            
            // Get the inserted wagons with their IDs
            val insertedWagons = activeWagonDataRepository.getWagonsByTrainAuditId(trainAuditId).first()
            
            // Create a map of wagonNr -> wagon entity for quick lookup
            val wagonMap = insertedWagons.associateBy { it.wagonNr }
            
            // Save wagon errors - match by wagon number, not by index
            trainInfoState.wagons.forEach { wagonState ->
                if (wagonState.errors.isNotEmpty()) {
                    // Find the corresponding inserted wagon by wagon number
                    val insertedWagon = wagonMap[wagonState.wagonNr]
                    if (insertedWagon != null) {
                        val wagonId = insertedWagon.id
                        val errorEntities = wagonState.errors.map { errorState ->
                            errorState.toActiveWagonErrorEntity(wagonId)
                        }
                        errorEntities.forEach { errorEntity ->
                            activeWagonErrorRepository.insertError(errorEntity)
                        }
                    }
                }
            }
        }
    }
    
    override suspend fun getActiveTrainAuditByTrainId(trainId: String): TrainInfoState? {
        // Get the basic audit entity first
        val activeAudit = activeTrainAuditRepository.getAuditByTrainId(trainId)
        
        return if (activeAudit != null) {
            // Get the complete audit with wagons and errors
            val auditWithWagons = activeTrainAuditRepository.getAuditWithWagons(activeAudit.id)
            auditWithWagons?.toTrainInfoState()
        } else {
            null
        }
    }

    override suspend fun importFirstFile(file: File) {
        TODO("Not yet implemented")
    }

}