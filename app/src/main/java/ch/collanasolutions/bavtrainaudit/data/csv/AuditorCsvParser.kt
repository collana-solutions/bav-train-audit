package ch.collanasolutions.bavtrainaudit.data.csv

import ch.collanasolutions.bavtrainaudit.data.local.entities.AuditorEntity
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVParser
import timber.log.Timber
import java.io.File
import java.io.FileReader

class AuditorCsvParser {
    
    fun parseFile(file: File): Result<List<AuditorEntity>> {
        return try {
            val auditors = mutableListOf<AuditorEntity>()
            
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
                            val entity = AuditorEntity(
                                idAuditor = record.get("ID_Auditor").toIntOrNull() ?: 0,
                                abkurzungAuditor = record.get("Abkurzung_Auditor") ?: "",
                                nameAuditor = record.get("Name_Auditor") ?: "",
                                vornameAuditor = record.get("Vorname_Auditor") ?: "",
                                mobiltelefonAuditor = record.get("Mobiltelefon_Auditor")?.ifEmpty { null },
                                eMailAuditor = record.get("E_Mail_Auditor") ?: ""
                            )
                            
                            auditors.add(entity)
                        } catch (e: Exception) {
                            Timber.w(e, "Failed to parse CSV record at line ${record.recordNumber}")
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
