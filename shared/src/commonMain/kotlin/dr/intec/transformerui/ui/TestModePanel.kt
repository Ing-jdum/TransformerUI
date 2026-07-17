package dr.intec.transformerui.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dr.intec.transformerui.domain.LogEntry
import dr.intec.transformerui.domain.OperatingMode
import dr.intec.transformerui.domain.TapPosition

@Composable
fun TestModePanel(
    connected: Boolean,
    mode: OperatingMode?,
    commandLog: List<LogEntry>,
    onSendRaw: (String) -> Unit,
    onRequestTap: (TapPosition) -> Unit,
) {
    val testModeActive = mode == OperatingMode.TEST
    var rawCommand by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
        Text("Test mode console", style = MaterialTheme.typography.titleMedium)

        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            Button(onClick = { onSendRaw("STATUS?") }, enabled = connected) { Text("STATUS?") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { onSendRaw("PZEM?") }, enabled = connected) { Text("PZEM?") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { onRequestTap(TapPosition.LOW_90V) }, enabled = connected && testModeActive) { Text("TAP=0") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { onRequestTap(TapPosition.MID_110V) }, enabled = connected && testModeActive) { Text("TAP=1") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { onRequestTap(TapPosition.HIGH_127V) }, enabled = connected && testModeActive) { Text("TAP=2") }
        }

        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            OutlinedTextField(
                value = rawCommand,
                onValueChange = { rawCommand = it },
                enabled = connected,
                modifier = Modifier.weight(1f),
                singleLine = true,
                label = { Text("Raw command (e.g. RELAY=2,1)") },
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    if (rawCommand.isNotBlank()) {
                        onSendRaw(rawCommand)
                        rawCommand = ""
                    }
                },
                enabled = connected && rawCommand.isNotBlank(),
            ) { Text("Send") }
        }

        CommandLogView(
            entries = commandLog,
            modifier = Modifier.fillMaxWidth().height(200.dp).padding(top = 8.dp),
        )
    }
}
