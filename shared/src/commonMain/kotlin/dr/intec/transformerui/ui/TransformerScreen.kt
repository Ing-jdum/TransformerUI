package dr.intec.transformerui.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dr.intec.transformerui.domain.ConnectionState
import dr.intec.transformerui.domain.PhaseReading
import dr.intec.transformerui.serial.SIMULATED_PORT_NAME
import dr.intec.transformerui.ui.diagram.TransformerDiagram
import dr.intec.transformerui.ui.panels.PrimaryPanel
import dr.intec.transformerui.ui.panels.SecondaryPanel
import dr.intec.transformerui.ui.toolbar.BottomStatusBar
import dr.intec.transformerui.ui.toolbar.TopToolbar
import dr.intec.transformerui.viewmodel.TransformerViewModel

@Composable
fun TransformerScreen(viewModel: TransformerViewModel, darkTheme: Boolean, onToggleTheme: () -> Unit) {
    val connectionState by viewModel.connectionState.collectAsState()
    val availablePorts by viewModel.availablePorts.collectAsState()
    val status by viewModel.status.collectAsState()
    val commandLog by viewModel.commandLog.collectAsState()
    val faultState by viewModel.faultState.collectAsState()

    var showTestConsole by remember { mutableStateOf(false) }

    val isSimulated = (connectionState as? ConnectionState.Connected)?.portName == SIMULATED_PORT_NAME
    val energized = status?.let { it.grid.valid && it.load.valid } ?: false

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopToolbar(
            connectionState = connectionState,
            mode = status?.mode,
            darkTheme = darkTheme,
            onToggleTheme = onToggleTheme,
            onOpenTestConsole = { showTestConsole = true },
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

        Row(modifier = Modifier.fillMaxWidth().weight(1f)) {
            PrimaryPanel(
                reading = status?.grid ?: PhaseReading.UNKNOWN,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )

            Box(
                modifier = Modifier.weight(1.6f).fillMaxHeight().padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                TransformerDiagram(energized = energized, modifier = Modifier.fillMaxWidth())
            }

            SecondaryPanel(
                reading = status?.load ?: PhaseReading.UNKNOWN,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
        BottomStatusBar(
            connectionState = connectionState,
            status = status,
            isSimulated = isSimulated,
            faultState = faultState,
            onRestore = viewModel::restoreFault,
        )
    }

    if (showTestConsole) {
        TestConsoleDialog(
            connectionState = connectionState,
            availablePorts = availablePorts,
            mode = status?.mode,
            commandLog = commandLog,
            onDismiss = { showTestConsole = false },
            onRefreshPorts = viewModel::refreshPorts,
            onConnect = viewModel::connect,
            onDisconnect = viewModel::disconnect,
            onSendRaw = viewModel::sendRawCommand,
            onRequestTap = viewModel::requestTap,
            onSetMode = viewModel::setMode,
        )
    }
}
