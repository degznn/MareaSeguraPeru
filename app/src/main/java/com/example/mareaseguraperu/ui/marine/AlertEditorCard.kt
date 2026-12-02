package com.example.mareaseguraperu.ui.marine

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.R
import com.example.mareaseguraperu.domain.model.AppSettings
import com.example.mareaseguraperu.domain.model.PortAlert
import com.example.mareaseguraperu.domain.model.UnitFormatter
import com.example.mareaseguraperu.ui.common.SeeMoreButton
import com.example.mareaseguraperu.ui.common.asHeading
import com.example.mareaseguraperu.ui.common.asLiveStatus
import kotlin.math.roundToInt

private const val MIN_WAVE = 0.5f
private const val MAX_WAVE = 4f
private const val MIN_WIND = 10f
private const val MAX_WIND = 50f

/**
 * Editor del umbral personal del puerto: avisar si la ola o el viento superan los valores elegidos.
 */
@Composable
internal fun AlertEditorCard(
    zoneId: String,
    zoneName: String,
    alert: PortAlert?,
    settings: AppSettings,
    errorMessage: String?,
    onSave: (maxWaveMeters: Double?, maxWindKmh: Double?) -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var watchWave by rememberSaveable(zoneId) { mutableStateOf(alert?.maxWaveMeters != null) }
    var watchWind by rememberSaveable(zoneId) { mutableStateOf(alert?.maxWindKmh != null) }
    var wave by rememberSaveable(zoneId) { mutableFloatStateOf(alert?.maxWaveMeters?.toFloat() ?: 2f) }
    var wind by rememberSaveable(zoneId) { mutableFloatStateOf(alert?.maxWindKmh?.toFloat() ?: 25f) }

    OutlinedCard(modifier = modifier.fillMaxWidth().animateContentSize()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(R.string.alert_title, zoneName),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.asHeading(),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.alert_short),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f),
                )
                SeeMoreButton(sheetTitle = stringResource(R.string.alert_help_title)) {
                    Text(stringResource(R.string.alert_description), style = MaterialTheme.typography.bodyLarge)
                    Text(stringResource(R.string.alert_help_body), style = MaterialTheme.typography.bodyMedium)
                }
            }

            ThresholdRow(
                label = stringResource(R.string.alert_wave_above, UnitFormatter.waveText(wave.toDouble(), settings.waveUnit)),
                checked = watchWave,
                onCheckedChange = { watchWave = it },
            )
            if (watchWave) {
                Slider(
                    value = wave,
                    onValueChange = { wave = (it * 10).roundToInt() / 10f },
                    valueRange = MIN_WAVE..MAX_WAVE,
                )
            }

            ThresholdRow(
                label = stringResource(R.string.alert_wind_above, UnitFormatter.windText(wind.toDouble(), settings.windUnit)),
                checked = watchWind,
                onCheckedChange = { watchWind = it },
            )
            if (watchWind) {
                Slider(
                    value = wind,
                    onValueChange = { wind = it.roundToInt().toFloat() },
                    valueRange = MIN_WIND..MAX_WIND,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = {
                        onSave(
                            wave.toDouble().takeIf { watchWave },
                            wind.toDouble().takeIf { watchWind },
                        )
                    },
                ) { Text(stringResource(R.string.alert_save)) }
                if (alert != null) {
                    TextButton(onClick = onRemove) { Text(stringResource(R.string.alert_remove)) }
                }
            }
            if (alert != null) {
                Text(stringResource(R.string.alert_saved_cloud), style = MaterialTheme.typography.bodySmall)
            }
            errorMessage?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.asLiveStatus(),
                )
            }
        }
    }
}

@Composable
private fun ThresholdRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val watchState = stringResource(if (checked) R.string.alert_watching else R.string.alert_not_watching)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { stateDescription = watchState },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
