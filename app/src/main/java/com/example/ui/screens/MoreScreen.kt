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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.config.AppwriteConfig
import com.example.core.i18n.LocalAppStrings
import com.example.data.catalog.CodeSunCatalogData
import com.example.domain.model.BadgeType
import com.example.ui.MainUiState
import com.example.ui.SubRoute
import com.example.ui.components.CodeSunAvatar
import com.example.ui.components.EditorialCard
import com.example.ui.components.MembershipBadgePill
import com.example.ui.theme.CodeSunThemeTokens
import com.example.ui.theme.StatusError

@Composable
fun MoreScreen(
    state: MainUiState,
    onPushRoute: (SubRoute) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val ext = CodeSunThemeTokens.colors
    val uriHandler = LocalUriHandler.current
    val user = state.user
    val plan = CodeSunCatalogData.planById(user?.planId ?: "free")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(top = 12.dp, bottom = 120.dp, start = 20.dp, end = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(modifier = Modifier.statusBarsPadding()) {
                Text(
                    text = strings.navMore,
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }

        // Account Banner
        item {
            EditorialCard(
                onClick = { onPushRoute(if (user != null) SubRoute.Profile else SubRoute.Auth) },
                modifier = Modifier.testTag("more_account_card"),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    CodeSunAvatar(
                        name = user?.name ?: "Guest",
                        avatarUrl = user?.avatarUrl,
                        size = 54.dp,
                        badge = user?.badge ?: BadgeType.NONE,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user?.name ?: strings.guestMode,
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = user?.email ?: "Tap to sign in or create a CodeSun ID",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        MembershipBadgePill(
                            label = if (user != null) plan.name else "Public Explorer",
                            badge = user?.badge ?: BadgeType.NONE,
                        )
                    }
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = ext.textTertiary)
                }
            }
        }

        // Ecosystem Group
        item {
            MenuGroupCard(
                title = "ECOSYSTEM",
                items = listOf(
                    MenuEntry(Icons.Rounded.Person, "Account & Profile", "profile") {
                        onPushRoute(if (user != null) SubRoute.Profile else SubRoute.Auth)
                    },
                    MenuEntry(Icons.Rounded.WorkspacePremium, strings.membershipTitle, "membership") {
                        onPushRoute(SubRoute.Membership)
                    },
                    MenuEntry(Icons.Rounded.School, strings.navEducation, "education") {
                        onPushRoute(SubRoute.Education)
                    },
                    MenuEntry(Icons.Rounded.Code, "Developer Console & ZIPs", "dev_console") {
                        onPushRoute(SubRoute.DeveloperConsole)
                    },
                    MenuEntry(Icons.Rounded.Notifications, "Notifications", "notifications") {
                        onPushRoute(SubRoute.Notifications)
                    },
                ),
            )
        }

        // Preferences & Security Group
        item {
            MenuGroupCard(
                title = "PREFERENCES & SAFETY",
                items = listOf(
                    MenuEntry(Icons.Rounded.Settings, strings.settingsTitle, "settings") {
                        onPushRoute(SubRoute.Settings)
                    },
                    MenuEntry(Icons.Rounded.Security, strings.securityTitle, "security") {
                        onPushRoute(SubRoute.Security)
                    },
                    MenuEntry(Icons.Rounded.PrivacyTip, strings.privacyTitle, "privacy") {
                        onPushRoute(SubRoute.Privacy)
                    },
                ),
            )
        }

        // Support & Legal Group
        item {
            MenuGroupCard(
                title = "SUPPORT & LEGAL",
                items = listOf(
                    MenuEntry(Icons.Rounded.HelpOutline, "Help Center", "help") {
                        onPushRoute(SubRoute.Support)
                    },
                    MenuEntry(Icons.Rounded.SupportAgent, "Contact Support", "contact") {
                        onPushRoute(SubRoute.Support)
                    },
                    MenuEntry(Icons.Rounded.Info, strings.aboutTitle, "about") {
                        onPushRoute(SubRoute.About)
                    },
                    MenuEntry(Icons.Rounded.Description, "Terms of Service", "terms") {
                        runCatching { uriHandler.openUri("${AppwriteConfig.WEBSITE_URL}/legal") }
                    },
                    MenuEntry(Icons.Rounded.PrivacyTip, "Privacy Policy", "privacy_policy") {
                        runCatching { uriHandler.openUri("${AppwriteConfig.WEBSITE_URL}/legal") }
                    },
                    MenuEntry(Icons.Rounded.Code, "Open Source Licenses", "licenses") {
                        onPushRoute(SubRoute.About)
                    },
                ),
            )
        }

        if (user != null) {
            item {
                EditorialCard(
                    onClick = onSignOut,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                    modifier = Modifier.testTag("more_signout_button"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(StatusError.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = StatusError, modifier = Modifier.size(18.dp))
                        }
                        Text(
                            text = strings.signOut,
                            style = MaterialTheme.typography.titleMedium,
                            color = StatusError,
                        )
                    }
                }
            }
        }
    }
}

private data class MenuEntry(
    val icon: ImageVector,
    val label: String,
    val tag: String,
    val onClick: () -> Unit,
)

@Composable
private fun MenuGroupCard(title: String, items: List<MenuEntry>) {
    val ext = CodeSunThemeTokens.colors
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = ext.textTertiary,
            modifier = Modifier.padding(start = 6.dp, bottom = 8.dp),
        )
        EditorialCard(contentPadding = PaddingValues(vertical = 4.dp)) {
            items.forEachIndexed { idx, entry ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clickable(onClick = entry.onClick)
                        .padding(horizontal = 16.dp)
                        .testTag("more_${entry.tag}"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = entry.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = entry.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = ext.textTertiary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                if (idx < items.lastIndex) {
                    HorizontalDivider(
                        color = ext.borderSubtle.copy(alpha = 0.45f),
                        modifier = Modifier.padding(start = 50.dp),
                    )
                }
            }
        }
    }
}
