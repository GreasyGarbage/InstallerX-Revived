// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.oneui.installer

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.rosan.installer.ui.family.md3.installer.dialog.DialogButton
import com.rosan.installer.ui.theme.InstallerTheme

/**
 * One UI dialog button bar: borderless bold text buttons separated by short vertical dividers.
 *
 * The shared dialog builders list the primary action first. One UI places the dismissive action
 * on the left and the primary action on the right, so the order is reversed. Up to three buttons
 * share one row; longer lists are split into rows of two.
 */
@Composable
fun OneUiDialogButtonBar(buttons: List<DialogButton>, modifier: Modifier = Modifier) {
    if (buttons.isEmpty()) return
    val ordered = buttons.asReversed()
    val rows = if (ordered.size <= 3) listOf(ordered) else ordered.chunked(2)
    Column(modifier = modifier.fillMaxWidth()) {
        rows.forEach { row -> OneUiDialogButtonRow(row) }
    }
}

/**
 * As the stock button bar does, each button takes the width of its label plus an equal share of
 * the room that is left. When the labels don't fit side by side, the buttons are stacked with the
 * primary action on top and without dividers.
 */
@Composable
private fun OneUiDialogButtonRow(buttons: List<DialogButton>) {
    val colors = oneUiDialogColors(InstallerTheme.isDark)
    val textSize = if (buttons.size >= 3) OneUiDialogTokens.ButtonTextSizeThreeButtons else OneUiDialogTokens.ButtonTextSize
    Layout(
        modifier = Modifier.fillMaxWidth(),
        contents = listOf(
            {
                buttons.forEach { button ->
                    OneUiDialogTextButton(
                        button = button,
                        textColor = colors.button,
                        pressedColor = colors.pressed,
                        textSize = textSize,
                    )
                }
            },
            {
                repeat(buttons.size - 1) {
                    Box(
                        modifier = Modifier
                            .size(OneUiDialogTokens.ButtonDividerWidth, OneUiDialogTokens.ButtonDividerHeight)
                            .background(colors.divider),
                    )
                }
            },
        ),
    ) { (labels, separators), constraints ->
        val dividers = separators.map { it.measure(Constraints()) }
        val natural = labels.map { it.maxIntrinsicWidth(Constraints.Infinity) }
        val spare = constraints.maxWidth - natural.sum() - dividers.sumOf { it.width }
        if (spare < 0) {
            val stacked = labels.asReversed().map { it.measure(Constraints.fixedWidth(constraints.maxWidth)) }
            layout(constraints.maxWidth, stacked.sumOf { it.height }) {
                var y = 0
                stacked.forEach {
                    it.placeRelative(0, y)
                    y += it.height
                }
            }
        } else {
            val placeables = labels.mapIndexed { index, label ->
                label.measure(Constraints.fixedWidth(natural[index] + spare / labels.size))
            }
            val height = placeables.maxOf { it.height }
            layout(constraints.maxWidth, height) {
                var x = 0
                placeables.forEachIndexed { index, placeable ->
                    placeable.placeRelative(x, (height - placeable.height) / 2)
                    x += placeable.width
                    dividers.getOrNull(index)?.let {
                        it.placeRelative(x, (height - it.height) / 2)
                        x += it.width
                    }
                }
            }
        }
    }
}

@Composable
private fun OneUiDialogTextButton(
    button: DialogButton,
    textColor: Color,
    pressedColor: Color,
    textSize: TextUnit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    var pressed by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(OneUiDialogTokens.ButtonShapeCorner)

    Box(
        modifier = modifier
            .padding(horizontal = OneUiDialogTokens.ButtonInsetHorizontal)
            .heightIn(min = OneUiDialogTokens.ButtonBarHeight)
            .clip(shape)
            .background(if (pressed && button.enabled) pressedColor else Color.Transparent)
            .semantics {
                role = Role.Button
                if (!button.enabled) disabled()
                onClick(label = button.text) {
                    button.onClick()
                    true
                }
            }
            .pointerInput(button) {
                if (!button.enabled) return@pointerInput
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onLongPress = button.onLongClick?.let { onLongClick ->
                        { _: Offset ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onLongClick()
                        }
                    },
                    onTap = {
                        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                        button.onClick()
                    },
                )
            }
            .alpha(if (button.enabled) 1f else OneUiDialogTokens.DisabledAlpha),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = button.text,
            color = textColor,
            fontSize = textSize,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}
