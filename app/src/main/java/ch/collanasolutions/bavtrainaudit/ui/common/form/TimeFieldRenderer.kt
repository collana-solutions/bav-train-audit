// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.common.form

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ch.collanasolutions.bavtrainaudit.R
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Internal renderer for [FormField.Time].
 * - Simple HH:mm selector with two small numeric fields.
 */
internal object TimeFieldRenderer {

    @Composable
    fun Render(
        field: FormField.Time,
        onValueChange: (LocalDateTime?) -> Unit,
        modifier: Modifier = Modifier,
    ) {
        val baseError = field.error
        val requiredError = field.required && field.value == null

        // Local text state for hours and minutes (2-digit, but we accept 1-digit during typing).
        val initialHour = field.value?.hour?.toString()?.padStart(2, '0') ?: ""
        val initialMinute = field.value?.minute?.toString()?.padStart(2, '0') ?: ""

        var hourText by remember(field.key + "_hour") { mutableStateOf(initialHour) }
        var minuteText by remember(field.key + "_minute") { mutableStateOf(initialMinute) }
        
        // Update text fields when field.value changes externally
        androidx.compose.runtime.LaunchedEffect(field.value) {
            hourText = field.value?.hour?.toString()?.padStart(2, '0') ?: ""
            minuteText = field.value?.minute?.toString()?.padStart(2, '0') ?: ""
        }

        val hourInt = hourText.toIntOrNull()
        val minuteInt = minuteText.toIntOrNull()

        val hourInRange = hourInt == null || (hourInt in 0..23)
        val minuteInRange = minuteInt == null || (minuteInt in 0..59)
        val rangeError = (hourInt != null && !hourInRange) || (minuteInt != null && !minuteInRange)

        val isError = field.showError && (
                baseError != null ||
                        requiredError ||
                        rangeError
                )

        val labelColor = when {
            isError -> MaterialTheme.colorScheme.error
            !field.enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            else -> MaterialTheme.colorScheme.onSurface
        }

        val helperTextStyle = MaterialTheme.typography.bodyLarge
        val centeredTextStyle: TextStyle =
            LocalTextStyle.current.copy(textAlign = TextAlign.Center)

        Column(
            modifier = modifier.widthIn(max = field.maxWidth),
        ) {
            Text(
                text = field.label,
                color = labelColor,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(bottom = 4.dp),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
            ) {
                // Hours
                OutlinedTextField(
                    value = hourText,
                    onValueChange = { newText ->
                        if (!field.enabled) return@OutlinedTextField

                        // Allow empty → null
                        if (newText.isBlank()) {
                            hourText = ""
                            updateTime(hourText = "", minuteText = minuteText, onValueChange)
                            return@OutlinedTextField
                        }

                        // Only digits and max 2 chars
                        if (!newText.all { it.isDigit() } || newText.length > 2) return@OutlinedTextField

                        hourText = newText
                        updateTime(hourText = newText, minuteText = minuteText, onValueChange)
                    },
                    isError = isError,
                    enabled = field.enabled,
                    modifier = Modifier.widthIn(min = 56.dp, max = 64.dp),
                    singleLine = true,
                    textStyle = centeredTextStyle,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions.Default,
                )

                // Separator ":"
                Text(
                    text = ":",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 30.sp,
                        color = labelColor
                    ),
                    modifier = Modifier.padding(horizontal = 2.dp, vertical = 8.dp),
                )

                // Minutes
                OutlinedTextField(
                    value = minuteText,
                    onValueChange = { newText ->
                        if (!field.enabled) return@OutlinedTextField

                        if (newText.isBlank()) {
                            minuteText = ""
                            updateTime(hourText = hourText, minuteText = "", onValueChange)
                            return@OutlinedTextField
                        }

                        if (!newText.all { it.isDigit() } || newText.length > 2) return@OutlinedTextField

                        minuteText = newText
                        updateTime(hourText = hourText, minuteText = newText, onValueChange)
                    },
                    isError = isError,
                    enabled = field.enabled,
                    modifier = Modifier.widthIn(min = 56.dp, max = 64.dp),
                    singleLine = true,
                    textStyle = centeredTextStyle,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions.Default,
                )
            }

            if (field.showError) {
                when {
                    baseError != null -> Text(
                        text = baseError,
                        color = MaterialTheme.colorScheme.error,
                        style = helperTextStyle,
                    )

                    rangeError -> Text(
                        text = "\t00–23 : 00–59",
                        color = MaterialTheme.colorScheme.error,
                        style = helperTextStyle,
                    )

                    requiredError -> Text(
                        text = "\t${stringResource(R.string.form_error_required)}",
                        color = MaterialTheme.colorScheme.error,
                        style = helperTextStyle,
                    )
                }
            }
        }
    }

    private fun updateTime(
        hourText: String,
        minuteText: String,
        onValueChange: (LocalDateTime?) -> Unit,
    ) {
        val h = hourText.toIntOrNull()
        val m = minuteText.toIntOrNull()

        if (h == null || m == null || h !in 0..23 || m !in 0..59) {
            onValueChange(null)
        } else {
            onValueChange(LocalDate.now().atTime(h, m))
        }
    }
}