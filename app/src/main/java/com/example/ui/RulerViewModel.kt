package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.data.RulerPreferences
import com.example.model.ActiveLine
import com.example.model.DisplayScaleInfo
import com.example.model.RulerAxis
import com.example.model.RulerMath
import com.example.model.RulerUiState
import com.example.model.RulerUnit
import com.example.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class RulerViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = RulerPreferences(application)
    val displayScaleInfo: DisplayScaleInfo = RulerMath.computeDisplayScaleInfo(application)

    private val _uiState = MutableStateFlow(
        RulerUiState(
            unit = preferences.unit,
            axis = preferences.axis,
            themeMode = preferences.themeMode,
            calibrationFactor = preferences.calibrationFactor,
            isGalaxyA24Match = displayScaleInfo.isGalaxyA24Match,
            reportedDpi = displayScaleInfo.reportedDpi,
        )
    )
    val uiState: StateFlow<RulerUiState> = _uiState.asStateFlow()

    fun pxPerMm(axis: RulerAxis = _uiState.value.axis, factor: Float = _uiState.value.calibrationFactor): Float =
        displayScaleInfo.basePxPerMm(axis) * factor

    fun selectUnit(unit: RulerUnit) {
        preferences.unit = unit
        _uiState.update { it.copy(unit = unit) }
    }

    fun toggleAxis(newMaxLengthMm: Float) {
        _uiState.update { current ->
            val nextAxis = current.axis.toggle()
            preferences.axis = nextAxis
            current.copy(
                axis = nextAxis,
                lineAMm = RulerMath.clampMm(current.lineAMm, newMaxLengthMm),
                lineBMm = RulerMath.clampMm(current.lineBMm, newMaxLengthMm),
            )
        }
    }

    fun selectThemeMode(mode: ThemeMode) {
        preferences.themeMode = mode
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun updateLine(line: ActiveLine, positionMm: Float, maxLengthMm: Float) {
        val clamped = RulerMath.clampMm(positionMm, maxLengthMm)
        _uiState.update { current ->
            when (line) {
                ActiveLine.A -> current.copy(lineAMm = clamped, lastActiveLine = ActiveLine.A)
                ActiveLine.B -> current.copy(lineBMm = clamped, lastActiveLine = ActiveLine.B)
            }
        }
    }

    fun clampLinesToLength(maxLengthMm: Float) {
        if (maxLengthMm <= 0f) return
        _uiState.update { current ->
            val clampedA = RulerMath.clampMm(current.lineAMm, maxLengthMm)
            val clampedB = RulerMath.clampMm(current.lineBMm, maxLengthMm)
            if (clampedA == current.lineAMm && clampedB == current.lineBMm) {
                current
            } else {
                current.copy(lineAMm = clampedA, lineBMm = clampedB)
            }
        }
    }

    fun setCalibrationOpen(open: Boolean) {
        _uiState.update { it.copy(isCalibrationOpen = open) }
    }

    fun updateCalibrationFactor(factor: Float, persist: Boolean = false) {
        val clamped = RulerMath.clampScale(factor)
        if (persist) {
            preferences.calibrationFactor = clamped
        }
        _uiState.update { it.copy(calibrationFactor = clamped) }
    }

    fun persistCalibration() {
        preferences.calibrationFactor = _uiState.value.calibrationFactor
    }

    fun nudgeCalibration(delta: Float) {
        updateCalibrationFactor(_uiState.value.calibrationFactor + delta, persist = true)
    }

    fun resetCalibration() {
        updateCalibrationFactor(1f, persist = true)
    }

    fun toggleFullscreen() {
        _uiState.update { it.copy(isFullscreen = !it.isFullscreen) }
    }

    fun setFullscreen(enabled: Boolean) {
        _uiState.update { it.copy(isFullscreen = enabled) }
    }
}
