/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.setupwizard.car

import android.app.KeyguardManager
import android.app.admin.DevicePolicyManager
import android.content.Intent
import org.lineageos.setupwizard.R

class CarScreenLockActivity : CarSettingsPageActivity() {
    private val isSecure: Boolean
        get() = getSystemService(KeyguardManager::class.java).isDeviceSecure

    override fun getStatusText(): CharSequence =
        getString(if (isSecure) R.string.car_lockscreen_set else R.string.car_lockscreen_none)

    override fun getActionTextResId() =
        if (isSecure) R.string.car_lockscreen_action_change else R.string.car_lockscreen_action_set

    // Car Settings has no SETUP_LOCK_SCREEN; this is its PIN / pattern / password chooser.
    override fun getSettingsIntent() = Intent(DevicePolicyManager.ACTION_SET_NEW_PASSWORD)

    override val titleResId = R.string.car_lockscreen_title
    override val iconResId = R.drawable.ic_lock
}
