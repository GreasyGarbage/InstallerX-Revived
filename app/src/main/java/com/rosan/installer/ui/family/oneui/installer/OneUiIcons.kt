// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.oneui.installer

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.addPathNodes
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

    /** SESL's checked circle; the tick is cut out of the fill. */
    val CheckOn: ImageVector by lazy {
        ImageVector.Builder("OneUiCheckOn", 20.dp, 20.dp, 80.5f, 80.5f).apply {
            addPath(pathData = addPathNodes(CHECK_ON_PATH), pathFillType = PathFillType.EvenOdd, fill = SolidColor(Color.Black))
        }.build()
    }

    /** SESL's empty check circle, also the empty radio button. */
    val CheckOff: ImageVector by lazy {
        ImageVector.Builder("OneUiCheckOff", 20.dp, 20.dp, 80f, 80f).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 6f) { circle(36f) }
        }.build()
    }

    val RadioOn: ImageVector by lazy {
        ImageVector.Builder("OneUiRadioOn", 20.dp, 20.dp, 80f, 80f).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 8f) { circle(36f) }
            path(fill = SolidColor(Color.Black)) { circle(20f) }
        }.build()
    }

    /** Downward chevron in the One UI line style. */
    val ExpandArrow: ImageVector by lazy {
        ImageVector.Builder("OneUiExpandArrow", 20.dp, 20.dp, 20f, 20f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4.5f, 7.5f)
                lineTo(10f, 13f)
                lineTo(15.5f, 7.5f)
            }
        }.build()
    }

    /** A circle around the middle of an 80 unit viewport. */
    private fun PathBuilder.circle(radius: Float) {
        moveTo(40f, 40f - radius)
        arcTo(radius, radius, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 40f, y1 = 40f + radius)
        arcTo(radius, radius, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 40f, y1 = 40f - radius)
        close()
    }

    private const val CHECK_ON_PATH =
        "M62.11,32.302l-21.528,21.594c-1.12,1.12 -2.604,1.735 -4.182,1.735c-1.581,0 -3.065,-0.616 -4.181,-1.734" +
            "l-13.949,-13.992c-1.443,-1.447 -1.44,-3.79 0.007,-5.232c1.448,-1.444 3.791,-1.44 5.233,0.007l12.89,12.93" +
            "l20.47,-20.533c1.443,-1.448 3.785,-1.45 5.232,-0.007c1.447,1.442 1.451,3.785 0.008,5.232z" +
            "M40.25,0.25c-22.065,0 -40,17.935 -40,40c0,22.064 17.935,40 40,40c22.063,0 40,-17.936 40,-40" +
            "c0,-22.065 -17.937,-40 -40,-40z"
}
