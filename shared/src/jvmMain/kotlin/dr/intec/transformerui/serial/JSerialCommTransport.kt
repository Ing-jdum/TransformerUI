package dr.intec.transformerui.serial

import com.fazecast.jSerialComm.SerialPort
import dr.intec.transformerui.domain.ConnectionState
import dr.intec.transformerui.domain.SerialPortInfo
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Baud fixed to match the firmware's SERIAL_BAUD constant (Config.h) - not
// user-editable since the two ends must agree.
private const val BAUD_RATE = 115200

// Semi-blocking (return as soon as ANY bytes arrive, or after this timeout)
// rather than pure blocking. Pure TIMEOUT_READ_BLOCKING waits for its whole
// internal read buffer (~8KB) to fill before returning anything - at the
// firmware's trickle of ~140 bytes/status-line/second that meant readings
// took nearly a minute to ever show up. Semi-blocking also lets the loop
// periodically re-check for cancellation instead of parking indefinitely.
private const val READ_TIMEOUT_MS = 2000

class JSerialCommTransport : SerialTransport {
    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    override val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _incomingLines = MutableSharedFlow<String>(extraBufferCapacity = 64)
    override val incomingLines: SharedFlow<String> = _incomingLines

    private var port: SerialPort? = null
    private var ioScope: CoroutineScope? = null

    override fun listAvailablePorts(): List<SerialPortInfo> =
        SerialPort.getCommPorts().map { SerialPortInfo(it.systemPortName, it.descriptivePortName) }

    override suspend fun connect(portName: String) = withContext(Dispatchers.IO) {
        _connectionState.value = ConnectionState.Connecting(portName)

        val candidate = SerialPort.getCommPorts().firstOrNull { it.systemPortName == portName }
        if (candidate == null) {
            _connectionState.value = ConnectionState.Failed(portName, "Port not found")
            return@withContext
        }

        if (!candidate.openPort()) {
            _connectionState.value = ConnectionState.Failed(
                portName,
                "Could not open port - it's likely in use by another program " +
                    "(e.g. Arduino IDE's Serial Monitor/Plotter). Close it and try again.",
            )
            return@withContext
        }

        candidate.baudRate = BAUD_RATE
        candidate.setNumDataBits(8)
        candidate.setNumStopBits(SerialPort.ONE_STOP_BIT)
        candidate.setParity(SerialPort.NO_PARITY)
        candidate.setComPortTimeouts(SerialPort.TIMEOUT_READ_SEMI_BLOCKING, READ_TIMEOUT_MS, 0)

        port = candidate
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        ioScope = scope
        _connectionState.value = ConnectionState.Connected(portName)
        scope.launch { readLoop(candidate, portName) }
    }

    private suspend fun readLoop(activePort: SerialPort, portName: String) {
        val reader = BufferedReader(InputStreamReader(activePort.inputStream, Charsets.US_ASCII))
        try {
            while (currentCoroutineContext().isActive) {
                val line = reader.readLine() ?: break
                if (line.isNotEmpty()) _incomingLines.tryEmit(line)
            }
        } catch (_: IOException) {
            // Port was closed (disconnect()) - normal read-loop exit.
        } finally {
            // If the loop ended while we still think we're connected, the
            // link died unexpectedly (e.g. cable unplugged) - surface that
            // instead of leaving the UI silently showing stale readings.
            if (_connectionState.value is ConnectionState.Connected) {
                _connectionState.value = ConnectionState.Failed(portName, "Lost connection to device")
            }
        }
    }

    override fun disconnect() {
        ioScope?.cancel()
        ioScope = null
        port?.closePort()
        port = null
        _connectionState.value = ConnectionState.Disconnected
    }

    override suspend fun send(line: String) = withContext(Dispatchers.IO) {
        val stream = port?.outputStream ?: return@withContext
        stream.write("$line\n".toByteArray())
        stream.flush()
    }
}
