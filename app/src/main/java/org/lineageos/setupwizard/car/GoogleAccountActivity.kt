/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.setupwizard.car

import android.accounts.AccountManager
import android.content.Intent
import android.provider.Settings
import org.lineageos.setupwizard.R
import org.lineageos.setupwizard.util.SetupWizardUtils

/**
 * Automotive with GMS core but without Google's own setup wizard: lets the user sign in, which the
 * Play Store and Android Auto need.
 */
class GoogleAccountActivity : CarSettingsPageActivity() {
    override fun shouldSkip(): Boolean = !SetupWizardUtils.hasGmsCore(this)

    override fun getStatusText(): CharSequence {
        val accounts =
            getSystemService(AccountManager::class.java).getAccountsByType(GOOGLE_ACCOUNT_TYPE)
        return if (accounts.isEmpty()) {
            getString(R.string.car_google_none)
        } else {
            getString(R.string.car_google_added, accounts[0].name)
        }
    }

    override fun getActionTextResId() = R.string.car_google_action

    override fun getSettingsIntent() =
        Intent(Settings.ACTION_ADD_ACCOUNT)
            .putExtra(Settings.EXTRA_ACCOUNT_TYPES, arrayOf(GOOGLE_ACCOUNT_TYPE))

    override val titleResId = R.string.car_google_title
    override val iconResId = R.drawable.ic_account

    companion object {
        private const val GOOGLE_ACCOUNT_TYPE = "com.google"
    }
}
