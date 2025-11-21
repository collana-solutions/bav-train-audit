package ch.collanasolutions.bavtrainaudit.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ch.collanasolutions.bavtrainaudit.ui.screens.home.HomeScreen
import ch.collanasolutions.bavtrainaudit.ui.screens.import.ImportScreen
import ch.collanasolutions.bavtrainaudit.ui.screens.login.LoginScreen

/**
 * Navigation routes for the app
 */
object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val IMPORT = "import"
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
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN,
        modifier = modifier
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onNavigate = { route ->
                    navController.navigate(route)
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                onNavigate = { route ->
                    navController.navigate(route)
                }
            )
        }

        composable(Routes.IMPORT) {
            ImportScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Add more navigation destinations here as screens are developed
    }
}
