package com.example.mareaseguraperu.ui.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mareaseguraperu.ui.theme.BodyFamily
import com.example.mareaseguraperu.R
import com.example.mareaseguraperu.domain.model.CoastMap
import com.example.mareaseguraperu.domain.model.CoastalZone
import com.example.mareaseguraperu.domain.model.CoastalZones
import com.example.mareaseguraperu.domain.model.GeoPoint
import com.example.mareaseguraperu.domain.model.MapPoint
import com.example.mareaseguraperu.ui.common.ReferenceNote
import com.example.mareaseguraperu.ui.common.asHeading

/**
 * Mapa interno de los 8 puertos sobre el litoral peruano dibujado con Canvas (sin servicios de mapas).
 * Tocar un puerto, en el mapa o en la lista accesible, abre sus condiciones en Inicio.
 */
@Composable
fun PortMapScreen(
    selectedZone: CoastalZone,
    onZoneSelected: (CoastalZone) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(modifier = Modifier.statusBarsPadding().padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(R.string.map_title),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.asHeading(),
                )
                Text(stringResource(R.string.map_subtitle), style = MaterialTheme.typography.bodyMedium)
            }
        }
        item {
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                CoastCanvas(selectedZone = selectedZone, onZoneSelected = onZoneSelected)
            }
        }
        item { ReferenceNote(text = stringResource(R.string.map_note)) }
        item {
            Text(
                stringResource(R.string.map_list_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.asHeading(),
            )
        }
        items(CoastalZones.available, key = { it.id }) { zone ->
            ListItem(
                headlineContent = { Text(zone.name, fontWeight = if (zone == selectedZone) FontWeight.Bold else null) },
                supportingContent = { Text(zone.region) },
                leadingContent = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClickLabel = stringResource(R.string.map_open_conditions)) { onZoneSelected(zone) },
            )
        }
    }
}

@Composable
private fun CoastCanvas(selectedZone: CoastalZone, onZoneSelected: (CoastalZone) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val textMeasurer = rememberTextMeasurer()
    val touchRadius = with(LocalDensity.current) { 32.dp.toPx() }
    val description = stringResource(R.string.map_canvas_description)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(CoastMap.aspectRatio)
            .semantics { contentDescription = description }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val zone = CoastMap.zoneAt(
                        MapPoint(offset.x, offset.y),
                        size.width.toFloat(),
                        size.height.toFloat(),
                        maxDistance = touchRadius,
                        // Con muchos puertos, cada punto va en su lugar real y se toca el más cercano.
                        minGap = 0f,
                    )
                    zone?.let(onZoneSelected)
                }
            },
    ) {
        val width = size.width
        val height = size.height
        fun GeoPoint.toOffset() = CoastMap.project(this, width, height).let { Offset(it.x, it.y) }

        // Mar de fondo y tierra al este de la costa.
        drawRect(colors.primaryContainer.copy(alpha = 0.35f))
        val coast = CoastMap.coastline.map { it.toOffset() }
        val land = Path().apply {
            moveTo(width, 0f)
            lineTo(coast.first().x, 0f)
            coast.forEach { lineTo(it.x, it.y) }
            lineTo(coast.last().x, height)
            lineTo(width, height)
            close()
        }
        drawPath(land, colors.surfaceVariant)
        val coastLine = Path().apply {
            moveTo(coast.first().x, coast.first().y)
            coast.drop(1).forEach { lineTo(it.x, it.y) }
        }
        drawPath(coastLine, colors.outline, style = Stroke(width = 2.dp.toPx()))

        val markers = CoastMap.markerPositions(width, height, minGap = 0f)
        markers.forEach { (zone, marker) ->
            val point = Offset(marker.x, marker.y)
            val selected = zone == selectedZone
            drawCircle(colors.surface, radius = (if (selected) 11 else 6).dp.toPx(), center = point)
            drawCircle(
                if (selected) colors.tertiary else colors.primary,
                radius = (if (selected) 8 else 4).dp.toPx(),
                center = point,
            )
        }
        // Nombres: primero el puerto elegido y luego del más cercano al más lejano de Arequipa.
        // Un nombre que taparía a otro o a un punto no se dibuja; todos están en la lista de abajo.
        val dotSize = 6.dp.toPx()
        val taken = markers.values.map { Rect(Offset(it.x, it.y), dotSize) }.toMutableList()
        val gap = 10.dp.toPx()
        (listOf(selectedZone) + CoastalZones.available.filter { it != selectedZone }).forEach { zone ->
            val marker = markers[zone] ?: return@forEach
            val point = Offset(marker.x, marker.y)
            val selected = zone == selectedZone
            val label = textMeasurer.measure(
                zone.name,
                style = TextStyle(
                    color = colors.onSurface,
                    fontFamily = BodyFamily,
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
            )
            val w = label.size.width.toFloat()
            val h = label.size.height.toFloat()
            val top = point.y - h / 2f
            val options = listOf(point.x + gap, point.x - gap - w)
                .filter { it >= 0f && it + w <= width }
                .map { Rect(Offset(it, top), Size(w, h)) }
            val ownDot = Rect(point, dotSize)
            val spot = options.firstOrNull { r -> taken.none { it != ownDot && it.overlaps(r) } }
                ?: options.firstOrNull().takeIf { selected }
            if (spot != null) {
                drawText(label, topLeft = spot.topLeft)
                taken += spot
            }
        }
    }
}
