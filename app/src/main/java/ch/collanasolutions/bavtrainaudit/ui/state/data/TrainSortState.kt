// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.state.data

import ch.collanasolutions.bavtrainaudit.ui.state.enums.TrainSortFieldType

data class TrainSortState(
    val field: TrainSortFieldType,
    val ascending: Boolean = true
)