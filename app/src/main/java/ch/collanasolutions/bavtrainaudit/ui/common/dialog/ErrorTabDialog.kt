// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.common.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.ui.common.CustomButton
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonDataState
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonErrorCodeState
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonErrorEntryState
import ch.collanasolutions.bavtrainaudit.ui.state.enums.WagonStatusColorType
import ch.collanasolutions.bavtrainaudit.ui.common.WagonErrorListItem
import ch.collanasolutions.bavtrainaudit.ui.theme.BAVTrainAuditTheme
import kotlin.time.measureTime

/**
 * Dialog that displays wagon errors grouped in tabs.
 *
 * Features:
 * - Fixed red info icon next to the title.
 * - A tab for each [WagonDataState] item, using [WagonDataState.wagonNr] as the tab label.
 * - The content of each tab shows the list of [WagonErrorCodeState] for that wagon.
 * - Uses [CustomButton] for "Confirm" and "Cancel" actions.
 *
 * The dialog visibility is controlled externally via [visible] to keep state hoisted.
 * The selected tab is managed internally in this composable, since it is UI-only state.
 *
 * @param visible Whether the dialog should be shown.
 * @param onDismiss Callback invoked when the dialog is dismissed (outside tap or back press).
 * @param title Title text displayed next to the info icon.
 * @param wagons List of wagons to be displayed as tabs. Each wagon becomes a single tab.
 * @param confirmText Text label for the confirm button.
 * @param cancelText Text label for the cancel button.
 * @param onConfirm Callback invoked when the confirm button is pressed.
 * @param onCancel Callback invoked when the cancel button is pressed.
 */
