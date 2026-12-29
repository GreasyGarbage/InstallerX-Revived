// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.oneui.installer

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing

/**
 * The indeterminate bar's motion, copied from the animated vector in Samsung's support library.
 * Positions are in that vector's units (a bar 1135 wide) and come out as fractions of the bar.
 */
internal object OneUiProgressMotion {
    /** The animation runs for 1933 ms and restarts about two frames later on the stock dialog. */
    const val PERIOD_MS = 1966L

    private const val BAR_START = 0.406f
    private const val BAR_WIDTH = 1135.1f

    private val SineInOut80 = CubicBezierEasing(0.33f, 0f, 0.2f, 1f)
    private val SineInOut90 = CubicBezierEasing(0.33f, 0f, 0.1f, 1f)

    /** One eased move from [from] to [to], starting at [delay] ms. */
    class Move(
        private val from: Float,
        private val to: Float,
        private val delay: Float,
        private val duration: Float,
        private val easing: Easing = SineInOut90,
    ) {
        fun at(time: Float): Float = from + (to - from) * easing.transform(((time - delay) / duration).coerceIn(0f, 1f))
    }

    /** A segment slides along [shift] while its [tail] and [head] change its length. */
    class Segment(private val shift: Move, private val tail: Move, private val head: Move) {
        fun tailAt(time: Float): Float = toFraction(shift.at(time) + tail.at(time))

        fun headAt(time: Float): Float = toFraction(shift.at(time) + head.at(time))

        private fun toFraction(position: Float): Float = (position - BAR_START) / BAR_WIDTH
    }

    val segments: List<Segment> = listOf(
        Segment(
            shift = Move(134.5f, 1280.5f, 0f, 1283f),
            tail = Move(-810.202f, -140.515f, 350f, 933f, SineInOut80),
            head = Move(-137.646f, -42.459f, 350f, 933f, SineInOut80),
        ),
        Segment(
            shift = Move(131.5f, 1299.5f, 350f, 1200f),
            tail = Move(-535.202f, -156.765f, 566f, 983f),
            head = Move(-137.646f, -105.459f, 566f, 983f),
        ),
        Segment(
            shift = Move(129f, 1300f, 500f, 1250f),
            tail = Move(-385.577f, -156.765f, 500f, 1250f),
            head = Move(-136.021f, -140.459f, 500f, 1250f),
        ),
        Segment(
            shift = Move(130f, 1296.375f, 666f, 1250f),
            tail = Move(-152.23f, -152.23f, 0f, 1f),
            head = Move(-136.107f, -136.107f, 0f, 1f),
        ),
    )
}
