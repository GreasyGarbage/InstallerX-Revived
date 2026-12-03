// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.oneui.installer

import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

/**
 * One UI's system font, loaded by the family name Samsung's own widgets use.
 *
 * On One UI, apps that use the platform default font get Roboto; Samsung apps and SESL ask for the
 * "sec" family, which is One UI Sans on One UI 6 and later. Each weight is requested separately so
 * bold titles and buttons get the real bold face of the variable font. Devices without the family
 * fall back to the default font.
 */
internal object OneUiFont {
    private const val FAMILY_NAME = "sec"
    private val WEIGHTS = listOf(
        FontWeight.Light,
        FontWeight.Normal,
        FontWeight.Medium,
        FontWeight.SemiBold,
        FontWeight.Bold,
        FontWeight.ExtraBold,
    )

    @OptIn(ExperimentalTextApi::class)
    val family: FontFamily by lazy {
        FontFamily(WEIGHTS.map { weight -> Font(DeviceFontFamilyName(FAMILY_NAME), weight) })
    }
}
