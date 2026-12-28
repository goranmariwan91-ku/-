package com.example.data

import android.content.Context
import com.example.model.RulerAxis
import com.example.model.RulerMath
import com.example.model.RulerUnit
import com.example.model.ThemeMode

class RulerPreferences(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var unit: RulerUnit
        get() = RulerUnit.fromCode(prefs.getString(KEY_UNIT, RulerUnit.CM.code))
        set(value) { prefs.edit().putString(KEY_UNIT, value.code).apply() }

    var axis: RulerAxis
        get() = RulerAxis.fromCode(prefs.getString(KEY_AXIS, RulerAxis.VERTICAL.code))
        set(value) { prefs.edit().putString(KEY_AXIS, value.code).apply() }

    var themeMode: ThemeMode
        get() = ThemeMode.fromCode(prefs.getString(KEY_THEME, ThemeMode.SYSTEM.code))
        set(value) { prefs.edit().putString(KEY_THEME, value.code).apply() }

    var calibrationFactor: Float
        get() = RulerMath.clampScale(prefs.getFloat(KEY_FACTOR, 1f))
        set(value) { prefs.edit().putFloat(KEY_FACTOR, RulerMath.clampScale(value)).apply() }

    private companion object {
        const val PREFS_NAME = "meter_a24_prefs"
        const val KEY_UNIT = "unit"
        const val KEY_AXIS = "axis"
        const val KEY_THEME = "theme_mode"
        const val KEY_FACTOR = "calibration_factor"
    }
}
