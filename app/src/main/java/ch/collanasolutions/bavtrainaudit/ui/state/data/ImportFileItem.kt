package ch.collanasolutions.bavtrainaudit.ui.state.data

import java.util.Date

data class ImportFileItem(
    val id: String,
    val displayName: String,
    val fileExtension: String,
    val lastImportDate: Date?,
    val hasError: Boolean = false
)