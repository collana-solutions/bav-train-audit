package ch.collanasolutions.bavtrainaudit.ui.navigation


/**
 * Navigation routes for the app
 */
enum class RoutesNav(
    val title: String,
    val hasAppBar: Boolean
) {
    // TODO: CLEAN UNUSED ROUTES AND FILES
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