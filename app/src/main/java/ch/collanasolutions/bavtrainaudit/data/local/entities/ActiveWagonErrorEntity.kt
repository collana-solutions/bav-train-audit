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
 * Room entity for wagon errors in active train audits
 * Each error belongs to a wagon (parent: ActiveWagonDataEntity)
 */
@Entity(
    tableName = "active_wagon_error",
    foreignKeys = [
        ForeignKey(
            entity = ActiveWagonDataEntity::class,
            parentColumns = ["id"],
            childColumns = ["wagon_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["wagon_id"]),
        Index(value = ["created_at"])
    ]
)
data class ActiveWagonErrorEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,
    
    @ColumnInfo(name = "wagon_id")
    val wagonId: Long,
    
    @ColumnInfo(name = "car_owner")
    val carOwner: String,
    
    @ColumnInfo(name = "wagon_un")
    val wagonUn: String,
    
    // Error code details (flattened from WagonErrorCodeState)
    @ColumnInfo(name = "error_code")
    val errorCode: String,
    
    @ColumnInfo(name = "error_chapter")
    val errorChapter: String,
    
    @ColumnInfo(name = "error_department")
    val errorDepartment: String,
    
    @ColumnInfo(name = "error_subgroup")
    val errorSubgroup: String,

    @ColumnInfo(name = "error_deficit")
    val errorDeficit: String,

    @ColumnInfo(name = "error_measure")
    val errorMeasure: String,

    @ColumnInfo(name = "error_klasse")
    val errorKlasse: String = "",

    @ColumnInfo(name = "error_kriterien")
    val errorKriterien: String = "",

    @ColumnInfo(name = "error_abhlifel")
    val errorAbhlifel: String = "",

    @ColumnInfo(name = "comments")
    val comments: String,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
