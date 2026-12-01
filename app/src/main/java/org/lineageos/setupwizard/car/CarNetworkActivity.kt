/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.setupwizard.car

import android.content.Intent
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.provider.Settings
import org.lineageos.setupwizard.R
import org.lineageos.setupwizard.util.SetupWizardUtils

class CarNetworkActivity : CarSettingsPageActivity() {
    override fun shouldSkip(): Boolean {
        if (
            !SetupWizardUtils.hasWifi(this) ||
                SetupWizardUtils.isNetworkConnectedToInternetViaEthernet(this)
        ) {
            return true
        }
        if (SetupWizardUtils.isOwner(this)) {
            tryEnablingWifi()
        }
        return false
    }

    override fun getStatusText(): CharSequence {
        val info = getSystemService(WifiManager::class.java).connectionInfo
        val ssid = info?.let { WifiInfo.sanitizeSsid(it.ssid) }
        if (ssid.isNullOrEmpty() || WifiManager.UNKNOWN_SSID == ssid) {
            return getString(R.string.car_network_not_connected)
        }
        return getString(R.string.car_network_connected, ssid)
    }

    override fun getActionTextResId() = R.string.car_network_action

    override fun getSettingsIntent() = Intent(Settings.ACTION_WIFI_SETTINGS)

    override val titleResId = R.string.car_network_title
    override val iconResId = R.drawable.ic_wifi
}
