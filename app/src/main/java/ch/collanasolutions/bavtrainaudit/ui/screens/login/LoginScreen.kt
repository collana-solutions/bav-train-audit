package ch.collanasolutions.bavtrainaudit.ui.screens.login

import ch.collanasolutions.bavtrainaudit.ui.common.LogoInfo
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ch.collanasolutions.bavtrainaudit.ui.common.CustomButton
import ch.collanasolutions.bavtrainaudit.ui.common.LoadingOverlay
import ch.collanasolutions.bavtrainaudit.ui.navigation.Routes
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
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var isSuccess by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    // Border colors for text fields - TODO: We should create our CustomField for the whole app
    val defaultBorderColor = MaterialTheme.colorScheme.outline
    val errorBorderColor = MaterialTheme.colorScheme.error

    val currentBorderColor = when {
        showError -> errorBorderColor
        isSuccess -> defaultBorderColor
        else -> defaultBorderColor
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        disabledTextColor = Color.Black.copy(alpha = 0.6f),
        focusedTextColor = Color.Black,
        focusedLabelColor = Color.Black,
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        disabledContainerColor = Color.Transparent,
        errorContainerColor = Color.Transparent,
        cursorColor = Color.Black,
        focusedBorderColor = currentBorderColor,
        unfocusedBorderColor = currentBorderColor,
        disabledBorderColor = currentBorderColor,
        errorBorderColor = errorBorderColor,
    )

    /**
    Check user credentials while showing LoadingOverlay (3s)
     */
    val authenticate: () -> Unit = {
        // Ensure keyboard hide and focus cleared
        keyboardController?.hide()
        focusManager.clearFocus(true)

        // Reset previous states when user triggers authentication
        showError = false
        isSuccess = false

        // Check user-password with delay to mitigate brute-force attacks
        if (!isLoading) {
            scope.launch {
                isLoading = true
                delay(3000)
                if (username == VALID_USERNAME && password == VALID_PASSWORD) {
                    isSuccess = true
                    onNavigate(Routes.HOME)
                } else {
                    showError = true
                }
                isLoading = false
            }
        }
    }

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

            // Login Box
            Card(
                modifier = Modifier.widthIn(max = 500.dp), colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ), elevation = CardDefaults.cardElevation(
                    defaultElevation = 8.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Login",
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(32.dp))

                    // User Input
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Username") },
                        singleLine = true,
                        isError = showError,
                        colors = textFieldColors,
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) })
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Password Input
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        singleLine = true,
                        isError = showError,
                        visualTransformation = PasswordVisualTransformation(),
                        colors = textFieldColors,
                        modifier = Modifier.fillMaxWidth(),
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
                                text = "Invalid username or password",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))

                    // Login Button
                    CustomButton(
                        enabled = !isLoading,
                        onClick = { authenticate() },
                    ) {
                        Text(
                            text = "Login", style = MaterialTheme.typography.titleMedium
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
    showBackground = true, widthDp = 400, heightDp = 300, name = "Login Screen"
)
@Composable
fun LoginScreenPreview() {
    BAVTrainAuditTheme {
        LoginScreen()
    }
}