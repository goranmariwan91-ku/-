package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.RulerAxis
import com.example.model.RulerUnit
import com.example.ui.theme.RulerTheme

@Composable
fun RulerToolbar(
    selectedUnit: RulerUnit,
    axis: RulerAxis,
    isCalibrationOpen: Boolean,
    isFullscreen: Boolean,
    onSelectUnit: (RulerUnit) -> Unit,
    onToggleAxis: () -> Unit,
    onToggleCalibration: () -> Unit,
    onToggleFullscreen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = RulerTheme.palette
    val toolbarDesc = stringResource(R.string.toolbar_desc)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = toolbarDesc },
        color = palette.surface,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HorizontalDivider(thickness = 1.dp, color = palette.border)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                // Unit segmented control: سم | مم | ئینچ
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.chip)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    UnitSegmentButton(
                        label = stringResource(R.string.unit_cm),
                        selected = selectedUnit == RulerUnit.CM,
                        onClick = { onSelectUnit(RulerUnit.CM) },
                        testTag = "unit_cm_button",
                    )
                    UnitSegmentButton(
                        label = stringResource(R.string.unit_mm),
                        selected = selectedUnit == RulerUnit.MM,
                        onClick = { onSelectUnit(RulerUnit.MM) },
                        testTag = "unit_mm_button",
                    )
                    UnitSegmentButton(
                        label = stringResource(R.string.unit_in),
                        selected = selectedUnit == RulerUnit.IN,
                        onClick = { onSelectUnit(RulerUnit.IN) },
                        testTag = "unit_in_button",
                    )
                }

                // Right-side (in LTR) / Start-side (in RTL) tool buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val orientDesc = stringResource(
                        if (axis == RulerAxis.VERTICAL) R.string.orient_vertical_desc
                        else R.string.orient_horizontal_desc
                    )
                    ToolbarIconButton(
                        onClick = onToggleAxis,
                        contentDescription = orientDesc,
                        testTag = "orient_toggle_button",
                    ) {
                        Icon(
                            imageVector = if (axis == RulerAxis.VERTICAL) {
                                Icons.Rounded.SwapVert
                            } else {
                                Icons.Rounded.SwapHoriz
                            },
                            contentDescription = null,
                            tint = palette.chipInk,
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    // Calibration button (active highlight when sheet is open)
                    val calBg by animateColorAsState(
                        targetValue = if (isCalibrationOpen) palette.segOn else palette.chip,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "calBg",
                    )
                    val calInk by animateColorAsState(
                        targetValue = if (isCalibrationOpen) palette.segOnInk else palette.chipInk,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "calInk",
                    )
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(calBg)
                            .clickable(
                                role = Role.Button,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true),
                                onClick = onToggleCalibration,
                            )
                            .padding(horizontal = 8.dp)
                            .testTag("calibration_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Straighten,
                                contentDescription = null,
                                tint = calInk,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.calibration_button),
                                style = MaterialTheme.typography.labelLarge,
                                color = calInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    val fsDesc = stringResource(
                        if (isFullscreen) R.string.fullscreen_exit_desc
                        else R.string.fullscreen_enter_desc
                    )
                    ToolbarIconButton(
                        onClick = onToggleFullscreen,
                        contentDescription = fsDesc,
                        active = isFullscreen,
                        testTag = "fullscreen_toggle_button",
                    ) {
                        Icon(
                            imageVector = if (isFullscreen) {
                                Icons.Rounded.FullscreenExit
                            } else {
                                Icons.Rounded.Fullscreen
                            },
                            contentDescription = null,
                            tint = if (isFullscreen) palette.segOnInk else palette.chipInk,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UnitSegmentButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val palette = RulerTheme.palette
    val bgColor by animateColorAsState(
        targetValue = if (selected) palette.segOn else Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "segBg",
    )
    val inkColor by animateColorAsState(
        targetValue = if (selected) palette.segOnInk else palette.chipInk,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "segInk",
    )

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(40.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(bgColor)
            .clickable(
                role = Role.RadioButton,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick,
            )
            .semantics { this.selected = selected }
        .padding(horizontal = 8.dp)
        .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = inkColor,
            maxLines = 1,
        )
    }
}

@Composable
private fun ToolbarIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    testTag: String,
    active: Boolean = false,
    content: @Composable () -> Unit,
) {
    val palette = RulerTheme.palette
    val bgColor by animateColorAsState(
        targetValue = if (active) palette.segOn else palette.chip,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "toolIconBg",
    )

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .clickable(
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick,
            )
            .semantics { this.contentDescription = contentDescription }
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
