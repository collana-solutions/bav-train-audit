@file:Suppress("UNCHECKED_CAST") // Handled manually

package ch.collanasolutions.bavtrainaudit.ui.common.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * Single entry point to render any [FormField] type as a Material3 component.
 * - [FormField.Text] Simple String input, single or multi line.
 * - [FormField.IntNumber] Uses text + parsing with strict digit rules for integer
 * - [FormField.FloatNumber] Uses text + parsing + intermediates with strict digit rules for float
 * - [FormField.BooleanField] Switch toggle with a label
 * - [FormField.Select] Dropdown provided with a list that can be null
 */
@Composable
fun <T> CustomField(
    field: FormField<T>,
    onValueChange: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (field) {

        is FormField.Text -> {
            val error = field.error
            val requiredError = field.required && field.value.isBlank()
            val isError = field.showError && (error != null || requiredError)

            OutlinedTextField(
                value = field.value,
                onValueChange = { onValueChange(it as T) },
                label = { Text(field.label) },
                isError = isError,
                enabled = field.enabled,
                singleLine = field.singleLine,
                modifier = modifier.widthIn(max = field.maxWidth),
                supportingText = {
                    if (field.showError) {
                        when {
                            error != null -> Text(error)
                            requiredError -> Text("Required")
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            )
        }

        is FormField.IntNumber -> {
            val text = field.value?.toString().orEmpty()
            val error = field.error
            val requiredError = field.required && field.value == null
            val isError = field.showError && (error != null || requiredError)

            OutlinedTextField(
                value = text,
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
                label = { Text(field.label) },
                isError = isError,
                enabled = field.enabled,
                modifier = modifier.widthIn(max = field.maxWidth),
                supportingText = {
                    if (field.showError) {
                        when {
                            error != null -> Text(error)
                            requiredError -> Text("Required")
                        }
                    } else Text(" ")
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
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

            OutlinedTextField(
                value = text,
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
                label = { Text(field.label) },
                isError = isError,
                enabled = field.enabled,
                modifier = modifier.widthIn(max = field.maxWidth),
                supportingText = {
                    if (field.showError) {
                        when {
                            error != null -> Text(error)
                            isIntermediateInvalid -> Text("Invalid number format")
                            requiredError -> Text("Required")
                        }
                    }else Text(" ")
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
        }

        is FormField.BooleanField -> {
            val error = field.error
            // Simple rule: required boolean must be true.
            val requiredError = field.required && !field.value
            val isError = field.showError && (error != null || requiredError)

            val labelColor = when {
                isError -> MaterialTheme.colorScheme.error
                !field.enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                else -> MaterialTheme.colorScheme.onSurface
            }

            Row(
                modifier = modifier
                    .widthIn(max = field.maxWidth)
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = field.label,
                    modifier = Modifier.weight(1f),
                    color = labelColor,
                )
                Switch(
                    checked = field.value,
                    enabled = field.enabled,
                    onCheckedChange = { checked -> onValueChange(checked as T) },
                )
            }

            if (field.showError) {
                when {
                    error != null -> Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )

                    requiredError -> Text(
                        text = "Required",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }

        is FormField.Select<*> -> {
            SelectFieldRenderer.Render(
                field = field as FormField.Select<Any?>,
                onValueChange = onValueChange as (Any?) -> Unit,
                modifier = modifier,
            )
        }
    }
}

/**
 * Preview with:
 * - All supported field types: Text, IntNumber, FloatNumber, BooleanField and Select.
 * - A [FlowRow] to demonstrate `maxWidth` and wrap behaviour.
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
        var ageValue by remember { mutableStateOf<Int?>(null) }
        var salaryValue by remember { mutableStateOf<Float?>(2500.5f) }
        var subscribedValue by remember { mutableStateOf(true) }
        var countryValue by remember { mutableStateOf<String?>(null) }
        var countryValue2 by remember { mutableStateOf<String?>("Switzerland") }

        var showErrors by remember { mutableStateOf(false) }
        var isValid by remember { mutableStateOf<Boolean?>(null) }

        val countries = listOf("", "Switzerland", "Germany", "France", "Italy")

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
                        label = "Name",
                        value = nameValue,
                        enabled = false,
                        required = true,
                        showError = showErrors,
                        maxWidth = 220.dp,
                    ),
                    onValueChange = { nameValue = it },
                )

                CustomField(
                    field = FormField.IntNumber(
                        key = "age",
                        label = "Age",
                        value = ageValue,
                        required = true,
                        showError = showErrors,
                    ),
                    onValueChange = { ageValue = it },
                )

                CustomField(
                    field = FormField.FloatNumber(
                        key = "salary",
                        label = "Monthly salary",
                        value = salaryValue,
                        required = true,
                        showError = showErrors,
                    ),
                    onValueChange = { salaryValue = it },
                )
            }

            CustomField(
                field = FormField.BooleanField(
                    key = "subscribed",
                    label = "Receive newsletter (disabled)",
                    value = subscribedValue,
                    required = false,
                    showError = showErrors,
                    enabled = false,
                    maxWidth = 300.dp,
                ),
                onValueChange = { subscribedValue = it },
            )

            FlowRow(
                maxItemsInEachRow = 3,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CustomField(
                    field = FormField.Select(
                        key = "country",
                        label = "Country",
                        value = countryValue,
                        required = true,
                        showError = showErrors,
                        options = countries,
                        maxWidth = 300.dp,
                        optionLabel = { it },
                    ),
                    onValueChange = { countryValue = it },
                )

                CustomField(
                    field = FormField.Select(
                        key = "country2",
                        label = "Country (disabled)",
                        value = countryValue2,
                        required = true,
                        enabled = false,
                        showError = showErrors,
                        options = countries,
                        maxWidth = 300.dp,
                        optionLabel = { it },
                    ),
                    onValueChange = { countryValue2 = it },
                )
            }

            CustomField(
                field = FormField.Select(
                    key = "department",
                    label = "Department (no options loaded)",
                    value = null,
                    required = true,
                    showError = showErrors,
                    options = null,
                    maxWidth = 500.dp,
                    optionLabel = { it },
                ),
                onValueChange = {},
            )

            Button(
                onClick = {
                    showErrors = true

                    val nameOk = nameValue.isNotBlank()
                    val ageOk = ageValue != null
                    val salaryOk = salaryValue != null
                    val countryOk = !countryValue.isNullOrBlank()

                    isValid = nameOk && ageOk && salaryOk && countryOk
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