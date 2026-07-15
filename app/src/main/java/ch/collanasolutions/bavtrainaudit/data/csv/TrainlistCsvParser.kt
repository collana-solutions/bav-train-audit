// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.csv

import ch.collanasolutions.bavtrainaudit.data.local.entities.TrainlistEntity
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVParser
import timber.log.Timber
import java.io.BufferedInputStream
import java.io.File
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * CSV Parser for Trainlist (Train List) import
 * Parses the trainlist CSV file structure
 */
class TrainlistCsvParser {
    
    companion object {
        const val EXPECTED_COLUMN_COUNT = 29
        // Key headers validated by name (columns accessed by index are excluded: R at 6, LüP at 14, R at 19)
        val REQUIRED_HEADERS = setOf(
            "Trassen-ID", "Betriebstag", "Von", "VT von", "Bis", "VT bis",
            "WG-Nr", "E-Bhf", "ES", "A", "Tara", "Netto", "Brutto",
            "B", "BrS", "P", "G", "Vmax", "Hb", "Fhk", "aS",
            "UNO G/S", "Bef-B", "GM", "Art", "MusterT"
        )
    }
    
    /**
     * Parse Trainlist CSV file
     * Returns list of TrainlistEntity objects
     */
    fun parseFile(file: File): Result<List<TrainlistEntity>> {
        return try {
            val trainlist = mutableListOf<TrainlistEntity>()
            // Generate unique timestamp for this import batch in format DDMMyyyyHHmm
            val importTimestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("ddMMyyyyHHmmss"))
            // Generate formatted import date for display (dd.MM.yyyy HH:mm)
            val importDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"))
            
            // Use InputStreamReader with UTF-8 to handle BOM properly
            BufferedInputStream(file.inputStream()).use { inputStream ->
                // Skip BOM if present
                inputStream.mark(3)
                val bom = ByteArray(3)
                val bytesRead = inputStream.read(bom)
                if (bytesRead == 3 && bom[0] == 0xEF.toByte() && bom[1] == 0xBB.toByte() && bom[2] == 0xBF.toByte()) {
                    // BOM detected, skip it
                    Timber.d("BOM detected and skipped")
                } else {
                    // No BOM, reset to start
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
                            .setQuote('\"')
                            .setIgnoreSurroundingSpaces(true)
                            .build()
                    )
                    
                    csvParser.use { parser ->
                        val actualHeaders = parser.headerNames
                        if (actualHeaders.size != EXPECTED_COLUMN_COUNT ||
                            !actualHeaders.containsAll(REQUIRED_HEADERS)) {
                            val expected = "Trassen-ID; Betriebstag; Von"
                            val actual = actualHeaders.take(3).joinToString("; ")
                            throw CsvHeaderMismatchException(
                                "Wrong CSV file for Trainlist import. " +
                                "Expected $EXPECTED_COLUMN_COUNT columns with headers like: $expected, " +
                                "but found ${actualHeaders.size} columns starting with: $actual",
                                expectedPreview = expected,
                                actualPreview = actual
                            )
                        }
                        for (record in parser) {
                        try {
                            val trassenId = record.get("Trassen-ID") ?: ""
                            val trainId = "${trassenId}_${importTimestamp}"
                            
                            val entity = TrainlistEntity(
                                trainId = trainId,
                                trassenId = trassenId,
                                betriebstag = record.get("Betriebstag") ?: "",
                                von = record.get("Von") ?: "",
                                vtVon = record.get("VT von") ?: "",
                                bis = record.get("Bis") ?: "",
                                vtBis = record.get("VT bis") ?: "",
                                r = record.get(6)?.ifEmpty { null },  // Column 7 (index 6) - First R
                                wgNr = record.get("WG-Nr") ?: "",
                                eBhf = record.get("E-Bhf")?.ifEmpty { null },
                                es = record.get("ES")?.ifEmpty { null },
                                a = record.get("A")?.ifEmpty { null },
                                tara = record.get("Tara")?.ifEmpty { null },
                                netto = record.get("Netto")?.ifEmpty { null },
                                brutto = record.get("Brutto")?.ifEmpty { null },
                                lup = record.get(14)?.ifEmpty { null },  // Column 15 (index 14) - LüP (using index to avoid encoding issues)
                                b = record.get("B")?.ifEmpty { null },
                                brs = record.get("BrS")?.ifEmpty { null },
                                p = record.get("P")?.ifEmpty { null },
                                g = record.get("G")?.ifEmpty { null },
                                r2 = record.get(19)?.ifEmpty { null },  // Column 20 (index 19) - Second R
                                vmax = record.get("Vmax")?.ifEmpty { null },
                                hb = record.get("Hb")?.ifEmpty { null },
                                fhk = record.get("Fhk")?.ifEmpty { null },
                                asField = record.get("aS")?.ifEmpty { null },
                                unoGs = record.get("UNO G/S")?.ifEmpty { null },
                                befB = record.get("Bef-B")?.ifEmpty { null },
                                gm = record.get("GM")?.ifEmpty { null },
                                art = record.get("Art")?.ifEmpty { null },
                                musterT = record.get("MusterT")?.ifEmpty { null },
                                importDate = importDate
                            )
                            
                            trainlist.add(entity)
                        } catch (e: Exception) {
                            Timber.w(e, "Failed to parse CSV record at line ${record.recordNumber}")
                            // Continue with next record
                            }
                        }
                    }
                }
            }
            
