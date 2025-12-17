package ch.collanasolutions.bavtrainaudit.data.service

import ch.collanasolutions.bavtrainaudit.data.local.entities.ActiveTrainAuditEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.AuditorEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.EvuEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.MeasuresEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.TrainBorderStationEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.TrainStationEntity
import ch.collanasolutions.bavtrainaudit.data.repository.EvuRepository
import ch.collanasolutions.bavtrainaudit.ui.state.data.TrainInfoState
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonDataState
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonErrorCodeState
import kotlinx.coroutines.flow.Flow
import java.io.File

interface DatabaseService {

    // ---------- TRAINS ----------

    suspend fun getAllTrains(): Flow<List<TrainInfoState>>

    suspend fun getSelectedTrain(): TrainInfoState?

    suspend fun setSelectedTrain(train : TrainInfoState?)

    suspend fun upsertTrainList(trains: List<TrainInfoState>)

    suspend fun deleteTrain(train: TrainInfoState)

    suspend fun deleteTrainByTrainId(trainId: String)

    // ---------- STATIONS - BAHNHOEFE ---------

    suspend fun getStationOptions(): Flow<List<TrainStationEntity>>

    // ---------- BORDER STATIONS - GRENZEBAHNHOEFE ---------

    suspend fun getBorderStationOptions(): Flow<List<TrainBorderStationEntity>>

    // --------- EVU ------------------------

    suspend fun getEvuIdOptions(): Flow<List<EvuEntity>>

    // --------- AUDITORS
    suspend fun getAuditorOptions(): Flow<List<AuditorEntity>>

    // -------- MEASURES
    suspend fun getMeasuresOptions(): Flow<List<MeasuresEntity>>


    // ---------- WAGONS ----------

    suspend fun setSelectedWagon(train: TrainInfoState?, wagon: WagonDataState?)

    // ---------- ERROR CODES  ----------

    suspend fun getAllErrorCodes(): List<WagonErrorCodeState>

    // ---------- ACTUAL TRAIN AUDIT
    suspend fun saveActualTrain(activeTrainAuditEntity: ActiveTrainAuditEntity)
    
    suspend fun getActiveTrainAuditByTrainId(trainId: String): TrainInfoState?


    // todo: create methods to import files
    suspend fun importFirstFile(file: File)
}