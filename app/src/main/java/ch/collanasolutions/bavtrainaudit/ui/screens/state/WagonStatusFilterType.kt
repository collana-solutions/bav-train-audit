package ch.collanasolutions.bavtrainaudit.ui.screens.state

import androidx.annotation.StringRes
import ch.collanasolutions.bavtrainaudit.R

enum class WagonStatusFilterType(
    @StringRes val labelRes: Int
) {
    ALL(R.string.wagon_filter_all),
    WITH_ERRORS(R.string.wagon_filter_with_errors),
    NO_ERRORS(R.string.wagon_filter_no_errors)
}