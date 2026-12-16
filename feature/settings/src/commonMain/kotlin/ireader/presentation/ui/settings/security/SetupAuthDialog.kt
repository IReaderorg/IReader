package ireader.presentation.ui.settings.security

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import ireader.core.icons.Icons
import ireader.core.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import ireader.domain.models.security.AuthMethod
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.i18n.resources.*
import ireader.i18n.resources.Res
import ireader.i18n.localize

@Composable
fun SetupAuthDialog(
    authType: AuthMethod,
    onConfirm: (AuthMethod) -> Unit,
    onDismiss: () -> Unit,
    errorMessage: String? = null
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    var input by remember { mutableStateOf("") }
    var confirmInput by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    
    val isValid = when (authType) {
        is AuthMethod.PIN -> input.length in 4..6 && input.all { it.isDigit() } && input == confirmInput
        is AuthMethod.Password -> input.length >= 4 && input == confirmInput
        is AuthMethod.Biometric -> true
        is AuthMethod.None -> false
    }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = when (authType) {
                    is AuthMethod.PIN -> Icons.Default.Pin
                    is AuthMethod.Password -> Icons.Default.Password
                    is AuthMethod.Biometric -> Icons.Default.Fingerprint
                    is AuthMethod.None -> Icons.Default.Lock
                },
                contentDescription = null
            )
        },
        title = {
            Text(
                text = when (authType) {
                    is AuthMethod.PIN -> "Set up PIN"
                    is AuthMethod.Password -> "Set up Password"
                    is AuthMethod.Biometric -> "Enable Biometric"
                    is AuthMethod.None -> "App Lock"
                }
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (authType) {
                    is AuthMethod.PIN -> {
                        Text(
                            text = localizeHelper.localize(Res.string.enter_a_4_6_digit_pin_to_secure_your_app),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        
                        OutlinedTextField(
                            value = input,
                            onValueChange = { if (it.length <= 6 && it.all { char -> char.isDigit() }) input = it },
                            label = { Text(localizeHelper.localize(Res.string.pin_1)) },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.NumberPassword,
                                imeAction = ImeAction.Next
                            ),
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = if (showPassword) "Hide PIN" else "Show PIN"
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        OutlinedTextField(
                            value = confirmInput,
                            onValueChange = { if (it.length <= 6 && it.all { char -> char.isDigit() }) confirmInput = it },
                            label = { Text(localizeHelper.localize(Res.string.confirm_pin)) },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.NumberPassword,
                                imeAction = ImeAction.Done
                            ),
                            isError = confirmInput.isNotEmpty() && input != confirmInput,
                            supportingText = if (confirmInput.isNotEmpty() && input != confirmInput) {
                                { Text(
                                    localize(Res.string.pins_do_not_match), color = MaterialTheme.colorScheme.error) }
                            } else null,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    is AuthMethod.Password -> {
                        Text(
                            text = localizeHelper.localize(Res.string.enter_a_password_to_secure),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        
                        OutlinedTextField(
                            value = input,
                            onValueChange = { input = it },
                            label = { Text(localizeHelper.localize(Res.string.password)) },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Next
                            ),
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = if (showPassword) "Hide password" else "Show password"
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        OutlinedTextField(
                            value = confirmInput,
                            onValueChange = { confirmInput = it },
                            label = { Text(localizeHelper.localize(Res.string.confirm_password)) },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            isError = confirmInput.isNotEmpty() && input != confirmInput,
                            supportingText = if (confirmInput.isNotEmpty() && input != confirmInput) {
                                { Text(
                                    localize(Res.string.passwords_do_not_match),
                                    color = MaterialTheme.colorScheme.error) }
                            } else null,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    is AuthMethod.Biometric -> {
                        Text(
                            text = localizeHelper.localize(Res.string.use_your_fingerprint_or_face),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    is AuthMethod.None -> {
                        // Should not reach here
                    }
                }
                
                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val method = when (authType) {
                        is AuthMethod.PIN -> AuthMethod.PIN(input)
                        is AuthMethod.Password -> AuthMethod.Password(input)
                        is AuthMethod.Biometric -> AuthMethod.Biometric
                        is AuthMethod.None -> AuthMethod.None
                    }
                    onConfirm(method)
                },
                enabled = isValid
            ) {
                Text(localizeHelper.localize(Res.string.confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(localizeHelper.localize(Res.string.cancel))
            }
        }
    )
}
