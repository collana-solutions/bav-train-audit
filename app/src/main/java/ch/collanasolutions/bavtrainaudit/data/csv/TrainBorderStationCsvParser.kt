// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.csv

import ch.collanasolutions.bavtrainaudit.data.local.entities.TrainBorderStationEntity
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVParser
import timber.log.Timber
import java.io.BufferedInputStream
import java.io.File
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets

/**
 * Parser for Train Border Station CSV files
 */
class TrainBorderStationCsvParser {
    
    companion object {
        val EXPECTED_HEADERS = listOf("ID", "GBF_Name", "GBF_Leitweg")
    }
    
    /**
     * Parse Train Border Station CSV file
     * @param file The CSV file to parse
     * @return Result containing list of TrainBorderStationEntity or error
     */
    fun parseFile(file: File): Result<List<TrainBorderStationEntity>> {
        return try {
            val trainBorderStations = mutableListOf<TrainBorderStationEntity>()
            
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
                    val csvFormat = CSVFormat.DEFAULT.builder()
                        .setDelimiter(';')
                        .setHeader()
                        .setSkipHeaderRecord(true)
                        .setTrim(true)
                        .build()
                    
                    val parser = CSVParser(reader, csvFormat)
                    
                    parser.use { csvParser ->
                    val actualHeaders = csvParser.headerNames
                    if (actualHeaders != EXPECTED_HEADERS) {
                        val expected = EXPECTED_HEADERS.take(3).joinToString("; ")
                        val actual = actualHeaders.take(3).joinToString("; ")
                        throw CsvHeaderMismatchException(
                            "Wrong CSV file for Train Border Station import. " +
                            "Expected headers starting with: $expected, " +
                            "but found: $actual",
                            expectedPreview = expected,
                            actualPreview = actual
                        )
                    }
                    for (record in csvParser) {
                        try {
                            val entity = TrainBorderStationEntity(
                                id = record.get("ID").toIntOrNull() ?: 0,
                                gbfName = record.get("GBF_Name"),
                                gbfLeitweg = record.get("GBF_Leitweg")
                            )
                            trainBorderStations.add(entity)
                        } catch (e: Exception) {
                            Timber.w(e, "Skipping invalid record at line ${record.recordNumber}")
                        }
                        }
                    }
                }
            }
            
            Timber.i("Parsed ${trainBorderStations.size} train border station entries from CSV")
            Result.success(trainBorderStations)
        } catch (e: Exception) {
            Timber.e(e, "Failed to parse train border station CSV file")
            Result.failure(e)
        }
    }
}
