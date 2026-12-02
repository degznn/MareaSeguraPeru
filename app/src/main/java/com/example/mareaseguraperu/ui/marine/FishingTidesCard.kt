package com.example.mareaseguraperu.ui.marine

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import com.example.mareaseguraperu.domain.model.ForecastTime
import com.example.mareaseguraperu.domain.model.MarineForecastPoint
import com.example.mareaseguraperu.domain.model.TideEvent
import com.example.mareaseguraperu.domain.model.TideExtremes
import com.example.mareaseguraperu.domain.model.TideType
import com.example.mareaseguraperu.ui.common.ReferenceNote
import com.example.mareaseguraperu.ui.common.SeeMoreButton
import com.example.mareaseguraperu.ui.common.asHeading
import java.util.Locale

/**
 * Pleamares y bajamares estimadas por día a partir del nivel del mar del modelo Open-Meteo.
 */
@Composable
fun FishingTidesCard(points: List<MarineForecastPoint>, modifier: Modifier = Modifier) {
    val events = TideExtremes.find(points)

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.tides_estimated_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.asHeading())
            // Rótulo visible antes de las horas: son estimaciones del modelo, la fuente oficial es DIHIDRONAV.
            Row(verticalAlignment = Alignment.CenterVertically) {
                ReferenceNote(text = stringResource(R.string.tides_estimated_short), modifier = Modifier.weight(1f))
                SeeMoreButton(sheetTitle = stringResource(R.string.tides_estimated_title)) {
                    Text(stringResource(R.string.tides_estimated_note), style = MaterialTheme.typography.bodyLarge)
                    Text(stringResource(R.string.tides_official_body), style = MaterialTheme.typography.bodyMedium)
                }
            }

            if (events.isEmpty()) {
                Text(stringResource(R.string.tides_no_data), style = MaterialTheme.typography.bodyMedium)
            } else {
                events.groupBy { ForecastTime.date(it.time) }.values.forEach { dayEvents ->
                    Text(
                        ForecastTime.dayLabel(dayEvents.first().time),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    dayEvents.forEach { event -> TideRow(event) }
                }
            }
        }
    }
}

@Composable
private fun TideRow(event: TideEvent) {
    val symbol = if (event.type == TideType.HIGH) "▲" else "▼"
    val description = event.spokenDescription()
    Row(modifier = Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description }) {
        Text("$symbol ${event.type.label}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text("≈ ${ForecastTime.hourMinute(event.time)}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(
            "${String.format(Locale.US, "%+.2f", event.heightMeters)} m",
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
