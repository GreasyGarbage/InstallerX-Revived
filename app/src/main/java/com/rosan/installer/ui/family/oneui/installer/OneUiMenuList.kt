// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.oneui.installer

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import com.rosan.installer.R
import com.rosan.installer.domain.settings.model.app.NamedPackage
import com.rosan.installer.domain.settings.model.config.InstallerMode
import com.rosan.installer.ui.feature.installer.InstallerViewAction
import com.rosan.installer.ui.feature.installer.InstallerViewModel
import com.rosan.installer.ui.feature.installer.menu.ExtendedMenuEntity
import com.rosan.installer.ui.feature.installer.menu.InstallExtendedMenuAction

/** The install options as a One UI settings list: values in the accent colour, switches for flags. */
@Composable
internal fun OneUiMenuList(
    entities: List<ExtendedMenuEntity>,
    viewModel: InstallerViewModel,
    installFlags: Int,
    installerMode: InstallerMode,
    selectedInstallerPackageName: String?,
    managedPackages: List<NamedPackage>,
    availableUsers: Map<Int, String>,
    defaultInstallerFromSettings: String?,
) {
    val haptic = LocalHapticFeedback.current
    OneUiDialogList {
        items(entities, key = { it.menuItem.nameResourceId }) { entity ->
            val title = stringResource(entity.menuItem.nameResourceId)
            val description = entity.menuItem.description ?: entity.menuItem.descriptionResourceId?.let { stringResource(it) }
            when (entity.action) {
                is InstallExtendedMenuAction.CustomizeInstallerMode -> {
                    val packageIndex = managedPackages.indexOfFirst { it.packageName == selectedInstallerPackageName }
                    val options = listOf(
                        stringResource(R.string.config_installer_mode_self),
                        stringResource(R.string.config_installer_mode_initiator),
                        stringResource(R.string.config_follow_settings),
                    ) + managedPackages.map { it.name }
                    val selected = when (installerMode) {
                        InstallerMode.Self -> 0

                        InstallerMode.Initiator -> 1

                        InstallerMode.Custom ->
                            if (selectedInstallerPackageName == defaultInstallerFromSettings || packageIndex < 0) 2 else packageIndex + 3
                    }
                    OneUiDropdownRow(
                        title = title,
                        value = options[selected],
                        options = options,
                        selectedIndex = selected,
                        onSelect = { index ->
                            val mode = when (index) {
                                0 -> InstallerMode.Self
                                1 -> InstallerMode.Initiator
                                else -> InstallerMode.Custom
                            }
                            viewModel.dispatch(InstallerViewAction.SetInstallerMode(mode))
                            if (index == 2) viewModel.dispatch(InstallerViewAction.SetInstaller(defaultInstallerFromSettings))
                            if (index > 2) viewModel.dispatch(InstallerViewAction.SetInstaller(managedPackages[index - 3].packageName))
                        },
                    )
                }

                is InstallExtendedMenuAction.CustomizeUser -> {
                    val users = availableUsers.entries.toList()
                    OneUiDropdownRow(
                        title = title,
                        value = description.orEmpty(),
                        options = users.map { (id, name) -> "$name ($id)" },
                        selectedIndex = users.indexOfFirst { it.value == description },
                        onSelect = { viewModel.dispatch(InstallerViewAction.SetTargetUser(users[it].key)) },
                    )
                }

                is InstallExtendedMenuAction.InstallOption -> {
                    val flag = entity.menuItem.action?.value ?: 0
                    OneUiSwitchRow(
                        label = title,
                        description = description,
                        checked = installFlags and flag != 0,
                        onCheckedChange = { enabled ->
                            haptic.performHapticFeedback(HapticFeedbackType.ToggleOn)
                            viewModel.toggleInstallFlag(flag, enabled)
                        },
                        modifier = Modifier.padding(horizontal = OneUiDialogTokens.ListRowPadding),
                        labelSize = OneUiDialogTokens.ListPrimaryTextSize,
                    )
                }

                else -> OneUiListRow(
                    title = title,
                    details = listOfNotNull(description),
                    onClick = { viewModel.dispatch(InstallerViewAction.InstallExtendedSubMenu) },
                )
            }
        }
    }
}
