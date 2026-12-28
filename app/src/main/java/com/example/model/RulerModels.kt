package com.example.model

enum class RulerUnit(val code: String, val symbol: String) {
    CM("cm", "cm"),
    MM("mm", "mm"),
    IN("in", "in");

    companion object {
        fun fromCode(code: String?): RulerUnit =
            entries.firstOrNull { it.code == code } ?: CM
    }
}

enum class RulerAxis(val code: String) {
    VERTICAL("y"),
    HORIZONTAL("x");

    fun toggle(): RulerAxis = if (this == VERTICAL) HORIZONTAL else VERTICAL

    companion object {
        fun fromCode(code: String?): RulerAxis =
            entries.firstOrNull { it.code == code } ?: VERTICAL
    }
}

enum class ThemeMode(val code: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromCode(code: String?): ThemeMode =
            entries.firstOrNull { it.code == code } ?: SYSTEM
    }
}

enum class ActiveLine {
    A, B
}

data class DisplayScaleInfo(
    val pxPerMmX: Float,
    val pxPerMmY: Float,
    val isGalaxyA24Match: Boolean,
    val reportedDpi: Int,
) {
    fun basePxPerMm(axis: RulerAxis): Float =
        if (axis == RulerAxis.VERTICAL) pxPerMmY else pxPerMmX
}

data class RulerUiState(
    val unit: RulerUnit = RulerUnit.CM,
    val axis: RulerAxis = RulerAxis.VERTICAL,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val calibrationFactor: Float = 1f,
    val lineAMm: Float = 15f,
    val lineBMm: Float = 50f,
    val lastActiveLine: ActiveLine = ActiveLine.B,
    val isCalibrationOpen: Boolean = false,
    val isFullscreen: Boolean = false,
    val isGalaxyA24Match: Boolean = false,
    val reportedDpi: Int = 396,
) {
    val distanceMm: Float
        get() = kotlin.math.abs(lineAMm - lineBMm)
}
