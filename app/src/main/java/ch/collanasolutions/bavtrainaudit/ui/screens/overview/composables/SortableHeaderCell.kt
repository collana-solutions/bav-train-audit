package ch.collanasolutions.bavtrainaudit.ui.screens.overview.composables

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ch.collanasolutions.bavtrainaudit.ui.state.data.TrainSortState
import ch.collanasolutions.bavtrainaudit.ui.state.enums.TrainSortFieldType

@Composable
fun SortableHeaderCell(
    text: String,
    field: TrainSortFieldType,
    sortState: TrainSortState?,
    onSort: (TrainSortFieldType) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.clickable { onSort(field) },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
        Icon(
            imageVector = if (sortState?.field == field && !sortState.ascending)
                Icons.Default.KeyboardArrowUp
            else
                Icons.Default.KeyboardArrowDown,
            contentDescription = "Sort",
            modifier = Modifier.size(20.dp),
            tint = if (sortState?.field == field)
                MaterialTheme.colorScheme.primary
            else
                Color.Gray
        )
    }
}
