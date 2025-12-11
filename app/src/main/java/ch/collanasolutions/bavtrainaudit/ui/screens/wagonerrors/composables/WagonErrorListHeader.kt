package ch.collanasolutions.bavtrainaudit.ui.screens.wagonerrors.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
    typeWeight: Float,
    descriptionWeight: Float,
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
        Text(
            text = stringResource(R.string.wagon_error_header_type),
            style = textStyle,
            modifier = Modifier.weight(typeWeight),
        )
        Text(
            text = stringResource(R.string.wagon_error_header_description),
            style = textStyle,
            modifier = Modifier.weight(descriptionWeight),
        )
        Text(
            text = stringResource(R.string.wagon_error_header_comments),
            style = textStyle,
            modifier = Modifier.weight(commentsWeight),
        )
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
            typeWeight = 0.18f,
            descriptionWeight = 0.35f,
            commentsWeight = 0.35f,
        )
    }
}