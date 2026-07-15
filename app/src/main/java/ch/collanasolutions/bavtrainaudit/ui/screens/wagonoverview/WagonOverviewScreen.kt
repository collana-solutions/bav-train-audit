// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.screens.wagonoverview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.ui.common.form.CustomField
import ch.collanasolutions.bavtrainaudit.ui.common.form.FormField
import ch.collanasolutions.bavtrainaudit.ui.navigation.RoutesNav
import ch.collanasolutions.bavtrainaudit.ui.screens.wagonoverview.composables.*
import ch.collanasolutions.bavtrainaudit.ui.state.data.TrainInfoState
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonDataState
import ch.collanasolutions.bavtrainaudit.ui.state.enums.WagonStatusColorType
import ch.collanasolutions.bavtrainaudit.ui.state.enums.WagonStatusFilterType
import ch.collanasolutions.bavtrainaudit.ui.state.viewmodels.MainViewModel
import ch.collanasolutions.bavtrainaudit.ui.theme.BAVTrainAuditTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun WagonOverviewScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier,
    onNavigate: (String) -> Unit = {}
) {
    // ---------- VARIABLES ----------

    // From ViewModel
    val trainInfo by viewModel.selectedTrain.collectAsState()

    val context = LocalContext.current

    // Header editable state
    var isTrainInfoHeaderEnabled by remember { mutableStateOf(false) }

    // Filters (stored in ViewModel to survive navigation to WagonErrorScreen)
    val searchQuery by viewModel.wagonSearchQuery.collectAsState()
    val selectedStatus by viewModel.wagonSelectedStatus.collectAsState()

    // Filtered wagons
    val filteredWagons: List<WagonDataState> = trainInfo!!.wagons.filter { wagon: WagonDataState ->
        val matchesSearch = wagon.wagonNr.replace(" ", "").contains(searchQuery.replace(" ", ""), ignoreCase = true)
        val matchesStatus = when (selectedStatus) {
            WagonStatusFilterType.ALL -> true
            WagonStatusFilterType.WITH_ERRORS -> wagon.statusColor == WagonStatusColorType.ORANGE || wagon.statusColor == WagonStatusColorType.YELLOW
            WagonStatusFilterType.NO_ERRORS -> wagon.statusColor == WagonStatusColorType.GREEN
            WagonStatusFilterType.OPEN -> wagon.statusColor == WagonStatusColorType.NONE
            WagonStatusFilterType.NOT_PRESENT -> wagon.statusColor == WagonStatusColorType.GRAY

            //WagonStatusFilterType.WITH_ERRORS -> wagon.numberOfRegisteredErrors > 0
            //WagonStatusFilterType.NO_ERRORS -> wagon.numberOfRegisteredErrors == 0
        }
        matchesSearch && matchesStatus
    }

    // Stats (exclude wagons with wagonNr == "0" which is the train record)
    val countableWagons = trainInfo!!.wagons.filter { it.wagonNr != "0" }
    val totalWagons = countableWagons.count { it.statusColor != WagonStatusColorType.GRAY }
    var wagonsWithErrors = 0
    var totalErrors = 0
    countableWagons.forEach { wagon: WagonDataState ->
        val errorCount = wagon.errors.size
        if (errorCount > 0) wagonsWithErrors++
        totalErrors += errorCount
    }

    val countableNotThereWagons = trainInfo!!.wagons.filter { it.wagonNr != "0" }
    var totalNotThere = 0
    countableNotThereWagons.forEach { wagon: WagonDataState ->
        val notThereCount = wagon.statusColor == WagonStatusColorType.GRAY
        if (notThereCount) totalNotThere++
    }


    // ---------- ACTIONS ----------

    fun onWagonAddErrorOrErrorClick(wagon: WagonDataState) {
        viewModel.selectWagon(wagon)
        onNavigate(RoutesNav.WagonErrors.name)
    }

    fun onWagonOkClick(wagon: WagonDataState) {
        viewModel.selectWagon(wagon)
        viewModel.changeWagonColorStatus(WagonStatusColorType.GREEN)
    }

    fun onWagonOkLongClick(wagon: WagonDataState) {
        viewModel.selectWagon(wagon)
        // Revert the status back to NONE (or original state)
        viewModel.changeWagonColorStatus(WagonStatusColorType.NONE)
    }

    fun onWagonNichtDaClick(wagon: WagonDataState) {
        viewModel.selectWagon(wagon)
        viewModel.changeWagonColorStatus(WagonStatusColorType.GRAY)
    }

    fun onWagonNichtDaLongClick(wagon: WagonDataState) {
        viewModel.selectWagon(wagon)
        viewModel.changeWagonColorStatus(WagonStatusColorType.NONE)
    }

    fun onUpdateHeaderTrainInfo(trainInfoUpdated: TrainInfoState) {
        viewModel.updateSelectedTrain(trainInfoUpdated)
    }

    // ---------- UI ----------

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Train info header
        TrainInfoHeader(
            trainInfo = trainInfo!!,
            enabled = isTrainInfoHeaderEnabled,
            onEditClick = {
                /*navigate back to trainInfo screen*/
                onNavigate(RoutesNav.TrainInfo.name)
            }, //{ isTrainInfoHeaderEnabled = !isTrainInfoHeaderEnabled },
            onTrainInfoChanged = ::onUpdateHeaderTrainInfo,
        )

        // Search and filter row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Search field
            CustomField(
                field = FormField.Text(
                    key = "wagonSearch",
                    label = stringResource(R.string.wagon_overview_search_label),
                    value = searchQuery,
                    enabled = true,
                    required = false,
                    outsideLabel = false,
                    showSearch = true,
                    maxWidth = 220.dp,
                ),
                onValueChange = { viewModel.setWagonSearchQuery(it) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                )
            )

            // Status dropdown
            CustomField(
                field = FormField.Select(
                    key = "status",
                    label = stringResource(R.string.wagon_overview_status_label),
                    value = selectedStatus,
                    required = false,
                    outsideLabel = false,
                    options = WagonStatusFilterType.entries,
                    maxWidth = 250.dp,
                    optionLabel = { status -> context.getString(status.labelRes) },
                ),
                onValueChange = { newValue -> newValue?.let { viewModel.setWagonSelectedStatus(it) } },
            )

            // Stats: wagons with errors
            Text(
                text = stringResource(
                    R.string.wagon_overview_stats_wagons_with_errors,
                    wagonsWithErrors,
                    totalWagons
                ),
                fontSize = 14.sp,
                color = Color.Black
            )

            // Stats: total errors
            Text(
                text = stringResource(
                    R.string.wagon_overview_stats_total_errors,
                    totalErrors
                ),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            //Stats: not there counts shows only if > 0
            Text(
                text = stringResource(
                    R.string.wagon_overview_stats_total_notthere,
                    totalNotThere
                ),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Red
            )

        }

        // Wagon list
        if (filteredWagons.isNotEmpty()) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(filteredWagons) { _: Int, wagon: WagonDataState ->
                    WagonItem(
                        wagon = wagon,
                        trainNumber = trainInfo!!.trainNumber,
                        onOkClick = { onWagonOkClick(wagon) },
                        onOkLongClick = { onWagonOkLongClick(wagon) },
                        onNichtDaClick = { onWagonNichtDaClick(wagon) },
                        onNichtDaLongClick = { onWagonNichtDaLongClick(wagon) },
                        onAddErrorClick = { onWagonAddErrorOrErrorClick(wagon) }
                    )
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                Text(
                    text = stringResource(R.string.wagon_overview_no_matches),
                    color = Color.Red,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 20.dp)
                )
            }
        }
    }
}

/**
 * Preview for [WagonOverviewScreen].
 */
@Preview(
    showBackground = true,
    widthDp = 1200,
    heightDp = 800,
    name = "WagonOverviewScreen Preview"
)
@Composable
fun WagonOverviewScreenPreview() {
    BAVTrainAuditTheme {
        //WagonOverviewScreen()
    }
}