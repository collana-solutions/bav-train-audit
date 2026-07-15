// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.screens.wagonoverview.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.ui.common.form.CustomField
import ch.collanasolutions.bavtrainaudit.ui.common.form.FormField
import ch.collanasolutions.bavtrainaudit.ui.state.data.TrainInfoState
import ch.collanasolutions.bavtrainaudit.ui.theme.BAVTrainAuditTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrainInfoHeader(
    trainInfo: TrainInfoState,
    enabled: Boolean,
    onEditClick: () -> Unit,
    onTrainInfoChanged: (TrainInfoState) -> Unit,
) {
    val horizontalSpacing = 50.dp

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color.LightGray)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Toggle Edit Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp, top = 4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onEditClick) {
                    Icon(
                        imageVector = if(enabled) Icons.Default.Save else Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = Color.Black
                    )
                }
            }

            // Content fields in a FlowRow below the edit button
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 4.dp),
                maxItemsInEachRow = 6,
                horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
            ) {
                // Train Number (Int)
                CustomField(
                    field = FormField.IntNumber(
                        key = "trainNumber",
                        label = stringResource(R.string.train_info_train_number_label),
                        value = trainInfo.trainNumber,
                        required = true,
                        enabled = enabled,
                        maxWidth = 200.dp,
                    ),
                    onValueChange = { onTrainInfoChanged(trainInfo.copy(trainNumber = it)) },
                )

                // Train Date (Text, prefilled with today, read-only)
                CustomField(
                    field = FormField.Text(
                        key = "trainDate",
                        label = stringResource(R.string.train_info_train_date_label),
                        value = trainInfo.trainDate,
                        enabled = false,
                        maxWidth = 150.dp,
                    ),
                    onValueChange = { /* read-only, no-op */ },
                )

                // Start Time (Time)
                CustomField(
                    field = FormField.Time(
                        key = "startTime",
                        label = stringResource(R.string.train_info_start_time_label),
                        value = trainInfo.startTime,
                        enabled = enabled,
                    ),
                    onValueChange = { onTrainInfoChanged(trainInfo.copy(startTime = it)) },
                )

                // End Time (Time)
                CustomField(
                    field = FormField.Time(
                        key = "endTime",
                        label = stringResource(R.string.train_info_end_time_label),
                        value = trainInfo.endTime,
                        enabled = enabled,
                    ),
                    onValueChange = { onTrainInfoChanged(trainInfo.copy(endTime = it)) },
                )

                // Train ID (Text)
                CustomField(
                    field = FormField.Text(
                        key = "trainId",
                        label = stringResource(R.string.train_info_train_id_label),
                        value = trainInfo.trainId,
                        enabled = enabled,
                        maxWidth = 250.dp,
                        required = false,
                    ),
                    onValueChange = { onTrainInfoChanged(trainInfo.copy(trainId = it)) },
                )
            }
        }
    }
}

/**
 * Preview for [TrainInfoHeader].
 *
 * Uses the empty constructor of [TrainInfoState] and keeps state locally
 * so changes in the fields are reflected inside the preview.
 */
@OptIn(ExperimentalLayoutApi::class)
@Preview(showBackground = true, widthDp = 1200, heightDp = 300, name = "TrainInfoHeader Preview")
@Composable
fun TrainInfoHeaderPreview() {
    BAVTrainAuditTheme {
        var trainInfoState by remember { mutableStateOf(TrainInfoState()) }
        var enabled by remember { mutableStateOf(true) }
        TrainInfoHeader(
            trainInfo = trainInfoState,
            enabled = enabled,
            onEditClick = { enabled = !enabled },
            onTrainInfoChanged = { updated ->
                trainInfoState = updated
            }
        )
    }
}