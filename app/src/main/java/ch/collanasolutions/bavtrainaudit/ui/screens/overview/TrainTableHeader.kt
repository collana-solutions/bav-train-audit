package ch.collanasolutions.bavtrainaudit.ui.screens.overview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ch.collanasolutions.bavtrainaudit.ui.screens.state.TrainSortState
import ch.collanasolutions.bavtrainaudit.ui.screens.state.TrainSortFieldType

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
            text = "Zugnr.",
            field = TrainSortFieldType.TRAIN_NUMBER,
            sortState = sortState,
            onSort = onSort,
            modifier = Modifier.weight(0.6f)
        )
        SortableHeaderCell(
            text = "ID",
            field = TrainSortFieldType.TRAIN_ID,
            sortState = sortState,
            onSort = onSort,
            modifier = Modifier.weight(1.2f)
        )
        SortableHeaderCell(
            text = "Von",
            field = TrainSortFieldType.FROM_STATION,
            sortState = sortState,
            onSort = onSort,
            modifier = Modifier.weight(1f)
        )
        SortableHeaderCell(
            text = "Bis",
            field = TrainSortFieldType.TO_STATION,
            sortState = sortState,
            onSort = onSort,
            modifier = Modifier.weight(1f)
        )
        SortableHeaderCell(
            text = "Importdatum",
            field = TrainSortFieldType.IMPORT_DATE,
            sortState = sortState,
            onSort = onSort,
            modifier = Modifier.weight(1f)
        )
        // Placeholder for status, button and actions columns
        Spacer(modifier = Modifier.weight(1.8f))
    }
}