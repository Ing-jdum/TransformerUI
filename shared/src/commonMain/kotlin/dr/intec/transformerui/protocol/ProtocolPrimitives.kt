package dr.intec.transformerui.protocol

// Splits a delimiter-separated "key=value,key2=value2" string into a map.
// Shared by StatusLineParser for both the outer STATUS tokens (whitespace-
// delimited) and the inner GRID[...]/LOAD[...] bracket contents (comma-
// delimited) so the two never duplicate key=value splitting logic.
fun tokenize(text: String, delimiter: Regex = Regex("\\s+")): Map<String, String> =
    text.trim()
        .split(delimiter)
        .filter { it.isNotEmpty() }
        .mapNotNull { token ->
            val separatorIndex = token.indexOf('=')
            if (separatorIndex < 0) null
            else token.substring(0, separatorIndex) to token.substring(separatorIndex + 1)
        }
        .toMap()

// The firmware prints NaN (failed PZEM read) via C's printf as "nan" - treat
// that, and anything else unparsable, as "no reading" rather than crashing.
fun String.toNullableDouble(): Double? =
    if (equals("nan", ignoreCase = true)) null else toDoubleOrNull()

fun String.toBooleanFlag(): Boolean? = when (this) {
    "0" -> false
    "1" -> true
    else -> null
}
