package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Api
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.domain.model.BadgeType
import com.example.ui.theme.BadgeBlue
import com.example.ui.theme.BadgeBlueSoft
import com.example.ui.theme.BadgeGold
import com.example.ui.theme.BadgeGoldSoft
import com.example.ui.theme.BadgeGraduate
import com.example.ui.theme.BadgeGraduateSoft
import com.example.ui.theme.CodeSunThemeTokens
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun EditorialCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    containerColor: Color = CodeSunThemeTokens.colors.surfaceTranslucent,
    borderColor: Color = CodeSunThemeTokens.colors.borderSubtle,
    cornerRadius: Dp = 22.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier,
            ),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = if (CodeSunThemeTokens.colors.isDark) 0.dp else 1.dp,
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun CodeSunAvatar(
    name: String,
    avatarUrl: String?,
    size: Dp = 44.dp,
    badge: BadgeType = BadgeType.NONE,
    modifier: Modifier = Modifier,
) {
    val ext = CodeSunThemeTokens.colors
    val initials = name
        .trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .map { it.first().uppercaseChar() }
        .joinToString("")
        .ifBlank { "C" }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.BottomEnd) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        if (ext.isDark) {
                            listOf(Color(0xFF1F243A), Color(0xFF121524))
                        } else {
                            listOf(Color(0xFF1F2937), Color(0xFF0D1117))
                        },
                    ),
                )
                .border(1.dp, ext.borderSubtle, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (!avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = "$name avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize().clip(CircleShape),
                )
            } else {
                Text(
                    text = initials,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = (size.value * 0.36f).sp,
                )
            }
        }
        if (badge != BadgeType.NONE) {
            val (bg, tint, icon) = when (badge) {
                BadgeType.GOLD -> Triple(BadgeGold, Color.Black, Icons.Rounded.WorkspacePremium)
                BadgeType.BLUE -> Triple(BadgeBlue, Color.White, Icons.Rounded.Verified)
                BadgeType.GRADUATE_CAP -> Triple(BadgeGraduate, Color.White, Icons.Rounded.School)
                BadgeType.NONE -> Triple(Color.Transparent, Color.Transparent, Icons.Rounded.Verified)
            }
            Box(
                modifier = Modifier
                    .size((size.value * 0.36f).coerceAtLeast(14f).dp)
                    .clip(CircleShape)
                    .background(bg)
                    .border(1.5.dp, MaterialTheme.colorScheme.background, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = badge.name,
                    tint = tint,
                    modifier = Modifier.size((size.value * 0.22f).coerceAtLeast(9f).dp),
                )
            }
        }
    }
}

@Composable
fun MembershipBadgePill(
    label: String,
    badge: BadgeType,
    modifier: Modifier = Modifier,
) {
    val ext = CodeSunThemeTokens.colors
    val (bg, fg, icon) = when (badge) {
        BadgeType.GOLD -> Triple(BadgeGoldSoft, BadgeGold, Icons.Rounded.WorkspacePremium)
        BadgeType.BLUE -> Triple(BadgeBlueSoft, BadgeBlue, Icons.Rounded.Verified)
        BadgeType.GRADUATE_CAP -> Triple(BadgeGraduateSoft, BadgeGraduate, Icons.Rounded.School)
        BadgeType.NONE -> Triple(ext.borderSubtle.copy(alpha = 0.35f), MaterialTheme.colorScheme.onSurfaceVariant, null)
    }
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(13.dp),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = 9.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (actionText != null && onActionClick != null) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Text(
                    text = actionText,
                    style = MaterialTheme.typography.labelMedium,
                    color = CodeSunThemeTokens.colors.emerald,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
fun ProductIconBox(
    iconKey: String,
    size: Dp = 44.dp,
    accent: Color = CodeSunThemeTokens.colors.emerald,
    modifier: Modifier = Modifier,
) {
    val ext = CodeSunThemeTokens.colors
    val icon: ImageVector = when (iconKey) {
        "palette" -> Icons.Rounded.Palette
        "bot" -> Icons.Rounded.SmartToy
        "swap" -> Icons.Rounded.SwapHoriz
        "document" -> Icons.Rounded.Description
        "terminal" -> Icons.Rounded.Terminal
        "code" -> Icons.Rounded.Code
        "spark" -> Icons.Rounded.AutoAwesome
        "api" -> Icons.Rounded.Api
        "archive" -> Icons.Rounded.FolderZip
        "cloud" -> Icons.Rounded.Cloud
        "shield" -> Icons.Rounded.Shield
        "lab" -> Icons.Rounded.Science
        else -> Icons.Rounded.Code
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(if (ext.isDark) Color(0xFF171A2B) else Color(0xFFEDEFF3))
            .border(1.dp, ext.borderSubtle, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(size * 0.5f),
        )
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    body: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val ext = CodeSunThemeTokens.colors
    EditorialCard(
        modifier = modifier,
        contentPadding = PaddingValues(26.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(ext.emeraldSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ext.emerald,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(18.dp))
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .height(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onAction),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 22.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.background,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WordmarkLogo(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val ext = CodeSunThemeTokens.colors
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 8.dp else 10.dp)
                .clip(CircleShape)
                .background(ext.emerald),
        )
        Text(
            text = "CODESUN",
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (compact) 15.sp else 18.sp,
            letterSpacing = 2.6.sp,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}
