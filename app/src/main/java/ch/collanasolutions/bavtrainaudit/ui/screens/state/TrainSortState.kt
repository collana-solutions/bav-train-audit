package ch.collanasolutions.bavtrainaudit.ui.screens.state

data class TrainSortState(
    val field: TrainSortFieldType,
    val ascending: Boolean = true
)