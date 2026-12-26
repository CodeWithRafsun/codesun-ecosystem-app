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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalAppStrings
import com.example.data.catalog.CodeSunCatalogData
import com.example.domain.model.Product
import com.example.domain.model.ProductCategory
import com.example.domain.model.ProductStatus
import com.example.ui.MainUiState
import com.example.ui.components.EditorialCard
import com.example.ui.components.ProductIconBox
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.BadgeGold
import com.example.ui.theme.BadgeGoldSoft
import com.example.ui.theme.CodeSunThemeTokens
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningSoft

@Composable
fun ProductsScreen(
    state: MainUiState,
    onSelectCategory: (ProductCategory) -> Unit,
    onQueryChange: (String) -> Unit,
    onOpenProduct: (Product) -> Unit,
    canAccessProduct: (Product) -> Boolean,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val ext = CodeSunThemeTokens.colors

    val filtered = state.products.filter { product ->
        val matchesCategory = state.selectedCategory == ProductCategory.ALL || product.category == state.selectedCategory
        val q = state.productQuery.trim().lowercase()
        val matchesQuery = q.isEmpty() ||
            product.name.lowercase().contains(q) ||
            product.shortDescription.lowercase().contains(q) ||
            product.category.label.lowercase().contains(q)
        matchesCategory && matchesQuery
    }

    val activeItems = filtered.filter { it.status != ProductStatus.COMING_SOON }
    val comingSoonItems = filtered.filter { it.status == ProductStatus.COMING_SOON }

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
                Text(
                    text = strings.navProducts,
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Live software, member tools, APIs, and roadmap projects.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = state.productQuery,
                    onValueChange = onQueryChange,
                    placeholder = { Text(strings.searchProductsHint) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ext.emerald,
                        unfocusedBorderColor = ext.borderSubtle,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("products_search_input"),
                )
            }
        }

        // Category Filter Row
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(ProductCategory.entries) { cat ->
                    val selected = cat == state.selectedCategory
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectCategory(cat) },
                        label = { Text(cat.label, style = MaterialTheme.typography.labelMedium) },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.onBackground,
                            selectedLabelColor = MaterialTheme.colorScheme.background,
                        ),
                        modifier = Modifier.testTag("cat_chip_${cat.id}"),
                    )
                }
            }
        }

        if (activeItems.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Available & Beta",
                    subtitle = "${activeItems.size} ecosystem entries",
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
            items(activeItems, key = { it.id }) { product ->
                ProductListCard(
                    product = product,
                    unlocked = canAccessProduct(product),
                    onClick = { onOpenProduct(product) },
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
        }

        if (comingSoonItems.isNotEmpty()) {
            item {
                SectionHeader(
                    title = strings.comingSoon,
                    subtitle = "Planned pillars on codesunorg.vercel.app",
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
            items(comingSoonItems, key = { it.id }) { product ->
                ProductListCard(
                    product = product,
                    unlocked = false,
                    onClick = { onOpenProduct(product) },
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
        }

        // Content Hub Preview
        if (state.productQuery.isBlank() && state.selectedCategory == ProductCategory.ALL) {
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    SectionHeader(
                        title = "Content Hub",
                        subtitle = "Editorial channels on CodeSun Web",
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(CodeSunCatalogData.contentHubCategories) { hub ->
                            EditorialCard(
                                modifier = Modifier.width(150.dp),
                                contentPadding = PaddingValues(14.dp),
                            ) {
                                Text(hub.title, style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    hub.subtitle,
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
        }
    }
}

@Composable
private fun ProductListCard(
    product: Product,
    unlocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = CodeSunThemeTokens.colors
    EditorialCard(
        modifier = modifier.testTag("product_card_${product.id}"),
        onClick = onClick,
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ProductIconBox(
                iconKey = product.iconKey,
                size = 48.dp,
                accent = if (product.isPaid) BadgeGold else ext.emerald,
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (product.isPaid && !unlocked) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Locked by membership",
                            tint = BadgeGold,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = product.shortDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val (bg, fg) = when (product.status) {
                        ProductStatus.LIVE -> ext.emeraldSoft to ext.emerald
                        ProductStatus.BETA -> StatusWarningSoft to StatusWarning
                        ProductStatus.COMING_SOON -> ext.borderSubtle.copy(alpha = 0.4f) to ext.textTertiary
                    }
                    StatusPill(product.status.label.uppercase(), bg, fg)
                    StatusPill(product.category.label, ext.borderSubtle.copy(alpha = 0.35f), MaterialTheme.colorScheme.onSurfaceVariant)
                    if (product.isPaid) {
                        StatusPill("MEMBERS", BadgeGoldSoft, BadgeGold)
                    }
                }
            }
        }
    }
}
