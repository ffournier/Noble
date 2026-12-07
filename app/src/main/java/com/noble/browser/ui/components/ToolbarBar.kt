package com.noble.browser.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noble.browser.R
import com.noble.browser.model.BrowserTab
import com.noble.browser.ui.icons.LucideIcons
import com.noble.browser.ui.theme.LocalIsDarkTheme
import com.noble.browser.ui.theme.NobleColors
import kotlinx.coroutines.launch

/**
 * Floating Gesture Command Dock with live spring-physics drag feedback:
 * - Swipe up on dock -> Open Arc Spaces & Tabs Drawer (with smooth vertical lift)
 * - Swipe left/right on omnibox -> Switch adjacent tab in Space (with smooth horizontal glide)
 * - Long-press Shields pill -> Quick toggle Shields UP/DOWN
 * - Long-press '+' -> Open Private Space tab
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NobleToolbarBar(
    tab: BrowserTab,
    tabCount: Int,
    bottomMode: Boolean,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onReloadOrStop: () -> Unit,
    onOpenShields: () -> Unit,
    onQuickToggleShields: () -> Unit,
    onOpenTabs: () -> Unit,
    onNewTab: () -> Unit,
    onNewPrivateTab: () -> Unit,
    onSwitchAdjacentTab: (Int) -> Unit,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalIsDarkTheme.current
    val accentInk = NobleColors.accentInk()
    val accentHighlight = NobleColors.accentHighlight()
    val shieldTint = NobleColors.shieldTint()

    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var isFocused by remember { mutableStateOf(false) }
    var textInput by remember(tab.id, tab.url) { mutableStateOf(tab.url) }

    val dockOffsetY = remember { Animatable(0f) }
    val omniboxOffsetX = remember { Animatable(0f) }

    val borderColor by animateColorAsState(
        targetValue = if (isFocused) accentHighlight else MaterialTheme.colorScheme.outline,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "dockBorder",
    )

    LaunchedEffect(tab.url, isFocused) {
        if (!isFocused) {
            textInput = tab.url
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    translationY = dockOffsetY.value
                }
                .border(
                    width = if (isFocused) 1.5.dp else 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(24.dp),
                )
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onVerticalDrag = { _, dragAmount ->
                            scope.launch {
                                val next = (dockOffsetY.value + dragAmount * 0.45f).coerceIn(-64f, 12f)
                                dockOffsetY.snapTo(next)
                            }
                        },
                        onDragEnd = {
                            val dragged = dockOffsetY.value
                            scope.launch {
                                if (dragged < -28f) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onOpenTabs()
                                }
                                dockOffsetY.animateTo(
                                    0f,
                                    spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                                )
                            }
                        },
                        onDragCancel = {
                            scope.launch { dockOffsetY.animateTo(0f, spring()) }
                        },
                    )
                },
            shape = RoundedCornerShape(24.dp),
            color = when {
                tab.isPrivate && isDark -> Color(0xFF141628)
                tab.isPrivate && !isDark -> Color(0xFFEEF0FA)
                else -> MaterialTheme.colorScheme.surface
            },
            tonalElevation = if (isDark) 2.dp else 4.dp,
            shadowElevation = if (isDark) 10.dp else 6.dp,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (tab.isLoading && bottomMode) {
                    LinearProgressIndicator(
                        progress = { (tab.progress.coerceIn(5, 100)) / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp),
                        color = accentHighlight,
                        trackColor = Color.Transparent,
                    )
                }

                // Swipe-up Gesture Handle Pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenTabs)
                        .padding(top = 8.dp, bottom = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .width(34.dp)
                            .height(3.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)),
                    )
                }

                // Command Omnibox Pill (with live horizontal glide to switch tabs)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .graphicsLayer {
                            translationX = omniboxOffsetX.value
                        }
                        .height(42.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(
                            1.dp,
                            if (isFocused) accentHighlight.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline,
                            RoundedCornerShape(15.dp),
                        )
                        .pointerInput(tab.id) {
                            detectHorizontalDragGestures(
                                onHorizontalDrag = { _, dragAmount ->
                                    scope.launch {
                                        val next = (omniboxOffsetX.value + dragAmount * 0.5f).coerceIn(-72f, 72f)
                                        omniboxOffsetX.snapTo(next)
                                    }
                                },
                                onDragEnd = {
                                    val dragged = omniboxOffsetX.value
                                    scope.launch {
                                        if (dragged > 36f) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSwitchAdjacentTab(-1)
                                        } else if (dragged < -36f) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSwitchAdjacentTab(1)
                                        }
                                        omniboxOffsetX.animateTo(
                                            0f,
                                            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                                        )
                                    }
                                },
                                onDragCancel = {
                                    scope.launch { omniboxOffsetX.animateTo(0f, spring()) }
                                },
                            )
                        }
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = when {
                            tab.isNewTab -> LucideIcons.Search
                            tab.isSecure -> LucideIcons.Lock
                            else -> LucideIcons.Globe
                        },
                        contentDescription = stringResource(R.string.status),
                        tint = when {
                            tab.isSecure -> shieldTint
                            tab.isPrivate -> NobleColors.PrivateIndigo
                            else -> accentHighlight
                        },
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(8.dp))

                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (textInput.isEmpty()) {
                            Text(
                                text = stringResource(if (tab.isPrivate) R.string.toolbar_search_private else R.string.toolbar_search_public),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        BasicTextField(
                            value = textInput,
                            onValueChange = { textInput = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.sp,
                            ),
                            cursorBrush = SolidColor(accentHighlight),
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Go,
                                keyboardType = KeyboardType.Uri,
                            ),
                            keyboardActions = KeyboardActions(
                                onGo = {
                                    focusManager.clearFocus()
                                    onNavigate(textInput)
                                },
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { state -> isFocused = state.isFocused },
                        )
                    }

                    if (isFocused && textInput.isNotEmpty()) {
                        IconButton(
                            onClick = { textInput = "" },
                            modifier = Modifier.size(26.dp),
                        ) {
                            Icon(
                                imageVector = LucideIcons.X,
                                contentDescription = stringResource(R.string.clear),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    } else if (!tab.isNewTab) {
                        IconButton(
                            onClick = onReloadOrStop,
                            modifier = Modifier.size(26.dp),
                        ) {
                            Icon(
                                imageVector = if (tab.isLoading) LucideIcons.X else LucideIcons.RotateCw,
                                contentDescription = stringResource(if (tab.isLoading) R.string.stop else R.string.reload),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }

                    Spacer(Modifier.width(6.dp))

                    // Inline Shields Pill (high-contrast in both Zen Light & Obsidian Dark)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when {
                                    tab.shields.enabled && isDark -> NobleColors.RoyalCobalt.copy(alpha = 0.28f)
                                    tab.shields.enabled && !isDark -> NobleColors.RoyalCobalt.copy(alpha = 0.12f)
                                    else -> MaterialTheme.colorScheme.surface
                                },
                            )
                            .border(
                                1.dp,
                                if (tab.shields.enabled) accentHighlight.copy(alpha = 0.45f)
                                else MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(10.dp),
                            )
                            .combinedClickable(
                                onClick = onOpenShields,
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onQuickToggleShields()
                                },
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = LucideIcons.Shield,
                            contentDescription = stringResource(R.string.noble_shields),
                            tint = if (tab.shields.enabled) accentInk else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                        if (tab.blockedCount > 0) {
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (tab.blockedCount > 99) "99+" else tab.blockedCount.toString(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (tab.shields.enabled) accentInk else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Minimal Action Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack, enabled = tab.canGoBack) {
                        Icon(
                            imageVector = LucideIcons.ArrowLeft,
                            contentDescription = stringResource(R.string.back),
                            tint = if (tab.canGoBack) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier.size(19.dp),
                        )
                    }

                    IconButton(onClick = onForward, enabled = tab.canGoForward) {
                        Icon(
                            imageVector = LucideIcons.ArrowRight,
                            contentDescription = stringResource(R.string.forward),
                            tint = if (tab.canGoForward) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier.size(19.dp),
                        )
                    }

                    // Signal Azure '+' (tap: New Tab, long-press: Private Tab)
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(NobleColors.SignalAzure)
                            .combinedClickable(
                                onClick = onNewTab,
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onNewPrivateTab()
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = LucideIcons.Plus,
                            contentDescription = stringResource(R.string.new_tab),
                            tint = NobleColors.PureWhite,
                            modifier = Modifier.size(18.dp),
                        )
                    }

                    // Tab Counter Pill
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .size(width = 28.dp, height = 24.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .border(
                                width = 1.6.dp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(7.dp),
                            )
                            .clickable(onClick = onOpenTabs),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (tabCount > 99) "99" else tabCount.toString(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    IconButton(onClick = onOpenMenu) {
                        Icon(
                            imageVector = LucideIcons.MoreHorizontal,
                            contentDescription = stringResource(R.string.menu),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                if (tab.isLoading && !bottomMode) {
                    LinearProgressIndicator(
                        progress = { (tab.progress.coerceIn(5, 100)) / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp),
                        color = accentHighlight,
                        trackColor = Color.Transparent,
                    )
                }
            }
        }
    }
}
