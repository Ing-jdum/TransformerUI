package dr.intec.transformerui.ui.components

import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToLong

// Fixed-decimal formatting without java.lang.String.format, which isn't
// available from commonMain - a single rounding step onto a scaled Long
// avoids the floating-point carry bugs a naive whole/fraction split would hit.
fun formatFixed(value: Double, decimals: Int): String {
    val multiplier = 10.0.pow(decimals)
    val scaled = (value * multiplier).roundToLong()
    val negative = scaled < 0
    val absScaled = abs(scaled)
    val wholeMultiplier = multiplier.toLong()
    val whole = absScaled / wholeMultiplier
    val fraction = absScaled % wholeMultiplier
    val fractionText = if (decimals > 0) "." + fraction.toString().padStart(decimals, '0') else ""
    return (if (negative) "-" else "") + whole.toString() + fractionText
}
