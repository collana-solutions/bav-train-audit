package ch.collanasolutions.bavtrainaudit.ui.screens.state

data class WagonDataState(
    val wagonNr: String,
    val tara: String,
    val weightNet: String,
    val weightBrute: String,
    val unoGs: String, // todo: same as WagonErrorEntry wagonUn ?
    val numberOfRegisteredErrors: Int,
    val errors: List<WagonErrorEntryState>,
    val statusColor: WagonStatusColorType
)