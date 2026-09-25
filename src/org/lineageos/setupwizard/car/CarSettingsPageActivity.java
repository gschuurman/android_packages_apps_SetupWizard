/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.setupwizard.car;

import static com.google.android.setupcompat.util.ResultCodes.RESULT_SKIP;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

import org.lineageos.setupwizard.BaseSetupWizardActivity;
import org.lineageos.setupwizard.R;

/**
 * Automotive: a wizard page that shows the state of one setting and opens the car Settings screen
 * for it. Car Settings has no setup-flow variants of its screens (they report RESULT_CANCELED on
 * back, which the wizard would treat as "go back"), so the page stays in the wizard and the user
 * moves on with its own Next/Skip buttons.
 */
public abstract class CarSettingsPageActivity extends BaseSetupWizardActivity {

    private TextView mStatus;
    private Button mAction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (shouldSkip()) {
            finishAction(RESULT_SKIP);
            return;
        }
        setNextText(R.string.next);
        mStatus = findViewById(R.id.status);
        mAction = findViewById(R.id.action);
        mAction.setOnClickListener(v -> openSettings());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mStatus != null) {
            // The user may have just changed the setting in Car Settings.
            mStatus.setText(getStatusText());
            mAction.setText(getActionTextResId());
        }
    }

    private void openSettings() {
        try {
            startActivity(getSettingsIntent());
        } catch (ActivityNotFoundException e) {
            Log.w(TAG, "No activity for " + getSettingsIntent(), e);
        }
    }

    protected boolean shouldSkip() {
        return false;
    }

    protected abstract CharSequence getStatusText();

    protected abstract int getActionTextResId();

    protected abstract Intent getSettingsIntent();

    @Override
    protected int getLayoutResId() {
        return R.layout.car_settings_page;
    }
}
