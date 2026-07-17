package dr.intec.transformerui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dr.intec.transformerui.theme.TransformerTheme
import dr.intec.transformerui.ui.TransformerScreen
import dr.intec.transformerui.viewmodel.TransformerViewModel

@Composable
fun App(viewModel: TransformerViewModel) {
    var darkTheme by remember { mutableStateOf(true) }
    TransformerTheme(darkTheme = darkTheme) {
        TransformerScreen(viewModel, darkTheme = darkTheme, onToggleTheme = { darkTheme = !darkTheme })
    }
}
