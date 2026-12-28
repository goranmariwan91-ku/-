package com.example.model

import android.content.Context
import android.os.Build
import android.util.DisplayMetrics
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object RulerMath {
    const val MM_PER_INCH = 25.4f
    const val GALAXY_A24_PPI = 396f
    const val BANK_CARD_WIDTH_MM = 53.98f
    const val MIN_SCALE_FACTOR = 0.85f
    const val MAX_SCALE_FACTOR = 1.15f
    const val SCALE_STEP_FINE = 0.002f
    const val SCALE_SLIDER_STEP = 0.001f

    // Unicode Left-to-Right Isolate wraps numbers so units/decimals never flip inside RTL Kurdish layouts
    fun isolateLtr(text: String): String = "\u2066$text\u2069"

    fun computeDisplayScaleInfo(context: Context): DisplayScaleInfo {
        val dm: DisplayMetrics = context.resources.displayMetrics
        val shortPx = min(dm.widthPixels, dm.heightPixels)
        val longPx = max(dm.widthPixels, dm.heightPixels)
        val model = (Build.MODEL ?: "").uppercase(Locale.US)

        val isA24Model = model.contains("A24") || model.contains("SM-A245")
        val isA24Resolution = shortPx in 1070..1090 && longPx in 2300..2380
        val isGalaxyA24 = isA24Model || isA24Resolution

        val fallbackPpi = (dm.density * 160f).coerceIn(120f, 680f)
        val xdpiValid = if (dm.xdpi in 100f..800f) dm.xdpi else fallbackPpi
        val ydpiValid = if (dm.ydpi in 100f..800f) dm.ydpi else fallbackPpi

        return if (isGalaxyA24) {
            val pxPerMm = GALAXY_A24_PPI / MM_PER_INCH
            DisplayScaleInfo(
                pxPerMmX = pxPerMm,
                pxPerMmY = pxPerMm,
                isGalaxyA24Match = true,
                reportedDpi = GALAXY_A24_PPI.roundToInt(),
            )
        } else {
            DisplayScaleInfo(
                pxPerMmX = xdpiValid / MM_PER_INCH,
                pxPerMmY = ydpiValid / MM_PER_INCH,
                isGalaxyA24Match = false,
                reportedDpi = ((xdpiValid + ydpiValid) / 2f).roundToInt(),
            )
        }
    }

    fun formatValue(mm: Float, unit: RulerUnit): String = when (unit) {
        RulerUnit.CM -> String.format(Locale.US, "%.1f", mm / 10f)
        RulerUnit.MM -> mm.roundToInt().toString()
        RulerUnit.IN -> String.format(Locale.US, "%.2f", mm / MM_PER_INCH)
    }

    fun formatWithUnit(mm: Float, unit: RulerUnit): String =
        "${formatValue(mm, unit)} ${unit.symbol}"

    fun formatInchFraction(mm: Float): String {
        val sixteenths = (mm / MM_PER_INCH * 16f).roundToInt()
        val whole = floor(sixteenths / 16f).toInt()
        var numerator = sixteenths % 16
        var denominator = 16
        while (numerator > 0 && numerator % 2 == 0) {
            numerator /= 2
            denominator /= 2
        }
        return when {
            numerator == 0 -> whole.toString()
            whole == 0 -> "$numerator/$denominator"
            else -> "$whole $numerator/$denominator"
        }
    }

    fun formatSecondaryReadout(mm: Float, primaryUnit: RulerUnit): String {
        val parts = mutableListOf<String>()
        if (primaryUnit == RulerUnit.IN) {
            parts.add(isolateLtr("≈ ${formatInchFraction(mm)} in"))
        }
        RulerUnit.entries.forEach { unit ->
            if (unit != primaryUnit) {
                parts.add(isolateLtr(formatWithUnit(mm, unit)))
            }
        }
        return parts.joinToString("  ·  ")
    }

    fun formatScalePercent(factor: Float): String =
        String.format(Locale.US, "%.1f%%", factor * 100f)

    fun clampMm(valueMm: Float, maxLengthMm: Float): Float {
        if (maxLengthMm <= 0f) return 0f
        return valueMm.coerceIn(0f, maxLengthMm)
    }

    fun clampScale(factor: Float): Float {
        val rounded = (factor * 1000f).roundToInt() / 1000f
        return rounded.coerceIn(MIN_SCALE_FACTOR, MAX_SCALE_FACTOR)
    }

    fun snapIndexForHaptic(valueMm: Float, unit: RulerUnit): Int = when (unit) {
        RulerUnit.CM -> (valueMm / 10f).toInt()
        RulerUnit.MM -> (valueMm / 5f).toInt()
        RulerUnit.IN -> (valueMm / (MM_PER_INCH / 2f)).toInt()
    }

    fun isSameTickThreshold(prevMm: Float, nextMm: Float, unit: RulerUnit): Boolean =
        abs(snapIndexForHaptic(prevMm, unit) - snapIndexForHaptic(nextMm, unit)) >= 1
}
