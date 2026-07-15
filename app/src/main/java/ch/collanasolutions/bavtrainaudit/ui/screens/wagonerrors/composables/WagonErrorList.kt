// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.screens.wagonerrors.composables

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.ui.common.WagonErrorListItem
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonErrorCodeState
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonErrorEntryState
import ch.collanasolutions.bavtrainaudit.ui.theme.BAVTrainAuditTheme

@Composable
fun WagonErrorList(
    entries: List<WagonErrorEntryState>,
    modifier: Modifier = Modifier,
    editingIndex: Int? = null,
    onEditEntryAtIndex: (Int) -> Unit,
    onDeleteEntryAtIndex: (Int) -> Unit,
) {
    val horizontalSpacing: Dp = 18.dp
    val codeWeight = 0.12f
    //val chapterWeight = 0.18f
    val departmentWeight = 0.25f
    val subgroupWeight = 0.25f
    val deficitWeight = 0.25f
    val measureWeight = 0.18f
    val commentsWeight = 0.15f

    Column(
        modifier = modifier,
    ) {
        WagonErrorListHeader(
            horizontalSpacing = horizontalSpacing,
            codeWeight = codeWeight,
            //chapterWeight = chapterWeight,
            departmentWeight = departmentWeight,
            subgroupWeight = subgroupWeight,
            deficitWeight = deficitWeight,
            measureWeight = measureWeight,
            commentsWeight = commentsWeight,
        )
        HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
        ) {
            itemsIndexed(entries) { index: Int, entry : WagonErrorEntryState ->
                WagonErrorListItem(
                    entry = entry,
                    isEditing = editingIndex == index,
                    horizontalSpacing = horizontalSpacing,
                    codeWeight = codeWeight,
                    //chapterWeight = chapterWeight,
                    departmentWeight = departmentWeight,
                    subgroupWeight = subgroupWeight,
                    deficitWeight = deficitWeight,
                    measureWeight = measureWeight,
                    commentsOrEditWeight = commentsWeight,
                    onLongPress = { onEditEntryAtIndex(index) },
                    onDelete = { onDeleteEntryAtIndex(index)},
                    toastMessage =  stringResource(R.string.wagon_error_toast_long_press_to_delete),
                )
                HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
            }
        }
    }
}

@Preview(
    showBackground = true,
    widthDp = 1000,
    heightDp = 400,
    name = "WagonErrorList Preview",
)
@Composable
private fun WagonErrorListPreview() {
    val dummyEntries = listOf(
        WagonErrorEntryState(
            carOwner = "SBB Cargo",
            wagonUn = "33/1170",
            errorCode = WagonErrorCodeState(
                code = "3.4.2",
                chapter = "Chapter",
                department = "Department",
                subrgoup = "Subgroup",
                deficit = "Deficit",
            ),
            comments = "Check main brake line before next use.",
        ),
        WagonErrorEntryState(
            carOwner = "DB Cargo",
            wagonUn = "31/1203",
            errorCode = WagonErrorCodeState(
                code = "3.4.2",
                chapter = "Chapter",
                department = "Department",
                subrgoup = "Subgroup",
                deficit = "Deficit",
            ),
            comments = "Driver informed, wagon blocked until fixed.",
        ),
        WagonErrorEntryState(
            carOwner = "BLS Cargo",
            wagonUn = "35/1350",
            errorCode = WagonErrorCodeState(
                code = "3.4.2",
                chapter = "Chapter",
                department = "Department",
                subrgoup = "Subgroup",
                deficit = "Deficit",
            ),
            comments = "Requires re-securing at next yard.",
        ),
    )

    BAVTrainAuditTheme {
        WagonErrorList(
            entries = dummyEntries,
            modifier = Modifier.fillMaxSize(),
            onEditEntryAtIndex = {},
            onDeleteEntryAtIndex = { /* preview: no-op */ },
        )
    }
}