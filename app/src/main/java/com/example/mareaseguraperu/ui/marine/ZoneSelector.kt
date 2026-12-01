package com.example.mareaseguraperu.ui.marine

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.domain.model.CoastalZone
import com.example.mareaseguraperu.domain.model.CoastalZones

/**
 * Fila deslizable de chips para elegir el puerto que se consulta.
 */
@Composable
internal fun ZoneSelector(
    selectedZone: CoastalZone,
    onZoneSelected: (CoastalZone) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(CoastalZones.available, key = { it.id }) { zone ->
            FilterChip(
                selected = selectedZone.id == zone.id,
                onClick = { onZoneSelected(zone) },
                label = { Text(zone.name) },
                // TalkBack lee también la región para distinguir puertos con nombres parecidos.
                modifier = Modifier.semantics { contentDescription = "Puerto de ${zone.name}, ${zone.region}" },
            )
        }
    }
}
