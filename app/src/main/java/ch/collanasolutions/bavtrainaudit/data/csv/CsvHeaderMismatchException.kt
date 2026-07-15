// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.csv

/**
 * Exception thrown when a CSV file's headers don't match the expected format.
 * This prevents importing the wrong CSV file into the wrong section.
 */
class CsvHeaderMismatchException(
    message: String,
    val expectedPreview: String = "",
    val actualPreview: String = ""
) : Exception(message)
