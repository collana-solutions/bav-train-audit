// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.state.data

 open class ImportUiState {
    object Idle : ImportUiState()

    data class Loading(
        val message: String,
        val progress: Float // 0.0 to 1.0
    ) : ImportUiState()

    data class Success(
        val message: String,
        val itemCount: Int
    ) : ImportUiState()

    data class Error(
        val message: String
    ) : ImportUiState()

    data class DatabaseInfo(
        val errorCount: Int
    ) : ImportUiState()
}
