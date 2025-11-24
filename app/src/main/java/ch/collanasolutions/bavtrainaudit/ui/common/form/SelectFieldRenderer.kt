package ch.collanasolutions.bavtrainaudit.ui.common.form

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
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

/**
 * Internal renderer for [FormField.Select].
 *
 * Keeps the select-specific UI and logic isolated from [CustomField] while
 * remaining package-private to avoid leaking it as a public API.
 */
internal object SelectFieldRenderer {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun <TOption> Render(
        field: FormField.Select<TOption>,
        onValueChange: (TOption?) -> Unit,
        modifier: Modifier = Modifier,
    ) {
        val expanded = remember { mutableStateOf(false) }

        val missingDataError = "Missing import data for this field"

        val hasOptions = !field.options.isNullOrEmpty()
        val baseError = when {
            !hasOptions -> missingDataError
            field.error != null -> field.error
            field.required && field.value == null -> "Required"
            else -> null
        }
        // Shows error if not null and always if it is missingDataError.
        val isError = (field.showError || baseError == missingDataError) && baseError != null

        ExposedDropdownMenuBox(
            expanded = expanded.value,
            onExpandedChange = {
                if (hasOptions && field.enabled) {
                    expanded.value = !expanded.value
                }
            },
            modifier = modifier.widthIn(max = field.maxWidth),
        ) {
            OutlinedTextField(
                readOnly = true,
                value = field.value?.let(field.optionLabel).orEmpty(),
                onValueChange = {},
                label = { Text(field.label) },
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
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }else Text(" ")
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