package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ActiveLine
import com.example.model.RulerAxis
import com.example.model.RulerMath
import com.example.model.RulerUiState
import com.example.ui.theme.NumericEdgeLabelStyle
import com.example.ui.theme.NumericPillStyle
import com.example.ui.theme.NumericTickStyle
import com.example.ui.theme.RulerPalette
import com.example.ui.theme.RulerTheme
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

@Composable
fun RulerCanvas(
    state: RulerUiState,
    pxPerMm: Float,
    onDragLine: (ActiveLine, Float, Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = RulerTheme.palette
    val textMeasurer = rememberTextMeasurer()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val grabRadiusPx = with(density) { 36.dp.toPx() }
    val rulerDesc = stringResource(R.string.ruler_canvas_desc)
    val cmLabel = stringResource(R.string.label_cm_short)
    val inLabel = stringResource(R.string.label_in_short)

    val latestState by rememberUpdatedState(state)
    val latestPxPerMm by rememberUpdatedState(pxPerMm)
    val latestOnDrag by rememberUpdatedState(onDragLine)

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .testTag("ruler_canvas")
            .semantics { contentDescription = rulerDesc }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val current = latestState
                    if (current.isCalibrationOpen) return@awaitEachGesture

                    val k = latestPxPerMm.coerceAtLeast(1f)
                    val isVert = current.axis == RulerAxis.VERTICAL
                    val axisLengthPx = (if (isVert) size.height else size.width).toFloat()
                    val maxMm = axisLengthPx / k

                    fun along(pos: Offset): Float = if (isVert) pos.y else pos.x

                    val startAlong = along(down.position)
                    val distA = abs(startAlong - current.lineAMm * k)
                    val distB = abs(startAlong - current.lineBMm * k)
                    val activeLine = when {
                        distA < distB -> ActiveLine.A
                        distB < distA -> ActiveLine.B
                        else -> current.lastActiveLine
                    }
                    val activePx = (if (activeLine == ActiveLine.A) current.lineAMm else current.lineBMm) * k
                    val near = min(distA, distB) <= grabRadiusPx
                    val dragOffset = if (near) startAlong - activePx else 0f

                    var prevMm = RulerMath.clampMm((startAlong - dragOffset) / k, maxMm)
                    latestOnDrag(activeLine, prevMm, maxMm)
                    down.consume()

                    val pointerId = down.id
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                        if (!change.pressed) {
                            change.consume()
                            break
                        }
                        val nextMm = RulerMath.clampMm((along(change.position) - dragOffset) / k, maxMm)
                        if (RulerMath.isSameTickThreshold(prevMm, nextMm, latestState.unit)) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        prevMm = nextMm
                        latestOnDrag(activeLine, nextMm, maxMm)
                        change.consume()
                    }
                }
            }
    ) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f || pxPerMm <= 0f) return@Canvas

        val isVert = state.axis == RulerAxis.VERTICAL
        val lengthPx = if (isVert) h else w
        val crossPx = if (isVert) w else h
        val maxMm = lengthPx / pxPerMm

        // Subtle physical ruler gradient along cross axis for tactile depth without hurting tick contrast
        val bgBrush = if (isVert) {
            Brush.horizontalGradient(
                0f to palette.bgEdge,
                0.08f to palette.bg,
                0.92f to palette.bg,
                1f to palette.bgEdge,
            )
        } else {
            Brush.verticalGradient(
                0f to palette.bgEdge,
                0.10f to palette.bg,
                0.90f to palette.bg,
                1f to palette.bgEdge,
            )
        }
        drawRect(brush = bgBrush, size = size)

        // Subtle edge hairline border framing the metric & imperial scales
        val edgeStroke = 1.dp.toPx()
        val edgeColor = palette.border.copy(alpha = if (palette.isDark) 0.5f else 0.7f)
        if (isVert) {
            drawLine(edgeColor, Offset(edgeStroke / 2f, 0f), Offset(edgeStroke / 2f, h), strokeWidth = edgeStroke)
            drawLine(edgeColor, Offset(w - edgeStroke / 2f, 0f), Offset(w - edgeStroke / 2f, h), strokeWidth = edgeStroke)
        } else {
            drawLine(edgeColor, Offset(0f, edgeStroke / 2f), Offset(w, edgeStroke / 2f), strokeWidth = edgeStroke)
            drawLine(edgeColor, Offset(0f, h - edgeStroke / 2f), Offset(w, h - edgeStroke / 2f), strokeWidth = edgeStroke)
        }

        val sA = RulerMath.clampMm(state.lineAMm, maxMm) * pxPerMm
        val sB = RulerMath.clampMm(state.lineBMm, maxMm) * pxPerMm
        val s1 = min(sA, sB)
        val s2 = max(sA, sB)

        // Measured translucent region wash (drawn beneath ticks for crisp readability)
        if (!state.isCalibrationOpen && s2 > s1) {
            if (isVert) {
                drawRect(
                    color = palette.markSoft,
                    topLeft = Offset(0f, s1),
                    size = Size(crossPx, s2 - s1),
                )
            } else {
                drawRect(
                    color = palette.markSoft,
                    topLeft = Offset(s1, 0f),
                    size = Size(s2 - s1, crossPx),
                )
            }
        }

        // Draw metric (cm/mm) and imperial (1/16 in) scales
        drawRulerTicksAndLabels(
            isVert = isVert,
            lengthPx = lengthPx,
            crossPx = crossPx,
            maxMm = maxMm,
            pxPerMm = pxPerMm,
            palette = palette,
            textMeasurer = textMeasurer,
            cmLabel = cmLabel,
            inLabel = inLabel,
        )

        if (state.isCalibrationOpen) {
            drawCalibrationOverlay(
                w = w,
                h = h,
                pxPerMm = pxPerMm,
                palette = palette,
                textMeasurer = textMeasurer,
            )
            return@Canvas
        }

        // Draw measuring lines, dimension arrow, handles, and floating value pill
        drawMeasuringGuides(
            isVert = isVert,
            crossPx = crossPx,
            sA = sA,
            sB = sB,
            s1 = s1,
            s2 = s2,
            distanceText = RulerMath.isolateLtr(
                RulerMath.formatWithUnit(abs(state.lineAMm - state.lineBMm), state.unit)
            ),
            palette = palette,
            textMeasurer = textMeasurer,
        )
    }
}

