// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.material3.IconButton
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.ui.common.LogoInfo
import ch.collanasolutions.bavtrainaudit.ui.theme.BAVTrainAuditTheme

data class TabItem(
    val titleResId: Int,
    @DrawableRes val iconResId: Int
)

@Composable
fun CustomTabs(
    tabs: List<TabItem>,
    selectedTabIndex: Int,
    onTabClick: (Int) -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer)
    ) {
        // Logo on the left
        LogoInfo(
            maxWidth = 280.dp,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(horizontal = 16.dp)
        )
        
        // Centered tabs (in the center of the screen)
        TabRow(
            selectedTabIndex = selectedTabIndex,
            modifier = Modifier
                .width((tabs.size * 120).dp)
                .align(Alignment.Center),
            containerColor = Color.White,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            tabs.forEachIndexed { index, tabItem ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { onTabClick(index) },
                    modifier = Modifier.background(Color.White),
                    icon = {
                        Icon(
                            painter = painterResource(id = tabItem.iconResId),
                            contentDescription = stringResource(id = tabItem.titleResId)
                        )
                    },
                    text = {
                        Text(
                            text = stringResource(id = tabItem.titleResId),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    selectedContentColor = MaterialTheme.colorScheme.primary,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        IconButton(onClick = onLogoutClick, modifier = Modifier.padding(end = 10.dp).align(Alignment.CenterEnd)) {
            Icon(
                painter = painterResource(id = R.drawable.material_symbols_light_logout_rounded),
                tint = MaterialTheme.colorScheme.primary,
                contentDescription = "Logout"
            )
        }
        Spacer(modifier = Modifier.width(30.dp))
    }
}

