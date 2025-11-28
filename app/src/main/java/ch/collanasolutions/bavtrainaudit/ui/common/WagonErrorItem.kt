package ch.collanasolutions.bavtrainaudit.ui.common

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ch.collanasolutions.bavtrainaudit.ui.screens.wagon.WagonErrorCode

/**
 * Renders a single [WagonErrorCode] in a structured way:
 *
 * - First column: error code in bold.
 * - Second column: error description.
 * - Optional third column: severity, if present.
 * // TODO: Unify with WagonErrorListItem
 *
 */
@Composable
fun WagonErrorItem(
    error: WagonErrorCode,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth().padding(top = 12.dp, bottom = 12.dp)) {
        // Code column
        Text(
            text = error.code,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = modifier.weight(.5f)
        )

        if (error.description.isNotBlank()) {
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = error.description,
                style = MaterialTheme.typography.bodySmall,
                color = Color.DarkGray,
                modifier = modifier.weight(1f)
            )
        }

        if (error.severity.isNotBlank()) {
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = error.severity,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = Color.DarkGray,
                modifier = modifier.weight(1f)
            )
        }
    }
}
