package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.i18n.AppStrings
import com.example.core.i18n.LocalAppStrings
import com.example.ui.theme.CodeSunThemeTokens

data class NavTabMeta(
    val id: String,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
)

fun navTabMetaFor(id: String, strings: AppStrings): NavTabMeta = when (id) {
    "home" -> NavTabMeta("home", strings.navHome, Icons.Rounded.Home, Icons.Outlined.Home)
    "products" -> NavTabMeta("products", strings.navProducts, Icons.Rounded.GridView, Icons.Outlined.GridView)
    "activity" -> NavTabMeta("activity", strings.navActivity, Icons.Rounded.History, Icons.Outlined.History)
    "education" -> NavTabMeta("education", strings.navEducation, Icons.Rounded.School, Icons.Outlined.School)
    "membership" -> NavTabMeta("membership", strings.navMembership, Icons.Rounded.WorkspacePremium, Icons.Outlined.WorkspacePremium)
    "services" -> NavTabMeta("services", strings.navServices, Icons.Rounded.Build, Icons.Outlined.Build)
    "notifications" -> NavTabMeta("notifications", strings.navNotifications, Icons.Rounded.Notifications, Icons.Outlined.Notifications)
    else -> NavTabMeta("more", strings.navMore, Icons.Rounded.MoreHoriz, Icons.Outlined.MoreHoriz)
}

/**
 * Floating iPhone-inspired translucent glass navigation bar with
 * layered frosting sheen, crisp highlight border, spring active pill,
 * and proper navigationBarsPadding() inset handling.
 */
@Composable
fun FloatingGlassNavBar(
    tabIds: List<String>,
    selectedTabId: String,
    unreadNotifications: Int,
    hapticEnabled: Boolean,
    onSelectTab: (String) -> Unit,
    modifier: Modifier = Modifier,
    applySystemBarInsets: Boolean = true,
) {
    val strings = LocalAppStrings.current
    val ext = CodeSunThemeTokens.colors
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(32.dp)

    val glassBrush = if (ext.isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xE016192A),
                Color(0xD60E101C),
            ),
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xEBFFFFFF),
                Color(0xD4EDF0F5),
            ),
        )
    }

    val borderBrush = if (ext.isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0x40FFFFFF),
                Color(0x14FFFFFF),
            ),
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xE6FFFFFF),
                Color(0x66BFC8D6),
            ),
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(if (applySystemBarInsets) Modifier.navigationBarsPadding() else Modifier)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = if (ext.isDark) 22.dp else 18.dp,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = if (ext.isDark) 0.55f else 0.16f),
                    spotColor = Color.Black.copy(alpha = if (ext.isDark) 0.55f else 0.14f),
                )
                .clip(shape)
                .background(glassBrush)
                .border(width = 1.dp, brush = borderBrush, shape = shape)
                .padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabIds.forEach { tabId ->
                val meta = navTabMetaFor(tabId, strings)
                val isSelected = tabId == selectedTabId
                val pillColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        if (ext.isDark) Color(0x2810B981) else Color(0xFF0D1117).copy(alpha = 0.085f)
                    } else {
                        Color.Transparent
                    },
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "pill_color_$tabId",
                )
                val contentTint by animateColorAsState(
                    targetValue = if (isSelected) {
                        if (ext.isDark) ext.emerald else MaterialTheme.colorScheme.onBackground
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                    label = "tint_$tabId",
                )
                val iconScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.07f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                    label = "scale_$tabId",
                )

                val interactionSource = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(pillColor)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(bounded = true),
                        ) {
                            if (hapticEnabled && !isSelected) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onSelectTab(tabId)
                        }
                        .testTag("nav_tab_$tabId"),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = if (isSelected) meta.activeIcon else meta.inactiveIcon,
                                contentDescription = meta.label,
                                tint = contentTint,
                                modifier = Modifier
                                    .size(21.dp)
                                    .scale(iconScale),
                            )
                            if (tabId == "notifications" && unreadNotifications > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(ext.emerald),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = meta.label,
                            color = contentTint,
                            fontSize = 10.5.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
