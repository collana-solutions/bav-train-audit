package ch.collanasolutions.bavtrainaudit.ui.screens.overview

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ch.collanasolutions.bavtrainaudit.R
import java.text.SimpleDateFormat
import java.util.*

/**
 * Data class representing a train item
 */
data class TrainItem(
    val trainNumber: String,
    val trainId: String,
    val fromStation: String,
    val toStation: String,
    val importDate: Date,
    val status: TrainStatus,
    val hasAlert: Boolean = false,
    val emailSent: Boolean = false
)

enum class TrainStatus {
    IN_PROGRESS,    // In arbeit (Yellow)
    COMPLETED,      // Abgeschlossen (Green)
    SENT,            // Versendet (Light Blue)
    NOT_OPEN            // Not yet OPEN (no color)
}

enum class SortField {
    TRAIN_NUMBER,
    TRAIN_ID,
    FROM_STATION,
    TO_STATION,
    IMPORT_DATE
}

data class SortState(
    val field: SortField,
    val ascending: Boolean = true
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainsOverview(
    onNavigateBack: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var sortState by remember { mutableStateOf<SortState?>(null) }
    
    // Sample data
    val sampleTrains = remember {
        listOf(
            TrainItem(
                trainNumber = "43099",
                trainId = "43099_041120250917",
                fromStation = "Kaan-Marienborn",
                toStation = "Zabcice",
                importDate = Date(1729407060000), // 20.10.2025 09:11
                status = TrainStatus.IN_PROGRESS,
                hasAlert = false,
                emailSent = true
            ),
            TrainItem(
                trainNumber = "43098",
                trainId = "43098_041120250917",
                fromStation = "Milano",
                toStation = "Zürich HB",
                importDate = Date(1729407060000),
                status = TrainStatus.IN_PROGRESS,
                hasAlert = false,
                emailSent = false
            ),
            TrainItem(
                trainNumber = "41022",
                trainId = "41022_041120250917",
                fromStation = "Basel SBB",
                toStation = "Rotterdam",
                importDate = Date(1729407060000),
                status = TrainStatus.COMPLETED,
                hasAlert = false,
                emailSent = false
            ),
            TrainItem(
                trainNumber = "41020",
                trainId = "41020_041120250917",
                fromStation = "Basel SBB",
                toStation = "München",
                importDate = Date(1729320600000), // 19.10.2025 09:50
                status = TrainStatus.SENT,
                hasAlert = false,
                emailSent = true
            ),
            TrainItem(
                trainNumber = "41323",
                trainId = "41020_041120250917",
                fromStation = "Bern SBB",
                toStation = "Prague",
                importDate = Date(1729320600000), // 19.10.2025 09:50
                status = TrainStatus.NOT_OPEN,
                hasAlert = false,
                emailSent = false
            ),
            TrainItem(
                trainNumber = "41042",
                trainId = "41020_041120250917",
                fromStation = "Alicante SBB",
                toStation = "Granada",
                importDate = Date(1729320600000), // 19.10.2025 09:50
                status = TrainStatus.NOT_OPEN,
                hasAlert = false,
                emailSent = false
            )


        )
    }
    
    // Filter and sort trains
    val filteredTrains = remember(searchQuery, sortState, sampleTrains) {
        var trains = sampleTrains.filter {
            searchQuery.isEmpty() || 
            it.trainNumber.contains(searchQuery, ignoreCase = true) //||
            //it.trainId.contains(searchQuery, ignoreCase = true) ||
            //it.fromStation.contains(searchQuery, ignoreCase = true) ||
            //it.toStation.contains(searchQuery, ignoreCase = true)
        }
        
        sortState?.let { sort ->
            trains = when (sort.field) {
                SortField.TRAIN_NUMBER -> trains.sortedBy { it.trainNumber }
                SortField.TRAIN_ID -> trains.sortedBy { it.trainId }
                SortField.FROM_STATION -> trains.sortedBy { it.fromStation }
                SortField.TO_STATION -> trains.sortedBy { it.toStation }
                SortField.IMPORT_DATE -> trains.sortedBy { it.importDate }
            }
            if (!sort.ascending) trains = trains.reversed()
        }
        trains
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        // Search field
        TrainSearchField(
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it }
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Table header
        TrainTableHeader(
            sortState = sortState,
            onSort = { field ->
                sortState = if (sortState?.field == field) {
                    sortState?.copy(ascending = !sortState!!.ascending)
                } else {
                    SortState(field, true)
                }
            }
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Train list
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(filteredTrains) { index, train ->
                TrainCard(
                    train = train,
                    onOpen = {
                        // Navigate to train detail
                    },
                    onDelete = {
                        // Delete train
                    },
                    isEvenRow = index % 2 == 0
                )
            }
        }
    }
}

@Composable
fun TrainSearchField(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        modifier = modifier
            .width(320.dp)
            .height(56.dp),
        placeholder = { Text("Zugnr.") },
        trailingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search"
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(4.dp)
    )
}

