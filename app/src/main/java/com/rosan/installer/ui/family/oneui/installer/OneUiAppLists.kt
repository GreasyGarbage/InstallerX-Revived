// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.oneui.installer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.rosan.installer.R
import com.rosan.installer.data.engine.parser.getSplitDisplayName
import com.rosan.installer.domain.engine.model.packageinfo.AppEntity
import com.rosan.installer.domain.engine.model.packageinfo.PackageAnalysisResult
import com.rosan.installer.domain.session.model.InstallResult
import com.rosan.installer.domain.session.model.SelectInstallEntity
import com.rosan.installer.util.help

/** The parts of one app (base, architecture, language and density splits), grouped by kind. */
@Composable
internal fun OneUiSplitList(groups: List<Pair<String, List<SelectInstallEntity>>>, onToggle: (SelectInstallEntity) -> Unit) {
    OneUiDialogList {
        groups.forEach { (title, entities) ->
            item { OneUiListHeader(title) }
            items(entities) { entity ->
                OneUiListRow(
                    title = entity.app.displayTitle(),
                    details = entity.app.displayDetails(),
                    toggled = entity.selected,
                    leading = { OneUiCheckMark(entity.selected) },
                    onClick = { onToggle(entity) },
                )
            }
        }
    }
}

/** Several apps to install together. An app that comes in more than one version opens to a choice of them. */
@Composable
internal fun OneUiPackageList(
    packages: List<PackageAnalysisResult>,
    onTogglePackage: (String, SelectInstallEntity) -> Unit,
    onSelectVersion: (String, SelectInstallEntity) -> Unit,
) {
    OneUiDialogList {
        items(packages, key = { it.packageName }) { result ->
            val versions = remember(result.appEntities) {
                result.appEntities
                    .filter { it.app is AppEntity.BaseEntity }
                    .sortedByDescending { (it.app as AppEntity.BaseEntity).versionCode }
            }
            if (versions.size <= 1) {
                val entity = versions.firstOrNull() ?: result.appEntities.first()
                OneUiListRow(
                    title = entity.app.displayTitle(),
                    details = entity.app.displayDetails(),
                    toggled = entity.selected,
                    leading = { OneUiCheckMark(entity.selected) },
                    onClick = { onTogglePackage(result.packageName, entity) },
                )
            } else {
                OneUiVersionGroup(result, versions, onSelect = { onSelectVersion(result.packageName, it) })
            }
        }
    }
}

@Composable
private fun OneUiVersionGroup(result: PackageAnalysisResult, versions: List<SelectInstallEntity>, onSelect: (SelectInstallEntity) -> Unit) {
    var expanded by remember { mutableStateOf(versions.any { it.selected }) }
    Column {
        OneUiListRow(
            title = versions.first().app.displayTitle(),
            details = listOf(result.packageName),
            leading = { OneUiCheckMark(versions.any { it.selected }) },
            trailing = { OneUiExpandArrow(expanded) },
            onClick = { expanded = !expanded },
        )
        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(start = 36.dp)) {
                versions.forEach { entity ->
                    val app = entity.app as AppEntity.BaseEntity
                    OneUiListRow(
                        title = stringResource(R.string.installer_version2, app.versionName, app.versionCode),
                        details = listOf(app.data.getSourceTop().toString().removeSuffix("/").substringAfterLast('/')),
                        toggled = entity.selected,
                        leading = { OneUiRadioMark(entity.selected) },
                        onClick = { onSelect(entity) },
                    )
                }
            }
        }
    }
}

/** What became of each app in a batch install. */
@Composable
internal fun OneUiResultList(results: List<InstallResult>) {
    OneUiDialogList {
        items(results) { result ->
            val failure = result.error?.help()
            OneUiListRow(
                title = result.entity.app.displayTitle(),
                details = listOf(
                    when {
                        result.success -> stringResource(R.string.oneui_title_installed)
                        else -> failure ?: stringResource(R.string.oneui_title_not_installed)
                    },
                ),
                detailsColor = if (result.success) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.error
                },
            )
        }
    }
}

@Composable
private fun AppEntity.displayTitle(): String = when (this) {
    is AppEntity.BaseEntity -> label ?: packageName
    is AppEntity.SplitEntity -> getSplitDisplayName(type = type, configValue = configValue, fallbackName = splitName)
    is AppEntity.DexMetadataEntity -> dmName
    is AppEntity.ModuleEntity -> name
}

@Composable
private fun AppEntity.displayDetails(): List<String> = when (this) {
    is AppEntity.BaseEntity -> listOf(packageName, stringResource(R.string.installer_version2, versionName, versionCode))
    is AppEntity.SplitEntity -> listOf(name)
    is AppEntity.DexMetadataEntity -> listOf(packageName)
    is AppEntity.ModuleEntity -> listOf(id, stringResource(R.string.installer_version2, version, versionCode))
}
