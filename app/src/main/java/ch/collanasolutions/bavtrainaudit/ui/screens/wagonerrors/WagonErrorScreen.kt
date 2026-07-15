// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.screens.wagonerrors

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.ui.common.dialog.BasicDialog
import ch.collanasolutions.bavtrainaudit.ui.screens.wagonerrors.composables.*
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonErrorCodeState
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonErrorEntryState
import ch.collanasolutions.bavtrainaudit.ui.state.viewmodels.MainViewModel
import ch.collanasolutions.bavtrainaudit.ui.theme.BAVTrainAuditTheme
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun WagonErrorScreen(
    viewModel: MainViewModel,
    onNavigate: (String) -> Unit = {}
) {
    // ---------- VARIABLES ----------

    // From ViewModel
    val errorCodeOptions by viewModel.errorCodes.collectAsState()
    val currentWagon by viewModel.selectedWagon.collectAsState()

    val context = LocalContext.current
    // Used in the case the wagon item is train not a wagon
    val isWagonNrZero = currentWagon?.wagonNr == "0"

    // Clean Form fields
    var carOwner by remember { mutableStateOf(currentWagon!!.vkm) }
    var wagonUn by remember { mutableStateOf(currentWagon!!.unoGs) }
    var comments by remember { mutableStateOf("") }
    var selectedErrorCode by remember { mutableStateOf<WagonErrorCodeState?>(null) }

    //dialogs
    var showDeleteDialog by remember { mutableStateOf(false) }

    var workingEntry by remember { mutableStateOf<WagonErrorEntryState?>(null) }

    // Editing state - tracks which entry is being edited (null = adding new)
    var editingIndex by remember { mutableStateOf<Int?>(null) }

    // Validation state
    var showErrors by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    // ---------- ACTIONS ----------

    fun onValidate(): String? {
        timber.log.Timber.d("DEBUG onValidate - carOwner: '$carOwner'")
        if (!isWagonNrZero) {
            val trimmedOwner = carOwner.trim()
            timber.log.Timber.d("DEBUG onValidate - trimmedOwner: '$trimmedOwner'")
            timber.log.Timber.d("DEBUG onValidate - substringBefore('-'): '${trimmedOwner.substringBefore("-")}', length: ${trimmedOwner.substringBefore("-").length}")
            timber.log.Timber.d("DEBUG onValidate - substringAfter('-'): '${trimmedOwner.substringAfter("-")}', length: ${trimmedOwner.substringAfter("-").length}")
            if (trimmedOwner.substringAfter("-").length < 1) {
                timber.log.Timber.d("DEBUG onValidate - FAILED: substringAfter is empty")
                return context.getString(R.string.wagon_error_car_owner_required)
            }
            if (trimmedOwner.substringBefore("-").length < 1) {
                timber.log.Timber.d("DEBUG onValidate - FAILED: substringBefore is empty")
                return context.getString(R.string.wagon_error_car_owner_required)
            }
        }
        if (selectedErrorCode == null) {
            timber.log.Timber.d("DEBUG onValidate - FAILED: selectedErrorCode is null")
            return context.getString(R.string.wagon_error_error_code_required)
        }
        timber.log.Timber.d("DEBUG onValidate - PASSED")
        return null
    }

    fun onTriggerValidation() {
        timber.log.Timber.d("DEBUG onTriggerValidation - carOwner: '$carOwner', selectedErrorCode: $selectedErrorCode")
        val errorMsg = onValidate()
        timber.log.Timber.d("DEBUG onTriggerValidation - errorMsg: $errorMsg")
        validationError = errorMsg
        showErrors = errorMsg != null
        timber.log.Timber.d("DEBUG onTriggerValidation - showErrors set to: $showErrors")
    }
    //possible better solution:
/*
    fun onValidate(): String? {
        // Matches: non-empty text + hyphen + non-empty text
        val regex = Regex(".+-.+")

        return if (carOwner.trim().matches(regex)) {
            null
        } else {
            context.getString(R.string.wagon_error_car_owner_required)
        }
    }
*/

    fun resetForm() {
        // Keep carOwner value - don't reset to currentWagon.vkm (which might be empty)
        // This allows user to continue adding more errors with the same VKM
        wagonUn = currentWagon!!.unoGs
        comments = ""
        selectedErrorCode = null
        editingIndex = null
        showErrors = false
        validationError = null
    }

    fun onSaveError(entry: WagonErrorEntryState) {
        val errorMsg = onValidate()
        validationError = errorMsg
        showErrors = errorMsg != null
        if (errorMsg == null) {
            if (editingIndex != null) {
                // Update existing entry
                viewModel.updateWagonError(editingIndex!!, entry)
            } else {
                // Add new entry
                viewModel.addWagonError(entry)
            }
            resetForm()
        }
    }

    fun onCancelEdit() {
        resetForm()
    }

    fun onDeleteError(index: Int) {
        if (index in currentWagon!!.errors.indices) {
            val entry = currentWagon!!.errors[index]

            workingEntry = entry
            showDeleteDialog = true

        }
    }
    
    fun onEditEntry(index: Int) {
        if (index in currentWagon!!.errors.indices) {
            val entry = currentWagon!!.errors[index]
            // Fill the fields of forms with actual data
            comments = entry.comments
            wagonUn = entry.wagonUn
            selectedErrorCode = entry.errorCode
            carOwner = entry.carOwner
            // Track which entry we're editing (do NOT delete)
            editingIndex = index
        }
    }

    // ---------- UI ----------

    //DELETE DIALOG
    BasicDialog(
        visible = showDeleteDialog,
        onDismiss = { showDeleteDialog = false },
        title = stringResource(R.string.dialog_delete_wagon_error_entry),
        text = workingEntry?.let {
            stringResource(R.string.dialog_delete_wagon_error_entry_message, it.errorCode.code)
        } ?: "Error: No train selected",
        confirmText = stringResource(R.string.delete),
        cancelText = stringResource(R.string.cancel),
        onConfirm = {
            showDeleteDialog = false
            workingEntry?.let { viewModel.removeWagonError(it) }
        },
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        // Debug: log carOwner value being passed to form
        timber.log.Timber.d("DEBUG WagonErrorForm render - carOwner: '$carOwner', showErrors: $showErrors")
        
        WagonErrorForm(
            carOwner = carOwner,
            onCarOwnerChange = { 
                timber.log.Timber.d("DEBUG onCarOwnerChange called with: '$it'")
                carOwner = it 
            },
            wagonUn = wagonUn,//currentWagon!!.unoGs,
            selectedErrorCode = selectedErrorCode,
            onSelectedErrorCodeChange = { selectedErrorCode = it },
            comments = comments,
            onCommentsChange = { comments = it },
            showErrors = showErrors,
            validationError = validationError,
            errorCodeOptions = errorCodeOptions,
            isEditing = editingIndex != null,
            isWagonNrZero = isWagonNrZero,
            onAddEntry = ::onSaveError,
            onCancel = ::onCancelEdit,
            onSave = ::onTriggerValidation,
        )
        Spacer(modifier = Modifier.height(16.dp))

        WagonErrorList(
            entries = currentWagon!!.errors,
            editingIndex = editingIndex,
            onEditEntryAtIndex = ::onEditEntry,
            onDeleteEntryAtIndex = ::onDeleteError,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )
    }
}

@Preview(
    showBackground = true,
    widthDp = 1200,
    heightDp = 500,
    name = "Wagon Error Screen",
)
@Composable
private fun WagonErrorScreenPreview() {
    BAVTrainAuditTheme {
       // WagonErrorScreen()
    }
}