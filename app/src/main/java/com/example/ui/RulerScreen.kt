package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.RulerAxis
import com.example.ui.components.CalibrationSheet
import com.example.ui.components.ReadoutBadge
import com.example.ui.components.RulerCanvas
import com.example.ui.components.RulerToolbar
import com.example.ui.theme.RulerTheme

@Composable
fun RulerScreen(
    viewModel: RulerViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = RulerTheme.palette
    val density = LocalDensity.current
    val pxPerMm = viewModel.pxPerMm(state.axis, state.calibrationFactor)

    BackHandler(enabled = state.isCalibrationOpen) {
        viewModel.setCalibrationOpen(false)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.bg),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .windowInsetsPadding(
                    if (state.isFullscreen) {
                        WindowInsets.displayCutout
                    } else {
                        WindowInsets.statusBars.union(WindowInsets.displayCutout)
                    }
                ),
        ) {
            val widthPx = with(density) { maxWidth.toPx() }
            val heightPx = with(density) { maxHeight.toPx() }
            val currentLengthPx = if (state.axis == RulerAxis.VERTICAL) heightPx else widthPx
            val maxMm = if (pxPerMm > 0f) currentLengthPx / pxPerMm else 0f

            LaunchedEffect(maxMm, state.axis) {
                viewModel.clampLinesToLength(maxMm)
            }

            RulerCanvas(
                state = state,
                pxPerMm = pxPerMm,
                onDragLine = viewModel::updateLine,
                modifier = Modifier.fillMaxSize(),
            )

            // Secondary multi-unit readout stays centered and clear of tick edges
            androidx.compose.animation.AnimatedVisibility(
                visible = !state.isCalibrationOpen,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 60.dp, start = 72.dp, end = 72.dp),
            ) {
                ReadoutBadge(
                    distanceMm = state.distanceMm,
                    primaryUnit = state.unit,
                )
            }

            // Slide-up bank card calibration & theme sheet
            CalibrationSheet(
                visible = state.isCalibrationOpen,
                calibrationFactor = state.calibrationFactor,
                isGalaxyA24Match = state.isGalaxyA24Match,
                reportedDpi = state.reportedDpi,
                themeMode = state.themeMode,
                onScaleChange = { viewModel.updateCalibrationFactor(it, persist = false) },
                onScaleChangeFinished = viewModel::persistCalibration,
                onNudge = viewModel::nudgeCalibration,
                onReset = viewModel::resetCalibration,
                onSelectTheme = viewModel::selectThemeMode,
                onDone = {
                    viewModel.persistCalibration()
                    viewModel.setCalibrationOpen(false)
                },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }

        // Toolbar lives cleanly outside stage so the bottom navigation insets never overlap it
        RulerToolbar(
            selectedUnit = state.unit,
            axis = state.axis,
            isCalibrationOpen = state.isCalibrationOpen,
            isFullscreen = state.isFullscreen,
            onSelectUnit = viewModel::selectUnit,
            onToggleAxis = {
                val dm = viewModel.getApplication<android.app.Application>().resources.displayMetrics
                val nextAxis = state.axis.toggle()
                val nextPx = if (nextAxis == RulerAxis.VERTICAL) dm.heightPixels.toFloat() else dm.widthPixels.toFloat()
                val nextScale = viewModel.pxPerMm(nextAxis, state.calibrationFactor)
                val nextMaxMm = if (nextScale > 0f) nextPx / nextScale else 200f
                viewModel.toggleAxis(nextMaxMm)
            },
            onToggleCalibration = { viewModel.setCalibrationOpen(!state.isCalibrationOpen) },
            onToggleFullscreen = viewModel::toggleFullscreen,
        )
    }
}
