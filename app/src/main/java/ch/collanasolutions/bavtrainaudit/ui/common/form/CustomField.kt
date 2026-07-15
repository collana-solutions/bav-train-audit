// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
@file:Suppress("UNCHECKED_CAST") // Handled manually

package ch.collanasolutions.bavtrainaudit.ui.common.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.time.LocalDateTime
import ch.collanasolutions.bavtrainaudit.R

/**
 * Single entry point to render any [FormField] type as a Material3 component.
 * - [FormField.Text]             Simple String input, single or multi line.
 * - [FormField.IntNumber]        Integer with strict digit parsing.
 * - [FormField.FloatNumber]      Float with strict digit parsing and intermediate states ("4,").
 * - [FormField.Select]           Dropdown provided with a list that can be null.
 * - [FormField.SearchableSelect] Dropdown with search box.
 * - [FormField.Time]             Simple hours/minutes selector (no system time picker).
 *
 * Design:
 * - Labels for text/number fields can be rendered either outside the field (above)
 *   or inside as the TextField label, depending on [FormField.Text.outsideLabel] and equivalents.
 * - Labels and helper/error text use `bodyLarge` bold to match the Select style.
 *
 * Keyboard:
 * - By default, text/number fields use `ImeAction.Next` and move focus next on Next.
 * - You can override this with [keyboardOptions] and/or [keyboardActions].
 */
