package com.qingyun.wendao.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.qingyun.wendao.R

private fun serif(weight: Int) = Font(
    R.font.roboto_serif,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

/** Roboto Serif（可變字型）；中文字會由系統字型補上。 */
val RobotoSerif = FontFamily(serif(400), serif(500), serif(600), serif(700))

/** Material Symbols Rounded：以連字（ligature）把圖示名稱畫成圖示。 */
val SymbolsFont = FontFamily(Font(R.font.material_symbols_rounded))

private val base = Typography()

private fun TextStyle.serif() = copy(fontFamily = RobotoSerif)

val QingyunTypography = Typography(
    displayLarge = base.displayLarge.serif(),
    displayMedium = base.displayMedium.serif(),
    displaySmall = base.displaySmall.serif(),
    headlineLarge = base.headlineLarge.serif(),
    headlineMedium = base.headlineMedium.serif(),
    headlineSmall = base.headlineSmall.serif(),
    titleLarge = base.titleLarge.serif(),
    titleMedium = base.titleMedium.serif(),
    titleSmall = base.titleSmall.serif(),
    bodyLarge = base.bodyLarge.serif(),
    bodyMedium = base.bodyMedium.serif(),
    bodySmall = base.bodySmall.serif(),
    labelLarge = base.labelLarge.serif(),
    labelMedium = base.labelMedium.serif(),
    labelSmall = base.labelSmall.serif(),
)

/** 設計稿 shape = rounded：比 M3 預設再圓一點。 */
val QingyunShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

enum class ThemeMode { System, Light, Dark }

val LocalIsDark = staticCompositionLocalOf { true }

@Composable
fun QingyunTheme(mode: ThemeMode = ThemeMode.System, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    androidx.compose.runtime.CompositionLocalProvider(LocalIsDark provides dark) {
        MaterialExpressiveTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            motionScheme = MotionScheme.expressive(),
            shapes = QingyunShapes,
            typography = QingyunTypography,
            content = content,
        )
    }
}
