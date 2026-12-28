package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Light — "Yellow School Ruler" palette (fixed contrast & crisp cobalt drafting lines)
val RulerYellowBg = Color(0xFFF1C94B)
val RulerYellowBgEdge = Color(0xFFE7BD39)
val RulerInkLight = Color(0xFF1A1810)
val RulerInkSoftLight = Color(0xFF4F4212)
val RulerMarkLight = Color(0xFF1B45C9)
val RulerMarkInkLight = Color(0xFFFFFFFF)
val RulerMarkSoftLight = Color(0x211B45C9) // ~13% alpha
val RulerSurfaceLight = Color(0xFFFFF3C9)
val RulerSurfaceInkLight = Color(0xFF1A1810)
val RulerChipLight = Color(0xFFEBD58B)
val RulerChipInkLight = Color(0xFF1A1810)
val RulerSegOnLight = Color(0xFF1A1810)
val RulerSegOnInkLight = Color(0xFFF1C94B)
val RulerBorderLight = Color(0xFFC9A22E)
val RulerReadoutBgLight = Color(0xE0F1C94B)
val RulerReadoutBorderLight = Color(0x381A1810)

// Dark — "Dark Slate Drafting Ruler" palette
val RulerSlateBg = Color(0xFF15171C)
val RulerSlateBgEdge = Color(0xFF101216)
val RulerInkDark = Color(0xFFEFD060)
val RulerInkSoftDark = Color(0xFFB7A25A)
val RulerMarkDark = Color(0xFF7DB2FF)
val RulerMarkInkDark = Color(0xFF0E1116)
val RulerMarkSoftDark = Color(0x297DB2FF) // ~16% alpha
val RulerSurfaceDark = Color(0xFF1F2329)
val RulerSurfaceInkDark = Color(0xFFF3EFE0)
val RulerChipDark = Color(0xFF2B313A)
val RulerChipInkDark = Color(0xFFF3EFE0)
val RulerSegOnDark = Color(0xFFEFD060)
val RulerSegOnInkDark = Color(0xFF15171C)
val RulerBorderDark = Color(0xFF39414D)
val RulerReadoutBgDark = Color(0xE015171C)
val RulerReadoutBorderDark = Color(0x40EFD060)

@Immutable
data class RulerPalette(
    val bg: Color,
    val bgEdge: Color,
    val ink: Color,
    val inkSoft: Color,
    val mark: Color,
    val markInk: Color,
    val markSoft: Color,
    val surface: Color,
    val surfaceInk: Color,
    val chip: Color,
    val chipInk: Color,
    val segOn: Color,
    val segOnInk: Color,
    val border: Color,
    val readoutBg: Color,
    val readoutBorder: Color,
    val isDark: Boolean,
)

val LightRulerPalette = RulerPalette(
    bg = RulerYellowBg,
    bgEdge = RulerYellowBgEdge,
    ink = RulerInkLight,
    inkSoft = RulerInkSoftLight,
    mark = RulerMarkLight,
    markInk = RulerMarkInkLight,
    markSoft = RulerMarkSoftLight,
    surface = RulerSurfaceLight,
    surfaceInk = RulerSurfaceInkLight,
    chip = RulerChipLight,
    chipInk = RulerChipInkLight,
    segOn = RulerSegOnLight,
    segOnInk = RulerSegOnInkLight,
    border = RulerBorderLight,
    readoutBg = RulerReadoutBgLight,
    readoutBorder = RulerReadoutBorderLight,
    isDark = false,
)

val DarkRulerPalette = RulerPalette(
    bg = RulerSlateBg,
    bgEdge = RulerSlateBgEdge,
    ink = RulerInkDark,
    inkSoft = RulerInkSoftDark,
    mark = RulerMarkDark,
    markInk = RulerMarkInkDark,
    markSoft = RulerMarkSoftDark,
    surface = RulerSurfaceDark,
    surfaceInk = RulerSurfaceInkDark,
    chip = RulerChipDark,
    chipInk = RulerChipInkDark,
    segOn = RulerSegOnDark,
    segOnInk = RulerSegOnInkDark,
    border = RulerBorderDark,
    readoutBg = RulerReadoutBgDark,
    readoutBorder = RulerReadoutBorderDark,
    isDark = true,
)
