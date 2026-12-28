package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.RulerMath
import com.example.model.ThemeMode
import com.example.ui.theme.RulerTheme
import com.example.ui.theme.SpaceGroteskFamily

@Composable
fun CalibrationSheet(
    visible: Boolean,
    calibrationFactor: Float,
    isGalaxyA24Match: Boolean,
    reportedDpi: Int,
    themeMode: ThemeMode,
    onScaleChange: (Float) -> Unit,
    onScaleChangeFinished: () -> Unit,
    onNudge: (Float) -> Unit,
    onReset: () -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = RulerTheme.palette
    val instructionsRaw = stringResource(R.string.calibration_instructions)
    val instructionsFormatted = remember(instructionsRaw) {
        buildAnnotatedString {
            val token = "53.98 mm"
            val idx = instructionsRaw.indexOf(token)
            if (idx >= 0) {
                append(instructionsRaw.substring(0, idx))
                withStyle(
                    SpanStyle(
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                    )
                ) {
                    append(RulerMath.isolateLtr(token))
                }
                append(instructionsRaw.substring(idx + token.length))
            } else {
                append(instructionsRaw)
            }
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            initialOffsetY = { it },
        ) + fadeIn(),
        exit = slideOutVertically(
            animationSpec = spring(stiffness = Spring.StiffnessMedium),
            targetOffsetY = { it },
        ) + fadeOut(),
        modifier = modifier,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 16.dp)
                .testTag("calibration_sheet"),
            color = palette.surface,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                HorizontalDivider(thickness = 1.dp, color = palette.border)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.calibration_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.surfaceInk,
                    )

                    Text(
                        text = instructionsFormatted,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.surfaceInk.copy(alpha = 0.9f),
                    )

                    // Precision stepper + slider row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        val decreaseDesc = stringResource(R.string.calibration_decrease_desc)
                        StepButton(
                            onClick = { onNudge(-RulerMath.SCALE_STEP_FINE) },
                            contentDescription = decreaseDesc,
                            testTag = "calibration_minus_button",
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = null,
                                tint = palette.chipInk,
                                modifier = Modifier.size(22.dp),
                            )
                        }

                        Slider(
                            value = calibrationFactor,
                            onValueChange = onScaleChange,
                            onValueChangeFinished = onScaleChangeFinished,
                            valueRange = RulerMath.MIN_SCALE_FACTOR..RulerMath.MAX_SCALE_FACTOR,
                            colors = SliderDefaults.colors(
                                thumbColor = palette.mark,
                                activeTrackColor = palette.mark,
                                inactiveTrackColor = palette.border.copy(alpha = 0.45f),
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("calibration_slider"),
                        )

                        val increaseDesc = stringResource(R.string.calibration_increase_desc)
                        StepButton(
                            onClick = { onNudge(RulerMath.SCALE_STEP_FINE) },
                            contentDescription = increaseDesc,
                            testTag = "calibration_plus_button",
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = palette.chipInk,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }

                    // Scale metadata row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.calibration_scale_label),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkSoft,
                            )
                            Text(
                                text = RulerMath.isolateLtr(RulerMath.formatScalePercent(calibrationFactor)),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = SpaceGroteskFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = palette.surfaceInk,
                                modifier = Modifier.testTag("calibration_scale_value"),
                            )
                        }

                        Text(
                            text = if (isGalaxyA24Match) {
                                stringResource(R.string.calibration_device_a24)
                            } else {
                                "${stringResource(R.string.calibration_device_other)} ${RulerMath.isolateLtr("($reportedDpi ppi)")}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSoft,
                            textAlign = androidx.compose.ui.text.style.TextAlign.End,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    // Theme switcher row (System / Light yellow / Dark slate)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.theme_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.inkSoft,
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.chip)
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            ThemeSegmentOption(
                                label = stringResource(R.string.theme_system),
                                selected = themeMode == ThemeMode.SYSTEM,
                                onClick = { onSelectTheme(ThemeMode.SYSTEM) },
                                testTag = "theme_system_button",
                            )
                            ThemeSegmentOption(
                                label = stringResource(R.string.theme_light),
                                selected = themeMode == ThemeMode.LIGHT,
                                onClick = { onSelectTheme(ThemeMode.LIGHT) },
                                testTag = "theme_light_button",
                            )
                            ThemeSegmentOption(
                                label = stringResource(R.string.theme_dark),
                                selected = themeMode == ThemeMode.DARK,
                                onClick = { onSelectTheme(ThemeMode.DARK) },
                                testTag = "theme_dark_button",
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    // Action buttons: Reset & Done
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SheetActionButton(
                            label = stringResource(R.string.calibration_reset),
                            primary = false,
                            onClick = onReset,
                            testTag = "calibration_reset_button",
                        )
                        SheetActionButton(
                            label = stringResource(R.string.calibration_done),
                            primary = true,
                            onClick = onDone,
                            testTag = "calibration_done_button",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepButton(
    onClick: () -> Unit,
    contentDescription: String,
    testTag: String,
    content: @Composable () -> Unit,
) {
    val palette = RulerTheme.palette
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(palette.chip)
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

@Composable
private fun ThemeSegmentOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val palette = RulerTheme.palette
    val bg by animateColorAsState(
        targetValue = if (selected) palette.segOn else Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "themeSegBg",
    )
    val ink by animateColorAsState(
        targetValue = if (selected) palette.segOnInk else palette.chipInk,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "themeSegInk",
    )

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .clickable(
                role = Role.RadioButton,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick,
            )
            .semantics { this.selected = selected }
            .padding(horizontal = 10.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = ink,
            maxLines = 1,
        )
    }
}

@Composable
private fun SheetActionButton(
    label: String,
    primary: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val palette = RulerTheme.palette
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (primary) palette.segOn else palette.chip)
            .clickable(
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick,
            )
            .padding(horizontal = 18.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (primary) palette.segOnInk else palette.chipInk,
            maxLines = 1,
        )
    }
}
