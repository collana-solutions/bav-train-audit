package ch.collanasolutions.bavtrainaudit.ui.state.data

/**
 * Error code with RID-style code, type and description.
 */
data class WagonErrorCodeState(
    val code: String,
    val type: String,
    val description: String,
    val severity: String = "",
) {
    val completeName: String
        get() = "$code - $description"
}