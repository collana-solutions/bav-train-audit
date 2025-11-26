package ch.collanasolutions.bavtrainaudit.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ch.collanasolutions.bavtrainaudit.ui.theme.BAVTrainAuditTheme

/**
 * Button white with red borders and needed parameters.
 */
@Composable
fun CustomButton(
    enabled: Boolean = true,
    fillMaxWidth: Boolean = true,
    height: Dp = 56.dp,
    onClick: () -> Unit,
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

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = buttonModifier,
        border = BorderStroke(width = 2.dp, color = Color(0xFFB71C1C)),
        shape = RoundedCornerShape(4.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = Color(0xFFB71C1C),
            disabledContainerColor = Color.White,
            disabledContentColor = Color(0xFFB71C1C).copy(alpha = 0.4f),
        ),
    ) {
        content()
    }
}

@Preview(
    showBackground = true,
    widthDp = 200,
    heightDp = 70,
    name = "Custom Button – default",
)
@Composable
fun CustomButtonPreviewDefault() {
    BAVTrainAuditTheme {
        CustomButton(
            onClick = {},
            enabled = true,
        ) {
            Text("Click Me!")
        }
    }
}