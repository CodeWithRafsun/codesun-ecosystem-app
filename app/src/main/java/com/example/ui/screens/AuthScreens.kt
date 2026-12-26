package com.example.ui.screens

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.core.config.AppwriteConfig
import com.example.core.i18n.LocalAppStrings
import com.example.ui.components.CodeSunInlinePulse
import com.example.ui.components.EditorialCard
import com.example.ui.components.WordmarkLogo
import com.example.ui.theme.CodeSunThemeTokens
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusErrorSoft

private enum class AuthTab { SIGN_IN, SIGN_UP, RECOVERY }

@Composable
fun AuthScreen(
    isBusy: Boolean,
    errorMessage: String?,
    infoMessage: String?,
    onClearMessages: () -> Unit,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String, String) -> Unit,
    onRecover: (String) -> Unit,
    onOAuth: (ComponentActivity, String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val ext = CodeSunThemeTokens.colors
    val context = LocalContext.current
    val activity = context as? ComponentActivity

    var mode by remember { mutableStateOf(AuthTab.SIGN_IN) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("auth_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = strings.back,
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
            WordmarkLogo(compact = true)
            Spacer(modifier = Modifier.size(48.dp))
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = when (mode) {
                AuthTab.SIGN_IN -> "Sign in to\nCodeSun ID"
                AuthTab.SIGN_UP -> "Create your\nCodeSun ID"
                AuthTab.RECOVERY -> "Reset your\npassword"
            },
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Uses your existing Appwrite account shared with ${AppwriteConfig.WEBSITE_URL.removePrefix("https://")}.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Segmented toggle
        if (mode != AuthTab.RECOVERY) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp),
            ) {
                listOf(AuthTab.SIGN_IN to strings.signIn, AuthTab.SIGN_UP to strings.signUp).forEach { (tab, label) ->
                    val active = mode == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(CircleShape)
                            .background(if (active) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable {
                                mode = tab
                                onClearMessages()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }

        EditorialCard {
            if (mode == AuthTab.SIGN_UP) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; onClearMessages() },
                    label = { Text("Full Name") },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ext.emerald,
                        unfocusedBorderColor = ext.borderSubtle,
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("auth_name_input"),
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; onClearMessages() },
                label = { Text("Email Address") },
                leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ext.emerald,
                    unfocusedBorderColor = ext.borderSubtle,
                ),
                modifier = Modifier.fillMaxWidth().testTag("auth_email_input"),
            )

            if (mode != AuthTab.RECOVERY) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; onClearMessages() },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Toggle password visibility",
                            )
                        }
                    },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ext.emerald,
                        unfocusedBorderColor = ext.borderSubtle,
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("auth_password_input"),
                )
            }

            if (!errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(StatusErrorSoft)
                        .padding(12.dp),
                ) {
                    Text(errorMessage, style = MaterialTheme.typography.bodySmall, color = StatusError)
                }
            }

            if (!infoMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ext.emeraldSoft)
                        .padding(12.dp),
                ) {
                    Text(infoMessage, style = MaterialTheme.typography.bodySmall, color = ext.emerald)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = {
                    when (mode) {
                        AuthTab.SIGN_IN -> onSignIn(email, password)
                        AuthTab.SIGN_UP -> onSignUp(name, email, password)
                        AuthTab.RECOVERY -> onRecover(email)
                    }
                },
                enabled = !isBusy,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onBackground,
                    contentColor = MaterialTheme.colorScheme.background,
                ),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("auth_submit_button"),
            ) {
                if (isBusy) {
                    CodeSunInlinePulse(color = MaterialTheme.colorScheme.background)
                } else {
                    Text(
                        text = when (mode) {
                            AuthTab.SIGN_IN -> strings.signIn
                            AuthTab.SIGN_UP -> strings.signUp
                            AuthTab.RECOVERY -> "Send Recovery Link"
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.Center,
            ) {
                if (mode == AuthTab.SIGN_IN) {
                    TextButton(onClick = { mode = AuthTab.RECOVERY; onClearMessages() }) {
                        Text("Forgot password?", color = ext.emerald)
                    }
                } else if (mode == AuthTab.RECOVERY) {
                    TextButton(onClick = { mode = AuthTab.SIGN_IN; onClearMessages() }) {
                        Text("Back to Sign In", color = ext.emerald)
                    }
                }
            }
        }

        if (mode != AuthTab.RECOVERY && activity != null) {
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "OR CONTINUE WITH OAUTH",
                style = MaterialTheme.typography.labelSmall,
                color = ext.textTertiary,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                listOf("google" to "Google", "github" to "GitHub", "x" to "X").forEach { (id, label) ->
                    OutlinedButton(
                        onClick = { onOAuth(activity, id) },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("oauth_$id"),
                    ) {
                        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onBackground)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        TextButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            Text(
                strings.exploreAsGuest,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}
