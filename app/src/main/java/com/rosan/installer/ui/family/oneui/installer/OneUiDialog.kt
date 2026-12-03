// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.oneui.installer

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import kotlinx.coroutines.launch

/**
 * Bottom-anchored One UI dialog container.
 *
 * Mirrors Samsung's SESL9 alert dialog: floating 10 dp from the screen edges above the
 * navigation bar, 26 dp corners, light 18 % dim, slide-up enter motion, and a left-aligned
 * header with the icon beside the title and subtitle.
 *
 * Slots follow the existing Material [com.rosan.installer.ui.family.md3.installer.components.PositionDialog]
 * so the same per-stage [com.rosan.installer.ui.family.md3.installer.dialog.DialogParams] can be rendered.
 */
@Composable
fun OneUiDialog(
    isDark: Boolean,
    onDismissRequest: () -> Unit,
    icon: @Composable (() -> Unit)? = null,
    title: @Composable (() -> Unit)? = null,
    subtitle: @Composable (() -> Unit)? = null,
    text: @Composable (() -> Unit)? = null,
    contentSlot: @Composable (() -> Unit)? = null,
    buttons: @Composable (() -> Unit)? = null,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        val colors = oneUiDialogColors(isDark)
        val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect {
            dialogWindow?.setDimAmount(colors.dimAmount)
        }

        val translateY = remember { Animatable(OneUiDialogTokens.EnterTranslatePx) }
        val fadeAlpha = remember { Animatable(0f) }
        LaunchedEffect(Unit) {
            launch {
                translateY.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(OneUiDialogTokens.EnterTranslateDurationMs, easing = OneUiDialogTokens.EnterEasing),
                )
            }
            fadeAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(OneUiDialogTokens.EnterFadeDurationMs, easing = OneUiDialogTokens.EnterEasing),
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(onDismissRequest) {
                    detectTapGestures(onTap = { onDismissRequest() })
                },
        ) {
            val isLargeScreen = maxWidth >= OneUiDialogTokens.LargeScreenThreshold
            val maxPanelHeight = maxHeight * OneUiDialogTokens.MaxHeightFraction
            val shape = RoundedCornerShape(OneUiDialogTokens.CornerRadius)

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(
                        start = OneUiDialogTokens.HorizontalInset,
                        end = OneUiDialogTokens.HorizontalInset,
                        bottom = OneUiDialogTokens.BottomInset,
                    )
                    .then(
                        if (isLargeScreen) {
                            Modifier.width(OneUiDialogTokens.LargeScreenWidth)
                        } else {
                            Modifier.fillMaxWidth()
                        },
                    )
                    .heightIn(max = maxPanelHeight)
                    .graphicsLayer {
                        translationY = translateY.value
                        alpha = fadeAlpha.value
                    }
                    .clip(shape)
                    .background(colors.background)
                    // Consume taps inside the panel so they don't dismiss the dialog.
                    .pointerInput(Unit) { detectTapGestures(onTap = {}) }
                    .animateContentSize(),
            ) {
                OneUiDialogHeader(colors = colors, icon = icon, title = title, subtitle = subtitle)

                val body = contentSlot ?: text
                if (body != null) {
                    Box(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .padding(
                                start = if (contentSlot != null) OneUiDialogTokens.ContentExtraPadding else OneUiDialogTokens.ContentPadding,
                                end = if (contentSlot != null) OneUiDialogTokens.ContentExtraPadding else OneUiDialogTokens.ContentPadding,
                                top = OneUiDialogTokens.SectionSpacing,
                            ),
                    ) {
                        CompositionLocalProvider(
                            LocalContentColor provides colors.body,
                            LocalTextStyle provides LocalTextStyle.current.merge(
                                TextStyle(
                                    color = colors.body,
                                    fontSize = OneUiDialogTokens.BodyTextSize,
                                    lineHeight = OneUiDialogTokens.BodyLineHeight,
                                ),
                            ),
                        ) {
                            body()
                        }
                    }
                }

                if (buttons != null) {
                    Box(
                        modifier = Modifier.padding(
                            start = OneUiDialogTokens.ContentPadding - OneUiDialogTokens.ButtonInsetHorizontal,
                            end = OneUiDialogTokens.ContentPadding - OneUiDialogTokens.ButtonInsetHorizontal,
                            top = OneUiDialogTokens.SectionSpacing,
                            bottom = OneUiDialogTokens.ButtonBarPaddingBottom,
                        ),
                    ) {
                        buttons()
                    }
                } else {
                    Box(modifier = Modifier.size(OneUiDialogTokens.ButtonBarPaddingBottom))
                }
            }
        }
    }
}

@Composable
private fun OneUiDialogHeader(
    colors: OneUiDialogColors,
    icon: @Composable (() -> Unit)?,
    title: @Composable (() -> Unit)?,
    subtitle: @Composable (() -> Unit)?,
) {
    if (icon == null && title == null && subtitle == null) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = OneUiDialogTokens.ContentPadding,
                end = OneUiDialogTokens.ContentPadding,
                top = OneUiDialogTokens.TitlePaddingTop,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(OneUiDialogTokens.IconSpacing),
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier.size(OneUiDialogTokens.IconSize),
                contentAlignment = Alignment.Center,
            ) {
                CompositionLocalProvider(LocalContentColor provides colors.title) {
                    icon()
                }
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            if (title != null) {
                CompositionLocalProvider(
                    LocalContentColor provides colors.title,
                    LocalTextStyle provides LocalTextStyle.current.merge(
                        TextStyle(
                            color = colors.title,
                            fontSize = OneUiDialogTokens.TitleTextSize,
                            fontWeight = FontWeight.Bold,
                        ),
                    ),
                ) {
                    title()
                }
            }
            if (subtitle != null) {
                CompositionLocalProvider(
                    LocalContentColor provides colors.subtitle,
                    LocalTextStyle provides LocalTextStyle.current.merge(
                        TextStyle(
                            color = colors.subtitle,
                            fontSize = OneUiDialogTokens.SubtitleTextSize,
                            fontWeight = FontWeight.Normal,
                        ),
                    ),
                ) {
                    subtitle()
                }
            }
        }
    }
}
