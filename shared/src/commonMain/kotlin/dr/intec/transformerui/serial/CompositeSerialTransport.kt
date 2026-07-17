package dr.intec.transformerui.serial

import dr.intec.transformerui.domain.ConnectionState
import dr.intec.transformerui.domain.SerialPortInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch

// Routes connect/disconnect/send to whichever child transport - real
// hardware or the built-in simulator - matches the requested port name.
// The ViewModel and UI just see one SerialTransport and stay unaware that
// two data sources exist.
class CompositeSerialTransport(
    private val real: SerialTransport,
    private val simulated: SerialTransport,
) : SerialTransport {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var active: SerialTransport = real
    private var mirrorJob: Job? = null

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    override val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    override val incomingLines: Flow<String> = merge(real.incomingLines, simulated.incomingLines)

    override fun listAvailablePorts(): List<SerialPortInfo> = real.listAvailablePorts() + simulated.listAvailablePorts()

    override suspend fun connect(portName: String) {
        active = if (portName == SIMULATED_PORT_NAME) simulated else real
        mirrorJob?.cancel()
        mirrorJob = scope.launch { active.connectionState.collect { _connectionState.value = it } }
        active.connect(portName)
    }

    override fun disconnect() {
        active.disconnect()
    }

    override suspend fun send(line: String) = active.send(line)
}
