package ch.collanasolutions.bavtrainaudit.ui.screens.info

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.ui.common.CustomButton
import ch.collanasolutions.bavtrainaudit.ui.common.form.CustomField
import ch.collanasolutions.bavtrainaudit.ui.common.form.FormField
import ch.collanasolutions.bavtrainaudit.ui.screens.state.TrainInfoState
import ch.collanasolutions.bavtrainaudit.ui.theme.BAVTrainAuditTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrainInfoScreen(
    onNavigate: (String) -> Unit = {},
) {
    // Single mutable state for the entire form
    var formState by remember { mutableStateOf(TrainInfoState()) }

    // Global flag to enable/disable the entire form at once
    var isFormEnabled by remember { mutableStateOf(true) }

    // Controls if field-level validation messages should be shown
    var showErrors by remember { mutableStateOf(false) }

    // Optional global validation error (from formState.validate())
    var validationError by remember { mutableStateOf<String?>(null) }

    // TODO: Static option lists (dummy data for now, SHOULD COME FROM IMPORTS?)
    val stationOptions = listOf(
        "Zurich HB",
        "Bern",
        "Basel SBB",
        "Geneva",
        "Lausanne",
    )
    val evuIdOptions = listOf(
        "EVU-1001",
        "EVU-2002",
        "EVU-3003",
    )
    val borderOptions = listOf(
        "Border North",
        "Border South",
        "Border East",
        "Border West",
    )
    val languageOptions = listOf(
        "DE",
        "EN",
        "FR",
        "IT",
    )
    val auditorOptions = listOf(
        "Auditor 1",
        "Auditor 2",
        "Auditor 3",
    )

    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current

    val horizonalSpacing = 50.dp
    val verticalSpacing = 18.dp

    fun onConfirmButtonClick() {
        val errorCode = formState.validate()
        validationError = errorCode
        showErrors = errorCode != null

        if (errorCode == null) {
            // TODO: handle final confirm action with a valid formState
            // onNavigate(...)
        }
    }

    fun onEditButtonClick() {
        isFormEnabled = !isFormEnabled
        // TODO: handle edit mode if needed
    }

    // Common keyboard actions: Next moves to the next focusable field
    val nextKeyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
    val nextKeyboardActions = KeyboardActions(
        onNext = { focusManager.moveFocus(FocusDirection.Next) },
    )

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Top-right edit icon (non-scrollable)
        Row(
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = { onEditButtonClick() }) {
                Icon(
                    Icons.Outlined.Edit,
                    contentDescription = stringResource(
                        R.string.train_info_edit_content_description
                    ),
                    modifier = Modifier.size(35.dp)
                )
            }
        }

        // Scrollable form content
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(PaddingValues(16.dp)),
            verticalArrangement = Arrangement.spacedBy(verticalSpacing),
        ) {
            // ---------- ROW 1 (5 elements) ----------
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                maxItemsInEachRow = 5,
                horizontalArrangement = Arrangement.spacedBy(horizonalSpacing),
            ) {
                // Train Number (Int)
                CustomField(
                    field = FormField.IntNumber(
                        key = "trainNumber",
                        label = stringResource(R.string.train_info_train_number_label),
                        value = formState.trainNumber,
                        required = true,
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 200.dp,
                    ),
                    onValueChange = { formState = formState.copy(trainNumber = it) },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )

                // Train Date (Text, prefilled with today, read-only)
                CustomField(
                    field = FormField.Text(
                        key = "trainDate",
                        label = stringResource(R.string.train_info_train_date_label),
                        value = formState.trainDate,
                        showError = showErrors,
                        enabled = false,
                        maxWidth = 200.dp,
                    ),
                    onValueChange = { /* read-only, no-op */ },
                )

                // Start Time (Time)
                CustomField(
                    field = FormField.Time(
                        key = "startTime",
                        label = stringResource(R.string.train_info_start_time_label),
                        value = formState.startTime,
                        showError = showErrors,
                        enabled = isFormEnabled,
                    ),
                    onValueChange = { formState = formState.copy(startTime = it) },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )

                // End Time (Time)
                CustomField(
                    field = FormField.Time(
                        key = "endTime",
                        label = stringResource(R.string.train_info_end_time_label),
                        value = formState.endTime,
                        showError = showErrors,
                        enabled = isFormEnabled,
                    ),
                    onValueChange = { formState = formState.copy(endTime = it) },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )

                // Train ID (Text)
                CustomField(
                    field = FormField.Text(
                        key = "trainId",
                        label = stringResource(R.string.train_info_train_id_label),
                        value = formState.trainId,
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 300.dp,
                        required = false,
                    ),
                    onValueChange = { formState = formState.copy(trainId = it) },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )
            }

            // ---------- ROW 2 (4 elements) ----------
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                maxItemsInEachRow = 4,
                horizontalArrangement = Arrangement.spacedBy(horizonalSpacing),
            ) {
                // Train Control Station (Searchable Station List)
                CustomField(
                    field = FormField.SearchableSelect(
                        key = "trainControlStation",
                        label = stringResource(R.string.train_info_control_station_label),
                        value = formState.trainControlStation,
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 450.dp,
                        options = stationOptions,
                        optionLabel = { it },
                    ),
                    onValueChange = { formState = formState.copy(trainControlStation = it) },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )

                // Total Wagons (Int)
                CustomField(
                    field = FormField.IntNumber(
                        key = "totalWagons",
                        label = stringResource(R.string.train_info_total_wagons_label),
                        value = formState.totalWagons,
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 140.dp,
                    ),
                    onValueChange = { formState = formState.copy(totalWagons = it) },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )

                // Wagon RID (Int)
                CustomField(
                    field = FormField.IntNumber(
                        key = "wagonRid",
                        label = stringResource(R.string.train_info_wagon_rid_label),
                        value = formState.wagonRid,
                        required = false,
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 140.dp,
                    ),
                    onValueChange = { formState = formState.copy(wagonRid = it) },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )

                // Train ID EVU (Searchable EVU IDs)
                CustomField(
                    field = FormField.SearchableSelect(
                        key = "trainIdEvu",
                        label = stringResource(R.string.train_info_train_id_evu_label),
                        value = formState.trainIdEvu,
                        required = false,
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 300.dp,
                        options = evuIdOptions,
                        optionLabel = { it },
                    ),
                    onValueChange = { formState = formState.copy(trainIdEvu = it) },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )
            }

            // ---------- ROW 3 (3 elements) ----------
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                maxItemsInEachRow = 3,
                horizontalArrangement = Arrangement.spacedBy(horizonalSpacing),
            ) {
                // Train Debi Code (Int)
                CustomField(
                    field = FormField.IntNumber(
                        key = "trainDebiCode",
                        label = stringResource(R.string.train_info_debi_code_label),
                        value = formState.trainDebiCode,
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 160.dp,
                        required = false,
                    ),
                    onValueChange = { formState = formState.copy(trainDebiCode = it) },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )

                // Train Start Station (Searchable Station List)
                CustomField(
                    field = FormField.SearchableSelect(
                        key = "trainStartStation",
                        label = stringResource(R.string.train_info_start_station_label),
                        value = formState.trainStartStation,
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 430.dp,
                        options = stationOptions,
                        optionLabel = { it },
                    ),
                    onValueChange = { formState = formState.copy(trainStartStation = it) },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )

                // Train Border One (Searchable Border List)
                CustomField(
                    field = FormField.SearchableSelect(
                        key = "trainBorderOne",
                        label = stringResource(R.string.train_info_border_one_label),
                        value = formState.trainBorderOne,
                        required = false,
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 490.dp,
                        options = borderOptions,
                        optionLabel = { it },
                    ),
                    onValueChange = { formState = formState.copy(trainBorderOne = it) },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )
            }

            // ---------- ROW 4 (two logical rows, 5 fields total) ----------
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(horizonalSpacing),
                maxItemsInEachRow = 2,
            ) {
                // Left block: End Station + Language + Auditor + Measure
                Column(
                    verticalArrangement = Arrangement.spacedBy(verticalSpacing),
                ) {
                    // First logical row: End Station + Language
                    FlowRow(
                        modifier = Modifier.widthIn(max = 650.dp),
                        maxItemsInEachRow = 2,
                        horizontalArrangement = Arrangement.spacedBy(horizonalSpacing),
                    ) {
                        // Train End Station (Searchable Station List)
                        CustomField(
                            field = FormField.SearchableSelect(
                                key = "trainEndStation",
                                label = stringResource(R.string.train_info_end_station_label),
                                value = formState.trainEndStation,
                                showError = showErrors,
                                enabled = isFormEnabled,
                                maxWidth = 450.dp,
                                options = stationOptions,
                                optionLabel = { it },
                            ),
                            onValueChange = { formState = formState.copy(trainEndStation = it) },
                            keyboardOptions = nextKeyboardOptions,
                            keyboardActions = nextKeyboardActions,
                        )

                        // Language (Simple Select List)
                        CustomField(
                            field = FormField.Select(
                                key = "trainLanguage",
                                label = stringResource(R.string.train_info_language_label),
                                value = formState.trainLanguage,
                                showError = showErrors,
                                enabled = isFormEnabled,
                                maxWidth = 140.dp,
                                options = languageOptions,
                                optionLabel = { it },
                            ),
                            onValueChange = { formState = formState.copy(trainLanguage = it) },
                            keyboardOptions = nextKeyboardOptions,
                            keyboardActions = nextKeyboardActions,
                        )
                    }

                    // Second logical row: Auditor + Measure
                    FlowRow(
                        maxItemsInEachRow = 2,
                        horizontalArrangement = Arrangement.spacedBy(horizonalSpacing),
                    ) {
                        // Train ID Auditor (Searchable Auditor List)
                        CustomField(
                            field = FormField.SearchableSelect(
                                key = "trainIdAuditor",
                                label = stringResource(R.string.train_info_auditor_label),
                                value = formState.trainIdAuditor,
                                required = false,
                                showError = showErrors,
                                enabled = isFormEnabled,
                                maxWidth = 240.dp,
                                options = auditorOptions,
                                optionLabel = { it },
                            ),
                            onValueChange = { formState = formState.copy(trainIdAuditor = it) },
                            keyboardOptions = nextKeyboardOptions,
                            keyboardActions = nextKeyboardActions,
                        )

                        // Measure (Text)
                        CustomField(
                            field = FormField.Text(
                                key = "measure",
                                label = stringResource(R.string.train_info_measure_label),
                                value = formState.measure,
                                showError = showErrors,
                                enabled = isFormEnabled,
                                maxWidth = 350.dp,
                                required = false,
                            ),
                            onValueChange = { formState = formState.copy(measure = it) },
                            keyboardOptions = nextKeyboardOptions,
                            keyboardActions = nextKeyboardActions,
                        )
                    }
                }

                // Right block: Comments (multiline, last field → Done)
                CustomField(
                    field = FormField.Text(
                        key = "comments",
                        label = stringResource(R.string.train_info_comments_label),
                        value = formState.comments,
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 490.dp,
                        singleLine = false,
                        required = false,
                    ),
                    onValueChange = { formState = formState.copy(comments = it) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = { focusManager.clearFocus() },
                    ),
                )
            }

            // Optional global validation error text
            validationError?.let {
                Text(
                    text = stringResource(R.string.train_info_validation_error),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                )
            }
        }

        // Bottom row (non-scrollable): confirm button always visible
        FlowRow(
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.fillMaxWidth(),
            maxItemsInEachRow = 2,
        ) {
            if (showErrors)
                Text(
                    text = stringResource(R.string.train_info_validation_error),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(top = 28.dp),
                )
            Box(
                modifier = Modifier
                    .widthIn(max = 400.dp)
                    .padding(horizontal = 65.dp, vertical = 12.dp)
            ) {
                CustomButton(
                    enabled = true,
                    onClick = { onConfirmButtonClick() },
                ) {
                    Text(
                        text = stringResource(R.string.start).uppercase(),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Preview(
    showBackground = true,
    device = "spec:width=1300dp,height=700dp,dpi=300",
    name = "tablet"
)
@Composable
private fun TrainInfoScreenPreview() {
    BAVTrainAuditTheme {
        TrainInfoScreen()
    }
}