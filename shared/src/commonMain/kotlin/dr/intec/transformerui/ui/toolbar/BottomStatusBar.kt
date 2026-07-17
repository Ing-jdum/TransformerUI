package dr.intec.transformerui.ui.toolbar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dr.intec.transformerui.domain.ConnectionState
import dr.intec.transformerui.domain.FaultState
import dr.intec.transformerui.domain.TransformerStatus
import dr.intec.transformerui.theme.AccentColors
import dr.intec.transformerui.ui.components.Dot

@Composable
fun BottomStatusBar(
    connectionState: ConnectionState,
    status: TransformerStatus?,
    isSimulated: Boolean,
    faultState: FaultState,
    onRestore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        val systemOnline = connectionState is ConnectionState.Connected
        StatusField("System", if (systemOnline) "Online" else "Offline", if (systemOnline) AccentColors.Emerald else AccentColors.Red)
        Divider()
        StatusField("Link", if (status != null) "Receiving data" else "No data", if (status != null) AccentColors.Emerald else AccentColors.Amber)
        Divider()
        StatusField("Simulation", if (isSimulated) "ON" else "OFF", if (isSimulated) AccentColors.Cyan else MaterialTheme.colorScheme.onSurfaceVariant)
        Divider()
        StatusField("Refresh rate", "1.0 s", MaterialTheme.colorScheme.onSurfaceVariant)
        Divider()
        StatusField("Tap position", status?.tap?.name ?: "—", AccentColors.ElectricBlue)
        Divider()
        StatusField("Fault", faultState.name, if (faultState == FaultState.NONE) AccentColors.Emerald else AccentColors.Red)
        if (faultState != FaultState.NONE) {
            Button(
                onClick = onRestore,
                colors = ButtonDefaults.buttonColors(containerColor = AccentColors.Red),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            ) {
                Text("Restore", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun Divider() {
    VerticalDivider(modifier = Modifier.height(16.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
}

@Composable
private fun StatusField(label: String, value: String, indicatorColor: androidx.compose.ui.graphics.Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Dot(indicatorColor, size = 6.dp)
        Text(
            text = "  $label:",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = " $value",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}
