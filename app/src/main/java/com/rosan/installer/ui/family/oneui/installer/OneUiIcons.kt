// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.oneui.installer

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Thin-stroke icons in the One UI line style; tinted by the caller. */
internal object OneUiIcons {
    /**
     * Copy of the info icon on One UI's "Open with" sheet, measured from the device:
     * 20 dp circle with a ~1.7 dp stroke, a 2 dp dot, and a stem with a short top-left flag.
     */
    val Info: ImageVector by lazy {
        ImageVector.Builder(
            name = "OneUiInfo",
            defaultWidth = 20.dp,
            defaultHeight = 20.dp,
            viewportWidth = 20f,
            viewportHeight = 20f,
        ).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f) {
                moveTo(10f, 0.85f)
                arcTo(9.15f, 9.15f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 10f, y1 = 19.15f)
                arcTo(9.15f, 9.15f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 10f, y1 = 0.85f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(8.35f, 8.55f)
                lineTo(10f, 8.55f)
                lineTo(10f, 15.25f)
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(10f, 4.4f)
                arcTo(1.05f, 1.05f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 10f, y1 = 6.5f)
                arcTo(1.05f, 1.05f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 10f, y1 = 4.4f)
                close()
            }
        }.build()
    }
}
