package com.noble.browser.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.noble.browser.R
import com.noble.browser.engine.NobleWebViewSurface
import com.noble.browser.ui.components.NobleBookmarksSheet
import com.noble.browser.ui.components.NobleFindInPageBar
import com.noble.browser.ui.components.NobleHistorySheet
import com.noble.browser.ui.components.NobleMenuSheet
import com.noble.browser.ui.components.NobleNewTabPage
import com.noble.browser.ui.components.NobleSettingsSheet
import com.noble.browser.ui.components.NobleShieldsSheet
import com.noble.browser.ui.components.NobleTabSwitcherScreen
import com.noble.browser.ui.components.NobleToolbarBar
import com.noble.browser.ui.icons.LucideIcons
import com.noble.browser.ui.theme.NobleColors
import com.noble.browser.ui.theme.NobleTheme
import kotlin.math.roundToInt

@Composable
fun NobleBrowserApp(viewModel: NobleBrowserViewModel) {
    val state by viewModel.uiState.collectAsState()
    val activeTab = state.activeTab
    val haptic = LocalHapticFeedback.current

    BackHandler(
        enabled = state.showTabSwitcher || state.showFindInPage || activeTab.canGoBack,
    ) {
        when {
            state.showTabSwitcher -> viewModel.setShowTabSwitcher(false)
            state.showFindInPage -> viewModel.setFindInPage(false)
            activeTab.canGoBack -> viewModel.goBack()
        }
    }

    NobleTheme(themeMode = state.settings.themeMode) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding(),
        ) {
            AnimatedContent(
                targetState = state.showTabSwitcher,
                transitionSpec = {
                    if (targetState) {
                        (slideInVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow,
                            ),
                        ) { it / 5 } + fadeIn()) togetherWith fadeOut()
                    } else {
                        fadeIn() togetherWith (slideOutVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow,
                            ),
                        ) { it / 5 } + fadeOut())
                    }
                },
                label = "tabSwitcherTransition",
            ) { showTabs ->
                if (showTabs) {
                    NobleTabSwitcherScreen(
                        tabs = state.tabs,
                        activeTabId = state.activeTabId,
                        activeSpace = state.activeSpace,
                        onSelectSpace = viewModel::selectSpace,
                        onSelectTab = viewModel::selectTab,
                        onTogglePin = viewModel::togglePinTab,
                        onCloseTab = viewModel::closeTab,
                        onNewTab = { isPrivate -> viewModel.openNewTab(isPrivate = isPrivate) },
                        onCloseAll = viewModel::closeAllTabs,
                        onDismiss = { viewModel.setShowTabSwitcher(false) },
                    )
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (!state.settings.bottomToolbar) {
                            NobleToolbarBar(
                                tab = activeTab,
                                tabCount = state.tabs.size,
                                bottomMode = false,
                                onNavigate = viewModel::navigateToInput,
                                onBack = viewModel::goBack,
                                onForward = viewModel::goForward,
                                onReloadOrStop = viewModel::reloadOrStop,
                                onOpenShields = { viewModel.setShowShieldsSheet(true) },
                                onQuickToggleShields = viewModel::toggleShieldsMaster,
                                onOpenTabs = { viewModel.setShowTabSwitcher(true) },
                                onNewTab = { viewModel.openNewTab(isPrivate = false) },
                                onNewPrivateTab = { viewModel.openNewTab(isPrivate = true) },
                                onSwitchAdjacentTab = viewModel::switchAdjacentTab,
                                onOpenMenu = { viewModel.setShowMenuSheet(true) },
                            )
                        }

                        AnimatedVisibility(visible = state.showFindInPage) {
                            NobleFindInPageBar(
                                query = state.findQuery,
                                onQueryChange = viewModel::updateFindQuery,
                                onPrev = { viewModel.findNext(forward = false) },
                                onNext = { viewModel.findNext(forward = true) },
                                onClose = { viewModel.setFindInPage(false) },
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                        ) {
                            if (activeTab.isNewTab) {
                                NobleNewTabPage(
                                    isPrivate = activeTab.isPrivate,
                                    activeSpace = state.activeSpace,
                                    totalBlockedLifetime = state.totalBlockedLifetime,
                                    bookmarks = state.bookmarks,
                                    onSelectSpace = viewModel::selectSpace,
                                    onOpenShields = { viewModel.setShowShieldsSheet(true) },
                                    onOpenSettings = { viewModel.setShowSettingsSheet(true) },
                                    onOpenUrl = viewModel::navigateToInput,
                                )
                            } else {
                                NobleWebViewSurface(
                                    tab = activeTab,
                                    pool = viewModel.webViewPool,
                                    desktopMode = state.settings.desktopMode,
                                    callbacks = viewModel.webCallbacks,
                                    modifier = Modifier.fillMaxSize(),
                                )

                                // Smooth Edge Back Swipe Zone
                                if (activeTab.canGoBack) {
                                    var backDrag by remember { mutableFloatStateOf(0f) }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.CenterStart)
                                            .width(22.dp)
                                            .fillMaxHeight()
                                            .pointerInput(activeTab.id) {
                                                detectHorizontalDragGestures(
                                                    onDragStart = { backDrag = 0f },
                                                    onHorizontalDrag = { _, dragAmount ->
                                                        if (dragAmount > 0 || backDrag > 0) {
                                                            backDrag = (backDrag + dragAmount).coerceIn(0f, 160f)
                                                        }
                                                    },
                                                    onDragEnd = {
                                                        if (backDrag > 75f) {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            viewModel.goBack()
                                                        }
                                                        backDrag = 0f
                                                    },
                                                    onDragCancel = { backDrag = 0f },
                                                )
                                            },
                                    )
                                    if (backDrag > 12f) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.CenterStart)
                                                .offset { IntOffset((backDrag * 0.4f).roundToInt(), 0) }
                                                .padding(start = 8.dp)
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(NobleColors.RoyalCobalt)
                                                .border(1.dp, NobleColors.IceMist.copy(alpha = 0.5f), CircleShape),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = LucideIcons.ArrowLeft,
                                                contentDescription = "Back",
                                                tint = NobleColors.PureWhite,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }

                                // Smooth Edge Forward Swipe Zone
                                if (activeTab.canGoForward) {
                                    var fwdDrag by remember { mutableFloatStateOf(0f) }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.CenterEnd)
                                            .width(22.dp)
                                            .fillMaxHeight()
                                            .pointerInput(activeTab.id) {
                                                detectHorizontalDragGestures(
                                                    onDragStart = { fwdDrag = 0f },
                                                    onHorizontalDrag = { _, dragAmount ->
                                                        if (dragAmount < 0 || fwdDrag < 0) {
                                                            fwdDrag = (fwdDrag + dragAmount).coerceIn(-160f, 0f)
                                                        }
                                                    },
                                                    onDragEnd = {
                                                        if (fwdDrag < -75f) {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            viewModel.goForward()
                                                        }
                                                        fwdDrag = 0f
                                                    },
                                                    onDragCancel = { fwdDrag = 0f },
                                                )
                                            },
                                    )
                                    if (fwdDrag < -12f) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.CenterEnd)
                                                .offset { IntOffset((fwdDrag * 0.4f).roundToInt(), 0) }
                                                .padding(end = 8.dp)
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(NobleColors.RoyalCobalt)
                                                .border(1.dp, NobleColors.IceMist.copy(alpha = 0.5f), CircleShape),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = LucideIcons.ArrowRight,
                                                contentDescription = stringResource(R.string.forward),
                                                tint = NobleColors.PureWhite,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (state.settings.bottomToolbar) {
                            NobleToolbarBar(
                                tab = activeTab,
                                tabCount = state.tabs.size,
                                bottomMode = true,
                                onNavigate = viewModel::navigateToInput,
                                onBack = viewModel::goBack,
                                onForward = viewModel::goForward,
                                onReloadOrStop = viewModel::reloadOrStop,
                                onOpenShields = { viewModel.setShowShieldsSheet(true) },
                                onQuickToggleShields = viewModel::toggleShieldsMaster,
                                onOpenTabs = { viewModel.setShowTabSwitcher(true) },
                                onNewTab = { viewModel.openNewTab(isPrivate = false) },
                                onNewPrivateTab = { viewModel.openNewTab(isPrivate = true) },
                                onSwitchAdjacentTab = viewModel::switchAdjacentTab,
                                onOpenMenu = { viewModel.setShowMenuSheet(true) },
                            )
                        }
                    }
                }
            }

            if (state.showShieldsSheet) {
                NobleShieldsSheet(
                    tab = activeTab,
                    onDismiss = { viewModel.setShowShieldsSheet(false) },
                    onUpdateShields = viewModel::updateActiveTabShields,
                )
            }

            if (state.showMenuSheet) {
                NobleMenuSheet(
                    activeTab = activeTab,
                    isBookmarked = viewModel.isCurrentUrlBookmarked(),
                    desktopMode = state.settings.desktopMode,
                    onDismiss = { viewModel.setShowMenuSheet(false) },
                    onNewTab = { viewModel.openNewTab(isPrivate = false) },
                    onNewPrivateTab = { viewModel.openNewTab(isPrivate = true) },
                    onToggleBookmark = viewModel::toggleBookmarkForActiveTab,
                    onTogglePin = { viewModel.togglePinTab(activeTab.id) },
                    onOpenBookmarks = { viewModel.setShowBookmarksSheet(true) },
                    onOpenHistory = { viewModel.setShowHistorySheet(true) },
                    onFindInPage = { viewModel.setFindInPage(true) },
                    onToggleDesktopMode = {
                        viewModel.updateSettings { it.copy(desktopMode = !it.desktopMode) }
                        if (!activeTab.isNewTab) viewModel.reloadOrStop()
                    },
                    onOpenSettings = { viewModel.setShowSettingsSheet(true) },
                )
            }

            if (state.showBookmarksSheet) {
                NobleBookmarksSheet(
                    bookmarks = state.bookmarks,
                    onOpenUrl = viewModel::navigateToInput,
                    onRemove = viewModel::removeBookmark,
                    onDismiss = { viewModel.setShowBookmarksSheet(false) },
                )
            }

            if (state.showHistorySheet) {
                NobleHistorySheet(
                    history = state.history,
                    onOpenUrl = viewModel::navigateToInput,
                    onClearAll = viewModel::clearHistory,
                    onDismiss = { viewModel.setShowHistorySheet(false) },
                )
            }

            if (state.showSettingsSheet) {
                NobleSettingsSheet(
                    settings = state.settings,
                    onUpdateSettings = viewModel::updateSettings,
                    onDismiss = { viewModel.setShowSettingsSheet(false) },
                )
            }
        }
    }
}
