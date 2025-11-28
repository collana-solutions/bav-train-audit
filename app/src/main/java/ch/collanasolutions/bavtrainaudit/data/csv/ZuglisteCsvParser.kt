package ch.collanasolutions.bavtrainaudit.data.csv

import ch.collanasolutions.bavtrainaudit.data.local.entities.ZuglisteEntity
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVParser
import timber.log.Timber
import java.io.File
import java.io.FileReader

/**
 * CSV Parser for Zugliste (Train List) import
 * Parses the Zugliste CSV file structure
 */
class ZuglisteCsvParser {
    
    /**
     * Parse Zugliste CSV file
     * Returns list of ZuglisteEntity objects
     */
    fun parseFile(file: File): Result<List<ZuglisteEntity>> {
        return try {
            val zuglist = mutableListOf<ZuglisteEntity>()
            
            FileReader(file).use { reader ->
                val csvParser = CSVParser(
                    reader,
                    CSVFormat.DEFAULT
                        .builder()
                        .setDelimiter(',')
                        .setHeader()
                        .setSkipHeaderRecord(true)
                        .setIgnoreEmptyLines(true)
                        .setTrim(true)
                        .setQuote('\"')
                        .setIgnoreSurroundingSpaces(true)
                        .build()
                )
                
                csvParser.use { parser ->
                    for (record in parser) {
                        try {
                            val entity = ZuglisteEntity(
                                trassenId = record.get("Trassen-ID") ?: "",
                                betriebstag = record.get("Betriebstag") ?: "",
                                von = record.get("Von") ?: "",
                                vtVon = record.get("VT von") ?: "",
                                bis = record.get("Bis") ?: "",
                                vtBis = record.get("VT bis") ?: "",
                                r = record.get("R")?.ifEmpty { null },
                                wgNr = record.get("WG-Nr") ?: "",
                                lz = record.get("LZ")?.ifEmpty { null },
                                eBhf = record.get("E-Bhf")?.ifEmpty { null },
                                es = record.get("ES")?.ifEmpty { null },
                                a = record.get("A")?.ifEmpty { null },
                                tara = record.get("Tara")?.ifEmpty { null },
                                netto = record.get("Netto")?.ifEmpty { null },
                                brutto = record.get("Brutto")?.ifEmpty { null },
                                lup = record.get("LUP")?.ifEmpty { null },
                                b = record.get("B")?.ifEmpty { null },
                                brs = record.get("BrS")?.ifEmpty { null },
                                p = record.get("P")?.ifEmpty { null },
                                g = record.get("G")?.ifEmpty { null },
                                r2 = record.get("R")?.ifEmpty { null },  // Second R column
                                vmax = record.get("Vmax")?.ifEmpty { null },
                                hb = record.get("Hb")?.ifEmpty { null },
                                fhk = record.get("Fhk")?.ifEmpty { null },
                                asField = record.get("aS")?.ifEmpty { null },
                                unoGs = record.get("UNO G/S")?.ifEmpty { null },
                                befB = record.get("Bef-B")?.ifEmpty { null },
                                fag = record.get("FAG")?.ifEmpty { null },
                                debic = record.get("Debic")?.ifEmpty { null },
                                musterT = record.get("MusterT")?.ifEmpty { null }
                            )
                            
                            zuglist.add(entity)
                        } catch (e: Exception) {
                            Timber.w(e, "Failed to parse CSV record at line ${record.recordNumber}")
                            // Continue with next record
                        }
                    }
                }
            }
            
            Timber.i("Successfully parsed ${zuglist.size} zugliste entries from CSV")
            Result.success(zuglist)
        } catch (e: Exception) {
            Timber.e(e, "Failed to parse Zugliste CSV file")
            Result.failure(e)
        }
    }
}
