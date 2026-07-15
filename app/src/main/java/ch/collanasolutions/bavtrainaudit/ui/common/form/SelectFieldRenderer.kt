// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.common.form

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

        val optionTextStyle = MaterialTheme.typography.bodyLarge.copy(
            textIndent = TextIndent(
                firstLine = 0.sp,
                restLine = 50.sp,
            ),
        )

        val labelTextStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)


        Column(
            modifier = modifier.widthIn(max = field.maxWidth),
        ) {
            if (field.outsideLabel)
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
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.onPrimary),
            ) {
                OutlinedTextField(
                    readOnly = true,
                    label = if (field.outsideLabel) {
                        null
                    } else {
                        {
                            Text(
                                text = field.label,
                                color = labelColor,
                                style = labelTextStyle,
                            )
                        }
                    },
                    value = field.value?.let(field.optionLabel).orEmpty(),
                    onValueChange = {},
                    maxLines = field.maxLines,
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
                        modifier = Modifier.background(MaterialTheme.colorScheme.onPrimary)
                    ) {
                        field.options!!.forEachIndexed { index, option ->
                            if (index > 0) {
                                HorizontalDivider()
                            }
                            DropdownMenuItem(
                                enabled = field.enabled,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.onPrimary),
                                text = {
                                    Text(
                                        text = field.optionLabel(option),
                                        style = optionTextStyle,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                onClick = {
                                    expanded.value = false
                                    onValueChange(option)
                                },
                                contentPadding = PaddingValues(12.dp),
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

        val optionTextStyle = MaterialTheme.typography.bodyLarge.copy(
            textIndent = TextIndent(
                firstLine = 0.sp,
                restLine = 50.sp,
            ),
        )

        val labelTextStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)


        // Local search text
        val initialText = field.value?.let(field.optionLabel).orEmpty()
        val queryState = remember(field.key) { mutableStateOf(initialText) }
        
        // Update queryState when field.value changes externally
        androidx.compose.runtime.LaunchedEffect(field.value) {
            queryState.value = field.value?.let(field.optionLabel).orEmpty()
        }
        
        val query = queryState.value

        val allOptions: List<TOption> = field.options ?: emptyList()
        val filteredOptions = if (query.isBlank()) {
            emptyList() // Don't show all options when no search query
        } else {
            allOptions
                .filter { option ->
                    field.optionLabel(option).contains(query, ignoreCase = true)
                }
                .sortedWith { a, b ->
                    val labelA = field.optionLabel(a)
                    val labelB = field.optionLabel(b)
                    
                    // Calculate match priority (lower = better)
                    fun matchPriority(label: String): Int = when {
                        label.equals(query, ignoreCase = true) -> 0 // Exact match
                        label.startsWith(query, ignoreCase = true) -> 1 // Starts with
                        else -> 2 // Contains (substring)
                    }
                    
                    val priorityA = matchPriority(labelA)
                    val priorityB = matchPriority(labelB)
                    
                    // Primary sort: by match priority
                    // Secondary sort: alphabetically within same priority
                    if (priorityA != priorityB) {
                        priorityA.compareTo(priorityB)
                    } else {
                        labelA.compareTo(labelB, ignoreCase = true)
                    }
                }
                .take(50) // Limit to 50 results to prevent OOM with large datasets
        }

        Column(
            modifier = modifier.widthIn(max = field.maxWidth),
        ) {
            if (field.outsideLabel)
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
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.onPrimary),
            ) {
                OutlinedTextField(
                    value = query,
                    label = if (field.outsideLabel) {
                        null
                    } else {
                        {
                            Text(
                                text = field.label,
                                color = labelColor,
                                style = labelTextStyle,
                            )
                        }
                    },
                    onValueChange = { newText ->
                        if (!field.enabled) return@OutlinedTextField
                        queryState.value = newText
                        if (newText.isBlank()) {
                            onValueChange(null)
                        }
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
                        val hasText = queryState.value.isNotBlank()
                        IconButton(
                            onClick = {
                                queryState.value = ""
                                onValueChange(null)
                            },
                            enabled = field.enabled,
                        ) {
                            Icon(
                                imageVector = if (hasText) Icons.Filled.SearchOff else Icons.Filled.Search,
                                contentDescription = if (hasText) {
                                    "Clear search"
                                } else {
                                    "Search"
                                },
                            )
                        }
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
                        modifier = Modifier.background(MaterialTheme.colorScheme.onPrimary),

                        ) {
                        filteredOptions.forEachIndexed { index, option ->
                            if (index > 0) {
                                HorizontalDivider()
                            }
                            DropdownMenuItem(
                                enabled = field.enabled,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.onPrimary),
                                text = {
                                    Text(
                                        text = field.optionLabel(option),
                                        style = optionTextStyle,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                onClick = {
                                    onValueChange(option)

                                    queryState.value = if (field.clearOnSelect) {
                                        ""
                                    } else {
                                        field.optionLabel(option)
                                    }

                                    expanded.value = false
                                    keyboardController?.hide()
                                },
                                contentPadding = PaddingValues(12.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}