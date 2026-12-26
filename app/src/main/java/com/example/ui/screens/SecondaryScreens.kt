package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Api
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.core.config.AppwriteConfig
import com.example.core.i18n.LocalAppStrings
import com.example.data.catalog.CodeSunCatalogData
import com.example.domain.model.Entitlements
import com.example.ui.MainUiState
import com.example.ui.components.CodeSunInlinePulse
import com.example.ui.components.CodeSunSkeletonCard
import com.example.ui.components.EditorialCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.components.WordmarkLogo
import com.example.ui.theme.BadgeGold
import com.example.ui.theme.BadgeGoldSoft
import com.example.ui.theme.CodeSunThemeTokens
import com.example.ui.theme.StatusError

@Composable
private fun SubScreenScaffold(
    title: String,
    showBack: Boolean = true,
    onBack: () -> Unit,
    content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit,
) {
    val strings = LocalAppStrings.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 100.dp, start = 20.dp, end = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (showBack) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(title, style = MaterialTheme.typography.headlineMedium)
            }
        }
        content()
    }
}

@Composable
fun NotificationsScreen(
    state: MainUiState,
    showBack: Boolean,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val strings = LocalAppStrings.current
    SubScreenScaffold(title = "Notifications", showBack = showBack, onBack = onBack) {
        if (state.notifications.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.NotificationsNone,
                    title = strings.noNotificationsTitle,
                    body = strings.noNotificationsBody,
                    actionLabel = "Notification Settings",
                    onAction = onOpenSettings,
                )
            }
        }
    }
}

