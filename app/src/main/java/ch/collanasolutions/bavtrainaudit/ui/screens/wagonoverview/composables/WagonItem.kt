// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.screens.wagonoverview.composables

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
import androidx.compose.material.icons.filled.RemoveCircleOutline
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.ui.common.CustomButton
import ch.collanasolutions.bavtrainaudit.ui.common.WagonErrorListItem
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonDataState
import ch.collanasolutions.bavtrainaudit.ui.state.enums.WagonStatusColorType

@Composable
fun WagonItem(
    wagon: WagonDataState,
    trainNumber: Int?,
    onOkClick: () -> Unit,
    onOkLongClick: () -> Unit,
    onNichtDaClick: () -> Unit,
    onNichtDaLongClick: () -> Unit,
    onAddErrorClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val rotationAngle by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "rotation"
    )

    val hasErrors = wagon.errors.isNotEmpty()
    val labelTextStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
    val iconSize = 24.dp
    val textSeparator = 4.dp
    
    // Check if this is the special wagon
    val isSpecialWagon = wagon.wagonNr == "0"

    // Weights for header/value grid
    val cellWeight = 1f
    val errorCellWeight = 3f

    Row {
        // Main card with wagon information
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(2f),
            colors = CardDefaults.cardColors(
                containerColor = if (isSpecialWagon) Color(0x52D3D3D3) else Color.White
            ),
            border = BorderStroke(1.dp, Color.LightGray)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = hasErrors) { if (hasErrors) expanded = !expanded }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Status color bar
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(60.dp)
                            .background(
                                when (wagon.statusColor) {
                                    WagonStatusColorType.GREEN -> Color(0xFF4CAF50)
                                    WagonStatusColorType.YELLOW -> Color(0xFFFFEB3B)
                                    WagonStatusColorType.ORANGE -> Color(0xFFFF9800)
                                    WagonStatusColorType.NONE -> Color.Transparent
                                    WagonStatusColorType.GRAY -> Color(0xFF9E9E9E)
                                }
                            )
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    // Two-row layout (headers + values)
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        // Header row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Icon header cell
                            Box(
                                modifier = Modifier.weight(cellWeight * 2),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSpecialWagon) {
                                    Spacer(modifier = Modifier.size(28.dp))
                                } else {
                                    Icon(
                                        painter = painterResource(id = R.drawable.material_symbols_light_train_outline),
                                        contentDescription = stringResource(R.string.wagon_header_icon_content_description),
                                        modifier = Modifier.size(28.dp),
                                        tint = Color.Black
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier.weight(cellWeight),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.wagon_header_tara),
                                    fontSize = 12.sp,
                                    color = Color.Gray,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.alpha(if (isSpecialWagon) 0f else 1f)
                                )
                            }

                            Box(
                                modifier = Modifier.weight(cellWeight),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.wagon_header_net),
                                    fontSize = 12.sp,
                                    color = Color.Gray,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.alpha(if (isSpecialWagon) 0f else 1f)
                                )
                            }

                            Box(
                                modifier = Modifier.weight(cellWeight),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.wagon_header_brute),
                                    fontSize = 12.sp,
                                    color = Color.Gray,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.alpha(if (isSpecialWagon) 0f else 1f)
                                )
                            }

                            Box(
                                modifier = Modifier.weight(cellWeight),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.wagon_header_uno_gs),
                                    fontSize = 12.sp,
                                    color = Color.Gray,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.alpha(if (isSpecialWagon) 0f else 1f)
                                )
                            }

                            // Fehler header with triple weight
                            Box(
                                modifier = Modifier.weight(errorCellWeight),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.wagon_header_registered_errors),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Values row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Wagon number or Train number (for special wagon)
                            Box(
                                modifier = Modifier.weight(cellWeight * 2),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isSpecialWagon && trainNumber != null) {
                                        trainNumber.toString()
                                    } else {
                                        wagon.wagonNr
                                    },
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }

                            // Tara
                            Box(
                                modifier = Modifier.weight(cellWeight),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = wagon.tara,
                                    fontSize = 14.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                            }

                            // Netto
                            Box(
                                modifier = Modifier.weight(cellWeight),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = wagon.weightNet,
                                    fontSize = 14.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                            }

                            // Brutto
                            Box(
                                modifier = Modifier.weight(cellWeight),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = wagon.weightBrute,
                                    fontSize = 14.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                            }

                            // UNO G/S
                            Box(
                                modifier = Modifier.weight(cellWeight),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = wagon.unoGs,
                                    fontSize = 14.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                            }

                            // Errors count (triple width, same space even with 0 errors)
                            Box(
                                modifier = Modifier.weight(errorCellWeight),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = wagon.numberOfRegisteredErrors.toString(),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (hasErrors) Color(0xFF52031F) else Color(0xFF022D04),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // Expand/collapse arrow (outside the 6 cells)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = if (expanded) {
                            stringResource(R.string.wagon_collapse_errors_content_description)
                        } else {
                            stringResource(R.string.wagon_expand_errors_content_description)
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .rotate(rotationAngle),
                        tint = if (hasErrors) Color.Black else Color.Transparent
                    )
                }

                // Error list layout constants
                val horizontalSpacing: Dp = 18.dp
                val codeWeight = 0.12f
                //val chapterWeight = 0.28f
                val departmentWeight = 0.25f
                val subgroupWeight = 0.25f
                val deficitWeight = 0.12f
                val measureWeight = 0.28f
                val editWeight = 0.10f

                // Expanded error list
                AnimatedVisibility(visible = expanded && hasErrors) {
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
                                //chapterWeight = chapterWeight,
                                departmentWeight = departmentWeight,
                                subgroupWeight = subgroupWeight,
                                deficitWeight = deficitWeight,
                                measureWeight = measureWeight,
                                commentsOrEditWeight = editWeight,
                                onLongPress = onAddErrorClick,
                                onDelete = {},
                                toastMessage = stringResource(R.string.wagon_item_navigate)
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

        // Action buttons
        Row(
            modifier = Modifier
                .weight(1f)
                .height(80.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Fehler button - visibility and style based on status color
            when (wagon.statusColor) {
                WagonStatusColorType.GREEN -> {
                    // Placeholder when Fehler button is hidden for GREEN status
                    Spacer(modifier = Modifier.width(120.dp))
                }
                WagonStatusColorType.YELLOW,
                WagonStatusColorType.ORANGE -> {
                    // Red background for YELLOW/ORANGE (errors need attention)
                    CustomButton(
                        fillMaxWidth = false,
                        onClick = onAddErrorClick,
                        color = Color(0xFFB71C1C),
                        backgroundColor = Color(0x43F44336) // Red background
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.wagon_add_error_content_description),
                            modifier = Modifier.size(iconSize),
                            tint = Color(0xFFB71C1C) // White icon on red background
                        )
                        Spacer(modifier = Modifier.width(textSeparator))
                        Text(
                            stringResource(R.string.wagon_button_errors),
                            style = labelTextStyle,
                            color = Color(0xFFB71C1C) // White text on red background
                        )
                    }
                }
                WagonStatusColorType.NONE -> {
                    // Normal red border for NONE (no status yet)
                    CustomButton(
                        fillMaxWidth = false,
                        onClick = onAddErrorClick,
                        color = Color(0xFFB71C1C)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.wagon_add_error_content_description),
                            modifier = Modifier.size(iconSize)
                        )
                        Spacer(modifier = Modifier.width(textSeparator))
                        Text(stringResource(R.string.wagon_button_errors), style = labelTextStyle)
                    }
                }
                WagonStatusColorType.GRAY -> {
                    // Hidden when wagon is not present
                    Spacer(modifier = Modifier.width(120.dp))
                }
            }

            // "Nicht da" button - visibility and style based on status color
            when (wagon.statusColor) {
                WagonStatusColorType.GREEN -> {
                    // Hidden when wagon is marked OK
                    Spacer(modifier = Modifier.width(120.dp))
                }
                WagonStatusColorType.GRAY -> {
                    // Active - dark gray (wagon marked as not present)
                    CustomButton(
                        fillMaxWidth = false,
                        onClick = onNichtDaClick,
                        onLongClick = onNichtDaLongClick,
                        color = Color(0xFF616161),
                        backgroundColor = Color(0xFFEEEEEE)
                    ) {
                        Icon(
                            imageVector = Icons.Default.RemoveCircleOutline,
                            contentDescription = stringResource(R.string.wagon_button_not_there),
                            modifier = Modifier.size(iconSize)
                        )
                        Spacer(modifier = Modifier.width(textSeparator))
                        Text(stringResource(R.string.wagon_button_not_there), style = labelTextStyle)
                    }
                }
                WagonStatusColorType.NONE -> {
                    // Default - mid gray border, white background
                    CustomButton(
                        fillMaxWidth = false,
                        onClick = onNichtDaClick,
                        onLongClick = onNichtDaLongClick,
                        color = Color(0xFF9E9E9E),
                        backgroundColor = Color.White
                    ) {
                        Icon(
                            imageVector = Icons.Default.RemoveCircleOutline,
                            contentDescription = stringResource(R.string.wagon_button_not_there),
                            modifier = Modifier.size(iconSize)
                        )
                        Spacer(modifier = Modifier.width(textSeparator))
                        Text(stringResource(R.string.wagon_button_not_there), style = labelTextStyle)
                    }
                }
                else -> {
                    // YELLOW/ORANGE: disabled (wagon has errors, cannot mark as not present)
                    CustomButton(
                        fillMaxWidth = false,
                        onClick = {},
                        enabled = false,
                        color = Color.LightGray,
                        backgroundColor = Color(0xFFF5F5F5)
                    ) {
                        Icon(
                            imageVector = Icons.Default.RemoveCircleOutline,
                            contentDescription = stringResource(R.string.wagon_button_not_there),
                            modifier = Modifier.size(iconSize)
                        )
                        Spacer(modifier = Modifier.width(textSeparator))
                        Text(stringResource(R.string.wagon_button_not_there), style = labelTextStyle)
                    }
                }
            }

            // OK button - styling and enabled state based on status color
            if (wagon.statusColor == WagonStatusColorType.GRAY) {
                // Hidden when wagon is not present
                Spacer(modifier = Modifier.width(120.dp))
            } else {
                val (okEnabled, okBorderColor, okBackgroundColor) = when (wagon.statusColor) {
                    WagonStatusColorType.GREEN -> Triple(
                        true,
                        Color(0xFF4CAF50), // Green border
                        Color(0xFFC8E6C9)  // Light green background (already marked OK)
                    )
                    WagonStatusColorType.YELLOW,
                    WagonStatusColorType.ORANGE -> Triple(
                        false,
                        Color.LightGray,   // Gray border (disabled)
                        Color(0xFFF5F5F5)  // Light gray background (disabled)
                    )
                    else -> Triple(
                        true,
                        Color(0xFF4CAF50), // Green border
                        Color.White        // White background (NONE = normal)
                    )
                }

                CustomButton(
                    fillMaxWidth = false,
                    onClick = onOkClick,
                    onLongClick = if (okEnabled) onOkLongClick else null,
                    enabled = okEnabled,
                    color = okBorderColor,
                    backgroundColor = okBackgroundColor
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircleOutline,
                        contentDescription = stringResource(R.string.ok),
                        modifier = Modifier.size(iconSize)
                    )
                    Spacer(modifier = Modifier.width(textSeparator))
                    Text(stringResource(R.string.ok), style = labelTextStyle)
                }
            }
        }
    }
}