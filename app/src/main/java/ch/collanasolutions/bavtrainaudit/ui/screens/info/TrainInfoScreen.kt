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
import androidx.compose.foundation.layout.wrapContentWidth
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.data.local.entities.MeasuresEntity
import ch.collanasolutions.bavtrainaudit.data.mappers.toActiveTrainAuditEntity
import ch.collanasolutions.bavtrainaudit.ui.common.AutoSizingText
import ch.collanasolutions.bavtrainaudit.ui.common.CustomButton
import ch.collanasolutions.bavtrainaudit.ui.common.form.CustomField
import ch.collanasolutions.bavtrainaudit.ui.common.form.FormField
import ch.collanasolutions.bavtrainaudit.ui.navigation.RoutesNav
import ch.collanasolutions.bavtrainaudit.ui.state.data.TrainInfoState
import ch.collanasolutions.bavtrainaudit.ui.state.data.ValidationProcess
import ch.collanasolutions.bavtrainaudit.ui.state.enums.TrainLanguage
import ch.collanasolutions.bavtrainaudit.ui.state.enums.TrainStatusType
import ch.collanasolutions.bavtrainaudit.ui.state.viewmodels.MainViewModel
import ch.collanasolutions.bavtrainaudit.ui.theme.BAVTrainAuditTheme
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrainInfoScreen(
    onNavigate: (String) -> Unit = {},
    viewModel: MainViewModel = koinViewModel(),
) {
    // ---------- VARIABLES ----------


    // Form state from ViewModel
    val formState by viewModel.selectedTrain.collectAsState()

    // Track the initial state when screen is opened to detect changes
    var initialFormState by remember { mutableStateOf<TrainInfoState?>(null) }
    var hasFormChanged by remember { mutableStateOf(false) }
    var hasInitialized by remember { mutableStateOf(false) }

    // Global flag to enable/disable the entire form
    var isFormEnabled by remember { mutableStateOf(true) }

    // Validation state
    var showErrors by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    // Measures required flag
    var measuresRequired by remember { mutableStateOf(false) }

    // Log ViewModel instance
    timber.log.Timber.d("TrainInfoScreen using MainViewModel instance: ${System.identityHashCode(viewModel)}")
    
    //stattions from database
    val stationOptions by viewModel.stationOption.collectAsState()

    //order stattions from database
    val borderStationOptions by viewModel.borderStationOption.collectAsState()

    //EVU from database
    val evuIdOptions by viewModel.evuIdOptions.collectAsState()

    //AUDITORS
    val auditorOptions by viewModel.auditorOptions.collectAsState()

    //MEASURES
    val measuresOptions by viewModel.measuresOptions.collectAsState()

    // Note: Form options are preloaded in MainViewModel.init, no need to load here
    
    // Log when options change
    LaunchedEffect(evuIdOptions.size, auditorOptions.size) {
        timber.log.Timber.d("TrainInfoScreen - Options updated: EVU=${evuIdOptions.size}, Auditors=${auditorOptions.size}")
    }
    
    // Capture initial state when screen opens and detect changes
    LaunchedEffect(formState) {
        formState?.let { state ->
            timber.log.Timber.d("TrainInfoScreen formState updated:")
            timber.log.Timber.d("  - trainId: ${state.trainId}")
            timber.log.Timber.d("  - status: ${state.status}")
            timber.log.Timber.d("  - endTime: ${state.endTime}")
            timber.log.Timber.d("  - trainControlStation: ${state.trainControlStation}")
            timber.log.Timber.d("  - trainBorderOne: ${state.trainBorderOne}")
            
            // Set initial state on first load
            if (initialFormState == null) {
                initialFormState = state
                timber.log.Timber.d("  - Set as initialFormState")
            }
            
            // Only set default values for NEW trains (NOT_OPEN status)
            // Don't set defaults for active audits that are loading async
            if (!hasInitialized && state.status == TrainStatusType.NOT_OPEN) {
                var needsUpdate = false
                var updatedState = state
                
                if (state.trainDate.isBlank()) {
                    //do not show the date until START is clicked
                    /*updatedState = updatedState.copy(
                        trainDate = java.time.LocalDate.now().format(
                            java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy")
                        )
                    )
                    needsUpdate = true*/
                }
                
                if (state.startTime == null) {
                    //do not show the time until START is clicked
                    //updatedState = updatedState.copy(startTime = java.time.LocalTime.now())
                    //needsUpdate = true
                }
                
                if (needsUpdate) {
                    viewModel.updateSelectedTrain(updatedState)
                }
                
                hasInitialized = true
            } else if (!hasInitialized) {
                // For active audits, just mark as initialized without setting defaults
                hasInitialized = true
            }
            
            // Check if form has changed from initial state (for COMPLETED status)
            if (initialFormState != null &&
                (state.status == TrainStatusType.COMPLETED || state.status == TrainStatusType.SENT)) {

                hasFormChanged = state != initialFormState
            }
        }
    }

 /*   // Static option lists (TODO: move to ViewModel when they come from imports)
    val stationOptions = listOf(
        "Zurich HB",
        "Bern",
        "Basel SBB",
        "Geneva",
        "Lausanne",
    )*/
/*
    val evuIdOptions = listOf(
        "EVU-1001",
        "EVU-2002",
        "EVU-3003",
    )
*/
/*    val borderOptions = listOf(
        "Border North",
        "Border South",
        "Border East",
        "Border West",
    )*/
    val languageOptions = TrainLanguage.entries.map { it.code }
   /* val auditorOptions = listOf(
        "Auditor 1",
        "Auditor 2",
        "Auditor 3",
    )*/

    // Scroll and focus handling
    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current

    // Common spacing for the layout
    val horizonalSpacing = 50.dp
    val verticalSpacing = 18.dp

    // Keyboard config for "Next" navigation
    val nextKeyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
    val nextKeyboardActions = KeyboardActions(
        onNext = { focusManager.moveFocus(FocusDirection.Next) },
    )

    // ---------- ACTIONS ----------

    fun onUpdateForm(trainInfoUpdated: TrainInfoState) {
        viewModel.updateSelectedTrain(trainInfoUpdated)
    }

    //ONLY START BUTTON
    fun onConfirmButtonClick() {
        //set actual date and time
        var updatedFormState = formState!!.copy(
            startTime = java.time.LocalDateTime.now(),
            trainDate = java.time.LocalDate.now().format(
                java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy")
            )
        )

        val errorCode = updatedFormState!!.validate(ValidationProcess.PROCESS_START)
        validationError = errorCode
        showErrors = errorCode != null

        if (errorCode == null) {
            updatedFormState = updatedFormState!!.copy(
                status = TrainStatusType.IN_PROGRESS,
                )
            onUpdateForm(updatedFormState) // This already calls updateSelectedTrain() which saves to DB

            onNavigate(RoutesNav.WagonOverview.name)
        }


    }

    fun onCloseButtonClick() {
        //set measures field as required in this case
        measuresRequired = true

        // Auto-set endTime if not already set
        val formStateWithEndTime = if (formState!!.endTime == null) {
            formState!!.copy(endTime = java.time.LocalDateTime.now())
        } else {
            formState!!
        }
        
        val errorCode = formStateWithEndTime.validate(ValidationProcess.PROCESS_END)
        validationError = errorCode
        showErrors = errorCode != null

        if (errorCode == null) {
            val updatedFormState = formStateWithEndTime.copy(status = TrainStatusType.COMPLETED)
            onUpdateForm(updatedFormState) // This already calls updateSelectedTrain() which saves to DB

            onNavigate(RoutesNav.TrainsOverview.name)
        }
    }

    fun onNextButtonClick() {
        onNavigate(RoutesNav.WagonOverview.name)
    }

    fun onEditButtonClick() {
        isFormEnabled = !isFormEnabled
        // TODO: handle edit mode if needed
    }

    // ---------- UI ----------
    
    // Show loading or empty state if formState is null
    if (formState == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            androidx.compose.material3.CircularProgressIndicator()
        }
        return
    }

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
                        value = formState!!.trainNumber,
                        required = true,
                        showError = showErrors,
                        enabled = false,
                        maxWidth = 200.dp,
                    ),
                    onValueChange = { newValue ->
                        onUpdateForm(formState!!.copy(trainNumber = newValue))
                    },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )

                // Train Date (Text, read-only)
                CustomField(
                    field = FormField.Text(
                        key = "trainDate",
                        label = stringResource(R.string.train_info_train_date_label),
                        value = formState!!.trainDate,
                        showError = showErrors,
                        required = false,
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
                        value = formState!!.startTime,// ?: java.time.LocalTime.now(),
                        showError = showErrors,
                        required = false,
                        enabled = false,
                    ),
                    onValueChange = { newValue ->
                        //onUpdateForm(formState!!.copy(startTime = newValue))
                    },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )

                // End Time (Time)
                CustomField(
                    field = FormField.Time(
                        key = "endTime",
                        label = stringResource(R.string.train_info_end_time_label),
                        value = formState!!.endTime,
                        showError = showErrors,
                        enabled = false,
                        required = false,
                    ),
                    onValueChange = { newValue ->
                        //onUpdateForm(formState!!.copy(endTime = newValue))
                    },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )

                // Train ID (Text)
                CustomField(
                    field = FormField.Text(
                        key = "trainId",
                        label = stringResource(R.string.train_info_train_id_label),
                        value = formState!!.trainId,
                        showError = showErrors,
                        enabled = false,
                        maxWidth = 300.dp,
                        required = false,
                    ),
                    onValueChange = { newValue ->
                        onUpdateForm(formState!!.copy(trainId = newValue))
                    },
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
                timber.log.Timber.d("Rendering trainControlStation field with value: ${formState!!.trainControlStation}")
                CustomField(
                    field = FormField.SearchableSelect(
                        key = "trainControlStation",
                        label = stringResource(R.string.train_info_control_station_label),
                        value = stationOptions.firstOrNull { it.first == formState!!.trainControlStation },
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 450.dp,
                        options = stationOptions,
                        optionLabel = { it.first },
                    ),
                    onValueChange = { newValue ->
                        onUpdateForm(formState!!.copy(
                            trainControlStation = newValue?.first,
                            trainControlStationID = newValue?.second
                        ))
                    },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )

                // Total Wagons (Int)
                CustomField(
                    field = FormField.IntNumber(
                        key = "totalWagons",
                        label = stringResource(R.string.train_info_total_wagons_label),
                        value = formState!!.totalWagons,
                        showError = showErrors,
                        enabled = false,//isFormEnabled,
                        maxWidth = 140.dp,
                    ),
                    onValueChange = { newValue ->
                        onUpdateForm(formState!!.copy(totalWagons = newValue))
                    },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )

                // Wagon RID (Int)
                CustomField(
                    field = FormField.IntNumber(
                        key = "wagonRid",
                        label = stringResource(R.string.train_info_wagon_rid_label),
                        value = formState!!.wagonRid,
                        required = true,
                        showError = showErrors,
                        enabled = false,//isFormEnabled,
                        maxWidth = 140.dp,
                    ),
                    onValueChange = { newValue ->
                        onUpdateForm(formState!!.copy(wagonRid = newValue))
                    },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )

                // Train ID EVU (Searchable EVU IDs)
                CustomField(
                    field = FormField.SearchableSelect(
                        key = "trainIdEvu",
                        label = stringResource(R.string.train_info_train_id_evu_label),
                        value = formState!!.trainIdEvu,
                        required = true,
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 300.dp,
                        options = evuIdOptions,
                        optionLabel = { it },
                    ),
                    onValueChange = { newValue ->
                        onUpdateForm(formState!!.copy(
                            trainIdEvu = newValue,
                            evuIdUnternehmen = viewModel.resolveEvuIdUnternehmen(newValue)
                        ))
                    },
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
                        value = formState!!.trainDebiCode,
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 160.dp,
                        required = false,
                    ),
                    onValueChange = { newValue ->
                        onUpdateForm(formState!!.copy(trainDebiCode = newValue))
                    },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )

                // Train Start Station (Searchable Station List)
                CustomField(
                    field = FormField.SearchableSelect(
                        key = "trainStartStation",
                        label = stringResource(R.string.train_info_start_station_label),
                        value = stationOptions.firstOrNull { it.first == formState!!.trainStartStation },
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 430.dp,
                        options = stationOptions,
                        optionLabel = { it.first },
                    ),
                    onValueChange = { newValue ->
                        onUpdateForm(formState!!.copy(
                            trainStartStation = newValue?.first,
                            trainStartStationID = newValue?.second))
                    },
                    keyboardOptions = nextKeyboardOptions,
                    keyboardActions = nextKeyboardActions,
                )

                // Train Border One (Searchable Border List)
                CustomField(
                    field = FormField.SearchableSelect(
                        key = "trainBorderOne",
                        label = stringResource(R.string.train_info_border_one_label),
                        value = borderStationOptions.firstOrNull { it.first == formState!!.trainBorderOne },
                        required = true,
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 490.dp,
                        options = borderStationOptions,
                        optionLabel = { it.first },
                    ),
                    onValueChange = { newValue ->
                        onUpdateForm(formState!!.copy(
                            trainBorderOne = newValue?.first,
                            trainBorderOneID = newValue?.second
                            ))
                    },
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
                                value = stationOptions.firstOrNull { it.first == formState!!.trainEndStation },
                                showError = showErrors,
                                enabled = isFormEnabled,
                                maxWidth = 450.dp,
                                options = stationOptions,
                                optionLabel = { it.first },
                            ),
                            onValueChange = { newValue ->
                                onUpdateForm(formState!!.copy(
                                    trainEndStation = newValue?.first,
                                    trainEndStationID = newValue?.second))
                            },
                            keyboardOptions = nextKeyboardOptions,
                            keyboardActions = nextKeyboardActions,
                        )

                        // Language (Simple Select List)
                        CustomField(
                            field = FormField.Select(
                                key = "trainLanguage",
                                label = stringResource(R.string.train_info_language_label),
                                value = formState!!.trainLanguage,
                                showError = showErrors,
                                enabled = isFormEnabled,
                                maxWidth = 140.dp,
                                options = languageOptions,
                                optionLabel = { it },
                            ),
                            onValueChange = { newValue ->
                                onUpdateForm(formState!!.copy(trainLanguage = newValue))
                            },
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
                                value = formState!!.trainIdAuditor,
                                required = true,
                                showError = showErrors,
                                enabled = isFormEnabled,
                                maxWidth = 240.dp,
                                options = auditorOptions,
                                optionLabel = { it.substringAfter(" ") },
                            ),
                            onValueChange = { newValue ->
                                onUpdateForm(formState!!.copy(trainIdAuditor = newValue))
                            },
                            keyboardOptions = nextKeyboardOptions,
                            keyboardActions = nextKeyboardActions,
                        )

                        // Measure (Select from MeasuresEntity)
                        CustomField(
                            field = FormField.Select(
                                key = "measure",
                                label = stringResource(R.string.train_info_measure_label),
                                value = measuresOptions.find { it.idMassnahmeZug == formState!!.measureId },
                                required = measuresRequired, //mandatory only before trying to click CLOSE button, means if InProgress and trying to change to COMPLETED state
                                showError = showErrors,
                                enabled = isFormEnabled,
                                maxWidth = 350.dp,
                                options = measuresOptions,
                                optionLabel = { it.massnahmeKurzDe }
                            ),
                            onValueChange = { newValue ->
                                onUpdateForm(formState!!.copy(measureId = newValue?.idMassnahmeZug))
                            },
                            keyboardOptions = nextKeyboardOptions,
                            keyboardActions = nextKeyboardActions,
                        )
                    }

                    // Third logical row: EmailTo
                    //not used for now
