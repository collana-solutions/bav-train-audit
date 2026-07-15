// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity for Error Catalogue (Fehlerkatalog)
 * Based on BAV Fehlerkatalog Güterzüge CSV structure
 */
@Entity(
    tableName = "error_catalogue",
    indices = [
        Index(value = ["code"], unique = true),
        Index(value = ["klasse"]),
        Index(value = ["kapitel_id"]),
        Index(value = ["abteilung_id"]),
        Index(value = ["l1_massnahme_art"])
    ]
)
data class ErrorCatalogueEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: Int,
    
    @ColumnInfo(name = "code1")
    val code1: Int,
    
    @ColumnInfo(name = "code2")
    val code2: Int,
    
    @ColumnInfo(name = "code3")
    val code3: Int,
    
    @ColumnInfo(name = "code4")
    val code4: Int,
    
    @ColumnInfo(name = "code")
    val code: String, // e.g., "1.1.1.0"
    
    // Title fields (multilingual)
    @ColumnInfo(name = "titel_id")
    val titelId: Int,
    
    @ColumnInfo(name = "titel_de")
    val titelDe: String,
    
    @ColumnInfo(name = "titel_fr")
    val titelFr: String,
    
    @ColumnInfo(name = "titel_it")
    val titelIt: String,
    
    @ColumnInfo(name = "titel_en")
    val titelEn: String,
    
    // Chapter fields (multilingual)
    @ColumnInfo(name = "kapitel_id")
    val kapitelId: Int,
    
    @ColumnInfo(name = "kapitel_de")
    val kapitelDe: String,
    
    @ColumnInfo(name = "kapitel_fr")
    val kapitelFr: String,
    
    @ColumnInfo(name = "kapitel_it")
    val kapitelIt: String,
    
    @ColumnInfo(name = "kapitel_en")
    val kapitelEn: String,
    
    // Department fields (multilingual)
    @ColumnInfo(name = "abteilung_id")
    val abteilungId: Int,
    
    @ColumnInfo(name = "abteilung_de")
    val abteilungDe: String,
    
    @ColumnInfo(name = "abteilung_it")
    val abteilungIt: String,
    
    @ColumnInfo(name = "abteilung_fr")
    val abteilungFr: String,
    
    @ColumnInfo(name = "abteilung_en")
    val abteilungEn: String,
    
    // Subgroup fields (multilingual)
    @ColumnInfo(name = "untergruppe_id")
    val untergruppeId: Int,
    
    @ColumnInfo(name = "untergruppe_de")
    val untergruppeDe: String,
    
    @ColumnInfo(name = "untergruppe_it")
    val untergruppeIt: String,
    
    @ColumnInfo(name = "untergruppe_fr")
    val untergruppeFr: String,
    
    @ColumnInfo(name = "untergruppe_en")
    val untergruppeEn: String,
    
    // Class and validity
    @ColumnInfo(name = "klasse")
    val klasse: Int,
    
    @ColumnInfo(name = "datum_gueltigkeit")
    val datumGueltigkeit: String, // Date as string, format: "d.M.yyyy HH:mm:ss"
    
    // Source fields (multilingual)
    @ColumnInfo(name = "quelle_id")
    val quelleId: Int,
    
    @ColumnInfo(name = "quelle_de")
    val quelleDe: String,
    
    @ColumnInfo(name = "quelle_fr")
    val quelleFr: String,
    
    @ColumnInfo(name = "quelle_it")
    val quelleIt: String,
    
    @ColumnInfo(name = "quelle_en")
    val quelleEn: String,
    
    // L1 Control fields
    @ColumnInfo(name = "l1_kontrolle_id")
    val l1KontrolleId: Int,
    
    @ColumnInfo(name = "l1_kontrolle_typ")
    val l1KontrolleTyp: String,
    
    @ColumnInfo(name = "l1_kontrolle_de")
    val l1KontrolleDe: String,
    
    @ColumnInfo(name = "l1_kontrolle_fr")
    val l1KontrolleFr: String,
    
    @ColumnInfo(name = "l1_kontrolle_it")
    val l1KontrolleIt: String,
    
    @ColumnInfo(name = "l1_kontrolle_en")
    val l1KontrolleEn: String,
    
    // L1 Measure fields
    @ColumnInfo(name = "l1_massnahme_id")
    val l1MassnahmeId: Int,
    
    @ColumnInfo(name = "l1_massnahme_art")
    val l1MassnahmeArt: String,
    
    @ColumnInfo(name = "l1_massnahme_de")
    val l1MassnahmeDe: String,
    
    @ColumnInfo(name = "l1_massnahme_it")
    val l1MassnahmeIt: String,
    
    @ColumnInfo(name = "l1_massnahme_fr")
    val l1MassnahmeFr: String,
    
    @ColumnInfo(name = "l1_massnahme_en")
    val l1MassnahmeEn: String,
    
    // L1 Remedy fields
    @ColumnInfo(name = "l1_abhlife_id")
    val l1AbhlifeId: Int,
    
    @ColumnInfo(name = "l1_abhlife_de")
    val l1AbhlifeDe: String,
    
    @ColumnInfo(name = "l1_abhlife_fr")
    val l1AbhlifeFr: String,
    
    @ColumnInfo(name = "l1_abhlife_it")
    val l1AbhlifeIt: String,
    
    @ColumnInfo(name = "l1_abhlife_en")
    val l1AbhlifeEn: String,
    
    // L2 Provision IS fields
    @ColumnInfo(name = "l2_prov_is_id")
    val l2ProvIsId: Int?,
    
    @ColumnInfo(name = "l2_prov_is_de")
    val l2ProvIsDe: String?,
    
    @ColumnInfo(name = "l2_prov_is_fr")
    val l2ProvIsFr: String?,
    
    @ColumnInfo(name = "l2_prov_is_it")
    val l2ProvIsIt: String?,
    
    @ColumnInfo(name = "l2_prov_is_en")
    val l2ProvIsEn: String?,
    
    // NSA Control fields
    @ColumnInfo(name = "kontrolle_nsa_id")
    val kontrolleNsaId: Int,
    
    @ColumnInfo(name = "kontrolle_nsa_art")
    val kontrolleNsaArt: String,
    
    @ColumnInfo(name = "kontrolle_nsa_de")
    val kontrolleNsaDe: String,
    
    @ColumnInfo(name = "kontrolle_nsa_fr")
    val kontrolleNsaFr: String,
    
    @ColumnInfo(name = "kontrolle_nsa_it")
    val kontrolleNsaIt: String,
    
    @ColumnInfo(name = "kontrolle_nsa_en")
    val kontrolleNsaEn: String,
    
    // NSA Measure fields
    @ColumnInfo(name = "massnahme_nsa_id")
    val massnahmeNsaId: Int,
    
    @ColumnInfo(name = "massnahme_nsa_bst")
    val massnahmeNsaBst: String,
    
    @ColumnInfo(name = "massnahme_nsa_de")
    val massnahmeNsaDe: String,
    
    @ColumnInfo(name = "massnahme_nsa_fr")
    val massnahmeNsaFr: String,
    
    @ColumnInfo(name = "massnahme_nsa_it")
    val massnahmeNsaIt: String,
    
    @ColumnInfo(name = "massnahme_nsa_en")
    val massnahmeNsaEn: String,
    
    // L1 Defect description fields (German)
    @ColumnInfo(name = "l1_mangel_de")
    val l1MangelDe: String,
    
    @ColumnInfo(name = "l1_kriterien_de")
    val l1KriterienDe: String,
    
    @ColumnInfo(name = "l1_hinweise_de")
    val l1HinweiseDe: String?,
    
    // L1 Defect description fields (Italian)
    @ColumnInfo(name = "l1_mangel_it")
    val l1MangelIt: String,
    
    @ColumnInfo(name = "l1_kriterien_it")
    val l1KriterienIt: String,
    
    @ColumnInfo(name = "l1_hinweise_it")
    val l1HinweiseIt: String?,
    
    // L1 Defect description fields (French)
    @ColumnInfo(name = "l1_mangel_fr")
    val l1MangelFr: String,
    
    @ColumnInfo(name = "l1_kriterien_fr")
    val l1KriterienFr: String,
    
    @ColumnInfo(name = "l1_hinweise_fr")
    val l1HinweiseFr: String?,
    
    // L1 Defect description fields (English)
    @ColumnInfo(name = "l1_mangel_en")
    val l1MangelEn: String,
    
    @ColumnInfo(name = "l1_kriterien_en")
    val l1KriterienEn: String,
    
    @ColumnInfo(name = "l1_hinweise_en")
    val l1HinweiseEn: String?,
    
    // L2 Control period and descriptions (German)
    @ColumnInfo(name = "l2_periode_kontrolle")
    val l2PeriodeKontrolle: Int?,
    
    @ColumnInfo(name = "l2_art_kontrolle_de")
    val l2ArtKontrolleDe: String?,
    
    @ColumnInfo(name = "l2_kriterien_de")
    val l2KriterienDe: String?,
    
    @ColumnInfo(name = "l2_massnahmen_de")
    val l2MassnahmenDe: String?,
    
    // L2 Control descriptions (Italian)
    @ColumnInfo(name = "l2_art_kontrolle_it")
    val l2ArtKontrolleIt: String?,
    
    @ColumnInfo(name = "l2_kriterien_it")
    val l2KriterienIt: String?,
    
    @ColumnInfo(name = "l2_massnahmen_it")
    val l2MassnahmenIt: String?,
    
    // L2 Control descriptions (French)
    @ColumnInfo(name = "l2_art_kontrolle_fr")
    val l2ArtKontrolleFr: String?,
    
    @ColumnInfo(name = "l2_kriterien_fr")
    val l2KriterienFr: String?,
    
    @ColumnInfo(name = "l2_massnahmen_fr")
    val l2MassnahmenFr: String?,
    
    // L2 Control descriptions (English)
    @ColumnInfo(name = "l2_art_kontrolle_en")
    val l2ArtKontrolleEn: String?,
    
    @ColumnInfo(name = "l2_kriterien_en")
    val l2KriterienEn: String?,
    
    @ColumnInfo(name = "l2_massnahmen_en")
    val l2MassnahmenEn: String?,
    
    // L2 Maintenance period and descriptions
    @ColumnInfo(name = "l2_periode_instandhaltung")
    val l2PeriodeInstandhaltung: Int?,
    
    @ColumnInfo(name = "l2_massnahme_instandhaltung_de")
    val l2MassnahmeInstandhaltungDe: String?,
    
    @ColumnInfo(name = "l2_massnahme_instandhaltung_it")
    val l2MassnahmeInstandhaltungIt: String?,
    
    @ColumnInfo(name = "l2_massnahme_instandhaltung_fr")
    val l2MassnahmeInstandhaltungFr: String?,
    
    @ColumnInfo(name = "l2_massnahme_instandhaltung_en")
    val l2MassnahmeInstandhaltungEn: String?,
    
    // L3 Repair
    @ColumnInfo(name = "l3_instandsetzung")
    val l3Instandsetzung: Int?
)
