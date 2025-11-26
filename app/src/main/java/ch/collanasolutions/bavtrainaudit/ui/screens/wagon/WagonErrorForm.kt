package ch.collanasolutions.bavtrainaudit.ui.screens.wagon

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
import ch.collanasolutions.bavtrainaudit.ui.theme.BAVTrainAuditTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WagonErrorForm(
    formState: WagonErrorScreenState,
    onFormChange: (WagonErrorScreenState) -> Unit,
    showErrors: Boolean,
    validationError: String?,
    errorCodeOptions: List<WagonErrorCode>,
    onAddEntry: (WagonErrorEntry) -> Unit,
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
                                value = formState.carOwner,
                                showError = showErrors,
                                enabled = true,
                                maxWidth = 340.dp,
                                required = true,
                            ),
                            onValueChange = { onFormChange(formState.copy(carOwner = it)) },
                            keyboardOptions = nextKeyboardOptions,
                            keyboardActions = nextKeyboardActions,
                        )

                        CustomField(
                            field = FormField.Text(
                                key = "wagonUn",
                                label = stringResource(R.string.wagon_error_wagon_un_label),
                                value = formState.wagonUn,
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
                                value = formState.selectedErrorCode,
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

                                val newEntry = WagonErrorEntry(
                                    carOwner = formState.carOwner,
                                    wagonUn = formState.wagonUn,
                                    errorCode = code,
                                    comments = formState.comments,
                                )

                                onAddEntry(newEntry)

                                onFormChange(
                                    formState.copy(
                                        selectedErrorCode = null,
                                        comments = "",
                                    ),
                                )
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
                        value = formState.comments,
                        showError = showErrors,
                        enabled = true,
                        maxWidth = 475.dp,
                        singleLine = false,
                        required = false,
                    ),
                    onValueChange = { onFormChange(formState.copy(comments = it)) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                        },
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
    val dummyErrorCodes = listOf(
        WagonErrorCode(
            code = "3.4.2",
            type = "Brake",
            description = "Brake system pressure too low after multiple test cycles on departure.",
        ),
        WagonErrorCode(
            code = "2.1.1",
            type = "Door",
            description = "Side door not fully locked, potential risk of cargo loss during transit.",
        ),
        WagonErrorCode(
            code = "4.3.5",
            type = "Load",
            description = "Load securing straps damaged, insufficient securing for current route profile.",
        ),
    )

    val formState = WagonErrorScreenState(
        carOwner = "SBB Cargo",
        wagonUn = "33/1170",
        selectedErrorCode = dummyErrorCodes.first(),
        comments = "Brake pressure low on departure, re-check at next yard.",
    )

    BAVTrainAuditTheme {
        WagonErrorForm(
            formState = formState,
            onFormChange = { /* no-op for preview */ },
            showErrors = false,
            validationError = null,
            errorCodeOptions = dummyErrorCodes,
            onAddEntry = { /* no-op for preview */ },
        )
    }
}