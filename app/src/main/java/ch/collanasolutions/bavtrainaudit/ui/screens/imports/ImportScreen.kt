package ch.collanasolutions.bavtrainaudit.ui.screens.imports

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ch.collanasolutions.bavtrainaudit.BuildConfig
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.ui.common.dialog.BasicDialog
import ch.collanasolutions.bavtrainaudit.ui.common.form.CustomField
import ch.collanasolutions.bavtrainaudit.ui.common.form.FormField
import ch.collanasolutions.bavtrainaudit.ui.state.data.ImportFileItem
import ch.collanasolutions.bavtrainaudit.ui.state.data.ImportUiState
import ch.collanasolutions.bavtrainaudit.ui.state.viewmodels.ImportViewModel
import ch.collanasolutions.bavtrainaudit.ui.state.viewmodels.MainViewModel
import ch.collanasolutions.bavtrainaudit.utils.PreferencesManager
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.*

/**
 * Data class representing an import file item
 */


/**
 * Import Screen with grid layout for multiple file uploads
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportScreen(
    viewModel: ImportViewModel = org.koin.androidx.compose.koinViewModel(),
    mainViewModel: MainViewModel = org.koin.androidx.compose.koinViewModel(),
    onNavigateBack: () -> Unit = {},

    ) {
    val context = LocalContext.current
    val preferencesManager = remember { PreferencesManager(context) }
    Timber.d("ImportScreen using MainViewModel instance: ${System.identityHashCode(mainViewModel)}")
    val uiStateImport by viewModel.uiStateImport.collectAsState()
    
    // Collect last import metadata for each type
    val lastImportErrorCatalogue by viewModel.lastImportErrorCatalogue.collectAsState(initial = null)
    val lastImportTrainlist by viewModel.lastImportTrainlist.collectAsState(initial = null)
    val lastImportTrainStation by viewModel.lastImportTrainStation.collectAsState(initial = null)
    val lastImportAuditor by viewModel.lastImportAuditor.collectAsState(initial = null)
    val lastImportTrainBorderStation by viewModel.lastImportTrainBorderStation.collectAsState(initial = null)
    val lastImportEvu by viewModel.lastImportEvu.collectAsState(initial = null)
    val lastImportMeasures by viewModel.lastImportMeasures.collectAsState(initial = null)
    
    // Import items with dynamic last import dates from metadata
    val importItems = listOf(
        ImportFileItem(
            id = "trainlist",
            displayName = stringResource(R.string.import_trainlist),
            fileExtension = ".CSV",
            lastImportDate = lastImportTrainlist?.lastImportTimestamp?.let { Date(it) },
            hasError = false
        ),
        ImportFileItem(
            id = "fehlercodes",
            displayName = stringResource(R.string.import_fehlercodes),
            fileExtension = ".CSV",
            lastImportDate = lastImportErrorCatalogue?.lastImportTimestamp?.let { Date(it) },
            hasError = false
        ),
        ImportFileItem(
            id = "evu",
            displayName = stringResource(R.string.import_evu),
            fileExtension = ".CSV",
            lastImportDate = lastImportEvu?.lastImportTimestamp?.let { Date(it) },
            hasError = false
        ),
        ImportFileItem(
            id = "auditoren",
            displayName = stringResource(R.string.import_auditoren),
            fileExtension = ".CSV",
            lastImportDate = lastImportAuditor?.lastImportTimestamp?.let { Date(it) },
            hasError = false
        ),
        ImportFileItem(
            id = "train_border_station",
            displayName = stringResource(R.string.import_grenzbahnhoefe),
            fileExtension = ".CSV",
            lastImportDate = lastImportTrainBorderStation?.lastImportTimestamp?.let { Date(it) },
            hasError = false
        ),
        ImportFileItem(
            id = "train_station",
            displayName = stringResource(R.string.import_bahnhoefe),
            fileExtension = ".CSV",
            lastImportDate = lastImportTrainStation?.lastImportTimestamp?.let { Date(it) },
            hasError = false
        ),
        ImportFileItem(
            id = "massnahmen",
            displayName = stringResource(R.string.import_massnahmen),
            fileExtension = ".CSV",
            lastImportDate = lastImportMeasures?.lastImportTimestamp?.let { Date(it) },
            hasError = false
        )
    )
    
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var currentImportItem by remember { mutableStateOf<ImportFileItem?>(null) }
    var emailBCCvalue by remember { mutableStateOf(preferencesManager.getEmailBCC()) }
    var isEditingEmailBCC by remember { mutableStateOf(false) }
    var isEmailBCCHidden by remember { mutableStateOf(preferencesManager.isEmailBCCHidden()) }
    var showHideEmailConfirmDialog by remember { mutableStateOf(false) }
    
    // Show loading/success/error dialog based on import state
    LaunchedEffect(uiStateImport) {
        when (val state = uiStateImport) {
            is ImportUiState.Error -> {
                errorMessage = state.message
                currentImportItem = null
            }
            is ImportUiState.Success -> {
                // Capture the import type before clearing currentImportItem
                val importType = currentImportItem?.id
                Timber.d("Import success for type: $importType")
                currentImportItem = null
                
                // Reload only the specific form option that was imported
                importType?.let {
                    Timber.d("Calling reloadFormOption for: $it")
                    mainViewModel.reloadFormOption(it)
                }
            }
            else -> {}
        }
    }
    
    Column(
        modifier = Modifier
            .padding(all = 10.dp)
            .padding(24.dp)
            .background(MaterialTheme.colorScheme.primaryContainer)
    ) {
        // Grid of import items
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(36.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(importItems) { item ->
                ImportFileCard(
                    item = item,
                    buttonColor = if (item.id == "trainlist") Color(0xFF4CAF50) else Color.Unspecified,
                    onFileSelected = { uri ->
                        // Handle file selection based on item type
                        when (item.id) {
                            "fehlercodes" -> {
                                try {
                                    // Copy file to cache directory for processing
                                    val inputStream = context.contentResolver.openInputStream(uri)
                                    val tempFile = java.io.File(context.cacheDir, "temp_fehlercodes.csv")
                                    
                                    inputStream?.use { input ->
                                        tempFile.outputStream().use { output ->
                                            input.copyTo(output)
                                        }
                                    }
                                    
                                    // Start import
                                    currentImportItem = item
                                    viewModel.importErrorCatalogue(tempFile).apply {
                                        /// TODO UPDATE MAIN VIEW MODEL TO NOTIFY ERROR CATALOGUE NEEDS TO BE RELOADED
                                    }
                                } catch (e: Exception) {
                                    errorMessage = context.getString(R.string.import_error_loading_file, e.message)
                                }
                            }
                            "trainlist" -> {
                                try {
                                    // Copy file to cache directory for processing
                                    val inputStream = context.contentResolver.openInputStream(uri)
                                    val tempFile = java.io.File(context.cacheDir, "temp_trainlist.csv")
                                    
                                    inputStream?.use { input ->
                                        tempFile.outputStream().use { output ->
                                            input.copyTo(output)
                                        }
                                    }
                                    
                                    // Start import
                                    currentImportItem = item
                                    viewModel.importTrainlist(tempFile)
                                } catch (e: Exception) {
                                    errorMessage = context.getString(R.string.import_error_loading_file, e.message)
                                }
                            }
                            "train_station" -> {
                                try {
                                    // Copy file to cache directory for processing
                                    val inputStream = context.contentResolver.openInputStream(uri)
                                    val tempFile = java.io.File(context.cacheDir, "temp_train_station.csv")
                                    
                                    inputStream?.use { input ->
                                        tempFile.outputStream().use { output ->
                                            input.copyTo(output)
                                        }
                                    }
                                    
                                    // Start import
                                    currentImportItem = item
                                    viewModel.importTrainStation(tempFile)
                                } catch (e: Exception) {
                                    errorMessage = context.getString(R.string.import_error_loading_file, e.message)
                                }
                            }
                            "auditoren" -> {
                                try {
                                    // Copy file to cache directory for processing
                                    val inputStream = context.contentResolver.openInputStream(uri)
                                    val tempFile = java.io.File(context.cacheDir, "temp_auditoren.csv")
                                    
                                    inputStream?.use { input ->
                                        tempFile.outputStream().use { output ->
                                            input.copyTo(output)
                                        }
                                    }
                                    
                                    // Start import
                                    currentImportItem = item
                                    viewModel.importAuditor(tempFile)
                                } catch (e: Exception) {
                                    errorMessage = context.getString(R.string.import_error_loading_file, e.message)
                                }
                            }
                            "train_border_station" -> {
                                try {
                                    // Copy file to cache directory for processing
                                    val inputStream = context.contentResolver.openInputStream(uri)
                                    val tempFile = java.io.File(context.cacheDir, "temp_train_border_station.csv")
                                    
                                    inputStream?.use { input ->
                                        tempFile.outputStream().use { output ->
                                            input.copyTo(output)
                                        }
                                    }
                                    
                                    // Start import
                                    currentImportItem = item
                                    viewModel.importTrainBorderStation(tempFile)
                                } catch (e: Exception) {
                                    errorMessage = context.getString(R.string.import_error_loading_file, e.message)
                                }
                            }
                            "evu" -> {
                                try {
                                    // Copy file to cache directory for processing
                                    val inputStream = context.contentResolver.openInputStream(uri)
                                    val tempFile = java.io.File(context.cacheDir, "temp_evu.csv")
                                    
                                    inputStream?.use { input ->
                                        tempFile.outputStream().use { output ->
                                            input.copyTo(output)
                                        }
                                    }
                                    
                                    // Start import
                                    currentImportItem = item
                                    viewModel.importEvu(tempFile)
                                } catch (e: Exception) {
                                    errorMessage = context.getString(R.string.import_error_loading_file, e.message)
                                }
                            }
                            "massnahmen" -> {
                                try {
                                    // Copy file to cache directory for processing
                                    val inputStream = context.contentResolver.openInputStream(uri)
                                    val tempFile = java.io.File(context.cacheDir, "temp_massnahmen.csv")
                                    
                                    inputStream?.use { input ->
                                        tempFile.outputStream().use { output ->
                                            input.copyTo(output)
                                        }
                                    }
                                    
                                    // Start import
                                    currentImportItem = item
                                    viewModel.importMeasures(tempFile)
                                } catch (e: Exception) {
                                    errorMessage = context.getString(R.string.import_error_loading_file, e.message)
                                }
                            }
                            else -> {
                                // Handle other import types here
                                errorMessage = context.getString(R.string.import_error_not_implemented, item.displayName)
                            }
                        }
                    },
                    onError = { error ->
                        errorMessage = error
                    },
                    isLoading = currentImportItem?.id == item.id && uiStateImport is ImportUiState.Loading
                )
            }
        }

        // Custom text field with edit icon - only show if not hidden
        if (!isEmailBCCHidden) {
            Row(
                modifier = Modifier
                    .width(700.dp)
                    .padding(horizontal = 10.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CustomField(
                    field = FormField.Text(
                        key = "emailBCC",
                        label = stringResource(R.string.import_email_bcc_label),
                        value = emailBCCvalue,
                        enabled = isEditingEmailBCC,
                        required = false,
                        showError = false,
                        maxWidth = 600.dp,
                        outsideLabel = true
                    ),
                    onValueChange = { emailBCCvalue = it },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            isEditingEmailBCC = false
                            preferencesManager.saveEmailBCC(emailBCCvalue)
                        }
                    ),
                    modifier = Modifier.weight(1f)
                )
                
                // Edit icon button
                IconButton(
                    onClick = {
                        if (isEditingEmailBCC) {
                            // Save when toggling from edit mode to view mode
                            preferencesManager.saveEmailBCC(emailBCCvalue)
                        }
                        isEditingEmailBCC = !isEditingEmailBCC
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = if (isEditingEmailBCC) "Save" else "Edit",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                
                // SAVE button to permanently hide the email field
                OutlinedButton(
                    onClick = { showHideEmailConfirmDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFFDC0018)
                    ),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        width = 1.dp,
                        brush = SolidColor(Color(0xFFDC0018))
                    ),
                    shape = RectangleShape,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.save).uppercase(),
                        fontSize = 14.sp
                    )
                }
            }
        }
        
        // Confirmation dialog for hiding email field
        BasicDialog(
            visible = showHideEmailConfirmDialog,
            onDismiss = { showHideEmailConfirmDialog = false },
            title = stringResource(R.string.import_hide_field_title),
            text = stringResource(R.string.import_hide_field_message),
            icon = Icons.Default.Save,
            confirmText = stringResource(R.string.import_hide_field_confirm),
            cancelText = stringResource(R.string.cancel),
            onConfirm = {
                preferencesManager.setEmailBCCHidden(true)
                isEmailBCCHidden = true
            },
            onCancel = { showHideEmailConfirmDialog = false }
        )

        // Status messages at bottom
        when (val state = uiStateImport) {
            is ImportUiState.Loading -> {
                LoadingSnackbar(
                    message = state.message,
                    progress = state.progress
                )
            }
            is ImportUiState.Success -> {
                SuccessSnackbar(
                    message = state.message,
                    onDismiss = { viewModel.resetState() }
                )
            }
            else -> {
                // Error snackbar at bottom
                errorMessage?.let { message ->
                    ErrorSnackbar(
                        message = message,
                        onDismiss = { errorMessage = null }
                    )
                }
            }
        }

        // Version info at bottom
        Text(
            text = "v${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp, end = 12.dp, bottom = 2.dp),
            textAlign = TextAlign.End
        )
    }
}

/**
 * Reusable composable for each import file card
 */
