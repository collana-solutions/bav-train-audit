// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.email

object EmailTemplates {

    enum class Language {
        DE, IT, FR,
    }

    enum class TemplateType {
        WITH_CONFIRMATION,
        WITHOUT_CONFIRMATION
    }

    fun getTemplate(language: Language, type: TemplateType, vararg args: Any): String {
        val template = when (language) {
            Language.DE -> when (type) {
                TemplateType.WITH_CONFIRMATION -> WITH_CONFIRMATION_DE
                TemplateType.WITHOUT_CONFIRMATION -> WITHOUT_CONFIRMATION_DE
            }
            Language.IT -> when (type) {
                TemplateType.WITH_CONFIRMATION -> WITH_CONFIRMATION_IT
                TemplateType.WITHOUT_CONFIRMATION -> WITHOUT_CONFIRMATION_IT
            }
            Language.FR -> when (type) {
                TemplateType.WITH_CONFIRMATION -> WITH_CONFIRMATION_FR
                TemplateType.WITHOUT_CONFIRMATION -> WITHOUT_CONFIRMATION_FR
            }

        }
        return template.format(*args)
    }

    // GERMAN Templates
    private val WITH_CONFIRMATION_DE = """
    Sehr geehrte Damen und Herren 

    Als Beilage erhalten Sie das Prüfprotokoll zum kontrollierten Güterzug Ihrer Unternehmung. Alle nötigen Informationen sind im Prüfprotokoll enthalten. 

    Bitte bestätigen Sie uns umgehend den Erhalt des Protokolls unter Angabe der Zugnummer per E-Mail.  

    Für allfällige Fragen finden Sie die Telefonnummer des Teamleiters BAV im Protokoll. 

    Mit freundlichen Grüssen 
    BUNDESAMT FÜR VERKEHR 
    Sektion Sicherheitsüberwachung 
    """.trimIndent()

    private val WITHOUT_CONFIRMATION_DE = """
    Sehr geehrte Damen und Herren 

    Als Beilage erhalten Sie das Prüfprotokoll zum kontrollierten Güterzug Ihrer Unternehmung. Alle nötigen Informationen sind im Prüfprotokoll enthalten. 

    Für allfällige Fragen finden Sie die Telefonnummer des Teamleiters BAV im Protokoll. 

    Mit freundlichen Grüssen 
    BUNDESAMT FÜR VERKEHR 
    Sektion Sicherheitsüberwachung 
    """.trimIndent()

    // ITALIAN Templates
    private val WITH_CONFIRMATION_IT = """
    Gentili signore e signori
    
    Vi alleghiamo il protocollo d'ispezione per il treno merci ispezionato della vostra azienda. Tutte le informazioni necessarie sono contenute nel rapporto d'ispezione. 

    Si prega di confermare immediatamente la ricezione del protocollo via e-mail, indicando il numero del treno. 

    Se avete domande, troverete il numero di telefono del caposquadra dell'UFT nel protocollo. 

    Cordiali saluti 
    UFFICIO FEDERALE DEI TRASPORTI 
    Sezione di vigilanza sulla sicurezza 
    """.trimIndent()

    private val WITHOUT_CONFIRMATION_IT = """
    Gentili signore e signori 

    Vi alleghiamo il protocollo d'ispezione per il treno merci ispezionato della vostra azienda. Tutte le informazioni necessarie sono contenute nel rapporto d'ispezione. 

    Se avete domande, troverete il numero di telefono del caposquadra dell'UFT nel protocollo. 

    Cordiali saluti 
    UFFICIO FEDERALE DEI TRASPORTI 
    Sezione di vigilanza sulla sicurezza 
    """.trimIndent()

    // FRENCH Templates
    private val WITH_CONFIRMATION_FR = """
    Mesdames et Messieurs 

    Vous trouverez en annexe le procès-verbal de contrôle du train de marchandises contrôlé de votre entreprise. Toutes les informations nécessaires sont contenues dans le protocole de contrôle. 

    Veuillez nous confirmer immédiatement la réception du procès-verbal par e-mail en indiquant le numéro du train. 

    Pour d'éventuelles questions, vous trouverez le numéro de téléphone du chef d'équipe de l'OFT dans le protocole. 

    Avec nos meilleures salutations 
    OFFICE FÉDÉRAL DES TRANSPORTS 
    Section de surveillance de la sécurité     
    """.trimIndent()

    private val WITHOUT_CONFIRMATION_FR = """
    Mesdames et Messieurs 

    Vous trouverez en annexe le procès-verbal de contrôle du train de marchandises contrôlé de votre entreprise. Toutes les informations nécessaires sont contenues dans le protocole de contrôle. 

    Pour d'éventuelles questions, vous trouverez le numéro de téléphone du chef d'équipe de l'OFT dans le protocole. 

    Avec nos meilleures salutations 
    OFFICE FÉDÉRAL DES TRANSPORTS 
    Section de surveillance de la sécurité 
    """.trimIndent()

}