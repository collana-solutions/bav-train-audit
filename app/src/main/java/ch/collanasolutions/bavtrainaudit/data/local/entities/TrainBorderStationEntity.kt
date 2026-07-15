// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity representing Train Border Stations data
 */
@Entity(
    tableName = "train_border_station",
    indices = [
        Index(value = ["gbf_name"], unique = true)
    ]
)
data class TrainBorderStationEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: Int,
    
    @ColumnInfo(name = "gbf_name")
    val gbfName: String,
    
    @ColumnInfo(name = "gbf_leitweg")
    val gbfLeitweg: String
)
