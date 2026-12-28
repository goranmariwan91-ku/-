package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

// Bundled locally via font-util for crisp offline Kurdish Sorani & tabular numeric rendering
val NotoSansArabicFamily = FontFamily(
    Font(resId = R.font.noto_sans_arabic, weight = FontWeight.Normal),
    Font(resId = R.font.noto_sans_arabic, weight = FontWeight.Medium),
    Font(resId = R.font.noto_sans_arabic, weight = FontWeight.SemiBold),
    Font(resId = R.font.noto_sans_arabic, weight = FontWeight.Bold),
)

val SpaceGroteskFamily = FontFamily(
    Font(resId = R.font.space_grotesk, weight = FontWeight.Medium),
    Font(resId = R.font.space_grotesk, weight = FontWeight.SemiBold),
    Font(resId = R.font.space_grotesk, weight = FontWeight.Bold),
)

private val KurdishPlatformStyle = PlatformTextStyle(includeFontPadding = true)

val NumericReadoutStyle = TextStyle(
    fontFamily = SpaceGroteskFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 14.sp,
    lineHeight = 20.sp,
    fontFeatureSettings = "tnum",
)

val NumericPillStyle = TextStyle(
    fontFamily = SpaceGroteskFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 19.sp,
    lineHeight = 22.sp,
    fontFeatureSettings = "tnum",
)

val NumericTickStyle = TextStyle(
    fontFamily = SpaceGroteskFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 12.sp,
    lineHeight = 14.sp,
    fontFeatureSettings = "tnum",
)

val NumericEdgeLabelStyle = TextStyle(
    fontFamily = SpaceGroteskFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 11.sp,
    lineHeight = 13.sp,
    letterSpacing = 0.4.sp,
)

val AppTypography = Typography(
    titleLarge = TextStyle(
        fontFamily = NotoSansArabicFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 28.sp,
        platformStyle = KurdishPlatformStyle,
    ),
    titleMedium = TextStyle(
        fontFamily = NotoSansArabicFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 26.sp,
        platformStyle = KurdishPlatformStyle,
    ),
    bodyMedium = TextStyle(
        fontFamily = NotoSansArabicFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 24.sp,
        platformStyle = KurdishPlatformStyle,
    ),
    bodySmall = TextStyle(
        fontFamily = NotoSansArabicFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 19.sp,
        platformStyle = KurdishPlatformStyle,
    ),
    labelLarge = TextStyle(
        fontFamily = NotoSansArabicFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        platformStyle = KurdishPlatformStyle,
    ),
    labelMedium = TextStyle(
        fontFamily = NotoSansArabicFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        platformStyle = KurdishPlatformStyle,
    ),
    labelSmall = TextStyle(
        fontFamily = NotoSansArabicFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        platformStyle = KurdishPlatformStyle,
    ),
)
