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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalAppStrings
import com.example.ui.MainUiState
import com.example.ui.components.EditorialCard
import com.example.ui.theme.CodeSunThemeTokens
import com.example.ui.theme.ThemeMode

@Composable
fun SettingsScreen(
    state: MainUiState,
    onBack: () -> Unit,
    onSetTheme: (ThemeMode) -> Unit,
    onSetLanguage: (String) -> Unit,
    onOpenNavCustomization: () -> Unit,
    onSetFontScale: (Float) -> Unit,
    onSetHaptics: (Boolean) -> Unit,
    onSetHighContrast: (Boolean) -> Unit,
    onUpdateNotif: (push: Boolean?, product: Boolean?, membership: Boolean?, education: Boolean?) -> Unit,
    onClearCache: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onResetSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val ext = CodeSunThemeTokens.colors
    val prefs = state.prefs

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.settingsTitle, style = MaterialTheme.typography.headlineSmall)
            }
        }

        // Theme Mode
        item {
            EditorialCard {
                Text(strings.themeLabel, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp),
                ) {
                    listOf(
                        ThemeMode.LIGHT to "Light",
                        ThemeMode.DARK to "Dark",
                        ThemeMode.SYSTEM to "System",
                    ).forEach { (mode, label) ->
                        val active = prefs.themeMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(CircleShape)
                                .background(if (active) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { onSetTheme(mode) }
                                .testTag("theme_mode_${mode.key}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                            )
                        }
                    }
                }
            }
        }

        // Language
        item {
            EditorialCard {
                Text(strings.languageLabel, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp),
                ) {
                    listOf("en" to "English", "bn" to "বাংলা").forEach { (code, label) ->
                        val active = prefs.language == code
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(CircleShape)
                                .background(if (active) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { onSetLanguage(code) }
                                .testTag("lang_$code"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                            )
                        }
                    }
                }
            }
        }

        // Navigation Customization Entry
        item {
            EditorialCard(
                onClick = onOpenNavCustomization,
                modifier = Modifier.testTag("settings_nav_customization"),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.DashboardCustomize, contentDescription = null, tint = ext.emerald, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.navCustomizationTitle, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${prefs.navTabIds.size} active tabs · Drag to reorder",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = ext.textTertiary)
                }
            }
        }

        // Accessibility & Typography
        item {
            EditorialCard {
                Text("Display & Accessibility", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(strings.fontSizeLabel, style = MaterialTheme.typography.bodyMedium)
                    Text("${(prefs.fontScale * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = ext.emerald)
                }
                Slider(
                    value = prefs.fontScale,
                    onValueChange = onSetFontScale,
                    valueRange = 0.85f..1.25f,
                    steps = 3,
                    colors = SliderDefaults.colors(thumbColor = ext.emerald, activeTrackColor = ext.emerald),
                )
                HorizontalDivider(color = ext.borderSubtle.copy(alpha = 0.45f))
                SettingsSwitchRow(strings.hapticLabel, prefs.hapticEnabled, onSetHaptics)
                HorizontalDivider(color = ext.borderSubtle.copy(alpha = 0.45f))
                SettingsSwitchRow(strings.highContrastLabel, prefs.highContrast, onSetHighContrast)
            }
        }

        // Notifications
        item {
            EditorialCard {
                Text("Notification Preferences", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(6.dp))
                SettingsSwitchRow("Push Announcements", prefs.pushNotificationsEnabled) {
                    onUpdateNotif(it, null, null, null)
                }
                HorizontalDivider(color = ext.borderSubtle.copy(alpha = 0.45f))
                SettingsSwitchRow("Product Releases", prefs.productAlertsEnabled) {
                    onUpdateNotif(null, it, null, null)
                }
                HorizontalDivider(color = ext.borderSubtle.copy(alpha = 0.45f))
                SettingsSwitchRow("Membership Updates", prefs.membershipAlertsEnabled) {
                    onUpdateNotif(null, null, it, null)
                }
                HorizontalDivider(color = ext.borderSubtle.copy(alpha = 0.45f))
                SettingsSwitchRow("Education & Exams", prefs.educationAlertsEnabled) {
                    onUpdateNotif(null, null, null, it)
                }
            }
        }

        // Maintenance
        item {
            EditorialCard {
                val kb = (state.cacheSizeBytes / 1024L).coerceAtLeast(0L)
                SettingsActionRow(
                    icon = Icons.Rounded.CleaningServices,
                    label = strings.clearCache,
                    subtitle = "$kb KB cached locally",
                    onClick = onClearCache,
                )
                HorizontalDivider(color = ext.borderSubtle.copy(alpha = 0.45f))
                SettingsActionRow(
                    icon = Icons.Rounded.AutoAwesome,
                    label = strings.revisitOnboarding,
                    subtitle = "View the ecosystem introduction again",
                    onClick = onReplayOnboarding,
                )
                HorizontalDivider(color = ext.borderSubtle.copy(alpha = 0.45f))
                SettingsActionRow(
                    icon = Icons.Rounded.RestartAlt,
                    label = "Reset All Preferences",
                    subtitle = "Restore theme, language, and navigation defaults",
                    onClick = onResetSettings,
                )
            }
        }

        item {
            Text(
                text = "CodeSun Android v1.0.0 · org.codesun.app",
                style = MaterialTheme.typography.labelSmall,
                color = ext.textTertiary,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(label: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    val ext = CodeSunThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.background,
                checkedTrackColor = ext.emerald,
            ),
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = CodeSunThemeTokens.colors.emerald, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
