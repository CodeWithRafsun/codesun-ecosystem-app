package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.core.config.AppwriteConfig
import com.example.core.i18n.LocalAppStrings
import com.example.data.catalog.CodeSunCatalogData
import com.example.domain.model.UserProfile
import com.example.ui.components.CodeSunAvatar
import com.example.ui.components.CodeSunInlinePulse
import com.example.ui.components.EditorialCard
import com.example.ui.components.MembershipBadgePill
import com.example.ui.theme.CodeSunThemeTokens
import com.example.ui.theme.StatusWarning

@Composable
fun ProfileScreen(
    user: UserProfile,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSaveName: (String) -> Unit,
    onUploadAvatar: (Uri) -> Unit,
    onResendVerification: () -> Unit,
    onCopiedToast: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val ext = CodeSunThemeTokens.colors
    val clipboard = LocalClipboardManager.current
    val plan = CodeSunCatalogData.planById(user.planId)

    var editableName by remember(user.name) { mutableStateOf(user.name) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) onUploadAvatar(uri)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(strings.profileTitle, style = MaterialTheme.typography.headlineSmall)
        }

        Spacer(modifier = Modifier.height(14.dp))
        EditorialCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    CodeSunAvatar(
                        name = user.name,
                        avatarUrl = user.avatarUrl,
                        size = 86.dp,
                        badge = user.badge,
                    )
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onBackground)
                            .clickable {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            }
                            .testTag("profile_avatar_picker"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = "Change avatar",
                            tint = MaterialTheme.colorScheme.background,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(user.name, style = MaterialTheme.typography.headlineSmall)
                Text(user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))
                MembershipBadgePill(plan.name, user.badge)
                if (!AppwriteConfig.isAvatarBucketConfigured) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Avatar uploads activate once BUCKET_AVATARS is set in AppwriteConfig.",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.textTertiary,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        EditorialCard {
            Text("Edit Profile", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = editableName,
                onValueChange = { editableName = it },
                label = { Text("Display Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ext.emerald,
                    unfocusedBorderColor = ext.borderSubtle,
                ),
                modifier = Modifier.fillMaxWidth().testTag("profile_name_input"),
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = { onSaveName(editableName) },
                enabled = !isBusy && editableName.trim() != user.name,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onBackground,
                    contentColor = MaterialTheme.colorScheme.background,
                ),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_save_button"),
            ) {
                if (isBusy) {
                    CodeSunInlinePulse(color = MaterialTheme.colorScheme.background)
                } else {
                    Text(strings.save, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        EditorialCard {
            Text("Account Details", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(12.dp))
            ProfileMetaRow("Account ID", user.id.take(16) + "...") {
                clipboard.setText(AnnotatedString(user.id))
                onCopiedToast("Account ID copied")
            }
            ProfileMetaRow("Username", user.username.ifBlank { "Not set" })
            ProfileMetaRow("Phone", user.phone.ifBlank { "Not linked" })
            ProfileMetaRow("Joined", user.registrationIso.ifBlank { "—" })
            ProfileMetaRow("Email Status", if (user.emailVerified) "Verified" else "Unverified")

            if (!user.emailVerified) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onResendVerification,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Icon(Icons.Rounded.MarkEmailRead, contentDescription = null, tint = StatusWarning, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Send Verification Email", color = MaterialTheme.colorScheme.onBackground)
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun ProfileMetaRow(label: String, value: String, onCopy: (() -> Unit)? = null) {
    val ext = CodeSunThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onCopy != null) Modifier.clickable(onClick = onCopy) else Modifier)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(value, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
            if (onCopy != null) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy", tint = ext.textTertiary, modifier = Modifier.size(14.dp))
            }
        }
    }
}
