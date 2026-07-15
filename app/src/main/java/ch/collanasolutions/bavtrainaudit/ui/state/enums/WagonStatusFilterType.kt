// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.state.enums

import androidx.annotation.StringRes
import ch.collanasolutions.bavtrainaudit.R

enum class WagonStatusFilterType(
    @StringRes val labelRes: Int
) {
    ALL(R.string.wagon_filter_all),
    WITH_ERRORS(R.string.wagon_filter_with_errors),
    NO_ERRORS(R.string.wagon_filter_no_errors),
    OPEN(R.string.wagon_filter_open),
    NOT_PRESENT(R.string.wagon_filter_not_present)
}