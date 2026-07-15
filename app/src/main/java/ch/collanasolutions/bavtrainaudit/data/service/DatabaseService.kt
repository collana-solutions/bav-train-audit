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

    suspend fun getEvuByAbreviation(abreviation: String): Flow<List<EvuEntity>>

    // --------- AUDITORS
    suspend fun getAuditorOptions(): Flow<List<AuditorEntity>>

    suspend fun getAuditorByCode(abkurzung: String): AuditorEntity?

    suspend fun getAuditorById(id: Int): AuditorEntity?

    // -------- MEASURES
    suspend fun getMeasuresOptions(): Flow<List<MeasuresEntity>>

    suspend fun getMeasureById(id: Int): MeasuresEntity?

    // ---------- ERROR CODES  ----------
    suspend fun getAllErrorCodes(): Flow<List<WagonErrorCodeState>>

    suspend fun getErrorCatalogueByCode(code: String): ErrorCatalogueEntity?


    // ---------- WAGONS ----------

    suspend fun setSelectedWagon(train: TrainInfoState?, wagon: WagonDataState?)


    // ---------- ACTUAL TRAIN AUDIT
    suspend fun saveActualTrain(trainInfoState: TrainInfoState)
    
    suspend fun getActiveTrainAuditByTrainId(trainId: String): TrainInfoState?


    // todo: create methods to import files
    suspend fun importFirstFile(file: File)
}