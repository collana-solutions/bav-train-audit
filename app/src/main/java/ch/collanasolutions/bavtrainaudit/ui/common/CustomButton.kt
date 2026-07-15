// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.common


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ch.collanasolutions.bavtrainaudit.ui.theme.BAVTrainAuditTheme

/**
 * Button white with colored borders and needed parameters.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CustomButton(
    enabled: Boolean = true,
    fillMaxWidth: Boolean = true,
    height: Dp = 56.dp,
    color: Color = Color(0xFFB71C1C),
    backgroundColor: Color = Color.White,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val buttonModifier = if (fillMaxWidth) {
        Modifier
            .fillMaxWidth()
            .height(height)
    } else {
        Modifier
            .height(height)
    }

    if (onLongClick != null && enabled) {
        // Use styled Box with combinedClickable for long click support
        val interactionSource = remember { MutableInteractionSource() }
        Box(
            modifier = buttonModifier
                .background(backgroundColor, RoundedCornerShape(4.dp))
                .border(BorderStroke(2.dp, color), RoundedCornerShape(4.dp))
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick,
                    enabled = true,
                    interactionSource = interactionSource,
                    indication = rememberRipple()
                )
                .padding(horizontal = 24.dp, vertical = 8.dp),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            CompositionLocalProvider(LocalContentColor provides color) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    content()
                }
            }
        }
    } else {
        // Normal button without long click
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            modifier = buttonModifier,
            border = BorderStroke(width = 2.dp, color = color),
            shape = RoundedCornerShape(4.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = backgroundColor,
                contentColor = color,
                disabledContainerColor = backgroundColor,
                disabledContentColor = color.copy(alpha = 0.4f),
            ),
        ) {
            content()
        }
    }
}

@Preview(
    showBackground = true,
    widthDp = 200,
    heightDp = 120,
    name = "Custom Button – default",
)
@Composable
fun CustomButtonPreviewDefault() {
    BAVTrainAuditTheme {
        Column {
            CustomButton(
                onClick = {},
                enabled = true,
            ) {
                Text("Click Me!")
            }
            Spacer(modifier = Modifier.height(10.dp))
            CustomButton(
                onClick = {},
                enabled = true,
                color = Color.Black
            ) {
                Text("Click Me!")
            }
        }
    }
}
