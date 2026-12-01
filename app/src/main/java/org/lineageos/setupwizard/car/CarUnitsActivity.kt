/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.setupwizard.car

import android.car.Car
import android.car.VehiclePropertyIds
import android.car.VehicleUnit
import android.car.hardware.property.CarPropertyManager
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.RadioGroup
import com.google.android.setupcompat.util.ResultCodes.RESULT_SKIP
import org.lineageos.setupwizard.R
import org.lineageos.setupwizard.base.BaseSetupWizardActivity

/**
 * Automotive: distance and temperature display units, the vehicle properties Car Settings' units
 * screen uses. Skipped when the vehicle HAL exposes neither.
 */
class CarUnitsActivity : BaseSetupWizardActivity() {
    private var car: Car? = null
    private var propertyManager: CarPropertyManager? = null
    private lateinit var distance: RadioGroup
    private lateinit var temperature: RadioGroup
    private var hasDistance = false
    private var hasTemperature = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        car = Car.createCar(this)
        propertyManager = car?.getCarManager(Car.PROPERTY_SERVICE) as CarPropertyManager?
        hasDistance = isSupported(VehiclePropertyIds.DISTANCE_DISPLAY_UNITS)
        hasTemperature = isSupported(VehiclePropertyIds.HVAC_TEMPERATURE_DISPLAY_UNITS)
        if (!hasDistance && !hasTemperature) {
            finishAction(RESULT_SKIP)
            return
        }
        distance = findViewById(R.id.distance_units)
        temperature = findViewById(R.id.temperature_units)
        setupGroup(
            hasDistance,
            R.id.distance_title,
            distance,
            VehiclePropertyIds.DISTANCE_DISPLAY_UNITS,
            VehicleUnit.MILE,
            R.id.distance_mi,
            R.id.distance_km,
        )
        setupGroup(
            hasTemperature,
            R.id.temperature_title,
            temperature,
            VehiclePropertyIds.HVAC_TEMPERATURE_DISPLAY_UNITS,
            VehicleUnit.FAHRENHEIT,
            R.id.temperature_f,
            R.id.temperature_c,
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        car?.disconnect()
    }

    private fun isSupported(propertyId: Int) =
        propertyManager?.getCarPropertyConfig(propertyId) != null

    private fun setupGroup(
        supported: Boolean,
        titleId: Int,
        group: RadioGroup,
        propertyId: Int,
        altUnit: Int,
        altButtonId: Int,
        defaultButtonId: Int,
    ) {
        if (!supported) {
            findViewById<View>(titleId).visibility = View.GONE
            group.visibility = View.GONE
            return
        }
        val unit =
            try {
                propertyManager!!.getIntProperty(propertyId, AREA_GLOBAL)
            } catch (e: RuntimeException) {
                Log.w(TAG, "Cannot read ${VehiclePropertyIds.toString(propertyId)}", e)
                -1
            }
        group.check(if (unit == altUnit) altButtonId else defaultButtonId)
    }

    override fun onNextPressed() {
        if (hasDistance) {
            setUnit(
                VehiclePropertyIds.DISTANCE_DISPLAY_UNITS,
                if (distance.checkedRadioButtonId == R.id.distance_mi) {
                    VehicleUnit.MILE
                } else {
                    VehicleUnit.KILOMETER
                },
            )
        }
        if (hasTemperature) {
            setUnit(
                VehiclePropertyIds.HVAC_TEMPERATURE_DISPLAY_UNITS,
                if (temperature.checkedRadioButtonId == R.id.temperature_f) {
                    VehicleUnit.FAHRENHEIT
                } else {
                    VehicleUnit.CELSIUS
                },
            )
        }
        super.onNextPressed()
    }

    private fun setUnit(propertyId: Int, unit: Int) {
        try {
            propertyManager?.setIntProperty(propertyId, AREA_GLOBAL, unit)
        } catch (e: RuntimeException) {
            Log.w(TAG, "Cannot set ${VehiclePropertyIds.toString(propertyId)}", e)
        }
    }

    override val layoutResId = R.layout.car_units
    override val titleResId = R.string.car_units_title
    override val iconResId = R.drawable.ic_units
    override val showSkipButton = true

    companion object {
        private const val TAG = "CarUnitsActivity"
        private const val AREA_GLOBAL = 0
    }
}
