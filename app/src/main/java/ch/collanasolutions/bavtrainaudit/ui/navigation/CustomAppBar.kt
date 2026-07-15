// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ch.collanasolutions.bavtrainaudit.ui.state.data.TrainUiState
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.ui.state.enums.AppStatusType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomAppBar(
    uiState: TrainUiState,
    trainNr: String?,
    wagonNr: String?,
    currentScreen: RoutesNav,
    canNavigateBack: Boolean,
    navigateUp: () -> Unit,
    logOutClicked: () -> Unit,
    errorDeleteAction: (String, String) -> Unit,
    //dashClicked: () -> Unit,
    modifier: Modifier = Modifier

) {
    TopAppBar(
        title = {
            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Left side - Title
                Text(
                    text = stringResource(currentScreen.titleRes) +
                            when (uiState.status) {
                                AppStatusType.NOT_OPEN -> ""//" NOT STARTED YET"
                                AppStatusType.OPEN ->  ""//"" STARTED"
                                else -> ""
                            },
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.align(Alignment.CenterStart)
                )
                
                // Center - TrainWagonNrInfo
                if (currentScreen.name == RoutesNav.WagonErrors.name) {
                    TrainWagonNrInfo(
                        trainNumber = trainNr ?: "",
                        wagonNumber = wagonNr ?: "",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        },
        colors = TopAppBarDefaults.mediumTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.onPrimary
        ),
        windowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp), //this muset be used as the appbar is not placed as typically at the very top
        modifier = modifier,
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back)
                    )
                }
            }
        },
        actions = {
            AppBarActions(
                uiState = uiState,
                trainNr = trainNr,
                wagonNr = wagonNr,
                currentScreen = currentScreen,
                onLogOutClicked = logOutClicked,
                onErrorDeleteAction = errorDeleteAction,

            )
        }
    )
}

// Action from topAppbar definitions
@Composable
fun AppBarActions(
    uiState: TrainUiState,
    trainNr: String?,
    wagonNr: String?,
    currentScreen: RoutesNav,
    onLogOutClicked: () -> Unit,
    onErrorDeleteAction: (String, String) -> Unit,

    ) {

    if (currentScreen.name == RoutesNav.TrainsOverview.name) {
        DashboardScreenActions(onLogOutClicked = onLogOutClicked)
    } else if (currentScreen.name == RoutesNav.WagonErrors.name) {
        WagonErrorActions(
            trainNumber = trainNr ?: "",
            wagonNumber = wagonNr ?: "",
            onErrorDeleteAction = onErrorDeleteAction
        )
    }

}

@Composable
fun DashboardScreenActions(
    onLogOutClicked: () -> Unit,
) {
    //not used now as it is moved to upper part where the tabs are
/*
    IconButton(onClick = { onLogOutClicked() }, modifier = Modifier.padding(end = 10.dp)) {
        Icon(
            painter = painterResource(id = R.drawable.material_symbols_light_logout_rounded),
            tint = MaterialTheme.colorScheme.primary,
            contentDescription = "Logout"
        )
    }
*/
    Spacer(modifier = Modifier.width(30.dp))
}

@Composable
fun WagonErrorActions(
    trainNumber: String = "43098",
    wagonNumber: String = "3385 4506 2001",
    onErrorDeleteAction: (String, String) -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(end = 16.dp)
    ) {
        /*
        // Train number
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Zug_Nummer",
                fontSize = 14.sp,
                color = Color.Black
            )
            Text(
                text = trainNumber,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFDC0018)
            )
        }
        
        // Wagon number
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Wagennr",
                fontSize = 14.sp,
                color = Color.Black
            )
            Text(
                text = wagonNumber,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFDC0018)
            )
        }

        Spacer(modifier = Modifier.width(280.dp))
*/
        // Delete button
        OutlinedButton(
            onClick = { onErrorDeleteAction(trainNumber, wagonNumber) },
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = Color(0xFFDC0018)
            ),
            border = ButtonDefaults.outlinedButtonBorder.copy(
                width = 1.dp,
                brush = androidx.compose.ui.graphics.SolidColor(Color(0xFFDC0018))
            ),
            shape = androidx.compose.ui.graphics.RectangleShape,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.material_symbols_light_delete_outline_rounded),
                contentDescription = "Delete",
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = stringResource(R.string.wagon_button_errors),
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun TrainWagonNrInfo(
    trainNumber: String,
    wagonNumber: String,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        // Train number
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.appbar_train_number_label),
                fontSize = 14.sp,
                color = Color.Black
            )
            Text(
                text = trainNumber,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFDC0018)
            )
        }

        // Wagon number
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.appbar_wagon_number_label),
                fontSize = 14.sp,
                color = Color.Black
            )
            Text(
                text = wagonNumber,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFDC0018)
            )
        }
    }
}
