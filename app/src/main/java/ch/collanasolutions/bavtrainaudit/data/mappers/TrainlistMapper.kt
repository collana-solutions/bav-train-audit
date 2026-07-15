// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.mappers

import ch.collanasolutions.bavtrainaudit.data.local.entities.TrainlistEntity
import ch.collanasolutions.bavtrainaudit.ui.state.data.TrainInfoState
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonDataState
import ch.collanasolutions.bavtrainaudit.ui.state.enums.TrainStatusType
import ch.collanasolutions.bavtrainaudit.ui.state.enums.WagonStatusColorType
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Mapper for converting TrainlistEntity (database) to TrainInfoState (UI)
 */

/**
 * Extension function to convert TrainlistEntity to TrainInfoState
 */
fun TrainlistEntity.toTrainInfoState(): TrainInfoState {
    return TrainInfoState(
        // Map from trainlist entity fields to TrainInfoState
        trainNumber = trassenId.split("-").firstOrNull()?.toIntOrNull(),
        trainDate = "",//betriebstag,
        startTime = parseTime(vtVon, betriebstag),
        endTime = parseTime(vtBis, betriebstag),
        trainId = trainId, // Use the generated train_id from import
        
        // Stations
        trainStartStation = von,
        trainEndStation = bis,
        trainBorderOne = eBhf,
        
        // Other fields - map as needed based on your business logic
        totalWagons = null, // Calculate if needed from grouped trainlist entries
        trainControlStation = null, // Determine from your business logic
        wagonRid = r?.toIntOrNull(),
        trainIdEvu = null,
        trainDebiCode = null,
        trainLanguage = null,
        comments = "",
        trainIdAuditor = null,
        measureId = null,
        
        // Empty wagons list - will be populated separately
        wagons = emptyList(),
        
        // Default status
        status = TrainStatusType.NOT_OPEN,
        hasAlert = false,
        emailSent = false,
        emailTo = "",
        importDate = importDate
    )
}

/**
 * Convert TrainlistEntity to WagonDataState
 * Each entity row in trainlist represents a wagon
 */
fun TrainlistEntity.toWagonDataState(): WagonDataState {
    return WagonDataState(
        wagonNr = wgNr,
        r = r ?: "",
        tara = tara ?: "",
        weightNet = netto ?: "",
        weightBrute = brutto ?: "",
        unoGs = unoGs ?: "",
        numberOfRegisteredErrors = 0, // No errors when importing from trainlist
        errors = emptyList(), // No errors when importing from trainlist
        statusColor = WagonStatusColorType.NONE // Default color
    )
}

/**
 * Convert a list of TrainlistEntity to grouped TrainInfoState
 * Groups by train_id since all wagons in an import share the same train_id
 */
fun List<TrainlistEntity>.toTrainInfoStateList(): List<TrainInfoState> {
    return this.groupBy { it.trainId }
        .map { (trainId, entities) ->
            // Take the first entity for train-level info
            val firstEntity = entities.first()
            
            firstEntity.toTrainInfoState().copy(
                //fill in the trainStart station and trainEnd station from csv as default
                trainStartStation = firstEntity.von,
                trainEndStation = firstEntity.bis,
                //default language for report in the form
                trainLanguage = "DE",
                //The field should contain the number of Wagons in the train list that have a value in the column “UNO G/S”
                wagonRid = entities.count { !it.unoGs.isNullOrEmpty() },
                // Convert all entities to wagons (each entity represents a wagon row)
                wagons = entities.map { it.toWagonDataState() },
                totalWagons = entities.size
            )
        }
}

/**
 * Helper function to parse time string to LocalDateTime
 * Combines the time (HH:mm) with the operating day (betriebstag) date.
 */
private fun parseTime(timeString: String?, dateString: String?): LocalDateTime? {
    if (timeString.isNullOrBlank()) return null
    
    val date = try {
        if (!dateString.isNullOrBlank()) {
            LocalDate.parse(dateString, DateTimeFormatter.ofPattern("dd.MM.yyyy"))
        } else {
            LocalDate.now()
        }
    } catch (e: Exception) {
        LocalDate.now()
    }

    return try {
        // Parse as time (HH:mm) and combine with date
        val time = java.time.LocalTime.parse(timeString, DateTimeFormatter.ofPattern("HH:mm"))
        LocalDateTime.of(date, time)
    } catch (e: Exception) {
        null
    }
}

/**
 * Reverse mapper: Convert TrainInfoState back to TrainlistEntity
 * Useful when saving user-created trains back to database
 */
fun TrainInfoState.toTrainlistEntity(): TrainlistEntity {
    return TrainlistEntity(
        trainId = trainId,
        trassenId = trainId.split("_").firstOrNull() ?: trainId, // Extract trassen_id from train_id
        betriebstag = trainDate,
        von = trainStartStation ?: "",
        vtVon = startTime?.format(DateTimeFormatter.ofPattern("HH:mm")) ?: "",
        bis = trainEndStation ?: "",
        vtBis = endTime?.format(DateTimeFormatter.ofPattern("HH:mm")) ?: "",
        r = wagonRid?.toString(),
        wgNr = "", // Fill from wagon data
        eBhf = trainBorderOne,
        es = null,
        a = null,
        tara = null,
        netto = null,
        brutto = null,
        lup = null,
        b = null,
        brs = null,
        p = null,
        g = null,
        r2 = null,
        vmax = null,
        hb = null,
        fhk = null,
        asField = null,
        unoGs = null,
        befB = null,
        gm = null,
        art = null,
        musterT = null
    )
}
