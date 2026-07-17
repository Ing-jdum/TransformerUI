package dr.intec.transformerui.domain

enum class OperatingMode {
    AUTO,
    TEST;

    companion object {
        fun fromWireToken(token: String): OperatingMode? =
            entries.firstOrNull { it.name == token }
    }
}
