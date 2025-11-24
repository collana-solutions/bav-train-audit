package ch.collanasolutions.bavtrainaudit.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import ch.collanasolutions.bavtrainaudit.BuildConfig
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.ui.common.EnvironmentLabel
import ch.collanasolutions.bavtrainaudit.ui.screens.TrainsOverview.TrainsOverview
import ch.collanasolutions.bavtrainaudit.ui.screens.home.HomeScreen
import ch.collanasolutions.bavtrainaudit.ui.screens.import.ImportScreen2
import ch.collanasolutions.bavtrainaudit.ui.screens.login.LoginScreen
import ch.collanasolutions.bavtrainaudit.ui.screens.viewmodels.MainViewModel
import org.koin.compose.koinInject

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
    TrainsOverview(title = "Trains overview", true),
    TrainDetail(title = "Train detail", true),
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
    viewModel: MainViewModel = koinInject(),
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {

    val uiState by viewModel.uiState.collectAsState()

    // Get current back stack entry
    val backStackEntry by navController.currentBackStackEntryAsState()

    // Get the name of the current screen
    val currentScreen = RoutesNav.valueOf(
        backStackEntry?.destination?.route ?: RoutesNav.Home.name
    )

    val tabs = listOf<TabItem>(
        TabItem(R.string.tabs_trains, R.drawable.material_symbols_light_train_outline),
        TabItem(R.string.tabs_import, R.drawable.material_symbols_light_upload_file_outline),
    )

    var selectedTabIndex by remember {
        mutableStateOf(0)
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Scaffold(
            topBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (currentScreen.hasAppBar) {
                        CustomTabs(
                            tabs = tabs,
                            modifier = Modifier.padding(top = 30.dp),
                            selectedTabIndex = selectedTabIndex,
                            onTabClick = { index ->
                                selectedTabIndex = index
                                val route = when (index) {
                                    0 -> RoutesNav.TrainsOverview.name
                                    1 -> RoutesNav.Import2.name
                                    else -> RoutesNav.TrainsOverview.name
                                }
                                navController.navigate(route)
                            },
                        )
                    }
                    if (currentScreen.hasAppBar) {
                        CustomAppBar(
                            uiState = uiState,
                            currentScreen = currentScreen,
                            canNavigateBack = navController.previousBackStackEntry != null,
                            navigateUp = { navController.navigateUp() },
                            logOutClicked = { navController.popBackStack() },
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = RoutesNav.Login.name,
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
                    TrainsOverview(
                        onNavigateBack = {
                            navController.popBackStack()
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
                // Add more navigation destinations here as screens are developed
            }
        }
        EnvironmentLabel(label = BuildConfig.FLAVOR)
    }
}







