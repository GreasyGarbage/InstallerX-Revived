// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.domain.settings.model.preferences

/**
 * Visual style of the installer dialog, chosen independently of the app UI family.
 *
 * [FollowTheme] keeps the existing behavior: the dialog matches the Material 3 or Miuix app theme.
 * [OneUi] renders the dialog-based install flow with a One UI styled container.
 */
enum class InstallerDialogStyle(val value: String) {
    FollowTheme("follow_theme"),
    OneUi("one_ui"),
    ;

    companion object {
        fun fromValueOrDefault(value: String?) = entries.find { it.value == value } ?: FollowTheme
    }
}
