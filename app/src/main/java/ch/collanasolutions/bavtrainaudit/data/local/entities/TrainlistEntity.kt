// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity for Trainlist (Train List)
 * Based on trainlist CSV structure
 */
@Entity(
    tableName = "trainlist",
    indices = [
        Index(value = ["train_id"]),
        Index(value = ["trassen_id"]),
        Index(value = ["wg_nr"]),
        Index(value = ["betriebstag"])
    ]
)
data class TrainlistEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Int = 0,
    
    @ColumnInfo(name = "train_id")
    val trainId: String,
    
    @ColumnInfo(name = "trassen_id")
    val trassenId: String,
    
    @ColumnInfo(name = "betriebstag")
    val betriebstag: String,
    
    @ColumnInfo(name = "von")
    val von: String,
    
    @ColumnInfo(name = "vt_von")
    val vtVon: String,
    
    @ColumnInfo(name = "bis")
    val bis: String,
    
    @ColumnInfo(name = "vt_bis")
    val vtBis: String,
    
    @ColumnInfo(name = "r")
    val r: String?,
    
    @ColumnInfo(name = "wg_nr")
    val wgNr: String,
    
    @ColumnInfo(name = "e_bhf")
    val eBhf: String?,
    
    @ColumnInfo(name = "es")
    val es: String?,
    
    @ColumnInfo(name = "a")
    val a: String?,
    
    @ColumnInfo(name = "tara")
    val tara: String?,
    
    @ColumnInfo(name = "netto")
    val netto: String?,
    
    @ColumnInfo(name = "brutto")
    val brutto: String?,
    
    @ColumnInfo(name = "lup")
    val lup: String?,
    
    @ColumnInfo(name = "b")
    val b: String?,
    
    @ColumnInfo(name = "brs")
    val brs: String?,
    
    @ColumnInfo(name = "p")
    val p: String?,
    
    @ColumnInfo(name = "g")
    val g: String?,
    
    @ColumnInfo(name = "r2")
    val r2: String?,
    
    @ColumnInfo(name = "vmax")
    val vmax: String?,
    
    @ColumnInfo(name = "hb")
    val hb: String?,
    
    @ColumnInfo(name = "fhk")
    val fhk: String?,
    
    @ColumnInfo(name = "as_field")
    val asField: String?,
    
    @ColumnInfo(name = "uno_gs")
    val unoGs: String?,
    
    @ColumnInfo(name = "bef_b")
    val befB: String?,
    
    @ColumnInfo(name = "gm")
    val gm: String?,
    
    @ColumnInfo(name = "art")
    val art: String?,
    
    @ColumnInfo(name = "muster_t")
    val musterT: String?,
    
    @ColumnInfo(name = "import_date")
    val importDate: String? = null
)
