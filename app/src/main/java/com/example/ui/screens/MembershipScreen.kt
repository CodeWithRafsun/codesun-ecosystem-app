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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.config.AppwriteConfig
import com.example.core.i18n.LocalAppStrings
import com.example.data.catalog.CodeSunCatalogData
import com.example.domain.model.MembershipPlan
import com.example.ui.MainUiState
import com.example.ui.components.EditorialCard
import com.example.ui.components.MembershipBadgePill
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.BadgeGold
import com.example.ui.theme.CodeSunThemeTokens
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningSoft

@Composable
fun MembershipScreen(
    state: MainUiState,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onToggleYearly: (Boolean) -> Unit,
    onSelectCurrency: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val ext = CodeSunThemeTokens.colors
    val uriHandler = LocalUriHandler.current
    val currency = state.prefs.preferredCurrency
    val activePlanId = state.user?.planId ?: "free"

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp),
            ) {
                if (showBackButton) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("membership_back")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back)
                    }
                }
                Text(
                    text = strings.membershipTitle,
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Exact plans & pricing synchronized with codesunorg.vercel.app.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Billing Period Toggle
                    Row(
                        modifier = Modifier
                            .weight(1.3f)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(3.dp),
                    ) {
                        listOf(false to strings.monthly, true to strings.yearly).forEach { (yr, label) ->
                            val active = state.billingYearly == yr
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .clip(CircleShape)
                                    .background(if (active) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { onToggleYearly(yr) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                )
                            }
                        }
                    }

                    // Currency Toggle
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(3.dp),
                    ) {
                        listOf("BDT", "USD").forEach { cur ->
                            val active = currency == cur
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .clip(CircleShape)
                                    .background(if (active) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { onSelectCurrency(cur) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    cur,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }
        }

        items(state.plans, key = { it.id }) { plan ->
            MembershipPlanCard(
                plan = plan,
                currency = currency,
                yearly = state.billingYearly,
                isCurrent = state.user != null && plan.id == activePlanId,
                onAction = {
                    val path = if (plan.isStudentProgram) "/student-program" else "/pricing"
                    runCatching { uriHandler.openUri("${AppwriteConfig.WEBSITE_URL}$path") }
                },
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        // Honest Manual Payment Method Status (mirrors INITIAL_PAYMENT_METHODS)
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                SectionHeader(
                    title = "Payment Channels",
                    subtitle = "Manual verification with fraud controls",
                )
                Spacer(modifier = Modifier.height(10.dp))
                EditorialCard {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(StatusWarningSoft)
                            .padding(12.dp),
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = StatusWarning, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Payments are processed securely on CodeSun Web with TrxID duplicate checks and manual administrator approval. In-app simulated purchases are intentionally disabled.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    CodeSunCatalogData.paymentMethods.forEach { method ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = ext.textTertiary, modifier = Modifier.size(18.dp))
                                Column {
                                    Text(method.name, style = MaterialTheme.typography.titleMedium)
                                    Text(method.providerType, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            StatusPill(
                                text = if (method.configured) "ACTIVE" else "UNCONFIGURED",
                                containerColor = if (method.configured) ext.emeraldSoft else ext.borderSubtle.copy(alpha = 0.4f),
                                contentColor = if (method.configured) ext.emerald else ext.textTertiary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MembershipPlanCard(
    plan: MembershipPlan,
    currency: String,
    yearly: Boolean,
    isCurrent: Boolean,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = CodeSunThemeTokens.colors
    val borderColor = when {
        isCurrent -> ext.emerald
        plan.isRecommended -> BadgeGold.copy(alpha = 0.65f)
        else -> ext.borderSubtle
    }
    EditorialCard(
        modifier = modifier.then(
            if (isCurrent) Modifier.border(1.5.dp, ext.emerald, RoundedCornerShape(22.dp)) else Modifier,
        ),
        borderColor = borderColor,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MembershipBadgePill(label = plan.name, badge = plan.badge)
            when {
                isCurrent -> StatusPill("ACTIVE PLAN", ext.emeraldSoft, ext.emerald)
                plan.isRecommended -> StatusPill("POPULAR", BadgeGold.copy(alpha = 0.16f), BadgeGold)
                plan.isStudentProgram -> StatusPill("VERIFIED", ext.emeraldSoft, ext.emerald)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = plan.formattedPrice(currency, yearly),
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = when {
                    plan.isStudentProgram -> "verified academic"
                    plan.bdtMonthlyPoisha == 0L -> "lifetime"
                    yearly -> "/ year"
                    else -> "/ month"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 6.dp),
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(plan.tagline, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(modifier = Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            plan.highlights.forEach { item ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ext.emerald, modifier = Modifier.size(16.dp))
                    Text(item, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                }
            }
            plan.restrictions.forEach { item ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.RemoveCircleOutline, contentDescription = null, tint = ext.textTertiary, modifier = Modifier.size(16.dp))
                    Text(item, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onAction,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isCurrent) ext.emeraldSoft else MaterialTheme.colorScheme.onBackground,
                contentColor = if (isCurrent) ext.emerald else MaterialTheme.colorScheme.background,
            ),
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            Text(
                text = when {
                    isCurrent -> "Current Membership"
                    plan.isStudentProgram -> "Apply via Student Portal"
                    plan.bdtMonthlyPoisha == 0L -> "Included with Account"
                    else -> "Continue on Web Checkout"
                },
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}
