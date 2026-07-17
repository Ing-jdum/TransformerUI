package dr.intec.transformerui.domain

sealed interface ConnectionState {
    data object Disconnected : ConnectionState
    data class Connecting(val portName: String) : ConnectionState
    data class Connected(val portName: String) : ConnectionState
    data class Failed(val portName: String, val message: String) : ConnectionState
}
