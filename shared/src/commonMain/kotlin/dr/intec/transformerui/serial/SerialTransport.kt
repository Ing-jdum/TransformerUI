package dr.intec.transformerui.serial

import dr.intec.transformerui.domain.ConnectionState
import dr.intec.transformerui.domain.SerialPortInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

// Abstraction over the link to a transformer data source, real or simulated:
// JSerialCommTransport (jvmMain, real hardware) and SimulatedSerialTransport
// (commonMain, built-in demo generator) both implement this. The ViewModel
// and UI only ever see this interface, so they never know which is active.
interface SerialTransport {
    val connectionState: StateFlow<ConnectionState>

    // One emission per newline-terminated line received from the device.
    val incomingLines: Flow<String>

    fun listAvailablePorts(): List<SerialPortInfo>

    suspend fun connect(portName: String)

    fun disconnect()

    suspend fun send(line: String)
}
