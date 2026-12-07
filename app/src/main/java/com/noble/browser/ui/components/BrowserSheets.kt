package com.noble.browser.ui.components

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noble.browser.R
import com.noble.browser.engine.NobleNativeBridge
import com.noble.browser.model.BookmarkItem
import com.noble.browser.model.BrowserSettings
import com.noble.browser.model.BrowserTab
import com.noble.browser.model.HistoryItem
import com.noble.browser.model.SearchEngine
import com.noble.browser.model.ThemeMode
import com.noble.browser.ui.icons.LucideIcons
import com.noble.browser.ui.theme.NobleColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NobleMenuSheet(
    activeTab: BrowserTab,
    isBookmarked: Boolean,
    desktopMode: Boolean,
    onDismiss: () -> Unit,
    onNewTab: () -> Unit,
    onNewPrivateTab: () -> Unit,
    onToggleBookmark: () -> Unit,
    onTogglePin: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenHistory: () -> Unit,
    onFindInPage: () -> Unit,
    onToggleDesktopMode: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val context = LocalContext.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
        ) {
            MenuRow(LucideIcons.Plus, stringResource(R.string.new_tab), onNewTab)
            MenuRow(LucideIcons.EyeOff, stringResource(R.string.browser_new_private_tab), onNewPrivateTab)
            MenuRow(
                icon = LucideIcons.Pin,
                label = stringResource(if (activeTab.isPinned) R.string.browser_unpin_tab else R.string.browser_pin_tab),
                onClick = {
                    onTogglePin()
                    onDismiss()
                },
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outline)

            if (!activeTab.isNewTab) {
                MenuRow(
                    icon = LucideIcons.Bookmark,
                    label = stringResource(if (isBookmarked) R.string.browser_remove_bookmarks else R.string.browser_add_bookmarks),
                    onClick = {
                        onToggleBookmark()
                        onDismiss()
                    },
                )
                val shareVia = stringResource(R.string.share_via)
                MenuRow(
                    icon = LucideIcons.Share2,
                    label = stringResource(R.string.share_link),
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            putExtra(Intent.EXTRA_TEXT, activeTab.url)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, shareVia))
                        onDismiss()
                    },
                )
                MenuRow(LucideIcons.Search, stringResource(R.string.browser_find_page), onFindInPage)
            }

            MenuRow(LucideIcons.Bookmark, stringResource(R.string.bookmarks), onOpenBookmarks)
            MenuRow(LucideIcons.History, stringResource(R.string.history), onOpenHistory)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onToggleDesktopMode)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = LucideIcons.Monitor,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.width(14.dp))
                    Text(stringResource(R.string.browser_desktop_site), fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                }
                Switch(
                    checked = desktopMode,
                    onCheckedChange = { onToggleDesktopMode() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = NobleColors.PureWhite,
                        checkedTrackColor = NobleColors.SignalAzure,
                    ),
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outline)
            MenuRow(LucideIcons.Settings, stringResource(R.string.settings), onOpenSettings)
        }
    }
}

