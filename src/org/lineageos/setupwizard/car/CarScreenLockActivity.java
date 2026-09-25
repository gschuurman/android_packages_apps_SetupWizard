/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.setupwizard.car;

import android.app.KeyguardManager;
import android.app.admin.DevicePolicyManager;
import android.content.Intent;

import org.lineageos.setupwizard.R;

public class CarScreenLockActivity extends CarSettingsPageActivity {

    private boolean isSecure() {
        return getSystemService(KeyguardManager.class).isDeviceSecure();
    }

    @Override
    protected CharSequence getStatusText() {
        return getString(isSecure() ? R.string.car_lockscreen_set : R.string.car_lockscreen_none);
    }

    @Override
    protected int getActionTextResId() {
        return isSecure() ? R.string.car_lockscreen_action_change
                : R.string.car_lockscreen_action_set;
    }

    @Override
    protected Intent getSettingsIntent() {
        // Car Settings has no SETUP_LOCK_SCREEN; this is its PIN / pattern / password chooser.
        return new Intent(DevicePolicyManager.ACTION_SET_NEW_PASSWORD);
    }

    @Override
    protected int getTitleResId() {
        return R.string.car_lockscreen_title;
    }

    @Override
    protected int getIconResId() {
        return R.drawable.ic_lock;
    }
}
