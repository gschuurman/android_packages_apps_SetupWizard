/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.setupwizard.car;

import android.content.Intent;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.provider.Settings;

import org.lineageos.setupwizard.R;
import org.lineageos.setupwizard.util.SetupWizardUtils;

public class CarNetworkActivity extends CarSettingsPageActivity {

    @Override
    protected boolean shouldSkip() {
        if (!SetupWizardUtils.hasWifi(this)
                || SetupWizardUtils.isNetworkConnectedToInternetViaEthernet(this)) {
            return true;
        }
        if (SetupWizardUtils.isOwner(this)) {
            tryEnablingWifi();
        }
        return false;
    }

    @Override
    protected CharSequence getStatusText() {
        final WifiInfo info = getSystemService(WifiManager.class).getConnectionInfo();
        final String ssid = info != null ? WifiInfo.sanitizeSsid(info.getSSID()) : null;
        if (ssid == null || ssid.isEmpty() || WifiManager.UNKNOWN_SSID.equals(ssid)) {
            return getString(R.string.car_network_not_connected);
        }
        return getString(R.string.car_network_connected, ssid);
    }

    @Override
    protected int getActionTextResId() {
        return R.string.car_network_action;
    }

    @Override
    protected Intent getSettingsIntent() {
        return new Intent(Settings.ACTION_WIFI_SETTINGS);
    }

    @Override
    protected int getTitleResId() {
        return R.string.car_network_title;
    }

    @Override
    protected int getIconResId() {
        return R.drawable.ic_wifi;
    }
}
