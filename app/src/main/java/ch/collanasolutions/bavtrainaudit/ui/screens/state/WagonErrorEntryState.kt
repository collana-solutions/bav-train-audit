package ch.collanasolutions.bavtrainaudit.ui.screens.state


/**
 * Single wagon error entry with the snapshot of the form at add time.
 */
data class WagonErrorEntryState(
    val carOwner: String,
    val wagonUn: String, // todo: same as WagonData unoGs ?
    val errorCode: WagonErrorCodeState,
    val comments: String,
)