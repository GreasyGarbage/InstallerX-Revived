// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.oneui.installer

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rosan.installer.ui.theme.InstallerTheme

/**
 * Scrolling list inside a One UI dialog. Hairlines appear at the top and bottom edge while there is
 * more to scroll that way, as in Samsung's alert dialogs.
 */
@Composable
internal fun OneUiDialogList(modifier: Modifier = Modifier, content: LazyListScope.() -> Unit) {
    val state = rememberLazyListState()
    val lineColor = oneUiDialogColors(InstallerTheme.isDark).listDivider
    LazyColumn(
        state = state,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = OneUiDialogTokens.ListMaxHeight)
            .drawWithContent {
                drawContent()
                val inset = OneUiDialogTokens.ListRowPadding.toPx()
                val stroke = 1.dp.toPx()
                if (state.canScrollBackward) {
                    drawLine(lineColor, Offset(inset, stroke / 2), Offset(size.width - inset, stroke / 2), stroke)
                }
                if (state.canScrollForward) {
                    val y = size.height - stroke / 2
                    drawLine(lineColor, Offset(inset, y), Offset(size.width - inset, y), stroke)
                }
            },
        content = content,
    )
}

/** Small grey caption above a group of rows (SESL list subheader). */
@Composable
internal fun OneUiListHeader(text: String, modifier: Modifier = Modifier) {
    val colors = oneUiDialogColors(InstallerTheme.isDark)
    Text(
        text = text,
        color = colors.subtitle,
        fontSize = OneUiDialogTokens.ListSecondaryTextSize,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = OneUiDialogTokens.ListRowPadding, end = OneUiDialogTokens.ListRowPadding, top = 16.dp, bottom = 4.dp),
    )
}

/**
 * One UI list row: 17 sp title over grey 13 sp details, with an optional check mark before or
 * control after the text.
 */
@Composable
internal fun OneUiListRow(
    title: String,
    modifier: Modifier = Modifier,
    details: List<String> = emptyList(),
    detailsColor: Color = Color.Unspecified,
    toggled: Boolean? = null,
    leading: @Composable (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = oneUiDialogColors(InstallerTheme.isDark)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(if (pressed) 0.98f else 1f, label = "oneUiRowPress")
    val pressColor by animateColorAsState(if (pressed) colors.pressed else Color.Transparent, label = "oneUiRowColor")

    Row(
        modifier = modifier
            .fillMaxWidth()
            .scale(pressScale)
            .clip(RoundedCornerShape(OneUiDialogTokens.ListPressCorner))
            .background(pressColor)
            .then(
                if (onClick != null) {
                    Modifier.clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .then(
                if (toggled != null) {
                    Modifier.semantics {
                        role = Role.Checkbox
                        toggleableState = ToggleableState(toggled)
                    }
                } else {
                    Modifier
                },
            )
            .heightIn(min = OneUiDialogTokens.ListRowMinHeight)
            .padding(horizontal = OneUiDialogTokens.ListRowPadding, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        leading?.invoke()
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = colors.title, fontSize = OneUiDialogTokens.ListPrimaryTextSize)
            details.forEach { line ->
                Text(
                    text = line,
                    color = if (detailsColor == Color.Unspecified) colors.subtitle else detailsColor,
                    fontSize = OneUiDialogTokens.ListSecondaryTextSize,
                    lineHeight = OneUiDialogTokens.ListSecondaryLineHeight,
                )
            }
        }
        trailing?.invoke()
    }
}

/** SESL check circle: a grey ring that fills with the accent and shows a cut-out tick. */
@Composable
internal fun OneUiCheckMark(checked: Boolean, modifier: Modifier = Modifier) {
    val isDark = InstallerTheme.isDark
    val accent = rememberOneUiAccent(isDark)
    Icon(
        imageVector = if (checked) OneUiIcons.CheckOn else OneUiIcons.CheckOff,
        contentDescription = null,
        tint = if (checked) accent else OneUiDialogTokens.ControlNormal,
        modifier = modifier.size(OneUiDialogTokens.CheckSize),
    )
}

/** SESL radio button: a grey ring, or an accent ring around a dot. */
@Composable
internal fun OneUiRadioMark(selected: Boolean, modifier: Modifier = Modifier) {
    val isDark = InstallerTheme.isDark
    val accent = rememberOneUiAccent(isDark)
    Icon(
        imageVector = if (selected) OneUiIcons.RadioOn else OneUiIcons.CheckOff,
        contentDescription = null,
        tint = if (selected) accent else OneUiDialogTokens.ControlNormal,
        modifier = modifier.size(OneUiDialogTokens.CheckSize),
    )
}

/** Chevron at the end of a row that opens in place. */
@Composable
internal fun OneUiExpandArrow(expanded: Boolean, modifier: Modifier = Modifier) {
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, label = "oneUiExpandArrow")
    Icon(
        imageVector = OneUiIcons.ExpandArrow,
        contentDescription = null,
        tint = oneUiDialogColors(InstallerTheme.isDark).subtitle,
        modifier = modifier
            .size(20.dp)
            .rotate(rotation),
    )
}

/** Row that shows its current value in the accent colour and opens a One UI popup to change it. */
@Composable
internal fun OneUiDropdownRow(
    title: String,
    value: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = InstallerTheme.isDark
    val colors = oneUiDialogColors(isDark)
    val accent = rememberOneUiAccent(isDark)
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OneUiListRow(
            title = title,
            details = listOf(value),
            detailsColor = accent,
            onClick = { expanded = true },
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = RoundedCornerShape(OneUiDialogTokens.CornerRadius),
            containerColor = colors.popup,
            tonalElevation = 0.dp,
        ) {
            options.forEachIndexed { index, option ->
                val selected = index == selectedIndex
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            color = if (selected) accent else colors.title,
                            fontSize = OneUiDialogTokens.PopupTextSize,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    },
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 11.5.dp),
                    onClick = {
                        expanded = false
                        onSelect(index)
                    },
                )
            }
        }
    }
}