@Composable
private fun MenuRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(14.dp))
        Text(label, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NobleBookmarksSheet(
    bookmarks: List<BookmarkItem>,
    onOpenUrl: (String) -> Unit,
    onRemove: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
        ) {
            Text(stringResource(R.string.bookmarks), style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(bottom = 12.dp))
            if (bookmarks.isEmpty()) {
                Text(stringResource(R.string.browser_no_bookmarks), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 20.dp))
            } else {
                LazyColumn(modifier = Modifier.height(340.dp)) {
                    items(bookmarks, key = { it.id }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onOpenUrl(item.url)
                                    onDismiss()
                                }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(item.url, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(onClick = { onRemove(item.id) }) {
                                Icon(LucideIcons.Trash2, contentDescription = stringResource(R.string.remove), tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NobleHistorySheet(
    history: List<HistoryItem>,
    onOpenUrl: (String) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("History", style = MaterialTheme.typography.titleLarge)
                if (history.isNotEmpty()) {
                    TextButton(onClick = onClearAll) {
                        Text("Clear All", color = NobleColors.DangerRose)
                    }
                }
            }
            if (history.isEmpty()) {
                Text("Browsing history is empty.", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 20.dp))
            } else {
                LazyColumn(modifier = Modifier.height(340.dp)) {
                    items(history, key = { it.id }) { item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onOpenUrl(item.url)
                                    onDismiss()
                                }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                        ) {
                            Text(item.title, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(item.url, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NobleSettingsSheet(
    settings: BrowserSettings,
    onUpdateSettings: ((BrowserSettings) -> BrowserSettings) -> Unit,
    onDismiss: () -> Unit,
) {
    val engineName = if (NobleNativeBridge.isLibraryLoaded) NobleNativeBridge.nativeGetEngineName() else "Java Fallback"
    val engineVersion = if (NobleNativeBridge.isLibraryLoaded) NobleNativeBridge.nativeGetEngineVersion() else "N/A"
    val ladybirdLinked = NobleNativeBridge.isLibraryLoaded && NobleNativeBridge.nativeIsLadybirdLinked()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Noble Settings", style = MaterialTheme.typography.titleLarge)
                IconButton(onClick = onDismiss) {
                    Icon(LucideIcons.X, contentDescription = "Close", modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.height(10.dp))

            // Stitch Quick Gestures Guide Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                    .padding(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Quick Gestures", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = "Guide",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = NobleColors.accentInk(),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(NobleColors.RoyalCobalt.copy(alpha = 0.14f))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
                Spacer(Modifier.height(10.dp))
                GestureGuideRow(LucideIcons.ArrowRight, "Swipe omnibox left/right — Switch tabs")
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outline)
                GestureGuideRow(LucideIcons.ChevronUp, "Swipe up on dock — Open Spaces & Tabs")
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outline)
                GestureGuideRow(LucideIcons.Shield, "Long-press Shields — Quick toggle")
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outline)
                GestureGuideRow(LucideIcons.EyeOff, "Long-press '+' — Open Private tab")
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Bottom Command Dock", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    Text("Keep omnibox & actions in thumb reach", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = settings.bottomToolbar,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(bottomToolbar = v) } },
                    colors = SwitchDefaults.colors(checkedThumbColor = NobleColors.PureWhite, checkedTrackColor = NobleColors.SignalAzure),
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outline)

            Text("Search Engine", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = NobleColors.accentInk())
            Spacer(Modifier.height(6.dp))
            SearchEngine.entries.forEach { engine ->
                val selected = settings.searchEngine == engine
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                            1.dp,
                            if (selected) NobleColors.SignalAzure else MaterialTheme.colorScheme.outline,
                            RoundedCornerShape(12.dp),
                        )
                        .clickable { onUpdateSettings { it.copy(searchEngine = engine) } }
                        .padding(horizontal = 10.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(engine.displayName, fontSize = 14.sp)
                    RadioButton(
                        selected = selected,
                        onClick = { onUpdateSettings { it.copy(searchEngine = engine) } },
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outline)

            Text("Appearance", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = NobleColors.accentInk())
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ThemeMode.entries.forEach { mode ->
                    val selected = settings.themeMode == mode
                    val label = when (mode) {
                        ThemeMode.DARK -> "Obsidian"
                        ThemeMode.LIGHT -> "Zen Light"
                        ThemeMode.SYSTEM -> "System"
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) NobleColors.RoyalCobalt else androidx.compose.ui.graphics.Color.Transparent)
                            .clickable { onUpdateSettings { it.copy(themeMode = mode) } }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (selected) NobleColors.PureWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outline)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                    .padding(14.dp),
            ) {
                Text("Engine & Architecture", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = NobleColors.accentInk())
                Spacer(Modifier.height(6.dp))
                Text("Core: $engineName", fontSize = 13.sp)
                Text("Version: $engineVersion", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = "Ladybird LibWebView Static Link: ${if (ladybirdLinked) "ACTIVE" else "BRIDGE MODE (System Surface)"}",
                    fontSize = 12.sp,
                    color = if (ladybirdLinked) NobleColors.shieldTint() else NobleColors.accentInk(),
                )
            }
        }
    }
}

@Composable
private fun GestureGuideRow(icon: ImageVector, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = NobleColors.accentHighlight(),
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(text, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun NobleFindInPageBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Find in page", fontSize = 13.sp) },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onPrev) {
                Icon(LucideIcons.ChevronUp, contentDescription = "Previous", modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onNext) {
                Icon(LucideIcons.ChevronDown, contentDescription = "Next", modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onClose) {
                Icon(LucideIcons.X, contentDescription = "Close find", modifier = Modifier.size(18.dp))
            }
        }
    }
}
