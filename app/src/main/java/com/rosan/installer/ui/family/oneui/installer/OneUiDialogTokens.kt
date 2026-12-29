// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.oneui.installer

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * True while the installer dialog is rendered with the One UI container.
 *
 * Shared Material dialog builders read this to swap their own styling (button rows, centered
 * header alignment, the temporary-settings toggle icon) without duplicating per-stage logic.
 */
val LocalUseOneUiDialog = staticCompositionLocalOf { false }

/**
 * Dimensions and motion taken from Samsung's One UI 9 support library (SESL9) dialog resources.
 */
internal object OneUiDialogTokens {
    val CornerRadius = 26.dp
    val HorizontalInset = 10.dp
    val BottomInset = 8.dp
    val ContentPadding = 24.dp
    val TitlePaddingTop = 24.dp

    // A title without an app row, at the same height as one with it.
    val PlainTitlePaddingTop = 22.dp
    val LargeScreenWidth = 360.dp
    val LargeScreenThreshold = 600.dp

    // sesl_dialog_fixed_height_major
    const val MaxHeightFraction = 0.8f
    val IconSize = 48.dp

    // App row under a question title, measured from the One UI package installer.
    val AppIconSize = 40.dp
    val AppRowPaddingTop = 17.dp
    val AppNameTextSize = 16.sp
    val BadgeTextSize = 11.sp
    val BadgeCorner = 10.dp

    // Title row ⓘ, copied from the One UI "Open with" sheet.
    val InfoIconSize = 20.dp
    val InfoTouchSize = 44.dp
    val InfoTouchInset = 12.dp
    val TitleRowMinHeight = 56.dp
    val IconSpacing = 12.dp
    val SectionSpacing = 16.dp

    // Measured from the package installer: 28 dp from the app row to the buttons.
    val ButtonBarPaddingTop = 28.dp
    val ButtonBarPaddingTopAfterBody = 12.dp

    // Shared Material content already pads itself for a 16 dp dialog edge; this lines it up with 24 dp.
    val ContentExtraPadding = 8.dp

    val ButtonBarHeight = 48.dp
    val ButtonBarPaddingBottom = 16.dp
    val NoButtonsPaddingBottom = 20.dp
    val ButtonInsetHorizontal = 4.dp

    // sesl_dialog_btn_default_ripple_shape_mask: the press highlight is a pill.
    val ButtonShapeCorner = 26.dp
    val ButtonDividerWidth = 1.dp
    val ButtonDividerHeight = 16.dp
    const val ButtonDividerAlpha = 0.23f
    val ButtonTextSize = 17.sp
    val ButtonTextSizeThreeButtons = 16.sp

    val TitleTextSize = 17.sp
    val SubtitleTextSize = 13.sp
    val BodyTextSize = 14.sp
    val BodyLineHeight = 20.sp

    val SwitchLabelTextSize = 15.sp

    // Measured from the One UI package installer's progress bar.
    val ProgressHeight = 2.dp
    val ProgressColor = Color(0xFF387AFF)

    // From the app row to the bar and from the bar to the panel's edge, on top of the usual spacing.
    val ProgressPaddingTop = 45.dp
    val ProgressPaddingBottom = 33.dp

    // sesl_select_dialog_*, sesl_list_subheader_* and sesl_popup_menu_*. The content slot adds 8 dp.
    val ListRowPadding = 16.dp
    val ListRowMinHeight = 48.dp
    val ListPrimaryTextSize = 17.sp
    val ListSecondaryTextSize = 13.sp
    val ListSecondaryLineHeight = 18.sp
    val ListMaxHeight = 400.dp
    val ListPressCorner = 12.dp
    val PopupTextSize = 16.sp
    val CheckSize = 20.dp
    val ControlNormal = Color(0xFFA3A3A7)

    // sesl_switch_track_* / sesl_switch_thumb_*
    val SwitchWidth = 32.dp
    val SwitchHeight = 20.dp

    const val DimAmountLight = 0.18f
    const val DimAmountDark = 0.65f
    const val DisabledAlpha = 0.4f

    // sesl_dialog_enter: 300 ms translate from +100 px and 150 ms fade, both using sine_out_80.
    val EnterEasing = CubicBezierEasing(0.17f, 0.17f, 0.2f, 1f)
    const val EnterTranslateDurationMs = 300
    const val EnterFadeDurationMs = 150
    const val EnterTranslatePx = 100f
}

internal data class OneUiDialogColors(
    val background: Color,
    val title: Color,
    val button: Color,
    val body: Color,
    val subtitle: Color,
    val divider: Color,
    val pressed: Color,
    val listDivider: Color,
    val popup: Color,
    val progressTrack: Color,
    val dimAmount: Float,
)

internal fun oneUiDialogColors(isDark: Boolean): OneUiDialogColors = if (isDark) {
    OneUiDialogColors(
        background = Color(0xFF252528),
        // The stock title is a step dimmer than the buttons.
        title = Color(0xFFE4E4E7),
        button = Color(0xFFFCFCFF),
        body = Color(0xFFE9E9EC),
        subtitle = Color(0xFF99999E),
        divider = Color(0xFFA3A3A7).copy(alpha = OneUiDialogTokens.ButtonDividerAlpha),
        pressed = Color.White.copy(alpha = 0.10f),
        listDivider = Color(0xFF3A3A3D),
        popup = Color(0xFF2D2D30),
        progressTrack = Color(0xFF4B4B4E),
        dimAmount = OneUiDialogTokens.DimAmountDark,
    )
} else {
    OneUiDialogColors(
        background = Color(0xFFFCFCFF),
        title = Color(0xFF010102),
        button = Color(0xFF010102),
        body = Color(0xFF252528),
        subtitle = Color(0xFF636368),
        divider = Color(0xFF848487).copy(alpha = OneUiDialogTokens.ButtonDividerAlpha),
        pressed = Color(0xFF010102).copy(alpha = 0.07f),
        listDivider = Color(0xFFE4E4E7),
        popup = Color(0xFFFCFCFF),
        progressTrack = Color(0xFF17171A).copy(alpha = 0.10f),
        dimAmount = OneUiDialogTokens.DimAmountLight,
    )
}

