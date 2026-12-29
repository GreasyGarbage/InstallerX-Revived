// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.oneui.installer

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.rosan.installer.R
import com.rosan.installer.ui.family.md3.installer.dialog.DialogParams
import com.rosan.installer.ui.family.md3.installer.dialog.DialogParamsType
import com.rosan.installer.ui.feature.installer.InstallerStage

internal enum class OneUiStageBody { Default, None, Progress }

/**
 * How a stage differs from its shared dialog in One UI.
 *
 * @property title Title above the app row, or null when the stage has no app row and its own title is used.
 * @property nameOnly Show just the app's name, as the stock installer does once it is under way.
 * @property hidesBackgroundButton The stock dialog has no buttons while installing. Tapping beside the
 * dialog already sends the work to the background, so the button only stays where that is turned off.
 */
internal data class OneUiStageLook(
    val title: String? = null,
    val nameOnly: Boolean = false,
    val hasOptions: Boolean = false,
    val body: OneUiStageBody = OneUiStageBody.Default,
    val hidesButtons: Boolean = false,
    val hidesBackgroundButton: Boolean = false,
)

@Composable
internal fun oneUiStageLook(stage: InstallerStage, header: OneUiHeaderState, params: DialogParams): OneUiStageLook = when (stage) {
    is InstallerStage.Resolving, is InstallerStage.Unarchiving -> OneUiStageLook(body = OneUiStageBody.Progress)

    is InstallerStage.Analysing -> OneUiStageLook(body = OneUiStageBody.Progress, hidesButtons = true)

    is InstallerStage.InstallPrepare -> {
        // Nothing to install, or too much of it: a plain message without an app row.
        val hasApp = params.icon.id != DialogParamsType.IconError.id
        OneUiStageLook(title = if (hasApp) header.prepareTitle else null, hasOptions = hasApp)
    }

    is InstallerStage.Installing, is InstallerStage.InstallRetryDowngradeUsingUninstall -> OneUiStageLook(
        title = stringResource(R.string.installer_installing),
        nameOnly = true,
        hidesBackgroundButton = true,
    )

    is InstallerStage.InstallSuccess -> OneUiStageLook(
        title = stringResource(R.string.oneui_title_installed),
        nameOnly = true,
        body = OneUiStageBody.None,
    )

    is InstallerStage.InstallFailed -> OneUiStageLook(title = stringResource(R.string.oneui_title_not_installed))

    is InstallerStage.InstallConfirm -> OneUiStageLook(
        title = stringResource(if (stage.isOwnershipConflict) R.string.oneui_title_update else R.string.oneui_title_install),
    )

    is InstallerStage.UninstallReady -> OneUiStageLook(
        title = stringResource(R.string.oneui_title_uninstall),
        hasOptions = true,
    )

    is InstallerStage.Uninstalling -> OneUiStageLook(
        title = stringResource(R.string.uninstall_progress_text),
        nameOnly = true,
        hidesButtons = true,
    )

    is InstallerStage.UninstallSuccess -> OneUiStageLook(
        title = stringResource(R.string.oneui_title_uninstalled),
        nameOnly = true,
        body = OneUiStageBody.None,
    )

    is InstallerStage.UninstallFailed, is InstallerStage.UninstallResolveFailed -> OneUiStageLook(
        title = stringResource(R.string.oneui_title_not_uninstalled),
    )

    else -> OneUiStageLook()
}
