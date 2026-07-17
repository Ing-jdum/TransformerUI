package dr.intec.transformerui.domain

data class TransformerStatus(
    val mode: OperatingMode,
    val tap: TapPosition,
    val switching: Boolean,
    val breakersClosed: Boolean,
    val grid: PhaseReading,
    val load: PhaseReading,
)
