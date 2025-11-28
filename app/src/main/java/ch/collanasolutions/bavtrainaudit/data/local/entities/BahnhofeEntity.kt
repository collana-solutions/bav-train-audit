package ch.collanasolutions.bavtrainaudit.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity for Bahnhofe (Train Stations)
 * Based on TBL_Bahnhoefe CSV structure
 */
@Entity(
    tableName = "bahnhofe",
    indices = [
        Index(value = ["bhf_code"], unique = true),
        Index(value = ["bhf_landcode"]),
        Index(value = ["bhf_bahnhofname"])
    ]
)
data class BahnhofeEntity(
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
