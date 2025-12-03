package ch.collanasolutions.bavtrainaudit.ui.screens.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ch.collanasolutions.bavtrainaudit.R
import ch.collanasolutions.bavtrainaudit.ui.common.CustomButton
import ch.collanasolutions.bavtrainaudit.ui.common.LoadingOverlay
import ch.collanasolutions.bavtrainaudit.ui.common.LogoInfo
import ch.collanasolutions.bavtrainaudit.ui.common.form.CustomField
import ch.collanasolutions.bavtrainaudit.ui.common.form.FormField
import ch.collanasolutions.bavtrainaudit.ui.navigation.RoutesNav
import ch.collanasolutions.bavtrainaudit.ui.theme.BAVTrainAuditTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val VALID_USERNAME = "user"
private const val VALID_PASSWORD = "pass"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onNavigate: (String) -> Unit = {}
) {
    // ---------- VARIABLES ----------

    // Form state
    var username by remember { mutableStateOf("user") }
    var password by remember { mutableStateOf("pass") }
    var showError by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    // Helpers
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    // ---------- ACTIONS ----------

    fun authenticate() {
        if (isLoading) return

        // Reset focus and error state
        keyboardController?.hide()
        focusManager.clearFocus(force = true)
        showError = false

        // Fake async login with delay
        scope.launch {
            isLoading = true
            delay(3000)
            if (username == VALID_USERNAME && password == VALID_PASSWORD) {
                onNavigate(RoutesNav.TrainsOverview.name)
            } else {
                showError = true
            }
            isLoading = false
        }
    }

    // ---------- UI ----------

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF2F2F2))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LogoInfo()
            Spacer(modifier = Modifier.height(24.dp))

            // Login card
            Card(
                modifier = Modifier.widthIn(max = 500.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 8.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.login_title),
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(32.dp))

                    // Username
                    CustomField(
                        field = FormField.Text(
                            key = "username",
                            label = stringResource(R.string.login_username_label),
                            value = username,
                            enabled = true,
                            required = true,
                            showError = showError,
                            maxWidth = 400.dp,
                        ),
                        onValueChange = { username = it },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Next) },
                        ),
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Password
                    CustomField(
                        field = FormField.Text(
                            key = "password",
                            label = stringResource(R.string.login_password_label),
                            value = password,
                            isPassword = true,
                            enabled = true,
                            required = true,
                            showError = showError,
                            maxWidth = 400.dp,
                        ),
                        onValueChange = { password = it },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { authenticate() })
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Error label
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(20.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (showError) {
                            Text(
                                text = stringResource(
                                    R.string.login_error_invalid_credentials
                                ),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))

                    // Login button
                    CustomButton(
                        enabled = !isLoading,
                        onClick = { authenticate() },
                    ) {
                        Text(
                            text = stringResource(R.string.login_button),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(50.dp))
        }
        LoadingOverlay(isVisible = isLoading)
    }
}

@Preview(
    showBackground = true,
    widthDp = 400,
    heightDp = 600,
    name = "Login Screen"
)
@Composable
fun LoginScreenPreview() {
    BAVTrainAuditTheme {
        LoginScreen()
    }
}