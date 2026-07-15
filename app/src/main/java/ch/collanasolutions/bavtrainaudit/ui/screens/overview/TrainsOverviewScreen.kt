// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import ch.collanasolutions.bavtrainaudit.ui.common.dialog.BasicDialog
import ch.collanasolutions.bavtrainaudit.ui.common.dialog.EmailDialog
import ch.collanasolutions.bavtrainaudit.ui.common.dialog.ErrorTabDialog
import ch.collanasolutions.bavtrainaudit.ui.common.dialog.ReportCreationDialog
import ch.collanasolutions.bavtrainaudit.ui.common.form.CustomField
import ch.collanasolutions.bavtrainaudit.ui.common.form.FormField
import ch.collanasolutions.bavtrainaudit.ui.screens.overview.composables.*
import ch.collanasolutions.bavtrainaudit.ui.state.data.TrainInfoState
import ch.collanasolutions.bavtrainaudit.ui.state.enums.TrainSortFieldType
import ch.collanasolutions.bavtrainaudit.ui.state.data.TrainSortState
import ch.collanasolutions.bavtrainaudit.ui.state.viewmodels.MainViewModel
import ch.collanasolutions.bavtrainaudit.ui.theme.BAVTrainAuditTheme
import org.koin.androidx.compose.koinViewModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun TrainsOverviewScreen(
    viewModel: MainViewModel = koinViewModel(),
    onOpenTrain: () -> Unit
) {
    // ---------- VARIABLES ----------

    //Collect as state the Train Data
    //val trainData by viewModel.trainData.collectAsState()

    // UI state
    var searchQuery by remember { mutableStateOf("") }
    var sortState by remember { mutableStateOf<TrainSortState?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showEmailDialog by remember { mutableStateOf(false) }
    var showWagonErrorsDialog by remember { mutableStateOf(false) }
    var showCreatingReportDialog by remember { mutableStateOf(false) }
    var emailWithConfirmation by remember { mutableStateOf(true) }

    // ViewModel state
    val allTrains by viewModel.allTrains.collectAsState()
    val selectedTrain by viewModel.selectedTrain.collectAsState()
    val pdfState by viewModel.pdfGenerationState.collectAsState()
    val csvState by viewModel.csvExportState.collectAsState()

    //date formatter to sort date in correct order while already as string
    val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")

    // Filtered and sorted trains (no remember: always derived from latest state)
    val filteredTrains: List<TrainInfoState> = run {
        val query = searchQuery.trim()
        var trains = if (query.isEmpty()) {
            allTrains
        } else {
            allTrains.filter { train ->
                train.trainNumber.toString().contains(query, ignoreCase = true) ||
                        train.trainId.contains(query, ignoreCase = true) ||
                        train.trainStartStation?.contains(query, ignoreCase = true) == true ||
                        train.trainEndStation?.contains(query, ignoreCase = true) == true
            }
        }

        sortState?.let { sort ->
            trains = when (sort.field) {
                TrainSortFieldType.TRAIN_NUMBER -> trains.sortedBy { it.trainNumber }
                TrainSortFieldType.TRAIN_ID -> trains.sortedBy { it.trainId }
                TrainSortFieldType.FROM_STATION -> trains.sortedBy { it.trainStartStation }
                TrainSortFieldType.TO_STATION -> trains.sortedBy { it.trainEndStation }
                TrainSortFieldType.IMPORT_DATE -> trains.sortedBy { LocalDateTime.parse(it.importDate, formatter)  }
            }
            if (!sort.ascending) {
                trains = trains.reversed()
            }
        }

        trains
    }

    // ---------- ACTIONS ----------

    fun onSortTrainsByField(field: TrainSortFieldType) {
        // Toggle ascending/descending if already selected
        sortState = if (sortState?.field == field) {
            sortState?.copy(ascending = !sortState!!.ascending)
        } else {
            TrainSortState(field, true)
        }
    }

    fun onTrainOpenClickNavigate(train: TrainInfoState) {
        viewModel.selectTrain(train)
        onOpenTrain()
    }

    fun onTrainDeleteClickOpenDeleteDialog(train: TrainInfoState) {
        viewModel.selectTrain(train)
        showDeleteDialog = true
    }

    fun onTrainErrorBadgeClickOpenTabDialog(train: TrainInfoState) {
        viewModel.selectTrain(train)
        showWagonErrorsDialog = true
    }

    fun onTrainEmailSentClickDialog(train: TrainInfoState) {
        viewModel.selectTrain(train)
        showEmailDialog = true
    }


    // ---------- UI ----------

    //CREATING REPORT DIALOG
    ReportCreationDialog(
        visible = showCreatingReportDialog,
        icon = Icons.Default.CreateNewFolder,
        onDismiss = { showCreatingReportDialog = false },
        title = stringResource(R.string.dialog_create_pdf_title),
        text = selectedTrain?.let {
            stringResource(R.string.dialog_create_pdf_message)
        } ?: "Error: No train selected",
        pdfState = pdfState,
        csvState = csvState,
        cancelText = stringResource(R.string.cancel),
    )


    //EMAIL DIALOG
    EmailDialog(
        visible = showEmailDialog,
        icon = Icons.Default.Email,
        onDismiss = { showEmailDialog = false },
        title = stringResource(R.string.dialog_email_send_title),
        text = selectedTrain?.let {
            stringResource(R.string.dialog_email_send_message)
        } ?: "Error: No train selected",
        confirmText = stringResource(R.string.send),
        cancelText = stringResource(R.string.cancel),
        withConfirmation = emailWithConfirmation,
        onWithConfirmationChange = { emailWithConfirmation = it },
        onConfirm = {
            showEmailDialog = false
            showCreatingReportDialog = true
            selectedTrain?.let { viewModel.sendEmailandCreatePDFreport(it, emailWithConfirmation) }
        }
    )


    //DELETE DIALOG
    BasicDialog(
        visible = showDeleteDialog,
        onDismiss = { showDeleteDialog = false },
        title = stringResource(R.string.dialog_delete_train_title),
        text = selectedTrain?.let {
            stringResource(R.string.dialog_delete_train_message, it.trainNumber.toString(), it.trainId)
        } ?: "Error: No train selected",
        confirmText = stringResource(R.string.delete),
        cancelText = stringResource(R.string.cancel),
        onConfirm = {
            showDeleteDialog = false
            selectedTrain?.let { viewModel.deleteTrain(it) }
        },
    )

    if (showWagonErrorsDialog && selectedTrain != null) {
        ErrorTabDialog(
            visible = true,
            title = stringResource(R.string.detected_wagon_errors),
            wagons = selectedTrain!!.wagons.filter { it.errors.isNotEmpty() },
            onCancel = {
                showWagonErrorsDialog = false
                viewModel.selectTrain(null)
            },
            onConfirm = {
                showWagonErrorsDialog = false
                viewModel.selectTrain(null)
            },
            onDismiss = {
                showWagonErrorsDialog = false
                viewModel.selectTrain(null)
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        // Search field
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
            onSort = ::onSortTrainsByField
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Train list
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(filteredTrains) { index, train ->
                TrainTableItem(
                    train = train,
                    onOpen = { onTrainOpenClickNavigate(train) },
                    onDelete = { onTrainDeleteClickOpenDeleteDialog(train) },
                    onEmail = { onTrainEmailSentClickDialog(train) },
                    onOpenErrors = { onTrainErrorBadgeClickOpenTabDialog(train) },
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
            TrainsOverviewScreen(
                onOpenTrain = { }
            )
        }
    }
}