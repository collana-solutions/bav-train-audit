package ch.collanasolutions.bavtrainaudit.data.csv

import ch.collanasolutions.bavtrainaudit.data.local.entities.BahnhofeEntity
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVParser
import timber.log.Timber
import java.io.File
import java.io.FileReader

class BahnhofeCsvParser {
    
    fun parseFile(file: File): Result<List<BahnhofeEntity>> {
        return try {
            val bahnhofe = mutableListOf<BahnhofeEntity>()
            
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
                            val entity = BahnhofeEntity(
                                id = record.get("ID").toIntOrNull() ?: 0,
                                bhfBahnhofname = record.get("Bhf_Bahnhofname") ?: "",
                                bhfLandname = record.get("Bhf_Landname") ?: "",
                                bhfAbkuerzung = record.get("Bhf_Abkurzung") ?: "",
                                bhfLandcode = record.get("Bhf_Landcode") ?: "",
                                bhfEtikette = record.get("Bhf_Etikette") ?: "",
                                bhfCode = record.get("Bhf_Code") ?: ""
                            )
                            
                            bahnhofe.add(entity)
                        } catch (e: Exception) {
                            Timber.w(e, "Failed to parse CSV record at line ${record.recordNumber}")
                        }
                    }
                }
            }
            
            Timber.i("Successfully parsed ${bahnhofe.size} bahnhofe entries from CSV")
            Result.success(bahnhofe)
        } catch (e: Exception) {
            Timber.e(e, "Failed to parse Bahnhofe CSV file")
            Result.failure(e)
        }
    }
}
