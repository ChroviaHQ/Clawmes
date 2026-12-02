package com.clawmes.ui

import android.content.res.Resources
import android.graphics.Typeface
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.clawmes.R
import android.graphics.fonts.Font as PlatformFont
import android.graphics.fonts.FontFamily as PlatformFontFamily

private val Cream = Color(0xFFF4EBDD)
private val Paper = Color(0xFFFAEFDA)
private val Bark = Color(0xFF47372F)
private val Soot = Color(0xFF302B29)
private val Night = Color(0xFF221E1C)
private val Ember = Color(0xFFDC805E)
private val Oak = Color(0xFF957756)
private val Sand = Color(0xFFC1A27A)

private val LightPixels = lightColorScheme(
    background = Cream,
    onBackground = Bark,
    surface = Paper,
    onSurface = Bark,
    onSurfaceVariant = Oak,
    primary = Ember,
    onPrimary = Paper,
    outline = Bark,
)

private val DarkPixels = darkColorScheme(
    background = Night,
    onBackground = Cream,
    surface = Soot,
    onSurface = Cream,
    onSurfaceVariant = Sand,
    primary = Ember,
    onPrimary = Night,
    outline = Color(0xFF5A463A),
)

private fun Resources.pixelFamily(primary: Int): FontFamily {
    fun family(res: Int) = PlatformFontFamily.Builder(PlatformFont.Builder(this, res).build()).build()
    return FontFamily(
        Typeface.CustomFallbackBuilder(family(primary))
            .addCustomFallback(family(R.font.fusion_pixel_zh_hans))
            .build(),
    )
}

private fun pixelTypography(resources: Resources): Typography {
    val display = resources.pixelFamily(R.font.silkscreen_bold)
    val terminal = resources.pixelFamily(R.font.vt323)
    return Typography(
        headlineMedium = TextStyle(fontFamily = display, fontSize = 24.sp, letterSpacing = 1.sp),
        titleMedium = TextStyle(fontFamily = display, fontSize = 15.sp, letterSpacing = 1.sp),
        labelMedium = TextStyle(fontFamily = terminal, fontSize = 18.sp, lineHeight = 20.sp),
        labelSmall = TextStyle(fontFamily = terminal, fontSize = 17.sp),
        bodyMedium = TextStyle(fontFamily = terminal, fontSize = 20.sp, lineHeight = 22.sp),
        bodySmall = TextStyle(fontFamily = terminal, fontSize = 18.sp, lineHeight = 20.sp),
    )
}

@Composable
fun ClawmesTheme(content: @Composable () -> Unit) {
    val resources = LocalContext.current.resources
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkPixels else LightPixels,
        typography = remember(resources) { pixelTypography(resources) },
        content = content,
    )
}
