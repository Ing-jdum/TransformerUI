package dr.intec.transformerui.domain

data class LogEntry(
    val direction: Direction,
    val text: String,
    val timestampMillis: Long,
) {
    enum class Direction { TX, RX, INFO }
}