@Composable
fun ErrorTabDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    title: String,
    wagons: List<WagonDataState>,
    confirmText: String = "Confirm",
    cancelText: String = "Cancel",
    onConfirm: () -> Unit,
    onCancel: () -> Unit = onDismiss,
) {
    if (!visible) return

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 750.dp, min = 500.dp),
            shape = RoundedCornerShape(4.dp),
            color = Color.White,
            shadowElevation = 8.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Title row with fixed red info icon
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Color(0xFFB71C1C),
                        modifier = Modifier
                            .size(34.dp)
                            .padding(end = 8.dp)
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.Black,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (wagons.isEmpty()) {
                    // No wagons: show a simple message instead of tabs
                    Row {
                        Spacer(modifier = Modifier.width(40.dp))
                        Text(
                            text = "No wagon errors available.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Black
                        )
                    }
                } else {
                    // Tabs + content
                    var selectedTabIndex by remember { mutableIntStateOf(0) }

                    // Scrollable tab row: one tab per wagon, showing its wagonNr as the label.
                    ScrollableTabRow(
                        selectedTabIndex = selectedTabIndex,
                        containerColor = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 40.dp, end = 24.dp),
                        edgePadding = 0.dp
                    ) {
                        wagons.forEachIndexed { index, wagon ->
                            Tab(
                                selected = index == selectedTabIndex,
                                onClick = { selectedTabIndex = index },
                                selectedContentColor = Color(0xFFB71C1C),
                                unselectedContentColor = Color.Gray,
                                modifier = Modifier.widthIn(min = 120.dp),
                                text = {
                                    Text(
                                        text = wagon.wagonNr,
                                        maxLines = 1
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val currentWagon = wagons.getOrNull(selectedTabIndex)

                    // Wagon errors content area (scrollable if the list is long)
                    Row(modifier = Modifier.padding(end = 24.dp)) {
                        Spacer(modifier = Modifier.width(40.dp))
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(max = 400.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            if (currentWagon == null || currentWagon.errors.isEmpty()) {
                                Text(
                                    text = "No errors found for this wagon.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.Black
                                )
                            } else {
                                val horizontalSpacing: Dp = 18.dp
                                val codeWeight = 0.12f
                                //val chapterWeight = 0.18f
                                val departmentWeight = 0.25f
                                val subgroupWeight = 0.25f
                                val deficitWeight = 0.25f
                                val measureWeight = 0.18f
                                val commentsWeight = 0.35f
                                currentWagon.errors.forEachIndexed { index, error ->
                                    WagonErrorListItem(
                                        entry = error,
                                        horizontalSpacing = horizontalSpacing,
                                        codeWeight = codeWeight,
                                        //chapterWeight = chapterWeight,
                                        departmentWeight = departmentWeight,
                                        subgroupWeight = subgroupWeight,
                                        deficitWeight = deficitWeight,
                                        measureWeight = measureWeight,
                                        commentsOrEditWeight = commentsWeight,
                                        onLongPress = { /* Do Nothing */ },
                                        onDelete = {},
                                        toastMessage =  stringResource(R.string.no_action_toast)
                                    )
                                    if (index != currentWagon.errors.lastIndex) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        HorizontalDivider(
                                            thickness = DividerDefaults.Thickness,
                                            color = DividerDefaults.color
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                // Action buttons row (Cancel + Confirm), aligned with the content
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 40.dp, end = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Cancel button, using a neutral (black) color
                    CustomButton(
                        fillMaxWidth = false,
                        color = Color.Black,
                        onClick = {
                            onCancel()
                            onDismiss()
                        },
                    ) {
                        Text(cancelText)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Confirm button, uses the default accent color of CustomButton
                    CustomButton(
                        fillMaxWidth = false,
                        onClick = {
                            onConfirm()
                            onDismiss()
                        },
                    ) {
                        Text(confirmText)
                    }
                }
            }
        }
    }
}


/**
 * Preview for [ErrorTabDialog].
 *
 * Shows multiple wagons with repeated data to emulate a long tab list
 * and demonstrate horizontal scrolling and vertical scrolling of errors
 * while keeping the action buttons visible.
 */
@Preview(
    showBackground = true,
    widthDp = 600,
    heightDp = 600,
    name = "ErrorTabDialog Preview"
)
@Composable
fun ErrorTabDialogPreview() {
    BAVTrainAuditTheme {
        val wagonError1 = WagonErrorEntryState(
            errorCode = WagonErrorCodeState(
                code = "2.1.4.3",
                chapter = "chapter",
                department = "department",
                subrgoup = "subrgoup",
                deficit = "deficit",
            ),
            wagonUn = "",
            carOwner = "",
            comments = ""
        )
        val wagonError2 = WagonErrorEntryState(
            errorCode =
                WagonErrorCodeState(
                    code = "1.3.1.1",
                    chapter = "chapter",
                    department = "department",
                    subrgoup = "subrgoup",
                    deficit = "deficit",
                ),
            wagonUn = "",
            carOwner = "",
            comments = ""
        )
        val wagonData1 = WagonDataState(
            wagonNr = "3385 4506 2002",
            tara = "21",
            weightNet = "60.10",
            weightBrute = "81.10",
            unoGs = "33/1203",
            numberOfRegisteredErrors = 1,
            errors = listOf(
                wagonError1,
                wagonError2
            ),
            statusColor = WagonStatusColorType.GREEN
        )
        val wagonData2 = WagonDataState(
            wagonNr = "3385 4506 2001",
            tara = "22",
            weightNet = "59.52",
            weightBrute = "81.85",
            unoGs = "33/1170",
            numberOfRegisteredErrors = 2,
            errors = List(18) { if (it % 2 == 0) wagonError1 else wagonError2 },
            statusColor = WagonStatusColorType.YELLOW
        )

        val sampleWagons = listOf(
            wagonData1, wagonData2, wagonData2, wagonData2,
            wagonData1, wagonData2, wagonData2, wagonData2,
            wagonData1, wagonData2, wagonData2, wagonData2,
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            ErrorTabDialog(
                visible = true,
                onDismiss = {},
                title = "Detected wagon errors",
                wagons = sampleWagons,
                confirmText = "OK",
                cancelText = "Cancel",
                onConfirm = {},
            )
        }
    }
}