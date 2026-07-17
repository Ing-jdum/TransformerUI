package dr.intec.transformerui.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingFlat
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dr.intec.transformerui.theme.AccentColors

enum class Trend { UP, DOWN, FLAT }

// Compares each new value against the previous one it was shown - a purely
// visual concern (did the number move since last frame), so it lives here in
// the UI layer rather than in the ViewModel.
@Composable
fun rememberTrend(value: Double?): Trend {
    var previous by remember { mutableStateOf(value) }
    val trend = when {
        value == null || previous == null -> Trend.FLAT
        value > previous!! * 1.001 -> Trend.UP
        value < previous!! * 0.999 -> Trend.DOWN
        else -> Trend.FLAT
    }
    previous = value
    return trend
}

@Composable
fun TrendIndicator(trend: Trend, modifier: Modifier = Modifier) {
    val (icon, color) = when (trend) {
        Trend.UP -> Icons.AutoMirrored.Filled.TrendingUp to AccentColors.Emerald
        Trend.DOWN -> Icons.AutoMirrored.Filled.TrendingDown to AccentColors.Amber
        Trend.FLAT -> Icons.AutoMirrored.Filled.TrendingFlat to AccentColors.Cyan
    }
    Icon(icon, contentDescription = trend.name, tint = color, modifier = modifier.size(16.dp))
}
