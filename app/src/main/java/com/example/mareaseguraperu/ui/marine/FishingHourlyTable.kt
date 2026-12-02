package com.example.mareaseguraperu.ui.marine

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.R
import com.example.mareaseguraperu.domain.model.AppSettings
import com.example.mareaseguraperu.domain.model.CompassDirection
import com.example.mareaseguraperu.domain.model.ForecastPointDescription
import com.example.mareaseguraperu.domain.model.ForecastTime
import com.example.mareaseguraperu.domain.model.MarineConditionEvaluator
import com.example.mareaseguraperu.domain.model.MarineForecastPoint
import com.example.mareaseguraperu.domain.model.UnitFormatter
import com.example.mareaseguraperu.ui.common.ReferenceNote
import com.example.mareaseguraperu.ui.common.SeeMoreButton
import com.example.mareaseguraperu.ui.common.asHeading
import com.example.mareaseguraperu.ui.theme.SeaIntensityHigh
import com.example.mareaseguraperu.ui.theme.SeaIntensityLow
import com.example.mareaseguraperu.ui.theme.SeaIntensityModerate
import kotlin.math.roundToInt

private const val HOUR_STEP = 3

/**
 * Medidas de la tabla. Crecen con el tamaño de letra del sistema para que los textos no se corten.
 */
private class TableSizes(scale: Float) {
    val labelColumnWidth = 84.dp * scale
    val hourColumnWidth = 48.dp * scale
    val dayRow = 28.dp * scale
    val hourRow = 26.dp * scale
    val windBarRow = 64.dp * scale
    val waveBarRow = 60.dp * scale
    val valueRow = 26.dp * scale
    val directionRow = 46.dp * scale
    private val divider = 1.dp
    val tableHeight = dayRow + hourRow + divider + windBarRow + valueRow + directionRow + divider + waveBarRow +
        valueRow + directionRow
}

private const val MAX_TABLE_SCALE = 2f
private const val BAR_ANIMATION_MS = 600
private val LocalTableSizes = staticCompositionLocalOf { TableSizes(1f) }
private val LocalTableUnits = staticCompositionLocalOf { AppSettings() }

/**
 * Parte para pescadores: varios días, una columna cada 3 horas, con viento (promedio y ráfaga), oleaje,
 * período y direcciones. Diseño propio inspirado en partes marítimos profesionales.
 */
@Composable
fun FishingHourlyTable(
    points: List<MarineForecastPoint>,
    modifier: Modifier = Modifier,
    settings: AppSettings = AppSettings(),
) {
    val columns = points.filter { ForecastTime.hour(it.time) % HOUR_STEP == 0 }
    val scale = LocalDensity.current.fontScale.coerceIn(1f, MAX_TABLE_SCALE)
    val tableSizes = remember(scale) { TableSizes(scale) }
    CompositionLocalProvider(LocalTableSizes provides tableSizes, LocalTableUnits provides settings) {
        TableCard(columns = columns, modifier = modifier)
    }
}

