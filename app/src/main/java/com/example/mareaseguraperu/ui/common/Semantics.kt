package com.example.mareaseguraperu.ui.common

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics

/**
 * Marca un texto como encabezado para que TalkBack permita saltar entre secciones.
 */
fun Modifier.asHeading(): Modifier = semantics { heading() }
