package ch.collanasolutions.bavtrainaudit.ui.navigation

import android.content.res.Resources
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ch.collanasolutions.bavtrainaudit.data.UiState
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.data.AppStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomAppBar(
    uiState: UiState,
    currentScreen: RoutesNav,
    canNavigateBack: Boolean,
    navigateUp: () -> Unit,
    logOutClicked: () -> Unit,
    //dashClicked: () -> Unit,
    modifier: Modifier = Modifier

) {
    TopAppBar(
        title = {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = currentScreen.title +
                                when (uiState.status) {
                                    AppStatus.NOT_OPEN -> ""//" NOT STARTED YET"
                                    AppStatus.OPEN ->  ""//"" STARTED"
                                    else -> ""
                                },
                        style = MaterialTheme.typography.headlineMedium
                    )


                }

                Row(
                    modifier = Modifier
                        .wrapContentWidth()
                        .padding(end = 30.dp)
                        .clickable { logOutClicked() },
                    verticalAlignment = Alignment.CenterVertically,

                    ) {


              /*      Text(
                        text = uiState.userName,
                        color = secondaryContainer,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(end = 4.dp, bottom = 0.dp)
                    )
                    Icon(
                        Icons.AutoMirrored.Rounded.Logout,
                        tint = secondaryContainerLight,
                        contentDescription = "Logout",
                        //modifier = Modifier.padding(bottom = 5.dp)
                    )*/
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
                currentScreen = currentScreen,
                onLogOutClicked = logOutClicked,

            )
        }
    )
}

// Action from topAppbar definitions
@Composable
fun AppBarActions(
    uiState: UiState,
    currentScreen: RoutesNav,
    onLogOutClicked: () -> Unit,

) {

    if (currentScreen.name == RoutesNav.Home.name) {
        DashboardScreenActions(onLogOutClicked = onLogOutClicked)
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
