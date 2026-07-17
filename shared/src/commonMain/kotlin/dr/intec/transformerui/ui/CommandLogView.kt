package dr.intec.transformerui.ui

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import dr.intec.transformerui.domain.LogEntry

@Composable
fun CommandLogView(entries: List<LogEntry>, modifier: Modifier = Modifier) {
    val listState = rememberLazyListState()
    LaunchedEffect(entries.size) {
        if (entries.isNotEmpty()) listState.scrollToItem(entries.size - 1)
    }

    LazyColumn(state = listState, modifier = modifier) {
        items(entries) { entry ->
            Text(formatEntry(entry), fontFamily = FontFamily.Monospace)
        }
    }
}

private fun formatEntry(entry: LogEntry): String {
    val prefix = when (entry.direction) {
        LogEntry.Direction.TX -> "> "
        LogEntry.Direction.RX -> "< "
        LogEntry.Direction.INFO -> "# "
    }
    return "$prefix${entry.text}"
}
