package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalAppStrings
import com.example.data.catalog.CodeSunCatalogData
import com.example.domain.model.Product
import com.example.domain.model.ProductStatus
import com.example.ui.components.EditorialCard
import com.example.ui.components.ProductIconBox
import com.example.ui.components.StatusPill
import com.example.ui.theme.BadgeGold
import com.example.ui.theme.BadgeGoldSoft
import com.example.ui.theme.CodeSunThemeTokens

@Composable
fun ProductDetailScreen(
    product: Product,
    isUnlocked: Boolean,
    onViewPlans: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val ext = CodeSunThemeTokens.colors
    val uriHandler = LocalUriHandler.current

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("product_detail_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = product.category.label,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ProductIconBox(
                iconKey = product.iconKey,
                size = 64.dp,
                accent = if (product.isPaid) BadgeGold else ext.emerald,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(
                        text = product.status.label.uppercase(),
                        containerColor = if (product.status == ProductStatus.COMING_SOON) ext.borderSubtle.copy(alpha = 0.4f) else ext.emeraldSoft,
                        contentColor = if (product.status == ProductStatus.COMING_SOON) ext.textTertiary else ext.emerald,
                    )
                    StatusPill(
                        text = product.version,
                        containerColor = ext.borderSubtle.copy(alpha = 0.35f),
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        EditorialCard {
            Text("Overview", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = product.fullDescription,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (product.isPaid && !isUnlocked) {
            Spacer(modifier = Modifier.height(14.dp))
            EditorialCard(
                containerColor = BadgeGoldSoft,
                borderColor = BadgeGold.copy(alpha = 0.4f),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = BadgeGold)
                    Text(strings.lockedByMembership, style = MaterialTheme.typography.titleMedium, color = BadgeGold)
                }
                Spacer(modifier = Modifier.height(6.dp))
                val planNames = product.requiredPlans.joinToString(" · ") { CodeSunCatalogData.planById(it).name }
                Text(
                    text = "This product requires server-verified entitlement via: $planNames. Restricted functionality stays locked until your active account holds an eligible plan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onViewPlans,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onBackground,
                        contentColor = MaterialTheme.colorScheme.background,
                    ),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Text(strings.viewPlans, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        if (product.features.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            EditorialCard {
                Text("Capabilities", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    product.features.forEach { feat ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = ext.emerald,
                                modifier = Modifier.size(18.dp).padding(top = 2.dp),
                            )
                            Text(feat, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        if (isUnlocked && product.status != ProductStatus.COMING_SOON) {
            Button(
                onClick = { runCatching { uriHandler.openUri(product.webUrl) } },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onBackground,
                    contentColor = MaterialTheme.colorScheme.background,
                ),
                contentPadding = PaddingValues(horizontal = 24.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("open_product_web_button"),
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Launch on CodeSun Web", style = MaterialTheme.typography.labelLarge)
            }
        } else if (product.status == ProductStatus.COMING_SOON) {
            OutlinedButton(
                onClick = { runCatching { uriHandler.openUri(product.webUrl) } },
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
                Text("View Roadmap Overview", style = MaterialTheme.typography.labelLarge)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}
