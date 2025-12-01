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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ch.collanasolutions.bavtrainaudit.ui.common.form.CustomField
import ch.collanasolutions.bavtrainaudit.ui.common.form.FormField
import ch.collanasolutions.bavtrainaudit.ui.screens.state.TrainInfoState
import ch.collanasolutions.bavtrainaudit.ui.screens.state.WagonDataState
import ch.collanasolutions.bavtrainaudit.ui.screens.state.WagonErrorCodeState
import ch.collanasolutions.bavtrainaudit.ui.screens.state.WagonErrorEntryState
import ch.collanasolutions.bavtrainaudit.ui.screens.state.WagonStatusColorType
import ch.collanasolutions.bavtrainaudit.ui.screens.state.WagonStatusFilterType
import ch.collanasolutions.bavtrainaudit.ui.theme.BAVTrainAuditTheme

// Sample data for preview / initial state TODO DELETE
var trainInfoSampleData =
    TrainInfoState(
        wagons = listOf(
            WagonDataState(
                wagonNr = "3385 4506 2014",
                tara = "22",
                weightNet = "59.52",
                weightBrute = "81.85",
                unoGs = "33/1170",
                numberOfRegisteredErrors = 0,
                errors = emptyList(),
                statusColor = WagonStatusColorType.GREEN
            ),
            WagonDataState(
                wagonNr = "3385 4506 2001",
                tara = "22",
                weightNet = "59.52",
                weightBrute = "81.85",
                unoGs = "33/1170",
                numberOfRegisteredErrors = 2,
                errors = listOf(
                    WagonErrorEntryState(
                        errorCode = WagonErrorCodeState(
                            code = "1.3.1.1",
                            type = "Radreifen / Teile des Vollrades:",
                            description = "Breite: > 139 mm, <140 mm\n*Vorhandensein einer Überwalzung",
                            severity = "M) Meldung an EVU /zu untersuchen"
                        ),
                        carOwner = "",
                        wagonUn = "",
                        comments = "",
                    ),
                    WagonErrorEntryState(
                        errorCode = WagonErrorCodeState(
                            code = "3.3.3.3",
                            type = "Radreifen / Teile des Vollrades:",
                            description = "Breite: > 139 mm, <140 mm\n*Vorhandensein einer Überwalzung",
                            severity = "M) Meldung an EVU /zu untersuchen"
                        ),
                        carOwner = "",
                        wagonUn = "",
                        comments = "",
                    )
                ),
                statusColor = WagonStatusColorType.YELLOW
            ),
            WagonDataState(
                wagonNr = "3385 4506 2067",
                tara = "22",
                weightNet = "59.52",
                weightBrute = "81.85",
                unoGs = "33/1170",
                numberOfRegisteredErrors = 6,
                errors = listOf(
                    WagonErrorEntryState(
                        errorCode = WagonErrorCodeState(
                            code = "1.3.1.1",
                            type = "Radreifen / Teile des Vollrades:",
                            description = "Breite: > 139 mm, <140 mm\n*Vorhandensein einer Überwalzung",
                            severity = "M) Meldung an EVU /zu untersuchen"
                        ),
                        carOwner = "",
                        wagonUn = "",
                        comments = "",
                    ),
                    WagonErrorEntryState(
                        errorCode = WagonErrorCodeState(
                            code = "3.3.3.3",
                            type = "Radreifen / Teile des Vollrades:",
                            description = "Breite: > 139 mm, <140 mm\n*Vorhandensein einer Überwalzung",
                            severity = "M) Meldung an EVU /zu untersuchen"
                        ),
                        carOwner = "",
                        wagonUn = "",
                        comments = "",
                    ),
                    WagonErrorEntryState(
                        errorCode = WagonErrorCodeState(
                            code = "6.6.6.6",
                            type = "Radreifen / Teile des Vollrades:",
                            description = "Breite: > 139 mm, <140 mm\n*Vorhandensein einer Überwalzung",
                            severity = "M) Meldung an EVU /zu untersuchen"
                        ),
                        carOwner = "",
                        wagonUn = "",
                        comments = "",
                    ),
                    WagonErrorEntryState(
                        errorCode = WagonErrorCodeState(
                            code = "6.6.6.6",
                            type = "Radreifen / Teile des Vollrades:",
                            description = "Breite: > 139 mm, <140 mm\n*Vorhandensein einer Überwalzung",
                            severity = "M) Meldung an EVU /zu untersuchen"
                        ),
                        carOwner = "",
                        wagonUn = "",
                        comments = "",
                    ),
                    WagonErrorEntryState(
                        errorCode = WagonErrorCodeState(
                            code = "6.6.6.6",
                            type = "Radreifen / Teile des Vollrades:",
                            description = "Breite: > 139 mm, <140 mm\n*Vorhandensein einer Überwalzung",
                            severity = "M) Meldung an EVU /zu untersuchen"
                        ),
                        carOwner = "",
                        wagonUn = "",
                        comments = "",
                    )
                ),
                statusColor = WagonStatusColorType.YELLOW
            ),
            WagonDataState(
                wagonNr = "3385 4506 2066",
                tara = "22",
                weightNet = "59.52",
                weightBrute = "81.85",
                unoGs = "33/1170",
                numberOfRegisteredErrors = 0,
                errors = emptyList(),
                statusColor = WagonStatusColorType.GREEN
            ),
        ),
    )

