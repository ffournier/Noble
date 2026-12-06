package com.noble.browser.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noble.browser.model.BrowserTab
import com.noble.browser.model.ShieldsConfig
import com.noble.browser.ui.icons.LucideIcons
import com.noble.browser.ui.theme.NobleColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NobleShieldsSheet(
    tab: BrowserTab,
    onDismiss: () -> Unit,
    onUpdateShields: ((ShieldsConfig) -> ShieldsConfig) -> Unit,
) {
    val shields = tab.shields
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (shields.enabled) NobleColors.RoyalCobalt
                                else MaterialTheme.colorScheme.surfaceVariant,
                            )
                            .border(
                                1.dp,
                                if (shields.enabled) NobleColors.SignalAzure else MaterialTheme.colorScheme.outline,
                                CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = LucideIcons.Shield,
                            contentDescription = "Noble Shields",
                            tint = NobleColors.PureWhite,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (shields.enabled) "Shields Active" else "Shields Paused",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = tab.url.ifBlank { "New Tab" },
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Switch(
                    checked = shields.enabled,
                    onCheckedChange = { checked ->
                        onUpdateShields { it.copy(enabled = checked) }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = NobleColors.PureWhite,
                        checkedTrackColor = NobleColors.SignalAzure,
                    ),
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = tab.blockedCount.toString(),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = NobleColors.accentInk(),
                )
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        text = "Trackers & ads blocked",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (tab.blockedDomains.isNotEmpty()) {
                        Text(
                            text = tab.blockedDomains.take(3).joinToString(", "),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(Modifier.height(8.dp))

            ShieldToggleRow(
                title = "Block Trackers & Ads",
                subtitle = "Native C++ filter engine strips ad & telemetry requests",
                checked = shields.blockTrackersAndAds,
                enabled = shields.enabled,
                onCheckedChange = { v -> onUpdateShields { it.copy(blockTrackersAndAds = v) } },
            )
            ShieldToggleRow(
                title = "Upgrade Connections to HTTPS",
                subtitle = "Automatically upgrades insecure HTTP navigations",
                checked = shields.upgradeToHttps,
                enabled = shields.enabled,
                onCheckedChange = { v -> onUpdateShields { it.copy(upgradeToHttps = v) } },
            )
            ShieldToggleRow(
                title = "Block Fingerprinting",
                subtitle = "Reduces cross-site device & canvas tracking surface",
                checked = shields.blockFingerprinting,
                enabled = shields.enabled,
                onCheckedChange = { v -> onUpdateShields { it.copy(blockFingerprinting = v) } },
            )
            ShieldToggleRow(
                title = "Block Scripts",
                subtitle = "Disables JavaScript execution on this tab",
                checked = shields.blockScripts,
                enabled = shields.enabled,
                onCheckedChange = { v -> onUpdateShields { it.copy(blockScripts = v) } },
            )
        }
    }
}

@Composable
private fun ShieldToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = if (enabled) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = NobleColors.PureWhite,
                checkedTrackColor = NobleColors.SignalAzure,
            ),
        )
    }
}
