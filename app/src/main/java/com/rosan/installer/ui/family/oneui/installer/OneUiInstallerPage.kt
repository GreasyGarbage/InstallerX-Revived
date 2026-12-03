// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.oneui.installer

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.R
import com.rosan.installer.domain.session.repository.InstallerSessionRepository
import com.rosan.installer.ui.family.md3.installer.dialog.dialogGenerateParams
import com.rosan.installer.ui.family.md3.installer.dialog.dialogInnerWidget
import com.rosan.installer.ui.family.md3.installer.dialog.inner.ModuleInstallSheetContent
import com.rosan.installer.ui.feature.common.InstallerEventCollector
import com.rosan.installer.ui.feature.installer.InstallerStage
import com.rosan.installer.ui.feature.installer.InstallerViewAction
import com.rosan.installer.ui.feature.installer.InstallerViewModel
import com.rosan.installer.ui.md3.theme.Material3InstallerTheme
import com.rosan.installer.ui.md3.widgets.chip.InstallInfoChipGroup
import com.rosan.installer.ui.theme.InstallerTheme
import com.rosan.installer.ui.theme.LocalInstallerColorScheme
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import top.yukonga.miuix.kmp.nav.gesture.WindowNavigationEventBridge

/**
 * One UI styled installer dialog.
 *
 * Reuses the Material dialog's per-stage builders ([dialogGenerateParams]) so every install,
 * uninstall and unarchive stage keeps its existing actions, and swaps only the presentation:
 * the [OneUiDialog] container, One UI button bars and a neutral Samsung palette.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OneUiInstallerPage(session: InstallerSessionRepository, viewModel: InstallerViewModel = koinViewModel { parametersOf(session) }) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val stage = uiState.stage
    val isDark = InstallerTheme.isDark
    val colorScheme = remember(isDark) { oneUiMaterialColorScheme(isDark) }
    val header = remember { OneUiHeaderState() }

    LaunchedEffect(session.id) {
        viewModel.dispatch(InstallerViewAction.CollectSession(session))
    }

    InstallerEventCollector(viewModel)

    CompositionLocalProvider(
        LocalInstallerColorScheme provides colorScheme,
        LocalUseOneUiDialog provides true,
        LocalOneUiHeader provides header,
    ) {
        OneUiMaterialTheme(colorScheme = colorScheme) {
            if (stage is InstallerStage.InstallingModule) {
                // Module output is a long scrolling log; keep the existing bottom sheet for it.
                val sheetState = rememberBottomSheetState(
                    initialValue = SheetValue.Hidden,
                    enabledValues = setOf(
                        SheetValue.Hidden,
                        SheetValue.Expanded,
                    ),
                    confirmValueChange = { sheetValue ->
                        if (sheetValue == SheetValue.Hidden) {
                            viewModel.uiState.value.isDismissible
                        } else {
                            true
                        }
                    },
                )

                ModalBottomSheet(
                    onDismissRequest = {
                        if (uiState.isDismissible) {
                            viewModel.dispatch(InstallerViewAction.Close)
                        }
                    },
                    sheetState = sheetState,
                    containerColor = colorScheme.surface,
                    contentColor = colorScheme.onSurface,
                ) {
                    WindowNavigationEventBridge()
                    ModuleInstallSheetContent(
                        rootMode = uiState.rootMode,
                        outputLines = stage.output,
                        isFinished = stage.isFinished,
                        onReboot = { viewModel.dispatch(InstallerViewAction.Reboot("")) },
                        onSoftReboot = { viewModel.dispatch(InstallerViewAction.Reboot("ksud_soft_reboot")) },
                        onClose = { viewModel.dispatch(InstallerViewAction.Close) },
                        colorScheme = colorScheme,
                    )
                }
            } else if (stage !is InstallerStage.Ready) {
                val params = dialogGenerateParams(viewModel)
                val isPrepare = stage is InstallerStage.InstallPrepare
                val headerTitle = when (stage) {
                    is InstallerStage.InstallPrepare -> header.prepareTitle
                    is InstallerStage.Installing -> stringResource(R.string.installer_installing)
                    is InstallerStage.InstallSuccess -> stringResource(R.string.installer_install_success)
                    is InstallerStage.InstallFailed -> stringResource(R.string.installer_install_failed)
                    else -> null
                }
                val notices = header.notices
                val confirmLabel = stringResource(R.string.confirm)
                val badges: (@Composable () -> Unit)? = if (isPrepare && notices.isNotEmpty()) {
                    {
                        InstallInfoChipGroup(
                            notices = notices,
                            confirmLabel = confirmLabel,
                            horizontalAlignment = Alignment.Start,
                        )
                    }
                } else {
                    null
                }

                OneUiDialog(
                    isDark = isDark,
                    onDismissRequest = {
                        val currentUiState = viewModel.uiState.value
                        val currentStage = currentUiState.stage

                        if (currentUiState.isDismissible) {
                            if (currentStage is InstallerStage.InstallConfirm) {
                                viewModel.dispatch(InstallerViewAction.ApproveSession(currentStage.sessionId, false))
                                return@OneUiDialog
                            }

                            if (currentUiState.viewSettings.disableNotificationOnDismiss) {
                                viewModel.dispatch(InstallerViewAction.Close)
                            } else {
                                viewModel.dispatch(InstallerViewAction.Background)
                            }
                        }
                    },
                    headerTitle = headerTitle,
                    onInfoClick = if (isPrepare) header.infoAction else null,
                    badges = badges,
                    icon = dialogInnerWidget(params.icon),
                    title = dialogInnerWidget(params.title),
                    subtitle = dialogInnerWidget(params.subtitle),
                    text = dialogInnerWidget(params.text),
                    contentSlot = dialogInnerWidget(params.content),
                    buttons = dialogInnerWidget(params.buttons),
                )
            }
        }
    }
}

/** Material 3 theme for shared dialog widgets, using Samsung's system font. */
@Composable
private fun OneUiMaterialTheme(colorScheme: ColorScheme, content: @Composable () -> Unit) {
    Material3InstallerTheme(colorScheme = colorScheme) {
        val baseTypography = MaterialTheme.typography
        val typography = remember(baseTypography) { baseTypography.withFontFamily(OneUiFont.family) }
        MaterialTheme(colorScheme = colorScheme, typography = typography, content = content)
    }
}
