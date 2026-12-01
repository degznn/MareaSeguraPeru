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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.domain.model.AppSettings
import com.example.mareaseguraperu.domain.model.PortAlert
import com.example.mareaseguraperu.domain.model.UnitFormatter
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
                "Mi alerta para $zoneName",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.asHeading(),
            )
            Text(
                "Te avisamos en la app si en las próximas 24 horas el pronóstico supera estos valores.",
                style = MaterialTheme.typography.bodySmall,
            )

            ThresholdRow(
                label = "Ola mayor a ${UnitFormatter.waveText(wave.toDouble(), settings.waveUnit)}",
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
                label = "Viento mayor a ${UnitFormatter.windText(wind.toDouble(), settings.windUnit)}",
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
                ) { Text("Guardar alerta") }
                if (alert != null) {
                    TextButton(onClick = onRemove) { Text("Quitar") }
                }
            }
            if (alert != null) {
                Text("Alerta guardada en la nube (Firebase).", style = MaterialTheme.typography.bodySmall)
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { stateDescription = if (checked) "Vigilando" else "Sin vigilar" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