private fun DrawScope.drawRulerTicksAndLabels(
    isVert: Boolean,
    lengthPx: Float,
    crossPx: Float,
    maxMm: Float,
    pxPerMm: Float,
    palette: RulerPalette,
    textMeasurer: TextMeasurer,
    cmLabel: String,
    inLabel: String,
) {
    fun pt(along: Float, cross: Float): Offset =
        if (isVert) Offset(cross, along) else Offset(along, cross)

    fun tick(along: Float, q1: Float, q2: Float, strokePx: Float) {
        drawLine(
            color = palette.ink,
            start = pt(along, q1),
            end = pt(along, q2),
            strokeWidth = strokePx,
            cap = StrokeCap.Butt,
        )
    }

    val mmLen = 11.dp.toPx()
    val halfCmLen = 18.dp.toPx()
    val cmLen = 28.dp.toPx()

    val thinStroke = 1.dp.toPx()
    val midStroke = 1.35.dp.toPx()
    val majorStroke = 2.dp.toPx()

    // Centimetre / millimetre edge
    val maxMmInt = floor(maxMm).toInt()
    for (i in 0..maxMmInt) {
        val along = i * pxPerMm
        when {
            i % 10 == 0 -> tick(along, 0f, cmLen, majorStroke)
            i % 5 == 0 -> tick(along, 0f, halfCmLen, midStroke)
            else -> tick(along, 0f, mmLen, thinStroke)
        }
    }

    // Inch edge (1/16" subdivisions)
    val sixteenthPx = pxPerMm * RulerMath.MM_PER_INCH / 16f
    val maxSixteenths = floor(lengthPx / sixteenthPx).toInt()
    val tick16 = 8.dp.toPx()
    val tick8 = 12.dp.toPx()
    val tick4 = 16.dp.toPx()
    val tick2 = 21.dp.toPx()
    val tick1 = 28.dp.toPx()

    for (i in 0..maxSixteenths) {
        val along = i * sixteenthPx
        when {
            i % 16 == 0 -> tick(along, crossPx, crossPx - tick1, majorStroke)
            i % 8 == 0 -> tick(along, crossPx, crossPx - tick2, midStroke)
            i % 4 == 0 -> tick(along, crossPx, crossPx - tick4, midStroke)
            i % 2 == 0 -> tick(along, crossPx, crossPx - tick8, midStroke)
            else -> tick(along, crossPx, crossPx - tick16, thinStroke)
        }
    }

    // Tick numbers using bundled Space Grotesk tabular numerals
    val tickStyle: TextStyle = NumericTickStyle.copy(color = palette.ink)
    val labelOffsetFromEdge = 34.dp.toPx()

    var cm = 1
    while (cm * 10 <= maxMmInt) {
        val sc = cm * 10 * pxPerMm
        val result = textMeasurer.measure(cm.toString(), tickStyle)
        val topLeft = if (isVert) {
            Offset(labelOffsetFromEdge, sc - result.size.height / 2f)
        } else {
            Offset(sc - result.size.width / 2f, 32.dp.toPx())
        }
        drawText(result, topLeft = topLeft)
        cm++
    }

    val inchPx = pxPerMm * RulerMath.MM_PER_INCH
    var inch = 1
    while (inch * inchPx <= lengthPx) {
        val si = inch * inchPx
        val result = textMeasurer.measure(inch.toString(), tickStyle)
        val topLeft = if (isVert) {
            Offset(crossPx - labelOffsetFromEdge - result.size.width, si - result.size.height / 2f)
        } else {
            Offset(si - result.size.width / 2f, crossPx - 32.dp.toPx() - result.size.height)
        }
        drawText(result, topLeft = topLeft)
        inch++
    }

    // Unit headers ("cm" / "in")
    val unitStyle: TextStyle = NumericEdgeLabelStyle.copy(color = palette.inkSoft)
    val cmRes = textMeasurer.measure(cmLabel, unitStyle)
    val inRes = textMeasurer.measure(inLabel, unitStyle)
    if (isVert) {
        val headerTop = 10.dp.toPx()
        drawText(cmRes, topLeft = Offset(labelOffsetFromEdge, headerTop))
        drawText(inRes, topLeft = Offset(crossPx - labelOffsetFromEdge - inRes.size.width, headerTop))
    } else {
        val headerStart = 6.dp.toPx()
        drawText(cmRes, topLeft = Offset(headerStart, 32.dp.toPx()))
        drawText(inRes, topLeft = Offset(headerStart, crossPx - 32.dp.toPx() - inRes.size.height))
    }
}

