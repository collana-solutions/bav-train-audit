// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.state.enums

enum class TrainStatusType {
    IN_PROGRESS,    // In arbeit (Yellow)
    COMPLETED,      // Abgeschlossen (Green)
    SENT,           // Versendet (Light Blue)
    NOT_OPEN        // Not yet OPEN (no color)
}