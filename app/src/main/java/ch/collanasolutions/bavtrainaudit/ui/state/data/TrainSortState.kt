package ch.collanasolutions.bavtrainaudit.ui.state.data

import ch.collanasolutions.bavtrainaudit.ui.state.enums.TrainSortFieldType

data class TrainSortState(
    val field: TrainSortFieldType,
    val ascending: Boolean = true
)