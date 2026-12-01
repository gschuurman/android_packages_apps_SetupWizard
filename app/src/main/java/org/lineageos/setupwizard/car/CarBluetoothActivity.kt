/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.setupwizard.car

import android.Manifest
import android.bluetooth.BluetoothManager
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import org.lineageos.setupwizard.R
import org.lineageos.setupwizard.util.SetupWizardUtils

class CarBluetoothActivity : CarSettingsPageActivity() {
    override fun shouldSkip(): Boolean =
        !packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH) ||
            SetupWizardUtils.isBluetoothDisabled()

    override fun getStatusText(): CharSequence {
        val adapter = getSystemService(BluetoothManager::class.java).adapter
        val names =
            if (
                adapter != null &&
                    checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) ==
                        PackageManager.PERMISSION_GRANTED
            ) {
                adapter.bondedDevices.map { it.alias ?: it.address }
            } else {
                emptyList()
            }
        return if (names.isEmpty()) {
            getString(R.string.car_bluetooth_none)
        } else {
            getString(R.string.car_bluetooth_paired, names.joinToString(", "))
        }
    }

    override fun getActionTextResId() = R.string.car_bluetooth_action

    override fun getSettingsIntent() = Intent(Settings.ACTION_BLUETOOTH_SETTINGS)

    override val titleResId = R.string.car_bluetooth_title
    override val iconResId = R.drawable.ic_bluetooth
}
