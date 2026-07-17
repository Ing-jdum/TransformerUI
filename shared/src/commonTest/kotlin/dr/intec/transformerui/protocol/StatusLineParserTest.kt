package dr.intec.transformerui.protocol

import dr.intec.transformerui.domain.OperatingMode
import dr.intec.transformerui.domain.TapPosition
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StatusLineParserTest {

    private val validLine =
        "STATUS MODE=AUTO TAP=1 SWITCHING=0 BREAKERS=1 " +
            "GRID[V=219.8,I=0.42,P=92.1,PF=0.99,F=60.0,E=12.3] " +
            "LOAD[V=110.2,I=0.83,P=91.0,PF=0.98,F=60.0,E=11.9] " +
            "VALIDGRID=1 VALIDLOAD=1"

    @Test
    fun `parses a fully valid line`() {
        val status = StatusLineParser.parse(validLine)
        requireNotNull(status)

        assertEquals(OperatingMode.AUTO, status.mode)
        assertEquals(TapPosition.MID_110V, status.tap)
        assertEquals(false, status.switching)
        assertEquals(true, status.breakersClosed)

        assertEquals(219.8, status.grid.voltage)
        assertEquals(0.42, status.grid.current)
        assertEquals(92.1, status.grid.power)
        assertEquals(0.99, status.grid.powerFactor)
        assertTrue(status.grid.valid)

        assertEquals(110.2, status.load.voltage)
        assertEquals(0.83, status.load.current)
        assertTrue(status.load.valid)
    }

    @Test
    fun `nan fields become null while other fields still parse`() {
        val line =
            "STATUS MODE=TEST TAP=0 SWITCHING=1 BREAKERS=0 " +
                "GRID[V=nan,I=nan,P=nan,PF=nan,F=nan,E=nan] " +
                "LOAD[V=110.2,I=0.83,P=91.0,PF=0.98,F=60.0,E=11.9] " +
                "VALIDGRID=0 VALIDLOAD=1"

        val status = StatusLineParser.parse(line)
        requireNotNull(status)

        assertNull(status.grid.voltage)
        assertNull(status.grid.current)
        assertEquals(false, status.grid.valid)

        assertEquals(110.2, status.load.voltage)
        assertTrue(status.load.valid)
    }

    @Test
    fun `invalid flags are reflected per side`() {
        val status = StatusLineParser.parse(validLine.replace("VALIDGRID=1", "VALIDGRID=0"))
        requireNotNull(status)

        assertEquals(false, status.grid.valid)
        assertEquals(true, status.load.valid)
    }

    @Test
    fun `all tap codes and modes map correctly`() {
        assertEquals(TapPosition.LOW_90V, StatusLineParser.parse(validLine.replace("TAP=1", "TAP=0"))?.tap)
        assertEquals(TapPosition.MID_110V, StatusLineParser.parse(validLine.replace("TAP=1", "TAP=1"))?.tap)
        assertEquals(TapPosition.HIGH_127V, StatusLineParser.parse(validLine.replace("TAP=1", "TAP=2"))?.tap)

        assertEquals(OperatingMode.AUTO, StatusLineParser.parse(validLine.replace("MODE=AUTO", "MODE=AUTO"))?.mode)
        assertEquals(OperatingMode.TEST, StatusLineParser.parse(validLine.replace("MODE=AUTO", "MODE=TEST"))?.mode)
    }

    @Test
    fun `ignores the startup banner`() {
        assertNull(StatusLineParser.parse("TapChanger ready. Commands: MODE?, MODE=AUTO|TEST, STATUS?, TAP=0|1|2, RELAY=idx,0|1, PZEM?"))
    }

    @Test
    fun `ignores unrelated reply lines`() {
        assertNull(StatusLineParser.parse("OK MODE=TEST"))
        assertNull(StatusLineParser.parse("ERR unknown command: FOO"))
    }
}
