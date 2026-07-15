// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.screens.overview.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.ui.state.data.TrainSortState
import ch.collanasolutions.bavtrainaudit.ui.state.enums.TrainSortFieldType

@Composable
fun TrainTableHeader(
    sortState: TrainSortState?,
    onSort: (TrainSortFieldType) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(0.6f), contentAlignment = Alignment.Center) {
            SortableHeaderCell(
                text = stringResource(R.string.train_table_header_train_number),
                field = TrainSortFieldType.TRAIN_NUMBER,
                sortState = sortState,
                onSort = onSort
            )
        }
        Box(modifier = Modifier.weight(1.2f), contentAlignment = Alignment.Center) {
            SortableHeaderCell(
                text = stringResource(R.string.train_table_header_train_id),
                field = TrainSortFieldType.TRAIN_ID,
                sortState = sortState,
                onSort = onSort
            )
        }
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            SortableHeaderCell(
                text = stringResource(R.string.train_table_header_from_station),
                field = TrainSortFieldType.FROM_STATION,
                sortState = sortState,
                onSort = onSort
            )
        }
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            SortableHeaderCell(
                text = stringResource(R.string.train_table_header_to_station),
                field = TrainSortFieldType.TO_STATION,
                sortState = sortState,
                onSort = onSort
            )
        }
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            SortableHeaderCell(
                text = stringResource(R.string.train_table_header_import_date),
                field = TrainSortFieldType.IMPORT_DATE,
                sortState = sortState,
                onSort = onSort
            )
        }
        // Placeholder for status column (weight 1f)
        Spacer(modifier = Modifier.weight(1f))
        // Placeholder for Open button (approx width to match CustomButton)
        Spacer(modifier = Modifier.width(80.dp))
        // Placeholder for Email indicator (width 52.dp)
        Spacer(modifier = Modifier.width(52.dp))
        // Placeholder for Delete button (size 32.dp)
        Spacer(modifier = Modifier.size(32.dp))
    }
}
