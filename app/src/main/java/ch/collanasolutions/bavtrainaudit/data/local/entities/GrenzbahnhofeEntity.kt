package ch.collanasolutions.bavtrainaudit.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity representing Grenzbahnhofe (border stations) data
 */
@Entity(
    tableName = "grenzbahnhofe",
    indices = [
        Index(value = ["gbf_name"], unique = true)
    ]
)
data class GrenzbahnhofeEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Int = 0,
    
    @ColumnInfo(name = "gbf_name")
    val gbfName: String,
    
    @ColumnInfo(name = "gbf_leitweg")
    val gbfLeitweg: String
)
