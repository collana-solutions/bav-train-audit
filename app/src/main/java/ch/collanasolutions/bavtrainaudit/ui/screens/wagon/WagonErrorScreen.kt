package ch.collanasolutions.bavtrainaudit.ui.screens.wagon

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ch.collanasolutions.bavtrainaudit.ui.theme.BAVTrainAuditTheme


@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun WagonErrorScreen(
    onNavigate: (String) -> Unit = {},
) {
    var formState by remember { mutableStateOf(WagonErrorScreenState(wagonUn = "33/1170")) }
    var errorEntries by remember { mutableStateOf<List<WagonErrorEntry>>(emptyList()) }
    var showErrors by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    // Dummy error codes (replace with backend data)
    val errorCodeOptions = listOf(
        WagonErrorCode(
            code = "3.4.2",
            type = "BRAKE",
            description = "Brake broken – insufficient braking performance detected during functional test on gradient section.",
        ),
        WagonErrorCode(
            code = "2.1.1",
            type = "DOOR",
            description = "Door not locked – at least one side door remains partially open or cannot be secured in closed position.",
        ),
        WagonErrorCode(
            code = "4.3.5",
            type = "LOAD",
            description = "Load securing issue – cargo shifted or improperly lashed, not complying with current loading guidelines.",
        ),
        WagonErrorCode(
            code = "1.2.9",
            type = "RID",
            description = "UN number mismatch – identification on wagon does not match transport documentation or consists of conflicting data.",
        ),
        WagonErrorCode(
            code = "5.1.0",
            type = "LABEL",
            description = "Labeling missing or damaged – placards or orange plates are absent, unreadable or not fixed according to regulations.",
        ),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        WagonErrorForm(
            formState = formState,
            onFormChange = { formState = it },
            showErrors = showErrors,
            validationError = validationError,
            errorCodeOptions = errorCodeOptions,
            onAddEntry = { entry ->
                errorEntries = errorEntries + entry
            },
        )

        Spacer(modifier = Modifier.height(16.dp))

        WagonErrorList(
            entries = errorEntries,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            onDeleteEntryAtIndex = { index ->
                errorEntries = errorEntries.toMutableList().also { list ->
                    if (index in list.indices) {
                        list.removeAt(index)
                    }
                }
            },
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