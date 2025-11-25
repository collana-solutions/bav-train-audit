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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.*

/**
 * Data class representing an import file item
 */
data class ImportFileItem(
    val id: String,
    val displayName: String,
    val fileExtension: String,
    val lastImportDate: Date?,
    val hasError: Boolean = false
)

/**
 * Import Screen with grid layout for multiple file uploads
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportScreen3(
    onNavigateBack: () -> Unit = {},

) {
    val context = LocalContext.current
    
    // Sample data for import items
    val importItems = remember {
        listOf(
            ImportFileItem(
                id = "zugliste",
                displayName = "Zugliste",
                fileExtension = ".CSV",
                lastImportDate = Date(1729494000000), // 21.10.2025 08:59
                hasError = false
            ),
            ImportFileItem(
                id = "fehlercodes",
                displayName = "Fehlercodes",
                fileExtension = ".CSV",
                lastImportDate = Date(1729494000000), // 21.10.2025 08:59
                hasError = false
            ),
            ImportFileItem(
                id = "evu",
                displayName = "EVU",
                fileExtension = ".CSV",
                lastImportDate = Date(1729413600000), // 20.10.2025 10:01
                hasError = false
            ),
            ImportFileItem(
                id = "auditoren",
                displayName = "Auditoren",
                fileExtension = ".CSV",
                lastImportDate = Date(1729494000000), // 21.10.2025 08:59
                hasError = true
            ),
            ImportFileItem(
                id = "grenzbahnhofe",
                displayName = "Grenzbahnhöfe",
                fileExtension = ".CSV",
                lastImportDate = Date(1729494000000), // 21.10.2025 08:59
                hasError = false
            ),
            ImportFileItem(
                id = "bahnhofe",
                displayName = "Bahnhöfe",
                fileExtension = ".CSV",
                lastImportDate = Date(1727773440000), // 01.10.2025 08:44
                hasError = false
            )
        )
    }
    
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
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
            verticalArrangement = Arrangement.spacedBy(26.dp),
            modifier = Modifier.weight(0.8f)
        ) {
            items(importItems) { item ->
                ImportFileCard(
                    item = item,
                    onFileSelected = { uri ->
                        // Handle file selection
                    },
                    onError = { error ->
                        errorMessage = error
                    }
                )
            }
        }

        // Error snackbar at bottom
        errorMessage?.let { message ->
            ErrorSnackbar(
                message = message,
                onDismiss = { errorMessage = null }
            )
        }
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
    modifier: Modifier = Modifier
) {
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
                onError("Ungültiges Dateiformat. Bitte laden Sie eine $expectedExtension-Datei hoch.")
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
                val mimeType = when (item.fileExtension.lowercase()) {
                    ".csv" -> "text/csv"
                    ".pdf" -> "application/pdf"
                    else -> "*/*"
                }
                launcher.launch(mimeType)
            },
            modifier = Modifier.weight(0.7f),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.error
            ),
            border = ButtonDefaults.outlinedButtonBorder.copy(
                width = 1.dp,
                brush = SolidColor(MaterialTheme.colorScheme.error)
            ),
            shape = RectangleShape
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Upload,
                    contentDescription = "Upload",
                    modifier = Modifier.size(20.dp)
                )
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
                    text = "Letzter erfolgreicher Import",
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
            .padding(vertical = 16.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        shape = MaterialTheme.shapes.small
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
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
                    contentDescription = "Dismiss",
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}
