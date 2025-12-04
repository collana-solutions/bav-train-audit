package ch.collanasolutions.bavtrainaudit.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import ch.collanasolutions.bavtrainaudit.BuildConfig
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.ui.common.EnvironmentLabel
import ch.collanasolutions.bavtrainaudit.ui.screens.home.HomeScreen
import ch.collanasolutions.bavtrainaudit.ui.screens.imports.ImportScreen2
import ch.collanasolutions.bavtrainaudit.ui.screens.imports.ImportScreen3
import ch.collanasolutions.bavtrainaudit.ui.screens.info.TrainInfoScreen
import ch.collanasolutions.bavtrainaudit.ui.screens.login.LoginScreen
import ch.collanasolutions.bavtrainaudit.ui.screens.overview.TrainsOverviewScreen
import ch.collanasolutions.bavtrainaudit.ui.screens.viewmodels.MainViewModel
import ch.collanasolutions.bavtrainaudit.ui.screens.wagon.WagonErrorScreen
import ch.collanasolutions.bavtrainaudit.ui.screens.wagonoverview.WagonOverviewScreen
import org.koin.androidx.compose.koinViewModel

/**
 * Navigation routes for the app
 */
enum class RoutesNav(
    val title: String,
    val hasAppBar: Boolean
) {
    Login(title = "login", false),
    Home(title = "home", false),
    Import(title = "import", false),
    Import2(title = "import", false),
    Import3(title = "Import", true),
    TrainsOverview(title = "Übersicht Züge", true),
    TrainDetail(title = "Train detail", true),
    TrainInfo(title = "Train Information", hasAppBar = true),
    WagonErrors(title = "Wagon Errors", hasAppBar = true),
    WagonOverview(title = "Wagenubersicht", hasAppBar = true),
    // Add more routes as needed
    // const val INSPECTION = "inspection"
    // const val WAGON_LIST = "wagon_list"
    // const val MASTER_DATA = "master_data"
}

/**
 * Main navigation graph for the application
 */
@Composable
fun TrainAuditNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    viewModel: MainViewModel = koinViewModel()
) {
    // FIXME: DELETE LOAD INITIAL DUMMY TRAIN DATA TO TEST
    LaunchedEffect(Unit) {
        viewModel.loadDummyDataToTest()
    }

    //collect the UI state
    val uiState by viewModel.uiState.collectAsState()

    //collect the trainNr and WagonNr selection
    val selectedTrainNr by viewModel.selectedTrainNr.collectAsState()
    val selectedWagonNr by viewModel.selectedWagonNr.collectAsState()


    // Get current back stack entry
    val backStackEntry by navController.currentBackStackEntryAsState()

    // Get the name of the current screen
    val currentScreen = RoutesNav.valueOf(
        backStackEntry?.destination?.route ?: RoutesNav.Home.name
    )

    val tabs = listOf(
        TabItem(R.string.tabs_trains, R.drawable.material_symbols_light_train_outline),
        TabItem(R.string.tabs_import, R.drawable.material_symbols_light_upload_file_outline),
    )

    var selectedTabIndex by remember {
        mutableIntStateOf(0)
    }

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
                                    // Restore state when reselecting a previously selected item
                                    restoreState = true
                                }
                            },
                            onLogoutClick = { navController.popBackStack() } //navController.navigate(RoutesNav.Login.name) { popUpTo(navController.graph.id) { inclusive = true } }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f))
                    }
                    if (currentScreen.hasAppBar) {
                        CustomAppBar(
                            uiState = uiState,
                            trainNr = selectedTrainNr,
                            wagonNr = selectedWagonNr,
                            currentScreen = currentScreen,
                            canNavigateBack = if (currentScreen == RoutesNav.Import3 || currentScreen == RoutesNav.TrainsOverview) false else navController.previousBackStackEntry != null,
                            navigateUp = { navController.navigateUp() },
                            logOutClicked = { navController.popBackStack() },
                            errorDeleteAction = { trainNr, wagonNr -> Unit }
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
                composable(route = RoutesNav.Login.name) {
                    LoginScreen(
                        onNavigate = { route ->
                            navController.navigate(route)
                        }
                    )
                }

                composable(route = RoutesNav.Home.name) {
                    HomeScreen(
                        onNavigate = { route ->
                            navController.navigate(route)
                        }
                    )
                }

                composable(route = RoutesNav.TrainsOverview.name) {
                    TrainsOverviewScreen(
                        viewModel = viewModel,
                        onOpenTrain = {
                            //viewModel.setSelectedTrainNr(trainNr)
                            //viewModel.setSelectedWagonNr(wagonNr)
                            navController.navigate(RoutesNav.TrainInfo.name)
                        }
                    )
                    /*
                                    ImportScreen(
                                        onNavigateBack = {
                                            navController.popBackStack()
                                        }
                                    )
                    */
                }

                composable(route = RoutesNav.Import2.name) {
                    ImportScreen2(
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }

                composable(route = RoutesNav.Import3.name) {
                    ImportScreen3(
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }

                composable(route = RoutesNav.TrainInfo.name) {
                    TrainInfoScreen(
                        viewModel = viewModel,
                        onNavigate = { route ->
                            navController.navigate(route)
                        }
                    )
                }

                composable(route = RoutesNav.WagonOverview.name) {
                    WagonOverviewScreen(
                        viewModel = viewModel,
                        onNavigate = { route ->
                            navController.navigate(route)
                        }
                    )
                }

                composable(route = RoutesNav.WagonErrors.name) {
                    WagonErrorScreen(
                        viewModel = viewModel,
                    )
                }

            }
        }
        EnvironmentLabel(label = BuildConfig.FLAVOR)
    }
}





