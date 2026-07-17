package dr.intec.transformerui.ui.panels

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dr.intec.transformerui.domain.PhaseReading
import dr.intec.transformerui.theme.AccentColors

@Composable
fun PrimaryPanel(reading: PhaseReading, modifier: Modifier = Modifier) {
    MeasurementPanel(title = "Primary", reading = reading, accent = AccentColors.ElectricBlue, modifier = modifier)
}
