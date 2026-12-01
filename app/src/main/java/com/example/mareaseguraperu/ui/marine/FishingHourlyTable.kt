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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.domain.model.CompassDirection
import com.example.mareaseguraperu.domain.model.ForecastPointDescription
import com.example.mareaseguraperu.domain.model.ForecastTime
import com.example.mareaseguraperu.domain.model.MarineConditionEvaluator
import com.example.mareaseguraperu.domain.model.MarineForecastPoint
import com.example.mareaseguraperu.ui.common.asHeading
import com.example.mareaseguraperu.ui.theme.SeaIntensityHigh
import com.example.mareaseguraperu.ui.theme.SeaIntensityLow
import com.example.mareaseguraperu.ui.theme.SeaIntensityModerate
import java.util.Locale
import kotlin.math.roundToInt

private const val HOUR_STEP = 3

private val LabelColumnWidth = 84.dp
private val HourColumnWidth = 48.dp
private val DayRowHeight = 28.dp
private val HourRowHeight = 26.dp
private val WindBarRowHeight = 64.dp
private val WaveBarRowHeight = 60.dp
private val ValueRowHeight = 26.dp
private val DirectionRowHeight = 46.dp
private val DividerHeight = 1.dp
private val TableHeight = DayRowHeight + HourRowHeight + DividerHeight + WindBarRowHeight + ValueRowHeight +
    DirectionRowHeight + DividerHeight + WaveBarRowHeight + ValueRowHeight + DirectionRowHeight

/**
 * Parte para pescadores: varios días, una columna cada 3 horas, con viento (promedio y ráfaga), oleaje,
 * período y direcciones. Diseño propio inspirado en partes marítimos profesionales.
 */
@Composable
fun FishingHourlyTable(points: List<MarineForecastPoint>, modifier: Modifier = Modifier) {
    val columns = points.filter { ForecastTime.hour(it.time) % HOUR_STEP == 0 }
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp)) {
                Text("Viento y oleaje por días", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.asHeading())
                Text("Cada 3 horas. Desliza la tabla para ver los próximos días.", style = MaterialTheme.typography.bodySmall)
            }

            if (columns.isEmpty()) {
                Text(
                    "No hay datos horarios disponibles para este puerto.",
                    modifier = Modifier.padding(12.dp),
                )
            } else {
                val maxWind = maxOf(columns.maxOf { it.windGustKmh }, MarineConditionEvaluator.HIGH_WIND_SPEED)
                val maxWave = maxOf(columns.maxOf { it.waveHeightMeters }, MarineConditionEvaluator.HIGH_WAVE_HEIGHT)
                val days = columns.groupBy { ForecastTime.date(it.time) }.values

                Row {
                    LabelColumn()
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        days.forEachIndexed { index, dayPoints ->
                            if (index > 0) {
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(TableHeight)
                                        .background(MaterialTheme.colorScheme.outline),
                                )
                            }
                            DayBlock(dayPoints = dayPoints, maxWind = maxWind, maxWave = maxWave)
                        }
                    }
                }
            }

            Text(
                "Barra clara: ráfaga; barra intensa: viento promedio. Las flechas indican hacia dónde avanza el viento " +
                    "o el oleaje y la letra de dónde viene. Datos referenciales de Open-Meteo: verifica los avisos " +
                    "oficiales de la Capitanía antes de zarpar.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 12.dp),
            )
        }
    }
}

@Composable
private fun DayBlock(dayPoints: List<MarineForecastPoint>, maxWind: Double, maxWave: Double) {
    Column {
        Box(
            modifier = Modifier
                .width(HourColumnWidth * dayPoints.size)
                .height(DayRowHeight)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                ForecastTime.dayLabel(dayPoints.first().time),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(start = 6.dp),
            )
        }
        Row {
            dayPoints.forEach { point ->
                HourColumn(point = point, maxWind = maxWind, maxWave = maxWave)
            }
        }
    }
}

@Composable
private fun LabelColumn() {
    // Las etiquetas se leen dentro de la descripción de cada hora, así que no se repiten para TalkBack.
    Column(modifier = Modifier.width(LabelColumnWidth).padding(start = 12.dp).clearAndSetSemantics { }) {
        LabelCell("Día", DayRowHeight)
        LabelCell("Hora", HourRowHeight)
        HorizontalDivider()
        LabelCell("Viento\nkm/h", WindBarRowHeight)
        LabelCell("Ráfaga", ValueRowHeight)
        LabelCell("Dir. viento", DirectionRowHeight)
        HorizontalDivider()
        LabelCell("Ola\nm", WaveBarRowHeight)
        LabelCell("Período s", ValueRowHeight)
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
    val description = ForecastPointDescription.describe(point)
    Column(
        modifier = Modifier
            .width(HourColumnWidth)
            .clearAndSetSemantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Cell(HourRowHeight) {
            Text(
                "${ForecastTime.hour(point.time)}h",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        HorizontalDivider()
        Cell(WindBarRowHeight) {
            IntensityBar(
                value = point.windSpeedKmh,
                peakValue = point.windGustKmh,
                maxValue = maxWind,
                color = windColor(point.windSpeedKmh),
                label = point.windSpeedKmh.roundToInt().toString(),
            )
        }
        Cell(ValueRowHeight) {
            Text(point.windGustKmh.roundToInt().toString(), style = MaterialTheme.typography.bodySmall)
        }
        Cell(DirectionRowHeight) {
            DirectionIndicator(point.windDirectionDegrees)
        }
        HorizontalDivider()
        Cell(WaveBarRowHeight) {
            IntensityBar(
                value = point.waveHeightMeters,
                peakValue = null,
                maxValue = maxWave,
                color = waveColor(point.waveHeightMeters),
                label = point.waveHeightMeters.oneDecimal(),
            )
        }
        Cell(ValueRowHeight) {
            Text(point.wavePeriodSeconds.roundToInt().toString(), style = MaterialTheme.typography.bodySmall)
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
private fun IntensityBar(value: Double, peakValue: Double?, maxValue: Double, color: Color, label: String) {
    val fraction = (value / maxValue).toFloat().coerceIn(0.05f, 1f)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .width(16.dp)
                .height(38.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.BottomCenter,
        ) {
            if (peakValue != null) {
                val peakFraction = (peakValue / maxValue).toFloat().coerceIn(fraction, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(peakFraction)
                        .background(color.copy(alpha = 0.35f)),
                )
            }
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
        Canvas(modifier = Modifier.size(20.dp).rotate(degrees + 180f)) {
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
