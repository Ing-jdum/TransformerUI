package dr.intec.transformerui.domain

enum class FaultState {
    NONE,
    OVERCURRENT,
    OVERVOLTAGE;

    companion object {
        fun fromWireToken(token: String): FaultState? = entries.firstOrNull { it.name == token }
    }
}
