package ch.collanasolutions.bavtrainaudit.data

enum class AppStatus {
    NOT_OPEN,
    OPEN,
    IN_WORK,
    FINISHED,
    SENT
}

data class UiState(
    val loggedIn: Boolean = false,
    var status : AppStatus = AppStatus.NOT_OPEN,
    val userName: String = "",
    val userPsswd: String = "",
    val trainID: String = "",
    // TODO: wagonID
)
