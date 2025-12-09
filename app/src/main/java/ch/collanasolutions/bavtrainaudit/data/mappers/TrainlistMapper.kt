package ch.collanasolutions.bavtrainaudit.data.mappers

import ch.collanasolutions.bavtrainaudit.data.local.entities.TrainlistEntity
import ch.collanasolutions.bavtrainaudit.ui.screens.state.TrainInfoState
import ch.collanasolutions.bavtrainaudit.ui.screens.state.TrainStatusType
import java.time.LocalTime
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
        trainDate = betriebstag,
        startTime = parseTime(vtVon),
        endTime = parseTime(vtBis),
        trainId = trassenId,
        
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
        measure = "",
        
        // Empty wagons list - will be populated separately
        wagons = emptyList(),
        
        // Default status
        status = TrainStatusType.NOT_OPEN,
        hasAlert = false,
        emailSent = false
    )
}

/**
 * Convert a list of TrainlistEntity to grouped TrainInfoState
 * Groups by trassen_id since multiple wagon entries share the same train
 */
fun List<TrainlistEntity>.toTrainInfoStateList(): List<TrainInfoState> {
    return this.groupBy { it.trassenId }
        .map { (trassenId, entities) ->
            // Take the first entity for train-level info
            val firstEntity = entities.first()
            
            firstEntity.toTrainInfoState().copy(
                // You might want to add wagon data here if needed
                // by converting individual entities to WagonDataState
                totalWagons = entities.size
            )
        }
}

/**
 * Helper function to parse time string to LocalTime
 * Assumes format like "02.12.2025" or time format
 */
private fun parseTime(timeString: String?): LocalTime? {
    if (timeString.isNullOrBlank()) return null
    
    return try {
        // Try parsing as time first (HH:mm)
        LocalTime.parse(timeString, DateTimeFormatter.ofPattern("HH:mm"))
    } catch (e: Exception) {
        try {
            // Try parsing as datetime (dd.MM.yyyy)
            // Extract just time portion if it's a full datetime string
            null // Return null if can't parse - adjust based on your actual format
        } catch (e: Exception) {
            null
        }
    }
}

/**
 * Reverse mapper: Convert TrainInfoState back to TrainlistEntity
 * Useful when saving user-created trains back to database
 */
fun TrainInfoState.toTrainlistEntity(): TrainlistEntity {
    return TrainlistEntity(
        trassenId = trainId,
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
