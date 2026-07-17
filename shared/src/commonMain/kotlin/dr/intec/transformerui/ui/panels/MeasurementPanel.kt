package dr.intec.transformerui.ui.panels

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dr.intec.transformerui.domain.PhaseReading
import dr.intec.transformerui.ui.components.MeasurementCard

// Shared layout for one side's five measurement cards - the DRY anchor that
// keeps PrimaryPanel and SecondaryPanel from duplicating card wiring; only
// the title, reading, and accent color differ between the two calls.
@Composable
fun MeasurementPanel(title: String, reading: PhaseReading, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxHeight().verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)

        MeasurementCard(
            icon = Icons.Filled.Bolt,
            label = "Voltage",
            value = reading.voltage,
            unit = "V",
            decimals = 1,
            valid = reading.valid,
            accent = accent,
        )
        MeasurementCard(
            icon = Icons.Filled.ElectricBolt,
            label = "Current",
            value = reading.current,
            unit = "A",
            decimals = 2,
            valid = reading.valid,
            accent = accent,
        )
        MeasurementCard(
            icon = Icons.Filled.Waves,
            label = "Frequency",
            value = reading.frequency,
            unit = "Hz",
            decimals = 1,
            valid = reading.valid,
            accent = accent,
        )
        MeasurementCard(
            icon = Icons.Filled.Power,
            label = "Power",
            value = reading.power,
            unit = "W",
            decimals = 0,
            valid = reading.valid,
            accent = accent,
        )
        MeasurementCard(
            icon = Icons.Filled.Insights,
            label = "Power Factor",
            value = reading.powerFactor,
            unit = "",
            decimals = 2,
            valid = reading.valid,
            accent = accent,
        )
    }
}
