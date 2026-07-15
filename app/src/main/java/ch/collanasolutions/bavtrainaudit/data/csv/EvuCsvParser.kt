// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.csv

import ch.collanasolutions.bavtrainaudit.data.local.entities.EvuEntity
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVParser
import timber.log.Timber
import java.io.BufferedInputStream
import java.io.File
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets

class EvuCsvParser {
    
    companion object {
        val EXPECTED_HEADERS = listOf(
            "ID_Unternehmen", "Name_Unternehmen", "Abkürzung_Unternehmen",
            "Hotline_Unternehmen", "E_Mail_Unternehmen", "Adresse_Strasse_Unternehmen",
            "PLZ_Unternehmen", "Ort_Unternehmen", "Ansprechpartner_Unternehmen",
            "E-Mail-Ansprech_Unternehmen", "Telefon_Ansprechpartner",
            "AP-BAV-P21_Unternehmen", "Bemerkungen", "AP-su", "E_Mail_Planung"
        )
    }
    
    fun parseFile(file: File): Result<List<EvuEntity>> {
        return try {
            val evus = mutableListOf<EvuEntity>()
            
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
                            .setDelimiter(';')  // EVU.csv uses semicolon delimiter
                            .setHeader()
                            .setSkipHeaderRecord(true)
                            .setIgnoreEmptyLines(true)
                            .setTrim(true)
                            .setQuote('"')
                            .setIgnoreSurroundingSpaces(true)
                            .build()
                    )
                    
                    csvParser.use { parser ->
                    val actualHeaders = parser.headerNames
                    if (actualHeaders != EXPECTED_HEADERS) {
                        val expected = EXPECTED_HEADERS.take(3).joinToString("; ")
                        val actual = actualHeaders.take(3).joinToString("; ")
                        throw CsvHeaderMismatchException(
                            "Wrong CSV file for EVU import. " +
                            "Expected headers starting with: $expected, " +
                            "but found: $actual",
                            expectedPreview = expected,
                            actualPreview = actual
                        )
                    }
                    for (record in parser) {
                        try {
                            // Use column indices to avoid encoding issues with header names
                            // CSV structure: ID_Unternehmen;Name_Unternehmen;Abkürzung_Unternehmen;Hotline_Unternehmen;...
                            val entity = EvuEntity(
                                idUnternehmen = record.get(0).toIntOrNull() ?: 0,
                                nameUnternehmen = record.get(1),
                                abkurzungUnternehmen = record.get(2),
                                hotlineUnternehmen = record.get(3).ifEmpty { null },
                                eMailUnternehmen = record.get(4).ifEmpty { null },
                                adresseStrasseUnternehmen = record.get(5).ifEmpty { null },
                                plzUnternehmen = record.get(6).ifEmpty { null },
                                ortUnternehmen = record.get(7).ifEmpty { null },
                                ansprechpartnerUnternehmen = record.get(8).ifEmpty { null },
                                eMailAnsprechUnternehmen = record.get(9).ifEmpty { null },
                                telefonAnsprechpartner = record.get(10).ifEmpty { null },
                                apBavP21Unternehmen = record.get(11).ifEmpty { null },
                                bemerkungen = record.get(12).ifEmpty { null },
                                apSu = record.get(13).ifEmpty { null },
                                eMailPlanung = record.get(14).ifEmpty { null }
                            )
                            
                            evus.add(entity)
                        } catch (e: Exception) {
                            Timber.w(e, "Failed to parse CSV record at line ${record.recordNumber}")
                        }
                        }
                    }
                }
            }
            
            Timber.i("Successfully parsed ${evus.size} EVU entries from CSV")
            Result.success(evus)
        } catch (e: Exception) {
            Timber.e(e, "Failed to parse EVU CSV file")
            Result.failure(e)
        }
    }
}
