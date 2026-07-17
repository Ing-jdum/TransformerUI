package dr.intec.transformerui.ui.diagram

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import dr.intec.transformerui.theme.AccentColors
import kotlin.math.abs

private const val VIEW_W = 500f
private const val VIEW_H = 280f

// The dashboard's focal point: a stylized transformer redrawn from the
// original SVG as Compose Canvas paths (rather than a static ImageVector) so
// individual parts - windings, terminals, the energy path - can be animated
// independently.
@Composable
fun TransformerDiagram(energized: Boolean, modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "transformer")

    val breathe by infinite.animateFloat(
        initialValue = 0.985f,
        targetValue = 1.015f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breathe",
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow",
    )
    val flowPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing)),
        label = "flow",
    )

    val textMeasurer = rememberTextMeasurer()
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(VIEW_W / VIEW_H)
            .graphicsLayer {
                scaleX = breathe
                scaleY = breathe
            },
    ) {
        val sx = size.width / VIEW_W
        val sy = size.height / VIEW_H
        fun p(x: Float, y: Float) = Offset(x * sx, y * sy)

        val terminalColor = AccentColors.ElectricBlue
        val glowAlpha = if (energized) glowPulse else 0.12f
        val strokeW = 6f * sy

        // Terminal stubs + bridges into the winding region
        drawLine(terminalColor, p(40f, 140f), p(90f, 140f), strokeWidth = strokeW)
        drawLine(terminalColor, p(410f, 140f), p(460f, 140f), strokeWidth = strokeW)
        drawLine(terminalColor, p(90f, 140f), p(120f, 140f), strokeWidth = strokeW)
        drawLine(terminalColor, p(380f, 140f), p(410f, 140f), strokeWidth = strokeW)

        // Terminal glow - brighter once the link is energized with valid data
        listOf(p(40f, 140f), p(460f, 140f)).forEach { pos ->
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(terminalColor.copy(alpha = glowAlpha), Color.Transparent),
                    center = pos,
                    radius = 26f * sy,
                ),
                radius = 26f * sy,
                center = pos,
            )
        }

        // Laminated core
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF8C99A5), Color(0xFF5B6570)),
                start = p(210f, 45f),
                end = p(290f, 235f),
            ),
            topLeft = p(210f, 45f),
            size = Size(80f * sx, 190f * sy),
            cornerRadius = CornerRadius(10f * sx, 10f * sy),
        )

        // Soft pulsing glow behind each winding
        listOf(p(120f, 145f), p(380f, 145f)).forEach { pos ->
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(AccentColors.Cyan.copy(alpha = glowAlpha * 0.5f), Color.Transparent),
                    center = pos,
                    radius = 70f * sy,
                ),
                radius = 70f * sy,
                center = pos,
            )
        }

        drawWinding(anchorX = 120f, controlOffset = 20f, p = ::p, strokeWidth = strokeW)
        drawWinding(anchorX = 380f, controlOffset = -20f, p = ::p, strokeWidth = strokeW)

        // Energy flow particles drifting primary -> secondary through the core
        if (energized) {
            val startX = 90f
            val endX = 410f
            val particleCount = 4
            for (i in 0 until particleCount) {
                val t = (flowPhase + i.toFloat() / particleCount) % 1f
                val pos = p(startX + (endX - startX) * t, 140f)
                val fade = 1f - abs(t - 0.5f) * 1.6f
                drawCircle(
                    color = AccentColors.Cyan.copy(alpha = (0.9f * fade).coerceIn(0f, 1f)),
                    radius = 4f * sy,
                    center = pos,
                )
            }
        }

        drawLabel(textMeasurer, "Primary", p(70f, 22f), labelColor)
        drawLabel(textMeasurer, "Secondary", p(430f, 22f), labelColor)
        drawLabel(textMeasurer, "Transformer", p(250f, 258f), labelColor)
    }
}

private fun DrawScope.drawWinding(anchorX: Float, controlOffset: Float, p: (Float, Float) -> Offset, strokeWidth: Float) {
    val top = p(anchorX, 70f)
    val brush = Brush.linearGradient(
        colors = listOf(AccentColors.ElectricBlue, Color(0xFF0088CC)),
        start = top,
        end = p(anchorX, 220f),
    )
    val path = Path().apply {
        moveTo(top.x, top.y)
        var y = 70f
        repeat(5) {
            val controlPoint = p(anchorX + controlOffset, y + 15f)
            val endPoint = p(anchorX, y + 30f)
            quadraticTo(controlPoint.x, controlPoint.y, endPoint.x, endPoint.y)
            y += 30f
        }
    }
    drawPath(path, brush = brush, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
}

private fun DrawScope.drawLabel(measurer: TextMeasurer, text: String, center: Offset, color: Color) {
    val layout = measurer.measure(text, style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium, color = color))
    drawText(layout, topLeft = Offset(center.x - layout.size.width / 2f, center.y - layout.size.height / 2f))
}
