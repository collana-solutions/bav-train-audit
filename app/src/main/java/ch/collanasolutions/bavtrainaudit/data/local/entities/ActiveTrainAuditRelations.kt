// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.local.entities

import androidx.room.Embedded
import androidx.room.Relation

/**
 * Relationship data class for loading a wagon with all its errors
 */
data class ActiveWagonWithErrors(
    @Embedded
    val wagon: ActiveWagonDataEntity,
    
    @Relation(
        parentColumn = "id",
        entityColumn = "wagon_id"
    )
    val errors: List<ActiveWagonErrorEntity>
)

/**
 * Relationship data class for loading a complete train audit with all wagons and errors
 * This represents the full nested structure needed to reconstruct TrainInfoState
 */
data class ActiveTrainAuditWithWagons(
    @Embedded
    val trainAudit: ActiveTrainAuditEntity,
    
    @Relation(
        entity = ActiveWagonDataEntity::class,
        parentColumn = "id",
        entityColumn = "train_audit_id"
    )
    val wagons: List<ActiveWagonWithErrors>
)