/**
 * Neutral One UI palette for the Material widgets that the shared dialog builders still draw
 * inside the One UI container (chips, cards, progress indicators, text fields).
 */
internal fun oneUiMaterialColorScheme(isDark: Boolean): ColorScheme {
    val primary = Color(0xFF387AFF)
    return if (isDark) {
        darkColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = Color(0xFF1E3F80),
            onPrimaryContainer = Color(0xFFDCE7FF),
            secondary = Color(0xFFA3A3A7),
            onSecondary = Color(0xFF010102),
            secondaryContainer = Color(0xFF3A3A3E),
            onSecondaryContainer = Color(0xFFE9E9EC),
            tertiaryContainer = Color(0xFF3A3A3E),
            onTertiaryContainer = Color(0xFFE9E9EC),
            background = Color(0xFF252528),
            onBackground = Color(0xFFFCFCFF),
            surface = Color(0xFF252528),
            onSurface = Color(0xFFFCFCFF),
            surfaceVariant = Color(0xFF323236),
            onSurfaceVariant = Color(0xFF99999E),
            surfaceContainerLowest = Color(0xFF1C1C1F),
            surfaceContainerLow = Color(0xFF2B2B2E),
            surfaceContainer = Color(0xFF303034),
            surfaceContainerHigh = Color(0xFF36363A),
            surfaceContainerHighest = Color(0xFF3C3C40),
            outline = Color(0xFF636368),
            outlineVariant = Color(0xFF3A3A3E),
            error = Color(0xFFF56962),
            onError = Color.White,
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = Color(0xFFDCE7FF),
            onPrimaryContainer = Color(0xFF1F5FD6),
            secondary = Color(0xFF636368),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFE9E9EC),
            onSecondaryContainer = Color(0xFF252528),
            tertiaryContainer = Color(0xFFE9E9EC),
            onTertiaryContainer = Color(0xFF252528),
            background = Color(0xFFFCFCFF),
            onBackground = Color(0xFF010102),
            surface = Color(0xFFFCFCFF),
            onSurface = Color(0xFF010102),
            surfaceVariant = Color(0xFFF0F0F3),
            onSurfaceVariant = Color(0xFF636368),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = Color(0xFFF4F4F7),
            surfaceContainer = Color(0xFFF0F0F3),
            surfaceContainerHigh = Color(0xFFEBEBEE),
            surfaceContainerHighest = Color(0xFFE6E6E9),
            outline = Color(0xFFC9C9CD),
            outlineVariant = Color(0xFFE2E2E6),
            error = Color(0xFFD93E36),
            onError = Color.White,
        )
    }
}

/** Start-aligned in the One UI dialog, centered in the Material dialog. */
@Composable
@ReadOnlyComposable
fun oneUiAwareHorizontalAlignment(): Alignment.Horizontal = if (LocalUseOneUiDialog.current) Alignment.Start else Alignment.CenterHorizontally

@Composable
@ReadOnlyComposable
fun oneUiAwareTextAlign(): TextAlign = if (LocalUseOneUiDialog.current) TextAlign.Start else TextAlign.Center

@Composable
@ReadOnlyComposable
fun oneUiAwareArrangement(): Arrangement.Horizontal = if (LocalUseOneUiDialog.current) Arrangement.Start else Arrangement.Center

internal fun Typography.withFontFamily(fontFamily: FontFamily): Typography = copy(
    displayLarge = displayLarge.copy(fontFamily = fontFamily),
    displayMedium = displayMedium.copy(fontFamily = fontFamily),
    displaySmall = displaySmall.copy(fontFamily = fontFamily),
    headlineLarge = headlineLarge.copy(fontFamily = fontFamily),
    headlineMedium = headlineMedium.copy(fontFamily = fontFamily),
    headlineSmall = headlineSmall.copy(fontFamily = fontFamily),
    titleLarge = titleLarge.copy(fontFamily = fontFamily),
    titleMedium = titleMedium.copy(fontFamily = fontFamily),
    titleSmall = titleSmall.copy(fontFamily = fontFamily),
    bodyLarge = bodyLarge.copy(fontFamily = fontFamily),
    bodyMedium = bodyMedium.copy(fontFamily = fontFamily),
    bodySmall = bodySmall.copy(fontFamily = fontFamily),
    labelLarge = labelLarge.copy(fontFamily = fontFamily),
    labelMedium = labelMedium.copy(fontFamily = fontFamily),
    labelSmall = labelSmall.copy(fontFamily = fontFamily),
)

/** Tight line spacing for the header subtitle in the One UI dialog, the Material default otherwise. */
@Composable
@ReadOnlyComposable
fun oneUiAwareSubtitleGap(): Dp = if (LocalUseOneUiDialog.current) 2.dp else 8.dp
