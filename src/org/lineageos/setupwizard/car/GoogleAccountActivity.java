/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.setupwizard.car;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.content.Intent;
import android.provider.Settings;

import org.lineageos.setupwizard.R;
import org.lineageos.setupwizard.util.SetupWizardUtils;

/**
 * Automotive with GMS core but without Google's own setup wizard: lets the user sign in, which the
 * Play Store and Android Auto need.
 */
public class GoogleAccountActivity extends CarSettingsPageActivity {

    private static final String GOOGLE_ACCOUNT_TYPE = "com.google";

    @Override
    protected boolean shouldSkip() {
        return !SetupWizardUtils.hasGmsCore(this);
    }

    @Override
    protected CharSequence getStatusText() {
        final Account[] accounts =
                getSystemService(AccountManager.class).getAccountsByType(GOOGLE_ACCOUNT_TYPE);
        return accounts.length == 0 ? getString(R.string.car_google_none)
                : getString(R.string.car_google_added, accounts[0].name);
    }

    @Override
    protected int getActionTextResId() {
        return R.string.car_google_action;
    }

    @Override
    protected Intent getSettingsIntent() {
        return new Intent(Settings.ACTION_ADD_ACCOUNT)
                .putExtra(Settings.EXTRA_ACCOUNT_TYPES, new String[] {GOOGLE_ACCOUNT_TYPE});
    }

    @Override
    protected int getTitleResId() {
        return R.string.car_google_title;
    }

    @Override
    protected int getIconResId() {
        return R.drawable.ic_account;
    }
}
