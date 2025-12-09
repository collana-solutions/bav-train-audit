package ch.collanasolutions.bavtrainaudit.data.service

import ch.collanasolutions.bavtrainaudit.ui.screens.state.TrainInfoState
import ch.collanasolutions.bavtrainaudit.ui.screens.state.WagonDataState
import ch.collanasolutions.bavtrainaudit.ui.screens.state.WagonErrorCodeState
import java.io.File

class DatabaseServiceImpl(
    //private val auditorRepository: AuditorRepository,
    // TODO: Add here all needed database repositories
) : DatabaseService {

    override suspend fun getAllTrains(): List<TrainInfoState> {
        throw Exception("Not yet implemented, gets all trains with all the information nested")
    }

    override suspend fun getSelectedTrain(): TrainInfoState? {
        throw Exception("Not yet implemented, gets current selected train")
    }

    override suspend fun setSelectedTrain(train: TrainInfoState?) {
        throw Exception("Not yet implemented, used to selected working train for inspection, should only save ID")
       // myRepository.saveTrainInfo(train.toDatabaseModel() )
    }

    override suspend fun upsertTrainList(trains: List<TrainInfoState>) {
        throw Exception("Not yet implemented, used to update train list when selected train updates")
    }

    override suspend fun deleteTrain(train: TrainInfoState) {
        throw Exception("Not yet implemented, used from TrainOverview")
    }

    override suspend fun setSelectedWagon(train: TrainInfoState?, wagon: WagonDataState?) {
        throw Exception("Not yet implemented, used on WagonOverview, should only save ID")
    }

    override suspend fun getAllErrorCodes(): List<WagonErrorCodeState> {
        throw Exception("Not yet implemented, should be used for WagonErrorScreen")
    }

    override suspend fun importFirstFile(file: File) {
        TODO("Not yet implemented")
    }

}