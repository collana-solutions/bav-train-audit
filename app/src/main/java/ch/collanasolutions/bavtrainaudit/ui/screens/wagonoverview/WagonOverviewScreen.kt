package ch.collanasolutions.bavtrainaudit.ui.screens.wagonoverview

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.ui.screens.wagon.WagonErrorCode

// TODO: ALREADY CREATED
data class TrainInfoData(
    val zugNummer: String,
    val zugKontrolldatum: String,
    val beginnKontrolle: String,
    val endeKontrolle: String,
    val id: String
)

// TODO DON'T USE VARIABLE NAMES IN GERMAN PLEASE!
data class WagonData(
    val wagonNr: String,
    val tara: String,
    val netto: String,
    val brutto: String,
    val unoGs: String,
    val anzahlErfassteFehler: Int,
    // TODO MUST BE WAGON ERROR ENTRY, with observations added in WaggonErrorScreen
    val errors: List<WagonErrorCode>,
    val statusColor: WagonStatusColor
)

// TODO: DELETED FOR REUSE

enum class WagonStatusColor {
    GREEN,
    YELLOW,
    NONE
}

enum class WagonFilterStatus {
    ALL,
    WITH_ERRORS,
    NO_ERRORS
}

@Composable
fun WagonOverviewScreen(
    modifier: Modifier = Modifier,
    onNavigate: (String) -> Unit = {},
) {
    // Sample data
    val trainInfo = remember {
        TrainInfoData(
            zugNummer = "43098",
            zugKontrolldatum = "03.03.2025",
            beginnKontrolle = "14:12",
            endeKontrolle = "15:00",
            id = "43099_041120250917"
        )
    }

    val wagons = remember {
        listOf(
            WagonData(
                wagonNr = "3385 4506 2014",
                tara = "22",
                netto = "59.52",
                brutto = "81.85",
                unoGs = "33/1170",
                anzahlErfassteFehler = 0,
                errors = emptyList(),
                statusColor = WagonStatusColor.GREEN
            ),
            WagonData(
                wagonNr = "3385 4506 2001",
                tara = "22",
                netto = "59.52",
                brutto = "81.85",
                unoGs = "33/1170",
                anzahlErfassteFehler = 2,
                errors = listOf(
                    WagonErrorCode(
                        code = "1.3.1.1",
                        type = "Radreifen / Teile des Vollrades:",
                        description = "Breite: > 139 mm, <140 mm\n*Vorhandensein einer Überwalzung",
                        severity = "M) Meldung an EVU /zu untersuchen"
                    ),
                    WagonErrorCode(
                        code = "1.3.1.2",
                        type = "Radreifen / Teile des Vollrades:",
                        description = "Breite: > 140 mm, <133 mm\n*Vorhandensein einer Überwalzung",
                        severity = "L) Beheben vor Weiterfahrt"
                    )
                ),
                statusColor = WagonStatusColor.YELLOW
            )
        )
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf(WagonFilterStatus.ALL) }
    var statusDropdownExpanded by remember { mutableStateOf(false) }

    val filteredWagons = wagons.filter { wagon ->
        val matchesSearch = wagon.wagonNr.contains(searchQuery, ignoreCase = true)
        val matchesStatus = when (selectedStatus) {
            WagonFilterStatus.ALL -> true
            WagonFilterStatus.WITH_ERRORS -> wagon.anzahlErfassteFehler > 0
            WagonFilterStatus.NO_ERRORS -> wagon.anzahlErfassteFehler == 0
        }
        matchesSearch && matchesStatus
    }

    val totalWagons = wagons.size
    val wagonsWithErrors = wagons.count { it.anzahlErfassteFehler > 0 }
    val totalErrors = wagons.sumOf { it.anzahlErfassteFehler }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Train Info Card
        TrainInfoCard(
            trainInfo = trainInfo,
            onEditClick = { /* Handle edit */ }
        )

        // Search and Filter Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Search Field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Wagennr.") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search"
                    )
                },
                modifier = Modifier.width(280.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Gray,
                    unfocusedBorderColor = Color.LightGray
                )
            )

            // Status Dropdown
            Box {
                OutlinedButton(
                    onClick = { statusDropdownExpanded = true },
                    modifier = Modifier.width(200.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White
                    ),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        width = 1.dp,
                        brush = SolidColor(Color.LightGray)
                    )
                ) {
                    Text(
                        text = "Status",
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Dropdown"
                    )
                }
                DropdownMenu(
                    expanded = statusDropdownExpanded,
                    onDismissRequest = { statusDropdownExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Alle") },
                        onClick = {
                            selectedStatus = WagonFilterStatus.ALL
                            statusDropdownExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Mit Fehler") },
                        onClick = {
                            selectedStatus = WagonFilterStatus.WITH_ERRORS
                            statusDropdownExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Ohne Fehler") },
                        onClick = {
                            selectedStatus = WagonFilterStatus.NO_ERRORS
                            statusDropdownExpanded = false
                        }
                    )
                }
            }

            // Stats
            Text(
                text = "Anzahl wagen mit Fehler  $wagonsWithErrors / $totalWagons",
                fontSize = 14.sp,
                color = Color.Black
            )

            Text(
                text = "Fehler Total  $totalErrors",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }

        // Wagon List
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(filteredWagons) { index, wagon ->
                WagonCard(
                    wagon = wagon,
                    onOkClick = { /* Handle OK */ },
                    onErrorClick = { /* Handle Error */ }
                )
            }
        }
    }
}

