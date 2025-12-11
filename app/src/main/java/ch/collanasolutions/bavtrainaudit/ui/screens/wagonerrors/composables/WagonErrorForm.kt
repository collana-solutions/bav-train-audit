package ch.collanasolutions.bavtrainaudit.ui.screens.wagonerrors.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.ui.common.form.CustomField
import ch.collanasolutions.bavtrainaudit.ui.common.form.FormField
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonErrorCodeState
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonErrorEntryState
import ch.collanasolutions.bavtrainaudit.ui.theme.BAVTrainAuditTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WagonErrorForm(
    carOwner: String,
    onCarOwnerChange: (String) -> Unit,
    wagonUn: String,
    selectedErrorCode: WagonErrorCodeState?,
    onSelectedErrorCodeChange: (WagonErrorCodeState?) -> Unit,
    comments: String,
    onCommentsChange: (String) -> Unit,
    showErrors: Boolean,
    validationError: String?,
    errorCodeOptions: List<WagonErrorCodeState>,
    onAddEntry: (WagonErrorEntryState) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    val horizontalSpacing = 50.dp
    val verticalSpacing = 23.dp

    val nextKeyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
    val nextKeyboardActions = KeyboardActions(
        onNext = { focusManager.moveFocus(FocusDirection.Next) },
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(
                    PaddingValues(
                        start = 24.dp,
                        top = 22.dp,
                        end = 16.dp,
                        bottom = 16.dp,
                    ),
                ),
            verticalArrangement = Arrangement.spacedBy(verticalSpacing),
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
                maxItemsInEachRow = 2,
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 600.dp),
                    verticalArrangement = Arrangement.spacedBy(verticalSpacing - 6.dp),
                ) {
                    FlowRow(
                        maxItemsInEachRow = 2,
                        horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
                    ) {
                        CustomField(
                            field = FormField.Text(
                                key = "carOwner",
                                label = stringResource(R.string.wagon_error_car_owner_label),
                                value = carOwner,
                                showError = showErrors,
                                enabled = true,
                                maxWidth = 340.dp,
                                required = true,
                            ),
                            onValueChange = { onCarOwnerChange(it) },
                            keyboardOptions = nextKeyboardOptions,
                            keyboardActions = nextKeyboardActions,
                        )

                        CustomField(
                            field = FormField.Text(
                                key = "wagonUn",
                                label = stringResource(R.string.wagon_error_wagon_un_label),
                                value = wagonUn,
                                showError = showErrors,
                                enabled = false,
                                maxWidth = 200.dp,
                                required = false,
                            ),
                            onValueChange = { },
                        )
                    }

                    FlowRow(
                        maxItemsInEachRow = 2,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        CustomField(
                            field = FormField.SearchableSelect(
                                key = "errorCode",
                                label = stringResource(R.string.wagon_error_error_code_label),
                                value = selectedErrorCode,
                                showError = showErrors,
                                enabled = true,
                                clearOnSelect = true,
                                useNumericKeyboard = true,
                                maxWidth = 605.dp,
                                options = errorCodeOptions,
                                optionLabel = { it.completeName },
                            ),
                            onValueChange = { selected ->
                                val code = selected ?: return@CustomField

                                val newEntry = WagonErrorEntryState(
                                    carOwner = carOwner,
                                    wagonUn = wagonUn,
                                    errorCode = code,
                                    comments = comments,
                                )

                                onAddEntry(newEntry)

                                onSelectedErrorCodeChange(null)
                                onCommentsChange("")
                                focusManager.clearFocus()
                            },
                            keyboardOptions = nextKeyboardOptions,
                            keyboardActions = nextKeyboardActions,
                        )
                    }
                }

                CustomField(
                    field = FormField.Text(
                        key = "comments",
                        label = stringResource(R.string.wagon_error_comments_label),
                        value = comments,
                        showError = showErrors,
                        enabled = true,
                        maxWidth = 475.dp,
                        singleLine = false,
                        required = false,
                    ),
                    onValueChange = { onCommentsChange(it) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = { focusManager.clearFocus() },
                    ),
                )
            }

            validationError?.let { errorText ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorText,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Preview(
    showBackground = true,
    widthDp = 1200,
    heightDp = 500,
    name = "WagonErrorForm Preview",
)
@Composable
private fun WagonErrorFormPreview() {
    val dummyErrorCodes: List<WagonErrorCodeState> = listOf(
        WagonErrorCodeState(
            code = "3.4.2",
            type = "Brake",
            description = "Brake system pressure too low after multiple test cycles on departure.",
        ),
        WagonErrorCodeState(
            code = "2.1.1",
            type = "Door",
            description = "Side door not fully locked, potential risk of cargo loss during transit.",
        ),
        WagonErrorCodeState(
            code = "4.3.5",
            type = "Load",
            description = "Load securing straps damaged, insufficient securing for current route profile.",
        ),
    )

    BAVTrainAuditTheme {
        var carOwner by remember { mutableStateOf("SBB Cargo") }
        var wagonUn by remember { mutableStateOf("33/1170") }
        var selectedErrorCode by remember { mutableStateOf(dummyErrorCodes.first()) }
        var comments by remember {
            mutableStateOf(
                "Brake pressure low on departure, re-check at next yard."
            )
        }

        WagonErrorForm(
            carOwner = carOwner,
            onCarOwnerChange = { carOwner = it },
            wagonUn = wagonUn,
            selectedErrorCode = selectedErrorCode,
            onSelectedErrorCodeChange = { it -> it?.let { selectedErrorCode = it } },
            comments = comments,
            onCommentsChange = { comments = it },
            showErrors = false,
            validationError = null,
            errorCodeOptions = dummyErrorCodes,
            onAddEntry = { /* no-op for preview */ },
        )
    }
}