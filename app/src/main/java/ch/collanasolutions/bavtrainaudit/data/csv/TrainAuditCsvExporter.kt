// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.csv

import android.content.Context
import ch.collanasolutions.bavtrainaudit.ui.state.data.TrainInfoState
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonDataState
import ch.collanasolutions.bavtrainaudit.ui.state.enums.WagonStatusColorType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * CSV Exporter for Train Audit data
 * Exports train audit data to CSV format matching BAV Excel template
 * Format: One row per wagon with all train and error information
 */
class TrainAuditCsvExporter(private val context: Context) {

    /**
     * Export state to track progress and status
     */
    sealed class ExportState {
        object Idle : ExportState()
        object InProgress : ExportState()
        data class Success(val filePath: String) : ExportState()
        data class Error(val message: String, val exception: Throwable? = null) : ExportState()
    }

    private val _exportState = MutableStateFlow<ExportState>(ExportState.Idle)
    val exportState: StateFlow<ExportState> = _exportState.asStateFlow()

    /**
     * Generate CSV filename based on train data
     * Format: BAV-Betriebskontrolle_Güterzüge_ID-{trainNumber}_{trainId}.csv
     */
    private fun generateFileName(train: TrainInfoState): String {
        val trainNumber = train.trainNumber ?: "UNKNOWN"
        val trainId = train.trainId.replace("_", "-")
        return "BAV-Betriebskontrolle_Gueterzuege_ID-${trainNumber}_${trainId}.csv"
    }

    /**
     * Export train audit data to CSV file
     * 
     * @param outputDir Directory where CSV file will be saved
     * @param train Train info state containing all audit data
     * @param measureId The measure ID (from measures table) for the Massnahme ID column
     * @param measureText The resolved measure short text for the Massnahme column
     * @return Result with file path or error
     */
    suspend fun exportTrainAudit(
        outputDir: File,
        train: TrainInfoState,
        measureId: Int? = null,
        measureText: String = ""
    ): Result<String> {
        _exportState.value = ExportState.InProgress

        return try {
            // Ensure output directory exists
            if (!outputDir.exists()) {
                outputDir.mkdirs()
            }

            val fileName = generateFileName(train)
            val outputFile = File(outputDir, fileName)

            Timber.d("Starting CSV export to: ${outputFile.absolutePath}")

            // Use FileOutputStream with UTF-8 BOM for Excel compatibility
            FileOutputStream(outputFile).use { fos ->
                // Write UTF-8 BOM (0xEF, 0xBB, 0xBF) for Excel
                fos.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
                
                OutputStreamWriter(fos, StandardCharsets.UTF_8).use { writer ->
                    // Write header row
                    writeHeader(writer)
                    
                    // Write data rows - one row per wagon (or one row if no wagons)
                    if (train.wagons.isEmpty()) {
                        // If no wagons, write one row with train info only
                        writeDataRow(writer, train, null, null, measureId, measureText)
                    } else {
                        train.wagons.forEach { wagon ->
                            if (wagon.errors.isEmpty()) {
                                // Wagon with no errors - write one row
                                writeDataRow(writer, train, wagon, null, measureId, measureText)
                            } else {
                                // Wagon with errors - write one row per error
                                wagon.errors.forEach { error ->
                                    writeDataRow(writer, train, wagon, error, measureId, measureText)
                                }
                            }
                        }
                    }
                }
            }

            val filePath = outputFile.absolutePath
            _exportState.value = ExportState.Success(filePath)
            Timber.i("CSV export successful: $filePath")
            Result.success(filePath)

        } catch (e: IOException) {
            val errorMsg = "Failed to write CSV file: ${e.message}"
            _exportState.value = ExportState.Error(errorMsg, e)
            Timber.e(e, errorMsg)
            Result.failure(e)
        } catch (e: Exception) {
            val errorMsg = "Unexpected error during CSV export: ${e.message}"
            _exportState.value = ExportState.Error(errorMsg, e)
            Timber.e(e, errorMsg)
            Result.failure(e)
        }
    }

    /**
     * Write CSV header row
     * Column order matches BAV Excel template
     */
    private fun writeHeader(writer: OutputStreamWriter) {
        val headers = listOf(
            "ID",                    // 1
            "Zugnummer",            // 2
            "Kontrolldatum",        // 3
            "BeginnKontrolle",      // 4
            "EndeKontrolle",        // 5
            "Kontrollbahnhof ID",   // 6
            "Kontrollbahnhof",      // 7
            "RID",                  // 8
            "EVU ID",               // 9
            "EVU",                  // 10
            "DebiCode",             // 11
            "Startbahnhof ID",      // 12
            "Startbahnhof",         // 13
            "Endbahnhof ID",        // 14
            "Endbahnhof",           // 15
            "GrenzeEin ID",         // 16
            "GrenzeEin",            // 17
            "Auditor ID",           // 18
            "Auditor",              // 19
            "Massnahme ID",         // 20
            "Massnahme",            // 21
            "Bemerkung",            // 22
            "Sprache",              // 23
            "R",                    // 24
            "Wagnenummer",          // 25
            "Fehler",               // 26
            "Fehlercode",           // 27
            "Wagenhalter",          // 28
            "UNO G/S",              // 29
            "Bemerkung"             // 30 (wagon error comments)
        )
        
        writer.write(headers.joinToString(";"))
        writer.write("\n")
    }

