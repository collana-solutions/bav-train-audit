// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.mappers

import ch.collanasolutions.bavtrainaudit.data.local.entities.ActiveTrainAuditEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.ActiveTrainAuditWithWagons
import ch.collanasolutions.bavtrainaudit.data.local.entities.ActiveWagonDataEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.ActiveWagonErrorEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.ActiveWagonWithErrors
import ch.collanasolutions.bavtrainaudit.ui.state.data.TrainInfoState
import ch.collanasolutions.bavtrainaudit.ui.state.enums.TrainStatusType
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonDataState
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonErrorCodeState
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonErrorEntryState
import ch.collanasolutions.bavtrainaudit.ui.state.enums.WagonStatusColorType
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Mappers for converting between Active Train Audit entities and UI state objects
 */

// ========== Entity to State ==========

/**
 * Convert ActiveTrainAuditEntity to TrainInfoState
 */
fun ActiveTrainAuditEntity.toTrainInfoState(wagons: List<WagonDataState> = emptyList()): TrainInfoState {
    return TrainInfoState(
        trainNumber = trainNumber,
        trainDate = trainDate,
        startTime = parseTimeFromIso(startTime),
        endTime = parseTimeFromIso(endTime),
        trainId = trainId,
        trainControlStation = trainControlStation,
        trainControlStationID = trainControlStationID,
        totalWagons = totalWagons,
        wagonRid = wagonRid,
        trainIdEvu = trainIdEvu,
        evuIdUnternehmen = evuIdUnternehmen,
        trainDebiCode = trainDebiCode,
        trainStartStationID = trainStartStationID,
        trainStartStation = trainStartStation,
        trainBorderOneID = trainBorderID,
        trainBorderOne = trainBorderOne,
        trainEndStationID = trainEndStationID,
        trainEndStation = trainEndStation,
        trainLanguage = trainLanguage,
        comments = comments,
        trainIdAuditor = trainIdAuditor,
        measureId = measureId,
        wagons = wagons,
        status = TrainStatusType.valueOf(status),
        hasAlert = hasAlert,
        emailSent = emailSent,
        emailTo = emailTo,
        importDate = importDate
    )
}

/**
 * Convert ActiveTrainAuditWithWagons (complete nested structure) to TrainInfoState
 */
fun ActiveTrainAuditWithWagons.toTrainInfoState(): TrainInfoState {
    val wagonStates = wagons.map { it.toWagonDataState() }
    return trainAudit.toTrainInfoState(wagonStates)
}

/**
 * Convert ActiveWagonWithErrors to WagonDataState
 */
fun ActiveWagonWithErrors.toWagonDataState(): WagonDataState {
    return WagonDataState(
        wagonNr = wagon.wagonNr,
        r = wagon.r,
        tara = wagon.tara,
        weightNet = wagon.weightNet,
        weightBrute = wagon.weightBrute,
        unoGs = wagon.unoGs,
        vkm = wagon.vkm,
        numberOfRegisteredErrors = errors.size,
        errors = errors.map { it.toWagonErrorEntryState() },
        statusColor = WagonStatusColorType.valueOf(wagon.statusColor)
    )
}

/**
 * Convert ActiveWagonErrorEntity to WagonErrorEntryState
 */
fun ActiveWagonErrorEntity.toWagonErrorEntryState(): WagonErrorEntryState {
    return WagonErrorEntryState(
        carOwner = carOwner,
        wagonUn = wagonUn,
        errorCode = WagonErrorCodeState(
            code = errorCode,
            chapter = errorChapter,
            department = errorDepartment,
            subrgoup = errorSubgroup,
            deficit = errorDeficit,
            measure = errorMeasure,
            klasse = errorKlasse,
            kriterien = errorKriterien,
            abhlifel = errorAbhlifel,
        ),
        comments = comments
    )
}

// ========== State to Entity ==========

/**
 * Convert TrainInfoState to ActiveTrainAuditEntity
 * Note: wagons are handled separately
 */
