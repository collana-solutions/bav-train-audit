// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.csv

import ch.collanasolutions.bavtrainaudit.data.local.entities.AuditorEntity
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVParser
import timber.log.Timber
import java.io.BufferedInputStream
import java.io.File
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets

class AuditorCsvParser {
    
    companion object {
        val EXPECTED_HEADERS = listOf(
            "ID_Auditor", "Abkürzung_Auditor", "Name_Auditor",
            "Vorname_Auditor", "Mobiltelefon_Auditor", "E_Mail_Auditor"
        )
    }
    
    fun parseFile(file: File): Result<List<AuditorEntity>> {
        return try {
            val auditors = mutableListOf<AuditorEntity>()
            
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
                            .setDelimiter(';')  // Auditoren.csv uses semicolon delimiter
                            .setHeader()
                            .setSkipHeaderRecord(true)
                            .setIgnoreEmptyLines(true)
                            .setTrim(true)
                            .setQuote('\"')
                            .setIgnoreSurroundingSpaces(true)
                            .build()
                    )
                    
                    csvParser.use { parser ->
                    val actualHeaders = parser.headerNames
                    if (actualHeaders != EXPECTED_HEADERS) {
                        val expected = EXPECTED_HEADERS.take(3).joinToString("; ")
                        val actual = actualHeaders.take(3).joinToString("; ")
                        throw CsvHeaderMismatchException(
                            "Wrong CSV file for Auditor import. " +
                            "Expected headers starting with: $expected, " +
                            "but found: $actual",
                            expectedPreview = expected,
                            actualPreview = actual
                        )
                    }
                    for (record in parser) {
                        try {
                            // Use column indices to avoid encoding issues with header names
                            // CSV structure: ID_Auditor;Abkürzung_Auditor;Name_Auditor;Vorname_Auditor;Mobiltelefon_Auditor;E_Mail_Auditor
                            val entity = AuditorEntity(
                                idAuditor = record.get(0).toIntOrNull() ?: 0,
                                abkurzungAuditor = record.get(1),
                                nameAuditor = record.get(2),
                                vornameAuditor = record.get(3),
                                mobiltelefonAuditor = record.get(4).ifEmpty { null },
                                eMailAuditor = record.get(5)
                            )
                            
                            auditors.add(entity)
                        } catch (e: Exception) {
                            Timber.w(e, "Failed to parse CSV record at line ${record.recordNumber}")
                        }
                        }
                    }
                }
            }
            
            Timber.i("Successfully parsed ${auditors.size} auditor entries from CSV")
            Result.success(auditors)
        } catch (e: Exception) {
            Timber.e(e, "Failed to parse Auditor CSV file")
            Result.failure(e)
        }
    }
}
