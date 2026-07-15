// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity for Train Stations
 * Based on TBL_Bahnhoefe CSV structure
 */
@Entity(
    tableName = "train_station",
    indices = [
        Index(value = ["bhf_abkuerzung"], unique = true),
        Index(value = ["bhf_bahnhofname"])
    ]
)
data class TrainStationEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: Int,
    
    @ColumnInfo(name = "bhf_bahnhofname")
    val bhfBahnhofname: String,
    
    @ColumnInfo(name = "bhf_landname")
    val bhfLandname: String,
    
    @ColumnInfo(name = "bhf_abkuerzung")
    val bhfAbkuerzung: String,
    
    @ColumnInfo(name = "bhf_landcode")
    val bhfLandcode: String,
    
    @ColumnInfo(name = "bhf_etikette")
    val bhfEtikette: String,
    
    @ColumnInfo(name = "bhf_code")
    val bhfCode: String
)
