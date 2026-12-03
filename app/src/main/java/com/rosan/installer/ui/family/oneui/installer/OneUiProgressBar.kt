// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.oneui.installer

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.rosan.installer.ui.theme.InstallerTheme

/**
 * One UI linear progress bar: a 2 dp line on a pale track, as in Samsung's package installer.
 * Pass null [progress] for the indeterminate sweep.
 */
@Composable
fun OneUiProgressBar(progress: (() -> Float)?, modifier: Modifier = Modifier) {
    val isDark = InstallerTheme.isDark
    val track = if (isDark) Color(0xFF3A3A3E) else Color(0xFFE9E9EC)
    val indicator = Color(0xFF387AFF)

    val sweep = if (progress == null) {
        val transition = rememberInfiniteTransition(label = "oneUiProgress")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Restart),
            label = "oneUiProgressSweep",
        )
        value
    } else {
        0f
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(OneUiDialogTokens.ProgressHeight)
            .semantics {
                progressBarRangeInfo = if (progress == null) {
                    ProgressBarRangeInfo.Indeterminate
                } else {
                    ProgressBarRangeInfo(progress().coerceIn(0f, 1f), 0f..1f)
                }
            },
    ) {
        val y = size.height / 2
        val stroke = size.height
        drawLine(track, Offset(0f, y), Offset(size.width, y), strokeWidth = stroke, cap = StrokeCap.Round)
        if (progress != null) {
            val end = size.width * progress().coerceIn(0f, 1f)
            if (end > 0f) {
                drawLine(indicator, Offset(0f, y), Offset(end, y), strokeWidth = stroke, cap = StrokeCap.Round)
            }
        } else {
            // A segment that grows while it travels across, then restarts.
            val head = sweep * 1.35f * size.width
            val length = size.width * (0.25f + 0.2f * sweep)
            val start = (head - length).coerceIn(0f, size.width)
            val end = head.coerceIn(0f, size.width)
            if (end > start) {
                drawLine(indicator, Offset(start, y), Offset(end, y), strokeWidth = stroke, cap = StrokeCap.Round)
            }
        }
    }
}
