package com.example.mareaseguraperu.ui.marine

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.domain.model.CompassDirection
import com.example.mareaseguraperu.domain.model.MarineConditionEvaluator
import com.example.mareaseguraperu.domain.model.MarineForecastPoint
import com.example.mareaseguraperu.ui.theme.SeaIntensityHigh
import com.example.mareaseguraperu.ui.theme.SeaIntensityLow
import com.example.mareaseguraperu.ui.theme.SeaIntensityModerate
import java.util.Locale

private val LabelColumnWidth = 92.dp
private val HourColumnWidth = 60.dp
private val HourRowHeight = 32.dp
private val BarRowHeight = 64.dp
private val DirectionRowHeight = 52.dp
private val ValueRowHeight = 32.dp

/**
 * Tabla horaria deslizable para el apartado Pesca: viento, oleaje, período y direcciones por hora.
 */
@Composable
fun FishingHourlyTable(points: List<MarineForecastPoint>, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp)) {
                Text("Pronóstico por horas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Desliza la tabla para ver las próximas horas.", style = MaterialTheme.typography.bodySmall)
            }

            if (points.isEmpty()) {
                Text(
                    "No hay datos horarios disponibles para este puerto.",
                    modifier = Modifier.padding(12.dp),
                )
            } else {
                val maxWind = maxOf(points.maxOf { it.windSpeedKmh }, MarineConditionEvaluator.HIGH_WIND_SPEED)
                val maxWave = maxOf(points.maxOf { it.waveHeightMeters }, MarineConditionEvaluator.HIGH_WAVE_HEIGHT)

                Row {
                    LabelColumn()
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        points.forEach { point ->
                            HourColumn(point = point, maxWind = maxWind, maxWave = maxWave)
                        }
                    }
                }
            }

            Text(
                "Las flechas indican hacia dónde avanza el viento o el oleaje; la letra indica de dónde viene. " +
                    "Datos referenciales de Open-Meteo: verifica los avisos oficiales de la Capitanía antes de zarpar.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 12.dp),
            )
        }
    }
}

@Composable
private fun LabelColumn() {
    Column(modifier = Modifier.width(LabelColumnWidth).padding(start = 12.dp)) {
        LabelCell("Hora", HourRowHeight)
        HorizontalDivider()
        LabelCell("Viento\nkm/h", BarRowHeight)
        LabelCell("Dir. viento", DirectionRowHeight)
        HorizontalDivider()
        LabelCell("Ola\nm", BarRowHeight)
        LabelCell("Período\ns", ValueRowHeight)
        LabelCell("Dir. ola", DirectionRowHeight)
    }
}

@Composable
private fun LabelCell(text: String, height: Dp) {
    Box(modifier = Modifier.height(height), contentAlignment = Alignment.CenterStart) {
        Text(text, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun HourColumn(point: MarineForecastPoint, maxWind: Double, maxWave: Double) {
    Column(
        modifier = Modifier.width(HourColumnWidth),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Cell(HourRowHeight) {
            Text(point.time.substringAfter("T").take(5), fontWeight = FontWeight.Bold)
        }
        HorizontalDivider()
        Cell(BarRowHeight) {
            IntensityBar(
                value = point.windSpeedKmh,
                maxValue = maxWind,
                color = windColor(point.windSpeedKmh),
                label = point.windSpeedKmh.oneDecimal(),
            )
        }
        Cell(DirectionRowHeight) {
            DirectionIndicator(point.windDirectionDegrees)
        }
        HorizontalDivider()
        Cell(BarRowHeight) {
            IntensityBar(
                value = point.waveHeightMeters,
                maxValue = maxWave,
                color = waveColor(point.waveHeightMeters),
                label = point.waveHeightMeters.oneDecimal(),
            )
        }
        Cell(ValueRowHeight) {
            Text(point.wavePeriodSeconds.oneDecimal(), style = MaterialTheme.typography.bodyMedium)
        }
        Cell(DirectionRowHeight) {
            DirectionIndicator(point.waveDirectionDegrees)
        }
    }
}

@Composable
private fun Cell(height: Dp, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier.height(height).fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun IntensityBar(value: Double, maxValue: Double, color: Color, label: String) {
    val fraction = (value / maxValue).toFloat().coerceIn(0.05f, 1f)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .width(14.dp)
                .height(36.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(fraction)
                    .background(color),
            )
        }
        Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DirectionIndicator(degrees: Int) {
    val arrowColor = MaterialTheme.colorScheme.primary
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Los grados indican de dónde viene; la flecha apunta hacia dónde avanza.
        Canvas(modifier = Modifier.size(22.dp).rotate(degrees + 180f)) {
            val path = Path().apply {
                moveTo(size.width / 2f, 0f)
                lineTo(size.width, size.height)
                lineTo(size.width / 2f, size.height * 0.72f)
                lineTo(0f, size.height)
                close()
            }
            drawPath(path, arrowColor)
        }
        Text(CompassDirection.fromDegrees(degrees), style = MaterialTheme.typography.labelSmall)
    }
}

private fun windColor(speedKmh: Double): Color = when {
    speedKmh >= MarineConditionEvaluator.HIGH_WIND_SPEED -> SeaIntensityHigh
    speedKmh >= MarineConditionEvaluator.MODERATE_WIND_SPEED -> SeaIntensityModerate
    else -> SeaIntensityLow
}

private fun waveColor(heightMeters: Double): Color = when {
    heightMeters >= MarineConditionEvaluator.HIGH_WAVE_HEIGHT -> SeaIntensityHigh
    heightMeters >= MarineConditionEvaluator.MODERATE_WAVE_HEIGHT -> SeaIntensityModerate
    else -> SeaIntensityLow
}

private fun Double.oneDecimal(): String = String.format(Locale.US, "%.1f", this)
