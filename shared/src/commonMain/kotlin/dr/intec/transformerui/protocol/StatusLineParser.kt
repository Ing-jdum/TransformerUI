package dr.intec.transformerui.protocol

import dr.intec.transformerui.domain.OperatingMode
import dr.intec.transformerui.domain.PhaseReading
import dr.intec.transformerui.domain.TapPosition
import dr.intec.transformerui.domain.TransformerStatus

// Parses the firmware's unsolicited/STATUS? reply line, e.g.:
// STATUS MODE=AUTO TAP=1 SWITCHING=0 BREAKERS=1 GRID[V=219.8,I=0.42,P=92.1,PF=0.99,F=60.0,E=12.3]
//        LOAD[V=110.2,I=0.83,P=91.0,PF=0.98,F=60.0,E=11.9] VALIDGRID=1 VALIDLOAD=1
object StatusLineParser {
    private val bracketPattern = Regex("(GRID|LOAD)\\[(.*?)]")

    fun parse(line: String): TransformerStatus? {
        if (!line.startsWith("STATUS")) return null

        val brackets = bracketPattern.findAll(line).associate { it.groupValues[1] to it.groupValues[2] }
        val gridTokens = brackets["GRID"] ?: return null
        val loadTokens = brackets["LOAD"] ?: return null

        val outerText = bracketPattern.replace(line, "")
        val outer = tokenize(outerText)

        val mode = outer["MODE"]?.let { OperatingMode.fromWireToken(it) } ?: return null
        val tap = outer["TAP"]?.toIntOrNull()?.let { TapPosition.fromCode(it) } ?: return null
        val switching = outer["SWITCHING"]?.toBooleanFlag() ?: return null
        val breakersClosed = outer["BREAKERS"]?.toBooleanFlag() ?: return null
        val validGrid = outer["VALIDGRID"]?.toBooleanFlag() ?: return null
        val validLoad = outer["VALIDLOAD"]?.toBooleanFlag() ?: return null

        return TransformerStatus(
            mode = mode,
            tap = tap,
            switching = switching,
            breakersClosed = breakersClosed,
            grid = parsePhaseReading(gridTokens, validGrid),
            load = parsePhaseReading(loadTokens, validLoad),
        )
    }

    private fun parsePhaseReading(bracketContents: String, valid: Boolean): PhaseReading {
        val fields = tokenize(bracketContents, delimiter = Regex(","))
        return PhaseReading(
            voltage = fields["V"]?.toNullableDouble(),
            current = fields["I"]?.toNullableDouble(),
            power = fields["P"]?.toNullableDouble(),
            powerFactor = fields["PF"]?.toNullableDouble(),
            frequency = fields["F"]?.toNullableDouble(),
            energy = fields["E"]?.toNullableDouble(),
            valid = valid,
        )
    }
}
