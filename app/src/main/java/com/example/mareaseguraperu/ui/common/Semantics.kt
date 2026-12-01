package com.example.mareaseguraperu.ui.common

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics

/**
 * Marca un texto como encabezado para que TalkBack permita saltar entre secciones.
 */
fun Modifier.asHeading(): Modifier = semantics { heading() }

/**
 * Anuncia los cambios de este texto (errores, estados de carga o de la nube) sin que el usuario tenga que buscarlo.
 */
fun Modifier.asLiveStatus(): Modifier = semantics { liveRegion = LiveRegionMode.Polite }
