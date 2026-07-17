package dr.intec.transformerui.serial

import dr.intec.transformerui.domain.ConnectionState
import dr.intec.transformerui.domain.OperatingMode
import dr.intec.transformerui.domain.SerialPortInfo
import dr.intec.transformerui.domain.TapPosition
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

const val SIMULATED_PORT_NAME = "SIMULATED"

// Generates believable transformer readings by speaking the exact same wire
// protocol the real firmware does (STATUS lines, OK replies), so it runs
// through the same StatusLineParser/ViewModel/UI pipeline as real hardware -
// no separate "simulated" code path anywhere else in the app. Lets the
// dashboard look alive for a demo with no Arduino attached.
class SimulatedSerialTransport : SerialTransport {
    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    override val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _incomingLines = MutableSharedFlow<String>(extraBufferCapacity = 64)
    override val incomingLines: SharedFlow<String> = _incomingLines

    private var scope: CoroutineScope? = null
    private var mode = OperatingMode.AUTO
    private var tap = TapPosition.MID_110V

    override fun listAvailablePorts(): List<SerialPortInfo> =
        listOf(SerialPortInfo(SIMULATED_PORT_NAME, "Built-in simulator (no hardware needed)"))

    override suspend fun connect(portName: String) {
        _connectionState.value = ConnectionState.Connecting(portName)
        val newScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        scope = newScope
        _connectionState.value = ConnectionState.Connected(portName)
        newScope.launch {
            _incomingLines.tryEmit(
                "TapChanger ready. Commands: MODE?, MODE=AUTO|TEST, STATUS?, TAP=0|1|2, RELAY=idx,0|1, PZEM?",
            )
            while (isActive) {
                delay(1000)
                _incomingLines.tryEmit(buildStatusLine())
            }
        }
    }

    override fun disconnect() {
        scope?.cancel()
        scope = null
        _connectionState.value = ConnectionState.Disconnected
    }

    override suspend fun send(line: String) {
        when {
            line == "MODE=AUTO" -> mode = OperatingMode.AUTO
            line == "MODE=TEST" -> mode = OperatingMode.TEST
            line.startsWith("TAP=") ->
                line.removePrefix("TAP=").toIntOrNull()?.let(TapPosition::fromCode)?.let { tap = it }
        }
        _incomingLines.tryEmit("OK $line")
    }

    private fun buildStatusLine(): String {
        val grid = jitteredReading(voltage = 120.0, current = 4.80, powerFactor = 0.98)
        val load = jitteredReading(voltage = 24.0, current = 22.5, powerFactor = 0.96)
        return "STATUS MODE=${mode.name} TAP=${tap.code} SWITCHING=0 BREAKERS=1 " +
            "GRID[${grid}] LOAD[${load}] VALIDGRID=1 VALIDLOAD=1"
    }

    private fun jitteredReading(voltage: Double, current: Double, powerFactor: Double): String {
        val v = jitter(voltage, 0.01)
        val i = jitter(current, 0.03)
        val pf = jitter(powerFactor, 0.005).coerceIn(0.0, 1.0)
        val p = v * i * pf
        return "V=${v.round2()},I=${i.round2()},P=${p.round2()},PF=${pf.round3()},F=60.0,E=0.0"
    }

    private fun jitter(base: Double, fraction: Double): Double =
        base * (1.0 + Random.nextDouble(-fraction, fraction))

    private fun Double.round2(): Double = kotlin.math.round(this * 100) / 100
    private fun Double.round3(): Double = kotlin.math.round(this * 1000) / 1000
}
