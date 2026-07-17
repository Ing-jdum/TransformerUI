package dr.intec.transformerui.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dr.intec.transformerui.domain.ConnectionState
import dr.intec.transformerui.domain.SerialPortInfo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectionBar(
    connectionState: ConnectionState,
    availablePorts: List<SerialPortInfo>,
    onRefreshPorts: () -> Unit,
    onConnect: (String) -> Unit,
    onDisconnect: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedPort by remember { mutableStateOf<SerialPortInfo?>(null) }
    val isConnected = connectionState is ConnectionState.Connected
    val isConnecting = connectionState is ConnectionState.Connecting

    Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it && !isConnected },
        ) {
            TextField(
                value = selectedPort?.let { "${it.systemName} (${it.descriptiveName})" } ?: "Select port…",
                onValueChange = {},
                readOnly = true,
                enabled = !isConnected,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).weight(1f),
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                availablePorts.forEach { port ->
                    DropdownMenuItem(
                        text = { Text("${port.systemName} (${port.descriptiveName})") },
                        onClick = {
                            selectedPort = port
                            expanded = false
                        },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))
        IconButton(onClick = onRefreshPorts, enabled = !isConnected) { Text("⟳") }
        Spacer(modifier = Modifier.width(8.dp))

        if (isConnected) {
            Button(onClick = onDisconnect) { Text("Disconnect") }
        } else {
            Button(onClick = { selectedPort?.let { onConnect(it.systemName) } }, enabled = selectedPort != null && !isConnecting) {
                Text(if (isConnecting) "Connecting…" else "Connect")
            }
        }

        Spacer(modifier = Modifier.width(12.dp))
        Text(connectionStateLabel(connectionState), style = MaterialTheme.typography.bodyMedium)
    }
}

private fun connectionStateLabel(state: ConnectionState): String = when (state) {
    is ConnectionState.Disconnected -> "Disconnected"
    is ConnectionState.Connecting -> "Connecting to ${state.portName}…"
    is ConnectionState.Connected -> "Connected to ${state.portName}"
    is ConnectionState.Failed -> "Failed (${state.portName}): ${state.message}"
}
