package dr.intec.transformerui.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import dr.intec.transformerui.domain.ConnectionState
import dr.intec.transformerui.domain.LogEntry
import dr.intec.transformerui.domain.OperatingMode
import dr.intec.transformerui.domain.SerialPortInfo
import dr.intec.transformerui.domain.TapPosition
import dr.intec.transformerui.theme.AccentColors
import dr.intec.transformerui.ui.components.Dot

@Composable
private fun ModeSwitchRow(mode: OperatingMode?, onSetMode: (OperatingMode) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Dot(if (mode == OperatingMode.TEST) AccentColors.Amber else AccentColors.Emerald)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Mode: ${mode?.name ?: "—"}",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = { onSetMode(if (mode == OperatingMode.TEST) OperatingMode.AUTO else OperatingMode.TEST) },
            colors = ButtonDefaults.buttonColors(containerColor = AccentColors.ElectricBlue),
        ) {
            Text(if (mode == OperatingMode.TEST) "Switch to AUTO" else "Switch to TEST")
        }
    }
}

// Hosts the port picker and raw-command console behind a dialog so the main
// dashboard stays a clean, form-free SCADA view - opened from the toolbar's
// test-console button.
@Composable
fun TestConsoleDialog(
    connectionState: ConnectionState,
    availablePorts: List<SerialPortInfo>,
    mode: OperatingMode?,
    commandLog: List<LogEntry>,
    onDismiss: () -> Unit,
    onRefreshPorts: () -> Unit,
    onConnect: (String) -> Unit,
    onDisconnect: () -> Unit,
    onSendRaw: (String) -> Unit,
    onRequestTap: (TapPosition) -> Unit,
    onSetMode: (OperatingMode) -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
        ) {
            Column(modifier = Modifier.width(640.dp).padding(20.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Connection & test console", style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }

                ConnectionBar(
                    connectionState = connectionState,
                    availablePorts = availablePorts,
                    onRefreshPorts = onRefreshPorts,
                    onConnect = onConnect,
                    onDisconnect = onDisconnect,
                )

                Spacer(modifier = Modifier.height(12.dp))
                ModeSwitchRow(mode = mode, onSetMode = onSetMode)
                Spacer(modifier = Modifier.height(12.dp))

                TestModePanel(
                    connected = connectionState is ConnectionState.Connected,
                    mode = mode,
                    commandLog = commandLog,
                    onSendRaw = onSendRaw,
                    onRequestTap = onRequestTap,
                )
            }
        }
    }
}
