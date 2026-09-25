/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.setupwizard.car;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.provider.Settings;

import org.lineageos.setupwizard.R;
import org.lineageos.setupwizard.util.SetupWizardUtils;

import java.util.ArrayList;
import java.util.List;

public class CarBluetoothActivity extends CarSettingsPageActivity {

    @Override
    protected boolean shouldSkip() {
        return !getPackageManager().hasSystemFeature(PackageManager.FEATURE_BLUETOOTH)
                || SetupWizardUtils.isBluetoothDisabled();
    }

    @Override
    protected CharSequence getStatusText() {
        final List<String> names = new ArrayList<>();
        final BluetoothAdapter adapter = getSystemService(BluetoothManager.class).getAdapter();
        if (adapter != null && checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
                == PackageManager.PERMISSION_GRANTED) {
            for (BluetoothDevice device : adapter.getBondedDevices()) {
                names.add(device.getAlias() != null ? device.getAlias() : device.getAddress());
            }
        }
        return names.isEmpty() ? getString(R.string.car_bluetooth_none)
                : getString(R.string.car_bluetooth_paired, String.join(", ", names));
    }

    @Override
    protected int getActionTextResId() {
        return R.string.car_bluetooth_action;
    }

    @Override
    protected Intent getSettingsIntent() {
        return new Intent(Settings.ACTION_BLUETOOTH_SETTINGS);
    }

    @Override
    protected int getTitleResId() {
        return R.string.car_bluetooth_title;
    }

    @Override
    protected int getIconResId() {
        return R.drawable.ic_bluetooth;
    }
}
