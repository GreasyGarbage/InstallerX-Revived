// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.oneui.installer

import android.content.res.Configuration
import android.view.ContextThemeWrapper
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.rosan.installer.ui.theme.InstallerTheme
import kotlin.math.max
import kotlin.math.min

/**
 * One UI list row with a label and a trailing SESL switch; the whole row toggles.
 */
@Composable
fun OneUiSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    labelSize: TextUnit = OneUiDialogTokens.SwitchLabelTextSize,
) {
    val colors = oneUiDialogColors(InstallerTheme.isDark)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            // One UI dialog rows don't flash a highlight; the switch animation is the feedback.
            .toggleable(
                value = checked,
                role = Role.Switch,
                interactionSource = null,
                indication = null,
                onValueChange = onCheckedChange,
            )
            .padding(vertical = if (description != null) 8.dp else 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, color = colors.title, fontSize = labelSize)
            if (description != null) {
                Text(
                    text = description,
                    color = colors.subtitle,
                    fontSize = OneUiDialogTokens.SubtitleTextSize,
                    lineHeight = OneUiDialogTokens.ListSecondaryLineHeight,
                )
            }
        }
        OneUiSwitch(checked = checked)
    }
}

/**
 * Plain list of One UI rows under a faint divider, used for the temporary session settings.
 */
@Composable
fun OneUiSettingsList(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val colors = oneUiDialogColors(InstallerTheme.isDark)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.divider.copy(alpha = 0.2f)),
        )
        Spacer(modifier = Modifier.height(6.dp))
        content()
    }
}

/**
 * Visual-only SESL switch: 32×20 dp track, 20 dp thumb with a 2 dp ring in the track colour.
 * The track uses the device's accent (the One UI colour palette when one is set).
 */
@Composable
private fun OneUiSwitch(checked: Boolean) {
    val isDark = InstallerTheme.isDark
    val accent = rememberOneUiAccent(isDark)
    val offColor = if (isDark) Color(0xFF636368) else Color(0xFFA3A3A7)
    val offRing = if (isDark) Color(0xFF8F8F8F) else Color(0xFF8C8C8C)
    val thumbFill = Color(0xFFFCFCFF)

    val trackColor by animateColorAsState(if (checked) accent else offColor, label = "oneUiSwitchTrack")
    val ringColor by animateColorAsState(if (checked) accent else offRing, label = "oneUiSwitchRing")
    val thumbOffset by animateDpAsState(
        if (checked) OneUiDialogTokens.SwitchWidth - OneUiDialogTokens.SwitchHeight else 0.dp,
        label = "oneUiSwitchThumb",
    )

    Box(
        modifier = Modifier
            .size(OneUiDialogTokens.SwitchWidth, OneUiDialogTokens.SwitchHeight)
            .background(trackColor, RoundedCornerShape(OneUiDialogTokens.SwitchHeight / 2)),
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(OneUiDialogTokens.SwitchHeight)
                .background(thumbFill, CircleShape)
                .border(2.dp, ringColor, CircleShape),
        )
    }
}

/**
 * The device accent used by system settings: the One UI colour palette on Galaxy devices, the
 * Material You accent elsewhere. Falls back to SESL's default blue when no usable accent exists.
 */
@Composable
internal fun rememberOneUiAccent(isDark: Boolean): Color {
    val context = LocalContext.current
    return remember(context, isDark) {
        val fallback = Color(0xFF387AFF)
        runCatching {
            val config = Configuration(context.resources.configuration).apply {
                uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
                    if (isDark) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
            }
            val themed = ContextThemeWrapper(
                context.createConfigurationContext(config),
                android.R.style.Theme_DeviceDefault_DayNight,
            )
            val attrs = themed.obtainStyledAttributes(intArrayOf(android.R.attr.colorAccent))
            val argb = try {
                attrs.getColor(0, fallback.toArgb())
            } finally {
                attrs.recycle()
            }
            Color(argb).takeIf { it.isColorful() } ?: fallback
        }.getOrDefault(fallback)
    }
}

/** True when the colour has enough saturation to read as an accent rather than grey. */
private fun Color.isColorful(): Boolean {
    val maxChannel = max(red, max(green, blue))
    val minChannel = min(red, min(green, blue))
    return maxChannel - minChannel > 0.15f
}
