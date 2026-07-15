// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.state.data

import java.util.Date

data class ImportFileItem(
    val id: String,
    val displayName: String,
    val fileExtension: String,
    val lastImportDate: Date?,
    val hasError: Boolean = false
)