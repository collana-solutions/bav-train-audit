// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.navigation

import androidx.annotation.StringRes
import ch.collanasolutions.bavtrainaudit.R

/**
 * Navigation routes for the app
 */
enum class RoutesNav(
    @StringRes val titleRes: Int,
    val hasAppBar: Boolean
) {
    // TODO: CLEAN UNUSED ROUTES AND FILES
    Import(titleRes = R.string.route_import, false),
    Import2(titleRes = R.string.route_import, false),
    Import3(titleRes = R.string.route_import, true),
    TrainsOverview(titleRes = R.string.route_trains_overview, true),
    TrainDetail(titleRes = R.string.route_train_detail, true),
    TrainInfo(titleRes = R.string.route_train_information, hasAppBar = true),
    WagonErrors(titleRes = R.string.route_wagon_errors, hasAppBar = true),
    WagonOverview(titleRes = R.string.route_wagon_overview, hasAppBar = true),
    // Add more routes as needed
    // const val INSPECTION = "inspection"
    // const val WAGON_LIST = "wagon_list"
    // const val MASTER_DATA = "master_data"
}
