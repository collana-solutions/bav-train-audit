// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.state.enums

/**
 * Supported languages for the train audit PDF report.
 */
enum class TrainLanguage(val code: String) {
    DE("DE"),
    IT("IT"),
    FR("FR");

    companion object {
        /**
         * Returns the [TrainLanguage] matching [code], or [DE] as default.
         */
        fun fromCode(code: String?): TrainLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: DE
    }
}
