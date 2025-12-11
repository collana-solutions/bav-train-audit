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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.ui.screens.wagonerrors.composables.*
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonErrorCodeState
import ch.collanasolutions.bavtrainaudit.ui.state.data.WagonErrorEntryState
import ch.collanasolutions.bavtrainaudit.ui.state.viewmodels.MainViewModel
import ch.collanasolutions.bavtrainaudit.ui.theme.BAVTrainAuditTheme
import org.koin.compose.koinInject

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun WagonErrorScreen(
    onNavigate: (String) -> Unit = {},
    viewModel: MainViewModel = koinInject(),
) {
    // ---------- VARIABLES ----------

    // From ViewModel
    val errorCodeOptions by viewModel.errorCodes.collectAsState()
    val currentWagon by viewModel.selectedWagon.collectAsState()

    val context = LocalContext.current

    // Clean Form fields
    var carOwner by remember { mutableStateOf("Hardcoded User") } // TODO where this come from?
    var comments by remember { mutableStateOf("") }
    var selectedErrorCode by remember { mutableStateOf<WagonErrorCodeState?>(null) }

    // Validation state
    var showErrors by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    // ---------- ACTIONS ----------

    fun onValidate(): String? {
        if (carOwner.isBlank()) {
            return context.getString(R.string.wagon_error_car_owner_required)
        }
        return null
    }

    fun onAddError(entry: WagonErrorEntryState) {
        val errorMsg = onValidate()
        validationError = errorMsg
        showErrors = errorMsg != null
        if (errorMsg == null) {
            viewModel.addWagonError(entry)
        }
    }

    fun onDeleteError(index: Int) {
        if (index in currentWagon!!.errors.indices) {
            val entry = currentWagon!!.errors[index]
            viewModel.removeWagonError(entry)
        }
    }

    // ---------- UI ----------

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        WagonErrorForm(
            carOwner = carOwner,
            onCarOwnerChange = { carOwner = it },
            wagonUn = currentWagon!!.unoGs,
            selectedErrorCode = selectedErrorCode,
            onSelectedErrorCodeChange = { selectedErrorCode = it },
            comments = comments,
            onCommentsChange = { comments = it },
            showErrors = showErrors,
            validationError = validationError,
            errorCodeOptions = errorCodeOptions,
            onAddEntry = ::onAddError,
        )
        Spacer(modifier = Modifier.height(16.dp))

        WagonErrorList(
            entries = currentWagon!!.errors,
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
        WagonErrorScreen()
    }
}