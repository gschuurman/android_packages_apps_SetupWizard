/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.setupwizard;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.UserManager;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Shown while the user is still locked, e.g. right after Android Automotive switches from the
 * headless system user to the driver. The rest of the wizard needs credential-encrypted storage,
 * and a visible home activity is what lets that user switch (and so the unlock) complete.
 */
public class WaitForUnlockActivity extends AppCompatActivity {

    private final BroadcastReceiver mUnlockReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            startWizard();
        }
    };
    private boolean mReceiverRegistered;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSystemService(UserManager.class).isUserUnlocked()) {
            startWizard();
            return;
        }
        setContentView(R.layout.setup_loading_page);
        registerReceiver(mUnlockReceiver, new IntentFilter(Intent.ACTION_USER_UNLOCKED));
        mReceiverRegistered = true;
    }

    private void startWizard() {
        startActivity(new Intent(this, SetupWizardActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mReceiverRegistered) {
            unregisterReceiver(mUnlockReceiver);
        }
    }
}
