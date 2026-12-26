package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.core.i18n.LocalAppStrings
import com.example.core.preferences.PROTECTED_NAV_TAB_IDS
import com.example.domain.model.NavDestinationCatalog
import com.example.ui.components.EditorialCard
import com.example.ui.components.FloatingGlassNavBar
import com.example.ui.components.StatusPill
import com.example.ui.components.navTabMetaFor
import com.example.ui.theme.CodeSunThemeTokens
import kotlin.math.roundToInt

@Composable
fun NavigationCustomizationScreen(
    activeTabIds: List<String>,
    hapticEnabled: Boolean,
    onToggleTab: (String) -> Unit,
    onReorder: (fromIndex: Int, toIndex: Int) -> Unit,
    onRestoreDefaults: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val ext = CodeSunThemeTokens.colors
    val availableOptions = NavDestinationCatalog.ALL.filter { it.id !in activeTabIds }

    val rowHeightPx = with(LocalDensity.current) { 74.dp.toPx() }
    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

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
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.navCustomizationTitle, style = MaterialTheme.typography.headlineSmall)
            }
        }

        // Live preview
        item {
            EditorialCard(contentPadding = PaddingValues(vertical = 14.dp)) {
                Text(
                    text = "LIVE PREVIEW",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.textTertiary,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                Spacer(modifier = Modifier.height(6.dp))
                FloatingGlassNavBar(
                    tabIds = activeTabIds,
                    selectedTabId = activeTabIds.firstOrNull() ?: "home",
                    unreadNotifications = 0,
                    hapticEnabled = false,
                    onSelectTab = {},
                    applySystemBarInsets = false,
                )
            }
        }

        // Active Tabs (Drag-and-drop + accessible Up/Down arrows)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ACTIVE DESTINATIONS (MAX 5) · LONG-PRESS TO DRAG",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.textTertiary,
                    modifier = Modifier.padding(start = 4.dp),
                )
                activeTabIds.forEachIndexed { index, tabId ->
                    val meta = navTabMetaFor(tabId, strings)
                    val isProtected = tabId in PROTECTED_NAV_TAB_IDS
                    val isDragging = draggingId == tabId

                    EditorialCard(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        borderColor = if (isDragging) ext.emerald else ext.borderSubtle,
                        modifier = Modifier
                            .zIndex(if (isDragging) 10f else 0f)
                            .offset {
                                if (isDragging) IntOffset(0, dragOffsetY.roundToInt()) else IntOffset.Zero
                            }
                            .pointerInput(tabId, activeTabIds) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        draggingId = tabId
                                        dragOffsetY = 0f
                                    },
                                    onDragEnd = {
                                        draggingId = null
                                        dragOffsetY = 0f
                                    },
                                    onDragCancel = {
                                        draggingId = null
                                        dragOffsetY = 0f
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        dragOffsetY += dragAmount.y
                                        val currentIdx = activeTabIds.indexOf(tabId)
                                        if (dragOffsetY > rowHeightPx * 0.7f && currentIdx < activeTabIds.lastIndex) {
                                            onReorder(currentIdx, currentIdx + 1)
                                            dragOffsetY -= rowHeightPx
                                        } else if (dragOffsetY < -rowHeightPx * 0.7f && currentIdx > 0) {
                                            onReorder(currentIdx, currentIdx - 1)
                                            dragOffsetY += rowHeightPx
                                        }
                                    },
                                )
                            }
                            .testTag("nav_active_$tabId"),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DragIndicator,
                                contentDescription = "Drag to reorder",
                                tint = ext.textTertiary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ext.emeraldSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(meta.activeIcon, contentDescription = null, tint = ext.emerald, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(meta.label, style = MaterialTheme.typography.titleMedium)
                                if (isProtected) {
                                    Text("Pinned for safe navigation", style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
                                }
                            }
                            if (index > 0) {
                                IconButton(onClick = { onReorder(index, index - 1) }) {
                                    Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move up", modifier = Modifier.size(18.dp))
                                }
                            }
                            if (index < activeTabIds.lastIndex) {
                                IconButton(onClick = { onReorder(index, index + 1) }) {
                                    Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move down", modifier = Modifier.size(18.dp))
                                }
                            }
                            if (isProtected) {
                                Icon(Icons.Rounded.Lock, contentDescription = "Protected", tint = ext.textTertiary, modifier = Modifier.padding(end = 8.dp).size(16.dp))
                            } else {
                                IconButton(onClick = { onToggleTab(tabId) }) {
                                    Icon(Icons.Rounded.RemoveCircleOutline, contentDescription = "Remove ${meta.label}", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Available Destinations to Add
        if (availableOptions.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "AVAILABLE DESTINATIONS",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.textTertiary,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                    availableOptions.forEach { option ->
                        val meta = navTabMetaFor(option.id, strings)
                        EditorialCard(
                            onClick = { onToggleTab(option.id) },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            modifier = Modifier.testTag("nav_add_${option.id}"),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(meta.inactiveIcon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(meta.label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                StatusPill("ADD", ext.emeraldSoft, ext.emerald)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Rounded.Add, contentDescription = "Add ${meta.label}", tint = ext.emerald, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onRestoreDefaults,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("nav_restore_defaults"),
            ) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.restoreDefaults, style = MaterialTheme.typography.labelLarge)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
