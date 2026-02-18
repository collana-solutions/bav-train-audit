package ch.collanasolutions.bavtrainaudit.ui.screens.overview.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SortableHeaderCell(
            text = stringResource(R.string.train_table_header_train_number),
            field = TrainSortFieldType.TRAIN_NUMBER,
            sortState = sortState,
            onSort = onSort,
            modifier = Modifier.weight(0.6f)
        )
        SortableHeaderCell(
            text = stringResource(R.string.train_table_header_train_id),
            field = TrainSortFieldType.TRAIN_ID,
            sortState = sortState,
            onSort = onSort,
            modifier = Modifier.weight(1.2f)
        )
        SortableHeaderCell(
            text = stringResource(R.string.train_table_header_from_station),
            field = TrainSortFieldType.FROM_STATION,
            sortState = sortState,
            onSort = onSort,
            modifier = Modifier.weight(1f)
        )
        SortableHeaderCell(
            text = stringResource(R.string.train_table_header_to_station),
            field = TrainSortFieldType.TO_STATION,
            sortState = sortState,
            onSort = onSort,
            modifier = Modifier.weight(0.6f)
        )
        SortableHeaderCell(
            text = stringResource(R.string.train_table_header_import_date),
            field = TrainSortFieldType.IMPORT_DATE,
            sortState = sortState,
            onSort = onSort,
            modifier = Modifier.weight(1f)
        )
        // Placeholder for status, button and actions columns
        Spacer(modifier = Modifier.weight(1.8f))
    }
}