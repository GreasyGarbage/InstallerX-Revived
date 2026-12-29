// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2025-2026 InstallerX Revived contributors
package com.rosan.installer.domain.settings.provider

import kotlinx.coroutines.flow.Flow

interface SystemEnvProvider {
    val packageName: String

    suspend fun getPackageUid(packageName: String): Int?

    fun isIgnoringBatteryOptimizationsFlow(): Flow<Boolean>

    fun isAdbVerifyEnabledFlow(): Flow<Boolean>

    fun requestIgnoreBatteryOptimization()

    suspend fun authenticateBiometric(isInstaller: Boolean): Boolean

    fun setLauncherAliasEnabled(enabled: Boolean)

    /**
     * Asks the system to add the settings tile to quick settings.
     *
     * @return true when the tile is there, or when this Android version cannot ask for it.
     */
    suspend fun requestSettingsTile(): Boolean

    suspend fun getLatestLogUri(): String?

    fun getWallpaperColorsFlow(): Flow<List<Int>?>
}
