// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.state.data

import android.content.Context
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.ui.state.enums.WagonStatusColorType

data class WagonDataState(
    val wagonNr: String,
    val r: String = "",
    val tara: String,
    val weightNet: String,
    val weightBrute: String,
    val unoGs: String, // todo: same as WagonErrorEntry wagonUn ?
    val vkm: String = "",
    val numberOfRegisteredErrors: Int,
    val errors: List<WagonErrorEntryState>,
    val statusColor: WagonStatusColorType

) {
    /**
     * Returns the failure status as a localized string.
     * @param context Context needed to resolve string resources
     */
    fun hasFailure(context: Context): String {
        return when (statusColor) {
            WagonStatusColorType.ORANGE, WagonStatusColorType.YELLOW -> context.getString(R.string.wagon_failure_yes)
            WagonStatusColorType.GREEN -> context.getString(R.string.wagon_failure_no)
            WagonStatusColorType.GRAY -> context.getString(R.string.wagon_failure_not_present)
            else -> ""
        }
    }
}
