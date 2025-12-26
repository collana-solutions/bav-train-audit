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
        "DE" -> l1KriterienDe
        "FR" -> l1KriterienFr
        "IT" -> l1KriterienIt
        "EN" -> l1KriterienEn
        else -> l1KriterienDe // Default to German
    }
    
    // Use l1MassnahmeArt as type (measure type)
    //val type = l1MassnahmeArt
    val type = when (language.uppercase()) {
        "DE" -> abteilungDe
        "FR" -> abteilungFr
        "IT" -> abteilungIt
        "EN" -> abteilungEn
        else -> abteilungDe // Default to German
    }

    /* // Use klasse (class) as severity indicator
     val severity = when (klasse) {
         1 -> "HIGH"
         2 -> "MEDIUM"
         3 -> "LOW"
         else -> "UNKNOWN"
     }*/
    val severity = when (language.uppercase()) {
        "DE" -> massnahmeNsaDe
        "FR" -> massnahmeNsaFr
        "IT" -> massnahmeNsaIt
        "EN" -> massnahmeNsaEn
        else -> massnahmeNsaDe // Default to German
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
