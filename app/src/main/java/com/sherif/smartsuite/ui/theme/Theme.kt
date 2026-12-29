package com.sherif.smartsuite.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Ink = Color(0xFF231A33)
val Violet = Color(0xFF5B3E8C)
val VioletDeep = Color(0xFF3B2A55)
val Lilac = Color(0xFFE9DDFF)
val Amber = Color(0xFFFFC85C)
val Mint = Color(0xFF9FE3C8)
val Peach = Color(0xFFFFC9B0)
val Surface = Color(0xFFFDF8FF)
val SurfaceAlt = Color(0xFFF3ECFA)

private val LightColors = lightColorScheme(
    primary = Violet,
    onPrimary = Color.White,
    primaryContainer = Lilac,
    onPrimaryContainer = VioletDeep,
    secondary = Color(0xFF2F7F6B),
    onSecondary = Color.White,
    secondaryContainer = Mint,
    onSecondaryContainer = Color(0xFF113A31),
    tertiary = Color(0xFFB5642A),
    onTertiary = Color.White,
    tertiaryContainer = Peach,
    onTertiaryContainer = Color(0xFF3E1C08),
    background = Surface,
    onBackground = Ink,
    surface = Surface,
    onSurface = Ink,
    surfaceVariant = SurfaceAlt,
    onSurfaceVariant = Color(0xFF4C4260),
    outline = Color(0xFF7C7291)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFCDB6FF),
    onPrimary = Color(0xFF2B1A4A),
    primaryContainer = Color(0xFF43306B),
    onPrimaryContainer = Lilac,
    secondary = Mint,
    onSecondary = Color(0xFF0B2A22),
    tertiary = Peach,
    onTertiary = Color(0xFF3E1C08),
    background = Color(0xFF171122),
    onBackground = Color(0xFFEDE6F7),
    surface = Color(0xFF1D1730),
    onSurface = Color(0xFFEDE6F7),
    surfaceVariant = Color(0xFF2A2340),
    onSurfaceVariant = Color(0xFFCBC2DE)
)

private val SmartTypography = Typography(
    headlineLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 36.sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 21.sp, lineHeight = 27.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 18.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 15.sp)
)

@Composable
fun SmartSuiteTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = SmartTypography,
        content = content
    )
}
