// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity for Auditor (Auditors)
 * Based on TBL_Auditor CSV structure
 */
@Entity(
    tableName = "auditor",
    indices = [
        Index(value = ["abkurzung_auditor"], unique = true),
        Index(value = ["name_auditor"])
    ]
)
data class AuditorEntity(
    @PrimaryKey
    @ColumnInfo(name = "id_auditor")
    val idAuditor: Int,
    
    @ColumnInfo(name = "abkurzung_auditor")
    val abkurzungAuditor: String,
    
    @ColumnInfo(name = "name_auditor")
    val nameAuditor: String,
    
    @ColumnInfo(name = "vorname_auditor")
    val vornameAuditor: String,
    
    @ColumnInfo(name = "mobiltelefon_auditor")
    val mobiltelefonAuditor: String?,
    
    @ColumnInfo(name = "e_mail_auditor")
    val eMailAuditor: String
)
