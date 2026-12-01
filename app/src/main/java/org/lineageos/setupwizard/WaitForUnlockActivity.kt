/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.setupwizard

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.os.UserManager
import androidx.appcompat.app.AppCompatActivity

/**
 * Shown while the user is still locked, e.g. right after Android Automotive switches from the
 * headless system user to the driver. The rest of the wizard needs credential-encrypted storage,
 * and a visible home activity is what lets that user switch (and so the unlock) complete.
 */
class WaitForUnlockActivity : AppCompatActivity() {
    private val unlockReceiver =
        object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                startWizard()
            }
        }
    private var receiverRegistered = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (getSystemService(UserManager::class.java).isUserUnlocked) {
            startWizard()
            return
        }
        setContentView(R.layout.setup_loading_page)
        registerReceiver(unlockReceiver, IntentFilter(Intent.ACTION_USER_UNLOCKED))
        receiverRegistered = true
    }

    private fun startWizard() {
        startActivity(
            Intent(this, SetupWizardActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (receiverRegistered) {
            unregisterReceiver(unlockReceiver)
        }
    }
}
