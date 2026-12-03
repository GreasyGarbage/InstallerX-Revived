// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.oneui.installer

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Thin-stroke icons in the One UI line style; tinted by the caller. */
internal object OneUiIcons {
    val Info: ImageVector by lazy {
        ImageVector.Builder(
            name = "OneUiInfo",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            // Outer circle
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.3f) {
                moveTo(12f, 3f)
                arcTo(9f, 9f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 12f, y1 = 21f)
                arcTo(9f, 9f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 12f, y1 = 3f)
                close()
            }
            // Stem
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
                moveTo(12f, 10.75f)
                lineTo(12f, 16.5f)
            }
            // Dot
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 6.85f)
                arcTo(1f, 1f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 12f, y1 = 8.85f)
                arcTo(1f, 1f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 12f, y1 = 6.85f)
                close()
            }
        }.build()
    }
}
