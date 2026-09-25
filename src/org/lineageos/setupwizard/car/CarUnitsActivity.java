/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.setupwizard.car;

import static com.google.android.setupcompat.util.ResultCodes.RESULT_SKIP;

import android.car.Car;
import android.car.VehiclePropertyIds;
import android.car.VehicleUnit;
import android.car.hardware.property.CarPropertyManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.RadioGroup;

import org.lineageos.setupwizard.BaseSetupWizardActivity;
import org.lineageos.setupwizard.R;

/**
 * Automotive: distance and temperature display units, the vehicle properties Car Settings' units
 * screen uses. Skipped when the vehicle HAL exposes neither.
 */
public class CarUnitsActivity extends BaseSetupWizardActivity {

    private static final int AREA_GLOBAL = 0;

    private Car mCar;
    private CarPropertyManager mPropertyManager;
    private RadioGroup mDistance;
    private RadioGroup mTemperature;
    private boolean mHasDistance;
    private boolean mHasTemperature;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mCar = Car.createCar(this);
        mPropertyManager = mCar != null
                ? (CarPropertyManager) mCar.getCarManager(Car.PROPERTY_SERVICE) : null;
        mHasDistance = isSupported(VehiclePropertyIds.DISTANCE_DISPLAY_UNITS);
        mHasTemperature = isSupported(VehiclePropertyIds.HVAC_TEMPERATURE_DISPLAY_UNITS);
        if (!mHasDistance && !mHasTemperature) {
            finishAction(RESULT_SKIP);
            return;
        }
        setNextText(R.string.next);

        mDistance = findViewById(R.id.distance_units);
        mTemperature = findViewById(R.id.temperature_units);
        setupGroup(mHasDistance, R.id.distance_title, mDistance,
                VehiclePropertyIds.DISTANCE_DISPLAY_UNITS, VehicleUnit.MILE, R.id.distance_mi,
                R.id.distance_km);
        setupGroup(mHasTemperature, R.id.temperature_title, mTemperature,
                VehiclePropertyIds.HVAC_TEMPERATURE_DISPLAY_UNITS, VehicleUnit.FAHRENHEIT,
                R.id.temperature_f, R.id.temperature_c);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mCar != null) {
            mCar.disconnect();
        }
    }

    private boolean isSupported(int propertyId) {
        return mPropertyManager != null && mPropertyManager.getCarPropertyConfig(propertyId) != null;
    }

    private void setupGroup(boolean supported, int titleId, RadioGroup group, int propertyId,
            int altUnit, int altButtonId, int defaultButtonId) {
        if (!supported) {
            findViewById(titleId).setVisibility(View.GONE);
            group.setVisibility(View.GONE);
            return;
        }
        int unit = -1;
        try {
            unit = mPropertyManager.getIntProperty(propertyId, AREA_GLOBAL);
        } catch (RuntimeException e) {
            Log.w(TAG, "Cannot read " + VehiclePropertyIds.toString(propertyId), e);
        }
        group.check(unit == altUnit ? altButtonId : defaultButtonId);
    }

    @Override
    protected void onNextPressed() {
        if (mHasDistance) {
            setUnit(VehiclePropertyIds.DISTANCE_DISPLAY_UNITS,
                    mDistance.getCheckedRadioButtonId() == R.id.distance_mi
                            ? VehicleUnit.MILE : VehicleUnit.KILOMETER);
        }
        if (mHasTemperature) {
            setUnit(VehiclePropertyIds.HVAC_TEMPERATURE_DISPLAY_UNITS,
                    mTemperature.getCheckedRadioButtonId() == R.id.temperature_f
                            ? VehicleUnit.FAHRENHEIT : VehicleUnit.CELSIUS);
        }
        super.onNextPressed();
    }

    private void setUnit(int propertyId, int unit) {
        try {
            mPropertyManager.setIntProperty(propertyId, AREA_GLOBAL, unit);
        } catch (RuntimeException e) {
            Log.w(TAG, "Cannot set " + VehiclePropertyIds.toString(propertyId), e);
        }
    }

    @Override
    protected int getLayoutResId() {
        return R.layout.car_units;
    }

    @Override
    protected int getTitleResId() {
        return R.string.car_units_title;
    }

    @Override
    protected int getIconResId() {
        return R.drawable.ic_units;
    }
}
