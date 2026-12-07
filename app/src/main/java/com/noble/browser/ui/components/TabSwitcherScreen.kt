package com.noble.browser.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noble.browser.R
import com.noble.browser.model.BrowserSpace
import com.noble.browser.model.BrowserTab
import com.noble.browser.ui.icons.LucideIcons
import com.noble.browser.ui.theme.NobleColors

/**
 * Arc-inspired Spaces & Tabs Drawer with Pinned strip and Today's Tabs grid.
 */
@Composable
fun NobleTabSwitcherScreen(
    tabs: List<BrowserTab>,
    activeTabId: Long,
    activeSpace: BrowserSpace,
    onSelectSpace: (BrowserSpace) -> Unit,
    onSelectTab: (Long) -> Unit,
    onTogglePin: (Long) -> Unit,
    onCloseTab: (Long) -> Unit,
    onNewTab: (Boolean) -> Unit,
    onCloseAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    val spaceTabs = tabs.filter { it.space == activeSpace }
    val pinnedTabs = spaceTabs.filter { it.isPinned }
    val todayTabs = spaceTabs.filterNot { it.isPinned }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.tab_switcher_title, activeSpace.displayName),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = pluralStringResource(R.plurals.tab_switcher_open, spaceTabs.size),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onCloseAll) {
                        Icon(
                            imageVector = LucideIcons.Trash2,
                            contentDescription = stringResource(R.string.tab_switcher_close_tabs),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = LucideIcons.X,
                            contentDescription = stringResource(R.string.tab_switcher_close_drawer),
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            // Arc Space Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BrowserSpace.entries.forEach { space ->
                    val selected = space == activeSpace
                    val count = tabs.count { it.space == space }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected) NobleColors.RoyalCobalt
                                else MaterialTheme.colorScheme.surface,
                            )
                            .border(
                                1.dp,
                                if (selected) NobleColors.SignalAzure else MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(14.dp),
                            )
                            .clickable { onSelectSpace(space) }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = space.displayName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (selected) NobleColors.PureWhite else MaterialTheme.colorScheme.onSurface,
                        )
                        if (count > 0) {
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = count.toString(),
                                fontSize = 11.sp,
                                color = if (selected) NobleColors.IceMist else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Pinned Strip (Arc-style)
            if (pinnedTabs.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.pinned).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    pinnedTabs.forEach { tab ->
                        val isActive = tab.id == activeTabId
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(
                                    width = if (isActive) 1.5.dp else 1.dp,
                                    color = if (isActive) NobleColors.SignalAzure else MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(14.dp),
                                )
                                .clickable { onSelectTab(tab.id) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = LucideIcons.Pin,
                                contentDescription = null,
                                tint = NobleColors.accentHighlight(),
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = tab.title.ifBlank { stringResource(R.string.new_tab) },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Today's Tabs Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(todayTabs, key = { it.id }) { tab ->
                    val isActive = tab.id == activeTabId
                    Column(
                        modifier = Modifier
                            .height(164.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (tab.isPrivate) Color(0xFF141628)
                                else MaterialTheme.colorScheme.surface,
                            )
                            .border(
                                width = if (isActive) 1.8.dp else 1.dp,
                                color = when {
                                    isActive -> NobleColors.SignalAzure
                                    tab.isPrivate -> NobleColors.PrivateIndigo.copy(alpha = 0.5f)
                                    else -> MaterialTheme.colorScheme.outline
                                },
                                shape = RoundedCornerShape(18.dp),
                            )
                            .clickable { onSelectTab(tab.id) }
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = if (tab.isPrivate) LucideIcons.EyeOff else LucideIcons.Globe,
                                    contentDescription = null,
                                    tint = if (tab.isPrivate) NobleColors.PrivateIndigo else NobleColors.accentHighlight(),
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = tab.title.ifBlank { stringResource(R.string.new_tab) },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = { onTogglePin(tab.id) },
                                    modifier = Modifier.size(24.dp),
                                ) {
                                    Icon(
                                        imageVector = LucideIcons.Pin,
                                        contentDescription = stringResource(R.string.pin_tab),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                                IconButton(
                                    onClick = { onCloseTab(tab.id) },
                                    modifier = Modifier.size(24.dp),
                                ) {
                                    Icon(
                                        imageVector = LucideIcons.X,
                                        contentDescription = stringResource(R.string.close_tab),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(vertical = 8.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.background)
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Text(
                                text = tab.url.ifBlank { stringResource(R.string.noble_new_tab) },
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        if (tab.blockedCount > 0) {
                            Text(
                                text = stringResource(R.string.tab_switcher_blocked, tab.blockedCount),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = NobleColors.shieldTint(),
                            )
                        }
                    }
                }
            }

            // Bottom Floating Action Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = { onNewTab(true) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(LucideIcons.EyeOff, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.priv))
                }
                Button(
                    onClick = { onNewTab(false) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NobleColors.SignalAzure),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(LucideIcons.Plus, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("New Tab")
                }
            }
        }
    }
}
