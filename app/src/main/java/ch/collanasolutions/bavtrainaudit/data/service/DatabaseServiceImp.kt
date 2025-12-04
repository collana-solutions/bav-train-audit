package ch.collanasolutions.bavtrainaudit.data.service

import ch.collanasolutions.bavtrainaudit.ui.screens.state.TrainInfoState
import ch.collanasolutions.bavtrainaudit.ui.screens.state.WagonDataState
import ch.collanasolutions.bavtrainaudit.ui.screens.state.WagonErrorCodeState
import ch.collanasolutions.bavtrainaudit.ui.screens.state.WagonErrorEntryState


class DatabaseServiceImpl(
    //private val auditorRepository: AuditorRepository,
    // TODO: Add here all the database repositories
) : DatabaseService {

    override suspend fun getAllTrains(): List<TrainInfoState> {
        TODO("Not yet implemented")
    }

    override suspend fun getSelectedTrain(): TrainInfoState? {
        TODO("Not yet implemented")
    }

    override suspend fun getTrainById(trainId: String): TrainInfoState? {
        TODO("Not yet implemented")
    }

    override suspend fun upsertTrain(train: TrainInfoState) {
        TODO("Not yet implemented")
    }

    override suspend fun upsertTrainList(trains: List<TrainInfoState>) {
        TODO("Not yet implemented")
    }

    override suspend fun deleteTrain(trainId: String) {
        TODO("Not yet implemented")
    }

    override suspend fun getWagonsForTrain(trainId: String): List<WagonDataState> {
        TODO("Not yet implemented")
    }

    override suspend fun upsertWagon(trainId: String, wagon: WagonDataState) {
        TODO("Not yet implemented")
    }

    override suspend fun upsertWagonList(trainId: String, wagons: List<WagonDataState>) {
        TODO("Not yet implemented")
    }

    override suspend fun deleteWagon(trainId: String, wagonNr: String) {
        TODO("Not yet implemented")
    }

    override suspend fun getErrorsForWagon(
        trainId: String,
        wagonNr: String
    ): List<WagonErrorEntryState> {
        TODO("Not yet implemented")
    }

    override suspend fun addErrorToWagon(
        trainId: String,
        wagonNr: String,
        entry: WagonErrorEntryState
    ) {
        TODO("Not yet implemented")
    }

    override suspend fun removeErrorFromWagon(
        trainId: String,
        wagonNr: String,
        entry: WagonErrorEntryState
    ) {
        TODO("Not yet implemented")
    }

    override suspend fun getAllErrorCodes(): List<WagonErrorCodeState> {
        TODO("Not yet implemented")
    }

    override suspend fun upsertErrorCodes(errorCodes: List<WagonErrorCodeState>) {
        TODO("Not yet implemented")
    }

}