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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ch.collanasolutions.bavtrainaudit.ui.common.CustomButton
import ch.collanasolutions.bavtrainaudit.ui.common.form.CustomField
import ch.collanasolutions.bavtrainaudit.ui.common.form.FormField
import ch.collanasolutions.bavtrainaudit.ui.theme.BAVTrainAuditTheme
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrainInfoScreen(
    onNavigate: (String) -> Unit = {},
) {
    // Global flag to enable/disable the entire form at once
    var isFormEnabled by remember { mutableStateOf(true) }

    // Controls if validation errors should be shown
    var showErrors by remember { mutableStateOf(false) }

    // Static option lists (dummy data for now)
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

    // State for all fields

    // Row 1
    var trainNumber by remember { mutableStateOf<Int?>(null) }
    var trainDate by remember {
        mutableStateOf(
            LocalDate.now().format(
                DateTimeFormatter.ofPattern("dd.MM.yy")
            ),
        )
    }
    var startTime by remember { mutableStateOf<LocalTime?>(null) }
    var endTime by remember { mutableStateOf<LocalTime?>(null) }
    var trainId by remember { mutableStateOf("") }

    // Row 2
    var trainControlStation by remember { mutableStateOf<String?>(null) }
    var totalWagons by remember { mutableStateOf<Int?>(null) }
    var wagonRid by remember { mutableStateOf<Int?>(null) }
    var trainIdEvu by remember { mutableStateOf<String?>(null) }

    // Row 3
    var trainDebiCode by remember { mutableStateOf<Int?>(null) }
    var trainStartStation by remember { mutableStateOf<String?>(null) }
    var trainBorderOne by remember { mutableStateOf<String?>(null) }

    // Row 4 (compound layout: two logical rows, five fields)
    var trainEndStation by remember { mutableStateOf<String?>(null) }
    var trainLanguage by remember { mutableStateOf<String?>(null) }
    var comments by remember { mutableStateOf("") }
    var trainIdAuditor by remember { mutableStateOf<String?>(null) }
    var measure by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current

    val horizonalSpacing = 50.dp
    val verticalSpacing = 12.dp

    fun onConfirmButtonClick() {
        showErrors = !showErrors
        // TODO: handle final confirm action
    }

    fun onEditButtonClick() {
        isFormEnabled = !isFormEnabled
        // TODO: handle edit mode
    }

    // Common keyboard actions: Next moves to the next focusable field
    val nextKeyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
    val nextKeyboardActions = KeyboardActions(
        onNext = { focusManager.moveFocus(FocusDirection.Next) },
    )

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Row(
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = { onEditButtonClick() }) {
                Icon(
                    Icons.Outlined.Edit,
                    contentDescription = "Edit Train Info",
                    modifier = Modifier.size(35.dp)
                )
            }
        }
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
                        label = "Train Number",
                        value = trainNumber,
                        required = true,
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 200.dp,
                    ),
                    onValueChange = { trainNumber = it },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )

                // Train Date (Text, prefilled with today, read-only)
                CustomField(
                    field = FormField.Text(
                        key = "trainDate",
                        label = "Train Date",
                        value = trainDate,
                        showError = showErrors,
                        enabled = false,
                        maxWidth = 200.dp,
                    ),
                    onValueChange = { trainDate = it },
                    // No keyboard navigation needed for disabled field
                )

                // Start Time (Time)
                CustomField(
                    field = FormField.Time(
                        key = "startTime",
                        label = "Start Time",
                        value = startTime,
                        showError = showErrors,
                        enabled = isFormEnabled,
                    ),
                    onValueChange = { startTime = it },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )

                // End Time (Time)
                CustomField(
                    field = FormField.Time(
                        key = "endTime",
                        label = "End Time",
                        value = endTime,
                        showError = showErrors,
                        enabled = isFormEnabled,
                    ),
                    onValueChange = { endTime = it },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )

                // Train ID (Text)
                CustomField(
                    field = FormField.Text(
                        key = "trainId",
                        label = "Train ID",
                        value = trainId,
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 300.dp,
                    ),
                    onValueChange = { trainId = it },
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
                        label = "Train Control Station",
                        value = trainControlStation,
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 450.dp,
                        options = stationOptions,
                        optionLabel = { it },
                    ),
                    onValueChange = { trainControlStation = it },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )

                // Total Wagons (Int)
                CustomField(
                    field = FormField.IntNumber(
                        key = "totalWagons",
                        label = "Total Wagons",
                        value = totalWagons,
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 140.dp,
                    ),
                    onValueChange = { totalWagons = it },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )

                // Wagon RID (Int)
                CustomField(
                    field = FormField.IntNumber(
                        key = "wagonRid",
                        label = "Wagon RID",
                        value = wagonRid,
                        required = false,
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 140.dp,
                    ),
                    onValueChange = { wagonRid = it },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )

                // Train ID EVU (Searchable EVU IDs)
                CustomField(
                    field = FormField.SearchableSelect(
                        key = "trainIdEvu",
                        label = "Train ID EVU",
                        value = trainIdEvu,
                        required = false,
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 300.dp,
                        options = evuIdOptions,
                        optionLabel = { it },
                    ),
                    onValueChange = { trainIdEvu = it },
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
                        label = "Train Debi Code",
                        value = trainDebiCode,
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 160.dp,
                    ),
                    onValueChange = { trainDebiCode = it },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )

                // Train Start Station (Searchable Station List)
                CustomField(
                    field = FormField.SearchableSelect(
                        key = "trainStartStation",
                        label = "Train Start Station",
                        value = trainStartStation,
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 430.dp,
                        options = stationOptions,
                        optionLabel = { it },
                    ),
                    onValueChange = { trainStartStation = it },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )

                // Train Border One (Searchable Border List)
                CustomField(
                    field = FormField.SearchableSelect(
                        key = "trainBorderOne",
                        label = "Train Border One",
                        value = trainBorderOne,
                        required = false,
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 490.dp,
                        options = borderOptions,
                        optionLabel = { it },
                    ),
                    onValueChange = { trainBorderOne = it },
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
                    verticalArrangement = Arrangement.spacedBy(verticalSpacing - 18.dp),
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
                                label = "Train End Station",
                                value = trainEndStation,
                                showError = showErrors,
                                enabled = isFormEnabled,
                                maxWidth = 450.dp,
                                options = stationOptions,
                                optionLabel = { it },
                            ),
                            onValueChange = { trainEndStation = it },
                            keyboardOptions = nextKeyboardOptions,
                            keyboardActions = nextKeyboardActions,
                        )

                        // Language (Simple Select List)
                        CustomField(
                            field = FormField.Select(
                                key = "trainLanguage",
                                label = "Language",
                                value = trainLanguage,
                                showError = showErrors,
                                enabled = isFormEnabled,
                                maxWidth = 140.dp,
                                options = languageOptions,
                                optionLabel = { it },
                            ),
                            onValueChange = { trainLanguage = it },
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
                                label = "Train ID Auditor",
                                value = trainIdAuditor,
                                required = false,
                                showError = showErrors,
                                enabled = isFormEnabled,
                                maxWidth = 240.dp,
                                options = auditorOptions,
                                optionLabel = { it },
                            ),
                            onValueChange = { trainIdAuditor = it },
                            keyboardOptions = nextKeyboardOptions,
                            keyboardActions = nextKeyboardActions,
                        )

                        // Measure (Text)
                        CustomField(
                            field = FormField.Text(
                                key = "measure",
                                label = "Measure",
                                value = measure,
                                showError = showErrors,
                                enabled = isFormEnabled,
                                maxWidth = 350.dp,
                            ),
                            onValueChange = { measure = it },
                            keyboardOptions = nextKeyboardOptions,
                            keyboardActions = nextKeyboardActions,
                        )
                    }
                }

                // Right block: Comments (multiline, last field → Done)
                CustomField(
                    field = FormField.Text(
                        key = "comments",
                        label = "Comments",
                        value = comments,
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 490.dp,
                        singleLine = false,
                        required = false,
                    ),
                    onValueChange = { comments = it },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = { focusManager.clearFocus() },
                    ),
                )
            }
        }

        // Bottom row (non-scrollable): confirm button always visible
        Row(
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.fillMaxWidth()
        ) {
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
                        text = "START",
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