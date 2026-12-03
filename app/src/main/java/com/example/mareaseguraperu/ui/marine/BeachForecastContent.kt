package com.example.mareaseguraperu.ui.marine

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.R
import com.example.mareaseguraperu.domain.model.AppSettings
import com.example.mareaseguraperu.domain.model.BeachGuide
import com.example.mareaseguraperu.domain.model.ForecastTime
import com.example.mareaseguraperu.domain.model.MarineConditions
import com.example.mareaseguraperu.domain.model.MarineForecast
import com.example.mareaseguraperu.domain.model.MarineForecastPoint
import com.example.mareaseguraperu.domain.model.UnitFormatter
import com.example.mareaseguraperu.ui.common.MarineIcons
import com.example.mareaseguraperu.ui.common.ReferenceNote
import com.example.mareaseguraperu.ui.common.asHeading
import com.example.mareaseguraperu.ui.common.asLiveStatus
import com.example.mareaseguraperu.ui.theme.SeaIntensityHigh
import com.example.mareaseguraperu.ui.theme.SeaIntensityLow
import com.example.mareaseguraperu.ui.theme.SeaIntensityModerate

/**
 * Apartado Playa pensado para turistas: un veredicto grande tipo semáforo, olas y viento en palabras,
 * consejos cortos y las próximas horas con un color. Las cifras quedan en segundo plano.
 */
@Composable
fun BeachForecastContent(forecast: MarineForecast, settings: AppSettings = AppSettings()) {
    val conditions = forecast.current
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        BeachGuide.mood(conditions).let { mood -> SeaVerdictCard(mood.color(), mood.icon(), mood.title, mood.line) }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PlainWordTile(
                icon = MarineIcons.Wave,
                label = stringResource(R.string.beach_waves),
                word = BeachGuide.waveWord(conditions.waveHeightMeters),
                detail = UnitFormatter.waveText(conditions.waveHeightMeters, settings.waveUnit),
                modifier = Modifier.weight(1f),
            )
            PlainWordTile(
                icon = MarineIcons.Wind,
                label = stringResource(R.string.beach_wind_label),
                word = BeachGuide.windWord(conditions.windSpeedKmh),
                detail = UnitFormatter.windText(conditions.windSpeedKmh, settings.windUnit),
                modifier = Modifier.weight(1f),
            )
        }
        BeachTipsCard(BeachGuide.tips(conditions))
        Text(
            stringResource(R.string.beach_next_hours),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.asHeading(),
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(forecast.hourly.take(8)) { point -> BeachHourChip(point, conditions) }
        }
        Text(
            stringResource(R.string.forecast_updated, ForecastTime.readable(conditions.observedAt)),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

internal fun BeachGuide.Mood.color(): Color = when (this) {
    BeachGuide.Mood.CALM -> SeaIntensityLow
    BeachGuide.Mood.ROUGH -> SeaIntensityModerate
    BeachGuide.Mood.WILD -> SeaIntensityHigh
}

internal fun BeachGuide.Mood.icon(): ImageVector = when (this) {
    BeachGuide.Mood.CALM -> Icons.Default.CheckCircle
    BeachGuide.Mood.ROUGH -> Icons.Default.Info
    BeachGuide.Mood.WILD -> Icons.Default.Warning
}

/** Veredicto grande: color de semáforo, título corto y una sola frase. Lo usan Playa y Pesca. */
@Composable
internal fun SeaVerdictCard(accent: Color, icon: ImageVector, title: String, line: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.16f)),
        shape = MaterialTheme.shapes.large,
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier.size(56.dp).background(accent, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.asLiveStatus()) {
                Text(
                    title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.asHeading(),
                )
                Text(line, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

/** Olas o viento en una palabra; la cifra queda pequeña debajo para quien la quiera. */
@Composable
private fun PlainWordTile(icon: ImageVector, label: String, word: String, detail: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.clearAndSetSemantics { contentDescription = "$label: $word, $detail" },
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(word, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Consejos de pocas palabras, uno por línea con un punto de color. */
@Composable
private fun BeachTipsCard(tips: List<BeachGuide.Tip>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                stringResource(R.string.beach_advice_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.asHeading(),
            )
            tips.forEach { tip ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(tip.text, style = MaterialTheme.typography.bodyLarge)
                }
            }
            ReferenceNote()
        }
    }
}

/** Hora con un punto de color y una palabra: tranquilo, movido o bravo. */
@Composable
private fun BeachHourChip(point: MarineForecastPoint, now: MarineConditions) {
    val mood = BeachGuide.mood(
        now.copy(
            waveHeightMeters = point.waveHeightMeters,
            wavePeriodSeconds = point.wavePeriodSeconds,
            windSpeedKmh = point.windSpeedKmh,
        ),
    )
    val hour = point.time.substringAfter("T").take(5)
    val word = mood.title.substringAfter(" ").replaceFirstChar { it.uppercase() }
    Surface(
        modifier = Modifier
            .widthIn(min = 88.dp)
            .clearAndSetSemantics { contentDescription = "$hour: ${mood.title}" },
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(hour, fontWeight = FontWeight.Bold)
            Box(modifier = Modifier.size(14.dp).background(mood.color(), CircleShape))
            Text(word, style = MaterialTheme.typography.labelMedium)
        }
    }
}
