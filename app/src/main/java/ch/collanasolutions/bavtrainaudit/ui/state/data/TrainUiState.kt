// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.state.data

import ch.collanasolutions.bavtrainaudit.ui.state.enums.AppStatusType

data class TrainUiState(
    val loggedIn: Boolean = false,
    var status : AppStatusType = AppStatusType.NOT_OPEN,
    val userName: String = "",
    val userPsswd: String = "",
    val trainID: String = "",
    // TODO: wagonID
)