private fun DrawScope.drawCalibrationOverlay(
    w: Float,
    h: Float,
    pxPerMm: Float,
    palette: RulerPalette,
    textMeasurer: TextMeasurer,
) {
    val halfWidth = (RulerMath.BANK_CARD_WIDTH_MM / 2f) * pxPerMm
    val cx = w / 2f
    val leftX = cx - halfWidth
    val rightX = cx + halfWidth

    // Subtle shaded zone representing the bank card footprint
    drawRect(
        color = palette.markSoft,
        topLeft = Offset(leftX, 0f),
        size = Size(rightX - leftX, h),
    )

    // Faint dashed card corner outline around the middle-upper region
    val cardHeight = 85.6f * pxPerMm
    val cardTop = 92.dp.toPx()
    val clampedCardHeight = min(cardHeight, (h - cardTop - 24.dp.toPx()).coerceAtLeast(80.dp.toPx()))
    drawRoundRect(
        color = palette.mark.copy(alpha = 0.45f),
        topLeft = Offset(leftX, cardTop),
        size = Size(rightX - leftX, clampedCardHeight),
        cornerRadius = CornerRadius(3.18f * pxPerMm, 3.18f * pxPerMm),
        style = Stroke(
            width = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10.dp.toPx(), 6.dp.toPx())),
        ),
    )

    // Solid cobalt alignment lines spanning full height
    val lineStroke = 2.25.dp.toPx()
    drawLine(palette.mark, Offset(leftX, 0f), Offset(leftX, h), strokeWidth = lineStroke)
    drawLine(palette.mark, Offset(rightX, 0f), Offset(rightX, h), strokeWidth = lineStroke)

    // Double-headed width span indicator
    val arrowY = 58.dp.toPx()
    val arrowHead = 6.dp.toPx()
    val inset = 2.dp.toPx()
    drawLine(palette.mark, Offset(leftX + inset, arrowY), Offset(rightX - inset, arrowY), strokeWidth = 1.5.dp.toPx())
    drawLine(palette.mark, Offset(leftX + inset + arrowHead, arrowY - 4.5.dp.toPx()), Offset(leftX + inset, arrowY), strokeWidth = 1.5.dp.toPx())
    drawLine(palette.mark, Offset(leftX + inset + arrowHead, arrowY + 4.5.dp.toPx()), Offset(leftX + inset, arrowY), strokeWidth = 1.5.dp.toPx())
    drawLine(palette.mark, Offset(rightX - inset - arrowHead, arrowY - 4.5.dp.toPx()), Offset(rightX - inset, arrowY), strokeWidth = 1.5.dp.toPx())
    drawLine(palette.mark, Offset(rightX - inset - arrowHead, arrowY + 4.5.dp.toPx()), Offset(rightX - inset, arrowY), strokeWidth = 1.5.dp.toPx())

    // Pill badge: 53.98 mm
    val badgeStyle = NumericTickStyle.copy(color = palette.markInk, fontSize = NumericReadoutLabelSize)
    val labelText = RulerMath.isolateLtr("${RulerMath.BANK_CARD_WIDTH_MM} mm")
    val measured = textMeasurer.measure(labelText, badgeStyle)
    val padH = 12.dp.toPx()
    val pillW = measured.size.width + padH * 2f
    val pillH = 28.dp.toPx()
    val pillY = arrowY - pillH / 2f
    drawRoundRect(
        color = palette.mark,
        topLeft = Offset(cx - pillW / 2f, pillY),
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(pillH / 2f, pillH / 2f),
    )
    drawText(
        measured,
        topLeft = Offset(cx - measured.size.width / 2f, pillY + (pillH - measured.size.height) / 2f),
    )
}