            // EDGE CASE: detect and disambiguate duplicate WG-Nr values — see resolveWgNrDuplicates()
            val resolvedTrainlist = resolveWgNrDuplicates(trainlist)
            Timber.i("Successfully parsed ${resolvedTrainlist.size} trainlist entries from CSV")
            Result.success(resolvedTrainlist)
        } catch (e: Exception) {
            Timber.e(e, "Failed to parse Trainlist CSV file")
            Result.failure(e)
        }
    }

    /**
     * EDGE CASE: Resolves duplicate WG-Nr values within the same CSV import batch.
     *
     * When a CSV file contains multiple rows with identical WG-Nr values they must be
     * stored as distinct records in the database. Duplicate entries receive sequential
     * numeric suffixes starting at -1 (e.g. "12345" → "12345-1", "12345-2", …).
     * WG-Nr values that appear only once are left unchanged.
     *
     * Examples:
     *   Input:  ["ABC", "ABC", "XYZ", "ABC"]
     *   Output: ["ABC-1", "ABC-2", "XYZ", "ABC-3"]
     *
     *   Input:  ["A", "B", "C"]
     *   Output: ["A", "B", "C"]  — no change, no duplicates
     *
     * @param entities Parsed entities, potentially containing duplicate [TrainlistEntity.wgNr] values.
     * @return New list with all duplicate wgNr values disambiguated. Order is preserved.
     */
    private fun resolveWgNrDuplicates(entities: List<TrainlistEntity>): List<TrainlistEntity> {
        // Step 1: Count occurrences of each WG-Nr across the entire batch
        val occurrenceCount = entities.groupingBy { it.wgNr }.eachCount()

        // Step 2: Identify which WG-Nr values are duplicated (appear more than once)
        val duplicatedWgNrs = occurrenceCount.filter { it.value > 1 }.keys.toSet()

        // Fast-path: nothing to do if there are no duplicates in this batch
        if (duplicatedWgNrs.isEmpty()) return entities

        // Log at WARNING level so the anomaly is visible in logcat / Timber output
        Timber.w(
            "Duplicate WG-Nr values detected in CSV import — applying suffix disambiguation. " +
            "Affected WG-Nr values: $duplicatedWgNrs"
        )

        // Step 3: Walk the list in-order, assigning incremental suffixes per duplicate key.
        //         A separate counter per WG-Nr ensures -1, -2, -3 … regardless of interleaving.
        val suffixCounters = mutableMapOf<String, Int>()
        return entities.map { entity ->
            if (entity.wgNr in duplicatedWgNrs) {
                val counter = (suffixCounters[entity.wgNr] ?: 0) + 1
                suffixCounters[entity.wgNr] = counter
                entity.copy(wgNr = "${entity.wgNr}-$counter")
            } else {
                entity  // Single-occurrence WG-Nr: no modification
            }
        }
    }
}
