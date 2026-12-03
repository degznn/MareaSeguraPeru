package com.example.mareaseguraperu.ui.marine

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
import androidx.compose.material3.Icon
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.unit.sp
import com.example.mareaseguraperu.ui.common.Banderola
import androidx.compose.material3.MaterialTheme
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
import com.example.mareaseguraperu.ui.common.enterAnimation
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
        BeachGuide.mood(conditions).let { mood -> SeaVerdictCard(mood.color(), mood.word(), mood.title, mood.line, modifier = Modifier.enterAnimation(0)) }
        Text(
            stringResource(R.string.beach_flag_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.enterAnimation(1)) {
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
        Box(modifier = Modifier.enterAnimation(2)) { BeachTipsCard(BeachGuide.tips(conditions)) }
        Text(
            stringResource(R.string.beach_next_hours),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.asHeading(),
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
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

/** Palabra del estado para la banderola: Tranquilo, Picado o Bravo. */
internal fun BeachGuide.Mood.word(): String = title.substringAfter(" ").replaceFirstChar { it.uppercase() }

/**
 * Veredicto con banderola: el banderín de color, un título grande y una sola frase. Lo usan Inicio, Pesca y Playa.
 * Sin tarjeta: la jerarquía la da el tamaño de letra. La banderola oculta su etiqueta porque el título ya dice el estado.
 */
@Composable
internal fun SeaVerdictCard(accent: Color, stateWord: String, title: String, line: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Banderola(color = accent, stateWord = stateWord, showLabel = false, modifier = Modifier.padding(top = 4.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.asLiveStatus()) {
            Text(
                title,
                style = MaterialTheme.typography.headlineMedium,
                fontSize = 32.sp,
                lineHeight = 36.sp,
                modifier = Modifier.asHeading(),
            )
            Text(line, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

/** Olas o viento en una palabra grande; la cifra queda pequeña debajo para quien la quiera. */
@Composable
private fun PlainWordTile(icon: ImageVector, label: String, word: String, detail: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.clearAndSetSemantics { contentDescription = "$label: $word, $detail" },
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(word, style = MaterialTheme.typography.headlineMedium)
        Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Consejos numerados 01–04 en ámbar, sin tarjeta, separados del resto por un divisor. */
@Composable
private fun BeachTipsCard(tips: List<BeachGuide.Tip>) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text(
            stringResource(R.string.beach_advice_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.asHeading(),
        )
        tips.forEachIndexed { index, tip ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "%02d".format(index + 1),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = SeaIntensityModerate,
                    modifier = Modifier.clearAndSetSemantics { },
                )
                Text(tip.text, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            }
        }
        ReferenceNote()
    }
}

/** Hora con una banderola pequeña y la palabra del estado: tranquilo, picado o bravo. */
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
    Column(
        modifier = Modifier
            .widthIn(min = 64.dp)
            .clearAndSetSemantics { contentDescription = "$hour: ${mood.title}" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(hour, style = MaterialTheme.typography.labelLarge)
        Banderola(color = mood.color(), stateWord = mood.word(), showLabel = false, width = 24.dp)
        Text(mood.word(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
