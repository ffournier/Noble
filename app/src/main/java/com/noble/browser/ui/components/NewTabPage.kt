package com.noble.browser.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noble.browser.R
import com.noble.browser.model.BookmarkItem
import com.noble.browser.model.BrowserSpace
import com.noble.browser.ui.icons.LucideIcons
import com.noble.browser.ui.theme.LocalIsDarkTheme
import com.noble.browser.ui.theme.NobleColors

/**
 * World-class Apple-Zen + Arc Home Screen:
 * - Architectural Glass Hero Card with inline Command Omnibox
 * - Asymmetric Privacy Ring Card (circular progress ring + stacked metrics)
 * - High-contrast Zen Light & Obsidian Dark palette
 */
@Composable
fun NobleNewTabPage(
    isPrivate: Boolean,
    activeSpace: BrowserSpace,
    totalBlockedLifetime: Long,
    bookmarks: List<BookmarkItem>,
    onSelectSpace: (BrowserSpace) -> Unit,
    onOpenShields: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalIsDarkTheme.current
    val accentInk = NobleColors.accentInk()
    val accentHighlight = NobleColors.accentHighlight()
    val shieldTint = NobleColors.shieldTint()
    val focusManager = LocalFocusManager.current
    var heroQuery by remember { mutableStateOf("") }

    val estimatedKbSaved = totalBlockedLifetime * 42L
    val estimatedTimeSeconds = (totalBlockedLifetime * 50L) / 1000L
    val dotColor = MaterialTheme.colorScheme.onBackground.copy(alpha = if (isDark) 0.055f else 0.07f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Architectural Dot-Grid + Subtle Royal Blue Aura Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isPrivate) NobleColors.PrivateIndigo else NobleColors.RoyalCobalt)
                            .copy(alpha = if (isDark) 0.22f else 0.09f),
                        NobleColors.SignalAzure.copy(alpha = if (isDark) 0.08f else 0.03f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.14f),
                    radius = size.width * 0.85f,
                ),
                radius = size.width * 0.85f,
                center = Offset(size.width * 0.5f, size.height * 0.14f),
            )

            val stepPx = 26.dp.toPx()
            var y = stepPx
            while (y < size.height) {
                var x = stepPx
                while (x < size.width) {
                    drawCircle(
                        color = dotColor,
                        radius = 1.dp.toPx(),
                        center = Offset(x, y),
                    )
                    x += stepPx
                }
                y += stepPx
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Zen Top Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                        .clickable(onClick = onOpenShields),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = LucideIcons.Shield,
                        contentDescription = stringResource(R.string.shield),
                        tint = accentInk,
                        modifier = Modifier.size(18.dp),
                    )
                }

                // Arc Space Switcher Pill in Header
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    BrowserSpace.entries.forEach { space ->
                        val selected = space == activeSpace && !isPrivate
                        val bgColor by animateColorAsState(
                            targetValue = if (selected) NobleColors.RoyalCobalt else Color.Transparent,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "spacePillBg",
                        )
                        val textColor by animateColorAsState(
                            targetValue = if (selected) NobleColors.PureWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "spacePillText",
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(bgColor)
                                .clickable { onSelectSpace(space) }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = space.displayName,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = textColor,
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                        .clickable(onClick = onOpenSettings),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = LucideIcons.Settings,
                        contentDescription = stringResource(R.string.settings),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Architectural Glass Hero Card with Inline Search Command Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.88f else 0.96f))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isPrivate) NobleColors.PrivateIndigo
                            else NobleColors.PureWhite,
                        )
                        .border(
                            1.dp,
                            if (isPrivate) NobleColors.IceMist.copy(alpha = 0.35f)
                            else MaterialTheme.colorScheme.outline,
                            RoundedCornerShape(16.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isPrivate) {
                        Icon(
                            imageVector = LucideIcons.EyeOff,
                            contentDescription = stringResource(R.string.private_space),
                            tint = NobleColors.PureWhite,
                            modifier = Modifier.size(26.dp),
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.ic_noble_emblem),
                            contentDescription = stringResource(R.string.noble_emblem),
                            modifier = Modifier.size(44.dp),
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = if (isPrivate) stringResource(R.string.private_space) else stringResource(R.string.noble_emblem),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = if (isPrivate) {
                        stringResource(R.string.private_space_description)
                    } else {
                        stringResource(R.string.public_space_description)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(18.dp))

                // Prominent Inline Command Search Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = LucideIcons.Search,
                        contentDescription = stringResource(R.string.search),
                        tint = accentHighlight,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (heroQuery.isEmpty()) {
                            Text(
                                text = stringResource(if (isPrivate) R.string.private_search_description else R.string.public_search_description),
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        BasicTextField(
                            value = heroQuery,
                            onValueChange = { heroQuery = it },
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
                                    if (heroQuery.isNotBlank()) {
                                        val q = heroQuery
                                        heroQuery = ""
                                        focusManager.clearFocus()
                                        onOpenUrl(q)
                                    }
                                },
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (heroQuery.isNotEmpty()) {
                        Icon(
                            imageVector = LucideIcons.ArrowRight,
                            contentDescription = stringResource(R.string.go),
                            tint = accentHighlight,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable {
                                    val q = heroQuery
                                    heroQuery = ""
                                    focusManager.clearFocus()
                                    onOpenUrl(q)
                                },
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Asymmetric Privacy Ring Card (Stitch-inspired)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenShields)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Left: Circular Privacy Ring
                Box(
                    modifier = Modifier.size(96.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val ringTrack = MaterialTheme.colorScheme.surfaceVariant
                    val sweep = (totalBlockedLifetime.coerceAtLeast(12L) % 100L).let { 180f + (it * 1.6f) }.coerceAtMost(335f)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 7.dp.toPx()
                        val pad = strokeWidth / 2f
                        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                        drawArc(
                            color = ringTrack,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                        )
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(NobleColors.RoyalCobalt, NobleColors.SignalAzure, NobleColors.LightSky),
                            ),
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = totalBlockedLifetime.toString(),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = stringResource(R.string.blocked),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = accentInk,
                        )
                    }
                }

                Spacer(Modifier.width(16.dp))

                // Right: Stacked Telemetry Rows
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TelemetryMetricRow(
                        label = stringResource(R.string.telemetry_data_saved),
                        value = if (estimatedKbSaved >= 1024) "${estimatedKbSaved / 1024} MB" else "${estimatedKbSaved} KB",
                        accent = accentInk,
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    TelemetryMetricRow(
                        label = stringResource(R.string.telemetry_time_saved),
                        value = "${estimatedTimeSeconds}s faster",
                        accent = shieldTint,
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            // Pinned Favorites Grid
            if (bookmarks.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp, start = 2.dp, end = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.pinned).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = activeSpace.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = accentInk,
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    bookmarks.take(6).chunked(3).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            rowItems.forEach { bm ->
                                val initial = bm.title.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "N"
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                                        .clickable { onOpenUrl(bm.url) }
                                        .padding(vertical = 14.dp, horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isDark) NobleColors.RoyalCobalt.copy(alpha = 0.24f)
                                                else NobleColors.ZenLightCard,
                                            )
                                            .border(
                                                1.dp,
                                                if (isDark) NobleColors.SignalAzure.copy(alpha = 0.45f)
                                                else NobleColors.RoyalCobalt.copy(alpha = 0.22f),
                                                CircleShape,
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = initial,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = accentInk,
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = bm.title,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                            repeat(3 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryMetricRow(
    label: String,
    value: String,
    accent: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = accent,
        )
    }
}
