// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity for active train audits (work in progress)
 * Stores the main train information while audit is being performed
 */
@Entity(
    tableName = "active_train_audit",
    indices = [
        Index(value = ["train_number"]),
        Index(value = ["status"]),
        Index(value = ["created_at"])
    ]
)
data class ActiveTrainAuditEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,
    
    // Row 1 - Basic train info
    @ColumnInfo(name = "train_number")
    val trainNumber: Int,
    
    @ColumnInfo(name = "train_date")
    val trainDate: String,
    
    @ColumnInfo(name = "start_time")
    val startTime: String?, // Stored as ISO-8601 time string
    
    @ColumnInfo(name = "end_time")
    val endTime: String?, // Stored as ISO-8601 time string
    
    @ColumnInfo(name = "train_id")
    val trainId: String,

    @ColumnInfo(name = "train_control_station_id")
    val trainControlStationID: Int? = null,

    // Row 2 - Control and wagon info
    @ColumnInfo(name = "train_control_station")
    val trainControlStation: String?,
    
    @ColumnInfo(name = "total_wagons")
    val totalWagons: Int?,
    
    @ColumnInfo(name = "wagon_rid")
    val wagonRid: Int?,
    
    @ColumnInfo(name = "train_id_evu")
    val trainIdEvu: String?,
    
    @ColumnInfo(name = "evu_id_unternehmen")
    val evuIdUnternehmen: Int? = null,
    
    // Row 3 - Route info
    @ColumnInfo(name = "train_debi_code")
    val trainDebiCode: Int?,

    @ColumnInfo(name = "train_start_station_id")
    val trainStartStationID: Int? = null,

    @ColumnInfo(name = "train_start_station")
    val trainStartStation: String?,

    @ColumnInfo(name = "train_border_one_id")
    val trainBorderID: Int? = null,

    //border station
    @ColumnInfo(name = "train_border_one")
    val trainBorderOne: String?,
    
    // Row 4 - Additional info
    @ColumnInfo(name = "train_end_station_id")
    val trainEndStationID: Int? = null,

    @ColumnInfo(name = "train_end_station")
    val trainEndStation: String?,
    
    @ColumnInfo(name = "train_language")
    val trainLanguage: String?,
    
    @ColumnInfo(name = "comments")
    val comments: String,
    
    @ColumnInfo(name = "train_id_auditor")
    val trainIdAuditor: String?,
    
    @ColumnInfo(name = "measure_id")
    val measureId: Int?,
    
    // Status and flags
    @ColumnInfo(name = "status")
    val status: String, // TrainStatusType.name (IN_PROGRESS, COMPLETED, SENT, NOT_OPEN)
    
    @ColumnInfo(name = "has_alert")
    val hasAlert: Boolean,
    
    @ColumnInfo(name = "email_sent")
    val emailSent: Boolean,
    
    @ColumnInfo(name = "email_to")
    val emailTo: String,
    
    @ColumnInfo(name = "import_date")
    val importDate: String? = null,
    
    // Timestamps
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
