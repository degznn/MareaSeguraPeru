package com.example.mareaseguraperu.ui.marine

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.R
import com.example.mareaseguraperu.domain.model.CoastalZone
import com.example.mareaseguraperu.domain.model.CoastalZones
import com.example.mareaseguraperu.domain.model.ZoneSearch
import com.example.mareaseguraperu.ui.common.asLiveStatus

/**
 * Fila deslizable de chips para elegir el puerto que se consulta.
 * Con [showSearch], muestra un campo para filtrar puertos por nombre o región.
 */
@Composable
internal fun ZoneSelector(
    selectedZone: CoastalZone,
    onZoneSelected: (CoastalZone) -> Unit,
    modifier: Modifier = Modifier,
    showSearch: Boolean = false,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val zones = if (showSearch) ZoneSearch.filter(query) else CoastalZones.available

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (showSearch) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text(stringResource(R.string.zone_search_label)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.zone_search_clear))
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            )
        }
        if (zones.isEmpty()) {
            Text(
                stringResource(R.string.zone_search_empty, query.trim()),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.asLiveStatus(),
            )
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(zones, key = { it.id }) { zone ->
                    val description = stringResource(R.string.zone_chip_description, zone.name, zone.region)
                    FilterChip(
                        selected = selectedZone.id == zone.id,
                        onClick = { onZoneSelected(zone) },
                        label = { Text(zone.name) },
                        // TalkBack lee también la región para distinguir puertos con nombres parecidos.
                        modifier = Modifier.semantics { contentDescription = description },
                    )
                }
            }
        }
    }
}
