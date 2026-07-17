package dr.intec.transformerui.platform

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val formatter = DateTimeFormatter.ofPattern("EEE, MMM d  HH:mm:ss")

actual fun formatCurrentDateTime(): String = LocalDateTime.now().format(formatter)
