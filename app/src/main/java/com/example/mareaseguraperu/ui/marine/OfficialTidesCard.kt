package com.example.mareaseguraperu.ui.marine

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.R
import com.example.mareaseguraperu.ui.common.SeeMoreButton
import com.example.mareaseguraperu.ui.common.asHeading

private const val DIHIDRONAV_URL = "https://www.dhn.mil.pe/portal/tabla-mareas"

/**
 * Las mareas oficiales del Perú las publica DIHIDRONAV; la app no las calcula, solo enlaza a la fuente.
 */
@Composable
fun OfficialTidesCard(modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.tides_official_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.asHeading())
            Text(
                stringResource(R.string.tides_official_short),
                style = MaterialTheme.typography.bodyMedium,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(
                    onClick = {
                        runCatching { uriHandler.openUri(DIHIDRONAV_URL) }
                            .onFailure { Log.w("OfficialTidesCard", "No se pudo abrir el sitio de DIHIDRONAV", it) }
                    },
                ) {
                    Text(stringResource(R.string.tides_official_action))
                }
                SeeMoreButton(sheetTitle = stringResource(R.string.tides_official_title)) {
                    Text(stringResource(R.string.tides_official_body), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}
