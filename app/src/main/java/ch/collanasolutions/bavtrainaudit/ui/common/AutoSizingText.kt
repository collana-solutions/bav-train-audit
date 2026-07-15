// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.common

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * A Text composable that automatically shrinks font size to fit content in a single line.
 * If the text would wrap to multiple lines, the font size is reduced until it fits.
 *
 * @param text The text to display
 * @param modifier Modifier for the Text composable
 * @param style The text style to use (font size will be adjusted from this)
 * @param color Text color
 * @param minFontSize The minimum font size to shrink to (default 8.sp)
 * @param maxLines Maximum number of lines (default 1 for single-line auto-sizing)
 */
@Composable
fun AutoSizingText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    minFontSize: TextUnit = 8.sp,
    maxLines: Int = 1,
) {
    var scaledStyle by remember(style) { mutableStateOf(style) }
    var readyToDraw by remember { mutableStateOf(false) }

    Text(
        text = text,
        modifier = modifier.drawWithContent {
            if (readyToDraw) {
                drawContent()
            }
        },
        color = color,
        style = scaledStyle,
        maxLines = maxLines,
        overflow = TextOverflow.Clip,
        softWrap = false,
        onTextLayout = { textLayoutResult ->
            if (textLayoutResult.didOverflowWidth || textLayoutResult.didOverflowHeight) {
                val currentFontSize = scaledStyle.fontSize
                if (currentFontSize > minFontSize) {
                    // Reduce font size by 1sp
                    val newFontSize = (currentFontSize.value - 1f).coerceAtLeast(minFontSize.value).sp
                    scaledStyle = scaledStyle.copy(fontSize = newFontSize)
                } else {
                    // Reached minimum size, allow drawing
                    readyToDraw = true
                }
            } else {
                // Text fits, allow drawing
                readyToDraw = true
            }
        }
    )
}
