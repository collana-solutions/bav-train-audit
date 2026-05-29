package ch.collanasolutions.bavtrainaudit.ui.state.enums

enum class WagonStatusColorType {
    GREEN,  //No error - OK button was clicked
    YELLOW, //1 error - Error was entered
    ORANGE, //> 1 error - More than 1 error was entered
    NONE,   //none was yet selected
    GRAY    //wagon not present - "Nicht da" was clicked
}