package com.example.mareaseguraperu.ui.marine

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.R
import com.example.mareaseguraperu.domain.model.AppSettings
import com.example.mareaseguraperu.domain.model.BeachAdvice
import com.example.mareaseguraperu.domain.model.CompassDirection
import com.example.mareaseguraperu.domain.model.ForecastTime
import com.example.mareaseguraperu.domain.model.MarineConditionEvaluator
import com.example.mareaseguraperu.domain.model.MarineForecast
import com.example.mareaseguraperu.domain.model.MarineForecastPoint
import com.example.mareaseguraperu.domain.model.UnitFormatter
import com.example.mareaseguraperu.ui.common.ReferenceNote
import com.example.mareaseguraperu.ui.common.SeeMoreButton
import com.example.mareaseguraperu.ui.common.asHeading

/**
 * Apartado Playa: resumen sencillo del mar con mensajes preventivos para visitantes.
 */
@Composable
fun BeachForecastContent(forecast: MarineForecast, settings: AppSettings = AppSettings()) {
    val conditions = forecast.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            stringResource(R.string.beach_zone_title, forecast.zone.name, forecast.zone.region),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        MarineConditionSummaryCard(MarineConditionEvaluator.evaluate(conditions))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DataCard(
                label = stringResource(R.string.home_wave),
                value = UnitFormatter.waveText(conditions.waveHeightMeters, settings.waveUnit),
                modifier = Modifier.weight(1f),
            )
            DataCard(
                label = stringResource(R.string.beach_wind, CompassDirection.fromDegrees(conditions.windDirectionDegrees)),
                value = UnitFormatter.windText(conditions.windSpeedKmh, settings.windUnit),
                modifier = Modifier.weight(1f),
            )
        }
        BeachAdviceCard(BeachAdvice.forConditions(conditions))
        Text(stringResource(R.string.beach_next_hours), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.asHeading())
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(forecast.hourly.take(8)) { point ->
                BeachHourCard(point, settings)
            }
        }
        Text(stringResource(R.string.forecast_updated, ForecastTime.readable(conditions.observedAt)), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun BeachAdviceCard(advice: List<String>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.beach_advice_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.asHeading())
            // La primera recomendación a la vista; todas en "Ver más".
            advice.firstOrNull()?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                ReferenceNote(modifier = Modifier.weight(1f))
                if (advice.size > 1) {
                    SeeMoreButton(
                        sheetTitle = stringResource(R.string.beach_advice_title),
                        label = stringResource(R.string.beach_advice_more, advice.size),
                    ) {
                        advice.forEach { message -> Text("• $message", style = MaterialTheme.typography.bodyLarge) }
                    }
                }
            }
        }
    }
}

@Composable
private fun BeachHourCard(point: MarineForecastPoint, settings: AppSettings) {
    val wave = UnitFormatter.waveText(point.waveHeightMeters, settings.waveUnit)
    val wind = UnitFormatter.windText(point.windSpeedKmh, settings.windUnit)
    val description = "${point.time.substringAfter("T").take(5)}: ola de ${spokenUnits(wave)}, viento de ${spokenUnits(wind)}"
    Card(
        // Ancho mínimo en lugar de fijo para que el texto grande no se corte.
        modifier = Modifier
            .widthIn(min = 120.dp)
            .clearAndSetSemantics { contentDescription = description },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(point.time.substringAfter("T").take(5), fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.beach_hour_wave, wave), style = MaterialTheme.typography.bodySmall)
            Text(stringResource(R.string.beach_hour_wind, wind), style = MaterialTheme.typography.bodySmall)
        }
    }
}

/** Cambia los símbolos de unidad por palabras para TalkBack. */
private fun spokenUnits(text: String): String = text
    .replace(" km/h", " kilómetros por hora")
    .replace(" kn", " nudos")
    .replace(" ft", " pies")
    .replace(" m", " metros")