@Composable
fun <T> CustomField(
    field: FormField<T>,
    onValueChange: (T) -> Unit,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions? = null,
    keyboardActions: KeyboardActions? = null,
) {
    // Common style/value definitions for all branches
    val labelTextStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
    val helperTextStyle = MaterialTheme.typography.bodyLarge
    val normalLabelColor = MaterialTheme.colorScheme.onSurface
    val disabledLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
    val errorLabelColor = MaterialTheme.colorScheme.error

    val focusManager = LocalFocusManager.current
    val defaultKeyboardActions = KeyboardActions(
        onNext = { focusManager.moveFocus(FocusDirection.Down) },
    )
    val resolvedKeyboardActions = keyboardActions ?: defaultKeyboardActions

    when (field) {

        is FormField.Text -> {

            val error = field.error
            val requiredError = field.required && field.value.isBlank()
            val isError = field.showError && (error != null || requiredError)

            val labelColor = when {
                isError -> errorLabelColor
                !field.enabled -> disabledLabelColor
                else -> normalLabelColor
            }

            // If caller didn't provide keyboardOptions, we set imeAction = Next by default.
            val baseOptions = keyboardOptions ?: KeyboardOptions.Default
            val effectiveKeyboardOptions = baseOptions

            Column(
                modifier = modifier.widthIn(max = field.maxWidth),
            ) {
                if (field.outsideLabel) {
                    Text(
                        text = field.label,
                        color = labelColor,
                        style = labelTextStyle,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }

                OutlinedTextField(
                    value = field.value,
                    onValueChange = { onValueChange(it as T) },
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
                    trailingIcon = if (field.showSearch) {
                        {
                            val hasText = field.value.isNotBlank()
                            IconButton(
                                onClick = { onValueChange("" as T) },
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
                        }
                    } else {
                        null
                    },
                    isError = isError,
                    enabled = field.enabled,
                    visualTransformation =
                        if (field.isPassword) PasswordVisualTransformation()
                        else VisualTransformation.None,
                    singleLine = field.singleLine,
                    minLines = if (field.singleLine) 1 else 6,
                    modifier = Modifier.fillMaxWidth(),
                    supportingText = {
                        if (field.showError) {
                            when {
                                error != null -> Text(
                                    text = error,
                                    style = helperTextStyle,
                                )

                                requiredError -> Text(
                                    text = stringResource(R.string.form_error_required),
                                    style = helperTextStyle,
                                )
                            }
                        } else {
                            Text(" ", style = helperTextStyle)
                        }
                    },
                    keyboardOptions = effectiveKeyboardOptions,
                    keyboardActions = resolvedKeyboardActions,
                )
            }
        }

        is FormField.TextSeparated -> {
            val parts = field.value.split("-")
            var part1 by remember(field.key) { mutableStateOf(parts.getOrNull(0)?.uppercase() ?: "") }
            var part2 by remember(field.key) { mutableStateOf(parts.getOrNull(1)?.uppercase() ?: "") }

            val error = field.error
            
            // Validation: part1 must be 1-3 capital letters, part2 must be up to 10 capital letters
            val part1Valid = part1.isEmpty() || (part1.length in 1..3 && part1.all { it.isLetter() && it.isUpperCase() })
            val part2Valid = part2.isEmpty() || (part2.length <= 10 && part2.all { it.isLetter() && it.isUpperCase() })
            
            val requiredError = field.required && (part1.isBlank() || part2.isBlank())
            val validationError = !part1Valid || !part2Valid
            val isError = field.showError && (error != null || requiredError || validationError)

            val labelColor = when {
                isError -> errorLabelColor
                !field.enabled -> disabledLabelColor
                else -> normalLabelColor
            }

            val baseOptions = keyboardOptions ?: KeyboardOptions.Default
            val effectiveKeyboardOptions = baseOptions

            Column(
                modifier = modifier.widthIn(max = field.maxWidth),
            ) {
                if (field.outsideLabel) {
                    Text(
                        text = field.label,
                        color = labelColor,
                        style = labelTextStyle,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }

                // Row with two text fields separated by hyphen
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    // First field (1-3 capital letters)
                    OutlinedTextField(
                        value = part1,
                        onValueChange = { newValue ->
                            val filtered = newValue.uppercase().filter { it.isLetter() }.take(3)
                            part1 = filtered
                            // Update combined value
                            onValueChange("$filtered-$part2" as T)
                        },
                        isError = isError && !part1Valid,
                        enabled = field.enabled,
                        singleLine = true,
                        modifier = Modifier.weight(0.3f),
                        keyboardOptions = effectiveKeyboardOptions,
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Next) }
                        ),
                    )

                    // Hyphen separator
                    Text(
                        text = "-",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = 8.dp)
                    )

                    // Second field (up to 10 capital letters)
                    OutlinedTextField(
                        value = part2,
                        onValueChange = { newValue ->
                            val filtered = newValue.uppercase().filter { it.isLetter() }.take(10)
                            part2 = filtered
                            // Update combined value
                            onValueChange("$part1-$filtered" as T)
                        },
                        isError = isError && !part2Valid,
                        enabled = field.enabled,
                        singleLine = true,
                        modifier = Modifier.weight(0.7f),
                        keyboardOptions = effectiveKeyboardOptions,
                        keyboardActions = resolvedKeyboardActions,
                    )
                }

                // Supporting text for errors
                if (field.showError) {
                    when {
                        error != null -> Text(
                            text = error,
                            style = helperTextStyle,
                            color = errorLabelColor,
                            modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                        )

                        requiredError -> Text(
                            text = stringResource(R.string.form_error_required),
                            style = helperTextStyle,
                            color = errorLabelColor,
                            modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                        )

                        validationError -> Text(
                            text = "Format: 1-3 letters - up to 10 letters (e.g., CH-HOLCH)",
                            style = helperTextStyle,
                            color = errorLabelColor,
                            modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                        )
                    }
                } else {
                    // Keep consistent height
                    Text(
                        text = " ",
                        style = helperTextStyle,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                    )
                }
            }
        }

        is FormField.IntNumber -> {
            val text = field.value?.toString().orEmpty()
            val error = field.error
            val requiredError = field.required && field.value == null
            val isError = field.showError && (error != null || requiredError)

            val labelColor = when {
                isError -> errorLabelColor
                !field.enabled -> disabledLabelColor
                else -> normalLabelColor
            }

            val baseOptions = keyboardOptions ?: KeyboardOptions.Default
            val effectiveKeyboardOptions = if (keyboardOptions == null) {
                baseOptions.copy(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next,
                )
            } else {
                baseOptions.copy(
                    keyboardType = KeyboardType.Number,
                )
            }

            Column(
                modifier = modifier.widthIn(max = field.maxWidth),
            ) {
                if (field.outsideLabel) {
                    Text(
                        text = field.label,
                        color = labelColor,
                        style = labelTextStyle,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }

                OutlinedTextField(
                    value = text,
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
                        // Allow empty → null
                        if (newText.isBlank()) {
                            onValueChange(null as T)
                            return@OutlinedTextField
                        }

                        // Only digits allowed; ignore invalid characters.
                        val isValidIntText = newText.all { it.isDigit() }
                        if (!isValidIntText) return@OutlinedTextField

                        val intValue = newText.toIntOrNull()
                        if (intValue != null) {
                            onValueChange(intValue as T)
                        }
                    },
                    isError = isError,
                    enabled = field.enabled,
                    modifier = Modifier.fillMaxWidth(),
                    supportingText = {
                        if (field.showError) {
                            when {
                                error != null -> Text(
                                    text = error,
                                    style = helperTextStyle,
                                )

                                requiredError -> Text(
                                    text = stringResource(R.string.form_error_required),
                                    style = helperTextStyle,
                                )
                            }
                        } else {
                            // Keep consistent height when there is no error
                            Text(" ", style = helperTextStyle)
                        }
                    },
                    keyboardOptions = effectiveKeyboardOptions,
                    keyboardActions = resolvedKeyboardActions,
                )
            }
        }

        is FormField.FloatNumber -> {
            val error = field.error

            // Local text state to allow intermediate values like "4," or "4."
            var text by remember(field.key) {
                mutableStateOf(field.value?.toString().orEmpty())
            }

            val normalizedForError = text.replace(',', '.')
            val parsedForError = normalizedForError.toFloatOrNull()
            val isIntermediateInvalid =
                text.isNotBlank() && (parsedForError == null || !normalizedForError.last()
                    .isDigit())
            val requiredError = field.required && field.value == null
            val isError =
                field.showError && (error != null || requiredError || isIntermediateInvalid)

            val labelColor = when {
                isError -> errorLabelColor
                !field.enabled -> disabledLabelColor
                else -> normalLabelColor
            }

            val baseOptions = keyboardOptions ?: KeyboardOptions.Default
            val effectiveKeyboardOptions = if (keyboardOptions == null) {
                baseOptions.copy(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next,
                )
            } else {
                baseOptions.copy(
                    keyboardType = KeyboardType.Number,
                )
            }

            Column(
                modifier = modifier.widthIn(max = field.maxWidth),
            ) {
                if (field.outsideLabel) {
                    Text(
                        text = field.label,
                        color = labelColor,
                        style = labelTextStyle,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }

                OutlinedTextField(
                    value = text,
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
                        if (newText.isBlank()) {
                            text = ""
                            onValueChange(null as T)
                            return@OutlinedTextField
                        }

                        // Only digits and decimal separators allowed.
                        val isPotentialFloat = newText.all { ch ->
                            ch.isDigit() || ch == '.' || ch == ','
                        }
                        if (!isPotentialFloat) return@OutlinedTextField

                        // Keep visible text as typed ("4,", "4.5", etc.).
                        text = newText

                        val normalized = newText.replace(',', '.')
                        val floatValue = normalized.toFloatOrNull()

                        // If parse fails or last char is not a digit ("4," / "4."), value is null.
                        if (floatValue == null || !normalized.last().isDigit()) {
                            onValueChange(null as T)
                        } else {
                            onValueChange(floatValue as T)
                        }
                    },
                    isError = isError,
                    enabled = field.enabled,
                    modifier = Modifier.fillMaxWidth(),
                    supportingText = {
                        if (field.showError) {
                            when {
                                error != null -> Text(
                                    text = error,
                                    style = helperTextStyle,
                                )

                                isIntermediateInvalid -> Text(
                                    text = stringResource(R.string.form_error_invalid_number_format),
                                    style = helperTextStyle,
                                )

                                requiredError -> Text(
                                    text = stringResource(R.string.form_error_required),
                                    style = helperTextStyle,
                                )
                            }
                        } else {
                            // Keep consistent height when there is no error
                            Text(" ", style = helperTextStyle)
                        }
                    },
                    keyboardOptions = effectiveKeyboardOptions,
                    keyboardActions = resolvedKeyboardActions,
                )
            }
        }

        is FormField.Select<*> -> {
            SelectFieldRenderer.Render(
                field = field as FormField.Select<Any?>,
                onValueChange = onValueChange as (Any?) -> Unit,
                modifier = modifier,
            )
        }

        is FormField.SearchableSelect<*> -> {
            SelectFieldRenderer.RenderSearchable(
                field = field as FormField.SearchableSelect<Any?>,
                onValueChange = onValueChange as (Any?) -> Unit,
                modifier = modifier,
            )
        }

        is FormField.Time -> {
            TimeFieldRenderer.Render(
                field = field,
                onValueChange = onValueChange as (LocalDateTime?) -> Unit,
                modifier = modifier,
            )
        }
    }
}

