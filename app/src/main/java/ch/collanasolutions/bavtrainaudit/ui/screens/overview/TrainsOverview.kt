package ch.collanasolutions.bavtrainaudit.ui.screens.overview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.ui.common.form.CustomField
import ch.collanasolutions.bavtrainaudit.ui.common.form.FormField
import ch.collanasolutions.bavtrainaudit.ui.screens.state.TrainSortState
import ch.collanasolutions.bavtrainaudit.ui.screens.state.TrainInfoState
import ch.collanasolutions.bavtrainaudit.ui.screens.state.TrainSortFieldType
import ch.collanasolutions.bavtrainaudit.ui.screens.state.TrainStatusType
import ch.collanasolutions.bavtrainaudit.ui.theme.BAVTrainAuditTheme

// Sample data for overview + preview
val sampleTrainsOverview: List<TrainInfoState> = listOf(
    TrainInfoState(
        trainNumber = 43099,
        trainId = "43099_041120250917",
        trainStartStation = "Kaan-Marienborn",
        trainEndStation = "Zabcice",
        trainDate = "20.10.2025 09:11",
        status = TrainStatusType.IN_PROGRESS,
        hasAlert = false,
        emailSent = true
    ),
    TrainInfoState(
        trainNumber = 43098,
        trainId = "43098_041120250917",
        trainStartStation = "Milano",
        trainEndStation = "Zürich HB",
        trainDate = "20.10.2025 09:11",
        status = TrainStatusType.IN_PROGRESS,
        hasAlert = false,
        emailSent = false
    ),
    TrainInfoState(
        trainNumber = 41022,
        trainId = "41022_041120250917",
        trainStartStation = "Basel SBB",
        trainEndStation = "Rotterdam",
        trainDate = "20.10.2025 09:11",
        status = TrainStatusType.COMPLETED,
        hasAlert = false,
        emailSent = false
    ),
    TrainInfoState(
        trainNumber = 41020,
        trainId = "41020_041120250917",
        trainStartStation = "Basel SBB",
        trainEndStation = "München",
        trainDate = "19.10.2025 09:50",
        status = TrainStatusType.SENT,
        hasAlert = false,
        emailSent = true
    ),
    TrainInfoState(
        trainNumber = 41323,
        trainId = "41323_041120250917",
        trainStartStation = "Bern SBB",
        trainEndStation = "Prague",
        trainDate = "19.10.2025 09:50",
        status = TrainStatusType.NOT_OPEN,
        hasAlert = false,
        emailSent = false
    ),
    TrainInfoState(
        trainNumber = 41042,
        trainId = "41042_041120250917",
        trainStartStation = "Alicante SBB",
        trainEndStation = "Granada",
        trainDate = "19.10.2025 09:50",
        status = TrainStatusType.NOT_OPEN,
        hasAlert = false,
        emailSent = false
    )
)

@Composable
fun TrainsOverview(
    onNavigateBack: () -> Unit = {},
    onTestItemClicked: (String, String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var sortState by remember { mutableStateOf<TrainSortState?>(null) }

    // Use shared sample data
    val sampleTrains = remember { sampleTrainsOverview }

    // Filter and sort trains
    val filteredTrains = remember(searchQuery, sortState, sampleTrains) {
        var trains = sampleTrains.filter { train ->
            val query = searchQuery.trim()
            if (query.isEmpty()) return@filter true

            train.trainNumber.toString().contains(query, ignoreCase = true) ||
                    train.trainId.contains(query, ignoreCase = true) ||
                    train.trainStartStation?.contains(query, ignoreCase = true) == true ||
                    train.trainEndStation?.contains(query, ignoreCase = true) == true
        }

        sortState?.let { sort ->
            trains = when (sort.field) {
                TrainSortFieldType.TRAIN_NUMBER -> trains.sortedBy { it.trainNumber }
                TrainSortFieldType.TRAIN_ID -> trains.sortedBy { it.trainId }
                TrainSortFieldType.FROM_STATION -> trains.sortedBy { it.trainStartStation }
                TrainSortFieldType.TO_STATION -> trains.sortedBy { it.trainEndStation }
                TrainSortFieldType.IMPORT_DATE -> trains.sortedBy { it.trainDate }
            }
            if (!sort.ascending) trains = trains.reversed()
        }
        trains
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        // Search Field
        CustomField(
            field = FormField.Text(
                key = "trainSearch",
                label = stringResource(R.string.train_info_train_number_label),
                value = searchQuery,
                enabled = true,
                required = false,
                outsideLabel = false,
                showSearch = true,
                maxWidth = 220.dp,
            ),
            onValueChange = { searchQuery = it },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
            )
        )
        Spacer(modifier = Modifier.height(4.dp))

        // Table header
        TrainTableHeader(
            sortState = sortState,
            onSort = { field ->
                sortState = if (sortState?.field == field) {
                    sortState?.copy(ascending = !sortState!!.ascending)
                } else {
                    TrainSortState(field, true)
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Train list
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(filteredTrains) { index, train ->
                TrainTableItem(
                    train = train,
                    onOpen = {
                        // Navigate to train detail
                        // temporarily we call error Wagon screen with trainNr and WagonNr
                        onTestItemClicked("12345", "67890")
                    },
                    onDelete = {
                        // Delete train
                    },
                    isEvenRow = index % 2 == 0
                )
            }
        }
    }
}

@Preview(
    showBackground = true,
    widthDp = 1200,
    heightDp = 800,
    name = "TrainsOverview Preview"
)
@Composable
private fun TrainsOverviewPreview() {
    BAVTrainAuditTheme {
        Surface {
            TrainsOverview(
                onNavigateBack = {},
                onTestItemClicked = { _, _ -> }
            )
        }
    }
}