private val NumericReadoutLabelSize = androidx.compose.ui.unit.TextUnit(13f, androidx.compose.ui.unit.TextUnitType.Sp)

private fun DrawScope.drawMeasuringGuides(
    isVert: Boolean,
    crossPx: Float,
    sA: Float,
    sB: Float,
    s1: Float,
    s2: Float,
    distanceText: String,
    palette: RulerPalette,
    textMeasurer: TextMeasurer,
) {
    fun pt(along: Float, cross: Float): Offset =
        if (isVert) Offset(cross, along) else Offset(along, cross)

    val lineStroke = 2.dp.toPx()
    drawLine(palette.mark, pt(sA, 0f), pt(sA, crossPx), strokeWidth = lineStroke)
    drawLine(palette.mark, pt(sB, 0f), pt(sB, crossPx), strokeWidth = lineStroke)

    // Double-headed dimension arrow between the two lines
    val midCross = crossPx / 2f
    val spanPx = s2 - s1
    if (spanPx > 30.dp.toPx()) {
        val edgeGap = 3.dp.toPx()
        val arrowLen = 6.dp.toPx()
        val arrowHalfW = 5.dp.toPx()
        val arrowStroke = 1.6.dp.toPx()

        drawLine(palette.mark, pt(s1 + edgeGap, midCross), pt(s2 - edgeGap, midCross), strokeWidth = arrowStroke)
        // Arrow head near s1
        drawLine(palette.mark, pt(s1 + edgeGap + arrowLen, midCross - arrowHalfW), pt(s1 + edgeGap, midCross), strokeWidth = arrowStroke, cap = StrokeCap.Round)
        drawLine(palette.mark, pt(s1 + edgeGap + arrowLen, midCross + arrowHalfW), pt(s1 + edgeGap, midCross), strokeWidth = arrowStroke, cap = StrokeCap.Round)
        // Arrow head near s2
        drawLine(palette.mark, pt(s2 - edgeGap - arrowLen, midCross - arrowHalfW), pt(s2 - edgeGap, midCross), strokeWidth = arrowStroke, cap = StrokeCap.Round)
        drawLine(palette.mark, pt(s2 - edgeGap - arrowLen, midCross + arrowHalfW), pt(s2 - edgeGap, midCross), strokeWidth = arrowStroke, cap = StrokeCap.Round)
    }

    // Staggered pill drag handles
    fun drawHandle(along: Float, cross: Float) {
        val kw = if (isVert) 64.dp.toPx() else 26.dp.toPx()
        val kh = if (isVert) 26.dp.toPx() else 64.dp.toPx()
        val center = pt(along, cross)
        val topLeft = Offset(
            (center.x - kw / 2f).coerceIn(2.dp.toPx(), size.width - kw - 2.dp.toPx()),
            (center.y - kh / 2f).coerceIn(2.dp.toPx(), size.height - kh - 2.dp.toPx()),
        )
        // Subtle shadow halo for tactile depth
        drawRoundRect(
            color = Color.Black.copy(alpha = if (palette.isDark) 0.35f else 0.16f),
            topLeft = Offset(topLeft.x, topLeft.y + 1.5.dp.toPx()),
            size = Size(kw, kh),
            cornerRadius = CornerRadius(13.dp.toPx(), 13.dp.toPx()),
        )
        drawRoundRect(
            color = palette.mark,
            topLeft = topLeft,
            size = Size(kw, kh),
            cornerRadius = CornerRadius(13.dp.toPx(), 13.dp.toPx()),
        )
        // Three precision grip grooves inside handle
        val handleCenter = Offset(topLeft.x + kw / 2f, topLeft.y + kh / 2f)
        val gripStroke = 1.8.dp.toPx()
        val grooveSpacing = 6.dp.toPx()
        val grooveHalfLen = 5.dp.toPx()
        for (i in -1..1) {
            val g = i * grooveSpacing
            if (isVert) {
                drawLine(
                    palette.markInk,
                    Offset(handleCenter.x + g, handleCenter.y - grooveHalfLen),
                    Offset(handleCenter.x + g, handleCenter.y + grooveHalfLen),
                    strokeWidth = gripStroke,
                    cap = StrokeCap.Round,
                )
            } else {
                drawLine(
                    palette.markInk,
                    Offset(handleCenter.x - grooveHalfLen, handleCenter.y + g),
                    Offset(handleCenter.x + grooveHalfLen, handleCenter.y + g),
                    strokeWidth = gripStroke,
                    cap = StrokeCap.Round,
                )
            }
        }
    }

    drawHandle(sA, crossPx * 0.28f)
    drawHandle(sB, crossPx * 0.72f)

    // Floating primary measurement pill centered between the two lines
    val pillStyle = NumericPillStyle.copy(color = palette.markInk)
    val measured = textMeasurer.measure(distanceText, pillStyle)
    val padH = 14.dp.toPx()
    val pillW = measured.size.width + padH * 2f
    val pillH = 36.dp.toPx()
    val rawCenter = pt((s1 + s2) / 2f, midCross)
    val clampedCenter = Offset(
        x = rawCenter.x.coerceIn(pillW / 2f + 8.dp.toPx(), max(pillW / 2f + 8.dp.toPx(), size.width - pillW / 2f - 8.dp.toPx())),
        y = rawCenter.y.coerceIn(pillH / 2f + 8.dp.toPx(), max(pillH / 2f + 8.dp.toPx(), size.height - pillH / 2f - 8.dp.toPx())),
    )
    // Soft elevation behind pill
    drawRoundRect(
        color = Color.Black.copy(alpha = if (palette.isDark) 0.4f else 0.18f),
        topLeft = Offset(clampedCenter.x - pillW / 2f, clampedCenter.y - pillH / 2f + 2.dp.toPx()),
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(pillH / 2f, pillH / 2f),
    )
    drawRoundRect(
        color = palette.mark,
        topLeft = Offset(clampedCenter.x - pillW / 2f, clampedCenter.y - pillH / 2f),
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(pillH / 2f, pillH / 2f),
    )
    drawText(
        measured,
        topLeft = Offset(
            clampedCenter.x - measured.size.width / 2f,
            clampedCenter.y - measured.size.height / 2f,
        ),
    )
}
