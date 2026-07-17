package dr.intec.transformerui.protocol

import dr.intec.transformerui.domain.FaultState

// The firmware prints "FAULT_STATE=<NONE|OVERCURRENT|OVERVOLTAGE>" on its own
// line (both after STATUS and after PZEM?), separate from StatusLineParser's
// "STATUS ..." line.
object FaultLineParser {
    fun parse(line: String): FaultState? =
        tokenize(line)["FAULT_STATE"]?.let { FaultState.fromWireToken(it) }
}
