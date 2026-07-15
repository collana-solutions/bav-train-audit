// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.common

import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonErrorCodeState
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonErrorEntryState
import ch.collanasolutions.bavtrainaudit.ui.theme.BAVTrainAuditTheme


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WagonErrorListItem(
    entry: WagonErrorEntryState,
    showEditInsteadOfComments: Boolean = false,
    isEditing: Boolean = false,
    horizontalSpacing: Dp,
    codeWeight: Float,
    //chapterWeight: Float,
    departmentWeight: Float,
    subgroupWeight: Float,
    deficitWeight: Float,
    measureWeight: Float,
    commentsOrEditWeight: Float,
    onLongPress: () -> Unit,
    onDelete: () -> Unit,
    toastMessage: String
) {
    val context = LocalContext.current
    val textStyle = MaterialTheme.typography.bodyLarge
    val editingBackgroundColor = Color(0xFFFFF3CD) // Light yellow highlight

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isEditing) editingBackgroundColor else Color.Transparent)
            .combinedClickable(
                onClick = {
                    // TODO: Configure Toast at project level
                    Toast
                        .makeText(context, toastMessage, Toast.LENGTH_SHORT)
                        .show()
                },
                onLongClick = { onLongPress() },
            )
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
    ) {
        Text(
            text = entry.errorCode.code,
            style = textStyle,
            modifier = Modifier.weight(codeWeight),
        )
/*
        Text(
            text = entry.errorCode.chapter,
            style = textStyle,
            modifier = Modifier.weight(chapterWeight),
        )
*/
        Text(
            text = entry.errorCode.department,
            style = textStyle,
            modifier = Modifier.weight(departmentWeight),
        )
        Text(
            text = entry.errorCode.subrgoup,
            style = textStyle,
            modifier = Modifier.weight(subgroupWeight),
        )

        if (showEditInsteadOfComments) {
            Text(
                text = entry.errorCode.measure,
                style = textStyle,
                modifier = Modifier.weight(measureWeight),
            )

            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "Edit",
                modifier = Modifier.weight(commentsOrEditWeight),
                tint = Color.Black
            )
        } else {
            Text(
                text = entry.errorCode.deficit,
                style = textStyle,
                modifier = Modifier.weight(deficitWeight),
            )
            Text(
                text = entry.errorCode.measure,
                style = textStyle,
                modifier = Modifier.weight(measureWeight),
            )

            Text(
                text = entry.comments,
                style = textStyle,
                modifier = Modifier.weight(commentsOrEditWeight),
            )

            // Delete button
            IconButton(
                onClick = onDelete, modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.material_symbols_light_delete_outline_rounded),
                    contentDescription = stringResource(R.string.delete),
                    modifier = Modifier.size(24.dp).weight(0.10f)
                )
            }

        }


    }
}

@Preview(
    showBackground = true,
    widthDp = 1200,
    heightDp = 60,
    name = "WagonErrorListItem Preview",
)
@Composable
private fun WagonErrorListItemPreview() {
    val sampleEntry = WagonErrorEntryState(
        carOwner = "Rail Cargo GmbH",
        wagonUn = "33/1170",
        errorCode = WagonErrorCodeState(
            code = "3.4.2",
            chapter = "Chapter",
            department = "Department",
            subrgoup = "Subgroup",
            deficit = "Deficit",
        ),
        comments = "Brake cylinder leaking, needs immediate repair.",
    )

    BAVTrainAuditTheme {
        WagonErrorListItem(
            entry = sampleEntry,
            horizontalSpacing = 18.dp,
            codeWeight = 0.12f,
            //chapterWeight = 0.18f,
            departmentWeight = 0.35f,
            subgroupWeight = 0.35f,
            deficitWeight = 0.35f,
            measureWeight = 0.18f,
            commentsOrEditWeight = 0.35f,
            onLongPress = {},
            onDelete = {},
            toastMessage =  stringResource(R.string.wagon_error_toast_long_press_to_delete)
        )
    }
}