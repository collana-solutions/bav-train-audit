// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.state.data

import ch.collanasolutions.bavtrainaudit.ui.state.enums.TrainStatusType
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Validation process type for TrainInfoState
 */
enum class ValidationProcess {
    PROCESS_START,
    PROCESS_END,
    PROCESS_EDIT
}

/**
 * Immutable state for the Train Info form in [ch.collanasolutions.bavtrainaudit.ui.screens.info.TrainInfoScreen].
 *
 * This is the single source of truth for all field values.
 * Use [copy] to update individual fields.
 */
data class TrainInfoState(
    // Row 1
    val trainNumber: Int? = null,
    val trainDate: String = LocalDate.now().format(
        DateTimeFormatter.ofPattern("dd.MM.yyyy")
    ),
    val startTime: LocalDateTime? = null,
    val endTime: LocalDateTime? = null,
    val trainId: String = "",

    // Row 2
    val trainControlStationID: Int? = null,
    val trainControlStation: String? = null,
    val totalWagons: Int? = null,
    val wagonRid: Int? = null,
    val trainIdEvu: String? = null,
    val evuIdUnternehmen: Int? = null,

    // Row 3
    val trainDebiCode: Int? = null,
    val trainStartStationID: Int? = null,
    val trainStartStation: String? = null,
    val trainBorderOneID: Int? = null,
    val trainBorderOne: String? = null,

    // Row 4
    val trainEndStationID: Int? = null,
    val trainEndStation: String? = null,
    val trainLanguage: String? = null,
    val comments: String = "",
    val trainIdAuditor: String? = null,
    val measureId: Int? = null,

    // Extra for Wagons
    val wagons: List<WagonDataState>  = emptyList(),

    // Extra for TrainsOverview
    val status: TrainStatusType = TrainStatusType.NOT_OPEN,
    val hasAlert: Boolean = false,
    val emailSent: Boolean = false,
    val emailTo: String = "",
    val importDate: String? = null // Import timestamp from import_metadata
) {

    /**
     * Basic validation.
     * Returns a human-readable error message if something is wrong,
     * or null when the form is valid. No need translation, UI will show
     * a generic message, the error text only will be printed on logs or
     * for debug purposes.
     * 
     * @param process The validation process type (PROCESS_START, PROCESS_END, PROCESS_EDIT)
     */
    fun validate(process: ValidationProcess): String? {
        if (trainNumber == null) return "Train number is required."
        if (trainDate.isBlank()) return "Train date is required."
        when (process) {
            ValidationProcess.PROCESS_START -> {
                // Validation for starting a process
                if (startTime == null) return "Start time is required."
            }
            ValidationProcess.PROCESS_END -> {
                // Validation for ending a process
                if (endTime == null) return "End time is required."
                if (endTime.isBefore(startTime)) {
                    return "End time must be after start time."
                }
                if (measureId == null) return "Measure is required."

            }
            ValidationProcess.PROCESS_EDIT -> {
                // Validation for editing
            }

        }


        if (trainControlStation.isNullOrBlank()) return "Train control station is required."
        if (totalWagons == null) return "Total wagons is required."
        if (wagonRid == null) return "Wagon RID is required."
        if (trainIdEvu.isNullOrBlank()) return "EVU ID is required."
        //if (trainDebiCode == null) return "Debi code is required."
        if (trainStartStation.isNullOrBlank()) return "Train start station is required."
        if (trainBorderOne.isNullOrBlank()) return "Train border one is required."
        if (trainEndStation.isNullOrBlank()) return "Train end station is required."
        if (trainLanguage.isNullOrBlank()) return "Language is required."
        if (trainIdAuditor.isNullOrBlank()) return "Auditor ID is required."
        //if (measureId == null) return "Measure is required."
        //if (emailTo.isNullOrBlank()) return "Email To is required."

        // All checks passed
        return null
    }
/*
    fun toDatabaseModel() : DaoObject {

    }*/


}