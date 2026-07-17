package dr.intec.transformerui.theme

import androidx.compose.ui.graphics.Color

// Accent palette - constant across light/dark, used for status/energy cues
// rather than routed through MaterialTheme's semantic color slots.
object AccentColors {
    val ElectricBlue = Color(0xFF00C8FF)
    val Cyan = Color(0xFF22D3EE)
    val Emerald = Color(0xFF10B981)
    val Amber = Color(0xFFF59E0B)
    val Red = Color(0xFFEF4444)
}

internal object DarkPalette {
    val Background = Color(0xFF0A0E14)
    val Surface = Color(0xFF12161F)
    val SurfaceElevated = Color(0xFF1A2029)
    val Outline = Color(0xFF2A323D)
    val OnBackground = Color(0xFFE6EDF3)
    val OnSurfaceVariant = Color(0xFFB7C0C8)
}

internal object LightPalette {
    val Background = Color(0xFFF3F5F7)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceElevated = Color(0xFFFFFFFF)
    val Outline = Color(0xFFD6DBE1)
    val OnBackground = Color(0xFF12161F)
    val OnSurfaceVariant = Color(0xFF4B5563)
}
