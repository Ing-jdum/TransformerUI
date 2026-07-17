package dr.intec.transformerui.protocol

import dr.intec.transformerui.domain.OperatingMode
import dr.intec.transformerui.domain.TapPosition

// Builds outgoing command strings per the firmware's wire protocol
// (SerialProtocol.h). The transport is responsible for the trailing newline.
object CommandBuilder {
    fun modeQuery() = "MODE?"
    fun setMode(mode: OperatingMode) = "MODE=${mode.name}"
    fun statusQuery() = "STATUS?"
    fun pzemQuery() = "PZEM?"
    fun requestTap(tap: TapPosition) = "TAP=${tap.code}"
    fun setRelay(index: Int, on: Boolean) = "RELAY=$index,${if (on) 1 else 0}"
    fun restore() = "RESTORE"
}
