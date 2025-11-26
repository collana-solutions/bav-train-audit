package ch.collanasolutions.bavtrainaudit.ui.common.form

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ch.collanasolutions.bavtrainaudit.R

/**
 * Internal renderer for [FormField.Select] and [FormField.SearchableSelect].
 * - Used only from [CustomField], never directly from screens.
 * - Applies the same design rules as other fields
 */
internal object SelectFieldRenderer {

    // ---------- Simple SELECT (no search) ----------

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun <TOption> Render(
        field: FormField.Select<TOption>,
        onValueChange: (TOption?) -> Unit,
        modifier: Modifier = Modifier,
    ) {
        val expanded = remember { mutableStateOf(false) }

        val missingDataError = stringResource(R.string.form_error_missing_import_data)

        val hasOptions = !field.options.isNullOrEmpty()
        val baseError = when {
            !hasOptions -> missingDataError
            field.error != null -> field.error
            field.required && field.value == null -> stringResource(R.string.form_error_required)
            else -> null
        }
        val isError = (field.showError || baseError == missingDataError) && baseError != null

        val labelColor = when {
            isError -> MaterialTheme.colorScheme.error
            !field.enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            else -> MaterialTheme.colorScheme.onSurface
        }

        Column(
            modifier = modifier.widthIn(max = field.maxWidth),
        ) {
            Text(
                text = field.label,
                color = labelColor,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(bottom = 4.dp),
            )

            ExposedDropdownMenuBox(
                expanded = expanded.value,
                onExpandedChange = {
                    if (hasOptions && field.enabled) {
                        expanded.value = !expanded.value
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedTextField(
                    readOnly = true,
                    value = field.value?.let(field.optionLabel).orEmpty(),
                    onValueChange = {},
                    maxLines = 1,
                    isError = isError,
                    enabled = field.enabled,
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded.value)
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    supportingText = {
                        if (field.showError || baseError == missingDataError) {
                            baseError?.let {
                                Text(
                                    text = it,
                                    color = if (isError) MaterialTheme.colorScheme.error
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                            }
                        } else {
                            Text(" ", style = MaterialTheme.typography.bodyLarge)
                        }
                    },
                )

                if (hasOptions) {
                    ExposedDropdownMenu(
                        expanded = expanded.value,
                        onDismissRequest = { expanded.value = false },
                    ) {
                        field.options!!.forEach { option ->
                            DropdownMenuItem(
                                enabled = field.enabled,
                                text = { Text(field.optionLabel(option)) },
                                onClick = {
                                    expanded.value = false
                                    onValueChange(option)
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    // ---------- SEARCHABLE SELECT (with text query) ----------

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun <TOption> RenderSearchable(
        field: FormField.SearchableSelect<TOption>,
        onValueChange: (TOption?) -> Unit,
        modifier: Modifier = Modifier,
    ) {
        val expanded = remember { mutableStateOf(false) }
        val keyboardController = LocalSoftwareKeyboardController.current

        val missingDataError = stringResource(R.string.form_error_missing_import_data)

        val hasOptions = !field.options.isNullOrEmpty()
        val baseError = when {
            !hasOptions -> missingDataError
            field.error != null -> field.error
            field.required && field.value == null -> stringResource(R.string.form_error_required)
            else -> null
        }
        val isError = (field.showError || baseError == missingDataError) && baseError != null

        val labelColor = when {
            isError -> MaterialTheme.colorScheme.error
            !field.enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            else -> MaterialTheme.colorScheme.onSurface
        }

        // Local search text
        val initialText = field.value?.let(field.optionLabel).orEmpty()
        val queryState = remember(field.key) { mutableStateOf(initialText) }
        val query = queryState.value

        val allOptions = field.options.orElse(emptyList())
        val filteredOptions = if (query.isBlank()) {
            allOptions
        } else {
            allOptions.filter { option ->
                field.optionLabel(option).contains(query, ignoreCase = true)
            }
        }

        Column(
            modifier = modifier.widthIn(max = field.maxWidth),
        ) {
            Text(
                text = field.label,
                color = labelColor,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(bottom = 4.dp),
            )

            ExposedDropdownMenuBox(
                expanded = expanded.value,
                onExpandedChange = {
                    if (hasOptions && field.enabled) {
                        expanded.value = !expanded.value
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { newText ->
                        if (!field.enabled) return@OutlinedTextField
                        queryState.value = newText
                        if (hasOptions) {
                            expanded.value = true
                        }
                    },
                    isError = isError,
                    enabled = field.enabled,
                    maxLines = 1,
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded.value)
                    },
                    supportingText = {
                        if (field.showError || baseError == missingDataError) {
                            baseError?.let {
                                Text(
                                    text = it,
                                    color = if (isError) MaterialTheme.colorScheme.error
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                            }
                        } else {
                            Text(" ", style = MaterialTheme.typography.bodyLarge)
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done,
                        keyboardType = if (field.useNumericKeyboard) {
                            KeyboardType.Number
                        } else {
                            KeyboardType.Text
                        },
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { keyboardController?.hide() },
                    ),
                )

                if (hasOptions) {
                    ExposedDropdownMenu(
                        expanded = expanded.value,
                        onDismissRequest = { expanded.value = false },
                    ) {
                        filteredOptions.forEach { option ->
                            DropdownMenuItem(
                                enabled = field.enabled,
                                text = { Text(field.optionLabel(option)) },
                                onClick = {
                                    // Return selected option
                                    onValueChange(option)

                                    // Clear search text if requested
                                    queryState.value = if (field.clearOnSelect) {
                                        ""
                                    } else {
                                        field.optionLabel(option)
                                    }

                                    expanded.value = false
                                    keyboardController?.hide()
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    // Small helper to avoid nullable boilerplate
    private fun <T> List<T>?.orElse(fallback: List<T>): List<T> =
        this ?: fallback
}