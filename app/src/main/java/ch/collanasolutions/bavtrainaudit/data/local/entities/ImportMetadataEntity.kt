// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for tracking import metadata
 * Stores information about the last successful import for each CSV type
 */
@Entity(tableName = "import_metadata")
data class ImportMetadataEntity(
    @PrimaryKey
    @ColumnInfo(name = "import_type")
    val importType: String, // e.g., "trainlist", "train_station", "auditor", "error_catalogue", etc.
    
    @ColumnInfo(name = "last_import_timestamp")
    val lastImportTimestamp: Long, // Unix timestamp in milliseconds
    
    @ColumnInfo(name = "last_import_date_formatted")
    val lastImportDateFormatted: String, // Human-readable format for display
    
    @ColumnInfo(name = "import_count")
    val importCount: Int = 1, // Track how many times this type has been imported
    
    @ColumnInfo(name = "last_record_count")
    val lastRecordCount: Int = 0 // Number of records in the last import
)