    /**
     * Write a data row to CSV
     * Each row contains train info + wagon info + error info (if applicable)
     */
    private fun writeDataRow(
        writer: OutputStreamWriter,
        train: TrainInfoState,
        wagon: WagonDataState?,
        error: ch.collanasolutions.bavtrainaudit.ui.state.data.WagonErrorEntryState?,
        measureId: Int?,
        measureText: String
    ) {
        val row = buildList {
            // 1. ID
            add(train.trainId)
            
            // 2. Zugnummer
            add(train.trainNumber?.toString() ?: "")
            
            // 3. Kontrolldatum (format: dd.MM.yyyy or existing format)
            add(train.trainDate)
            
            // 4. BeginnKontrolle (format: HH:mm)
            add(formatTime(train.startTime))
            
            // 5. EndeKontrolle (format: HH:mm)
            add(formatTime(train.endTime))
            
            // 6. Kontrollbahnhof ID
            add(train.trainControlStationID.toString() ?: "")
            
            // 7. Kontrollbahnhof
            add(train.trainControlStation ?: "")
            
            // 8. RID
            add(train.wagonRid?.toString() ?: "")
            
            // 9. EVU ID
            add(train.evuIdUnternehmen?.toString() ?: "")
            
            // 10. EVU
            add(train.trainIdEvu ?: "")
            
            // 11. DebiCode
            add(train.trainDebiCode?.toString() ?: "")
            
            // 12. Startbahnhof ID
            add(train.trainStartStationID.toString() ?: "")
            
            // 13. Startbahnhof
            add(train.trainStartStation ?: "")
            
            // 14. Endbahnhof ID
            add(train.trainEndStationID.toString() ?: "")
            
            // 15. Endbahnhof
            add(train.trainEndStation ?: "")
            
            // 16. GrenzeEin ID
            add(train.trainBorderOneID.toString() ?: "")
            
            // 17. GrenzeEin
            add(train.trainBorderOne ?: "")
            
            // 18. Auditor ID
            add(train.trainIdAuditor?.substringBefore(" ") ?: "")
            
            // 19. Auditor name)
            add(train.trainIdAuditor?.substringAfter(" ") ?: "")
            
            // 20. Massnahme ID
            add(measureId?.toString() ?: "")
            
            // 21. Massnahme
            add(measureText)
            
            // 22. Bemerkung (train comments)
            add(train.comments)
            
            // 23. Sprache
            add(train.trainLanguage ?: "")

            // 24. R - Number of the wagon
            add(wagon?.r ?: "")

            // 25. Wagnenummer
            add(wagon?.wagonNr ?: "")
            
            // 26. Fehler (Checked by status_color in wagon_data)
            //add(error?.errorCode?.department ?: "")
            add(wagon?.hasFailure(context) ?: "")
            
            // 27. Fehlercode
            add(error?.errorCode?.code ?: "")
            
            // 28. Wagenhalter (VKM)
            add(error?.carOwner ?: wagon?.vkm ?: "")
            
            // 29. UNO G/S
            add(error?.wagonUn ?: wagon?.unoGs ?: "")
            
            // 30. Bemerkung (error comments)
            add(error?.comments ?: "")
        }
        
        // Escape and write row and separator
        writer.write(row.joinToString(";") { escapeCsvValue(it) })
        writer.write("\n")
    }

    /**
     * Format LocalDateTime to HH:mm string
     */
    private fun formatTime(time: LocalDateTime?): String {
        return time?.format(DateTimeFormatter.ofPattern("HH:mm")) ?: ""
    }

    /**
     * Escape CSV values to handle special characters
     * Handles semicolons, quotes, and newlines
     */
    private fun escapeCsvValue(value: String): String {
        if (value.isEmpty()) return value

        val needsEscaping = value.contains(';') || 
                           value.contains('"') || 
                           value.contains('\n') || 
                           value.contains('\r')

        return if (needsEscaping) {
            // Escape quotes by doubling them and wrap in quotes
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }

    /**
     * Reset the export state
     */
    fun resetState() {
        _exportState.value = ExportState.Idle
    }
}