@Composable
fun ServicesScreen(
    showBack: Boolean,
    onBack: () -> Unit,
) {
    val ext = CodeSunThemeTokens.colors
    SubScreenScaffold(title = "Engineering Services", showBack = showBack, onBack = onBack) {
        item {
            Text(
                text = "CodeSun's 8-step engineering workflow from codesunorg.vercel.app.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        items(CodeSunCatalogData.services) { svc ->
            EditorialCard(contentPadding = PaddingValues(16.dp)) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = svc.number,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.emerald,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ext.emeraldSoft)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                    Column {
                        Text(svc.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(svc.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun DeveloperConsoleScreen(
    state: MainUiState,
    onBack: () -> Unit,
    onOpenPlans: () -> Unit,
) {
    val ext = CodeSunThemeTokens.colors
    val uriHandler = LocalUriHandler.current
    val entitlements = state.user?.entitlements.orEmpty()
    val hasApi = Entitlements.API_ACCESS in entitlements
    val hasZip = Entitlements.SOURCE_ZIP_DOWNLOAD in entitlements

    SubScreenScaffold(title = "Developer Console", onBack = onBack) {
        item {
            EditorialCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.Api, contentDescription = null, tint = if (hasApi) ext.emerald else BadgeGold)
                    Text("Developer API Keys", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    StatusPill(
                        if (hasApi) "UNLOCKED" else "DEV++ ONLY",
                        if (hasApi) ext.emeraldSoft else BadgeGoldSoft,
                        if (hasApi) ext.emerald else BadgeGold,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "SHA-256 hashed credentials with scoped permissions and 10,000 monthly quota units. Managed securely on CodeSun Web.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (hasApi) runCatching { uriHandler.openUri("${AppwriteConfig.WEBSITE_URL}/account/api") }
                        else onOpenPlans()
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onBackground,
                        contentColor = MaterialTheme.colorScheme.background,
                    ),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Text(if (hasApi) "Open API Keys Portal" else "Upgrade for Dev++ Access")
                }
            }
        }
        item {
            EditorialCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.FolderZip, contentDescription = null, tint = if (hasZip) ext.emerald else BadgeGold)
                    Text("Source Code ZIPs", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    StatusPill(
                        if (hasZip) "UNLOCKED" else "PREMIUM+",
                        if (hasZip) ext.emeraldSoft else BadgeGoldSoft,
                        if (hasZip) ext.emerald else BadgeGold,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Authorized ZIP source package downloads require Premium+, Dev++, or active SunStudent Pro entitlement.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = {
                        if (hasZip) runCatching { uriHandler.openUri("${AppwriteConfig.WEBSITE_URL}/account/source-downloads") }
                        else onOpenPlans()
                    },
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Text(if (hasZip) "Open Source Downloads" else "View Eligible Plans")
                }
            }
        }
    }
}

@Composable
fun SecurityScreen(
    state: MainUiState,
    onBack: () -> Unit,
    onUpdatePassword: (String, String) -> Unit,
    onTerminateSession: (String) -> Unit,
    onSignInPrompt: () -> Unit,
) {
    val ext = CodeSunThemeTokens.colors
    var oldPwd by remember { mutableStateOf("") }
    var newPwd by remember { mutableStateOf("") }

    SubScreenScaffold(title = "Security", onBack = onBack) {
        if (state.user == null) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Security,
                    title = "Sign In to Manage Security",
                    body = "View active Appwrite sessions, update your password, and check account verification status.",
                    actionLabel = "Sign In",
                    onAction = onSignInPrompt,
                )
            }
        } else {
            item {
                EditorialCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = ext.emerald)
                        Text("Account Protection", style = MaterialTheme.typography.titleLarge)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Email Verification: ${if (state.user.emailVerified) "Verified" else "Pending"}", style = MaterialTheme.typography.bodyMedium)
                    Text("MFA / 2FA Status: ${if (state.user.mfaEnabled) "Enabled" else "Manage on Web"}", style = MaterialTheme.typography.bodyMedium)
                    Text("Passwords and session tokens are never stored in plain text or exposed in the UI.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            item {
                EditorialCard {
                    Text("Change Password", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = oldPwd,
                        onValueChange = { oldPwd = it },
                        label = { Text("Current Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = newPwd,
                        onValueChange = { newPwd = it },
                        label = { Text("New Password (8+ chars)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            onUpdatePassword(oldPwd, newPwd)
                            oldPwd = ""
                            newPwd = ""
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.onBackground,
                            contentColor = MaterialTheme.colorScheme.background,
                        ),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Text("Update Password")
                    }
                }
            }

            item {
                Text("ACTIVE APPWRITE SESSIONS", style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
            }
            if (state.isLoadingSessions) {
                item { CodeSunSkeletonCard() }
            } else if (state.sessions.isEmpty()) {
                item {
                    EditorialCard {
                        Text("No session details returned yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                items(state.sessions, key = { it.id }) { session ->
                    EditorialCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Devices, contentDescription = null, tint = ext.emerald)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${session.clientName} · ${session.osName}", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${session.provider.uppercase()} · ${session.countryName} · ${session.createdAt}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (session.isCurrent) {
                                StatusPill("CURRENT", ext.emeraldSoft, ext.emerald)
                            } else {
                                IconButton(onClick = { onTerminateSession(session.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Revoke session", tint = StatusError)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    SubScreenScaffold(title = "Privacy", onBack = onBack) {
        item {
            EditorialCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.PrivacyTip, contentDescription = null, tint = CodeSunThemeTokens.colors.emerald)
                    Text("Data & Security Model", style = MaterialTheme.typography.titleLarge)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "CodeSun Android connects directly to the official Appwrite backend using your authenticated session. No Appwrite server API keys or privileged secrets are embedded in this application.\n\nOnly non-sensitive preferences (theme, language, navigation bar order, font scale) are cached locally in Android DataStore.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedButton(
                    onClick = { runCatching { uriHandler.openUri("${AppwriteConfig.WEBSITE_URL}/legal") } },
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Read Official Privacy Policy")
                }
            }
        }
    }
}

@Composable
fun SupportScreen(onBack: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    SubScreenScaffold(title = "Help & Support", onBack = onBack) {
        item {
            EditorialCard {
                Text("Contact CodeSun", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Need assistance with your account, membership verification, or want to report a bug?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { runCatching { uriHandler.openUri("${AppwriteConfig.WEBSITE_URL}/contact") } },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onBackground,
                        contentColor = MaterialTheme.colorScheme.background,
                    ),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Text("Open Support Portal")
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { runCatching { uriHandler.openUri("mailto:${AppwriteConfig.SUPPORT_EMAIL}?subject=CodeSun%20Android%20Support") } },
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(AppwriteConfig.SUPPORT_EMAIL)
                }
            }
        }
    }
}

@Composable
fun AboutScreen(
    state: MainUiState,
    onPing: () -> Unit,
    onBack: () -> Unit,
) {
    val ext = CodeSunThemeTokens.colors
    val uriHandler = LocalUriHandler.current
    val ping = state.pingResult

    SubScreenScaffold(title = "About CodeSun", onBack = onBack) {
        item {
            EditorialCard {
                WordmarkLogo()
                Spacer(modifier = Modifier.height(10.dp))
                Text(AppwriteConfig.TAGLINE, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Independent technology ecosystem founded in ${AppwriteConfig.FOUNDED_YEAR} by ${AppwriteConfig.FOUNDER_NAME}. Based in ${AppwriteConfig.LOCATION}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(ext.emeraldSoft)
                        .clickable { runCatching { uriHandler.openUri(AppwriteConfig.WEBSITE_URL) } }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = ext.emerald, modifier = Modifier.size(15.dp))
                    Text(AppwriteConfig.WEBSITE_URL.removePrefix("https://"), style = MaterialTheme.typography.labelMedium, color = ext.emerald)
                }
            }
        }

        // Live Appwrite SDK Verification Control (client.ping() equivalent)
        item {
            EditorialCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(
                        imageVector = if (ping.success == true) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                        contentDescription = null,
                        tint = if (ping.success == true) ext.emerald else ext.textTertiary,
                    )
                    Text("Appwrite Backend Diagnostics", style = MaterialTheme.typography.titleLarge)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("Project: ${AppwriteConfig.PROJECT_NAME}", style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
                Text("Project ID: ${AppwriteConfig.PROJECT_ID}", style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
                Text("Endpoint: ${AppwriteConfig.ENDPOINT}", style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (ping.success == true) ext.emeraldSoft else ext.borderSubtle.copy(alpha = 0.35f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (ping.success == true) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ext.emerald, modifier = Modifier.size(16.dp))
                    }
                    Text(
                        text = ping.message,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (ping.success == true) ext.emerald else MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onPing,
                    enabled = !ping.isChecking,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onBackground,
                        contentColor = MaterialTheme.colorScheme.background,
                    ),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("appwrite_ping_button"),
                ) {
                    if (ping.isChecking) {
                        CodeSunInlinePulse(color = MaterialTheme.colorScheme.background)
                    } else {
                        Text("Send a Ping to Appwrite")
                    }
                }
            }
        }

        if (AppwriteConfig.missingResourceIdentifiers.isNotEmpty()) {
            item {
                EditorialCard {
                    Text("Pending Appwrite Resource IDs", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Auth & prefs sync are live. Supply these IDs from scripts/setup-appwrite-membership.mjs in AppwriteConfig.kt to enable direct Database & Storage sync:\n${AppwriteConfig.missingResourceIdentifiers.joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item {
            EditorialCard {
                Text("Build Information", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Package: org.codesun.app", style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
                Text("Version: 1.0.0 (1)", style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
                Text("UI: Jetpack Compose · Material 3", style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
            }
        }
    }
}
