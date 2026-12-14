@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package tm.code.ide.ui.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import tm.code.ide.R

private fun flexFont(weight: FontWeight, roundness: Float, opticalSize: TextUnit) = Font(
    resId = R.font.google_sans_flex,
    weight = weight,
    variationSettings = FontVariation.Settings(
        FontVariation.weight(weight.weight),
        FontVariation.Setting("ROND", roundness),
        FontVariation.opticalSizing(opticalSize)
    )
)

private fun monoFont(weight: FontWeight) = Font(
    resId = R.font.jetbrains_mono,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
)

val GoogleSansFlexDisplay = FontFamily(
    flexFont(FontWeight.Bold, roundness = 100f, opticalSize = 36.sp),
    flexFont(FontWeight.SemiBold, roundness = 80f, opticalSize = 24.sp)
)

val GoogleSansFlexBody = FontFamily(
    flexFont(FontWeight.Normal, roundness = 40f, opticalSize = 14.sp),
    flexFont(FontWeight.Medium, roundness = 50f, opticalSize = 14.sp),
    flexFont(FontWeight.SemiBold, roundness = 60f, opticalSize = 16.sp),
    flexFont(FontWeight.Bold, roundness = 70f, opticalSize = 16.sp)
)

val CodeMonoFontFamily = FontFamily(
    monoFont(FontWeight.Normal),
    monoFont(FontWeight.Medium),
    monoFont(FontWeight.Bold)
)

private fun bodyStyle(
    size: TextUnit,
    lineHeight: TextUnit,
    weight: FontWeight = FontWeight.Normal,
    letterSpacing: TextUnit = TextUnit.Unspecified
) = TextStyle(
    fontFamily = GoogleSansFlexBody,
    fontWeight = weight,
    fontSize = size,
    lineHeight = lineHeight,
    letterSpacing = letterSpacing
)

private fun displayStyle(
    size: TextUnit,
    lineHeight: TextUnit,
    weight: FontWeight,
    letterSpacing: TextUnit
) = TextStyle(
    fontFamily = GoogleSansFlexDisplay,
    fontWeight = weight,
    fontSize = size,
    lineHeight = lineHeight,
    letterSpacing = letterSpacing
)

val CodeTypography = Typography(
    displaySmall = bodyStyle(36.sp, 44.sp, FontWeight.Medium, (-0.4).sp),
    displaySmallEmphasized = displayStyle(36.sp, 42.sp, FontWeight.Bold, (-0.8).sp),
    headlineLarge = bodyStyle(30.sp, 36.sp, FontWeight.Medium),
    headlineLargeEmphasized = displayStyle(30.sp, 36.sp, FontWeight.Bold, (-0.6).sp),
    headlineSmall = bodyStyle(22.sp, 28.sp, FontWeight.Medium),
    headlineSmallEmphasized = displayStyle(22.sp, 28.sp, FontWeight.SemiBold, (-0.3).sp),
    titleMedium = bodyStyle(16.sp, 22.sp, FontWeight.Medium),
    titleMediumEmphasized = bodyStyle(16.sp, 22.sp, FontWeight.SemiBold),
    bodyLarge = bodyStyle(15.sp, 22.sp),
    bodyMedium = bodyStyle(13.sp, 19.sp),
    bodyMediumEmphasized = bodyStyle(13.sp, 19.sp, FontWeight.Medium),
    labelLarge = bodyStyle(14.sp, 20.sp, FontWeight.Medium),
    labelLargeEmphasized = bodyStyle(14.sp, 20.sp, FontWeight.SemiBold),
    labelMedium = bodyStyle(12.sp, 16.sp, FontWeight.Medium),
    labelMediumEmphasized = bodyStyle(12.sp, 16.sp, FontWeight.SemiBold)
)

val CodeMonoBodyLarge = TextStyle(
    fontFamily = CodeMonoFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 15.sp,
    lineHeight = 22.sp
)

val CodeMonoBodyMedium = TextStyle(
    fontFamily = CodeMonoFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 13.sp,
    lineHeight = 19.sp
)

val CodeMonoDeviceCode = TextStyle(
    fontFamily = CodeMonoFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 22.sp,
    letterSpacing = 3.sp
)
