package ch.collanasolutions.bavtrainaudit.ui.common.form

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Internal renderer for [FormField.Select].
 *
 * - Used only from [CustomField], never directly from screens.
 * - Applies the same design rules as other fields:
 *   fixed label above the control, error handling, enabled/disabled and maxWidth.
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

        val labelColor = when {
            isError -> MaterialTheme.colorScheme.error
            !field.enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            else -> MaterialTheme.colorScheme.onSurface
        }

        Column(
            modifier = modifier.widthIn(max = field.maxWidth),
        ) {
            // Fixed label above the select field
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
                    // label removed so it does not float inside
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
                            // Reserve space even when there's no error
                            Text(" ",  style = MaterialTheme.typography.bodyLarge)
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
}