@Composable
fun ImportFileCard(
    item: ImportFileItem,
    onFileSelected: (Uri) -> Unit,
    onError: (String) -> Unit,
    isLoading: Boolean = false,
    buttonColor: Color = Color.Unspecified,
    modifier: Modifier = Modifier
) {
    val effectiveButtonColor = if (buttonColor == Color.Unspecified) {
        MaterialTheme.colorScheme.error
    } else {
        buttonColor
    }
    val context = LocalContext.current
    
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedUri ->
            // Get file name and extension
            val fileName = context.contentResolver.query(
                selectedUri, null, null, null, null
            )?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                cursor.moveToFirst()
                cursor.getString(nameIndex)
            } ?: ""
            
            // Check if file extension matches expected type
            val fileExtension = fileName.substringAfterLast('.', "")
            val expectedExtension = item.fileExtension.trim('.').lowercase()
            
            if (fileExtension.lowercase() != expectedExtension) {
                onError(context.getString(R.string.import_error_invalid_format, expectedExtension))
            } else {
                onFileSelected(selectedUri)
            }
        }
    }
    
    val dateFormat = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.GERMAN) }
    
    Row(
        modifier = modifier.fillMaxWidth().padding(10.dp),
        //modifier = modifier.width(50.dp).padding(top = 10.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Upload button
        OutlinedButton(
            onClick = { 
                if (!isLoading) {
                    // Use */* for CSV to allow selection on all devices
                    // Some devices don't recognize text/csv properly
                    val mimeType = when (item.fileExtension.lowercase()) {
                        ".csv" -> "*/*"
                        ".pdf" -> "application/pdf"
                        else -> "*/*"
                    }
                    launcher.launch(mimeType)
                }
            },
            enabled = !isLoading,
            modifier = Modifier.weight(0.7f),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = effectiveButtonColor
            ),
            border = ButtonDefaults.outlinedButtonBorder.copy(
                width = 1.dp,
                brush = SolidColor(effectiveButtonColor)
            ),
            shape = RectangleShape
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Upload,
                        contentDescription = stringResource(R.string.content_description_upload),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = item.displayName,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = item.fileExtension,
                    style = MaterialTheme.typography.bodySmall,
                    //color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                // Error indicator
                if (item.hasError) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Error",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        
        // Last import info
        item.lastImportDate?.let { date ->
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.import_last_successful),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = dateFormat.format(date),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

/**
 * Loading snackbar component
 */
@Composable
fun LoadingSnackbar(
    message: String,
    progress: Float,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = MaterialTheme.shapes.small
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 3.dp
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Success snackbar component
 */
@Composable
fun SuccessSnackbar(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        color = Color(0xFF4CAF50),
        shape = MaterialTheme.shapes.small
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = stringResource(R.string.content_description_success),
                    tint = Color.White
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.content_description_dismiss),
                    tint = Color.White
                )
            }
        }
    }
}

/**
 * Error snackbar component at the bottom
 */
@Composable
fun ErrorSnackbar(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        shape = MaterialTheme.shapes.small
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Error",
                    tint = MaterialTheme.colorScheme.error
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.content_description_dismiss),
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}
