/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.setupwizard.car

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import com.google.android.setupcompat.util.ResultCodes.RESULT_SKIP
import org.lineageos.setupwizard.R
import org.lineageos.setupwizard.base.BaseSetupWizardActivity

/**
 * Automotive: a wizard page that shows the state of one setting and opens the car Settings screen
 * for it. Car Settings has no setup-flow variants of its screens (they report RESULT_CANCELED on
 * back, which the wizard would treat as "go back"), so the page stays in the wizard and the user
 * moves on with its own Next/Skip buttons.
 */
abstract class CarSettingsPageActivity : BaseSetupWizardActivity() {
    private var status: TextView? = null
    private var action: Button? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (shouldSkip()) {
            finishAction(RESULT_SKIP)
            return
        }
        status = findViewById(R.id.status)
        action = findViewById<Button>(R.id.action).also { it.setOnClickListener { openSettings() } }
    }

    override fun onResume() {
        super.onResume()
        // The user may have just changed the setting in Car Settings.
        status?.text = getStatusText()
        action?.setText(getActionTextResId())
    }

    private fun openSettings() {
        try {
            startActivity(getSettingsIntent())
        } catch (e: ActivityNotFoundException) {
            Log.w(TAG, "No activity for ${getSettingsIntent()}", e)
        }
    }

    protected open fun shouldSkip(): Boolean = false

    protected abstract fun getStatusText(): CharSequence

    protected abstract fun getActionTextResId(): Int

    protected abstract fun getSettingsIntent(): Intent

    override val layoutResId = R.layout.car_settings_page
    override val showSkipButton = true

    companion object {
        private const val TAG = "CarSettingsPageActivity"
    }
}
