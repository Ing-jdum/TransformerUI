package dr.intec.transformerui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val darkScheme = darkColorScheme(
    primary = AccentColors.ElectricBlue,
    secondary = AccentColors.Cyan,
    tertiary = AccentColors.Emerald,
    error = AccentColors.Red,
    background = DarkPalette.Background,
    surface = DarkPalette.Surface,
    surfaceVariant = DarkPalette.SurfaceElevated,
    outline = DarkPalette.Outline,
    onBackground = DarkPalette.OnBackground,
    onSurface = DarkPalette.OnBackground,
    onSurfaceVariant = DarkPalette.OnSurfaceVariant,
)

private val lightScheme = lightColorScheme(
    primary = AccentColors.ElectricBlue,
    secondary = AccentColors.Cyan,
    tertiary = AccentColors.Emerald,
    error = AccentColors.Red,
    background = LightPalette.Background,
    surface = LightPalette.Surface,
    surfaceVariant = LightPalette.SurfaceElevated,
    outline = LightPalette.Outline,
    onBackground = LightPalette.OnBackground,
    onSurface = LightPalette.OnBackground,
    onSurfaceVariant = LightPalette.OnSurfaceVariant,
)

private val typography = Typography(
    headlineMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 22.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp),
)

@Composable
fun TransformerTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) darkScheme else lightScheme,
        typography = typography,
        content = content,
    )
}
