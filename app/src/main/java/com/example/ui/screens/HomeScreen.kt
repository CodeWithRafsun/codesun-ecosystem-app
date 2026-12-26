package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Api
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.config.AppwriteConfig
import com.example.core.config.ConnectivityStatus
import com.example.core.i18n.LocalAppStrings
import com.example.data.catalog.CodeSunCatalogData
import com.example.domain.model.BadgeType
import com.example.domain.model.Product
import com.example.domain.model.ProductStatus
import com.example.ui.MainUiState
import com.example.ui.SubRoute
import com.example.ui.components.CodeSunAvatar
import com.example.ui.components.CodeSunInlinePulse
import com.example.ui.components.EditorialCard
import com.example.ui.components.MembershipBadgePill
import com.example.ui.components.ProductIconBox
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.WordmarkLogo
import com.example.ui.theme.BadgeGraduate
import com.example.ui.theme.BadgeGraduateSoft
import com.example.ui.theme.CodeSunThemeTokens
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningSoft

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: MainUiState,
    onRefresh: () -> Unit,
    onNavigateTab: (String) -> Unit,
    onPushRoute: (SubRoute) -> Unit,
    onOpenProduct: (Product) -> Unit,
    onPing: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val ext = CodeSunThemeTokens.colors
    val uriHandler = LocalUriHandler.current
    val user = state.user
    val plan = CodeSunCatalogData.planById(user?.planId ?: "free")
    val liveProducts = state.products.filter { it.status == ProductStatus.LIVE || it.status == ProductStatus.BETA }
    val recentProducts = state.prefs.recentProductIds.mapNotNull { id ->
        state.products.firstOrNull { it.id == id }
    }
    val recommendedProducts = state.products.filter { it.isPopular && it.status != ProductStatus.COMING_SOON }

    val pullState = rememberPullToRefreshState()

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh,
        state = pullState,
        indicator = {
            if (state.isRefreshing) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 60.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, ext.borderSubtle, CircleShape)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    CodeSunInlinePulse(color = ext.emerald, dotSize = 6.dp)
                }
            }
        },
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 12.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Top Editorial Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        WordmarkLogo(compact = true)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (user != null) "${strings.welcomeBack} ${user.name.substringBefore(" ")}" else strings.welcomeGuest,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        IconButton(
                            onClick = { onPushRoute(SubRoute.Notifications) },
                            modifier = Modifier.testTag("home_notifications_button"),
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = "Notifications",
                                    tint = MaterialTheme.colorScheme.onBackground,
                                )
                                if (state.unreadNotifications > 0) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(ext.emerald),
                                    )
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    onPushRoute(if (user != null) SubRoute.Profile else SubRoute.Auth)
                                }
                                .padding(2.dp)
                                .testTag("home_avatar_button"),
                        ) {
                            CodeSunAvatar(
                                name = user?.name ?: "Guest",
                                avatarUrl = user?.avatarUrl,
                                size = 40.dp,
                                badge = user?.badge ?: BadgeType.NONE,
                            )
                        }
                    }
                }
            }

            // Slow/offline subtle banner when user browses cached catalog
            if (state.connectivity != ConnectivityStatus.CONNECTED) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(StatusWarningSoft)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = if (state.connectivity == ConnectivityStatus.OFFLINE) strings.offline else strings.slowConnection,
                            style = MaterialTheme.typography.labelMedium,
                            color = StatusWarning,
                        )
                        Text(
                            text = "Cached Mode",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusWarning,
                        )
                    }
                }
            }

            // 1. Spotlight Banner
            item {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_spotlight_banner)
                } else null
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .aspectRatio(16f / 9.2f)
                        .clip(RoundedCornerShape(26.dp))
                        .border(1.dp, ext.borderSubtle, RoundedCornerShape(26.dp))
                        .clickable { onNavigateTab("products") }
                        .testTag("home_spotlight_banner"),
                ) {
                    AsyncImage(
                        model = R.drawable.img_spotlight_banner,
                        contentDescription = "CodeSun Ecosystem Spotlight",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize(),
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(ext.heroOverlayStart, ext.heroOverlayEnd),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .matchParentSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatusPill(
                                text = "ECOSYSTEM HUB",
                                containerColor = Color(0x3310B981),
                                contentColor = Color(0xFF6EE7B7),
                            )
                            StatusPill(
                                text = if (state.pingResult.success == true) {
                                    "NYC · ${state.pingResult.latencyMs ?: 0}ms"
                                } else "APPWRITE",
                                containerColor = Color(0x28FFFFFF),
                                contentColor = Color.White,
                            )
                        }
                        Column {
                            Text(
                                text = strings.tagline,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Software, AI automation, developer APIs, and education unified in one hub.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD1D5DB),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // 2. Personal Dashboard & Stats
            item {
                EditorialCard(
                    modifier = Modifier.padding(horizontal = 20.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user?.name ?: strings.guestMode,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                MembershipBadgePill(
                                    label = if (user != null) plan.name else "Public Access",
                                    badge = user?.badge ?: BadgeType.NONE,
                                )
                                if (user?.emailVerified == true) {
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = "Email verified",
                                        tint = ext.emerald,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                        if (user == null) {
                            Button(
                                onClick = { onPushRoute(SubRoute.Auth) },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.onBackground,
                                    contentColor = MaterialTheme.colorScheme.background,
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                modifier = Modifier.height(48.dp).testTag("home_signin_button"),
                            ) {
                                Text(strings.signIn, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        DashboardStatTile("Catalog", "${liveProducts.size} Active", Modifier.weight(1f))
                        DashboardStatTile("Roadmap", "${state.products.count { it.status == ProductStatus.COMING_SOON }} Soon", Modifier.weight(1f))
                        DashboardStatTile(
                            label = "Backend",
                            value = when {
                                state.pingResult.isChecking -> "Pinging"
                                state.pingResult.success == true -> "${state.pingResult.latencyMs}ms"
                                else -> "Check"
                            },
                            modifier = Modifier.weight(1f).clickable { onPing() },
                        )
                    }
                }
            }

            // 3. Quick Access
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    SectionHeader(title = strings.quickAccess)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickAccessTile("Account", Icons.Rounded.Person, Modifier.weight(1f)) {
                            onPushRoute(if (user != null) SubRoute.Profile else SubRoute.Auth)
                        }
                        QuickAccessTile("Products", Icons.Rounded.GridView, Modifier.weight(1f)) {
                            onNavigateTab("products")
                        }
                        QuickAccessTile("Plans", Icons.Rounded.WorkspacePremium, Modifier.weight(1f)) {
                            onPushRoute(SubRoute.Membership)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickAccessTile("Downloads", Icons.Rounded.FolderZip, Modifier.weight(1f)) {
                            onPushRoute(SubRoute.DeveloperConsole)
                        }
                        QuickAccessTile("Dev API", Icons.Rounded.Api, Modifier.weight(1f)) {
                            onPushRoute(SubRoute.DeveloperConsole)
                        }
                        QuickAccessTile("Education", Icons.Rounded.School, Modifier.weight(1f)) {
                            onPushRoute(SubRoute.Education)
                        }
                    }
                }
            }

            // Recently Accessed (if any)
            if (recentProducts.isNotEmpty()) {
                item {
                    Column {
                        SectionHeader(
                            title = strings.recentlyAccessed,
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(recentProducts, key = { it.id }) { product ->
                                EditorialCard(
                                    modifier = Modifier.width(210.dp),
                                    contentPadding = PaddingValues(14.dp),
                                    onClick = { onOpenProduct(product) },
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        ProductIconBox(product.iconKey, size = 38.dp)
                                        Column {
                                            Text(
                                                product.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                product.status.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ext.emerald,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Recommended For You / What's New
            item {
                Column {
                    SectionHeader(
                        title = strings.whatsNew,
                        subtitle = "Live & Beta releases from CodeSun",
                        actionText = "View All",
                        onActionClick = { onNavigateTab("products") },
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(recommendedProducts, key = { it.id }) { product ->
                            EditorialCard(
                                modifier = Modifier.width(250.dp),
                                onClick = { onOpenProduct(product) },
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    ProductIconBox(product.iconKey, size = 44.dp)
                                    StatusPill(
                                        text = product.status.label.uppercase(),
                                        containerColor = ext.emeraldSoft,
                                        contentColor = ext.emerald,
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = product.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = product.shortDescription,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            // 5 & 6. Membership + Student Program Card
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SectionHeader(
                        title = strings.membershipTitle,
                        actionText = strings.viewPlans,
                        onActionClick = { onPushRoute(SubRoute.Membership) },
                    )
                    EditorialCard(
                        onClick = { onPushRoute(SubRoute.Membership) },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                StatusPill(
                                    text = "SUNSTUDENT PRO",
                                    containerColor = BadgeGraduateSoft,
                                    contentColor = BadgeGraduate,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Academic Bundle for Verified Students",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "CodeSun+ Lifetime · Premium+ 1 Year · Dev++ 6 Months upon manual review.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Open membership plans",
                                tint = ext.emerald,
                            )
                        }
                    }
                }
            }

            // 7. Developer Corner
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    SectionHeader(
                        title = strings.developerCorner,
                        actionText = "Open",
                        onActionClick = { onPushRoute(SubRoute.DeveloperConsole) },
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        EditorialCard(
                            modifier = Modifier.weight(1f),
                            onClick = { onPushRoute(SubRoute.DeveloperConsole) },
                            contentPadding = PaddingValues(14.dp),
                        ) {
                            Icon(Icons.Rounded.Code, contentDescription = null, tint = ext.emerald)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("API Keys", style = MaterialTheme.typography.titleMedium)
                            Text("SHA-256 · 10K/mo", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        EditorialCard(
                            modifier = Modifier.weight(1f),
                            onClick = { onPushRoute(SubRoute.Services) },
                            contentPadding = PaddingValues(14.dp),
                        ) {
                            Icon(Icons.Rounded.Api, contentDescription = null, tint = ext.emerald)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Services", style = MaterialTheme.typography.titleMedium)
                            Text("8-step workflow", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // 9 & 10. Community & Support
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    SectionHeader(title = strings.supportTitle)
                    Spacer(modifier = Modifier.height(10.dp))
                    EditorialCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            SupportShortcut("Website", Icons.Rounded.Language, Modifier.weight(1f)) {
                                runCatching { uriHandler.openUri(AppwriteConfig.WEBSITE_URL) }
                            }
                            SupportShortcut("Help", Icons.Rounded.HelpOutline, Modifier.weight(1f)) {
                                onPushRoute(SubRoute.Support)
                            }
                            SupportShortcut("Report", Icons.Rounded.BugReport, Modifier.weight(1f)) {
                                onPushRoute(SubRoute.Support)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    val ext = CodeSunThemeTokens.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (ext.isDark) Color(0xFF171A2B) else Color(0xFFEDF0F5))
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = ext.textTertiary,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun QuickAccessTile(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val ext = CodeSunThemeTokens.colors
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = ext.surfaceTranslucent,
        border = androidx.compose.foundation.BorderStroke(1.dp, ext.borderSubtle),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = ext.emerald,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SupportShortcut(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val ext = CodeSunThemeTokens.colors
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (ext.isDark) Color(0xFF171A2B) else Color(0xFFEDF0F5))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
    }
}
