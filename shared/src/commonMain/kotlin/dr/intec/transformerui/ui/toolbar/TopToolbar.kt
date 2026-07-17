package dr.intec.transformerui.ui.toolbar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dr.intec.transformerui.domain.ConnectionState
import dr.intec.transformerui.domain.OperatingMode
import dr.intec.transformerui.platform.formatCurrentDateTime
import dr.intec.transformerui.theme.AccentColors
import dr.intec.transformerui.ui.components.Dot
import kotlinx.coroutines.delay

@Composable
fun TopToolbar(
    connectionState: ConnectionState,
    mode: OperatingMode?,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onOpenTestConsole: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var now by remember { mutableStateOf(formatCurrentDateTime()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            now = formatCurrentDateTime()
        }
    }

    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(36.dp).background(AccentColors.ElectricBlue.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.School, contentDescription = "Institution logo", tint = AccentColors.ElectricBlue, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = "Transformer Monitoring System",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.weight(1f))

        Text(now, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.width(16.dp))

        ConnectionPill(connectionState)
        Spacer(modifier = Modifier.width(8.dp))

        TestModeButton(active = mode == OperatingMode.TEST, onClick = onOpenTestConsole)
        Spacer(modifier = Modifier.width(8.dp))

        IconButton(onClick = onToggleTheme) {
            Icon(
                imageVector = if (darkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                contentDescription = "Toggle theme",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TestModeButton(active: Boolean, onClick: () -> Unit) {
    val color = if (active) AccentColors.Amber else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier
            .background(color.copy(alpha = if (active) 0.18f else 0.08f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Terminal, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = if (active) "Test Mode: ON" else "Test Mode",
            style = MaterialTheme.typography.labelSmall,
            color = color,
        )
    }
}

@Composable
private fun ConnectionPill(state: ConnectionState) {
    val (color, label) = when (state) {
        is ConnectionState.Connected -> AccentColors.Emerald to "Connected"
        is ConnectionState.Connecting -> AccentColors.Amber to "Connecting…"
        is ConnectionState.Failed -> AccentColors.Red to "Failed"
        ConnectionState.Disconnected -> AccentColors.Red to "Disconnected"
    }
    Row(
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Dot(color)
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
