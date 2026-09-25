/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.setupwizard.car;

import android.os.Bundle;
import android.os.UserManager;
import android.widget.EditText;

import org.lineageos.setupwizard.BaseSetupWizardActivity;
import org.lineageos.setupwizard.R;

/** Automotive: names the driver profile (the user), which the car UI shows everywhere. */
public class CarProfileActivity extends BaseSetupWizardActivity {

    private EditText mName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setNextText(R.string.next);
        mName = findViewById(R.id.profile_name);
        mName.setText(getSystemService(UserManager.class).getUserName());
    }

    @Override
    protected void onNextPressed() {
        final String name = mName.getText().toString().trim();
        final UserManager userManager = getSystemService(UserManager.class);
        if (!name.isEmpty() && !name.equals(userManager.getUserName())) {
            userManager.setUserName(name);
        }
        super.onNextPressed();
    }

    @Override
    protected int getLayoutResId() {
        return R.layout.car_profile;
    }

    @Override
    protected int getTitleResId() {
        return R.string.car_profile_title;
    }

    @Override
    protected int getIconResId() {
        return R.drawable.ic_person;
    }
}