fun TrainInfoState.toActiveTrainAuditEntity(id: Long = 0): ActiveTrainAuditEntity {
    return ActiveTrainAuditEntity(
        id = id,
        trainNumber = trainNumber ?: 0,
        trainDate = trainDate,
        startTime = startTime?.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
        endTime = endTime?.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
        trainId = trainId,
        trainControlStationID = trainControlStationID,
        trainControlStation = trainControlStation,
        totalWagons = totalWagons,
        wagonRid = wagonRid,
        trainIdEvu = trainIdEvu,
        evuIdUnternehmen = evuIdUnternehmen,
        trainDebiCode = trainDebiCode,
        trainStartStationID = trainStartStationID,
        trainStartStation = trainStartStation,
        trainBorderID = trainBorderOneID,
        trainBorderOne = trainBorderOne,
        trainEndStationID = trainEndStationID,
        trainEndStation = trainEndStation,
        trainLanguage = trainLanguage,
        comments = comments,
        trainIdAuditor = trainIdAuditor,
        measureId = measureId,
        status = status.name,
        hasAlert = hasAlert,
        emailSent = emailSent,
        emailTo = emailTo,
        importDate = importDate,
        createdAt = System.currentTimeMillis(),
        updatedAt = System.currentTimeMillis()
    )
}

/**
 * Convert WagonDataState to ActiveWagonDataEntity
 * Note: errors are handled separately
 */
fun WagonDataState.toActiveWagonDataEntity(trainAuditId: Long, id: Long = 0): ActiveWagonDataEntity {
    return ActiveWagonDataEntity(
        id = id,
        trainAuditId = trainAuditId,
        wagonNr = wagonNr,
        r = r,
        tara = tara,
        weightNet = weightNet,
        weightBrute = weightBrute,
        unoGs = unoGs,
        vkm = vkm,
        statusColor = statusColor.name
    )
}

/**
 * Convert WagonErrorEntryState to ActiveWagonErrorEntity
 */
fun WagonErrorEntryState.toActiveWagonErrorEntity(wagonId: Long, id: Long = 0): ActiveWagonErrorEntity {
    return ActiveWagonErrorEntity(
        id = id,
        wagonId = wagonId,
        carOwner = carOwner,
        wagonUn = wagonUn,
        errorCode = errorCode.code,
        errorChapter = errorCode.chapter,
        errorDepartment = errorCode.department,
        errorSubgroup = errorCode.subrgoup,
        errorDeficit = errorCode.deficit,
        errorMeasure = errorCode.measure,
        errorKlasse = errorCode.klasse,
        errorKriterien = errorCode.kriterien,
        errorAbhlifel = errorCode.abhlifel,
        comments = comments,
        createdAt = System.currentTimeMillis()
    )
}

// ========== Helper Functions ==========

/**
 * Parse ISO-8601 date-time string to LocalDateTime
 */
private fun parseTimeFromIso(timeString: String?): LocalDateTime? {
    if (timeString.isNullOrBlank()) return null
    
    return try {
        LocalDateTime.parse(timeString, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
    } catch (e: Exception) {
        null
    }
}

/**
 * Convert wagons with errors from TrainInfoState to List<ActiveWagonWithErrors>
 * Useful for PDF generation
 */
fun TrainInfoState.toActiveWagonsWithErrors(): List<ActiveWagonWithErrors> {
    return wagons.mapIndexed { wagonIndex, wagonState ->
        val wagonEntity = wagonState.toActiveWagonDataEntity(
            trainAuditId = 0, // Not needed for PDF
            id = wagonIndex.toLong()
        )
        val errorEntities = wagonState.errors.map { errorState ->
            errorState.toActiveWagonErrorEntity(
                wagonId = wagonIndex.toLong()
            )
        }
        ActiveWagonWithErrors(
            wagon = wagonEntity,
            errors = errorEntities
        )
    }
}

/**
 * Convert complete TrainInfoState with nested wagons and errors to entities
 * Returns a triple of (train entity, wagon entities, error entities)
 * Useful for bulk insertion
 */
fun TrainInfoState.toActiveTrainAuditEntities(
    trainAuditId: Long = 0
): Triple<ActiveTrainAuditEntity, List<ActiveWagonDataEntity>, List<ActiveWagonErrorEntity>> {
    val trainEntity = toActiveTrainAuditEntity(trainAuditId)
    
    val wagonEntities = mutableListOf<ActiveWagonDataEntity>()
    val errorEntities = mutableListOf<ActiveWagonErrorEntity>()
    
    wagons.forEachIndexed { wagonIndex, wagonState ->
        // Create wagon entity with temporary ID based on index
        val wagonEntity = wagonState.toActiveWagonDataEntity(
            trainAuditId = trainAuditId,
            id = wagonIndex.toLong() // Temporary ID, will be replaced by Room
        )
        wagonEntities.add(wagonEntity)
        
        // Create error entities for this wagon
        wagonState.errors.forEach { errorState ->
            val errorEntity = errorState.toActiveWagonErrorEntity(
                wagonId = wagonIndex.toLong() // Will need to be updated after wagon insertion
            )
            errorEntities.add(errorEntity)
        }
    }
    
    return Triple(trainEntity, wagonEntities, errorEntities)
}