@Composable
fun TrainTableHeader(
    sortState: SortState?,
    onSort: (SortField) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SortableHeaderCell(
            text = "Zugnr.",
            field = SortField.TRAIN_NUMBER,
            sortState = sortState,
            onSort = onSort,
            modifier = Modifier.weight(0.6f)
        )
        SortableHeaderCell(
            text = "ID",
            field = SortField.TRAIN_ID,
            sortState = sortState,
            onSort = onSort,
            modifier = Modifier.weight(1.2f)
        )
        SortableHeaderCell(
            text = "Von",
            field = SortField.FROM_STATION,
            sortState = sortState,
            onSort = onSort,
            modifier = Modifier.weight(1f)
        )
        SortableHeaderCell(
            text = "Bis",
            field = SortField.TO_STATION,
            sortState = sortState,
            onSort = onSort,
            modifier = Modifier.weight(1f)
        )
        SortableHeaderCell(
            text = "Importdatum",
            field = SortField.IMPORT_DATE,
            sortState = sortState,
            onSort = onSort,
            modifier = Modifier.weight(1f)
        )
        // Placeholder for status, button and actions columns
        Spacer(modifier = Modifier.weight(1.8f))
    }
}

@Composable
fun SortableHeaderCell(
    text: String,
    field: SortField,
    sortState: SortState?,
    onSort: (SortField) -> Unit,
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

@Composable
fun TrainCard(
    train: TrainItem,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    isEvenRow: Boolean = false,
    modifier: Modifier = Modifier
) {
    val dateFormat = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.GERMAN) }
    
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = if (isEvenRow) Color(0xFFF5F5F5) else Color.White,
        shape = RoundedCornerShape(4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Train number with alert indicator
            Box(
                modifier = Modifier.weight(0.6f)
            ) {
                Text(
                    text = train.trainNumber,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp
                )
                if (train.hasAlert) {
                    Surface(
                        modifier = Modifier
                            .size(20.dp)
                            .offset(x = (-8).dp, y = (-8).dp),
                        color = Color(0xFFDC143C),
                        shape = RoundedCornerShape(50)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "!",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            
            // Train ID
            Text(
                text = train.trainId,
                fontSize = 14.sp,
                modifier = Modifier.weight(1.2f)
            )
            
            // From station
            Text(
                text = train.fromStation,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
            
            // To station
            Text(
                text = train.toStation,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
            
            // Import date
            Text(
                text = dateFormat.format(train.importDate),
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
            
            // Status badge wrapped in Box to keep it left-aligned
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                Surface(
                    color = when (train.status) {
                        TrainStatus.IN_PROGRESS -> Color(0xFFe7e272)
                        TrainStatus.COMPLETED -> Color(0xFF97d7a0)
                        TrainStatus.SENT -> Color(0xFFb9e6dd)
                        TrainStatus.NOT_OPEN -> Color.Transparent
                    },
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = when (train.status) {
                            TrainStatus.IN_PROGRESS -> "In arbeit"
                            TrainStatus.COMPLETED -> "Abgeschlossen"
                            TrainStatus.SENT -> "Versendet"
                            TrainStatus.NOT_OPEN -> ""
                        },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        fontSize = 13.sp
                    )
                }
            }
            
            // Open button
            OutlinedButton(
                onClick = onOpen,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xFFDC0018)
                ),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    width = 1.dp,
                    brush = androidx.compose.ui.graphics.SolidColor(Color(0xFFDC0018))
                ),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text("Öffnen", fontSize = 13.sp)
            }
            
            // Email indicator
            Box(
                modifier = Modifier.width(32.dp),
                contentAlignment = Alignment.Center
            ) {
                if (train.emailSent) {
                    Icon(
                        painter = painterResource(id = R.drawable.material_symbols_light_mail_outline),
                        contentDescription = "Email sent",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            
            // Delete button
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.material_symbols_light_delete_outline_rounded),
                    contentDescription = "Delete",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
