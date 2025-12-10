package ch.collanasolutions.bavtrainaudit.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity representing Measures (Massnahmen) - corrective actions/measures data
 */
@Entity(
    tableName = "measures",
    indices = [
        Index(value = ["fk_nsa_massnahme_bst"], unique = true)
    ]
)
data class MeasuresEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: Int,
    
    @ColumnInfo(name = "fk_nsa_massnahme_bst")
    val fkNsaMassnahmeBst: String,
    
    @ColumnInfo(name = "fk_nsa_massnahme_de")
    val fkNsaMassnahmeDe: String,
    
    @ColumnInfo(name = "fk_nsa_massnahme_fr")
    val fkNsaMassnahmeFr: String,
    
    @ColumnInfo(name = "fk_nsa_massnahme_it")
    val fkNsaMassnahmeIt: String,
    
    @ColumnInfo(name = "fk_nsa_massnahme_en")
    val fkNsaMassnahmeEn: String
)
