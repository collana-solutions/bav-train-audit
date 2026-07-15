// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing Measures (Massnahmen) - corrective actions/measures data for trains
 * Based on TBL_Massnahme_Zug schema
 */
@Entity(tableName = "measures")
data class MeasuresEntity(
    @PrimaryKey
    @ColumnInfo(name = "id_massnahme_zug")
    val idMassnahmeZug: Int,
    
    @ColumnInfo(name = "massnahme_text_de")
    val massnahmeTextDe: String,
    
    @ColumnInfo(name = "massnahme_kurz_de")
    val massnahmeKurzDe: String,
    
    @ColumnInfo(name = "massnahme_text_fr")
    val massnahmeTextFr: String,
    
    @ColumnInfo(name = "massnahme_kurz_fr")
    val massnahmeKurzFr: String,
    
    @ColumnInfo(name = "massnahme_text_it")
    val massnahmeTextIt: String,
    
    @ColumnInfo(name = "massnahme_kurz_it")
    val massnahmeKurzIt: String,
    
    @ColumnInfo(name = "massnahme_text_en")
    val massnahmeTextEn: String,
    
    @ColumnInfo(name = "massnahme_kurz_en")
    val massnahmeKurzEn: String
)
