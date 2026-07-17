package dr.intec.transformerui.domain

// Mirrors one PZEM-004T sensor reading (grid or load side). Numeric fields are
// nullable because the firmware reports "nan" whenever the Modbus read failed.
data class PhaseReading(
    val voltage: Double?,
    val current: Double?,
    val power: Double?,
    val powerFactor: Double?,
    val frequency: Double?,
    val energy: Double?,
    val valid: Boolean,
) {
    companion object {
        val UNKNOWN = PhaseReading(
            voltage = null,
            current = null,
            power = null,
            powerFactor = null,
            frequency = null,
            energy = null,
            valid = false,
        )
    }
}
