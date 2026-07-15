// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.common.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import ch.collanasolutions.bavtrainaudit.ui.common.CustomButton
import ch.collanasolutions.bavtrainaudit.ui.theme.BAVTrainAuditTheme

/**
 * Basic confirmation dialog with:
 *
 * - Leading icon next to the title.
 * - Body text that supports inline bold highlighting via a simple markup.
 * - "Confirm" and "Cancel" actions using [CustomButton].
 *
 * Highlighting rule for [text]:
 * Any segment wrapped with three asterisks on each side will be rendered in **bold**.
 *
 * Example:
 * - Raw: "Lorem ipsum with ID ***234234*** and ref ***ABC123***"
 * - Visible: "Lorem ipsum with ID 234234 and ref ABC123"
 *   where "234234" and "ABC123" are bold, and the `***` markers are not shown.
 *
 * The dialog visibility is controlled externally via [visible] to keep state hoisted.
 *
 * @param visible Whether the dialog should be shown.
 * @param onDismiss Callback invoked when the dialog is dismissed (outside tap or back press).
 * @param title Title text displayed next to the [icon].
 * @param text Body text with optional inline bold markup using `***...***`.
 * @param icon Icon displayed on the left of the title. Defaults to Icons.Default.Delete.
 * @param confirmText Text label for the confirm button.
 * @param cancelText Text label for the cancel button.
 * @param onConfirm Callback invoked when the confirm button is pressed.
 * @param onCancel Callback invoked when the cancel button is pressed.
 * @param withConfirmation State and callback for the confirmation switch.
 */
@Composable
fun EmailDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    title: String,
    text: String,
    icon: ImageVector = Icons.Default.Delete,
    confirmText: String = stringResource(ch.collanasolutions.bavtrainaudit.R.string.dialog_confirm),
    cancelText: String = stringResource(ch.collanasolutions.bavtrainaudit.R.string.cancel),
    withConfirmation: Boolean = true,
    onWithConfirmationChange: (Boolean) -> Unit = {},
    onConfirm: () -> Unit,
    onCancel: () -> Unit = onDismiss,
) {
    if (!visible) return

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            shape = RoundedCornerShape(4.dp),
            color = Color.White,
            shadowElevation = 8.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Title row with leading icon
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color(0xFFB71C1C),
                        modifier = Modifier
                            .size(34.dp)
                            .padding(end = 8.dp)
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.Black,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Body text, slightly indented to align visually with the title text
                Row {
                    Spacer(modifier = Modifier.width(40.dp))
                    Text(
                        text = buildHighlightedText(text),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Black
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Switch for "With confirmation"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 40.dp, end = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(ch.collanasolutions.bavtrainaudit.R.string.email_dialog_with_confirmation),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Black
                    )
                    Switch(
                        checked = withConfirmation,
                        onCheckedChange = onWithConfirmationChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFFB71C1C),
                            checkedTrackColor = Color(0xFFB71C1C).copy(alpha = 0.5f),
                            uncheckedThumbColor = Color.Gray,
                            uncheckedTrackColor = Color.LightGray
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action buttons row (Cancel + Confirm)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 40.dp, end = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Cancel button, using a neutral (black) color
                    CustomButton(
                        fillMaxWidth = false,
                        color = Color.Black,
                        onClick = {
                            onCancel()
                            onDismiss()
                        },
                    ) {
                        Text(cancelText)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Confirm button, uses the default accent color of CustomButton
                    CustomButton(
                        fillMaxWidth = false,
                        onClick = {
                            onConfirm()
                            onDismiss()
                        },
                    ) {
                        Text(confirmText)
                    }
                }
            }
        }
    }
}

/**
 * Builds an [AnnotatedString] from the raw [text], applying bold style to segments
 * wrapped with triple asterisks (`***`) and removing the markers from the final output.
 * @param text Raw input string to render.
 * @return [AnnotatedString] with bold spans applied to matching segments and markers removed.
 */
private fun buildHighlightedText(text: String): AnnotatedString {
    // Regex to match ***bold-content*** (non-greedy)
    val regex = Regex("""\*\*\*(.+?)\*\*\*""")
    val builder = AnnotatedString.Builder()
    var lastIndex = 0

    // Iterate over all matches in the input text
    for (match in regex.findAll(text)) {
        val start = match.range.first
        val end = match.range.last + 1
        val boldContent = match.groups[1]?.value ?: ""

        // Append normal text before the matched segment
        if (start > lastIndex) {
            builder.append(text.substring(lastIndex, start))
        }

        // Append the inner content of ***...*** in bold (without the markers)
        builder.pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
        builder.append(boldContent)
        builder.pop()

        lastIndex = end
    }

    // Append any remaining text after the last match
    if (lastIndex < text.length) {
        builder.append(text.substring(lastIndex))
    }

    return builder.toAnnotatedString()
}

/**
 * Preview of [BasicDialog] showing how inline bold highlighting works
 * when passing values wrapped with `***`.
 */
@Preview(
    showBackground = true, widthDp = 760, heightDp = 640, name = "BasicDialog Preview"
)
@Composable
fun EmailDialogPreview() {
    BAVTrainAuditTheme {
        Box(
            modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
        ) {
            var withConfirmation by remember { mutableStateOf(true) }
            EmailDialog(
                visible = true,
                onDismiss = {},
                title = "Send Email",
                text = "This will send an email report with PDF and CSV file.",
                confirmText = "Send",
                cancelText = "Cancel",
                withConfirmation = withConfirmation,
                onWithConfirmationChange = { withConfirmation = it },
                onConfirm = {},
            )
        }
    }
}
