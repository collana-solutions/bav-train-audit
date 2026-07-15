// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.csv

import ch.collanasolutions.bavtrainaudit.data.local.entities.MeasuresEntity
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVParser
import timber.log.Timber
import java.io.BufferedInputStream
import java.io.File
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets

class MeasuresCsvParser {
    
    companion object {
        val EXPECTED_HEADERS = listOf(
            "ID_Massnahme_Zug", "Massnahme_Text", "Massnahme_Kurz",
            "Massnahme_Text_FR", "Massnahme_Kurz_FR", "Massnahme_Text_IT",
            "Massnahme_Kurz_IT", "Massnahme_Text_EN", "Massnahme_Kurz_EN"
        )
    }
    
    fun parseFile(file: File): Result<List<MeasuresEntity>> {
        return try {
            val measures = mutableListOf<MeasuresEntity>()
            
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
                            .setDelimiter(';')  // Massnahmen.csv uses semicolon delimiter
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
                            "Wrong CSV file for Measures import. " +
                            "Expected headers starting with: $expected, " +
                            "but found: $actual",
                            expectedPreview = expected,
                            actualPreview = actual
                        )
                    }
                    for (record in parser) {
                        try {
                            // Use column indices to avoid encoding issues with header names
                            // CSV structure: ID_Massnahme_Zug;Massnahme_Text_DE;Massnahme_Kurz_DE;Massnahme_Text_FR;Massnahme_Kurz_FR;Massnahme_Text_IT;Massnahme_Kurz_IT;Massnahme_Text_EN;Massnahme_Kurz_EN
                            val entity = MeasuresEntity(
                                idMassnahmeZug = record.get(0).toIntOrNull() ?: 0,
                                massnahmeTextDe = record.get(1),
                                massnahmeKurzDe = record.get(2),
                                massnahmeTextFr = record.get(3),
                                massnahmeKurzFr = record.get(4),
                                massnahmeTextIt = record.get(5),
                                massnahmeKurzIt = record.get(6),
                                massnahmeTextEn = record.get(7).ifEmpty { "" },
                                massnahmeKurzEn = record.get(8).ifEmpty { "" }
                            )
                            
                            measures.add(entity)
                        } catch (e: Exception) {
                            Timber.w(e, "Failed to parse CSV record at line ${record.recordNumber}")
                        }
                        }
                    }
                }
            }
            
            Timber.i("Successfully parsed ${measures.size} Measures entries from CSV")
            Result.success(measures)
        } catch (e: Exception) {
            Timber.e(e, "Failed to parse Measures CSV file")
            Result.failure(e)
        }
    }
}