@Composable
fun TrainInfoCard(
    trainInfo: TrainInfoData,
    onEditClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color.LightGray)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Info Fields
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                InfoField("Zug_Nummer", trainInfo.zugNummer)
                InfoField("Zug_Kontrolldatum", trainInfo.zugKontrolldatum)
                InfoField("Beginn_Kontrolle", trainInfo.beginnKontrolle)
                InfoField("Ende_Kontrolle", trainInfo.endeKontrolle)
                InfoField("ID", trainInfo.id)
            }

            // Edit Icon
            IconButton(onClick = onEditClick) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit",
                    tint = Color.Black
                )
            }
        }
    }
}

@Composable
fun InfoField(label: String, value: String) {
    Column {
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.Gray
        )
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier.width(if (label == "ID") 200.dp else 140.dp),
            textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
            colors = OutlinedTextFieldDefaults.colors(
                disabledBorderColor = Color.LightGray,
                disabledTextColor = Color.Black
            ),
            enabled = false
        )
    }
}

@Composable
fun WagonCard(
    wagon: WagonData,
    onOkClick: () -> Unit,
    onErrorClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val rotationAngle by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "rotation"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color.LightGray)
    ) {
        Column {
            // Main wagon info row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { if (wagon.errors.isNotEmpty()) expanded = !expanded }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status Color Indicator
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(48.dp)
                        .background(
                            when (wagon.statusColor) {
                                WagonStatusColor.GREEN -> Color(0xFF4CAF50)
                                WagonStatusColor.YELLOW -> Color(0xFFFFEB3B)
                                WagonStatusColor.NONE -> Color.Transparent
                            }
                        )
                )

                Spacer(modifier = Modifier.width(16.dp))

                // Wagon Icon
                Icon(
                    painter = painterResource(id = R.drawable.material_symbols_light_logout_rounded), // Replace with appropriate wagon icon
                    contentDescription = "Wagon",
                    modifier = Modifier.size(32.dp),
                    tint = Color.Black
                )

                Spacer(modifier = Modifier.width(16.dp))

                // Wagon Number
                Text(
                    text = wagon.wagonNr,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(150.dp)
                )

                // Tara
                Text(
                    text = wagon.tara,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.width(60.dp)
                )

                // Netto
                Text(
                    text = wagon.netto,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.width(80.dp)
                )

                // Brutto
                Text(
                    text = wagon.brutto,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.width(80.dp)
                )

                // UNO G/S
                Text(
                    text = wagon.unoGs,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.width(100.dp)
                )

                // Anzahl erfasste Fehler
                Column(
                    modifier = Modifier.width(180.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Anzahl erfasste Fehler",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = wagon.anzahlErfassteFehler.toString(),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Dropdown arrow
                if (wagon.errors.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = if (expanded) "Collapse" else "Expand",
                        modifier = Modifier
                            .size(32.dp)
                            .rotate(rotationAngle),
                        tint = Color.Black
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Action Buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Fehler Button
                    OutlinedButton(
                        onClick = onErrorClick,
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFFDC0018)
                        ),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            width = 1.dp,
                            brush = SolidColor(Color(0xFFDC0018))
                        ),
                        modifier = Modifier.width(120.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.material_symbols_light_logout_rounded), // Replace with + icon
                            contentDescription = "Add Error",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Fehler", fontSize = 14.sp)
                    }

                    // OK Button
                    Button(
                        onClick = onOkClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50),
                            contentColor = Color.White
                        ),
                        modifier = Modifier.width(120.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "OK",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("OK", fontSize = 14.sp)
                    }
                }
            }

            // Expanded error list
            AnimatedVisibility(visible = expanded && wagon.errors.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF5F5F5))
                        .padding(horizontal = 32.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    wagon.errors.forEach { error ->
                        ErrorDetailRow(error)
                        if (error != wagon.errors.last()) {
                            HorizontalDivider(color = Color.LightGray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ErrorDetailRow(error: WagonErrorCode) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .border(1.dp, Color.LightGray)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Error Code
        Text(
            text = error.code,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(80.dp)
        )

        // Error Title and Description
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = error.type,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = error.description,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Severity
        Text(
            text = error.severity,
            fontSize = 14.sp,
            modifier = Modifier.width(250.dp)
        )

        // Edit Icon
        IconButton(onClick = { /* Handle edit error */ }) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "Edit Error",
                tint = Color.Black
            )
        }
    }
}
