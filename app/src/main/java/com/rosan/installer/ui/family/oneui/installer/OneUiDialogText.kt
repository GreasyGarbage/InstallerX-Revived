// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.oneui.installer

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.rosan.installer.R
import com.rosan.installer.ui.family.md3.installer.dialog.DialogButton
import com.rosan.installer.ui.theme.InstallerTheme

/**
 * "old → new" on one line in the header's grey, with the new value standing out: in the title
 * colour, or in red when [isWarning]. Without [old] only the value is shown.
 */
@Composable
internal fun OneUiCompareText(new: String, modifier: Modifier = Modifier, label: String = "", old: String? = null, isWarning: Boolean = false) {
    val colors = oneUiDialogColors(InstallerTheme.isDark)
    val newColor = when {
        isWarning -> MaterialTheme.colorScheme.error
        old != null -> colors.title
        else -> colors.subtitle
    }
    Text(
        text = buildAnnotatedString {
            append(label)
            // Android drops the space at the end of a label like "Size: " when it reads the resource.
            if (label.endsWith(':')) append(' ')
            if (old != null) append("$old → ")
            withStyle(SpanStyle(color = newColor)) { append(new) }
        },
        modifier = modifier,
    )
}

/** Installed and new version: on one line, or on a labelled line each. A positive [order] is a downgrade. */
@Composable
internal fun OneUiVersionCompare(old: String, new: String, order: Int, singleLine: Boolean) {
    if (singleLine) {
        OneUiCompareText(old = old, new = new, isWarning = order > 0)
        return
    }
    val newLabel = when {
        order > 0 -> R.string.downgrade_version_prefix
        order == 0 -> R.string.overwrite_version_prefix
        else -> R.string.upgrade_version_prefix
    }
    Column {
        OneUiCompareText(label = stringResource(R.string.old_version_prefix) + ": ", new = old)
        OneUiCompareText(label = stringResource(newLabel) + ": ", new = new, isWarning = order > 0)
    }
}

/** Error text as One UI shows it: a plain sentence, with the technical details behind a text button. */
@Composable
internal fun OneUiErrorText(message: String, details: String, modifier: Modifier = Modifier, suggestions: @Composable () -> Unit = {}) {
    val colors = oneUiDialogColors(InstallerTheme.isDark)
    var expanded by remember { mutableStateOf(false) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
    ) {
        Text(text = message)
        if (details.isNotBlank() && details != message) {
            Text(
                text = stringResource(if (expanded) R.string.oneui_hide_details else R.string.oneui_show_details),
                color = colors.title,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clickable(interactionSource = null, indication = null) { expanded = !expanded }
                    .padding(vertical = 8.dp),
            )
        }
        if (expanded) {
            SelectionContainer {
                Text(
                    text = details,
                    color = colors.subtitle,
                    fontSize = OneUiDialogTokens.SubtitleTextSize,
                    modifier = Modifier
                        .heightIn(max = 240.dp)
                        .verticalScroll(rememberScrollState()),
                )
            }
        } else {
            suggestions()
        }
    }
}

/** Plain question dialog: title, message and two buttons. */
@Composable
internal fun OneUiConfirmDialog(title: String, message: String, confirmText: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    OneUiDialog(
        isDark = InstallerTheme.isDark,
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        buttons = {
            OneUiDialogButtonBar(
                listOf(
                    DialogButton(confirmText, onClick = onConfirm),
                    DialogButton(stringResource(R.string.cancel), onClick = onDismiss),
                ),
            )
        },
    )
}

/** A way out of an error: its name, what it does, and the whole row to tap. */
@Composable
internal fun OneUiSuggestionRow(title: String, description: String?, onClick: () -> Unit) {
    val colors = oneUiDialogColors(InstallerTheme.isDark)
    val accent = rememberOneUiAccent(InstallerTheme.isDark)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 10.dp),
    ) {
        Text(text = title, color = accent, fontSize = OneUiDialogTokens.SwitchLabelTextSize, fontWeight = FontWeight.SemiBold)
        if (description != null) {
            Text(
                text = description,
                color = colors.subtitle,
                fontSize = OneUiDialogTokens.SubtitleTextSize,
                lineHeight = OneUiDialogTokens.ListSecondaryLineHeight,
            )
        }
    }
}
