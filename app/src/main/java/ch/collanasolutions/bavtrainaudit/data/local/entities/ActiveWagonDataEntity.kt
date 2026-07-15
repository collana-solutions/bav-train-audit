// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity for wagon data in active train audits
 * Each wagon belongs to a train audit (parent: ActiveTrainAuditEntity)
 */
@Entity(
    tableName = "active_wagon_data",
    foreignKeys = [
        ForeignKey(
            entity = ActiveTrainAuditEntity::class,
            parentColumns = ["id"],
            childColumns = ["train_audit_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["train_audit_id"]),
        Index(value = ["wagon_nr"])
    ]
)
data class ActiveWagonDataEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "train_audit_id")
    val trainAuditId: Long,

    @ColumnInfo(name = "wagon_nr")
    val wagonNr: String,

    @ColumnInfo(name = "r")
    val r: String = "",

    @ColumnInfo(name = "tara")
    val tara: String,

    @ColumnInfo(name = "weight_net")
    val weightNet: String,

    @ColumnInfo(name = "weight_brute")
    val weightBrute: String,

    @ColumnInfo(name = "uno_gs")
    val unoGs: String,

    @ColumnInfo(name = "vkm")
    val vkm: String = "",

    @ColumnInfo(name = "status_color")
    val statusColor: String // WagonStatusColorType.name (GREEN, YELLOW, NONE)

)
