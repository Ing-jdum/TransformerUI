package dr.intec.transformerui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dr.intec.transformerui.domain.ConnectionState
import dr.intec.transformerui.domain.FaultState
import dr.intec.transformerui.domain.LogEntry
import dr.intec.transformerui.domain.OperatingMode
import dr.intec.transformerui.domain.SerialPortInfo
import dr.intec.transformerui.domain.TapPosition
import dr.intec.transformerui.domain.TransformerStatus
import dr.intec.transformerui.protocol.CommandBuilder
import dr.intec.transformerui.protocol.FaultLineParser
import dr.intec.transformerui.protocol.StatusLineParser
import dr.intec.transformerui.serial.SerialTransport
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val MAX_LOG_ENTRIES = 500

// Owns all application logic: connecting/disconnecting, sending commands and
// tracking the latest parsed status. Composables only read the exposed
// StateFlows and call these functions - no logic lives in the UI layer.
@OptIn(ExperimentalTime::class)
class TransformerViewModel(private val transport: SerialTransport) : ViewModel() {

    val connectionState: StateFlow<ConnectionState> = transport.connectionState

    private val _availablePorts = MutableStateFlow<List<SerialPortInfo>>(emptyList())
    val availablePorts: StateFlow<List<SerialPortInfo>> = _availablePorts.asStateFlow()

    private val _status = MutableStateFlow<TransformerStatus?>(null)
    val status: StateFlow<TransformerStatus?> = _status.asStateFlow()

    private val _commandLog = MutableStateFlow<List<LogEntry>>(emptyList())
    val commandLog: StateFlow<List<LogEntry>> = _commandLog.asStateFlow()

    private val _faultState = MutableStateFlow(FaultState.NONE)
    val faultState: StateFlow<FaultState> = _faultState.asStateFlow()

    init {
        viewModelScope.launch {
            transport.incomingLines.collect { line ->
                appendLog(LogEntry.Direction.RX, line)
                StatusLineParser.parse(line)?.let { _status.value = it }
                FaultLineParser.parse(line)?.let { _faultState.value = it }
            }
        }
        refreshPorts()
    }

    fun refreshPorts() {
        // listAvailablePorts() is a blocking native call - keep it off the UI thread.
        viewModelScope.launch(Dispatchers.IO) {
            val ports = transport.listAvailablePorts()
            _availablePorts.value = ports
        }
    }

    fun connect(portName: String) {
        viewModelScope.launch { transport.connect(portName) }
    }

    fun disconnect() {
        viewModelScope.launch(Dispatchers.IO) { transport.disconnect() }
    }

    fun setMode(mode: OperatingMode) = sendRawCommand(CommandBuilder.setMode(mode))

    fun requestTap(tap: TapPosition) = sendRawCommand(CommandBuilder.requestTap(tap))

    fun setRelay(index: Int, on: Boolean) = sendRawCommand(CommandBuilder.setRelay(index, on))

    fun restoreFault() = sendRawCommand(CommandBuilder.restore())

    fun sendRawCommand(line: String) {
        appendLog(LogEntry.Direction.TX, line)
        viewModelScope.launch { transport.send(line) }
    }

    private fun appendLog(direction: LogEntry.Direction, text: String) {
        val entry = LogEntry(direction, text, Clock.System.now().toEpochMilliseconds())
        _commandLog.update { (it + entry).takeLast(MAX_LOG_ENTRIES) }
    }

    override fun onCleared() {
        transport.disconnect()
    }
}
