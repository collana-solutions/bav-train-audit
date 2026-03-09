package ch.collanasolutions.bavtrainaudit.ui.state.enums

/**
 * Supported languages for the train audit PDF report.
 */
enum class TrainLanguage(val code: String) {
    DE("DE"),
    IT("IT"),
    FR("FR");

    companion object {
        /**
         * Returns the [TrainLanguage] matching [code], or [DE] as default.
         */
        fun fromCode(code: String?): TrainLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: DE
    }
}
