package ch.collanasolutions.bavtrainaudit.ui.screens.wagonoverview

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.ui.common.CustomButton
import ch.collanasolutions.bavtrainaudit.ui.screens.state.WagonDataState
import ch.collanasolutions.bavtrainaudit.ui.screens.state.WagonStatusColorType
import ch.collanasolutions.bavtrainaudit.ui.common.WagonErrorListItem

@Composable
fun WagonItem(
    wagon: WagonDataState,
    onOkClick: () -> Unit,
    onAddErrorClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val rotationAngle by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "rotation"
    )

    Row {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(2f),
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
                                    WagonStatusColorType.GREEN -> Color(0xFF4CAF50)
                                    WagonStatusColorType.YELLOW -> Color(0xFFFFEB3B)
                                    WagonStatusColorType.NONE -> Color.Transparent
                                }
                            )
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    // Wagon Icon
                    Icon(
                        painter = painterResource(id = R.drawable.material_symbols_light_logout_rounded),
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
                        text = wagon.weightNet,
                        fontSize = 14.sp,
                        color = Color.Gray,
                        modifier = Modifier.width(80.dp)
                    )

                    // Brutto
                    Text(
                        text = wagon.weightBrute,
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
                            text = wagon.numberOfRegisteredErrors.toString(),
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
                }
                val horizontalSpacing: Dp = 18.dp
                val codeWeight = 0.12f
                val typeWeight = 0.28f
                val descriptionWeight = 0.50f
                val editWeight = 0.10f

                // Expanded error list
                AnimatedVisibility(visible = expanded && wagon.errors.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF5F5F5))
                            .padding(horizontal = 32.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        wagon.errors.forEachIndexed { index, error ->
                            val isLast = index == wagon.errors.lastIndex
                            WagonErrorListItem(
                                entry = error,
                                showEditInsteadOfComments = true,
                                horizontalSpacing = horizontalSpacing,
                                codeWeight = codeWeight,
                                typeWeight = typeWeight,
                                descriptionWeight = descriptionWeight,
                                commentsOrEditWeight = editWeight,
                                onLongPress = onAddErrorClick,
                                toastMessage =  stringResource(R.string.wagon_item_navigate)
                            )
                            if (!isLast) {
                                HorizontalDivider(
                                    modifier = Modifier,
                                    thickness = DividerDefaults.Thickness,
                                    color = DividerDefaults.color
                                )
                            }
                        }
                    }
                }
            }
        }

        val labelTextStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
        val iconSize = 24.dp
        val textSeparator = 4.dp

        // Action Buttons
        Row(
            modifier = Modifier
                .weight(1f)
                .height(80.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Fehler Button
            CustomButton(fillMaxWidth = false, onClick = onAddErrorClick) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Error",
                    modifier = Modifier.size(iconSize)
                )
                Spacer(modifier = Modifier.width(textSeparator))
                Text("Fehler", style = labelTextStyle)
            }

            // OK Button
            CustomButton(
                fillMaxWidth = false,
                onClick = onOkClick,
                color = Color(0xFF4CAF50)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircleOutline,
                    contentDescription = "OK",
                    modifier = Modifier.size(iconSize)
                )
                Spacer(modifier = Modifier.width(textSeparator))
                Text("OK", style = labelTextStyle)
            }
        }
    }
}