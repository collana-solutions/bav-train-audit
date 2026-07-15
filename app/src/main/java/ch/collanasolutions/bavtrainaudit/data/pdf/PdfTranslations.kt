// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.pdf

import ch.collanasolutions.bavtrainaudit.ui.state.enums.TrainLanguage

/**
 * Holds all translatable strings used in the PDF inspection report.
 * Since IT and FR are only needed for the PDF (not the whole app),
 * translations are kept here instead of in Android string resources.
 */
data class PdfTranslations(
    // First page
    val federalOffice: String,               // "Bundesamt für Verkehr BAV"
    val urgentEmailTo: String,               // "Dringend - per E-Mail an:"
    val reportTitle: String,                 // "Prüfprotokoll Betriebskontrolle Güterzüge BAV"
    val reportSubtitle: String,              // "Das Bundesamt für Verkehr (BAV) hat folgenden Zug kontrolliert:"

    // Train details table
    val train: String,                       // "Zug:"
    val onDate: String,                      // "am:"
    val inStation: String,                   // "in:"
    val from: String,                        // "von:"
    val to: String,                          // "nach:"
    val evu: String,                         // "EVU:"
    val debi: String,                        // "Debi:"
    val timeFrom: String,                    // "von:" (time context)
    val timeTo: String,                      // "bis:"
    val controlledWagons: String,            // "kontrollierte Wagen:"
    val ofWhichRid: String,                  // "davon RID:"

    // Sections
    val measures: String,                    // "Massnahmen:"
    val remarks: String,                     // "Bemerkungen:"
    val defectsHeader: String,               // "Folgende Mängel wurden festgestellt ..."
    val textMissing: String,                 // "Text is missing"

    // Wagon error entry
    val loadingUnit: String,                 // "Ladeeinheit"
    val wagon: String,                       // "Wagen"
    val wagonNumber: String,                 // "Wagennummer:"
    val wagonOwner: String,                  // "Wagenhalter:"
    val errorCode: String,                   // "Fehlercode:"
    val errorClass: String,                  // "Kl."
    val measureBav: String,                  // "Massnahme BAV:"
    val description: String,                 // "Beschreibung:"
    val recommendedMeasure: String,          // "Empfohlene Massnahme: "
    val remarksBav: String,                  // "Bemerkungen BAV:"

    // Signature section
    val federalOfficeUpper: String,          // "BUNDESAMT FÜR VERKEHR"
    val divisionSecurity: String,            // "Abteilung Sicherheit"
    val sectionSurveillance: String,         // "Sektion Sicherheitsüberwachung"

    // EVU fallback
    val evuInfoNotAvailable: String,         // "EVU Information nicht verfügbar"

    // Header
    val trainNumber: String,                 // "Zugnummer: "
    val controlDate: String,                 // "Kontrolldatum: "
    val controlStation: String,              // "Kontrollbahnhof: "
    val pageXOfY: String,                    // "Seite %d von %d"

    // Footer
    val protocolCreated: String              // "Protokoll erstellt: "
) {
    companion object {
        /**
         * Returns [PdfTranslations] for the given [TrainLanguage].
         */
        fun forLanguage(language: TrainLanguage): PdfTranslations = when (language) {
            TrainLanguage.DE -> german()
            TrainLanguage.IT -> italian()
            TrainLanguage.FR -> french()
        }

        private fun german() = PdfTranslations(
            federalOffice = "Bundesamt für Verkehr BAV",
            urgentEmailTo = "Dringend - per E-Mail an:",
            reportTitle = "Prüfprotokoll Betriebskontrolle Güterzüge BAV",
            reportSubtitle = "Das Bundesamt für Verkehr (BAV) hat folgenden Zug kontrolliert:",
            train = "Zug:",
            onDate = "am:",
            inStation = "in:",
            from = "von:",
            to = "nach:",
            evu = "EVU:",
            debi = "Debi:",
            timeFrom = "von:",
            timeTo = "bis:",
            controlledWagons = "kontrollierte Wagen:",
            ofWhichRid = "davon RID:",
            measures = "Massnahmen:",
            remarks = "Bemerkungen:",
            defectsHeader = "Folgende Mängel wurden festgestellt (bleibt leer, wenn keine Mängel festgestellt wurden):",
            textMissing = "Text is missing",
            loadingUnit = "Ladeeinheit",
            wagon = "Wagen",
            wagonNumber = "Wagennummer:",
            wagonOwner = "Wagenhalter:",
            errorCode = "Fehlercode:",
            errorClass = "Kl.",
            measureBav = "Massnahme BAV:",
            description = "Beschreibung:",
            recommendedMeasure = "Empfohlene Massnahme: ",
            remarksBav = "Bemerkungen BAV:",
            federalOfficeUpper = "BUNDESAMT FÜR VERKEHR",
            divisionSecurity = "Abteilung Sicherheit",
            sectionSurveillance = "Sektion Sicherheitsüberwachung",
            evuInfoNotAvailable = "EVU Information nicht verfügbar",
            trainNumber = "Zugnummer: ",
            controlDate = "Kontrolldatum: ",
            controlStation = "Kontrollbahnhof: ",
            pageXOfY = "Seite %d von %d",
            protocolCreated = "Protokoll erstellt: "
        )

        private fun italian() = PdfTranslations(
            federalOffice = "Ufficio federale dei trasporti UFT",
            urgentEmailTo = "Urgente - per e-mail a:",
            reportTitle = "Protocollo di verifica controllo operativo treni merci UFT",
            reportSubtitle = "L'Ufficio federale dei trasporti (UFT) ha controllato il seguente treno:",
            train = "Treno:",
            onDate = "del:",
            inStation = "a:",
            from = "da:",
            to = "a:",
            evu = "ITF:",
            debi = "Debi:",
            timeFrom = "dalle:",
            timeTo = "alle:",
            controlledWagons = "vagoni controllati:",
            ofWhichRid = "di cui RID:",
            measures = "Misure:",
            remarks = "Osservazioni:",
            defectsHeader = "Sono stati riscontrati i seguenti difetti (resta vuoto se non sono stati riscontrati difetti):",
            textMissing = "Testo mancante",
            loadingUnit = "Unità di carico",
            wagon = "Vagone",
            wagonNumber = "Numero vagone:",
            wagonOwner = "Detentore del vagone:",
            errorCode = "Codice errore:",
            errorClass = "Cl.",
            measureBav = "Misura UFT:",
            description = "Descrizione:",
            recommendedMeasure = "Misura raccomandata: ",
            remarksBav = "Osservazioni UFT:",
            federalOfficeUpper = "UFFICIO FEDERALE DEI TRASPORTI",
            divisionSecurity = "Divisione Sicurezza",
            sectionSurveillance = "Sezione Sorveglianza della sicurezza",
            evuInfoNotAvailable = "Informazioni ITF non disponibili",
            trainNumber = "Numero treno: ",
            controlDate = "Data del controllo: ",
            controlStation = "Stazione di controllo: ",
            pageXOfY = "Pagina %d di %d",
            protocolCreated = "Protocollo creato: "
        )

        private fun french() = PdfTranslations(
            federalOffice = "Office fédéral des transports OFT",
            urgentEmailTo = "Urgent - par e-mail à:",
            reportTitle = "Protocole de vérification contrôle d'exploitation trains de marchandises OFT",
            reportSubtitle = "L'Office fédéral des transports (OFT) a contrôlé le train suivant:",
            train = "Train:",
            onDate = "du:",
            inStation = "à:",
            from = "de:",
            to = "à:",
            evu = "ETF:",
            debi = "Debi:",
            timeFrom = "de:",
            timeTo = "à:",
            controlledWagons = "wagons contrôlés:",
            ofWhichRid = "dont RID:",
            measures = "Mesures:",
            remarks = "Remarques:",
            defectsHeader = "Les défauts suivants ont été constatés (reste vide si aucun défaut n'a été constaté):",
            textMissing = "Texte manquant",
            loadingUnit = "Unité de chargement",
            wagon = "Wagon",
            wagonNumber = "Numéro de wagon:",
            wagonOwner = "Détenteur du wagon:",
            errorCode = "Code d'erreur:",
            errorClass = "Cl.",
            measureBav = "Mesure OFT:",
            description = "Description:",
            recommendedMeasure = "Mesure recommandée: ",
            remarksBav = "Remarques OFT:",
            federalOfficeUpper = "OFFICE FÉDÉRAL DES TRANSPORTS",
            divisionSecurity = "Division Sécurité",
            sectionSurveillance = "Section Surveillance de la sécurité",
            evuInfoNotAvailable = "Informations ETF non disponibles",
            trainNumber = "Numéro de train: ",
            controlDate = "Date de contrôle: ",
            controlStation = "Gare de contrôle: ",
            pageXOfY = "Page %d de %d",
            protocolCreated = "Protocole créé: "
        )
    }
}
