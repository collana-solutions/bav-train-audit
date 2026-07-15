// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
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
    // Select the appropriate field based on language
    val chapter = when (language.uppercase()) {
        "DE" -> kapitelDe
        "FR" -> kapitelFr
        "IT" -> kapitelIt
        "EN" -> kapitelEn
        else -> kapitelDe // Default to German
    }
    

    val department = when (language.uppercase()) {
        "DE" -> abteilungDe
        "FR" -> abteilungFr
        "IT" -> abteilungIt
        "EN" -> abteilungEn
        else -> abteilungDe // Default to German
    }


    val subgroup = when (language.uppercase()) {
        "DE" -> untergruppeDe
        "FR" -> untergruppeFr
        "IT" -> untergruppeIt
        "EN" -> untergruppeEn
        else -> untergruppeDe // Default to German
    }

    val deficit = when (language.uppercase()) {
        "DE" -> l1MangelDe
        "FR" -> l1MangelFr
        "IT" -> l1MangelIt
        "EN" -> l1MangelEn
        else -> l1MangelDe // Default to German
    }

    val measure = when (language.uppercase()) {
        "DE" -> massnahmeNsaDe
        "FR" -> massnahmeNsaFr
        "IT" -> massnahmeNsaIt
        "EN" -> massnahmeNsaEn
        else -> massnahmeNsaDe // Default to German
    }

    val kriterien = when (language.uppercase()) {
        "DE" -> l1KriterienDe
        "FR" -> l1KriterienFr
        "IT" -> l1KriterienIt
        "EN" -> l1KriterienEn
        else -> l1KriterienDe // Default to German
    }

    val abhlifel = when (language.uppercase()) {
        "DE" -> l1AbhlifeDe
        "FR" -> l1AbhlifeFr
        "IT" -> l1AbhlifeIt
        "EN" -> l1AbhlifeEn
        else -> l1AbhlifeDe // Default to German
    }

    return WagonErrorCodeState(
        code = code,
        chapter = chapter,
        department = department,
        subrgoup = subgroup,
        deficit = deficit,
        measure = measure,
        klasse = klasse.toString(),
        kriterien = kriterien,
        abhlifel = abhlifel,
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
