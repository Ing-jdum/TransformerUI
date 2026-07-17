package dr.intec.transformerui.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dr.intec.transformerui.theme.AccentColors

enum class StatusLevel { NORMAL, FAULT }

@Composable
fun StatusIndicator(level: StatusLevel, label: String, modifier: Modifier = Modifier) {
    val color = if (level == StatusLevel.NORMAL) AccentColors.Emerald else AccentColors.Red
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Dot(color)
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 6.dp),
        )
    }
}

@Composable
fun Dot(color: Color, size: Dp = 8.dp) {
    Box(modifier = Modifier.size(size).background(color, CircleShape))
}
