package dr.intec.transformerui

import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import dr.intec.transformerui.serial.CompositeSerialTransport
import dr.intec.transformerui.serial.JSerialCommTransport
import dr.intec.transformerui.serial.SIMULATED_PORT_NAME
import dr.intec.transformerui.serial.SimulatedSerialTransport
import dr.intec.transformerui.viewmodel.TransformerViewModel

fun main() = application {
    val transport = remember { CompositeSerialTransport(JSerialCommTransport(), SimulatedSerialTransport()) }
    val viewModel = remember {
        // Starts on the built-in simulator so the dashboard is alive
        // immediately; switch to a real port any time via the test console.
        TransformerViewModel(transport).apply { connect(SIMULATED_PORT_NAME) }
    }

    val windowState = rememberWindowState(
        position = WindowPosition(Alignment.Center),
        size = DpSize(1220.dp, 760.dp),
    )

    Window(
        onCloseRequest = ::exitApplication,
        title = "Transformer Monitoring System",
        state = windowState,
    ) {
        App(viewModel)
    }
}
