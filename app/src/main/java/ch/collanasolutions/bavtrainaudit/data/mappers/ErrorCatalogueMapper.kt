package ch.collanasolutions.bavtrainaudit.data.mappers

import ch.collanasolutions.bavtrainaudit.data.local.entities.ErrorCatalogueEntity
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonErrorCodeState

/**
 * Mapper for converting ErrorCatalogueEntity to WagonErrorCodeState
 */

/**
 * Convert ErrorCatalogueEntity to WagonErrorCodeState
 * 
 * @param language The language code for selecting the appropriate localized fields (DE, FR, IT, EN)
 * @return WagonErrorCodeState with localized description
 */
fun ErrorCatalogueEntity.toWagonErrorCodeState(language: String = "DE"): WagonErrorCodeState {
    // Select the appropriate description based on language
    val description = when (language.uppercase()) {
        "DE" -> titelDe
        "FR" -> titelFr
        "IT" -> titelIt
        "EN" -> titelEn
        else -> titelDe // Default to German
    }
    
    // Use l1MassnahmeArt as type (measure type)
    val type = l1MassnahmeArt
    
    // Use klasse (class) as severity indicator
    val severity = when (klasse) {
        1 -> "HIGH"
        2 -> "MEDIUM"
        3 -> "LOW"
        else -> "UNKNOWN"
    }
    
    return WagonErrorCodeState(
        code = code,
        type = type,
        description = description,
        severity = severity
    )
}

/**
 * Convert a list of ErrorCatalogueEntity to a list of WagonErrorCodeState
 * 
 * @param language The language code for selecting the appropriate localized fields
 * @return List of WagonErrorCodeState with localized descriptions
 */
fun List<ErrorCatalogueEntity>.toWagonErrorCodeStateList(language: String = "DE"): List<WagonErrorCodeState> {
    return this.map { it.toWagonErrorCodeState(language) }
}