@Composable
fun WagonOverviewScreen(
    modifier: Modifier = Modifier,
    onNavigate: (String) -> Unit = {},
) {
    fun onWagonOkClick(wagon: WagonDataState) {
        // TODO: Validate and change State of the Wagon
    }

    fun onWagonAddErrorOrErrorClick(wagon: WagonDataState) {
        // TODO: Navigate to WagonErrorScreen
    }

    // Sample data for preview / initial state - TODO: Should come from ViewModel
    var trainInfo = remember { trainInfoSampleData }
    val context = LocalContext.current
    val isTrainInfoHeaderEnabled = remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf(WagonStatusFilterType.ALL) }
    val filteredWagons: List<WagonDataState> = trainInfo.wagons.filter { wagon: WagonDataState ->
        val matchesSearch = wagon.wagonNr.contains(searchQuery, ignoreCase = true)
        val matchesStatus = when (selectedStatus) {
            WagonStatusFilterType.ALL -> true
            WagonStatusFilterType.WITH_ERRORS -> wagon.numberOfRegisteredErrors > 0
            WagonStatusFilterType.NO_ERRORS -> wagon.numberOfRegisteredErrors == 0
        }
        matchesSearch && matchesStatus
    }
    val totalWagons = trainInfo.wagons.size
    var wagonsWithErrors = 0
    var totalErrors = 0
    trainInfo.wagons.forEach { wagon: WagonDataState ->
        val errorCount = wagon.errors.size
        if (errorCount > 0) wagonsWithErrors++
        totalErrors += errorCount
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Train Info Card
        TrainInfoHeader(
            trainInfo = trainInfo,
            enabled = isTrainInfoHeaderEnabled.value,
            onEditClick = { isTrainInfoHeaderEnabled.value = !isTrainInfoHeaderEnabled.value },
            onTrainInfoChanged = { updatedTrainInfo -> trainInfo = updatedTrainInfo }
        )

        // Search and Filter Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Search Field
            CustomField(
                field = FormField.Text(
                    key = "wagonSearch",
                    label = "Wagennr.",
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

            // Status Dropdown
            CustomField(
                field = FormField.Select(
                    key = "status",
                    label = "Status",
                    value = selectedStatus,
                    required = false,
                    outsideLabel = false,
                    options = WagonStatusFilterType.entries,
                    maxWidth = 250.dp,
                    optionLabel = { status -> context.getString(status.labelRes) },
                ),
                onValueChange = { it?.let { selectedStatus = it } },
            )

            // Stats
            Text(
                text = "Anzahl wagen mit Fehler  $wagonsWithErrors / $totalWagons",
                fontSize = 14.sp,
                color = Color.Black
            )

            Text(
                text = "Fehler Total  $totalErrors",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }

        // Wagon List
        if (filteredWagons.isNotEmpty()) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(filteredWagons) { index: Int, wagon: WagonDataState ->
                    WagonItem(
                        wagon = wagon,
                        onOkClick = { onWagonOkClick(wagon) },
                        onAddErrorClick = { onWagonAddErrorOrErrorClick(wagon) }
                    )
                }
            }
        } else Box(modifier = Modifier.fillMaxSize()) {
            Text(
                "No Coincidences",
                color = Color.Red,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 20.dp)
            )
        }
    }
}


/**
 * Preview for [WagonOverviewScreen].
 *
 * Uses the same sample data defined inside the composable and renders
 * the full screen inside the app theme.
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
        WagonOverviewScreen()
    }
}