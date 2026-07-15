// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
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
import timber.log.Timber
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

    override suspend fun getEvuByAbreviation(abreviation: String): Flow<List<EvuEntity>> {
        return evuRepository.getEvuByAbbreviation(abreviation)
    }


    // ---------- AUDITORS
    override suspend fun getAuditorOptions(): Flow<List<AuditorEntity>> {
        return auditorRepository.getAllAuditors()
    }

    override suspend fun getAuditorByCode(abkurzung: String): AuditorEntity? {
        return auditorRepository.getAuditorByAbkurzung(abkurzung)
    }

    override suspend fun getAuditorById(id: Int): AuditorEntity? {
        return auditorRepository.getAuditorById(id)
    }

    // ---------- MEASURES
    override suspend fun getMeasuresOptions(): Flow<List<MeasuresEntity>> {
        return measuresRepository.getAllMeasures()
    }

    override suspend fun getMeasureById(id: Int): MeasuresEntity? {
        return measuresRepository.getMeasureById(id)
    }

// --------------- ERROR CODES

    override suspend fun getAllErrorCodes(): Flow<List<WagonErrorCodeState>> {
        return errorCatalogueRepository.getAllErrors().map { errorEntities ->
            errorEntities.toWagonErrorCodeStateList("DE") // Default to German, can be made configurable
        }
    }

    override suspend fun getErrorCatalogueByCode(code: String): ErrorCatalogueEntity? {
        return errorCatalogueRepository.getErrorByCode(code)
    }

    // ------------- WAGONS

    override suspend fun setSelectedWagon(train: TrainInfoState?, wagon: WagonDataState?) {
        throw Exception("Not yet implemented, used on WagonOverview, should only save ID")
    }



    // ACTUAL TRAIN AUDIT

    override suspend fun saveActualTrain(trainInfoState: TrainInfoState) {
        Timber.d("saveActualTrain: Starting save for train ${trainInfoState.trainId} with ${trainInfoState.wagons.size} wagons")
        
        // Save the train audit entity
        val trainEntity = trainInfoState.toActiveTrainAuditEntity()
        activeTrainAuditRepository.upsertAudit(trainEntity)
        
        // Get the train audit ID (either the existing one or newly inserted)
        val savedAudit = activeTrainAuditRepository.getAuditByTrainId(trainInfoState.trainId)
        val trainAuditId = savedAudit?.id ?: return
        
        Timber.d("saveActualTrain: Train audit ID = $trainAuditId")
        
        // Get existing wagons to preserve their IDs
        val existingWagons = activeWagonDataRepository.getWagonsByTrainAuditId(trainAuditId).first()
        val existingWagonsMap = existingWagons.associateBy { it.wagonNr }
        
        Timber.d("saveActualTrain: Found ${existingWagons.size} existing wagons")
        
        // Add special wagon with wagon_nr = "0" if not already present
        val wagonsWithSpecial = if (trainInfoState.wagons.none { it.wagonNr == "0" }) {
            val specialWagon = WagonDataState(
                wagonNr = "0",
                r = "",
                tara = "",
                weightNet = "",
                weightBrute = "",
                unoGs = "",
                vkm = "",
                numberOfRegisteredErrors = 0,
                errors = emptyList(),
                statusColor = ch.collanasolutions.bavtrainaudit.ui.state.enums.WagonStatusColorType.NONE
            )
            listOf(specialWagon) + trainInfoState.wagons
        } else {
            trainInfoState.wagons
        }
        
        // Track which wagon numbers are in the new state
        val newWagonNumbers = wagonsWithSpecial.map { it.wagonNr }.toSet()
        
        // Delete wagons that are no longer in the train (cascade deletes their errors)
        existingWagons.forEach { existingWagon ->
            if (existingWagon.wagonNr !in newWagonNumbers) {
                activeWagonDataRepository.deleteWagon(existingWagon)
            }
        }
        
        // Process wagons: update existing ones or insert new ones
        if (wagonsWithSpecial.isNotEmpty()) {
            val wagonIdMap = mutableMapOf<String, Long>() // wagonNr -> wagonId
            var updateCount = 0
            var insertCount = 0
            
            wagonsWithSpecial.forEach { wagonState ->
                val existingWagon = existingWagonsMap[wagonState.wagonNr]
                
                if (existingWagon != null) {
                    // Update existing wagon (preserves ID and cascade-protected errors)
                    val updatedWagon = wagonState.toActiveWagonDataEntity(trainAuditId, id = existingWagon.id)
                    activeWagonDataRepository.updateWagon(updatedWagon)
                    wagonIdMap[wagonState.wagonNr] = existingWagon.id
                    updateCount++
                    
                    // Delete old errors for this wagon before inserting new ones
                    activeWagonErrorRepository.deleteErrorsByWagonId(existingWagon.id)
                } else {
                    // Insert new wagon
                    val newWagon = wagonState.toActiveWagonDataEntity(trainAuditId)
                    val insertedId = activeWagonDataRepository.insertWagon(newWagon)
                    wagonIdMap[wagonState.wagonNr] = insertedId
                    insertCount++
                }
            }
            
            Timber.d("saveActualTrain: Updated $updateCount wagons, inserted $insertCount new wagons")
            
            // Now save all errors with the correct wagon IDs
            var totalErrors = 0
            wagonsWithSpecial.forEach { wagonState ->
                if (wagonState.errors.isNotEmpty()) {
                    val wagonId = wagonIdMap[wagonState.wagonNr]
                    if (wagonId != null) {
                        val errorEntities = wagonState.errors.map { errorState ->
                            errorState.toActiveWagonErrorEntity(wagonId)
                        }
                        errorEntities.forEach { errorEntity ->
                            activeWagonErrorRepository.insertError(errorEntity)
                        }
                        totalErrors += errorEntities.size
                    }
                }
            }
            
            Timber.d("saveActualTrain: Inserted $totalErrors errors for all wagons")
        }
        
        Timber.d("saveActualTrain: Completed successfully for train ${trainInfoState.trainId}")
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