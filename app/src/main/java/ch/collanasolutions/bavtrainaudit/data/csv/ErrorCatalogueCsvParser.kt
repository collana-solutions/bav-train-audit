package ch.collanasolutions.bavtrainaudit.data.csv

import ch.collanasolutions.bavtrainaudit.data.local.entities.ErrorCatalogueEntity
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVParser
import timber.log.Timber
import java.io.BufferedInputStream
import java.io.File
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets

/**
 * CSV Parser for ErrorCatalogue (Fehlerkatalog) import
 * Parses the BAV Fehlerkatalog CSV file structure
 */
class ErrorCatalogueCsvParser {
    
    /**
     * Parse ErrorCatalogue CSV file
     * Returns list of ErrorCatalogueEntity objects
     */
    fun parseFile(file: File): Result<List<ErrorCatalogueEntity>> {
        return try {
            val errors = mutableListOf<ErrorCatalogueEntity>()
            
            BufferedInputStream(file.inputStream()).use { inputStream ->
                // Skip BOM if present
                inputStream.mark(3)
                val bom = ByteArray(3)
                val bytesRead = inputStream.read(bom)
                if (bytesRead == 3 && bom[0] == 0xEF.toByte() && bom[1] == 0xBB.toByte() && bom[2] == 0xBF.toByte()) {
                    Timber.d("BOM detected and skipped")
                } else {
                    inputStream.reset()
                }
                
                // CSV file is encoded in Windows-1252 (Western European) not UTF-8
                InputStreamReader(inputStream, java.nio.charset.Charset.forName("Windows-1252")).use { reader ->
                    val csvParser = CSVParser(
                        reader,
                        CSVFormat.DEFAULT
                            .builder()
                            .setDelimiter(';')
                            .setHeader()
                            .setSkipHeaderRecord(true)
                            .setIgnoreEmptyLines(true)
                            .setTrim(true)
                            .setQuote('"')
                            .setIgnoreSurroundingSpaces(true)
                            .build()
                    )
                    
                    csvParser.use { parser ->
                    for (record in parser) {
                        try {
                            val entity = ErrorCatalogueEntity(
                                id = record.get("ID").toIntOrNull() ?: 0,
                                code1 = record.get("Code1").toIntOrNull() ?: 0,
                                code2 = record.get("Code2").toIntOrNull() ?: 0,
                                code3 = record.get("Code3").toIntOrNull() ?: 0,
                                code4 = record.get("Code4").toIntOrNull() ?: 0,
                                code = record.get("Code") ?: "",
                                
                                // Title fields
                                titelId = record.get("TitelID").toIntOrNull() ?: 0,
                                titelDe = record.get("Titel_DE") ?: "",
                                titelFr = record.get("Titel_FR") ?: "",
                                titelIt = record.get("Titel_IT") ?: "",
                                titelEn = record.get("Titel_EN") ?: "",
                                
                                // Chapter fields
                                kapitelId = record.get("Kapitel_ID").toIntOrNull() ?: 0,
                                kapitelDe = record.get("Kapitel_DE") ?: "",
                                kapitelFr = record.get("Kapitel_FR") ?: "",
                                kapitelIt = record.get("Kapitel_IT") ?: "",
                                kapitelEn = record.get("Kapitel_EN") ?: "",
                                
                                // Department fields
                                abteilungId = record.get("AbteilungID").toIntOrNull() ?: 0,
                                abteilungDe = record.get("Abteilung_DE") ?: "",
                                abteilungIt = record.get("Abteilung_IT") ?: "",
                                abteilungFr = record.get("Abteilung_FR") ?: "",
                                abteilungEn = record.get("Abteilung_EN") ?: "",
                                
                                // Subgroup fields
                                untergruppeId = record.get("UntergruppeID").toIntOrNull() ?: 0,
                                untergruppeDe = record.get("Untergruppe_DE") ?: "",
                                untergruppeIt = record.get("Untergruppe_IT") ?: "",
                                untergruppeFr = record.get("Untergruppe_FR") ?: "",
                                untergruppeEn = record.get("Untergruppe_EN") ?: "",
                                
                                // Class and validity
                                klasse = record.get("Klasse").toIntOrNull() ?: 0,
                                datumGueltigkeit = record.get(23) ?: "",  // Column 24 (index 23) - Datum_Gültigkeit (using index to avoid encoding issues)
                                
                                // Source fields
                                quelleId = record.get("QuelleID").toIntOrNull() ?: 0,
                                quelleDe = record.get("Quelle_DE") ?: "",
                                quelleFr = record.get("Quelle_FR") ?: "",
                                quelleIt = record.get("Quelle_IT") ?: "",
                                quelleEn = record.get("Quelle_EN") ?: "",
                                
                                // L1 Control fields
                                l1KontrolleId = record.get("L1_KontrolleID").toIntOrNull() ?: 0,
                                l1KontrolleTyp = record.get("L1_KontrolleTyp") ?: "",
                                l1KontrolleDe = record.get("L1_Kontrolle_DE") ?: "",
                                l1KontrolleFr = record.get("L1_Kontrolle_FR") ?: "",
                                l1KontrolleIt = record.get("L1_Kontrolle_IT") ?: "",
                                l1KontrolleEn = record.get("L1_Kontrolle_EN") ?: "",
                                
                                // L1 Measure fields
                                l1MassnahmeId = record.get("L1_MassnahmeID").toIntOrNull() ?: 0,
                                l1MassnahmeArt = record.get("L1_MassnahmeArt") ?: "",
                                l1MassnahmeDe = record.get("L1_Massnahme_DE") ?: "",
                                l1MassnahmeIt = record.get("L1_Massnahme_IT") ?: "",
                                l1MassnahmeFr = record.get("L1_Massnahme_FR") ?: "",
                                l1MassnahmeEn = record.get("L1_Massnahme_EN") ?: "",
                                
                                // L1 Remedy fields
                                l1AbhlifeId = record.get("L1_AbhlifeID").toIntOrNull() ?: 0,
                                l1AbhlifeDe = record.get("L1_AbhlifeI_DE") ?: "",
                                l1AbhlifeFr = record.get("L1_AbhlifeI_FR") ?: "",
                                l1AbhlifeIt = record.get("L1_AbhlifeI_IT") ?: "",
                                l1AbhlifeEn = record.get("L1_AbhlifeI_EN") ?: "",
                                
                                // L2 Provision IS fields (nullable)
                                l2ProvIsId = record.get("L2_Prov_IS_ID").toIntOrNull(),
                                l2ProvIsDe = record.get("L2_Prov_IS_DE")?.ifEmpty { null },
                                l2ProvIsFr = record.get("L2_Prov_IS_FR")?.ifEmpty { null },
                                l2ProvIsIt = record.get("L2_Prov_IS_IT")?.ifEmpty { null },
                                l2ProvIsEn = record.get("L2_Prov_IS_EN")?.ifEmpty { null },
                                
                                // NSA Control fields
                                kontrolleNsaId = record.get("Kontrolle_NSA_ID").toIntOrNull() ?: 0,
                                kontrolleNsaArt = record.get("Kontrolle_NSA_Art") ?: "",
                                kontrolleNsaDe = record.get("Kontrolle_NSA_DE") ?: "",
                                kontrolleNsaFr = record.get("Kontrolle_NSA_FR") ?: "",
                                kontrolleNsaIt = record.get("Kontrolle_NSA_IT") ?: "",
                                kontrolleNsaEn = record.get("Kontrolle_NSA_EN") ?: "",
                                
                                // NSA Measure fields
                                massnahmeNsaId = record.get("Massnahme_NSA_ID").toIntOrNull() ?: 0,
                                massnahmeNsaBst = record.get("Massnahme_NSA_BST") ?: "",
                                massnahmeNsaDe = record.get("Massnahme_NSA_DE") ?: "",
                                massnahmeNsaFr = record.get("Massnahme_NSA_FR") ?: "",
                                massnahmeNsaIt = record.get("Massnahme_NSA_IT") ?: "",
                                massnahmeNsaEn = record.get("Massnahme_NSA_EN") ?: "",
                                
                                // L1 Defect description fields (German)
                                l1MangelDe = record.get("L1_Mangel_DE") ?: "",
                                l1KriterienDe = record.get("L1_Kriterien_DE") ?: "",
                                l1HinweiseDe = record.get("L1_Hinweise_DE")?.ifEmpty { null },
                                
                                // L1 Defect description fields (Italian)
                                l1MangelIt = record.get("L1_Mangel_IT") ?: "",
                                l1KriterienIt = record.get("L1_Kriterien_IT") ?: "",
                                l1HinweiseIt = record.get("L1_Hinweise_IT")?.ifEmpty { null },
                                
                                // L1 Defect description fields (French)
                                l1MangelFr = record.get("L1_Mangel_FR") ?: "",
                                l1KriterienFr = record.get("L1_Kriterien_FR") ?: "",
                                l1HinweiseFr = record.get("L1_Hinweise_FR")?.ifEmpty { null },
                                
                                // L1 Defect description fields (English)
                                l1MangelEn = record.get("L1_Mangel_EN") ?: "",
                                l1KriterienEn = record.get("L1_Kriterien_EN") ?: "",
                                l1HinweiseEn = record.get("L1_Hinweise_EN")?.ifEmpty { null },
                                
                                // L2 Control period and descriptions (nullable)
                                l2PeriodeKontrolle = record.get("L2_Periode_Kontrolle").toIntOrNull(),
                                l2ArtKontrolleDe = record.get("L2_Art_Kontrolle_DE")?.ifEmpty { null },
                                l2KriterienDe = record.get("L2_Kriterien_DE")?.ifEmpty { null },
                                l2MassnahmenDe = record.get("L2_Massnahmen_DE")?.ifEmpty { null },
                                
                                l2ArtKontrolleIt = record.get("L2_Art_Kontrolle_IT")?.ifEmpty { null },
                                l2KriterienIt = record.get("L2_Kriterien_IT")?.ifEmpty { null },
                                l2MassnahmenIt = record.get("L2_Massnahmen_IT")?.ifEmpty { null },
                                
                                l2ArtKontrolleFr = record.get("L2_Art_Kontrolle_FR")?.ifEmpty { null },
                                l2KriterienFr = record.get("L2_Kriterien_FR")?.ifEmpty { null },
                                l2MassnahmenFr = record.get("L2_Massnahmen_FR")?.ifEmpty { null },
                                
                                l2ArtKontrolleEn = record.get("L2_Art_Kontrolle_EN")?.ifEmpty { null },
                                l2KriterienEn = record.get("L2_Kriterien_EN")?.ifEmpty { null },
                                l2MassnahmenEn = record.get("L2_Massnahmen_EN")?.ifEmpty { null },
                                
                                // L2 Maintenance period and descriptions (nullable)
                                l2PeriodeInstandhaltung = record.get("L2_Periode_Instandhaltung").toIntOrNull(),
                                l2MassnahmeInstandhaltungDe = record.get("L2_Massnahme_Instandhaltung_DE")?.ifEmpty { null },
                                l2MassnahmeInstandhaltungIt = record.get("L2_Massnahme_Instandhaltung_IT")?.ifEmpty { null },
                                l2MassnahmeInstandhaltungFr = record.get("L2_Massnahme_Instandhaltung_FR")?.ifEmpty { null },
                                l2MassnahmeInstandhaltungEn = record.get("L2_Massnahme_Instandhaltung_EN")?.ifEmpty { null },
                                
                                // L3 Repair (nullable)
                                l3Instandsetzung = record.get("L3_Instandsetzung").toIntOrNull()
                            )
                            
                            errors.add(entity)
                        } catch (e: Exception) {
                            Timber.w(e, "Failed to parse CSV record at line ${record.recordNumber}")
                            // Continue with next record
                        }
                        }
                    }
                }
            }
            
            Timber.i("Successfully parsed ${errors.size} error catalogue entries from CSV")
            Result.success(errors)
        } catch (e: Exception) {
            Timber.e(e, "Failed to parse ErrorKatalogue CSV file")
            Result.failure(e)
        }
    }
}
