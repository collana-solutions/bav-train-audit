// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.csv

import ch.collanasolutions.bavtrainaudit.data.local.entities.TrainStationEntity
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVParser
import timber.log.Timber
import java.io.BufferedInputStream
import java.io.File
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets

class TrainStationCsvParser {
    
    companion object {
        val EXPECTED_HEADERS = listOf(
            "ID", "Bhf_Bahnhofname", "Bhf_Landname", "Bhf_Abkürzung",
            "Bhf_Landcode", "Bhf_Etikette", "Bhf_Code"
        )
    }
    
    fun parseFile(file: File): Result<List<TrainStationEntity>> {
        return try {
            val trainStations = mutableListOf<TrainStationEntity>()
            var skippedRecords = 0
            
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
                            .setDelimiter(';')  // Bahnhöfe.csv uses semicolon delimiter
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
                            "Wrong CSV file for Train Station import. " +
                            "Expected headers starting with: $expected, " +
                            "but found: $actual",
                            expectedPreview = expected,
                            actualPreview = actual
                        )
                    }
                    var recordCount = 0
                    for (record in parser) {
                        recordCount++
                        try {
                            // Validate record has expected number of columns
                            if (record.size() < 7) {
                                skippedRecords++
                                Timber.w("Skipping malformed record at line ${record.recordNumber}: expected 7 columns, found ${record.size()}")
                                continue
                            }
                            
                            // Debug first few records
                            if (recordCount <= 5) {
                                Timber.d("Record ${record.recordNumber}: size=${record.size()}, values=[${record.toList().joinToString(", ")}]")
                            }
                            
                            // Use column indices to avoid encoding issues with header names
                            // CSV structure: ID,Bhf_Bahnhofname,Bhf_Landname,Bhf_Abkürzung,Bhf_Landcode,Bhf_Etikette,Bhf_Code
                            val entity = TrainStationEntity(
                                id = record.get(0).toIntOrNull() ?: 0,
                                bhfBahnhofname = record.get(1),
                                bhfLandname = record.get(2),
                                bhfAbkuerzung = record.get(3),
                                bhfLandcode = record.get(4),
                                bhfEtikette = record.get(5),
                                bhfCode = record.get(6)
                            )
                            
                            trainStations.add(entity)
                        } catch (e: Exception) {
                            skippedRecords++
                            Timber.w(e, "Failed to parse CSV record at line ${record.recordNumber}")
                        }
                        }
                    }
                }
            }
            
            if (skippedRecords > 0) {
                Timber.w("Skipped $skippedRecords malformed records during CSV parsing")
            }
            Timber.i("Successfully parsed ${trainStations.size} train station entries from CSV")
            Result.success(trainStations)
        } catch (e: Exception) {
            Timber.e(e, "Failed to parse TrainStation CSV file")
            Result.failure(e)
        }
    }
}
