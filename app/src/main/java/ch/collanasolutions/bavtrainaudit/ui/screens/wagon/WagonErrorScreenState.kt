package ch.collanasolutions.bavtrainaudit.ui.screens.wagon

/**
 * Immutable state for the Wagon Error form.
 *
 * Single source of truth for all field values.
 * Use [copy] to update individual fields.
 */
data class WagonErrorScreenState(
    val carOwner: String = "",
    val wagonUn: String = "",
    val selectedErrorCode: WagonErrorCode? = null,
    val comments: String = "",
) {
    fun validate(): String? {
        if (carOwner.isBlank()) return "Car owner is required."
        return null
    }
}


/**
 * Single wagon error entry with the snapshot of the form at add time.
 *      * TODO: EXTRACT OR REPLACE WITH DATA PACKAGE
 */
data class WagonErrorEntry(
    val carOwner: String,
    val wagonUn: String,
    val errorCode: WagonErrorCode,
    val comments: String,
)

/**
 * Error code with RID-style code, type and description.
 *      * TODO: EXTRACT OR REPLACE WITH DATA PACKAGE
 */
data class WagonErrorCode(
    val code: String,
    val type: String,
    val description: String,
    val severity: String = "",
) {
    val completeName: String
        get() = "$code - $description"
}