/**
 * Preview with:
 * - All supported field types: Text, IntNumber, FloatNumber, Select, SearchableSelect, Time.
 * - A [FlowRow] to demonstrate `maxWidth` and wrap behaviour.
 * - Keyboard navigation: Next from Name → Age → Salary.
 * - A validation button that toggles `showError` and performs simple checks.
 *
 * This preview is only for visual/debug use and should not be referenced from production code.
 */
@OptIn(ExperimentalLayoutApi::class)
@Preview(showBackground = true, name = "CustomField – All Types with Validation")
@Composable
private fun CustomFieldPreview() {
    MaterialTheme {
        var nameValue by remember { mutableStateOf("John Doe") }
        var ageValue by remember { mutableStateOf<Int?>(4) }
        var salaryValue by remember { mutableStateOf<Float?>(2500.5f) }
        var countryValue by remember { mutableStateOf<String?>(null) }
        var countrySearchValue by remember { mutableStateOf<String?>(null) }
        var timeValue by remember { mutableStateOf<LocalDateTime?>(LocalDateTime.now().withHour(9).withMinute(30)) }

        var showErrors by remember { mutableStateOf(false) }
        var isValid by remember { mutableStateOf<Boolean?>(null) }

        val countries = listOf("", "Switzerland", "Germany", "France", "Italy")
        val focusManager = LocalFocusManager.current

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FlowRow(
                maxItemsInEachRow = 3,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CustomField(
                    field = FormField.Text(
                        key = "name",
                        label = "Name (searchable)",
                        value = nameValue,
                        enabled = true,
                        required = false,
                        showError = showErrors,
                        maxWidth = 220.dp,
                        outsideLabel = false,
                        showSearch = true, // demo of trailing search icon
                    ),
                    onValueChange = { nameValue = it },
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Next) },
                    ),
                )

                CustomField(
                    field = FormField.IntNumber(
                        key = "age",
                        label = "Age",
                        value = ageValue,
                        required = true,
                        enabled = false,
                        showError = showErrors,
                    ),
                    onValueChange = { ageValue = it },
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Next) },
                    ),
                )

                CustomField(
                    field = FormField.FloatNumber(
                        key = "salary",
                        label = "Monthly salary",
                        value = salaryValue,
                        showError = showErrors,
                    ),
                    onValueChange = { salaryValue = it },
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Next) },
                    ),
                )
            }

            FlowRow(
                maxItemsInEachRow = 3,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CustomField(
                    field = FormField.Select(
                        key = "country",
                        label = "Country",
                        value = countryValue,
                        required = false,
                        showError = showErrors,
                        options = countries,
                        maxWidth = 250.dp,
                        optionLabel = { it },
                    ),
                    onValueChange = { countryValue = it },
                )

                CustomField(
                    field = FormField.SearchableSelect(
                        key = "countrySearch",
                        label = "Country (searchable)",
                        value = countrySearchValue,
                        showError = showErrors,
                        options = countries,
                        maxWidth = 250.dp,
                        optionLabel = { it },
                    ),
                    onValueChange = { countrySearchValue = it },
                )

                CustomField(
                    field = FormField.Time(
                        key = "time",
                        label = "Time",
                        value = timeValue,
                        showError = showErrors,
                    ),
                    onValueChange = { timeValue = it },
                )
            }

            Button(
                onClick = {
                    showErrors = true

                    val nameOk = nameValue.isNotBlank()
                    val ageOk = ageValue != null
                    val salaryOk = salaryValue != null
                    val countryOk = !countryValue.isNullOrBlank()
                    val timeOk = timeValue != null

                    isValid = nameOk && ageOk && salaryOk && countryOk && timeOk
                },
                modifier = Modifier.padding(top = 16.dp),
            ) {
                Text("Validate")
            }

            isValid?.let { valid ->
                val color = if (valid) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
                val text = if (valid) "Form is valid" else "Form has errors"
                Text(
                    text = text,
                    color = color,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}