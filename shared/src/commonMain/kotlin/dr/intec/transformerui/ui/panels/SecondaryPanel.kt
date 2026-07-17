package dr.intec.transformerui.ui.panels

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dr.intec.transformerui.domain.PhaseReading
import dr.intec.transformerui.theme.AccentColors

@Composable
fun SecondaryPanel(reading: PhaseReading, modifier: Modifier = Modifier) {
    MeasurementPanel(title = "Secondary", reading = reading, accent = AccentColors.Cyan, modifier = modifier)
}
