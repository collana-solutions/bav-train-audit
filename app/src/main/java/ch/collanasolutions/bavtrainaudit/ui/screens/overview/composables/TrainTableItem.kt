// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.screens.overview.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.ui.common.CustomButton
import ch.collanasolutions.bavtrainaudit.ui.state.data.TrainInfoState
import ch.collanasolutions.bavtrainaudit.ui.state.enums.TrainStatusType

@Composable
fun TrainTableItem(
    modifier: Modifier = Modifier,
    train: TrainInfoState,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    onEmail: () -> Unit,
    onOpenErrors: () -> Unit,
    isEvenRow: Boolean = false
) {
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
                    text = train.trainNumber.toString(),
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    modifier = Modifier.align(Alignment.CenterStart)
                )
                if (train.hasAlert) {
                    IconButton(
                        onClick = onOpenErrors,
                        modifier = Modifier
                            .size(34.dp)
                            .padding(end = 8.dp)
                            .offset(x = (-15).dp, y = (-15).dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = stringResource(R.string.detected_wagon_errors),
                            tint = Color(0xFFB71C1C),
                        )
                    }
                }
            }

            // Train ID
            Text(
                text = train.trainId, fontSize = 12.sp, modifier = Modifier.weight(1.2f),
            )

            // From station
            Box(modifier = Modifier.weight(1f)) {
                train.trainStartStation?.let {
                    Text(text = it, fontSize = 14.sp)
                }
            }

            // To station
            Box(modifier = Modifier.weight(1f)) {
                train.trainEndStation?.let {
                    Text(text = it, fontSize = 14.sp)
                }
            }

            // Import date (already formatted String in TrainInfoState)
            Text(
                text = train.importDate.toString(), fontSize = 14.sp, modifier = Modifier.weight(1f),
            )

            // Status badge wrapped in Box to keep it left-aligned
            Box(
                modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart,
            ) {
                Surface(
                    color = when (train.status) {
                        TrainStatusType.IN_PROGRESS -> Color(0xFFe7e272)
                        TrainStatusType.COMPLETED -> Color(0xFF97d7a0)
                        TrainStatusType.SENT -> Color(0xFFb9e6dd)
                        TrainStatusType.NOT_OPEN -> Color.Transparent
                    }, shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = when (train.status) {
                            TrainStatusType.IN_PROGRESS -> stringResource(R.string.train_status_in_progress)
                            TrainStatusType.COMPLETED -> stringResource(R.string.train_status_completed)
                            TrainStatusType.SENT -> stringResource(R.string.train_status_sent)
                            TrainStatusType.NOT_OPEN -> ""
                        },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        fontSize = 13.sp
                    )
                }
            }

            // Open button (reused from common widgets)
            CustomButton(
                onClick = onOpen, height = 40.dp, fillMaxWidth = false
            ) {
                Text(stringResource(R.string.train_table_open_button), fontSize = 13.sp)
            }

            // Email indicator
            Box(
                modifier = Modifier.width(52.dp), contentAlignment = Alignment.Center
            ) {
                if (train.status == TrainStatusType.COMPLETED || train.status == TrainStatusType.SENT) {
                    IconButton(
                        onClick = onEmail, modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.material_symbols_light_mail_outline),
                            contentDescription = stringResource(R.string.email_sent_content_description),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Delete button
            IconButton(
                onClick = onDelete, modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.material_symbols_light_delete_outline_rounded),
                    contentDescription = stringResource(R.string.delete),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}