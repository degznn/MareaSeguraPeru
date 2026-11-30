package com.example.mareaseguraperu.ui.marine

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Tarjeta que pide a Gemini una explicación sencilla de los datos reales del puerto.
 */
@Composable
fun AiExplanationCard(state: AiExplanationState, onExplain: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Explicación con IA", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            when (state) {
                AiExplanationState.Idle -> {
                    Text(
                        "Gemini resume en palabras sencillas el viento, el oleaje y las mareas de este puerto.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Button(onClick = onExplain) { Text("Explicar con IA") }
                }

                AiExplanationState.Loading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text("Gemini está analizando los datos...")
                    }
                }

                is AiExplanationState.Success -> {
                    Text(state.text, style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = onExplain) { Text("Volver a generar") }
                }

                is AiExplanationState.Error -> {
                    Text(
                        state.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                    Button(onClick = onExplain) { Text("Reintentar") }
                }
            }

            Text(
                "Generado por IA a partir de datos de Open-Meteo. Es referencial: confirma siempre los avisos " +
                    "oficiales de la Capitanía de Puerto.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
