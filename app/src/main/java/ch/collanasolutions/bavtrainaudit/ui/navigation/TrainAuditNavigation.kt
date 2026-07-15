// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import ch.collanasolutions.bavtrainaudit.BuildConfig
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.ui.common.EnvironmentLabel
import ch.collanasolutions.bavtrainaudit.ui.common.dialog.BasicDialog
import ch.collanasolutions.bavtrainaudit.ui.screens.imports.ImportScreen
import ch.collanasolutions.bavtrainaudit.ui.screens.info.TrainInfoScreen
import ch.collanasolutions.bavtrainaudit.ui.screens.overview.TrainsOverviewScreen
import ch.collanasolutions.bavtrainaudit.ui.state.viewmodels.MainViewModel
import ch.collanasolutions.bavtrainaudit.ui.screens.wagonerrors.WagonErrorScreen
import ch.collanasolutions.bavtrainaudit.ui.screens.wagonoverview.WagonOverviewScreen
import org.koin.androidx.compose.koinViewModel

/**
 * Main navigation graph for the application
 */
@Composable
fun TrainAuditNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    viewModel: MainViewModel = koinViewModel(viewModelStoreOwner = checkNotNull(LocalViewModelStoreOwner.current)),
    onExitApp: () -> Unit = {}
) {
    // Load initial data depending on FLAVOR only once when app starts
    LaunchedEffect(Unit) {
        when (BuildConfig.FLAVOR) {
             //"dev" -> viewModel.loadDummyDataToTest()
            "dev" -> viewModel.loadInitialTrainListData()
            else -> viewModel.loadInitialTrainListData()
        }
    }

    //collect the UI state
    val uiState by viewModel.uiState.collectAsState()

    //collect the trainNr and WagonNr selection
    val selectedTrainNr by viewModel.selectedTrain.collectAsState()
    val selectedWagonNr by viewModel.selectedWagon.collectAsState()

    // Get current back stack entry
    val backStackEntry by navController.currentBackStackEntryAsState()

    // Get the name of the current screen
    val currentScreen = RoutesNav.valueOf(
        backStackEntry?.destination?.route ?: RoutesNav.TrainsOverview.name
    )

    val tabs = listOf(
        TabItem(
            R.string.tabs_trains,
            R.drawable.material_symbols_light_train_outline,
        ),
        TabItem(
            R.string.tabs_import,
            R.drawable.material_symbols_light_upload_file_outline,
        ),
    )

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var showExitDialog by remember { mutableStateOf(false) }
    var showDeleteErrorsDialog by remember { mutableStateOf(false) }

    // Exit confirmation dialog
    BasicDialog(
        visible = showExitDialog,
        onDismiss = { showExitDialog = false },
        title = stringResource(R.string.dialog_exit_app_title),
        text = stringResource(R.string.dialog_exit_app_message),
        icon = Icons.Default.ExitToApp,
        confirmText = stringResource(R.string.exit),
        cancelText = stringResource(R.string.cancel),
        onConfirm = { onExitApp() }
    )
    // Delete errors from wagon dialog
    BasicDialog(
        visible = showDeleteErrorsDialog,
        onDismiss = { showDeleteErrorsDialog = false },
        title = stringResource(R.string.dialog_delete_wagon_error_title),
        text = stringResource(R.string.dialog_delete_wagon_error_message),
        icon = Icons.Default.DeleteOutline,
        confirmText = stringResource(R.string.delete),
        cancelText = stringResource(R.string.cancel),
        onConfirm = {
            viewModel.deleteAllWagonErrors()
            navController.popBackStack()
        }
    )


    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (currentScreen.hasAppBar) {
                        CustomTabs(
                            modifier = Modifier.padding(top = 35.dp),
                            tabs = tabs,
                            selectedTabIndex = selectedTabIndex,
                            onTabClick = { index ->
                                selectedTabIndex = index
                                val route = when (index) {
                                    0 -> RoutesNav.TrainsOverview.name
                                    1 -> RoutesNav.Import3.name
                                    else -> RoutesNav.TrainsOverview.name
                                }
                                navController.navigate(route) {
                                    // Pop up to the start destination and save state
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    // Avoid multiple copies of the same destination
                                    launchSingleTop = true
                                    // Restore state when reelecting a previously selected item
                                    restoreState = true
                                }
                            },
                            onLogoutClick = { showExitDialog = true }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f))
                    }
                    if (currentScreen.hasAppBar) {
                        CustomAppBar(
                            uiState = uiState,
                            trainNr = selectedTrainNr?.trainNumber.toString(),//"selectedTrainNr",
                            wagonNr = selectedWagonNr?.wagonNr.toString(),
                            currentScreen = currentScreen,
                            canNavigateBack = if (currentScreen == RoutesNav.Import3 || currentScreen == RoutesNav.TrainsOverview) false else navController.previousBackStackEntry != null,
                            navigateUp = { navController.navigateUp() },
                            logOutClicked = { showExitDialog = true },
                            errorDeleteAction = { trainNr, wagonNr ->
                                showDeleteErrorsDialog = true
                            }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f))
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = RoutesNav.TrainsOverview.name,
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                /*  // TODO: Navigation logic after Start, nest routes to be able to pop later
                navController.navigate(RoutesNav.TrainsOverview.name)

                        if (viewModel.selectedTrain.value != null) {
                            navController.navigate(RoutesNav.TrainInfo.name)

                            // TODO: Create new flag, isOnEdition in UIState for next route
                            navController.navigate(RoutesNav.WagonOverview.name)

                            if (viewModel.selectedWagon.value != null) {
                                navController.navigate(RoutesNav.WagonErrors.name)
                            }
                        }
                */


                composable(route = RoutesNav.TrainsOverview.name) {
                    TrainsOverviewScreen(
                        viewModel = viewModel,
                        // Called after selecting a train in the MainViewModel
                        onOpenTrain = { navController.navigate(RoutesNav.TrainInfo.name) }
                    )
                }


                composable(route = RoutesNav.Import3.name) {
                    ImportScreen(
                        mainViewModel = viewModel,
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }

                composable(route = RoutesNav.TrainInfo.name) {
                    // Reset wagon filters whenever we land on TrainInfo
                    // (covers back arrow, HW back, and explicit navigation)
                    LaunchedEffect(Unit) {
                        viewModel.resetWagonFilters()
                    }
                    TrainInfoScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) }
                    )
                }

                composable(route = RoutesNav.WagonOverview.name) {
                    WagonOverviewScreen(
                        viewModel = viewModel,
                        // Navigates to WagonErrors after saving selectedWagon in MainViewModel
                        onNavigate = { route -> 
                            if (route == RoutesNav.TrainInfo.name) {
                                // When navigating back to TrainInfo, pop WagonOverview from stack
                                navController.navigate(route) {
                                    popUpTo(RoutesNav.TrainInfo.name) {
                                        inclusive = false
                                    }
                                    launchSingleTop = true
                                }
                            } else {
                                navController.navigate(route)
                            }
                        }
                    )
                }

                composable(route = RoutesNav.WagonErrors.name) {
                    WagonErrorScreen(
                        viewModel = viewModel
                    )
                }

            }
        }
        EnvironmentLabel(label = BuildConfig.FLAVOR)
    }
}





