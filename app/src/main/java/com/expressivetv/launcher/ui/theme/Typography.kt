package com.expressivetv.launcher.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.expressivetv.launcher.R
import com.expressivetv.launcher.data.TypographyScale

val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold)
)

fun buildExpressiveTypography(scale: TypographyScale): Typography {
    val factor = scale.scaleFactor
    val headingWeight = when (scale) {
        TypographyScale.COMPACT -> FontWeight.SemiBold
        TypographyScale.STANDARD -> FontWeight.SemiBold
        TypographyScale.EXPRESSIVE_BOLD -> FontWeight.Bold
    }
    val bodyWeight = when (scale) {
        TypographyScale.COMPACT -> FontWeight.Normal
        TypographyScale.STANDARD -> FontWeight.Normal
        TypographyScale.EXPRESSIVE_BOLD -> FontWeight.Medium
    }

    return Typography(
        displaySmall = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = headingWeight,
            fontSize = (28f * factor).sp,
            lineHeight = (34f * factor).sp,
            letterSpacing = (-0.25).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = headingWeight,
            fontSize = (24f * factor).sp,
            lineHeight = (30f * factor).sp,
            letterSpacing = (-0.15).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = headingWeight,
            fontSize = (20f * factor).sp,
            lineHeight = (26f * factor).sp,
            letterSpacing = 0.2.sp
        ),
        titleLarge = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = headingWeight,
            fontSize = (18f * factor).sp,
            lineHeight = (24f * factor).sp,
            letterSpacing = 0.sp
        ),
        titleMedium = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = headingWeight,
            fontSize = (16f * factor).sp,
            lineHeight = (22f * factor).sp,
            letterSpacing = 0.1.sp
        ),
        titleSmall = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = (14f * factor).sp,
            lineHeight = (18f * factor).sp,
            letterSpacing = 0.1.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = bodyWeight,
            fontSize = (15f * factor).sp,
            lineHeight = (20f * factor).sp,
            letterSpacing = 0.15.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = bodyWeight,
            fontSize = (13f * factor).sp,
            lineHeight = (18f * factor).sp,
            letterSpacing = 0.15.sp
        ),
        bodySmall = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Normal,
            fontSize = (12f * factor).sp,
            lineHeight = (16f * factor).sp,
            letterSpacing = 0.2.sp
        ),
        labelLarge = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = headingWeight,
            fontSize = (14f * factor).sp,
            lineHeight = (18f * factor).sp,
            letterSpacing = 0.1.sp
        ),
        labelMedium = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = (13f * factor).sp,
            lineHeight = (16f * factor).sp,
            letterSpacing = 0.15.sp
        ),
        labelSmall = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Medium,
            fontSize = (11f * factor).sp,
            lineHeight = (14f * factor).sp,
            letterSpacing = 0.4.sp
        )
    )
}
