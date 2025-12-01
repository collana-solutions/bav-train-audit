package ch.collanasolutions.bavtrainaudit.ui.screens.state

enum class TrainStatusType {
    IN_PROGRESS,    // In arbeit (Yellow)
    COMPLETED,      // Abgeschlossen (Green)
    SENT,           // Versendet (Light Blue)
    NOT_OPEN        // Not yet OPEN (no color)
}