@Composable
private fun TableCard(columns: List<MarineForecastPoint>, modifier: Modifier) {
    val sizes = LocalTableSizes.current
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp)) {
                Text(stringResource(R.string.table_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.asHeading())
                Text(stringResource(R.string.table_subtitle), style = MaterialTheme.typography.bodySmall)
            }

            if (columns.isEmpty()) {
                Text(
                    stringResource(R.string.table_no_data),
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
                                        .height(sizes.tableHeight)
                                        .background(MaterialTheme.colorScheme.outline),
                                )
                            }
                            DayBlock(
                                dayPoints = dayPoints,
                                maxWind = maxWind,
                                maxWave = maxWave,
                                nowTime = columns.first().time,
                            )
                        }
                    }
                }
            }

            Row(modifier = Modifier.padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                ReferenceNote(modifier = Modifier.weight(1f))
                SeeMoreButton(sheetTitle = stringResource(R.string.table_help), label = stringResource(R.string.table_help)) {
                    Text(stringResource(R.string.table_legend), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
private fun DayBlock(dayPoints: List<MarineForecastPoint>, maxWind: Double, maxWave: Double, nowTime: String) {
    val sizes = LocalTableSizes.current
    Column {
        Box(
            modifier = Modifier
                .width(sizes.hourColumnWidth * dayPoints.size)
                .height(sizes.dayRow)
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
                HourColumn(point = point, maxWind = maxWind, maxWave = maxWave, isNow = point.time == nowTime)
            }
        }
    }
}

@Composable
private fun LabelColumn() {
    val units = LocalTableUnits.current
    val sizes = LocalTableSizes.current
    // Las etiquetas se leen dentro de la descripción de cada hora, así que no se repiten para TalkBack.
    Column(modifier = Modifier.width(sizes.labelColumnWidth).padding(start = 12.dp).clearAndSetSemantics { }) {
        LabelCell(stringResource(R.string.table_day), sizes.dayRow)
        LabelCell(stringResource(R.string.table_hour), sizes.hourRow)
        HorizontalDivider()
        LabelCell(stringResource(R.string.table_wind, units.windUnit.symbol), sizes.windBarRow)
        LabelCell(stringResource(R.string.table_gust), sizes.valueRow)
        LabelCell(stringResource(R.string.table_wind_direction), sizes.directionRow)
        HorizontalDivider()
        LabelCell(stringResource(R.string.table_wave, units.waveUnit.symbol), sizes.waveBarRow)
        LabelCell(stringResource(R.string.table_period), sizes.valueRow)
        LabelCell(stringResource(R.string.table_wave_direction), sizes.directionRow)
    }
}

@Composable
private fun LabelCell(text: String, height: Dp) {
    Box(modifier = Modifier.height(height), contentAlignment = Alignment.CenterStart) {
        Text(text, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun HourColumn(point: MarineForecastPoint, maxWind: Double, maxWave: Double, isNow: Boolean) {
    val units = LocalTableUnits.current
    val sizes = LocalTableSizes.current
    val description = (if (isNow) stringResource(R.string.table_now) + ". " else "") +
        ForecastPointDescription.describe(point, units.windUnit, units.waveUnit)
    // La columna más cercana a la hora actual se resalta para ubicarse rápido en la tabla.
    val highlight = if (isNow) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else Color.Transparent
    Column(
        modifier = Modifier
            .width(sizes.hourColumnWidth)
            .background(highlight)
            .clearAndSetSemantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Cell(sizes.hourRow) {
            Text(
                if (isNow) stringResource(R.string.table_now) else stringResource(R.string.table_hour_short, ForecastTime.hour(point.time)),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        HorizontalDivider()
        Cell(sizes.windBarRow) {
            IntensityBar(
                value = point.windSpeedKmh,
                peakValue = point.windGustKmh,
                maxValue = maxWind,
                color = windColor(point.windSpeedKmh),
                label = UnitFormatter.windShort(point.windSpeedKmh, units.windUnit),
            )
        }
        Cell(sizes.valueRow) {
            Text(UnitFormatter.windShort(point.windGustKmh, units.windUnit), style = MaterialTheme.typography.bodySmall)
        }
        Cell(sizes.directionRow) {
            DirectionIndicator(point.windDirectionDegrees)
        }
        HorizontalDivider()
        Cell(sizes.waveBarRow) {
            IntensityBar(
                value = point.waveHeightMeters,
                peakValue = null,
                maxValue = maxWave,
                color = waveColor(point.waveHeightMeters),
                label = UnitFormatter.waveShort(point.waveHeightMeters, units.waveUnit),
            )
        }
        Cell(sizes.valueRow) {
            Text(point.wavePeriodSeconds.roundToInt().toString(), style = MaterialTheme.typography.bodySmall)
        }
        Cell(sizes.directionRow) {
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
    val targetFraction = (value / maxValue).toFloat().coerceIn(0.05f, 1f)
    val targetPeak = peakValue?.let { (it / maxValue).toFloat().coerceIn(targetFraction, 1f) }
    // Las barras crecen desde abajo al aparecer y se ajustan con suavidad al cambiar de puerto.
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val fraction by animateFloatAsState(
        targetValue = if (visible) targetFraction else 0f,
        animationSpec = tween(durationMillis = BAR_ANIMATION_MS),
        label = "barra",
    )
    val peakFraction by animateFloatAsState(
        targetValue = if (visible) targetPeak ?: 0f else 0f,
        animationSpec = tween(durationMillis = BAR_ANIMATION_MS),
        label = "rafaga",
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .width(16.dp)
                .height(38.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.BottomCenter,
        ) {
            if (targetPeak != null) {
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
