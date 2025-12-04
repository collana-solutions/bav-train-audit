package ch.collanasolutions.bavtrainaudit.data.service

import ch.collanasolutions.bavtrainaudit.ui.screens.state.TrainInfoState
import ch.collanasolutions.bavtrainaudit.ui.screens.state.WagonDataState
import ch.collanasolutions.bavtrainaudit.ui.screens.state.WagonErrorCodeState

interface DatabaseService {

    // ---------- TRAINS ----------

    suspend fun getAllTrains(): List<TrainInfoState>

    suspend fun getSelectedTrain(): TrainInfoState?

    suspend fun setSelectedTrain(train : TrainInfoState?)

    suspend fun upsertTrainList(trains: List<TrainInfoState>)

    suspend fun deleteTrain(train: TrainInfoState)

    // ---------- WAGONS ----------

    suspend fun setSelectedWagon(train: TrainInfoState?, wagon: WagonDataState?)

    // ---------- ERROR CODES  ----------

    suspend fun getAllErrorCodes(): List<WagonErrorCodeState>
}