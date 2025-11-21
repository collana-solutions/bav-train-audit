package ch.collanasolutions.bavtrainaudit.ui.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ch.collanasolutions.bavtrainaudit.R

@Composable
fun LogoInfo(
    modifier: Modifier = Modifier,
    maxWidth: Dp = 500.dp,
) {
    val painter = painterResource(id = R.drawable.logo_rgb_farbig_positiv)

    Image(
        painter = painter,
        contentDescription = "Company logo",
        modifier = modifier
            .padding(8.dp)
            .widthIn(max = maxWidth),
        contentScale = ContentScale.Fit
    )
}