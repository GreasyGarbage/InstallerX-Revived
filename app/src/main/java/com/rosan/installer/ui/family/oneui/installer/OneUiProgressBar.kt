// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.oneui.installer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.rosan.installer.ui.theme.InstallerTheme

/**
 * One UI linear progress bar, as in Samsung's package installer.
 *
 * Pass null [progress] for the indeterminate animation: four segments that chase each other across
 * the track, with the timings of SESL's `sesl_progress_bar_indeterminate_xsmall`. A recording of the
 * stock installer matches them to within one percent of the bar's width.
 */
@Composable
fun OneUiProgressBar(progress: (() -> Float)?, modifier: Modifier = Modifier) {
    val colors = oneUiDialogColors(InstallerTheme.isDark)
    var elapsed by remember { mutableFloatStateOf(0f) }
    if (progress == null) {
        LaunchedEffect(Unit) {
            val start = withFrameMillis { it }
            while (true) {
                withFrameMillis { elapsed = ((it - start) % OneUiProgressMotion.PERIOD_MS).toFloat() }
            }
        }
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
        val radius = CornerRadius(size.height / 2)
        val track = Path().apply { addRoundRect(RoundRect(Rect(Offset.Zero, size), radius)) }
        drawPath(track, colors.progressTrack)
        clipPath(track) {
            if (progress != null) {
                val width = size.width * progress().coerceIn(0f, 1f)
                if (width > 0f) drawRoundRect(OneUiDialogTokens.ProgressColor, size = Size(width, size.height), cornerRadius = radius)
            } else {
                OneUiProgressMotion.segments.forEach { segment ->
                    val tail = segment.tailAt(elapsed) * size.width
                    val head = segment.headAt(elapsed) * size.width
                    if (head > 0f && tail < size.width) {
                        drawRoundRect(
                            color = OneUiDialogTokens.ProgressColor,
                            topLeft = Offset(tail, 0f),
                            size = Size(head - tail, size.height),
                            cornerRadius = radius,
                        )
                    }
                }
            }
        }
    }
}

/** The bar at the distances the stock installer keeps from the app row and the panel's bottom edge. */
@Composable
fun OneUiInstallProgress(progress: (() -> Float)? = null, belowText: Boolean = false) {
    OneUiProgressBar(
        progress = progress,
        modifier = Modifier.padding(
            top = if (belowText) 12.dp else OneUiDialogTokens.ProgressPaddingTop,
            bottom = OneUiDialogTokens.ProgressPaddingBottom,
        ),
    )
}
