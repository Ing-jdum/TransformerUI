package dr.intec.transformerui.domain

enum class TapPosition(val code: Int) {
    LOW_90V(0),
    MID_110V(1),
    HIGH_127V(2);

    companion object {
        fun fromCode(code: Int): TapPosition? = entries.firstOrNull { it.code == code }
    }
}
