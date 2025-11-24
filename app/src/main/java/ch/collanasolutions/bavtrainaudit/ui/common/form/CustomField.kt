package ch.collanasolutions.bavtrainaudit.ui.common.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
 * Generic form field composable that delegates UI rendering to the concrete [FormField] type.
 *
 * This allows you to:
 * - Centralize the visual design of all form fields.
 * - Keep logic for value conversion (String -> Int, etc.) in a single place.
 * - Reuse the same component for Text, Int, Float, Boolean and Select fields.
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

            OutlinedTextField(
                value = field.value,
                onValueChange = { onValueChange(it as T) },
                label = { Text(field.label) },
                isError = error != null,
                singleLine = field.singleLine,
                modifier = modifier.fillMaxWidth(),
                supportingText = {
                    when {
                        error != null -> Text(error)
                        field.required -> Text("Requerido")
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text
                )
            )
        }

        is FormField.IntNumber -> {
            val text = field.value?.toString().orEmpty()
            val error = field.error

            OutlinedTextField(
                value = text,
                onValueChange = { newText ->
                    // Convert the user input into Int? in a safe way.
                    val intValue = newText.toIntOrNull()
                    onValueChange(intValue as T)
                },
                label = { Text(field.label) },
                isError = error != null,
                modifier = modifier.fillMaxWidth(),
                supportingText = {
                    when {
                        error != null -> Text(error)
                        field.required -> Text("Requerido")
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                )
            )
        }

        is FormField.FloatNumber -> {
            val text = field.value?.toString().orEmpty()
            val error = field.error

            OutlinedTextField(
                value = text,
                onValueChange = { newText ->
                    // Accept both comma and dot as decimal separators.
                    val floatValue = newText.replace(',', '.').toFloatOrNull()
                    onValueChange(floatValue as T)
                },
                label = { Text(field.label) },
                isError = error != null,
                modifier = modifier.fillMaxWidth(),
                supportingText = {
                    when {
                        error != null -> Text(error)
                        field.required -> Text("Requerido")
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                )
            )
        }

        is FormField.BooleanField -> {
            Row(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = field.label,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = field.value,
                    onCheckedChange = { checked -> onValueChange(checked as T) }
                )
            }

            // Use safe call + let to avoid smart cast issue on open property
            field.error?.let { errorText ->
                Text(
                    text = errorText,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        is FormField.Select<*> -> {
            // Delegate to a dedicated composable to keep CustomField clean.
            @Suppress("UNCHECKED_CAST")
            SelectField(
                field = field as FormField.Select<Any?>,
                onValueChange = onValueChange as (Any?) -> Unit,
                modifier = modifier
            )
        }
    }
}

/**
 * Specialized composable for Select fields using ExposedDropdownMenuBox.
 *
 * It handles:
 * - Expanded state of the dropdown.
 * - Deriving a user-friendly error message when there are no options.
 * - Basic required-field handling when no value is selected.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <TOption> SelectField(
    field: FormField.Select<TOption>,
    onValueChange: (TOption?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val expanded = remember { mutableStateOf(false) }

    // If options list is null or empty, we show a "missing information" error.
    val hasOptions = !field.options.isNullOrEmpty()
    val effectiveError = when {
        !hasOptions -> "Falta información para este campo"
        field.error != null -> field.error
        field.required && field.value == null -> "Requerido"
        else -> null
    }

    ExposedDropdownMenuBox(
        expanded = expanded.value,
        onExpandedChange = {
            if (hasOptions) expanded.value = !expanded.value
        },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            readOnly = true,
            value = field.value?.let(field.optionLabel).orEmpty(),
            onValueChange = {},
            label = { Text(field.label) },
            isError = effectiveError != null,
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded.value)
            },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            supportingText = {
                effectiveError?.let { Text(it) }
            }
        )

        if (hasOptions) {
            ExposedDropdownMenu(
                expanded = expanded.value,
                onDismissRequest = { expanded.value = false },
            ) {
                field.options!!.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(field.optionLabel(option)) },
                        onClick = {
                            expanded.value = false
                            onValueChange(option)
                        }
                    )
                }
            }
        }
    }
}

/**
 * Preview showing all supported field types:
 * - Text
 * - IntNumber
 * - FloatNumber
 * - BooleanField
 * - Select with options
 * - Select with null options (to show the "missing information" error)
 *
 * Each field uses local state so you can interact with them in the preview.
 */
@Preview(showBackground = true, name = "CustomField – All Types")
@Composable
private fun CustomFieldPreview() {
    MaterialTheme {
        // Local state for each example field
        var nameValue by remember { mutableStateOf("John Doe") }
        var ageValue by remember { mutableStateOf<Int?>(30) }
        var salaryValue by remember { mutableStateOf<Float?>(2500.5f) }
        var subscribedValue by remember { mutableStateOf(true) }
        var countryValue by remember { mutableStateOf<String?>(null) }

        val countries = listOf("", "Switzerland", "Germany", "France", "Italy")

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Text field example
            CustomField(
                field = FormField.Text(
                    key = "name",
                    label = "Name",
                    value = nameValue,
                    required = true
                ),
                onValueChange = { nameValue = it }
            )

            // Int field example
            CustomField(
                field = FormField.IntNumber(
                    key = "age",
                    label = "Age",
                    value = ageValue,
                    required = true
                ),
                onValueChange = { ageValue = it }
            )

            // Float field example
            CustomField(
                field = FormField.FloatNumber(
                    key = "salary",
                    label = "Monthly salary",
                    value = salaryValue,
                    required = false
                ),
                onValueChange = { salaryValue = it }
            )

            // Boolean field example
            CustomField(
                field = FormField.BooleanField(
                    key = "subscribed",
                    label = "Receive newsletter",
                    value = subscribedValue,
                    required = false
                ),
                onValueChange = { subscribedValue = it }
            )

            // Select field with options
            CustomField(
                field = FormField.Select(
                    key = "country",
                    label = "Country",
                    value = countryValue,
                    required = true,
                    options = countries,
                    optionLabel = { it }
                ),
                onValueChange = { countryValue = it }
            )

            // Select field with null options to show "missing information" error
            CustomField(
                field = FormField.Select(
                    key = "department",
                    label = "Department (no options loaded)",
                    value = null,
                    required = true,
                    options = null, // Triggers "Falta información para este campo"
                    optionLabel = { it ?: "" }
                ),
                onValueChange = {}
            )
        }
    }
}