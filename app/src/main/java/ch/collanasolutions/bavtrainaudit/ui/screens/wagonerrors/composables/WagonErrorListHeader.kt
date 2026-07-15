// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.screens.wagonerrors.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.ui.theme.BAVTrainAuditTheme

@Composable
fun WagonErrorListHeader(
    horizontalSpacing: Dp,
    codeWeight: Float,
    //chapterWeight: Float,
    departmentWeight: Float,
    subgroupWeight: Float,
    deficitWeight: Float,
    measureWeight: Float,
    commentsWeight: Float,
) {
    val textStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
    ) {
        Text(
            text = stringResource(R.string.wagon_error_header_code),
            style = textStyle,
            modifier = Modifier.weight(codeWeight),
        )
/*
        Text(
            text = stringResource(R.string.wagon_error_header_chapter),
            style = textStyle,
            modifier = Modifier.weight(chapterWeight),
        )
*/
        Text(
            text = stringResource(R.string.wagon_error_header_department),
            style = textStyle,
            modifier = Modifier.weight(departmentWeight),
        )
        Text(
            text = stringResource(R.string.wagon_error_header_subgroup),
            style = textStyle,
            modifier = Modifier.weight(subgroupWeight),
        )
        Text(
            text = stringResource(R.string.wagon_error_header_deficit),
            style = textStyle,
            modifier = Modifier.weight(deficitWeight),
        )
        Text(
            text = stringResource(R.string.wagon_error_header_measure),
            style = textStyle,
            modifier = Modifier.weight(measureWeight),
        )
        Text(
            text = stringResource(R.string.wagon_error_header_comment),
            style = textStyle,
            modifier = Modifier.weight(commentsWeight),
        )
        // Mirror the trailing delete IconButton slot in WagonErrorListItem.kt:130
        // so weighted columns receive the same width as in the list rows.
        // If that IconButton size changes from 32.dp, update this value in lockstep.
        Spacer(modifier = Modifier.size(32.dp))

    }
}

@Preview(
    showBackground = true,
    widthDp = 1200,
    heightDp = 60,
    name = "WagonErrorListHeader Preview",
)
@Composable
private fun WagonErrorListHeaderPreview() {
    BAVTrainAuditTheme {
        WagonErrorListHeader(
            horizontalSpacing = 18.dp,
            codeWeight = 0.12f,
            //chapterWeight = 0.25f,
            departmentWeight = 0.25f,
            subgroupWeight = 0.25f,
            deficitWeight = 0.25f,
            measureWeight = 0.25f,
            commentsWeight = 0.20f
        )
    }
}