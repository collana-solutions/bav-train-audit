// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity representing EVU (Eisenbahnverkehrsunternehmen - Railway Operating Company) data
 */
@Entity(
    tableName = "evu",
    indices = [
        Index(value = ["abkurzung_unternehmen"], unique = true),
        Index(value = ["name_unternehmen"])
    ]
)
data class EvuEntity(
    @PrimaryKey
    @ColumnInfo(name = "id_unternehmen")
    val idUnternehmen: Int,
    
    @ColumnInfo(name = "name_unternehmen")
    val nameUnternehmen: String,
    
    @ColumnInfo(name = "abkurzung_unternehmen")
    val abkurzungUnternehmen: String,
    
    @ColumnInfo(name = "hotline_unternehmen")
    val hotlineUnternehmen: String?,
    
    @ColumnInfo(name = "e_mail_unternehmen")
    val eMailUnternehmen: String?,
    
    @ColumnInfo(name = "adresse_strasse_unternehmen")
    val adresseStrasseUnternehmen: String?,
    
    @ColumnInfo(name = "plz_unternehmen")
    val plzUnternehmen: String?,
    
    @ColumnInfo(name = "ort_unternehmen")
    val ortUnternehmen: String?,
    
    @ColumnInfo(name = "ansprechpartner_unternehmen")
    val ansprechpartnerUnternehmen: String?,
    
    @ColumnInfo(name = "e_mail_ansprech_unternehmen")
    val eMailAnsprechUnternehmen: String?,
    
    @ColumnInfo(name = "telefon_ansprechpartner")
    val telefonAnsprechpartner: String?,
    
    @ColumnInfo(name = "ap_bav_p21_unternehmen")
    val apBavP21Unternehmen: String?,
    
    @ColumnInfo(name = "bemerkungen")
    val bemerkungen: String?,
    
    @ColumnInfo(name = "ap_su")
    val apSu: String?,
    
    @ColumnInfo(name = "e_mail_planung")
    val eMailPlanung: String?
)
