// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.state.data

/**
 * Error code with RID-style code, type and description.
 */
data class WagonErrorCodeState(
    val code: String,
    val chapter: String,//DE Kapitel
    val department: String,//DE Abteilung
    val subrgoup: String = "",//DE Untergruppe
    val deficit: String = "",//DE Mangel
    val measure: String = "",//DE Massnahme_NSA
    val klasse: String = "",//DE Klasse
    val kriterien: String = "",//DE L1_Kriterien_DE
    val abhlifel: String = "",//DE L1_Abhlifel_DE
) {
    val completeName: String
        //get() = "$code - $chapter - $department - $subrgoup - $deficit"
        get() = "$code - $department - $subrgoup - $deficit - $measure"
}