// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.ui.theme.BAVTrainAuditTheme

@Composable
fun LogoInfo(
    modifier: Modifier = Modifier,
    maxWidth: Dp = 500.dp,
) {
    val painter = painterResource(id = R.drawable.logo_bav)

    Image(
        painter = painter,
        contentDescription = "Company logo",
        modifier = modifier
            .padding(8.dp)
            .widthIn(max = maxWidth),
        contentScale = ContentScale.Fit
    )
}

@Preview(
    showBackground = true, widthDp = 200, heightDp = 50, name = "Custom Button"
)
@Composable
fun LogoInfoPreview() {
    BAVTrainAuditTheme {
        LogoInfo()
    }
}