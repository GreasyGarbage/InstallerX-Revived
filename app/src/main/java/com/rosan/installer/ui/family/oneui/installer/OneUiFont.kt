// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.oneui.installer

import android.graphics.fonts.SystemFonts
import android.os.Build
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import java.io.File

/**
 * Samsung's One UI system font (SamsungOne).
 *
 * On One UI, apps that use the platform default font get Roboto; only Samsung's own apps use
 * SamsungOne. The font files are readable by every app, so this looks them up in the system font
 * list and builds a Compose [FontFamily] from them. Devices without SamsungOne, and Android 9,
 * fall back to the default font.
 */
internal object OneUiFont {
    @Volatile
    private var cached: FontFamily? = null

    fun family(): FontFamily = cached ?: resolve().also { cached = it }

    private fun resolve(): FontFamily {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return FontFamily.Default
        val fonts = runCatching { samsungOneFonts() }.getOrNull()
        return if (fonts.isNullOrEmpty()) FontFamily.Default else FontFamily(fonts)
    }

    @OptIn(ExperimentalTextApi::class)
    private fun samsungOneFonts(): List<Font> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return emptyList()

        // Upright SamsungOne text faces, skipping numeral-only, condensed and mono variants.
        val candidates = SystemFonts.getAvailableFonts()
            .mapNotNull { font ->
                val file = font.file ?: return@mapNotNull null
                val name = file.name.lowercase()
                val isTextFace = name.startsWith("samsungone") &&
                    EXCLUDED_NAME_PARTS.none { it in name } &&
                    font.style.slant == android.graphics.fonts.FontStyle.FONT_SLANT_UPRIGHT
                if (isTextFace) file to font.style.weight else null
            }
            .distinct()
        if (candidates.isEmpty()) return emptyList()

        // Prefer the shortest file name per weight (the base script rather than a regional add-on).
        val byWeight: Map<Int, File> = candidates
            .groupBy({ it.second }, { it.first })
            .mapValues { (_, files) -> files.minBy { it.name.length } }

        return if (byWeight.size > 1) {
            byWeight.map { (weight, file) -> Font(file = file, weight = FontWeight(weight)) }
        } else {
            // A single file is usually a variable font: Font(file) sets its 'wght' axis per weight.
            val file = byWeight.values.first()
            VARIABLE_WEIGHTS.map { weight -> Font(file = file, weight = FontWeight(weight)) }
        }
    }

    private val EXCLUDED_NAME_PARTS = listOf("num", "condensed", "mono", "italic", "emoji", "symbol")
    private val VARIABLE_WEIGHTS = listOf(300, 400, 500, 600, 700, 800)
}
