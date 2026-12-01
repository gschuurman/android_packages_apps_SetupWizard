/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.setupwizard.car

import android.os.Bundle
import android.os.UserManager
import android.widget.EditText
import org.lineageos.setupwizard.R
import org.lineageos.setupwizard.base.BaseSetupWizardActivity

/** Automotive: names the driver profile (the user), which the car UI shows everywhere. */
class CarProfileActivity : BaseSetupWizardActivity() {
    private lateinit var name: EditText
    private val userManager by lazy { getSystemService(UserManager::class.java) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        name = findViewById(R.id.profile_name)
        name.setText(userManager.userName)
    }

    override fun onNextPressed() {
        val newName = name.text.toString().trim()
        if (newName.isNotEmpty() && newName != userManager.userName) {
            userManager.setUserName(newName)
        }
        super.onNextPressed()
    }

    override val layoutResId = R.layout.car_profile
    override val titleResId = R.string.car_profile_title
    override val iconResId = R.drawable.ic_person
    override val showSkipButton = true
}
