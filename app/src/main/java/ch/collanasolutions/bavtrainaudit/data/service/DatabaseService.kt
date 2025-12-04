package ch.collanasolutions.bavtrainaudit.data.service

import ch.collanasolutions.bavtrainaudit.ui.screens.state.TrainInfoState
import ch.collanasolutions.bavtrainaudit.ui.screens.state.WagonDataState
import ch.collanasolutions.bavtrainaudit.ui.screens.state.WagonErrorCodeState
import ch.collanasolutions.bavtrainaudit.ui.screens.state.WagonErrorEntryState

interface DatabaseService {

    // ---------- TRAINS ----------

    suspend fun getAllTrains(): List<TrainInfoState>

    suspend fun getSelectedTrain(): TrainInfoState?

    suspend fun getTrainById(trainId: String): TrainInfoState?

    suspend fun upsertTrain(train: TrainInfoState)

    suspend fun upsertTrainList(trains: List<TrainInfoState>)

    suspend fun deleteTrain(trainId: String)


    // ---------- WAGONS ----------

    suspend fun getWagonsForTrain(trainId: String): List<WagonDataState>

    suspend fun upsertWagon(trainId: String, wagon: WagonDataState)

    suspend fun upsertWagonList(trainId: String, wagons: List<WagonDataState>)

    suspend fun deleteWagon(trainId: String, wagonNr: String)


    // ---------- WAGON ERRORS  ----------

    suspend fun getErrorsForWagon(trainId: String, wagonNr: String): List<WagonErrorEntryState>

    suspend fun addErrorToWagon(trainId: String, wagonNr: String, entry: WagonErrorEntryState)

    suspend fun removeErrorFromWagon(trainId: String, wagonNr: String, entry: WagonErrorEntryState)


    // ---------- ERROR CODES  ----------

    suspend fun getAllErrorCodes(): List<WagonErrorCodeState>

    suspend fun upsertErrorCodes(errorCodes: List<WagonErrorCodeState>)
}