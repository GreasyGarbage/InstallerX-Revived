// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.oneui.installer

import androidx.annotation.StringRes
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.rosan.installer.R
import com.rosan.installer.ui.core.widgets.chip.NoticeModel

/**
 * Header details that the shared prepare-stage builder hands to the One UI dialog.
 *
 * The Material dialog shows these inside its body; the One UI dialog moves them into its header:
 * a question title, the temporary-settings (ⓘ) action at the top end, and notice badges beside
 * the version line. Values are only written when they change, so they never loop recomposition.
 */
@Stable
class OneUiHeaderState {
    var prepareTitle by mutableStateOf<String?>(null)
    var infoAction by mutableStateOf<(() -> Unit)?>(null)
    var notices by mutableStateOf<List<NoticeModel>>(emptyList())
}

val LocalOneUiHeader = staticCompositionLocalOf<OneUiHeaderState?> { null }

/** Question-style title for the prepare stage, chosen from the primary action's label. */
@StringRes
fun oneUiPrepareTitleRes(@StringRes buttonTextId: Int): Int = when (buttonTextId) {
    R.string.upgrade -> R.string.oneui_title_update
    R.string.reinstall -> R.string.oneui_title_reinstall
    R.string.install_anyway -> R.string.oneui_title_install_anyway
    R.string.unarchive -> R.string.oneui_title_unarchive
    else -> R.string.oneui_title_install
}
