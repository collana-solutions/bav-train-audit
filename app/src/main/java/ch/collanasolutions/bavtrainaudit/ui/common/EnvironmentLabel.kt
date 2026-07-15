// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Diagonal environment ribbon displayed in the top-right corner of the app.
 *
 * This is meant to visually indicate the current build environment:
 * - `dev`     → ribbon with text "DEV"
 * - `staging` → ribbon with text "TEST"
 * - `prod`    → no ribbon is shown (function returns early)
 *
 * This composable is a [BoxScope] extension and must be called inside a root [Box]
 * so it can overlay content and position itself at [Alignment.TopEnd], similar to
 * a Flutter stack corner banner.
 *
 * @param label Flavor environment, usually obtained from `BuildConfig.FLAVOR`.
 *              Expected values: `"dev"`, `"staging"`, `"prod"`.
 */
@Composable
fun BoxScope.EnvironmentLabel(
    label: String,
) {
    val env = label.lowercase()

    // Do not show any label in production
    if (env == "prod") return

    val text = if (env == "staging") "TEST" else "DEV"
    val bgColor = MaterialTheme.colorScheme.error.copy(alpha = .7f)

    // Square area that "owns" the top-right corner where the ribbon is drawn
    Box(
        modifier = Modifier
            .size(200.dp)
            .align(Alignment.TopEnd)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer(
                    rotationZ = 45f,
                    transformOrigin = TransformOrigin(1.9f, 3.8f)
                )
                .clip(RoundedCornerShape(4.dp))
                .background(bgColor)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimary,
                textAlign = TextAlign.End,
                modifier = Modifier
                    .padding(horizontal = 24.dp, vertical = 4.dp)
            )
        }
    }
}