/*
                    FlowRow(
                        maxItemsInEachRow = 2,
                        horizontalArrangement = Arrangement.spacedBy(horizonalSpacing),
                    ) {
                        // Email To (Text)
                        CustomField(
                            field = FormField.Text(
                                key = "emailTo",
                                label = stringResource(R.string.train_info_emailto_label),
                                value = formState!!.emailTo.toString(),
                                showError = showErrors,
                                enabled = true,
                                maxWidth = 300.dp,
                                required = false,
                            ),
                            onValueChange = { newValue ->
                                onUpdateForm(formState!!.copy(emailTo = newValue))
                            },
                            keyboardOptions = nextKeyboardOptions,
                            keyboardActions = nextKeyboardActions,
                        )

                    }
*/
                }

                // Right block: Comments (multiline, last field → Done)
                CustomField(
                    field = FormField.Text(
                        key = "comments",
                        label = stringResource(R.string.train_info_comments_label),
                        value = formState!!.comments,
                        showError = showErrors,
                        enabled = isFormEnabled,
                        maxWidth = 490.dp,
                        singleLine = false,
                        required = false,
                    ),
                    onValueChange = { newValue ->
                        onUpdateForm(formState!!.copy(comments = newValue))
                    },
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

        // Bottom row: confirm button always visible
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
                    .fillMaxWidth()
                    .padding(horizontal = 65.dp, vertical = 12.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                when(formState!!.status) {
                    TrainStatusType.NOT_OPEN -> {
                        CustomButton(
                            fillMaxWidth = false,
                            enabled = true,
                            onClick = :: onConfirmButtonClick,
                        ) {
                            Text(
                                text = stringResource(R.string.start).uppercase(),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                    }
                    TrainStatusType.IN_PROGRESS -> {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CustomButton(
                                fillMaxWidth = false,
                                enabled = true,
                                onClick = ::onCloseButtonClick,
                            ) {
                                AutoSizingText(
                                    text = stringResource(R.string.close).uppercase(),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            CustomButton(
                                fillMaxWidth = false,
                                enabled = true,
                                onClick = :: onNextButtonClick,

                                ) {
                                Text(
                                    text = stringResource(R.string.next).uppercase(),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                    TrainStatusType.COMPLETED, TrainStatusType.SENT -> {
                        // Show CLOSE button if form has been changed (post-processing)
                        if (hasFormChanged) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                CustomButton(
                                    fillMaxWidth = false,
                                    enabled = true,
                                    onClick = :: onCloseButtonClick,

                                ) {
                                    AutoSizingText(
                                        text = stringResource(R.string.close).uppercase(),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }

                                CustomButton(
                                    fillMaxWidth = false,
                                    enabled = true,
                                    onClick = :: onNextButtonClick,

                                ) {
                                    Text(
                                        text = stringResource(R.string.next).uppercase(),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        } else {
                            // Show only NEXT button if no changes made
                            CustomButton(
                                fillMaxWidth = false,
                                enabled = true,
                                onClick = :: onNextButtonClick,
                            ) {
                                Text(
                                    text = stringResource(R.string.next).uppercase(),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                    else -> {}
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