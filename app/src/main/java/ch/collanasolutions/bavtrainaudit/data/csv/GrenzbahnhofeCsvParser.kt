package ch.collanasolutions.bavtrainaudit.data.csv

import ch.collanasolutions.bavtrainaudit.data.local.entities.GrenzbahnhofeEntity
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVParser
import timber.log.Timber
import java.io.File
import java.io.FileReader

/**
 * Parser for Grenzbahnhofe CSV files
 */
class GrenzbahnhofeCsvParser {
    
    /**
     * Parse Grenzbahnhofe CSV file
     * @param file The CSV file to parse
     * @return Result containing list of GrenzbahnhofeEntity or error
     */
    fun parseFile(file: File): Result<List<GrenzbahnhofeEntity>> {
        return try {
            val grenzbahnhofe = mutableListOf<GrenzbahnhofeEntity>()
            
            FileReader(file).use { reader ->
                val csvFormat = CSVFormat.DEFAULT.builder()
                    .setDelimiter(';')
                    .setHeader()
                    .setSkipHeaderRecord(true)
                    .setTrim(true)
                    .build()
                
                val parser = CSVParser(reader, csvFormat)
                
                parser.use { csvParser ->
                    for (record in csvParser) {
                        try {
                            val entity = GrenzbahnhofeEntity(
                                id = 0, // Auto-generated
                                gbfName = record.get("GBF_Name"),
                                gbfLeitweg = record.get("GBF_Leitweg")
                            )
                            grenzbahnhofe.add(entity)
                        } catch (e: Exception) {
                            Timber.w(e, "Skipping invalid record at line ${record.recordNumber}")
                        }
                    }
                }
            }
            
            Timber.i("Parsed ${grenzbahnhofe.size} grenzbahnhofe entries from CSV")
            Result.success(grenzbahnhofe)
        } catch (e: Exception) {
            Timber.e(e, "Failed to parse grenzbahnhofe CSV file")
            Result.failure(e)
        }
    }
}
